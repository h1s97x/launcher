package com.zenkit.launcher.data

import com.zenkit.launcher.domain.AppUsage
import com.zenkit.launcher.domain.LauncherSettings
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/** 本地备份编解码：把设置与使用统计打包为单文件纯文本，不依赖 Android 框架，便于 JVM 单测。 */
object LauncherBackupCodec {
    const val HEADER = "launcher-backup|1"
    private const val SETTINGS_PREFIX = "settings="
    private const val USAGE_PREFIX = "usage="

    data class Backup(
        val settings: LauncherSettings,
        val usage: Map<String, AppUsage>,
    )

    fun encode(settings: LauncherSettings, usage: Map<String, AppUsage>): String = buildList {
        add(HEADER)
        add(SETTINGS_PREFIX + encodePart(LauncherStateCodec.encodeSettings(settings)))
        add(USAGE_PREFIX + encodePart(LauncherStateCodec.encodeUsage(usage)))
    }.joinToString("\n")

    fun decode(raw: String?): Backup? {
        val lines = raw?.replace("\r\n", "\n")?.lines()?.map { it.trim() } ?: return null
        if (lines.firstOrNull() != HEADER) return null
        val settingsLine = lines.drop(1).firstOrNull { it.startsWith(SETTINGS_PREFIX) } ?: return null
        val usageLine = lines.drop(1).firstOrNull { it.startsWith(USAGE_PREFIX) } ?: return null
        val settingsPayload = decodePart(settingsLine.removePrefix(SETTINGS_PREFIX)) ?: return null
        val usagePayload = decodePart(usageLine.removePrefix(USAGE_PREFIX)) ?: return null
        if (!settingsPayload.startsWith("launcher-settings|")) return null
        if (!usagePayload.startsWith("launcher-usage|")) return null
        return Backup(
            settings = LauncherStateCodec.decodeSettings(settingsPayload).sanitized(),
            usage = LauncherStateCodec.decodeUsage(usagePayload),
        )
    }

    private fun encodePart(value: String): String =
        URLEncoder.encode(value, StandardCharsets.UTF_8.name())

    private fun decodePart(value: String): String? = runCatching {
        URLDecoder.decode(value, StandardCharsets.UTF_8.name())
    }.getOrNull()
}
