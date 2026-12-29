package com.zenkit.launcher.data

import com.zenkit.launcher.domain.AppUsage
import com.zenkit.launcher.domain.BackgroundPreset
import com.zenkit.launcher.domain.IconSize
import com.zenkit.launcher.domain.LauncherSettings
import com.zenkit.launcher.domain.SortMode
import com.zenkit.launcher.domain.ThemeMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PreferencesLauncherStoreTest {
    private class InMemoryKeyValueStore : KeyValueStore {
        val data = mutableMapOf<String, String>()
        override fun getString(key: String): String? = data[key]
        override fun putString(key: String, value: String) {
            data[key] = value
        }
    }

    @Test
    fun emptyStoreReturnsDefaults() {
        val store = PreferencesLauncherStore(InMemoryKeyValueStore())
        assertEquals(LauncherSettings(), store.loadSettings())
        assertEquals(emptyMap(), store.loadUsage())
    }

    @Test
    fun savedSettingsAndUsageSurviveReload() {
        val backing = InMemoryKeyValueStore()
        val store = PreferencesLauncherStore(backing)
        val settings = LauncherSettings(
            gridColumns = 5,
            themeMode = ThemeMode.LIGHT,
            iconSize = IconSize.SMALL,
            sortMode = SortMode.NAME,
            background = BackgroundPreset.MINT,
            wallpaperUri = "content://media/external/images/media/42",
            dockPackages = listOf("com.android.settings"),
            dockInitialized = true,
        )
        val usage = mapOf("com.android.settings" to AppUsage(launchCount = 2, lastLaunchedAt = 123L))
        store.saveSettings(settings)
        store.saveUsage(usage)

        val reloaded = PreferencesLauncherStore(backing)
        assertEquals(settings, reloaded.loadSettings())
        assertEquals(usage, reloaded.loadUsage())
        assertEquals(true, PreferencesLauncherStore.KEY_SETTINGS in backing.data)
        assertEquals(true, PreferencesLauncherStore.KEY_USAGE in backing.data)
        assertNull(backing.data["missing"])
    }
}
