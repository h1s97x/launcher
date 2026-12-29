package com.zenkit.launcher.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zenkit.launcher.R
import com.zenkit.launcher.ui.theme.LauncherCardShape
import com.zenkit.launcher.ui.theme.LauncherDesign
import com.zenkit.launcher.ui.theme.LauncherMotion
import com.zenkit.launcher.ui.theme.LauncherPillShape
import com.zenkit.launcher.ui.theme.LauncherSmallShape

/**
 * 统一的可点击容器：按压缩放（spring 弹回）+ 圆角裁剪 + 背景 + 水波纹 + 触感反馈 + 无障碍语义。
 * 调用方在末尾追加 `.padding(...)` 即可让点击热区覆盖整块。
 */
@Composable
fun Modifier.pressable(
    onClick: () -> Unit,
    shape: Shape = RectangleShape,
    backgroundColor: Color = Color.Transparent,
    enabled: Boolean = true,
    pressedScale: Float = LauncherMotion.BUTTON_PRESS_SCALE,
    haptic: Boolean = true,
    role: Role? = Role.Button,
    onClickLabel: String? = null,
    selected: Boolean? = null,
    contentDescription: String? = null,
    border: BorderStroke? = null,
): Modifier {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) pressedScale else 1f,
        animationSpec = LauncherMotion.pressSpring,
        label = "pressScale",
    )
    val haptics = LocalHapticFeedback.current
    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .then(if (border != null) Modifier.border(border, shape) else Modifier)
        .clip(shape)
        .background(backgroundColor)
        .semantics {
            if (contentDescription != null) this.contentDescription = contentDescription
            if (selected != null) this.selected = selected
        }
        .clickable(
            interactionSource = interaction,
            indication = ripple(),
            enabled = enabled,
            onClickLabel = onClickLabel,
            role = role,
        ) {
            if (haptic) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        }
}

/** 列表项 / 卡片依次上浮淡入（错峰入场）。 */
@Composable
fun StaggerReveal(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        val steps = index.coerceIn(0, 8)
        if (steps > 0) kotlinx.coroutines.delay(steps * LauncherMotion.ENTER_STAGGER_MILLIS)
        visible = true
    }
    val progress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 280, easing = LauncherMotion.enterEasing),
        label = "staggerReveal",
    )
    Box(
        modifier = modifier.graphicsLayer {
            alpha = progress
            translationY = (1f - progress) * 20.dp.toPx()
        },
    ) {
        content()
    }
}

/** 大圆角卡片：24dp 圆角、1dp 细描边，浅色轻投影 / 深色仅描边。 */
@Composable
fun LauncherCard(
    modifier: Modifier = Modifier,
    contentPadding: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LauncherDesign.palette
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = LauncherCardShape,
        color = palette.card,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, palette.cardBorder),
        shadowElevation = if (palette.isDark) 0.dp else 1.dp,
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = LauncherDesign.palette.mutedText,
        modifier = modifier.padding(start = 6.dp, top = 14.dp, bottom = 6.dp),
    )
}

/** 圆底图标按钮（主页设置、设置页返回）：按压缩放 + 水波纹 + 触感反馈。 */
@Composable
fun CircleIconButton(
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    icon: @Composable (Color) -> Unit,
) {
    val palette = LauncherDesign.palette
    Box(
        modifier = modifier
            .size(size)
            .pressable(
                onClick = onClick,
                shape = CircleShape,
                backgroundColor = palette.card,
                pressedScale = 0.92f,
                contentDescription = contentDescription,
                border = BorderStroke(1.dp, palette.cardBorder),
            ),
        contentAlignment = Alignment.Center,
    ) {
        icon(MaterialTheme.colorScheme.onSurface)
    }
}

/** 分段选择器：浅色内槽 + 橙色选中胶囊，选中态颜色平滑过渡。 */
@Composable
fun SegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LauncherDesign.palette
    val colors = MaterialTheme.colorScheme
    val segmentShape = RoundedCornerShape(12.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(LauncherSmallShape)
            .background(palette.innerTile)
            .padding(3.dp),
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            val background by animateColorAsState(
                targetValue = if (selected) colors.primary else Color.Transparent,
                animationSpec = tween(200),
                label = "segmentBackground",
            )
            val contentColor by animateColorAsState(
                targetValue = if (selected) colors.onPrimary else palette.mutedText,
                animationSpec = tween(200),
                label = "segmentContent",
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .pressable(
                        onClick = { onSelect(index) },
                        shape = segmentShape,
                        backgroundColor = background,
                        pressedScale = 0.96f,
                        role = Role.RadioButton,
                        selected = selected,
                        contentDescription = label,
                    )
                    .padding(vertical = 10.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = contentColor,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }
    }
}

/** 胶囊操作按钮：主操作橙色实心，次操作浅色内槽。 */
@Composable
fun LauncherActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = true,
    enabled: Boolean = true,
    leadingIcon: (@Composable (Color) -> Unit)? = null,
) {
    val palette = LauncherDesign.palette
    val colors = MaterialTheme.colorScheme
    val background = if (primary) colors.primary else palette.innerTile
    val contentColor = if (primary) colors.onPrimary else colors.onSurface
    Row(
        modifier = modifier
            .height(46.dp)
            .alpha(if (enabled) 1f else 0.45f)
            .pressable(
                onClick = onClick,
                shape = LauncherPillShape,
                backgroundColor = background,
                enabled = enabled,
                pressedScale = 0.96f,
            )
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIcon != null) {
            leadingIcon(contentColor)
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = contentColor,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

/** 空态：双层同心圆 + 图标，首次出现淡入并弹性放大，可带一个恢复操作。 */
@Composable
fun LauncherEmptyState(
    title: String,
    desc: String,
    glyph: @Composable (Color, Modifier) -> Unit,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    val palette = LauncherDesign.palette
    val colors = MaterialTheme.colorScheme
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared = true }
    val scale by animateFloatAsState(
        targetValue = if (appeared) 1f else 0.86f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 300f),
        label = "emptyScale",
    )
    val alpha by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = tween(durationMillis = 220),
        label = "emptyAlpha",
    )
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(116.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    this.alpha = alpha
                },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(palette.accentSoft.copy(alpha = 0.6f)),
            )
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(palette.card)
                    .border(1.dp, palette.cardBorder, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                glyph(colors.primary, Modifier.size(30.dp))
            }
        }
        Spacer(Modifier.height(18.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = colors.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = desc,
            style = MaterialTheme.typography.bodySmall,
            color = palette.mutedText,
            textAlign = TextAlign.Center,
        )
        if (action != null) {
            Spacer(Modifier.height(18.dp))
            action()
        }
    }
}

/** 加载态：主色圆环 + 轨道底色 + 提示文字。 */
@Composable
fun LauncherLoadingState(modifier: Modifier = Modifier) {
    val palette = LauncherDesign.palette
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator(
            color = colors.primary,
            trackColor = palette.innerTile,
            strokeWidth = 3.5.dp,
            modifier = Modifier.size(40.dp),
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = stringResource(R.string.home_loading),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.mutedText,
        )
    }
}

@Composable
fun InfoRow(label: String, value: String, modifier: Modifier = Modifier) {
    val palette = LauncherDesign.palette
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.mutedText,
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.End,
        )
    }
}
