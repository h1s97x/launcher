package com.zenkit.launcher.domain

const val MIN_GRID_COLUMNS = 4
const val MAX_GRID_COLUMNS = 6
const val MAX_DOCK_ITEMS = 5
const val MAX_APP_LABEL_LENGTH = 40

data class LauncherSettings(
    val gridColumns: Int = 4,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val iconSize: IconSize = IconSize.MEDIUM,
    val iconShape: IconShape = IconShape.ROUNDED,
    val iconPackPackage: String? = null,
    val sortMode: SortMode = SortMode.RECENT,
    val usageSource: UsageSource = UsageSource.LOCAL,
    val background: BackgroundPreset = BackgroundPreset.AURORA,
    val wallpaperUri: String? = null,
    val dockPackages: List<String> = emptyList(),
    val dockInitialized: Boolean = false,
    val renamedApps: Map<String, String> = emptyMap(),
    val hiddenPackages: Set<String> = emptySet(),
    val folders: List<AppFolder> = emptyList(),
) {
    /** 收敛越界值与非法底栏列表，持久化与运行态共用同一套规则。 */
    fun sanitized(): LauncherSettings = copy(
        gridColumns = gridColumns.coerceIn(MIN_GRID_COLUMNS, MAX_GRID_COLUMNS),
        iconPackPackage = iconPackPackage?.trim()?.takeIf { it.isNotEmpty() },
        wallpaperUri = wallpaperUri?.trim()?.takeIf { it.isNotEmpty() },
        dockPackages = dockPackages
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .take(MAX_DOCK_ITEMS),
        renamedApps = renamedApps.entries.mapNotNull { (packageName, label) ->
            val pkg = packageName.trim()
            val name = label.trim().take(MAX_APP_LABEL_LENGTH)
            if (pkg.isEmpty() || name.isEmpty()) null else pkg to name
        }.toMap(),
        hiddenPackages = hiddenPackages.map { it.trim() }.filter { it.isNotEmpty() }.toSet(),
        folders = sanitizeFolders(folders),
    )

    private fun sanitizeFolders(source: List<AppFolder>): List<AppFolder> {
        val assigned = HashSet<String>()
        val result = ArrayList<AppFolder>()
        for (folder in source) {
            val id = folder.id.trim()
            val name = folder.name.trim().take(MAX_FOLDER_NAME_LENGTH)
            if (id.isEmpty() || name.isEmpty()) continue
            if (result.any { it.id == id }) continue
            val packages = folder.packages
                .map { it.trim() }
                .filter { it.isNotEmpty() && assigned.add(it) }
                .take(MAX_FOLDER_APPS)
            if (packages.isEmpty()) continue
            result += AppFolder(id = id, name = name, packages = packages)
        }
        return result
    }
}
