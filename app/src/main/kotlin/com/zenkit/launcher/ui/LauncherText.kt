package com.zenkit.launcher.ui

import androidx.annotation.StringRes
import com.zenkit.launcher.R
import com.zenkit.launcher.domain.BackgroundPreset
import com.zenkit.launcher.domain.IconShape
import com.zenkit.launcher.domain.IconSize
import com.zenkit.launcher.domain.SortMode
import com.zenkit.launcher.domain.ThemeMode
import com.zenkit.launcher.domain.UsageSource

@StringRes
fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.SYSTEM -> R.string.theme_system
    ThemeMode.LIGHT -> R.string.theme_light
    ThemeMode.DARK -> R.string.theme_dark
}

@StringRes
fun IconSize.labelRes(): Int = when (this) {
    IconSize.SMALL -> R.string.icon_size_small
    IconSize.MEDIUM -> R.string.icon_size_medium
    IconSize.LARGE -> R.string.icon_size_large
}

@StringRes
fun IconShape.labelRes(): Int = when (this) {
    IconShape.ROUNDED -> R.string.icon_shape_rounded
    IconShape.CIRCLE -> R.string.icon_shape_circle
    IconShape.SQUIRCLE -> R.string.icon_shape_squircle
    IconShape.SQUARE -> R.string.icon_shape_square
}

@StringRes
fun SortMode.labelRes(): Int = when (this) {
    SortMode.RECENT -> R.string.home_sort_recent
    SortMode.FREQUENCY -> R.string.home_sort_frequency
    SortMode.NAME -> R.string.home_sort_name
}

@StringRes
fun SortMode.descRes(): Int = when (this) {
    SortMode.RECENT -> R.string.settings_sort_desc_recent
    SortMode.FREQUENCY -> R.string.settings_sort_desc_frequency
    SortMode.NAME -> R.string.settings_sort_desc_name
}

@StringRes
fun BackgroundPreset.labelRes(): Int = when (this) {
    BackgroundPreset.AURORA -> R.string.preset_aurora
    BackgroundPreset.SUNSET -> R.string.preset_sunset
    BackgroundPreset.MINT -> R.string.preset_mint
    BackgroundPreset.VIOLET -> R.string.preset_violet
    BackgroundPreset.GRAPHITE -> R.string.preset_graphite
}

@StringRes
fun UsageSource.labelRes(): Int = when (this) {
    UsageSource.LOCAL -> R.string.usage_source_local
    UsageSource.SYSTEM -> R.string.usage_source_system
}

@StringRes
fun LauncherMessage.textRes(): Int = when (this) {
    LauncherMessage.LAUNCH_FAILED -> R.string.msg_launch_failed
    LauncherMessage.OPEN_INFO_FAILED -> R.string.msg_open_info_failed
    LauncherMessage.UNINSTALL_FAILED -> R.string.msg_uninstall_failed
    LauncherMessage.DOCK_FULL -> R.string.msg_dock_full
    LauncherMessage.WALLPAPER_FAILED -> R.string.msg_wallpaper_failed
    LauncherMessage.BACKUP_EXPORTED -> R.string.msg_backup_exported
    LauncherMessage.BACKUP_EXPORT_FAILED -> R.string.msg_backup_export_failed
    LauncherMessage.BACKUP_IMPORTED -> R.string.msg_backup_imported
    LauncherMessage.BACKUP_INVALID -> R.string.msg_backup_invalid
    LauncherMessage.USAGE_PERMISSION_MISSING -> R.string.msg_usage_permission_missing
}
