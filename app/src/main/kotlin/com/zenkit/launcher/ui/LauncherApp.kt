package com.zenkit.launcher.ui

import android.app.Activity
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.zenkit.launcher.R
import com.zenkit.launcher.domain.AppEntry
import com.zenkit.launcher.domain.MAX_FOLDER_NAME_LENGTH
import com.zenkit.launcher.domain.MAX_APP_LABEL_LENGTH
import com.zenkit.launcher.domain.ThemeMode
import com.zenkit.launcher.ui.components.AppActionSheet
import com.zenkit.launcher.ui.components.FolderOverlay
import com.zenkit.launcher.ui.components.FolderPickerContent
import com.zenkit.launcher.ui.screen.HomeScreen
import com.zenkit.launcher.ui.screen.SettingsScreen
import com.zenkit.launcher.ui.theme.LauncherDesign
import com.zenkit.launcher.ui.theme.LauncherMotion
import com.zenkit.launcher.ui.theme.LauncherSmallShape
import com.zenkit.launcher.ui.theme.LauncherTheme
import com.zenkit.launcher.ui.theme.pageTransition

/** 桌面根组件：主题解析、壁纸背景、屏幕切换动效、全局提示与长按操作面板。 */
@Composable
fun LauncherApp(viewModel: LauncherViewModel) {
    val state by viewModel.uiState.collectAsState()
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (state.settings.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val activity = LocalContext.current as? Activity
    SideEffect {
        if (activity != null) {
            val controller = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            // 从其他应用返回、安装/卸载后回到桌面时重新扫描列表。
            if (event == Lifecycle.Event.ON_RESUME) viewModel.refreshApps()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.messageId) {
        val message = state.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(
            message = context.getString(message.textRes()),
            duration = SnackbarDuration.Short,
        )
        viewModel.dismissMessage(state.messageId)
    }
    // 系统文件选择器选图：只申请所选图片的只读权限并持久化，不申请存储权限。
    val wallpaperPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val persisted = runCatching {
            context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }.isSuccess
        if (persisted) {
            viewModel.setWallpaper(uri.toString())
        } else {
            viewModel.reportWallpaperFailed()
        }
    }
    // 本地备份导出 / 导入：通过系统文件选择器读写用户指定的文本文件，不申请存储权限。
    val backupExporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val payload = viewModel.exportBackup()
        val ok = runCatching {
            context.contentResolver.openOutputStream(uri)?.use { output ->
                output.write(payload.toByteArray(Charsets.UTF_8))
            } ?: error("output stream unavailable")
        }.isSuccess
        viewModel.reportBackupExported(ok)
    }
    val backupImporter = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val raw = runCatching {
            context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
        }.getOrNull()
        viewModel.importBackup(raw)
    }
    BackHandler(enabled = state.screen == LauncherScreen.SETTINGS || state.query.isNotEmpty()) {
        if (state.screen == LauncherScreen.SETTINGS) viewModel.navigateHome() else viewModel.setQuery("")
    }

    LauncherTheme(darkTheme = darkTheme, background = state.settings.background) {
        val palette = LauncherDesign.palette
        val colors = MaterialTheme.colorScheme
        val wallpaper = rememberWallpaperBitmap(state.settings.wallpaperUri, onFailure = viewModel::reportWallpaperFailed)
        Box(modifier = Modifier.fillMaxSize()) {
            Crossfade(targetState = wallpaper, animationSpec = tween(LauncherMotion.VIEW_MILLIS), label = "wallpaper") { bitmap ->
                if (bitmap != null) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            bitmap = bitmap,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            palette.wallpaperScrimTop,
                                            palette.wallpaperScrimMid,
                                            palette.wallpaperScrimBottom,
                                        ),
                                    ),
                                ),
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(palette.gradient)),
                    )
                }
            }
            AnimatedContent(
                targetState = state.screen,
                transitionSpec = { pageTransition(forward = targetState == LauncherScreen.SETTINGS) },
                label = "launcherScreen",
                modifier = Modifier.fillMaxSize(),
            ) { screen ->
                when (screen) {
                    LauncherScreen.HOME -> HomeScreen(
                        state = state,
                        onQueryChange = viewModel::setQuery,
                        onLaunch = viewModel::launchApp,
                        onOpenActions = viewModel::openAppActions,
                        onOpenSettings = viewModel::navigateToSettings,
                        onSortChange = viewModel::setSortMode,
                        onOpenFolder = viewModel::openFolder,
                    )

                    LauncherScreen.SETTINGS -> SettingsScreen(
                        state = state,
                        onBack = viewModel::navigateHome,
                        onGridColumnsChange = viewModel::setGridColumns,
                        onIconSizeChange = viewModel::setIconSize,
                        onIconShapeChange = viewModel::setIconShape,
                        onIconPackChange = viewModel::setIconPack,
                        onSortModeChange = viewModel::setSortMode,
                        onUsageSourceChange = viewModel::setUsageSource,
                        onOpenUsageAccess = {
                            runCatching {
                                context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                            }
                        },
                        onThemeModeChange = viewModel::setThemeMode,
                        onBackgroundChange = viewModel::setBackground,
                        onPickWallpaper = { wallpaperPicker.launch(arrayOf("image/*")) },
                        onClearWallpaper = { viewModel.setWallpaper(null) },
                        onUnhideApp = viewModel::unhideApp,
                        onExportBackup = {
                            backupExporter.launch("zenkit-launcher-backup.txt")
                        },
                        onImportBackup = {
                            backupImporter.launch(arrayOf("text/plain", "application/octet-stream", "*/*"))
                        },
                    )
                }
            }
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, bottom = 92.dp),
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = LauncherSmallShape,
                    containerColor = colors.inverseSurface,
                    contentColor = colors.inverseOnSurface,
                )
            }
            val selected = state.selectedApp
            if (selected != null) {
                AppActionSheet(
                    app = selected,
                    iconShape = state.settings.iconShape,
                    isPinned = selected.packageName in state.settings.dockPackages,
                    isDockFull = state.isDockFull,
                    onDismiss = viewModel::dismissAppActions,
                    onOpen = { viewModel.launchApp(selected) },
                    onAppInfo = { viewModel.openAppInfo(selected) },
                    onRename = { viewModel.requestRename(selected) },
                    onMoveToFolder = if (state.settings.folders.any { selected.packageName in it.packages }) {
                        null
                    } else {
                        { viewModel.requestMoveToFolder(selected) }
                    },
                    onRemoveFromFolder = if (state.settings.folders.any { selected.packageName in it.packages }) {
                        { viewModel.removeAppFromFolder(selected.packageName) }
                    } else {
                        null
                    },
                    onHide = { viewModel.hideApp(selected.packageName) },
                    onToggleDock = { viewModel.toggleDock(selected.packageName) },
                    onUninstall = { viewModel.uninstallApp(selected) },
                )
            }
        }
        val openFolder = state.openFolder
        if (openFolder != null) {
            FolderOverlay(
                summary = openFolder,
                iconDp = state.settings.iconSize.iconDp,
                iconShape = state.settings.iconShape,
                onDismiss = viewModel::closeFolder,
                onLaunch = viewModel::launchApp,
                onOpenActions = viewModel::openAppActions,
                onDeleteFolder = { viewModel.deleteFolder(openFolder.folder.id) },
            )
        }
        val folderPickerTarget = state.folderPickerTarget
        if (folderPickerTarget != null) {
            FolderPickerDialog(
                app = folderPickerTarget,
                folders = state.settings.folders,
                onDismiss = viewModel::dismissFolderPicker,
                onSelectFolder = { folderId ->
                    viewModel.addAppToFolder(folderPickerTarget.packageName, folderId)
                },
                onCreateFolder = { name ->
                    viewModel.createFolderWithApp(folderPickerTarget.packageName, name)
                },
            )
        }
        val renameTarget = state.renameTarget
        if (renameTarget != null) {
            RenameAppDialog(
                app = renameTarget,
                onDismiss = viewModel::cancelRename,
                onConfirm = { viewModel.renameApp(renameTarget.packageName, it) },
            )
        }
    }
}

/** 重命名应用对话框：留空保存恢复系统默认名称。 */
@Composable
private fun RenameAppDialog(
    app: AppEntry,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    val palette = LauncherDesign.palette
    val colors = MaterialTheme.colorScheme
    var label by remember(app.key) { mutableStateOf(app.label) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        titleContentColor = colors.onSurface,
        textContentColor = colors.onSurface,
        shape = RoundedCornerShape(26.dp),
        title = { Text(text = stringResource(R.string.rename_dialog_title), style = MaterialTheme.typography.titleLarge) },
        text = {
            OutlinedTextField(
                value = label,
                onValueChange = { if (it.length <= MAX_APP_LABEL_LENGTH) label = it },
                singleLine = true,
                placeholder = { Text(text = stringResource(R.string.rename_dialog_hint)) },
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(label) }) {
                Text(text = stringResource(R.string.action_save), color = colors.primary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.action_cancel), color = palette.mutedText)
            }
        },
    )
}

/** 移入文件夹对话框：选择已有文件夹，或输入名称新建文件夹。 */
@Composable
private fun FolderPickerDialog(
    app: AppEntry,
    folders: List<com.zenkit.launcher.domain.AppFolder>,
    onDismiss: () -> Unit,
    onSelectFolder: (String) -> Unit,
    onCreateFolder: (String) -> Unit,
) {
    val palette = LauncherDesign.palette
    val colors = MaterialTheme.colorScheme
    var newName by remember(app.key) { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        titleContentColor = colors.onSurface,
        textContentColor = colors.onSurface,
        shape = RoundedCornerShape(26.dp),
        title = {
            Text(
                text = stringResource(R.string.folder_picker_title),
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column {
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.mutedText,
                    maxLines = 1,
                )
                Spacer(Modifier.height(8.dp))
                FolderPickerContent(
                    folders = folders,
                    newName = newName,
                    onNewNameChange = { if (it.length <= MAX_FOLDER_NAME_LENGTH) newName = it },
                    onSelectFolder = onSelectFolder,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onCreateFolder(newName) }) {
                Text(text = stringResource(R.string.folder_picker_create), color = colors.primary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.action_cancel), color = palette.mutedText)
            }
        },
    )
}
