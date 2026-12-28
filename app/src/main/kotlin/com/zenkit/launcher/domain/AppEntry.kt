package com.zenkit.launcher.domain

import androidx.compose.ui.graphics.ImageBitmap

/** 可启动的应用入口（一个 package 可能有多个 launcher activity）。 */
data class AppEntry(
    val packageName: String,
    val activityName: String,
    val label: String,
    val icon: ImageBitmap? = null,
) {
    val key: String get() = "$packageName/$activityName"
}
