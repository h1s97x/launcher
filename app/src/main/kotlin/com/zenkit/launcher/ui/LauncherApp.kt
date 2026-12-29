package com.zenkit.launcher.ui

import android.app.Activity
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.zenkit.launcher.domain.ThemeMode
import com.zenkit.launcher.ui.components.AppActionSheet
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
                    )

                    LauncherScreen.SETTINGS -> SettingsScreen(
                        state = state,
                        onBack = viewModel::navigateHome,
                        onGridColumnsChange = viewModel::setGridColumns,
                        onIconSizeChange = viewModel::setIconSize,
                        onSortModeChange = viewModel::setSortMode,
                        onThemeModeChange = viewModel::setThemeMode,
                        onBackgroundChange = viewModel::setBackground,
                        onPickWallpaper = { wallpaperPicker.launch(arrayOf("image/*")) },
                        onClearWallpaper = { viewModel.setWallpaper(null) },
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
                    isPinned = selected.packageName in state.settings.dockPackages,
                    isDockFull = state.isDockFull,
                    onDismiss = viewModel::dismissAppActions,
                    onOpen = { viewModel.launchApp(selected) },
                    onAppInfo = { viewModel.openAppInfo(selected) },
                    onToggleDock = { viewModel.toggleDock(selected.packageName) },
                    onUninstall = { viewModel.uninstallApp(selected) },
                )
            }
        }
    }
}
