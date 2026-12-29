package com.zenkit.launcher.ui

import com.zenkit.launcher.apps.AppRepository
import com.zenkit.launcher.apps.UsageStatsRepository
import com.zenkit.launcher.data.LauncherBackupCodec
import com.zenkit.launcher.data.LauncherStore
import com.zenkit.launcher.domain.AppEntry
import com.zenkit.launcher.domain.AppFolder
import com.zenkit.launcher.domain.AppUsage
import com.zenkit.launcher.domain.BackgroundPreset
import com.zenkit.launcher.domain.IconPack
import com.zenkit.launcher.domain.IconShape
import com.zenkit.launcher.domain.IconSize
import com.zenkit.launcher.domain.LauncherSettings
import com.zenkit.launcher.domain.MAX_APP_LABEL_LENGTH
import com.zenkit.launcher.domain.SortMode
import com.zenkit.launcher.domain.ThemeMode
import com.zenkit.launcher.domain.UsageSource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LauncherViewModelTest {
    private class FakeRepository(var apps: List<AppEntry>) : AppRepository {
        val launched = mutableListOf<AppEntry>()
        val infoOpened = mutableListOf<String>()
        val uninstalled = mutableListOf<String>()
        var launchResult = true
        var infoResult = true
        var uninstallResult = true
        var packs: List<IconPack> = emptyList()
        val appliedIconPacks = mutableListOf<String?>()

        override fun loadApps(): List<AppEntry> = apps

        override fun iconPacks(): List<IconPack> = packs

        override fun setIconPack(packageName: String?) {
            appliedIconPacks += packageName
        }
        override fun launch(app: AppEntry): Boolean {
            launched += app
            return launchResult
        }

        override fun openAppInfo(packageName: String): Boolean {
            infoOpened += packageName
            return infoResult
        }

        override fun uninstall(packageName: String): Boolean {
            uninstalled += packageName
            return uninstallResult
        }
    }

    private class InMemoryStore(
        var settings: LauncherSettings = LauncherSettings(),
        var usage: Map<String, AppUsage> = emptyMap(),
    ) : LauncherStore {
        override fun loadSettings(): LauncherSettings = settings
        override fun saveSettings(settings: LauncherSettings) {
            this.settings = settings
        }

        override fun loadUsage(): Map<String, AppUsage> = usage
        override fun saveUsage(usage: Map<String, AppUsage>) {
            this.usage = usage
        }
    }

    private class FakeUsageStatsRepository(
        var granted: Boolean = true,
        var stats: Map<String, AppUsage> = emptyMap(),
    ) : UsageStatsRepository {
        override fun isPermissionGranted(): Boolean = granted
        override fun loadUsage(): Map<String, AppUsage> = stats
    }

    private val settingsApp = AppEntry("com.android.settings", "com.android.settings.Settings", "设置")
    private val dialer = AppEntry("com.android.dialer", "com.android.dialer.Main", "电话")
    private val camera = AppEntry("com.android.camera", "com.android.camera.Main", "相机")

    private fun viewModel(
        repo: FakeRepository = FakeRepository(listOf(camera, settingsApp, dialer)),
        store: InMemoryStore = InMemoryStore(),
        clock: () -> Long = { 1_000L },
        systemUsage: UsageStatsRepository? = null,
    ) = LauncherViewModel(repo, store, clock, systemUsage)

    @Test
    fun initialLoadPopulatesAppsAndInitializesDockOnce() {
        val store = InMemoryStore()
        val vm = viewModel(store = store)
        val state = vm.uiState.value
        assertFalse(state.isLoading)
        assertEquals(3, state.apps.size)
        assertEquals(3, state.visibleApps.size)
        assertEquals(3, state.dockApps.size)
        assertEquals(
            listOf("com.android.dialer", "com.android.camera", "com.android.settings"),
            state.dockApps.map { it.packageName },
        )
        assertTrue(state.settings.dockInitialized)
        assertTrue(store.settings.dockInitialized)
    }

    @Test
    fun refreshPrunesUninstalledDockPackages() {
        val repo = FakeRepository(listOf(camera, settingsApp, dialer))
        val vm = viewModel(repo)
        val before = vm.uiState.value.settings.dockPackages
        val removed = before.first()
        repo.apps = repo.apps.filter { it.packageName != removed }
        vm.refreshApps()
        val state = vm.uiState.value
        assertFalse(state.settings.dockPackages.contains(removed))
        assertEquals(before.drop(1), state.settings.dockPackages)
        assertEquals(before.drop(1), state.dockApps.map { it.packageName })
    }

    @Test
    fun queryFiltersVisibleAppsAndClearRestores() {
        val vm = viewModel()
        vm.setQuery("电")
        assertEquals(listOf("电话"), vm.uiState.value.visibleApps.map { it.label })
        vm.setQuery("")
        assertEquals(3, vm.uiState.value.visibleApps.size)
    }

    @Test
    fun launchRecordsUsageAndPromotesAppInRecentOrder() {
        var now = 5_000L
        val repo = FakeRepository(listOf(camera, settingsApp, dialer))
        val store = InMemoryStore()
        val vm = viewModel(repo, store, clock = { now })
        vm.setQuery("相")
        vm.launchApp(camera)
        val state = vm.uiState.value
        assertEquals(listOf(camera), repo.launched)
        assertEquals("", state.query)
        assertEquals(AppUsage(launchCount = 1, lastLaunchedAt = 5_000L), state.usage["com.android.camera"])
        assertEquals("相机", state.visibleApps.first().label)
        assertEquals(AppUsage(launchCount = 1, lastLaunchedAt = 5_000L), store.usage["com.android.camera"])

        now = 9_000L
        vm.launchApp(camera)
        assertEquals(2, vm.uiState.value.usage["com.android.camera"]?.launchCount)
        assertEquals(9_000L, vm.uiState.value.usage["com.android.camera"]?.lastLaunchedAt)
    }

    @Test
    fun failedLaunchReportsMessageWithoutRecordingUsage() {
        val repo = FakeRepository(listOf(camera, settingsApp, dialer)).apply { launchResult = false }
        val vm = viewModel(repo)
        vm.launchApp(camera)
        val state = vm.uiState.value
        assertEquals(LauncherMessage.LAUNCH_FAILED, state.message)
        assertEquals(1L, state.messageId)
        assertTrue(state.usage.isEmpty())

        vm.dismissMessage(1L)
        assertNull(vm.uiState.value.message)
    }

    @Test
    fun longPressActionsOpenInfoAndUninstallAndClearSelection() {
        val repo = FakeRepository(listOf(camera, settingsApp, dialer))
        val vm = viewModel(repo)
        vm.openAppActions(camera)
        assertEquals(camera, vm.uiState.value.selectedApp)
        vm.openAppInfo(camera)
        assertEquals(listOf("com.android.camera"), repo.infoOpened)
        assertNull(vm.uiState.value.selectedApp)

        vm.openAppActions(camera)
        vm.uninstallApp(camera)
        assertEquals(listOf("com.android.camera"), repo.uninstalled)
        assertNull(vm.uiState.value.selectedApp)
    }

    @Test
    fun failedInfoAndUninstallReportMessages() {
        val repo = FakeRepository(listOf(camera, settingsApp, dialer)).apply {
            infoResult = false
            uninstallResult = false
        }
        val vm = viewModel(repo)
        vm.openAppInfo(camera)
        assertEquals(LauncherMessage.OPEN_INFO_FAILED, vm.uiState.value.message)
        vm.uninstallApp(camera)
        assertEquals(LauncherMessage.UNINSTALL_FAILED, vm.uiState.value.message)
        assertEquals(2L, vm.uiState.value.messageId)
    }

    @Test
    fun toggleDockPinsUnpinsAndRespectsCapacity() {
        val apps = (1..6).map { AppEntry("com.app$it", "com.app$it.Main", "应用$it") }
        val repo = FakeRepository(apps)
        val vm = viewModel(repo)
        // 默认底栏已固定 4 个，再固定 1 个到上限 5 个。
        val initial = vm.uiState.value.settings.dockPackages
        assertEquals(4, initial.size)
        val fifth = apps.first { it.packageName !in initial }
        vm.toggleDock(fifth.packageName)
        assertEquals(5, vm.uiState.value.settings.dockPackages.size)
        assertTrue(vm.uiState.value.isDockFull)

        val sixth = apps.first { it.packageName !in vm.uiState.value.settings.dockPackages }
        vm.toggleDock(sixth.packageName)
        assertEquals(LauncherMessage.DOCK_FULL, vm.uiState.value.message)
        assertEquals(5, vm.uiState.value.settings.dockPackages.size)

        vm.toggleDock(fifth.packageName)
        assertEquals(4, vm.uiState.value.settings.dockPackages.size)
        assertFalse(vm.uiState.value.isDockFull)
        assertEquals(initial, vm.uiState.value.settings.dockPackages)
    }

    @Test
    fun settingsChangesPersistAndUpdateDerivedState() {
        val store = InMemoryStore()
        val vm = viewModel(store = store)
        vm.setGridColumns(99)
        vm.setIconSize(IconSize.LARGE)
        vm.setIconShape(IconShape.CIRCLE)
        vm.setSortMode(SortMode.FREQUENCY)
        vm.setBackground(BackgroundPreset.VIOLET)
        vm.setThemeMode(ThemeMode.DARK)
        val saved = store.settings
        assertEquals(6, saved.gridColumns)
        assertEquals(IconSize.LARGE, saved.iconSize)
        assertEquals(IconShape.CIRCLE, saved.iconShape)
        assertEquals(SortMode.FREQUENCY, saved.sortMode)
        assertEquals(BackgroundPreset.VIOLET, saved.background)
        assertEquals(ThemeMode.DARK, saved.themeMode)
        assertEquals(saved, vm.uiState.value.settings)
    }

    @Test
    fun renameAppPersistsAndUpdatesVisibleAndDockLabels() {
        val store = InMemoryStore()
        val vm = viewModel(store = store)
        vm.openAppActions(camera)
        vm.requestRename(camera)
        assertNull(vm.uiState.value.selectedApp)
        assertEquals(camera, vm.uiState.value.renameTarget)
        vm.renameApp("com.android.camera", "  拍照  ")
        val state = vm.uiState.value
        assertNull(state.renameTarget)
        assertEquals("拍照", store.settings.renamedApps["com.android.camera"])
        assertEquals("拍照", state.visibleApps.first { it.packageName == "com.android.camera" }.label)
        assertEquals("拍照", state.dockApps.first { it.packageName == "com.android.camera" }.label)

        vm.setQuery("拍照")
        assertEquals(listOf("com.android.camera"), vm.uiState.value.visibleApps.map { it.packageName })
        vm.setQuery("")

        vm.renameApp("com.android.camera", "   ")
        assertNull(store.settings.renamedApps["com.android.camera"])
        assertEquals("相机", vm.uiState.value.visibleApps.first { it.packageName == "com.android.camera" }.label)
    }

    @Test
    fun renameIgnoresBlankOrUnknownAndTruncatesLongLabels() {
        val store = InMemoryStore()
        val vm = viewModel(store = store)
        vm.renameApp("com.unknown", "新名")
        assertTrue(store.settings.renamedApps.isEmpty())
        vm.renameApp("com.android.camera", "长".repeat(80))
        val saved = store.settings.renamedApps["com.android.camera"] ?: error("missing rename")
        assertEquals(MAX_APP_LABEL_LENGTH, saved.length)
        vm.requestRename(camera)
        vm.cancelRename()
        assertNull(vm.uiState.value.renameTarget)
    }

    @Test
    fun refreshPrunesUninstalledRenames() {
        val repo = FakeRepository(listOf(camera, settingsApp, dialer))
        val store = InMemoryStore()
        val vm = viewModel(repo, store)
        vm.renameApp("com.android.camera", "拍照")
        repo.apps = repo.apps.filter { it.packageName != "com.android.camera" }
        vm.refreshApps()
        assertFalse(store.settings.renamedApps.containsKey("com.android.camera"))
        assertFalse(vm.uiState.value.settings.renamedApps.containsKey("com.android.camera"))
    }

    @Test
    fun hideAppRemovesFromGridAndDockAndUnhideRestores() {
        val store = InMemoryStore()
        val vm = viewModel(store = store)
        vm.openAppActions(camera)
        vm.hideApp("com.android.camera")
        val hiddenState = vm.uiState.value
        assertNull(hiddenState.selectedApp)
        assertEquals(setOf("com.android.camera"), store.settings.hiddenPackages)
        assertFalse(hiddenState.visibleApps.any { it.packageName == "com.android.camera" })
        assertFalse(hiddenState.dockApps.any { it.packageName == "com.android.camera" })
        assertEquals(listOf("com.android.camera"), hiddenState.hiddenApps.map { it.packageName })
        // 底栏固定项仍保留，取消隐藏后恢复到原底栏位置。
        assertTrue("com.android.camera" in hiddenState.settings.dockPackages)

        vm.unhideApp("com.android.camera")
        val restored = vm.uiState.value
        assertTrue(restored.settings.hiddenPackages.isEmpty())
        assertTrue(restored.dockApps.any { it.packageName == "com.android.camera" })
        assertTrue(restored.hiddenApps.isEmpty())
        assertTrue(store.settings.hiddenPackages.isEmpty())
    }

    @Test
    fun hideAppUsesRenamedLabelInHiddenListAndPrunesUninstalled() {
        val repo = FakeRepository(listOf(camera, settingsApp, dialer))
        val store = InMemoryStore()
        val vm = viewModel(repo, store)
        vm.renameApp("com.android.camera", "拍照")
        vm.hideApp("com.android.camera")
        assertEquals(listOf("拍照"), vm.uiState.value.hiddenApps.map { it.label })

        repo.apps = repo.apps.filter { it.packageName != "com.android.camera" }
        vm.refreshApps()
        assertTrue(store.settings.hiddenPackages.isEmpty())
        assertTrue(vm.uiState.value.hiddenApps.isEmpty())
    }

    @Test
    fun wallpaperSelectionPersistsAndGradientSelectionClearsIt() {
        val store = InMemoryStore()
        val vm = viewModel(store = store)
        val uri = "content://media/picker/0/com.android.providers.media.photopicker/media/7"
        vm.setWallpaper(uri)
        assertEquals(uri, store.settings.wallpaperUri)
        assertEquals(uri, vm.uiState.value.settings.wallpaperUri)

        vm.setWallpaper("   ")
        assertNull(vm.uiState.value.settings.wallpaperUri)

        vm.setWallpaper(uri)
        vm.setBackground(BackgroundPreset.GRAPHITE)
        val saved = store.settings
        assertEquals(BackgroundPreset.GRAPHITE, saved.background)
        assertNull(saved.wallpaperUri)
        assertNull(vm.uiState.value.settings.wallpaperUri)
    }

    @Test
    fun wallpaperReadFailureReportsMessage() {
        val vm = viewModel()
        vm.reportWallpaperFailed()
        assertEquals(LauncherMessage.WALLPAPER_FAILED, vm.uiState.value.message)
        assertEquals(1L, vm.uiState.value.messageId)
    }

    @Test
    fun exportThenImportBackupRestoresSettingsAndUsage() {
        val store = InMemoryStore()
        val vm = viewModel(store = store)
        vm.setGridColumns(5)
        vm.setIconShape(IconShape.CIRCLE)
        vm.renameApp("com.android.camera", "拍照")
        vm.hideApp("com.android.settings")
        vm.launchApp(camera)
        val exported = vm.exportBackup()

        val freshStore = InMemoryStore()
        val fresh = viewModel(store = freshStore)
        assertTrue(fresh.importBackup(exported))
        val state = fresh.uiState.value
        assertEquals(5, state.settings.gridColumns)
        assertEquals(IconShape.CIRCLE, state.settings.iconShape)
        assertEquals("拍照", state.settings.renamedApps["com.android.camera"])
        assertEquals(setOf("com.android.settings"), state.settings.hiddenPackages)
        assertEquals(1, state.usage["com.android.camera"]?.launchCount)
        assertEquals(state.settings, freshStore.settings)
        assertEquals(state.usage, freshStore.usage)
        assertEquals(setOf("com.android.camera", "com.android.dialer"), state.visibleApps.map { it.packageName }.toSet())
        assertEquals("拍照", state.visibleApps.first { it.packageName == "com.android.camera" }.label)
        assertFalse(state.visibleApps.any { it.packageName == "com.android.settings" })
        assertEquals(LauncherMessage.BACKUP_IMPORTED, state.message)
    }

    @Test
    fun importInvalidBackupKeepsCurrentStateAndReportsMessage() {
        val store = InMemoryStore()
        val vm = viewModel(store = store)
        vm.setGridColumns(6)
        val before = vm.uiState.value
        assertFalse(vm.importBackup("not-a-backup"))
        val after = vm.uiState.value
        assertEquals(6, after.settings.gridColumns)
        assertEquals(before.usage, after.usage)
        assertEquals(before.settings, store.settings)
        assertEquals(LauncherMessage.BACKUP_INVALID, after.message)
    }

    @Test
    fun backupExportResultReportsSuccessOrFailure() {
        val vm = viewModel()
        vm.reportBackupExported(true)
        assertEquals(LauncherMessage.BACKUP_EXPORTED, vm.uiState.value.message)
        vm.reportBackupExported(false)
        assertEquals(LauncherMessage.BACKUP_EXPORT_FAILED, vm.uiState.value.message)
    }

    @Test
    fun systemUsageSourceUsesSystemStatsWhenPermissionGranted() {
        val systemStats = mapOf(
            "com.android.camera" to AppUsage(launchCount = 9, lastLaunchedAt = 900L),
            "com.android.dialer" to AppUsage(launchCount = 2, lastLaunchedAt = 200L),
        )
        val store = InMemoryStore(
            settings = LauncherSettings(usageSource = UsageSource.SYSTEM),
            usage = mapOf("com.android.settings" to AppUsage(launchCount = 1, lastLaunchedAt = 100L)),
        )
        val vm = viewModel(store = store, systemUsage = FakeUsageStatsRepository(granted = true, stats = systemStats))
        val state = vm.uiState.value
        assertTrue(state.systemUsageGranted)
        assertEquals(systemStats, state.systemUsage)
        assertEquals(systemStats, state.usage)
        assertEquals(store.usage, state.localUsage)
    }

    @Test
    fun systemUsageSourceFallsBackToLocalWhenPermissionMissing() {
        val store = InMemoryStore(
            usage = mapOf("com.android.dialer" to AppUsage(launchCount = 2, lastLaunchedAt = 200L)),
        )
        val vm = viewModel(store = store, systemUsage = FakeUsageStatsRepository(granted = false))
        vm.setUsageSource(UsageSource.SYSTEM)
        val state = vm.uiState.value
        assertEquals(UsageSource.SYSTEM, state.settings.usageSource)
        assertEquals(UsageSource.SYSTEM, store.settings.usageSource)
        assertFalse(state.systemUsageGranted)
        assertNull(state.systemUsage)
        assertEquals(store.usage, state.usage)
        assertEquals(LauncherMessage.USAGE_PERMISSION_MISSING, state.message)
        vm.launchApp(camera)
        assertEquals(1, vm.uiState.value.usage["com.android.camera"]?.launchCount)
        assertEquals(1, store.usage["com.android.camera"]?.launchCount)
    }

    @Test
    fun localUsageSourceIgnoresSystemRepository() {
        val store = InMemoryStore(
            usage = mapOf("com.android.dialer" to AppUsage(launchCount = 2, lastLaunchedAt = 200L)),
        )
        val repo = FakeUsageStatsRepository(
            granted = true,
            stats = mapOf("com.android.camera" to AppUsage(launchCount = 9, lastLaunchedAt = 900L)),
        )
        val vm = viewModel(store = store, systemUsage = repo)
        val state = vm.uiState.value
        assertFalse(state.systemUsageGranted)
        assertNull(state.systemUsage)
        assertEquals(store.usage, state.usage)
    }

    @Test
    fun refreshReloadsSystemUsageAfterPermissionGranted() {
        val repo = FakeUsageStatsRepository(granted = false)
        val vm = viewModel(systemUsage = repo)
        vm.setUsageSource(UsageSource.SYSTEM)
        assertEquals(LauncherMessage.USAGE_PERMISSION_MISSING, vm.uiState.value.message)
        assertFalse(vm.uiState.value.systemUsageGranted)

        repo.granted = true
        repo.stats = mapOf("com.android.settings" to AppUsage(launchCount = 4, lastLaunchedAt = 400L))
        vm.refreshApps()
        val state = vm.uiState.value
        assertTrue(state.systemUsageGranted)
        assertEquals(repo.stats, state.systemUsage)
        assertEquals(repo.stats, state.usage)
        assertEquals(SortMode.RECENT, state.settings.sortMode)
        assertEquals("com.android.settings", state.visibleApps.first().packageName)
    }

    @Test
    fun iconPackSelectionPersistsAndReloadsApps() {
        val repo = FakeRepository(listOf(camera, settingsApp, dialer)).apply {
            packs = listOf(IconPack("com.pack.b", "B 图标包"), IconPack("com.pack.a", "A 图标包"))
        }
        val store = InMemoryStore()
        val vm = viewModel(repo, store)
        assertEquals(repo.packs, vm.uiState.value.iconPacks)
        assertNull(vm.uiState.value.settings.iconPackPackage)
        assertEquals(listOf<String?>(null), repo.appliedIconPacks)

        vm.setIconPack("com.pack.a")
        assertEquals("com.pack.a", vm.uiState.value.settings.iconPackPackage)
        assertEquals("com.pack.a", store.settings.iconPackPackage)
        assertEquals("com.pack.a", repo.appliedIconPacks.last())

        vm.setIconPack("com.missing")
        assertNull(vm.uiState.value.settings.iconPackPackage)
        assertNull(store.settings.iconPackPackage)
        assertNull(repo.appliedIconPacks.last())

        vm.setIconPack("com.pack.b")
        assertEquals("com.pack.b", repo.appliedIconPacks.last())
        vm.setIconPack(null)
        assertNull(vm.uiState.value.settings.iconPackPackage)
        assertNull(repo.appliedIconPacks.last())
    }

    @Test
    fun uninstalledIconPackIsPrunedOnRefresh() {
        val repo = FakeRepository(listOf(camera, settingsApp, dialer)).apply {
            packs = listOf(IconPack("com.pack.a", "A 图标包"))
        }
        val store = InMemoryStore(settings = LauncherSettings(iconPackPackage = "com.gone"))
        val vm = viewModel(repo, store)
        assertNull(vm.uiState.value.settings.iconPackPackage)
        assertNull(store.settings.iconPackPackage)
        assertEquals(listOf<String?>(null), repo.appliedIconPacks)
    }

    @Test
    fun selectedIconPackAppliedOnNextLaunchFromStore() {
        val repo = FakeRepository(listOf(camera, settingsApp, dialer)).apply {
            packs = listOf(IconPack("com.pack.a", "A 图标包"))
        }
        val store = InMemoryStore(settings = LauncherSettings(iconPackPackage = "com.pack.a"))
        val vm = viewModel(repo, store)
        assertEquals("com.pack.a", vm.uiState.value.settings.iconPackPackage)
        assertEquals("com.pack.a", repo.appliedIconPacks.last())
        assertEquals(listOf("com.pack.a"), vm.uiState.value.iconPacks.map { it.packageName })
    }

    @Test
    fun createFolderMovesAppOffGridIntoFolderAndClosesOnLaunch() {
        val store = InMemoryStore()
        val vm = viewModel(store = store)
        vm.createFolderWithApp(camera.packageName, "工具")
        val state = vm.uiState.value
        assertEquals(1, state.folders.size)
        assertEquals("工具", state.folders.first().folder.name)
        assertEquals(listOf(camera), state.folders.first().apps)
        assertEquals(setOf(dialer.packageName, settingsApp.packageName), state.visibleApps.map { it.packageName }.toSet())
        assertTrue(state.dockApps.any { it.packageName == camera.packageName })
        assertEquals(state.settings.folders, store.settings.folders)

        val folderId = state.folders.first().folder.id
        vm.openFolder(folderId)
        assertEquals(folderId, vm.uiState.value.openFolder?.folder?.id)
        assertNull(vm.uiState.value.folderPickerTarget)

        vm.setQuery("相")
        assertEquals(listOf(camera), vm.uiState.value.visibleApps)
        assertTrue(vm.uiState.value.folders.isEmpty())
        vm.setQuery("")
        assertEquals(1, vm.uiState.value.folders.size)

        vm.launchApp(camera)
        assertNull(vm.uiState.value.openFolderId)
        assertNull(vm.uiState.value.openFolder)
    }

    @Test
    fun moveAppBetweenFoldersDropsEmptySourceFolder() {
        val store = InMemoryStore()
        val vm = viewModel(store = store)
        vm.createFolderWithApp(camera.packageName, "工具")
        val firstId = vm.uiState.value.settings.folders.first().id
        vm.createFolderWithApp(dialer.packageName, "通讯")
        val secondId = vm.uiState.value.settings.folders.last().id
        assertEquals(2, vm.uiState.value.folders.size)

        vm.addAppToFolder(camera.packageName, secondId)
        val state = vm.uiState.value
        assertEquals(1, state.settings.folders.size)
        assertEquals(secondId, state.settings.folders.first().id)
        assertEquals(listOf(dialer.packageName, camera.packageName), state.settings.folders.first().packages)
        assertEquals(setOf(dialer, camera), state.folders.first().apps.toSet())
        assertEquals(listOf(settingsApp), state.visibleApps)

        vm.addAppToFolder(camera.packageName, "missing-folder")
        assertEquals(listOf(settingsApp), vm.uiState.value.visibleApps)

        vm.requestMoveToFolder(settingsApp)
        assertEquals(settingsApp, vm.uiState.value.folderPickerTarget)
        vm.dismissFolderPicker()
        assertNull(vm.uiState.value.folderPickerTarget)
        assertTrue(firstId != secondId)
    }

    @Test
    fun blankFolderNameFallsBackToDefaultAndLongNameIsTrimmed() {
        val vm = viewModel()
        vm.createFolderWithApp(camera.packageName, "   ")
        assertEquals("文件夹", vm.uiState.value.settings.folders.first().name)
        vm.createFolderWithApp(dialer.packageName, "一".repeat(40))
        assertEquals(20, vm.uiState.value.settings.folders.last().name.length)
    }

    @Test
    fun removeAppFromFolderReturnsItToGridAndRemovesEmptyFolder() {
        val store = InMemoryStore()
        val vm = viewModel(store = store)
        vm.createFolderWithApp(camera.packageName, "工具")
        vm.removeAppFromFolder(camera.packageName)
        val state = vm.uiState.value
        assertTrue(state.settings.folders.isEmpty())
        assertTrue(state.folders.isEmpty())
        assertEquals(3, state.visibleApps.size)
        assertTrue(store.settings.folders.isEmpty())

        vm.removeAppFromFolder(settingsApp.packageName)
        assertEquals(3, vm.uiState.value.visibleApps.size)
    }

    @Test
    fun deleteFolderRestoresAppsAndClosesOpenFolder() {
        val vm = viewModel()
        vm.createFolderWithApp(camera.packageName, "工具")
        val folderId = vm.uiState.value.settings.folders.first().id
        vm.openFolder(folderId)
        assertEquals(folderId, vm.uiState.value.openFolder?.folder?.id)
        vm.deleteFolder(folderId)
        val state = vm.uiState.value
        assertNull(state.openFolderId)
        assertNull(state.openFolder)
        assertTrue(state.folders.isEmpty())
        assertEquals(3, state.visibleApps.size)
        vm.closeFolder()
        assertNull(vm.uiState.value.openFolder)
    }

    @Test
    fun hidingFolderAppHidesEmptyFolderButKeepsMembershipForUnhide() {
        val store = InMemoryStore()
        val vm = viewModel(store = store)
        vm.createFolderWithApp(camera.packageName, "工具")
        vm.hideApp(camera.packageName)
        var state = vm.uiState.value
        assertTrue(state.folders.isEmpty())
        assertEquals(2, state.visibleApps.size)
        assertEquals(1, state.settings.folders.size)
        assertEquals(listOf(camera.packageName), state.settings.folders.first().packages)

        vm.unhideApp(camera.packageName)
        state = vm.uiState.value
        assertEquals(1, state.folders.size)
        assertEquals(listOf(camera), state.folders.first().apps)
    }

    @Test
    fun refreshPrunesUninstalledAppsFromFolders() {
        val repo = FakeRepository(listOf(camera, settingsApp, dialer))
        val store = InMemoryStore()
        val vm = viewModel(repo, store)
        vm.createFolderWithApp(camera.packageName, "工具")
        vm.createFolderWithApp(dialer.packageName, "通讯")
        assertEquals(2, store.settings.folders.size)

        repo.apps = listOf(camera, settingsApp)
        vm.refreshApps()
        assertEquals(1, vm.uiState.value.settings.folders.size)
        assertEquals("工具", vm.uiState.value.settings.folders.first().name)

        repo.apps = listOf(settingsApp)
        vm.refreshApps()
        assertTrue(vm.uiState.value.settings.folders.isEmpty())
        assertEquals(listOf(settingsApp), vm.uiState.value.visibleApps)
    }

    @Test
    fun folderMembershipSurvivesBackupRoundTrip() {
        val store = InMemoryStore()
        val vm = viewModel(store = store)
        vm.createFolderWithApp(camera.packageName, "工具")
        val exported = vm.exportBackup()
        val fresh = viewModel(store = InMemoryStore())
        assertTrue(fresh.importBackup(exported))
        assertEquals(vm.uiState.value.settings.folders, fresh.uiState.value.settings.folders)
        assertEquals(1, fresh.uiState.value.folders.size)
        assertEquals(listOf(camera), fresh.uiState.value.folders.first().apps)
    }

    @Test
    fun navigationSwitchesBetweenHomeAndSettings() {
        val vm = viewModel()
        vm.navigateToSettings()
        assertEquals(LauncherScreen.SETTINGS, vm.uiState.value.screen)
        vm.navigateHome()
        assertEquals(LauncherScreen.HOME, vm.uiState.value.screen)
    }

    @Test
    fun repositoryFailureDuringLoadLeavesEmptyListWithoutCrash() {
        val repo = object : AppRepository {
            override fun loadApps(): List<AppEntry> = error("boom")
            override fun launch(app: AppEntry): Boolean = false
            override fun openAppInfo(packageName: String): Boolean = false
            override fun uninstall(packageName: String): Boolean = false
        }
        val vm = LauncherViewModel(repo, InMemoryStore())
        val state = vm.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.apps.isEmpty())
        assertTrue(state.dockApps.isEmpty())
        assertFalse(state.settings.dockInitialized)
    }
}
