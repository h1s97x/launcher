package com.zenkit.launcher.data

import com.zenkit.launcher.domain.AppUsage
import com.zenkit.launcher.domain.BackgroundPreset
import com.zenkit.launcher.domain.IconShape
import com.zenkit.launcher.domain.IconSize
import com.zenkit.launcher.domain.LauncherSettings
import com.zenkit.launcher.domain.SortMode
import com.zenkit.launcher.domain.ThemeMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class LauncherBackupCodecTest {
    private val settings = LauncherSettings(
        gridColumns = 6,
        themeMode = ThemeMode.DARK,
        iconSize = IconSize.LARGE,
        iconShape = IconShape.CIRCLE,
        sortMode = SortMode.NAME,
        background = BackgroundPreset.MINT,
        wallpaperUri = "content://media/picker/0/photo/1",
        dockPackages = listOf("com.a", "com.b"),
        dockInitialized = true,
        renamedApps = mapOf("com.a" to "我的 应用 = 1"),
        hiddenPackages = setOf("com.b", "com.c"),
    )
    private val usage = mapOf(
        "com.a" to AppUsage(launchCount = 4, lastLaunchedAt = 400L),
        "com.b" to AppUsage(launchCount = 1, lastLaunchedAt = 100L),
    )

    @Test
    fun roundTripPreservesSettingsAndUsage() {
        val encoded = LauncherBackupCodec.encode(settings, usage)
        assertEquals(LauncherBackupCodec.HEADER, encoded.lineSequence().first())
        val decoded = LauncherBackupCodec.decode(encoded)
        assertEquals(LauncherBackupCodec.Backup(settings, usage), decoded)
    }

    @Test
    fun roundTripHandlesEmptyUsageAndCrlfLineEndings() {
        val encoded = LauncherBackupCodec.encode(LauncherSettings(), emptyMap()).replace("\n", "\r\n")
        val decoded = LauncherBackupCodec.decode(encoded)
        assertEquals(LauncherBackupCodec.Backup(LauncherSettings(), emptyMap()), decoded)
    }

    @Test
    fun invalidBackupsAreRejected() {
        assertNull(LauncherBackupCodec.decode(null))
        assertNull(LauncherBackupCodec.decode(""))
        assertNull(LauncherBackupCodec.decode("garbage"))
        assertNull(LauncherBackupCodec.decode("launcher-backup|2\nsettings=x\nusage=y"))
        val encoded = LauncherBackupCodec.encode(settings, usage)
        val lines = encoded.lines()
        assertNull(LauncherBackupCodec.decode(lines.filterNot { it.startsWith("usage=") }.joinToString("\n")))
        assertNull(LauncherBackupCodec.decode(lines.filterNot { it.startsWith("settings=") }.joinToString("\n")))
        assertNull(LauncherBackupCodec.decode("${LauncherBackupCodec.HEADER}\nsettings=%ZZ\nusage=x"))
        assertNull(LauncherBackupCodec.decode("${LauncherBackupCodec.HEADER}\nsettings=bad\nusage=bad"))
    }
}
