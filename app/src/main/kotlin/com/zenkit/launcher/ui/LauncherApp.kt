package com.zenkit.launcher.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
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
import com.zenkit.launcher.ui.theme.LauncherTheme

/** 桌面根组件：主题解析、屏幕切换动效、全局提示与长按操作面板。 */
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
    BackHandler(enabled = state.screen == LauncherScreen.SETTINGS || state.query.isNotEmpty()) {
        if (state.screen == LauncherScreen.SETTINGS) viewModel.navigateHome() else viewModel.setQuery("")
    }

    LauncherTheme(darkTheme = darkTheme, background = state.settings.background) {
        val palette = LauncherDesign.palette
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(palette.gradient)),
        ) {
            AnimatedContent(
                targetState = state.screen,
                transitionSpec = {
                    val forward = targetState == LauncherScreen.SETTINGS
                    val spec = tween<androidx.compose.ui.unit.IntOffset>(LauncherMotion.SCREEN_DURATION_MS)
                    val fadeSpec = tween<Float>(LauncherMotion.SCREEN_DURATION_MS)
                    (slideInHorizontally(spec) { width -> if (forward) width else -width / 3 } + fadeIn(fadeSpec)) togetherWith
                        (slideOutHorizontally(spec) { width -> if (forward) -width / 3 else width } + fadeOut(fadeSpec))
                },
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
                    )
                }
            }
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, bottom = 92.dp),
            )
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
