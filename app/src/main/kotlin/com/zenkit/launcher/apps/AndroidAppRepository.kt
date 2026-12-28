package com.zenkit.launcher.apps

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.provider.Settings
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.zenkit.launcher.domain.AppEntry

/** 基于 PackageManager 的应用列表与启动实现；图标转成位图供 Compose 直接绘制。 */
class AndroidAppRepository(context: Context) : AppRepository {
    private val appContext = context.applicationContext
    private val packageManager: PackageManager get() = appContext.packageManager
    private val iconSizePx: Int = (72f * appContext.resources.displayMetrics.density).toInt().coerceIn(96, 192)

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
            icon = loadIcon(info),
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
}
