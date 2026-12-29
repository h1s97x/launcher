package com.zenkit.launcher.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zenkit.launcher.domain.AppEntry
import com.zenkit.launcher.domain.IconShape
import com.zenkit.launcher.ui.theme.LauncherDesign
import com.zenkit.launcher.ui.theme.LauncherMotion

/** 连续曲率超椭圆，用于「超椭圆」图标形状。 */
private val LauncherSquircleShape: Shape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val r = minOf(w, h) * 0.30f
    val k = 0.58f
    moveTo(r, 0f)
    lineTo(w - r, 0f)
    cubicTo(w - r + r * k, 0f, w, r - r * k, w, r)
    lineTo(w, h - r)
    cubicTo(w, h - r + r * k, w - r + r * k, h, w - r, h)
    lineTo(r, h)
    cubicTo(r - r * k, h, 0f, h - r + r * k, 0f, h - r)
    lineTo(0f, r)
    cubicTo(0f, r - r * k, r - r * k, 0f, r, 0f)
    close()
}

private fun iconShapeFor(shape: IconShape, size: Dp): Shape = when (shape) {
    IconShape.ROUNDED -> RoundedCornerShape(size * 0.24f)
    IconShape.CIRCLE -> CircleShape
    IconShape.SQUIRCLE -> LauncherSquircleShape
    IconShape.SQUARE -> RoundedCornerShape(size * 0.08f)
}

/** 应用图标：有真实图标时按所选形状裁切铺满，否则用橙色渐变 + 首字母兜底。 */
@Composable
fun AppIcon(
    app: AppEntry,
    size: Dp,
    modifier: Modifier = Modifier,
    iconShape: IconShape = IconShape.ROUNDED,
) {
    val palette = LauncherDesign.palette
    val shape = iconShapeFor(iconShape, size)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(palette.innerTile),
        contentAlignment = Alignment.Center,
    ) {
        val icon = app.icon
        if (icon != null) {
            Image(
                bitmap = icon,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            val colors = MaterialTheme.colorScheme
            val fallbackEnd = if (palette.isDark) Color(0xFFE9822D) else Color(0xFFED7B14)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.linearGradient(listOf(colors.primary, fallbackEnd))),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = app.label.trim().take(1).uppercase().ifEmpty { "?" },
                    color = colors.onPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = (size.value * 0.42f).sp,
                )
            }
        }
    }
}

/**
 * 桌面网格中的应用方块：入场时按索引错峰淡入上移 + 轻微放大，按压时回弹回缩并扩散水波纹。
 * 单击启动，长按弹出操作面板（应用信息 / 卸载 / 固定到底栏）。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppTile(
    app: AppEntry,
    iconDp: Int,
    iconShape: IconShape,
    index: Int,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) LauncherMotion.PRESS_SCALE else 1f,
        animationSpec = LauncherMotion.pressSpring,
        label = "appTilePress",
    )
    val enter = remember(app.key) { Animatable(0f) }
    LaunchedEffect(app.key) {
        enter.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = LauncherMotion.ENTER_MILLIS,
                delayMillis = (index.coerceAtMost(LauncherMotion.MAX_STAGGER_INDEX) * LauncherMotion.ENTER_STAGGER_MILLIS).toInt(),
                easing = LauncherMotion.enterEasing,
            ),
        )
    }
    Column(
        modifier = modifier
            .graphicsLayer {
                val progress = enter.value
                alpha = progress
                translationY = (1f - progress) * 14.dp.toPx()
                val scale = pressScale * (0.92f + 0.08f * progress)
                scaleX = scale
                scaleY = scale
            }
            .combinedClickable(
                interactionSource = interaction,
                indication = ripple(bounded = false, radius = 42.dp),
                role = Role.Button,
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .semantics { contentDescription = app.label }
            .padding(horizontal = 2.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AppIcon(app = app, size = iconDp.dp, iconShape = iconShape)
        Spacer(Modifier.height(6.dp))
        Text(
            text = app.label,
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurface,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
