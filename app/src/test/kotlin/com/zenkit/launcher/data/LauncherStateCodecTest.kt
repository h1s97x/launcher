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
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LauncherStateCodecTest {
    @Test
    fun settingsRoundTripPreservesAllFields() {
        val original = LauncherSettings(
            gridColumns = 6,
            themeMode = ThemeMode.DARK,
            iconSize = IconSize.LARGE,
            iconShape = IconShape.SQUIRCLE,
            iconPackPackage = "com.example.iconpack",
            sortMode = SortMode.FREQUENCY,
            usageSource = UsageSource.SYSTEM,
            background = BackgroundPreset.SUNSET,
            wallpaperUri = "content://media/picker/0/com.android.providers.media.photopicker/media/123",
            dockPackages = listOf("com.a", "com.b"),
            dockInitialized = true,
            renamedApps = mapOf(
                "com.a" to "我的应用 = 测试 | 2",
                "com.b" to "多行\n名称",
            ),
            hiddenPackages = setOf("com.b", "com.c"),
            folders = listOf(
                AppFolder(id = "folder-1", name = "工具: 文件夹", packages = listOf("com.a", "com.b")),
                AppFolder(id = "folder-2", name = "社交", packages = listOf("com.c")),
            ),
        )
        assertEquals(original, LauncherStateCodec.decodeSettings(LauncherStateCodec.encodeSettings(original)))
    }

    @Test
    fun legacyVersionOneSettingsDecodeWithNullWallpaper() {
        val decoded = LauncherStateCodec.decodeSettings(
            "launcher-settings|1\ngridColumns=5\nthemeMode=DARK\niconSize=SMALL\nsortMode=FREQUENCY\n" +
                "background=MINT\ndockInitialized=1\ndockPackages=com.a,com.b",
        )
        assertEquals(
            LauncherSettings(
                gridColumns = 5,
                themeMode = ThemeMode.DARK,
                iconSize = IconSize.SMALL,
                sortMode = SortMode.FREQUENCY,
                background = BackgroundPreset.MINT,
                wallpaperUri = null,
                dockPackages = listOf("com.a", "com.b"),
                dockInitialized = true,
            ),
            decoded,
        )
    }

    @Test
    fun versionSevenSettingsDecodeWithoutFolders() {
        val decoded = LauncherStateCodec.decodeSettings(
            "launcher-settings|7\ngridColumns=4\niconPackPackage=com.pack\nusageSource=SYSTEM",
        )
        assertTrue(decoded.folders.isEmpty())
        assertEquals("com.pack", decoded.iconPackPackage)
        assertEquals(UsageSource.SYSTEM, decoded.usageSource)
    }

    @Test
    fun malformedFoldersPayloadIsIgnoredOnDecode() {
        val decoded = LauncherStateCodec.decodeSettings(
            "launcher-settings|8\ngridColumns=4\nfolders=bad-entry;folder-1:%E5%B7%A5%E5%85%B7:com.a,com.b;folder-2:%20:com.c",
        )
        assertEquals(1, decoded.folders.size)
        assertEquals("folder-1", decoded.folders.first().id)
        assertEquals("工具", decoded.folders.first().name)
        assertEquals(listOf("com.a", "com.b"), decoded.folders.first().packages)
    }

    @Test
    fun versionSixSettingsDecodeWithoutIconPack() {
        val decoded = LauncherStateCodec.decodeSettings(
            "launcher-settings|6\ngridColumns=4\nusageSource=SYSTEM\niconShape=CIRCLE",
        )
        assertNull(decoded.iconPackPackage)
        assertEquals(UsageSource.SYSTEM, decoded.usageSource)
        assertEquals(IconShape.CIRCLE, decoded.iconShape)
    }

    @Test
    fun versionFiveSettingsDecodeWithoutUsageSource() {
        val decoded = LauncherStateCodec.decodeSettings(
            "launcher-settings|5\ngridColumns=4\niconShape=CIRCLE\nsortMode=FREQUENCY",
        )
        assertEquals(UsageSource.LOCAL, decoded.usageSource)
        assertEquals(IconShape.CIRCLE, decoded.iconShape)
        assertEquals(SortMode.FREQUENCY, decoded.sortMode)
    }

    @Test
    fun versionFourSettingsDecodeWithoutIconShape() {
        val decoded = LauncherStateCodec.decodeSettings(
            "launcher-settings|4\ngridColumns=4\niconSize=SMALL\nhiddenPackages=com.b\nrenamedApps=com.a=%E6%96%B0%E5%90%8D%E7%A7%B0",
        )
        assertEquals(IconShape.ROUNDED, decoded.iconShape)
        assertEquals(com.zenkit.launcher.domain.IconSize.SMALL, decoded.iconSize)
        assertEquals(setOf("com.b"), decoded.hiddenPackages)
        assertEquals(mapOf("com.a" to "新名称"), decoded.renamedApps)
    }

    @Test
    fun versionThreeSettingsDecodeWithoutHiddenPackages() {
        val decoded = LauncherStateCodec.decodeSettings(
            "launcher-settings|3\ngridColumns=5\nrenamedApps=com.a=%E6%96%B0%E5%90%8D%E7%A7%B0",
        )
        assertEquals(5, decoded.gridColumns)
        assertEquals(mapOf("com.a" to "新名称"), decoded.renamedApps)
        assertTrue(decoded.hiddenPackages.isEmpty())
    }

    @Test
    fun versionTwoSettingsDecodeWithoutRenamedApps() {
        val decoded = LauncherStateCodec.decodeSettings(
            "launcher-settings|2\ngridColumns=4\nbackground=AURORA\nwallpaperUri=\ndockPackages=\ndockInitialized=0",
        )
        assertEquals(LauncherSettings(), decoded)
    }

    @Test
    fun versionTwoSettingsWithoutWallpaperFieldDecodeToNull() {
        val decoded = LauncherStateCodec.decodeSettings(
            "launcher-settings|2\ngridColumns=4\nbackground=AURORA\nwallpaperUri=\ndockPackages=\ndockInitialized=0",
        )
        assertEquals(LauncherSettings(), decoded)
    }

    @Test
    fun missingOrUnknownFieldsFallBackToDefaults() {
        val decoded = LauncherStateCodec.decodeSettings(
            "launcher-settings|1\ngridColumns=abc\nthemeMode=NEON\niconSize=HUGE\nsortMode=OLD\nbackground=NOPE\ndockInitialized=0",
        )
        assertEquals(LauncherSettings(), decoded)
    }

    @Test
    fun outOfRangeValuesAreSanitizedOnDecode() {
        val decoded = LauncherStateCodec.decodeSettings(
            "launcher-settings|1\ngridColumns=42\niconSize=SMALL",
        )
        assertEquals(6, decoded.gridColumns)
        assertEquals(IconSize.SMALL, decoded.iconSize)
    }

    @Test
    fun nullWrongHeaderOrCorruptPayloadFallsBackToDefaults() {
        assertEquals(LauncherSettings(), LauncherStateCodec.decodeSettings(null))
        assertEquals(LauncherSettings(), LauncherStateCodec.decodeSettings(""))
        assertEquals(LauncherSettings(), LauncherStateCodec.decodeSettings("garbage"))
        assertEquals(LauncherSettings(), LauncherStateCodec.decodeSettings("launcher-settings|0\ngridColumns=5"))
    }

    @Test
    fun usageRoundTripIsDeterministicOrder() {
        val usage = mapOf(
            "com.z" to AppUsage(launchCount = 3, lastLaunchedAt = 300L),
            "com.a" to AppUsage(launchCount = 1, lastLaunchedAt = 100L),
        )
        val encoded = LauncherStateCodec.encodeUsage(usage)
        assertEquals("launcher-usage|1\ncom.a|1|100\ncom.z|3|300", encoded)
        assertEquals(usage, LauncherStateCodec.decodeUsage(encoded))
    }

    @Test
    fun usageDecoderSkipsMalformedLinesAndRejectsNegatives() {
        val raw = """
            launcher-usage|1
            com.ok|2|200
            broken-line
            com.bad|abc|100
            com.neg|-1|100
            com.negtime|1|-5
            |1|100
            com.later|4|400
        """.trimIndent()
        val decoded = LauncherStateCodec.decodeUsage(raw)
        assertEquals(
            mapOf(
                "com.ok" to AppUsage(2, 200L),
                "com.later" to AppUsage(4, 400L),
            ),
            decoded,
        )
    }

    @Test
    fun usageDecoderHandlesEmptyAndCorruptInput() {
        assertTrue(LauncherStateCodec.decodeUsage(null).isEmpty())
        assertTrue(LauncherStateCodec.decodeUsage("anything").isEmpty())
        assertEquals("launcher-usage|1", LauncherStateCodec.encodeUsage(emptyMap()))
    }
}
