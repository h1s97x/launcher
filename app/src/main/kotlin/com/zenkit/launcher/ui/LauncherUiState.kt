package com.zenkit.launcher.ui

import com.zenkit.launcher.domain.AppEntry
import com.zenkit.launcher.domain.AppFolder
import com.zenkit.launcher.domain.AppUsage
import com.zenkit.launcher.domain.IconPack
import com.zenkit.launcher.domain.LauncherSettings
import com.zenkit.launcher.domain.MAX_DOCK_ITEMS

/** 文件夹及其中可见应用的派生视图。 */
data class FolderSummary(
    val folder: AppFolder,
    val apps: List<AppEntry>,
)

data class LauncherUiState(
    val isLoading: Boolean = true,
    val apps: List<AppEntry> = emptyList(),
    val visibleApps: List<AppEntry> = emptyList(),
    val dockApps: List<AppEntry> = emptyList(),
    val hiddenApps: List<AppEntry> = emptyList(),
    val iconPacks: List<IconPack> = emptyList(),
    val folders: List<FolderSummary> = emptyList(),
    val openFolderId: String? = null,
    val openFolder: FolderSummary? = null,
    val folderPickerTarget: AppEntry? = null,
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
