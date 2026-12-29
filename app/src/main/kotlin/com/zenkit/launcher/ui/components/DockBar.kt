package com.zenkit.launcher.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.zenkit.launcher.R
import com.zenkit.launcher.domain.AppEntry
import com.zenkit.launcher.domain.IconShape
import com.zenkit.launcher.ui.theme.LauncherDesign
import com.zenkit.launcher.ui.theme.LauncherLargeShape
import com.zenkit.launcher.ui.theme.LauncherMotion
import com.zenkit.launcher.ui.theme.viewSwitchTransition

/** 底部常用栏：大圆角半透明托盘，图标等距排布；增减应用时淡入淡出，单击启动、长按弹出操作面板。 */
@Composable
fun DockBar(
    apps: List<AppEntry>,
    iconDp: Int,
    iconShape: IconShape,
    onLaunch: (AppEntry) -> Unit,
    onLongClick: (AppEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LauncherDesign.palette
    val desc = stringResource(R.string.home_dock_desc)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = desc },
        shape = LauncherLargeShape,
        color = palette.dock,
        border = BorderStroke(1.dp, palette.dockBorder),
        shadowElevation = if (palette.isDark) 0.dp else 2.dp,
    ) {
        AnimatedContent(
            targetState = apps,
            transitionSpec = { viewSwitchTransition() },
            label = "dockApps",
        ) { currentApps ->
            if (currentApps.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 22.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.home_dock_empty),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedText,
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    currentApps.forEach { app ->
                        key(app.key) {
                            DockItem(
                                app = app,
                                iconDp = iconDp,
                                iconShape = iconShape,
                                onLaunch = onLaunch,
                                onLongClick = onLongClick,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DockItem(
    app: AppEntry,
    iconDp: Int,
    iconShape: IconShape,
    onLaunch: (AppEntry) -> Unit,
    onLongClick: (AppEntry) -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) LauncherMotion.DOCK_PRESS_SCALE else 1f,
        animationSpec = LauncherMotion.pressSpring,
        label = "dockItemPress",
    )
    Box(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .combinedClickable(
                interactionSource = interaction,
                indication = ripple(bounded = false, radius = 32.dp),
                role = Role.Button,
                onClick = { onLaunch(app) },
                onLongClick = { onLongClick(app) },
            )
            .semantics { contentDescription = app.label }
            .padding(6.dp),
    ) {
        AppIcon(app = app, size = iconDp.dp, iconShape = iconShape)
    }
}
