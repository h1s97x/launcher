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
        assertEquals(SortMode.RECENT, settings.sortMode)
        assertEquals(BackgroundPreset.AURORA, settings.background)
        assertEquals(emptyList(), settings.dockPackages)
        assertEquals(false, settings.dockInitialized)
    }

    @Test
    fun sanitizedClampsGridColumnsIntoRange() {
        assertEquals(MIN_GRID_COLUMNS, LauncherSettings(gridColumns = 1).sanitized().gridColumns)
        assertEquals(MAX_GRID_COLUMNS, LauncherSettings(gridColumns = 99).sanitized().gridColumns)
        assertEquals(5, LauncherSettings(gridColumns = 5).sanitized().gridColumns)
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
