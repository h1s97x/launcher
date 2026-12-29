package com.zenkit.launcher.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.zenkit.launcher.apps.AppRepository
import com.zenkit.launcher.apps.UsageStatsRepository
import com.zenkit.launcher.data.LauncherBackupCodec
import com.zenkit.launcher.data.LauncherStore
import com.zenkit.launcher.domain.AppEntry
import com.zenkit.launcher.domain.AppFolder
import com.zenkit.launcher.domain.DEFAULT_FOLDER_NAME
import com.zenkit.launcher.domain.MAX_FOLDER_APPS
import com.zenkit.launcher.domain.MAX_FOLDER_NAME_LENGTH
import com.zenkit.launcher.domain.AppSorter
import com.zenkit.launcher.domain.AppUsage
import com.zenkit.launcher.domain.BackgroundPreset
import com.zenkit.launcher.domain.DockDefaults
import com.zenkit.launcher.domain.IconPack
import com.zenkit.launcher.domain.IconShape
import com.zenkit.launcher.domain.IconSize
import com.zenkit.launcher.domain.LauncherSettings
import com.zenkit.launcher.domain.MAX_APP_LABEL_LENGTH
import com.zenkit.launcher.domain.MAX_DOCK_ITEMS
import com.zenkit.launcher.domain.SortMode
import com.zenkit.launcher.domain.ThemeMode
import com.zenkit.launcher.domain.UsageSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * 桌面状态机：同步、无 Android 框架依赖，JVM 单测可直接驱动。
 * 应用列表刷新、搜索/排序派生、底栏固定、设置持久化与启动统计都在这里完成。
 */
class LauncherViewModel(
    private val repository: AppRepository,
    private val store: LauncherStore,
    private val clock: () -> Long = { System.currentTimeMillis() },
    private val systemUsage: UsageStatsRepository? = null,
) : ViewModel() {
    private val _uiState = MutableStateFlow(LauncherUiState())
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    init {
        val settings = store.loadSettings().sanitized()
        val usage = store.loadUsage()
        _uiState.value = LauncherUiState(settings = settings, usage = usage, localUsage = usage)
        refreshApps()
    }

    /** 重新扫描已安装应用；首次进入时初始化底栏，卸载后清理失效的底栏项。 */
    fun refreshApps() {
        val state = _uiState.value
        var settings = state.settings
        val iconPacks = runCatching { repository.iconPacks() }.getOrDefault(emptyList())
        if (settings.iconPackPackage != null && iconPacks.none { it.packageName == settings.iconPackPackage }) {
            settings = settings.copy(iconPackPackage = null)
            store.saveSettings(settings)
        }
        repository.setIconPack(settings.iconPackPackage)
        val loaded = runCatching { repository.loadApps() }
            .getOrDefault(emptyList())
            .sortedWith(compareBy<AppEntry> { it.packageName }.thenBy { it.activityName })
        val installed = loaded.map { it.packageName }.toSet()
        if (!settings.dockInitialized && loaded.isNotEmpty()) {
            settings = settings.copy(
                dockPackages = DockDefaults.pickDefaults(loaded, DEFAULT_DOCK_LIMIT),
                dockInitialized = true,
            ).sanitized()
            store.saveSettings(settings)
        } else {
            val pruned = settings.dockPackages.filter { it in installed }
            if (pruned.size != settings.dockPackages.size) {
                settings = settings.copy(dockPackages = pruned)
                store.saveSettings(settings)
            }
        }
        val prunedRenames = settings.renamedApps.filterKeys { it in installed }
        if (prunedRenames != settings.renamedApps) {
            settings = settings.copy(renamedApps = prunedRenames)
            store.saveSettings(settings)
        }
        val prunedHidden = settings.hiddenPackages.filter { it in installed }.toSet()
        if (prunedHidden != settings.hiddenPackages) {
            settings = settings.copy(hiddenPackages = prunedHidden)
            store.saveSettings(settings)
        }
        val prunedFolders = pruneFolders(settings.folders, installed)
        if (prunedFolders != settings.folders) {
            settings = settings.copy(folders = prunedFolders)
            store.saveSettings(settings)
        }
        val selected = state.selectedApp?.let { old -> loaded.firstOrNull { it.key == old.key } }
        _uiState.value = state.copy(
            isLoading = false,
            apps = loaded,
            settings = settings,
            iconPacks = iconPacks,
            selectedApp = selected,
            renameTarget = state.renameTarget?.let { old -> loaded.firstOrNull { it.key == old.key } },
            folderPickerTarget = state.folderPickerTarget?.let { old -> loaded.firstOrNull { it.key == old.key } },
        ).withDerived()
        reloadUsage()
    }

    fun launchApp(app: AppEntry) {
        if (!repository.launch(app)) {
            showMessage(LauncherMessage.LAUNCH_FAILED)
            return
        }
        val usage = _uiState.value.localUsage.toMutableMap()
        usage[app.packageName] = (usage[app.packageName] ?: AppUsage()).recordedLaunch(clock())
        store.saveUsage(usage)
        _uiState.update {
            it.copy(
                localUsage = usage,
                usage = it.systemUsage ?: usage,
                query = "",
                selectedApp = null,
                openFolderId = null,
            ).withDerived()
        }
    }

    fun openAppInfo(app: AppEntry) {
        val ok = repository.openAppInfo(app.packageName)
        _uiState.update { it.copy(selectedApp = null) }
        if (!ok) showMessage(LauncherMessage.OPEN_INFO_FAILED)
    }

    fun uninstallApp(app: AppEntry) {
        val ok = repository.uninstall(app.packageName)
        _uiState.update { it.copy(selectedApp = null) }
        if (!ok) showMessage(LauncherMessage.UNINSTALL_FAILED)
    }

    fun openAppActions(app: AppEntry) {
        _uiState.update { it.copy(selectedApp = app) }
    }

    fun dismissAppActions() {
        _uiState.update { it.copy(selectedApp = null) }
    }

    fun requestRename(app: AppEntry) {
        _uiState.update { it.copy(selectedApp = null, renameTarget = app) }
    }

    fun cancelRename() {
        _uiState.update { it.copy(renameTarget = null) }
    }

    /** 隐藏应用：从桌面网格与底栏移除，可在设置的应用管理里恢复。 */
    fun hideApp(packageName: String) {
        updateSettings { it.copy(hiddenPackages = it.hiddenPackages + packageName) }
        _uiState.update { it.copy(selectedApp = null, renameTarget = null) }
    }

    fun unhideApp(packageName: String) {
        updateSettings { it.copy(hiddenPackages = it.hiddenPackages - packageName) }
    }

    /** 重命名应用；留空或改回原名称时移除自定义名称。 */
    fun renameApp(packageName: String, newLabel: String) {
        val base = _uiState.value.apps.firstOrNull { it.packageName == packageName } ?: return
        val label = newLabel.trim().take(MAX_APP_LABEL_LENGTH)
        updateSettings { current ->
            val next = current.renamedApps.toMutableMap()
            if (label.isEmpty() || label == base.label) {
                next.remove(packageName)
            } else {
                next[packageName] = label
            }
            current.copy(renamedApps = next)
        }
        _uiState.update { it.copy(renameTarget = null, selectedApp = null) }
    }

    /** 打开「移入文件夹」选择框。 */
    fun requestMoveToFolder(app: AppEntry) {
        _uiState.update { it.copy(selectedApp = null, renameTarget = null, folderPickerTarget = app) }
    }

    fun dismissFolderPicker() {
        _uiState.update { it.copy(folderPickerTarget = null) }
    }

    /** 把应用移入已有文件夹（从其他文件夹移除后追加到目标文件夹）。 */
    fun addAppToFolder(packageName: String, folderId: String) {
        if (_uiState.value.settings.folders.none { it.id == folderId }) return
        updateSettings { current ->
            val folders = current.folders.map { folder ->
                when {
                    folder.id == folderId -> {
                        val next = (folder.packages - packageName) + packageName
                        folder.copy(packages = next.take(MAX_FOLDER_APPS))
                    }
                    packageName in folder.packages -> folder.copy(packages = folder.packages - packageName)
                    else -> folder
                }
            }
            current.copy(folders = folders)
        }
        _uiState.update { it.copy(folderPickerTarget = null) }
    }

    /** 新建文件夹并把应用移入其中。 */
    fun createFolderWithApp(packageName: String, name: String) {
        val folderName = name.trim().take(MAX_FOLDER_NAME_LENGTH).ifEmpty { DEFAULT_FOLDER_NAME }
        val existing = _uiState.value.settings.folders
        val id = generateFolderId(existing.map { it.id }.toSet())
        updateSettings { current ->
            val folders = current.folders.map { folder ->
                if (packageName in folder.packages) folder.copy(packages = folder.packages - packageName) else folder
            } + AppFolder(id = id, name = folderName, packages = listOf(packageName))
            current.copy(folders = folders)
        }
        _uiState.update { it.copy(folderPickerTarget = null) }
    }

    /** 从所在文件夹移出应用到桌面网格；文件夹变空时自动移除。 */
    fun removeAppFromFolder(packageName: String) {
        updateSettings { current ->
            val folders = current.folders.mapNotNull { folder ->
                if (packageName !in folder.packages) {
                    folder
                } else {
                    val remaining = folder.packages - packageName
                    if (remaining.isEmpty()) null else folder.copy(packages = remaining)
                }
            }
            current.copy(folders = folders)
        }
        _uiState.update { it.copy(selectedApp = null) }
    }

    /** 解散文件夹：其中应用全部回到桌面网格。 */
    fun deleteFolder(folderId: String) {
        updateSettings { current ->
            current.copy(folders = current.folders.filterNot { it.id == folderId })
        }
        _uiState.update {
            it.copy(
                selectedApp = null,
                openFolderId = if (it.openFolderId == folderId) null else it.openFolderId,
            ).withDerived()
        }
    }

    fun openFolder(folderId: String) {
        _uiState.update { it.copy(openFolderId = folderId, selectedApp = null, renameTarget = null).withDerived() }
    }

    fun closeFolder() {
        _uiState.update { it.copy(openFolderId = null, selectedApp = null, renameTarget = null).withDerived() }
    }

    fun setQuery(query: String) {
        if (_uiState.value.query == query) return
        _uiState.update { it.copy(query = query).withDerived() }
    }

    fun navigateToSettings() {
        _uiState.update { it.copy(screen = LauncherScreen.SETTINGS, selectedApp = null) }
    }

    fun navigateHome() {
        _uiState.update { it.copy(screen = LauncherScreen.HOME) }
    }

    fun setThemeMode(mode: ThemeMode) = updateSettings { it.copy(themeMode = mode) }

    fun setGridColumns(columns: Int) = updateSettings { it.copy(gridColumns = columns) }

    fun setIconSize(size: IconSize) = updateSettings { it.copy(iconSize = size) }

    fun setIconShape(shape: IconShape) = updateSettings { it.copy(iconShape = shape) }

    /** 切换图标包；传 null 或未安装的包时回退系统默认图标，并重新加载应用图标。 */
    fun setIconPack(packageName: String?) {
        val valid = packageName?.trim()?.takeIf { pkg -> _uiState.value.iconPacks.any { it.packageName == pkg } }
        updateSettings { it.copy(iconPackPackage = valid) }
        refreshApps()
    }

    fun setSortMode(mode: SortMode) = updateSettings { it.copy(sortMode = mode) }

    /** 切换使用统计来源；选系统统计但未授权时回退本地统计并提示。 */
    fun setUsageSource(source: UsageSource) {
        updateSettings { it.copy(usageSource = source) }
        reloadUsage(showMissing = source == UsageSource.SYSTEM)
    }

    fun setBackground(preset: BackgroundPreset) =
        updateSettings { it.copy(background = preset, wallpaperUri = null) }

    fun setWallpaper(uri: String?) = updateSettings { it.copy(wallpaperUri = uri) }

    fun reportWallpaperFailed() = showMessage(LauncherMessage.WALLPAPER_FAILED)

    /** 导出当前设置与使用统计为本地备份文本。 */
    fun exportBackup(): String {
        val state = _uiState.value
        return LauncherBackupCodec.encode(state.settings, state.usage)
    }

    fun reportBackupExported(success: Boolean) {
        showMessage(if (success) LauncherMessage.BACKUP_EXPORTED else LauncherMessage.BACKUP_EXPORT_FAILED)
    }

    /** 从备份文本恢复设置与使用统计；格式无效或损坏时保持原状态并提示。 */
    fun importBackup(raw: String?): Boolean {
        val backup = LauncherBackupCodec.decode(raw)
        if (backup == null) {
            showMessage(LauncherMessage.BACKUP_INVALID)
            return false
        }
        val settings = backup.settings.sanitized()
        store.saveSettings(settings)
        store.saveUsage(backup.usage)
        _uiState.update {
            it.copy(
                settings = settings,
                usage = backup.usage,
                localUsage = backup.usage,
                systemUsage = null,
                systemUsageGranted = false,
                query = "",
                selectedApp = null,
                renameTarget = null,
            ).withDerived()
        }
        refreshApps()
        showMessage(LauncherMessage.BACKUP_IMPORTED)
        return true
    }

    fun toggleDock(packageName: String) {
        val current = _uiState.value.settings.dockPackages
        val updated = if (packageName in current) {
            current - packageName
        } else {
            if (current.size >= MAX_DOCK_ITEMS) {
                _uiState.update { it.copy(selectedApp = null) }
                showMessage(LauncherMessage.DOCK_FULL)
                return
            }
            current + packageName
        }
        updateSettings { it.copy(dockPackages = updated, dockInitialized = true) }
        _uiState.update { it.copy(selectedApp = null) }
    }

    fun dismissMessage(messageId: Long) {
        _uiState.update { state ->
            if (state.messageId == messageId) state.copy(message = null) else state
        }
    }

    private fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        val updated = transform(_uiState.value.settings).sanitized()
        if (updated == _uiState.value.settings) return
        store.saveSettings(updated)
        _uiState.update { it.copy(settings = updated).withDerived() }
    }

    private fun LauncherUiState.withDerived(): LauncherUiState {
        val displayApps = apps.map { app ->
            settings.renamedApps[app.packageName]?.let { custom -> app.copy(label = custom) } ?: app
        }
        val shownApps = displayApps.filter { it.packageName !in settings.hiddenPackages }
        val dockApps = settings.dockPackages.mapNotNull { pkg -> shownApps.firstOrNull { it.packageName == pkg } }
        val assignedPackages = settings.folders.flatMap { it.packages }.toSet()
        val folderSummaries = if (query.isBlank()) {
            settings.folders.mapNotNull { folder ->
                val apps = folder.packages.mapNotNull { pkg -> shownApps.firstOrNull { it.packageName == pkg } }
                if (apps.isEmpty()) null else FolderSummary(folder = folder, apps = apps)
            }
        } else {
            emptyList()
        }
        val gridCandidates = if (query.isBlank()) {
            shownApps.filter { it.packageName !in assignedPackages }
        } else {
            shownApps
        }
        val visible = AppSorter.sort(AppSorter.filter(gridCandidates, query), settings.sortMode, usage)
        val hidden = displayApps
            .filter { it.packageName in settings.hiddenPackages }
            .sortedBy { it.label.lowercase() }
        val openFolder = folderSummaries.firstOrNull { it.folder.id == openFolderId }
        return copy(
            dockApps = dockApps,
            visibleApps = visible,
            hiddenApps = hidden,
            folders = folderSummaries,
            openFolder = openFolder,
        )
    }

    private fun generateFolderId(existing: Set<String>): String {
        val base = "folder-${clock()}"
        if (base !in existing) return base
        var suffix = 1
        while ("$base-$suffix" in existing) suffix += 1
        return "$base-$suffix"
    }

    /** 卸载应用后清理文件夹成员，文件夹变空则一并移除。 */
    private fun pruneFolders(folders: List<AppFolder>, installed: Set<String>): List<AppFolder> =
        folders.mapNotNull { folder ->
            val kept = folder.packages.filter { it in installed }
            if (kept.isEmpty()) null else folder.copy(packages = kept)
        }

    /** 按当前设置解析生效的使用统计：系统来源且已授权时用系统统计，否则回退本地统计。 */
    private fun reloadUsage(showMissing: Boolean = false) {
        val state = _uiState.value
        val source = state.settings.usageSource
        var granted = false
        var stats: Map<String, AppUsage>? = null
        val repository = systemUsage
        if (source == UsageSource.SYSTEM && repository != null) {
            granted = runCatching { repository.isPermissionGranted() }.getOrDefault(false)
            if (granted) {
                stats = runCatching { repository.loadUsage() }.getOrElse { emptyMap() }
            }
        }
        val effective = stats ?: state.localUsage
        _uiState.update {
            it.copy(
                systemUsage = stats,
                systemUsageGranted = granted,
                usage = effective,
            ).withDerived()
        }
        if (showMissing && source == UsageSource.SYSTEM && !granted) {
            showMessage(LauncherMessage.USAGE_PERMISSION_MISSING)
        }
    }

    private fun showMessage(message: LauncherMessage) {
        _uiState.update { it.copy(message = message, messageId = it.messageId + 1) }
    }

    companion object {
        const val DEFAULT_DOCK_LIMIT = 4

        fun factory(
            repository: AppRepository,
            store: LauncherStore,
            systemUsage: UsageStatsRepository? = null,
        ): ViewModelProvider.Factory =
            viewModelFactory {
                initializer { LauncherViewModel(repository, store, systemUsage = systemUsage) }
            }
    }
}
