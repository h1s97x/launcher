package com.zenkit.launcher.data

import com.zenkit.launcher.domain.AppUsage
import com.zenkit.launcher.domain.LauncherSettings

interface LauncherStore {
    fun loadSettings(): LauncherSettings
    fun saveSettings(settings: LauncherSettings)
    fun loadUsage(): Map<String, AppUsage>
    fun saveUsage(usage: Map<String, AppUsage>)
}
