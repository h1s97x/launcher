package com.zenkit.launcher.domain

const val MIN_GRID_COLUMNS = 4
const val MAX_GRID_COLUMNS = 6
const val MAX_DOCK_ITEMS = 5

data class LauncherSettings(
    val gridColumns: Int = 4,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val iconSize: IconSize = IconSize.MEDIUM,
    val sortMode: SortMode = SortMode.RECENT,
    val background: BackgroundPreset = BackgroundPreset.AURORA,
    val wallpaperUri: String? = null,
    val dockPackages: List<String> = emptyList(),
    val dockInitialized: Boolean = false,
) {
    /** 收敛越界值与非法底栏列表，持久化与运行态共用同一套规则。 */
    fun sanitized(): LauncherSettings = copy(
        gridColumns = gridColumns.coerceIn(MIN_GRID_COLUMNS, MAX_GRID_COLUMNS),
        wallpaperUri = wallpaperUri?.trim()?.takeIf { it.isNotEmpty() },
        dockPackages = dockPackages
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .take(MAX_DOCK_ITEMS),
    )
}
