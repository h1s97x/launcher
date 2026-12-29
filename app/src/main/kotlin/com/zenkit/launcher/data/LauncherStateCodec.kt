package com.zenkit.launcher.data

import com.zenkit.launcher.domain.AppFolder
import com.zenkit.launcher.domain.AppUsage
import com.zenkit.launcher.domain.BackgroundPreset
import com.zenkit.launcher.domain.IconShape
import com.zenkit.launcher.domain.IconSize
import com.zenkit.launcher.domain.LauncherSettings
import com.zenkit.launcher.domain.SortMode
import com.zenkit.launcher.domain.ThemeMode
import com.zenkit.launcher.domain.UsageSource
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/**
 * 版本化纯文本编解码：带版本头，缺失/未知字段回退默认值，损坏内容整体回退默认值，
 * 方便单测直接覆盖且不依赖 Android 框架。
 */
object LauncherStateCodec {
    private const val SETTINGS_HEADER = "launcher-settings|8"
    private val SETTINGS_LEGACY_HEADERS = setOf(
        "launcher-settings|1",
        "launcher-settings|2",
        "launcher-settings|3",
        "launcher-settings|4",
        "launcher-settings|5",
        "launcher-settings|6",
        "launcher-settings|7",
    )
    private const val USAGE_HEADER = "launcher-usage|1"

    fun encodeSettings(settings: LauncherSettings): String = buildList {
        add(SETTINGS_HEADER)
        add("gridColumns=${settings.gridColumns}")
        add("themeMode=${settings.themeMode.name}")
        add("iconSize=${settings.iconSize.name}")
        add("iconShape=${settings.iconShape.name}")
        add("sortMode=${settings.sortMode.name}")
        add("usageSource=${settings.usageSource.name}")
        add("iconPackPackage=${settings.iconPackPackage.orEmpty()}")
        add("background=${settings.background.name}")
        add("wallpaperUri=${settings.wallpaperUri.orEmpty()}")
        add("dockInitialized=${if (settings.dockInitialized) 1 else 0}")
        add("dockPackages=${settings.dockPackages.joinToString(",")}")
        add("renamedApps=${encodeRenameMap(settings.renamedApps)}")
        add("hiddenPackages=${settings.hiddenPackages.sorted().joinToString(",")}")
        add("folders=${encodeFolders(settings.folders)}")
    }.joinToString("\n")

    fun decodeSettings(raw: String?): LauncherSettings {
        val lines = raw?.split("\n")?.map { it.trim() }?.filter { it.isNotEmpty() } ?: return LauncherSettings()
        val header = lines.firstOrNull()
        if (header != SETTINGS_HEADER && header !in SETTINGS_LEGACY_HEADERS) return LauncherSettings()
        val values = lines.drop(1).mapNotNull { line ->
            val separator = line.indexOf('=')
            if (separator <= 0) null else line.substring(0, separator).trim() to line.substring(separator + 1).trim()
        }.toMap()
        val defaults = LauncherSettings()
        return LauncherSettings(
            gridColumns = values["gridColumns"]?.toIntOrNull() ?: defaults.gridColumns,
            themeMode = enumOrDefault(values["themeMode"], defaults.themeMode),
            iconSize = enumOrDefault(values["iconSize"], defaults.iconSize),
            iconShape = enumOrDefault(values["iconShape"], defaults.iconShape),
            sortMode = enumOrDefault(values["sortMode"], defaults.sortMode),
            usageSource = enumOrDefault(values["usageSource"], defaults.usageSource),
            iconPackPackage = values["iconPackPackage"]?.trim()?.takeIf { it.isNotEmpty() },
            background = enumOrDefault(values["background"], defaults.background),
            wallpaperUri = values["wallpaperUri"]?.takeIf { it.isNotEmpty() },
            dockPackages = values["dockPackages"]
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?: defaults.dockPackages,
            dockInitialized = values["dockInitialized"] == "1",
            renamedApps = decodeRenameMap(values["renamedApps"]),
            hiddenPackages = values["hiddenPackages"]
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?.toSet()
                ?: defaults.hiddenPackages,
            folders = decodeFolders(values["folders"]),
        ).sanitized()
    }

    fun encodeUsage(usage: Map<String, AppUsage>): String = buildList {
        add(USAGE_HEADER)
        usage.entries.sortedBy { it.key }.forEach { (packageName, record) ->
            add("$packageName|${record.launchCount}|${record.lastLaunchedAt}")
        }
    }.joinToString("\n")

    fun decodeUsage(raw: String?): Map<String, AppUsage> {
        val lines = raw?.split("\n")?.map { it.trim() }?.filter { it.isNotEmpty() } ?: return emptyMap()
        if (lines.firstOrNull() != USAGE_HEADER) return emptyMap()
        val result = LinkedHashMap<String, AppUsage>()
        for (line in lines.drop(1)) {
            val parts = line.split("|")
            if (parts.size != 3) continue
            val packageName = parts[0].trim()
            val count = parts[1].toIntOrNull() ?: continue
            val last = parts[2].toLongOrNull() ?: continue
            if (packageName.isEmpty() || count < 0 || last < 0L) continue
            result[packageName] = AppUsage(launchCount = count, lastLaunchedAt = last)
        }
        return result
    }

    /** 文件夹按 `id:name:包名1,包名2` 分项 URL 编码后以 `;` 分隔，避免名称中的分隔符破坏格式。 */
    private fun encodeFolders(folders: List<AppFolder>): String = folders
        .filter { it.id.isNotBlank() && it.name.isNotBlank() }
        .joinToString(";") { folder ->
            listOf(
                urlEncode(folder.id),
                urlEncode(folder.name),
                urlEncode(folder.packages.joinToString(",")),
            ).joinToString(":")
        }

    private fun decodeFolders(raw: String?): List<AppFolder> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split(";").mapNotNull { entry ->
            if (entry.isBlank()) return@mapNotNull null
            val parts = entry.split(":")
            if (parts.size < 3) return@mapNotNull null
            val id = urlDecode(parts[0])?.trim().orEmpty()
            val name = urlDecode(parts[1])?.trim().orEmpty()
            val packages = urlDecode(parts.drop(2).joinToString(":"))
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                .orEmpty()
            if (id.isEmpty() || name.isEmpty()) null else AppFolder(id = id, name = name, packages = packages)
        }
    }

    /** 重命名表用 URL 编码避免标签里的 =、|、换行破坏行格式，按包名排序保证输出确定性。 */
    private fun encodeRenameMap(renamed: Map<String, String>): String = renamed.entries
        .sortedBy { it.key }
        .filter { it.key.isNotBlank() && it.value.isNotBlank() }
        .joinToString("|") { (packageName, label) -> "${urlEncode(packageName)}=${urlEncode(label)}" }

    private fun decodeRenameMap(raw: String?): Map<String, String> {
        if (raw.isNullOrBlank()) return emptyMap()
        val result = LinkedHashMap<String, String>()
        for (entry in raw.split("|")) {
            val separator = entry.indexOf('=')
            if (separator <= 0) continue
            val packageName = urlDecode(entry.substring(0, separator))?.trim().orEmpty()
            val label = urlDecode(entry.substring(separator + 1))?.trim().orEmpty()
            if (packageName.isNotEmpty() && label.isNotEmpty()) result[packageName] = label
        }
        return result
    }

    private fun urlEncode(value: String): String =
        URLEncoder.encode(value, StandardCharsets.UTF_8.name())

    private fun urlDecode(value: String): String? = runCatching {
        URLDecoder.decode(value, StandardCharsets.UTF_8.name())
    }.getOrNull()

    private inline fun <reified T : Enum<T>> enumOrDefault(name: String?, default: T): T {
        if (name == null) return default
        return enumValues<T>().firstOrNull { it.name == name } ?: default
    }
}
