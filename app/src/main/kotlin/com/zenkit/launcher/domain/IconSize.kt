package com.zenkit.launcher.domain

/** 图标档位：分别给出网格与底栏中的图标边长（dp）。 */
enum class IconSize(val iconDp: Int, val dockDp: Int) {
    SMALL(iconDp = 44, dockDp = 34),
    MEDIUM(iconDp = 54, dockDp = 40),
    LARGE(iconDp = 64, dockDp = 46),
}
