package com.zenkit.launcher.ui.screen

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.zenkit.launcher.R
import com.zenkit.launcher.domain.AppEntry
import com.zenkit.launcher.domain.SortMode
import com.zenkit.launcher.ui.LauncherUiState
import com.zenkit.launcher.ui.components.AppTile
import com.zenkit.launcher.ui.components.CircleIconButton
import com.zenkit.launcher.ui.components.DockBar
import com.zenkit.launcher.ui.components.SearchField
import com.zenkit.launcher.ui.components.SegmentedControl
import com.zenkit.launcher.ui.components.SettingsGlyph
import com.zenkit.launcher.ui.labelRes
import com.zenkit.launcher.ui.theme.LauncherDesign
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** 首页桌面：时钟头部 + 搜索 + 排序切换 + 应用网格 + 底部常用栏。 */
@Composable
fun HomeScreen(
    state: LauncherUiState,
    onQueryChange: (String) -> Unit,
    onLaunch: (AppEntry) -> Unit,
    onOpenActions: (AppEntry) -> Unit,
    onOpenSettings: () -> Unit,
    onSortChange: (SortMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 22.dp, end = 20.dp, top = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ClockHeader(modifier = Modifier.weight(1f))
            CircleIconButton(
                contentDescription = stringResource(R.string.home_settings),
                onClick = onOpenSettings,
            ) { tint -> SettingsGlyph(Modifier.size(20.dp), tint) }
        }
        SearchField(
            query = state.query,
            onQueryChange = onQueryChange,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp),
        )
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
            Text(
                text = stringResource(R.string.home_app_count, state.visibleApps.size),
                style = MaterialTheme.typography.bodySmall,
                color = LauncherDesign.palette.mutedText,
            )
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            when {
                state.isLoading -> LoadingState()
                state.apps.isEmpty() -> EmptyState(
                    title = stringResource(R.string.home_empty_apps),
                    desc = stringResource(R.string.home_empty_apps_desc),
                )
                state.visibleApps.isEmpty() -> EmptyState(
                    title = stringResource(R.string.home_empty_search),
                    desc = stringResource(R.string.home_empty_search_desc),
                )
                else -> AppGrid(state = state, onLaunch = onLaunch, onOpenActions = onOpenActions)
            }
        }
        DockBar(
            apps = state.dockApps,
            iconDp = state.settings.iconSize.dockDp,
            onLaunch = onLaunch,
            onLongClick = onOpenActions,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 10.dp),
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppGrid(
    state: LauncherUiState,
    onLaunch: (AppEntry) -> Unit,
    onOpenActions: (AppEntry) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(state.settings.gridColumns),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        itemsIndexed(state.visibleApps, key = { _, app -> app.key }) { index, app ->
            AppTile(
                app = app,
                iconDp = state.settings.iconSize.iconDp,
                index = index,
                onClick = { onLaunch(app) },
                onLongClick = { onOpenActions(app) },
                modifier = Modifier.animateItem(),
            )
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

@Composable
private fun LoadingState() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator(
            color = MaterialTheme.colorScheme.primary,
            strokeWidth = 3.dp,
            modifier = Modifier.size(30.dp),
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.home_loading),
            style = MaterialTheme.typography.bodyMedium,
            color = LauncherDesign.palette.mutedText,
        )
    }
}

@Composable
private fun EmptyState(title: String, desc: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = desc,
            style = MaterialTheme.typography.bodySmall,
            color = LauncherDesign.palette.mutedText,
            textAlign = TextAlign.Center,
        )
    }
}
