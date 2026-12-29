package com.zenkit.launcher.ui.screen

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.zenkit.launcher.BuildConfig
import com.zenkit.launcher.R
import com.zenkit.launcher.domain.AppEntry
import com.zenkit.launcher.domain.BackgroundPreset
import com.zenkit.launcher.domain.IconPack
import com.zenkit.launcher.domain.IconShape
import com.zenkit.launcher.domain.IconSize
import com.zenkit.launcher.domain.MAX_DOCK_ITEMS
import com.zenkit.launcher.domain.MAX_GRID_COLUMNS
import com.zenkit.launcher.domain.MIN_GRID_COLUMNS
import com.zenkit.launcher.domain.SortMode
import com.zenkit.launcher.domain.ThemeMode
import com.zenkit.launcher.domain.UsageSource
import com.zenkit.launcher.ui.LauncherUiState
import com.zenkit.launcher.ui.components.BackGlyph
import com.zenkit.launcher.ui.components.CheckGlyph
import com.zenkit.launcher.ui.components.CircleIconButton
import com.zenkit.launcher.ui.components.ImageGlyph
import com.zenkit.launcher.ui.components.InfoRow
import com.zenkit.launcher.ui.components.LauncherActionButton
import com.zenkit.launcher.ui.components.EyeOffGlyph
import com.zenkit.launcher.ui.components.LauncherCard
import com.zenkit.launcher.ui.components.SectionLabel
import com.zenkit.launcher.ui.components.SegmentedControl
import com.zenkit.launcher.ui.components.StaggerReveal
import com.zenkit.launcher.ui.components.pressable
import com.zenkit.launcher.ui.descRes
import com.zenkit.launcher.ui.labelRes
import com.zenkit.launcher.ui.rememberWallpaperBitmap
import com.zenkit.launcher.ui.theme.LauncherDesign
import com.zenkit.launcher.ui.theme.LauncherMotion
import com.zenkit.launcher.ui.theme.backgroundColors

/** 设置页：网格列数、图标大小、默认排序、深浅色、图片/渐变壁纸、底栏说明与关于信息。 */
@Composable
fun SettingsScreen(
    state: LauncherUiState,
    onBack: () -> Unit,
    onGridColumnsChange: (Int) -> Unit,
    onIconSizeChange: (IconSize) -> Unit,
    onIconShapeChange: (IconShape) -> Unit,
    onIconPackChange: (String?) -> Unit,
    onSortModeChange: (SortMode) -> Unit,
    onUsageSourceChange: (UsageSource) -> Unit,
    onOpenUsageAccess: () -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onBackgroundChange: (BackgroundPreset) -> Unit,
    onPickWallpaper: () -> Unit,
    onClearWallpaper: () -> Unit,
    onUnhideApp: (String) -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val settings = state.settings
    val palette = LauncherDesign.palette
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 28.dp),
    ) {
        item(key = "header") {
            StaggerReveal(index = 0) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircleIconButton(
                        contentDescription = stringResource(R.string.action_back),
                        onClick = onBack,
                    ) { tint -> BackGlyph(Modifier.size(20.dp), tint) }
                    Spacer(Modifier.width(14.dp))
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
        item(key = "section_layout") {
            StaggerReveal(index = 1) { SectionLabel(stringResource(R.string.settings_section_layout)) }
        }
        item(key = "card_layout") {
            StaggerReveal(index = 2) {
                LauncherCard {
                    SettingTitle(
                        title = stringResource(R.string.settings_grid_title),
                        desc = stringResource(R.string.settings_grid_desc),
                    )
                    Spacer(Modifier.height(10.dp))
                    SegmentedControl(
                        options = (MIN_GRID_COLUMNS..MAX_GRID_COLUMNS).map {
                            stringResource(R.string.grid_columns_option, it)
                        },
                        selectedIndex = settings.gridColumns - MIN_GRID_COLUMNS,
                        onSelect = { onGridColumnsChange(MIN_GRID_COLUMNS + it) },
                    )
                    Spacer(Modifier.height(16.dp))
                    SettingTitle(
                        title = stringResource(R.string.settings_icon_size_title),
                        desc = stringResource(R.string.settings_icon_size_desc),
                    )
                    Spacer(Modifier.height(10.dp))
                    SegmentedControl(
                        options = IconSize.entries.map { stringResource(it.labelRes()) },
                        selectedIndex = settings.iconSize.ordinal,
                        onSelect = { onIconSizeChange(IconSize.entries[it]) },
                    )
                    Spacer(Modifier.height(16.dp))
                    SettingTitle(
                        title = stringResource(R.string.settings_icon_shape_title),
                        desc = stringResource(R.string.settings_icon_shape_desc),
                    )
                    Spacer(Modifier.height(10.dp))
                    SegmentedControl(
                        options = IconShape.entries.map { stringResource(it.labelRes()) },
                        selectedIndex = settings.iconShape.ordinal,
                        onSelect = { onIconShapeChange(IconShape.entries[it]) },
                    )
                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider(color = palette.divider, thickness = 1.dp)
                    Spacer(Modifier.height(16.dp))
                    SettingTitle(
                        title = stringResource(R.string.settings_icon_pack_title),
                        desc = stringResource(R.string.settings_icon_pack_desc),
                    )
                    Spacer(Modifier.height(8.dp))
                    IconPackOption(
                        label = stringResource(R.string.icon_pack_default),
                        subtitle = null,
                        selected = settings.iconPackPackage == null,
                        onClick = { onIconPackChange(null) },
                    )
                    state.iconPacks.forEach { pack ->
                        IconPackOption(
                            label = pack.label,
                            subtitle = pack.packageName,
                            selected = settings.iconPackPackage == pack.packageName,
                            onClick = { onIconPackChange(pack.packageName) },
                        )
                    }
                    if (state.iconPacks.isEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.icon_pack_empty),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.mutedText,
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    SettingTitle(
                        title = stringResource(R.string.settings_sort_title),
                        desc = stringResource(settings.sortMode.descRes()),
                    )
                    Spacer(Modifier.height(10.dp))
                    SegmentedControl(
                        options = SortMode.entries.map { stringResource(it.labelRes()) },
                        selectedIndex = settings.sortMode.ordinal,
                        onSelect = { onSortModeChange(SortMode.entries[it]) },
                    )
                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider(color = palette.divider, thickness = 1.dp)
                    Spacer(Modifier.height(16.dp))
                    SettingTitle(
                        title = stringResource(R.string.settings_usage_source_title),
                        desc = stringResource(
                            if (settings.usageSource == UsageSource.SYSTEM) {
                                R.string.settings_usage_source_desc_system
                            } else {
                                R.string.settings_usage_source_desc_local
                            },
                        ),
                    )
                    Spacer(Modifier.height(10.dp))
                    SegmentedControl(
                        options = UsageSource.entries.map { stringResource(it.labelRes()) },
                        selectedIndex = settings.usageSource.ordinal,
                        onSelect = { onUsageSourceChange(UsageSource.entries[it]) },
                    )
                    if (settings.usageSource == UsageSource.SYSTEM && !state.systemUsageGranted) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.settings_usage_permission_missing),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                        Spacer(Modifier.height(10.dp))
                        LauncherActionButton(
                            text = stringResource(R.string.settings_usage_open_access),
                            onClick = onOpenUsageAccess,
                        )
                    }
                }
            }
        }
        item(key = "section_appearance") {
            StaggerReveal(index = 3) { SectionLabel(stringResource(R.string.settings_section_appearance)) }
        }
        item(key = "card_appearance") {
            StaggerReveal(index = 4) {
                LauncherCard {
                    SettingTitle(
                        title = stringResource(R.string.settings_theme_title),
                        desc = stringResource(R.string.settings_theme_desc),
                    )
                    Spacer(Modifier.height(10.dp))
                    SegmentedControl(
                        options = ThemeMode.entries.map { stringResource(it.labelRes()) },
                        selectedIndex = settings.themeMode.ordinal,
                        onSelect = { onThemeModeChange(ThemeMode.entries[it]) },
                    )
                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider(color = palette.divider, thickness = 1.dp)
                    Spacer(Modifier.height(16.dp))
                    SettingTitle(
                        title = stringResource(R.string.settings_wallpaper_title),
                        desc = stringResource(R.string.settings_wallpaper_desc),
                    )
                    Spacer(Modifier.height(12.dp))
                    WallpaperPanel(
                        wallpaperUri = settings.wallpaperUri,
                        preset = settings.background,
                        onPick = onPickWallpaper,
                        onClear = onClearWallpaper,
                    )
                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider(color = palette.divider, thickness = 1.dp)
                    Spacer(Modifier.height(16.dp))
                    SettingTitle(
                        title = stringResource(R.string.settings_background_title),
                        desc = stringResource(R.string.settings_background_desc),
                    )
                    Spacer(Modifier.height(12.dp))
                    BackgroundPicker(
                        selected = if (settings.wallpaperUri == null) settings.background else null,
                        onSelect = onBackgroundChange,
                    )
                }
            }
        }
        item(key = "section_apps") {
            StaggerReveal(index = 5) { SectionLabel(stringResource(R.string.settings_section_apps)) }
        }
        item(key = "card_apps") {
            StaggerReveal(index = 6) {
                LauncherCard {
                    Text(
                        text = stringResource(R.string.settings_hidden_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.settings_hidden_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedText,
                    )
                    if (state.hiddenApps.isEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.settings_hidden_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.mutedText,
                        )
                    } else {
                        Spacer(Modifier.height(6.dp))
                        state.hiddenApps.forEach { app ->
                            HiddenAppRow(app = app, onUnhide = { onUnhideApp(app.packageName) })
                        }
                    }
                }
            }
        }
        item(key = "section_backup") {
            StaggerReveal(index = 7) { SectionLabel(stringResource(R.string.settings_section_backup)) }
        }
        item(key = "card_backup") {
            StaggerReveal(index = 8) {
                LauncherCard {
                    SettingTitle(
                        title = stringResource(R.string.settings_backup_title),
                        desc = stringResource(R.string.settings_backup_desc),
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        LauncherActionButton(
                            text = stringResource(R.string.settings_backup_export),
                            onClick = onExportBackup,
                            modifier = Modifier.weight(1f),
                        )
                        LauncherActionButton(
                            text = stringResource(R.string.settings_backup_import),
                            onClick = onImportBackup,
                            modifier = Modifier.weight(1f),
                            primary = false,
                        )
                    }
                }
            }
        }
        item(key = "section_dock") {
            StaggerReveal(index = 9) { SectionLabel(stringResource(R.string.settings_section_dock)) }
        }
        item(key = "card_dock") {
            StaggerReveal(index = 10) {
                LauncherCard {
                    Text(
                        text = stringResource(R.string.settings_dock_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(
                            R.string.settings_dock_desc,
                            settings.dockPackages.size,
                            MAX_DOCK_ITEMS,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedText,
                    )
                    if (state.dockApps.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = state.dockApps.joinToString(" · ") { it.label },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
        item(key = "section_about") {
            StaggerReveal(index = 11) { SectionLabel(stringResource(R.string.settings_section_about)) }
        }
        item(key = "card_about") {
            StaggerReveal(index = 12) {
                LauncherCard {
                    InfoRow(
                        label = stringResource(R.string.settings_about_name),
                        value = stringResource(R.string.app_name),
                    )
                    InfoRow(
                        label = stringResource(R.string.settings_about_version),
                        value = BuildConfig.VERSION_NAME,
                    )
                    InfoRow(
                        label = stringResource(R.string.settings_about_package),
                        value = BuildConfig.APPLICATION_ID,
                    )
                }
            }
        }
        item(key = "card_privacy") {
            Spacer(Modifier.height(12.dp))
            StaggerReveal(index = 8) {
                LauncherCard {
                    Text(
                        text = stringResource(R.string.settings_privacy_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.settings_privacy_body),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedText,
                    )
                }
            }
        }
        item(key = "card_permission") {
            Spacer(Modifier.height(12.dp))
            StaggerReveal(index = 8) {
                LauncherCard {
                    Text(
                        text = stringResource(R.string.settings_permission_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.settings_permission_body),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedText,
                    )
                }
            }
        }
    }
}

@Composable
private fun HiddenAppRow(app: AppEntry, onUnhide: () -> Unit) {
    val palette = LauncherDesign.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(palette.innerTile),
            contentAlignment = Alignment.Center,
        ) {
            EyeOffGlyph(Modifier.size(18.dp), palette.mutedText)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = app.label,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            Text(
                text = app.packageName,
                style = MaterialTheme.typography.bodySmall,
                color = palette.mutedText,
                maxLines = 1,
            )
        }
        Spacer(Modifier.width(8.dp))
        LauncherActionButton(
            text = stringResource(R.string.action_unhide),
            onClick = onUnhide,
            primary = false,
        )
    }
}

@Composable
private fun IconPackOption(
    label: String,
    subtitle: String?,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val palette = LauncherDesign.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .pressable(
                onClick = onClick,
                shape = RoundedCornerShape(14.dp),
                pressedScale = 0.98f,
                contentDescription = label,
            )
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.mutedText,
                    maxLines = 1,
                )
            }
        }
        if (selected) {
            Spacer(Modifier.width(8.dp))
            CheckGlyph(Modifier.size(18.dp), MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun SettingTitle(title: String, desc: String) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = desc,
            style = MaterialTheme.typography.bodySmall,
            color = LauncherDesign.palette.mutedText,
        )
    }
}

@Composable
private fun WallpaperPanel(
    wallpaperUri: String?,
    preset: BackgroundPreset,
    onPick: () -> Unit,
    onClear: () -> Unit,
) {
    val palette = LauncherDesign.palette
    val colors = MaterialTheme.colorScheme
    val preview = rememberWallpaperBitmap(wallpaperUri, maxDimension = 512)
    val presetLabel = stringResource(preset.labelRes())
    val previewDesc = stringResource(R.string.wallpaper_preview)
    val previewShape = RoundedCornerShape(20.dp)
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(previewShape)
                    .background(Brush.verticalGradient(backgroundColors(preset, palette.isDark)))
                    .border(1.dp, palette.cardBorder, previewShape)
                    .semantics { contentDescription = previewDesc },
            ) {
                if (preview != null) {
                    Image(
                        bitmap = preview,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = if (wallpaperUri != null) {
                        stringResource(R.string.wallpaper_active_image)
                    } else {
                        stringResource(R.string.wallpaper_active_gradient, presetLabel)
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(
                        if (wallpaperUri != null) R.string.wallpaper_hint_image else R.string.wallpaper_hint_gradient,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.mutedText,
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            LauncherActionButton(
                text = stringResource(R.string.wallpaper_pick),
                onClick = onPick,
                modifier = Modifier.weight(1f),
                leadingIcon = { tint -> ImageGlyph(Modifier.size(18.dp), tint) },
            )
            if (wallpaperUri != null) {
                LauncherActionButton(
                    text = stringResource(R.string.wallpaper_clear),
                    onClick = onClear,
                    modifier = Modifier.weight(1f),
                    primary = false,
                )
            }
        }
    }
}

@Composable
private fun BackgroundPicker(
    selected: BackgroundPreset?,
    onSelect: (BackgroundPreset) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LauncherDesign.palette
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        BackgroundPreset.entries.forEach { preset ->
            val isSelected = preset == selected
            val label = stringResource(preset.labelRes())
            val swatchScale by animateFloatAsState(
                targetValue = if (isSelected) 1.04f else 1f,
                animationSpec = LauncherMotion.settleSpring,
                label = "presetScale",
            )
            Column(
                modifier = Modifier
                    .width(68.dp)
                    .pressable(
                        onClick = { onSelect(preset) },
                        shape = RoundedCornerShape(18.dp),
                        backgroundColor = if (isSelected) palette.accentSoft else androidx.compose.ui.graphics.Color.Transparent,
                        pressedScale = 0.94f,
                        role = Role.RadioButton,
                        selected = isSelected,
                        contentDescription = label,
                    )
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .graphicsLayer {
                            scaleX = swatchScale
                            scaleY = swatchScale
                        }
                        .clip(CircleShape)
                        .background(Brush.linearGradient(backgroundColors(preset, palette.isDark)))
                        .border(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) colors.primary else palette.cardBorder,
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(palette.card),
                            contentAlignment = Alignment.Center,
                        ) {
                            CheckGlyph(modifier = Modifier.size(13.dp), tint = colors.primary)
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSelected) palette.onAccentSoft else palette.mutedText,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }
    }
}
