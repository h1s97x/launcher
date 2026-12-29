package com.zenkit.launcher.apps

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.net.Uri
import android.provider.Settings
import com.zenkit.launcher.domain.IconPack
import com.zenkit.launcher.domain.IconPackFilter
import org.xmlpull.v1.XmlPullParser
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.zenkit.launcher.domain.AppEntry

/** 基于 PackageManager 的应用列表与启动实现；图标转成位图供 Compose 直接绘制。 */
class AndroidAppRepository(context: Context) : AppRepository {
    private val appContext = context.applicationContext
    private val packageManager: PackageManager get() = appContext.packageManager
    private val iconSizePx: Int = (72f * appContext.resources.displayMetrics.density).toInt().coerceIn(96, 192)
    private var activeIconPack: String? = null
    private var packFilter: IconPackFilter = IconPackFilter.EMPTY
    private var packResources: Resources? = null
    private val packResourceIds = HashMap<String, Int>()
    private val packIconCache = HashMap<String, ImageBitmap?>()

    override fun iconPacks(): List<IconPack> {
        val intent = Intent(ICON_PACK_ACTION).addCategory(Intent.CATEGORY_DEFAULT)
        val resolved = runCatching {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        }.getOrDefault(emptyList())
        val ownPackage = appContext.packageName
        return resolved.mapNotNull { info ->
            val packageName = info.activityInfo?.packageName ?: return@mapNotNull null
            if (packageName == ownPackage) return@mapNotNull null
            val label = runCatching { info.loadLabel(packageManager).toString().trim() }
                .getOrDefault("")
                .ifEmpty { packageName }
            IconPack(packageName = packageName, label = label)
        }.distinctBy { it.packageName }
            .sortedWith(compareBy({ it.label.lowercase() }, { it.packageName }))
    }

    override fun setIconPack(packageName: String?) {
        val next = packageName?.trim()?.takeIf { it.isNotEmpty() }
        if (next == activeIconPack) return
        activeIconPack = next
        packFilter = IconPackFilter.EMPTY
        packResources = null
        packResourceIds.clear()
        packIconCache.clear()
        if (next == null) return
        val resources = runCatching { packageManager.getResourcesForApplication(next) }.getOrNull() ?: return
        packResources = resources
        packFilter = loadPackFilter(next, resources)
    }

    private fun loadPackFilter(pack: String, resources: Resources): IconPackFilter {
        val xmlId = runCatching { resources.getIdentifier("appfilter", "xml", pack) }.getOrDefault(0)
        if (xmlId != 0) {
            val parsed = runCatching {
                val parser = resources.getXml(xmlId)
                val map = LinkedHashMap<String, String>()
                var event = parser.eventType
                while (event != XmlPullParser.END_DOCUMENT) {
                    if (event == XmlPullParser.START_TAG && parser.name == "item") {
                        IconPackFilter.addEntry(
                            map,
                            parser.getAttributeValue(null, "component"),
                            parser.getAttributeValue(null, "drawable"),
                        )
                    }
                    event = parser.next()
                }
                IconPackFilter.fromMap(map)
            }.getOrNull()
            if (parsed != null && parsed.size > 0) return parsed
        }
        val assetText = runCatching {
            appContext.createPackageContext(pack, 0).assets.open("appfilter.xml")
                .use { it.readBytes().toString(Charsets.UTF_8) }
        }.getOrNull()
        return IconPackFilter.parse(assetText)
    }

    private fun loadPackIcon(packageName: String, activityName: String): ImageBitmap? {
        val pack = activeIconPack ?: return null
        val resources = packResources ?: return null
        val name = packFilter.drawableFor(packageName, activityName) ?: return null
        return packIconCache.getOrPut(name) {
            runCatching {
                val id = packResourceIds.getOrPut(name) {
                    resources.getIdentifier(name, "drawable", pack)
                }
                if (id == 0) return@runCatching null
                val drawable: Drawable = resources.getDrawable(id, null) ?: return@runCatching null
                val bitmap = Bitmap.createBitmap(iconSizePx, iconSizePx, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bitmap)
                drawable.setBounds(0, 0, iconSizePx, iconSizePx)
                drawable.draw(canvas)
                bitmap.asImageBitmap()
            }.getOrNull()
        }
    }

    override fun loadApps(): List<AppEntry> {
        val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        @Suppress("DEPRECATION")
        val activities = packageManager.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        val ownPackage = appContext.packageName
        return activities.mapNotNull { info -> toAppEntry(info, ownPackage) }.distinctBy { it.key }
    }

    private fun toAppEntry(info: ResolveInfo, ownPackage: String): AppEntry? {
        val activityInfo = info.activityInfo ?: return null
        val packageName = activityInfo.packageName
        if (packageName == ownPackage) return null
        val label = info.loadLabel(packageManager).toString().trim().ifEmpty { packageName }
        return AppEntry(
            packageName = packageName,
            activityName = activityInfo.name,
            label = label,
            icon = loadPackIcon(packageName, activityInfo.name) ?: loadIcon(info),
        )
    }

    private fun loadIcon(info: ResolveInfo): ImageBitmap? = try {
        val drawable = info.loadIcon(packageManager)
        if (drawable == null) {
            null
        } else {
            val bitmap = Bitmap.createBitmap(iconSizePx, iconSizePx, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            drawable.setBounds(0, 0, iconSizePx, iconSizePx)
            drawable.draw(canvas)
            bitmap.asImageBitmap()
        }
    } catch (_: Throwable) {
        null
    }

    override fun launch(app: AppEntry): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            component = ComponentName(app.packageName, app.activityName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        }
        return startSafely(intent)
    }

    override fun openAppInfo(packageName: String): Boolean {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:$packageName")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return startSafely(intent)
    }

    override fun uninstall(packageName: String): Boolean {
        val intent = Intent(Intent.ACTION_DELETE).apply {
            data = Uri.parse("package:$packageName")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return startSafely(intent)
    }

    private fun startSafely(intent: Intent): Boolean = try {
        appContext.startActivity(intent)
        true
    } catch (_: Throwable) {
        false
    }

    private companion object {
        const val ICON_PACK_ACTION = "org.adw.launcher.THEMES"
    }
}
