package com.zenkit.launcher.data

import android.content.Context
import com.zenkit.launcher.domain.AppUsage
import com.zenkit.launcher.domain.LauncherSettings

class PreferencesLauncherStore(private val keyValues: KeyValueStore) : LauncherStore {
    override fun loadSettings(): LauncherSettings =
        LauncherStateCodec.decodeSettings(keyValues.getString(KEY_SETTINGS))

    override fun saveSettings(settings: LauncherSettings) {
        keyValues.putString(KEY_SETTINGS, LauncherStateCodec.encodeSettings(settings))
    }

    override fun loadUsage(): Map<String, AppUsage> =
        LauncherStateCodec.decodeUsage(keyValues.getString(KEY_USAGE))

    override fun saveUsage(usage: Map<String, AppUsage>) {
        keyValues.putString(KEY_USAGE, LauncherStateCodec.encodeUsage(usage))
    }

    companion object {
        const val KEY_SETTINGS = "settings_v1"
        const val KEY_USAGE = "usage_v1"

        fun create(context: Context): PreferencesLauncherStore =
            PreferencesLauncherStore(SharedPreferencesStore.create(context))
    }
}
