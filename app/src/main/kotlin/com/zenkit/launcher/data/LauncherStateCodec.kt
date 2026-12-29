package com.zenkit.launcher.data

import com.zenkit.launcher.domain.AppUsage
import com.zenkit.launcher.domain.BackgroundPreset
import com.zenkit.launcher.domain.IconSize
import com.zenkit.launcher.domain.LauncherSettings
import com.zenkit.launcher.domain.SortMode
import com.zenkit.launcher.domain.ThemeMode

/**
 * 版本化纯文本编解码：带版本头，缺失/未知字段回退默认值，损坏内容整体回退默认值，
 * 方便单测直接覆盖且不依赖 Android 框架。
 */
object LauncherStateCodec {
    private const val SETTINGS_HEADER = "launcher-settings|2"
    private const val SETTINGS_HEADER_LEGACY = "launcher-settings|1"
    private const val USAGE_HEADER = "launcher-usage|1"

    fun encodeSettings(settings: LauncherSettings): String = buildList {
        add(SETTINGS_HEADER)
        add("gridColumns=${settings.gridColumns}")
        add("themeMode=${settings.themeMode.name}")
        add("iconSize=${settings.iconSize.name}")
        add("sortMode=${settings.sortMode.name}")
        add("background=${settings.background.name}")
        add("wallpaperUri=${settings.wallpaperUri.orEmpty()}")
        add("dockInitialized=${if (settings.dockInitialized) 1 else 0}")
        add("dockPackages=${settings.dockPackages.joinToString(",")}")
    }.joinToString("\n")

    fun decodeSettings(raw: String?): LauncherSettings {
        val lines = raw?.split("\n")?.map { it.trim() }?.filter { it.isNotEmpty() } ?: return LauncherSettings()
        val header = lines.firstOrNull()
        if (header != SETTINGS_HEADER && header != SETTINGS_HEADER_LEGACY) return LauncherSettings()
        val values = lines.drop(1).mapNotNull { line ->
            val separator = line.indexOf('=')
            if (separator <= 0) null else line.substring(0, separator).trim() to line.substring(separator + 1).trim()
        }.toMap()
        val defaults = LauncherSettings()
        return LauncherSettings(
            gridColumns = values["gridColumns"]?.toIntOrNull() ?: defaults.gridColumns,
            themeMode = enumOrDefault(values["themeMode"], defaults.themeMode),
            iconSize = enumOrDefault(values["iconSize"], defaults.iconSize),
            sortMode = enumOrDefault(values["sortMode"], defaults.sortMode),
            background = enumOrDefault(values["background"], defaults.background),
            wallpaperUri = values["wallpaperUri"]?.takeIf { it.isNotEmpty() },
            dockPackages = values["dockPackages"]
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?: defaults.dockPackages,
            dockInitialized = values["dockInitialized"] == "1",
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

    private inline fun <reified T : Enum<T>> enumOrDefault(name: String?, default: T): T {
        if (name == null) return default
        return enumValues<T>().firstOrNull { it.name == name } ?: default
    }
}
