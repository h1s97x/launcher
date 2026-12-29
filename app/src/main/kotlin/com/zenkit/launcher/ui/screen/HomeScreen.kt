package com.zenkit.launcher.ui.screen

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.zenkit.launcher.R
import com.zenkit.launcher.domain.AppEntry
import com.zenkit.launcher.domain.SortMode
import com.zenkit.launcher.ui.FolderSummary
import com.zenkit.launcher.ui.LauncherUiState
import com.zenkit.launcher.ui.components.AppTile
import com.zenkit.launcher.ui.components.AppsGlyph
import com.zenkit.launcher.ui.components.CircleIconButton
import com.zenkit.launcher.ui.components.DockBar
import com.zenkit.launcher.ui.components.FolderTile
import com.zenkit.launcher.ui.components.LauncherActionButton
import com.zenkit.launcher.ui.components.LauncherEmptyState
import com.zenkit.launcher.ui.components.LauncherLoadingState
import com.zenkit.launcher.ui.components.SearchField
import com.zenkit.launcher.ui.components.SearchGlyph
import com.zenkit.launcher.ui.components.SegmentedControl
import com.zenkit.launcher.ui.components.SettingsGlyph
import com.zenkit.launcher.ui.components.StaggerReveal
import com.zenkit.launcher.ui.labelRes
import com.zenkit.launcher.ui.theme.LauncherDesign
import com.zenkit.launcher.ui.theme.LauncherPillShape
import com.zenkit.launcher.ui.theme.viewSwitchTransition
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private enum class HomeBody { Loading, NoApps, AllHidden, NoResults, Grid }

/** 首页桌面：时钟头部 + 搜索 + 排序切换 + 应用网格 + 底部常用栏。 */
@Composable
fun HomeScreen(
    state: LauncherUiState,
    onQueryChange: (String) -> Unit,
    onLaunch: (AppEntry) -> Unit,
    onOpenActions: (AppEntry) -> Unit,
    onOpenSettings: () -> Unit,
    onSortChange: (SortMode) -> Unit,
    onOpenFolder: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        StaggerReveal(index = 0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 22.dp, end = 20.dp, top = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ClockHeader(modifier = Modifier.weight(1f))
                CircleIconButton(
                    contentDescription = stringResource(R.string.home_settings),
                    onClick = onOpenSettings,
                ) { tint -> SettingsGlyph(Modifier.size(20.dp), tint) }
            }
        }
        StaggerReveal(index = 1) {
            SearchField(
                query = state.query,
                onQueryChange = onQueryChange,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp),
            )
        }
        StaggerReveal(index = 2) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SegmentedControl(
                    options = SortMode.entries.map { stringResource(it.labelRes()) },
                    selectedIndex = state.settings.sortMode.ordinal,
                    onSelect = { onSortChange(SortMode.entries[it]) },
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.size(12.dp))
                AppCountBadge(
                    text = stringResource(
                        R.string.home_app_count,
                        state.visibleApps.size + state.folders.sumOf { it.apps.size },
                    ),
                )
            }
        }
        val body = when {
            state.isLoading -> HomeBody.Loading
            state.apps.isEmpty() -> HomeBody.NoApps
            state.visibleApps.isEmpty() && state.folders.isEmpty() && state.query.isBlank() && state.settings.hiddenPackages.isNotEmpty() -> HomeBody.AllHidden
            state.visibleApps.isEmpty() && state.folders.isEmpty() -> HomeBody.NoResults
            else -> HomeBody.Grid
        }
        AnimatedContent(
            targetState = body,
            transitionSpec = { viewSwitchTransition() },
            label = "homeBody",
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) { target ->
            when (target) {
                HomeBody.Loading -> LauncherLoadingState()
                HomeBody.NoApps -> LauncherEmptyState(
                    title = stringResource(R.string.home_empty_apps),
                    desc = stringResource(R.string.home_empty_apps_desc),
                    glyph = { tint, m -> AppsGlyph(modifier = m, tint = tint) },
                )
                HomeBody.AllHidden -> LauncherEmptyState(
                    title = stringResource(R.string.home_empty_hidden),
                    desc = stringResource(R.string.home_empty_hidden_desc),
                    glyph = { tint, m -> AppsGlyph(modifier = m, tint = tint) },
                    action = {
                        LauncherActionButton(
                            text = stringResource(R.string.home_go_settings),
                            onClick = onOpenSettings,
                        )
                    },
                )
                HomeBody.NoResults -> LauncherEmptyState(
                    title = stringResource(R.string.home_empty_search),
                    desc = stringResource(R.string.home_empty_search_desc),
                    glyph = { tint, m -> SearchGlyph(modifier = m, tint = tint) },
                    action = {
                        LauncherActionButton(
                            text = stringResource(R.string.home_search_clear),
                            onClick = { onQueryChange("") },
                        )
                    },
                )
                HomeBody.Grid -> AppGrid(
                    state = state,
                    onLaunch = onLaunch,
                    onOpenActions = onOpenActions,
                    onOpenFolder = onOpenFolder,
                )
            }
        }
        DockBar(
            apps = state.dockApps,
            iconDp = state.settings.iconSize.dockDp,
            iconShape = state.settings.iconShape,
            onLaunch = onLaunch,
            onLongClick = onOpenActions,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 10.dp),
        )
    }
}

@Composable
private fun AppCountBadge(text: String) {
    val palette = LauncherDesign.palette
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = palette.mutedText,
        maxLines = 1,
        modifier = Modifier
            .clip(LauncherPillShape)
            .background(palette.card)
            .border(1.dp, palette.cardBorder, LauncherPillShape)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    )
}

private sealed interface HomeGridItem {
    data class Folder(val summary: FolderSummary) : HomeGridItem
    data class App(val app: AppEntry) : HomeGridItem
}

@Composable
private fun AppGrid(
    state: LauncherUiState,
    onLaunch: (AppEntry) -> Unit,
    onOpenActions: (AppEntry) -> Unit,
    onOpenFolder: (String) -> Unit,
) {
    val items = remember(state.folders, state.visibleApps) {
        buildList {
            state.folders.forEach { add(HomeGridItem.Folder(it)) }
            state.visibleApps.forEach { add(HomeGridItem.App(it)) }
        }
    }
    LazyVerticalGrid(
        columns = GridCells.Fixed(state.settings.gridColumns),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        itemsIndexed(
            items,
            key = { _, item ->
                when (item) {
                    is HomeGridItem.Folder -> "folder:${item.summary.folder.id}"
                    is HomeGridItem.App -> "app:${item.app.key}"
                }
            },
        ) { index, item ->
            when (item) {
                is HomeGridItem.Folder -> FolderTile(
                    summary = item.summary,
                    iconDp = state.settings.iconSize.iconDp,
                    iconShape = state.settings.iconShape,
                    onClick = { onOpenFolder(item.summary.folder.id) },
                    modifier = Modifier.animateItem(),
                )
                is HomeGridItem.App -> AppTile(
                    app = item.app,
                    iconDp = state.settings.iconSize.iconDp,
                    iconShape = state.settings.iconShape,
                    index = index,
                    onClick = { onLaunch(item.app) },
                    onLongClick = { onOpenActions(item.app) },
                    modifier = Modifier.animateItem(),
                )
            }
        }
    }
}

@Composable
private fun ClockHeader(modifier: Modifier = Modifier) {
    val palette = LauncherDesign.palette
    val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm", Locale.CHINA) }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("M月d日 EEEE", Locale.CHINA) }
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000L - System.currentTimeMillis() % 60_000L)
            now = LocalDateTime.now()
        }
    }
    Column(modifier = modifier) {
        Text(
            text = now.format(timeFormatter),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = now.format(dateFormatter),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.mutedText,
        )
    }
}
