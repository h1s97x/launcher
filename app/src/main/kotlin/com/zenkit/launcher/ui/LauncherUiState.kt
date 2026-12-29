package com.zenkit.launcher.ui

import com.zenkit.launcher.domain.AppEntry
import com.zenkit.launcher.domain.AppUsage
import com.zenkit.launcher.domain.LauncherSettings
import com.zenkit.launcher.domain.MAX_DOCK_ITEMS

data class LauncherUiState(
    val isLoading: Boolean = true,
    val apps: List<AppEntry> = emptyList(),
    val visibleApps: List<AppEntry> = emptyList(),
    val dockApps: List<AppEntry> = emptyList(),
    val hiddenApps: List<AppEntry> = emptyList(),
    val settings: LauncherSettings = LauncherSettings(),
    val usage: Map<String, AppUsage> = emptyMap(),
    val localUsage: Map<String, AppUsage> = emptyMap(),
    val systemUsage: Map<String, AppUsage>? = null,
    val systemUsageGranted: Boolean = false,
    val query: String = "",
    val screen: LauncherScreen = LauncherScreen.HOME,
    val selectedApp: AppEntry? = null,
    val renameTarget: AppEntry? = null,
    val message: LauncherMessage? = null,
    val messageId: Long = 0L,
) {
    val isDockFull: Boolean get() = settings.dockPackages.size >= MAX_DOCK_ITEMS
}
