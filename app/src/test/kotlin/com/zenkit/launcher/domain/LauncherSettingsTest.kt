package com.zenkit.launcher.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class LauncherSettingsTest {
    @Test
    fun defaultsMatchProductBaseline() {
        val settings = LauncherSettings()
        assertEquals(4, settings.gridColumns)
        assertEquals(ThemeMode.SYSTEM, settings.themeMode)
        assertEquals(IconSize.MEDIUM, settings.iconSize)
        assertEquals(IconShape.ROUNDED, settings.iconShape)
        assertEquals(SortMode.RECENT, settings.sortMode)
        assertEquals(BackgroundPreset.AURORA, settings.background)
        assertEquals(null, settings.wallpaperUri)
        assertEquals(emptyList(), settings.dockPackages)
        assertEquals(false, settings.dockInitialized)
        assertEquals(emptyMap(), settings.renamedApps)
        assertEquals(emptySet(), settings.hiddenPackages)
    }

    @Test
    fun sanitizedTrimsWallpaperUriAndClearsBlank() {
        assertEquals("content://wallpaper/1", LauncherSettings(wallpaperUri = "  content://wallpaper/1  ").sanitized().wallpaperUri)
        assertEquals(null, LauncherSettings(wallpaperUri = "   ").sanitized().wallpaperUri)
        assertEquals(null, LauncherSettings(wallpaperUri = "").sanitized().wallpaperUri)
    }

    @Test
    fun sanitizedClampsGridColumnsIntoRange() {
        assertEquals(MIN_GRID_COLUMNS, LauncherSettings(gridColumns = 1).sanitized().gridColumns)
        assertEquals(MAX_GRID_COLUMNS, LauncherSettings(gridColumns = 99).sanitized().gridColumns)
        assertEquals(5, LauncherSettings(gridColumns = 5).sanitized().gridColumns)
    }

    @Test
    fun sanitizedCleansRenamedApps() {
        val cleaned = LauncherSettings(
            renamedApps = mapOf(
                " com.a " to "  新名称  ",
                "com.blank" to "   ",
                "" to "无效",
                "com.long" to "x".repeat(80),
            ),
        ).sanitized().renamedApps
        assertEquals(setOf("com.a", "com.long"), cleaned.keys)
        assertEquals("新名称", cleaned["com.a"])
        assertEquals(MAX_APP_LABEL_LENGTH, cleaned["com.long"]?.length)
    }

    @Test
    fun sanitizedCleansHiddenPackages() {
        val cleaned = LauncherSettings(
            hiddenPackages = setOf(" com.a ", "", "   ", "com.b"),
        ).sanitized().hiddenPackages
        assertEquals(setOf("com.a", "com.b"), cleaned)
    }

    @Test
    fun sanitizedCleansDockPackages() {
        val raw = LauncherSettings(
            dockPackages = listOf(" a ", "", "  ", "b", "a", "c", "d", "e", "f"),
        ).sanitized()
        assertEquals(listOf("a", "b", "c", "d", "e"), raw.dockPackages)
        assertEquals(MAX_DOCK_ITEMS, raw.dockPackages.size)
    }
}
