package com.zenkit.launcher.ui.theme

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zenkit.common.designsystem.ZenKitColors
import com.zenkit.launcher.domain.BackgroundPreset

/** 与 ZenKit v2 一致的大圆角体系：卡片 24dp、托盘 30dp、小控件 16dp。 */
val LauncherCardShape = RoundedCornerShape(24.dp)
val LauncherLargeShape = RoundedCornerShape(30.dp)
val LauncherSmallShape = RoundedCornerShape(16.dp)
val LauncherPillShape = RoundedCornerShape(percent = 50)

/** 全应用统一的动效节奏：页面轻快、按压回弹紧致、列表错峰入场。 */
object LauncherMotion {
    const val PAGE_MILLIS = 300
    const val VIEW_MILLIS = 260
    const val SCREEN_MILLIS = 320
    const val ENTER_MILLIS = 300
    const val ENTER_STAGGER_MILLIS = 26L
    const val MAX_STAGGER_INDEX = 12
    const val PRESS_SCALE = 0.90f
    const val DOCK_PRESS_SCALE = 0.88f
    const val BUTTON_PRESS_SCALE = 0.96f

    val enterEasing: Easing = FastOutSlowInEasing
    val exitEasing: Easing = FastOutLinearInEasing
    val fadeIn: FiniteAnimationSpec<Float> = tween(durationMillis = 210, easing = LinearOutSlowInEasing)
    val fadeOut: FiniteAnimationSpec<Float> = tween(durationMillis = 150, easing = FastOutLinearInEasing)
    val pressSpring = spring<Float>(dampingRatio = 0.62f, stiffness = 1100f, visibilityThreshold = 0.001f)
    val settleSpring = spring<Float>(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 420f)
}

/** 内容区切换（加载 / 空态 / 网格）：淡入并轻放大，避免硬切。 */
fun viewSwitchTransition(): ContentTransform =
    (fadeIn(LauncherMotion.fadeIn) +
        scaleIn(initialScale = 0.985f, animationSpec = tween(LauncherMotion.VIEW_MILLIS, easing = LauncherMotion.enterEasing))) togetherWith
        fadeOut(LauncherMotion.fadeOut)

/** 页面切换：按前进 / 返回方向水平滑入滑出，配合淡入淡出。 */
fun pageTransition(forward: Boolean): ContentTransform {
    val dir = if (forward) 1 else -1
    return (slideInHorizontally(
        animationSpec = tween(LauncherMotion.PAGE_MILLIS, easing = LauncherMotion.enterEasing),
    ) { width -> dir * width / 4 } + fadeIn(LauncherMotion.fadeIn)) togetherWith
        (slideOutHorizontally(
            animationSpec = tween(LauncherMotion.PAGE_MILLIS - 40, easing = LauncherMotion.exitEasing),
        ) { width -> -dir * width / 5 } + fadeOut(tween(140, easing = LauncherMotion.exitEasing)))
}

/**
 * 桌面扩展色板：沿用 ZenKit 暖灰 + 橙色主色，补充满 tonal 层次、语义色与壁纸可读性遮罩。
 * 渐变背景随预设切换，卡片、控件、文字与强调色统一来自这里，深浅色各一套。
 */
@Immutable
data class LauncherPalette(
    val isDark: Boolean,
    val gradient: List<Color>,
    val card: Color,
    val cardBorder: Color,
    val dock: Color,
    val dockBorder: Color,
    val mutedText: Color,
    val faintText: Color,
    val divider: Color,
    val innerTile: Color,
    val glow: Color,
    val accent: Color,
    val onAccent: Color,
    val accentSoft: Color,
    val onAccentSoft: Color,
    val error: Color,
    val errorSoft: Color,
    val success: Color,
    val successSoft: Color,
    val outline: Color,
    val scrim: Color,
    val wallpaperScrimTop: Color,
    val wallpaperScrimMid: Color,
    val wallpaperScrimBottom: Color,
    val text: Color,
)

/** 各背景预设的三段纵向渐变（浅色 / 深色各一套）。 */
fun backgroundColors(preset: BackgroundPreset, dark: Boolean): List<Color> = when (preset) {
    BackgroundPreset.AURORA -> if (dark) {
        listOf(Color(0xFF101A33), Color(0xFF0C1326), Color(0xFF070A14))
    } else {
        listOf(Color(0xFFEAF2FF), Color(0xFFE4EDFF), Color(0xFFF3F1FF))
    }

    BackgroundPreset.SUNSET -> if (dark) {
        listOf(Color(0xFF2A1622), Color(0xFF1D101C), Color(0xFF0D070B))
    } else {
        listOf(Color(0xFFFFEFE0), Color(0xFFFFE5EA), Color(0xFFF5EAFF))
    }

    BackgroundPreset.MINT -> if (dark) {
        listOf(Color(0xFF0B221F), Color(0xFF081A21), Color(0xFF050E10))
    } else {
        listOf(Color(0xFFE6FAF4), Color(0xFFE3F4FF), Color(0xFFEEF9F1))
    }

    BackgroundPreset.VIOLET -> if (dark) {
        listOf(Color(0xFF1C1338), Color(0xFF130E28), Color(0xFF090713))
    } else {
        listOf(Color(0xFFF0EAFF), Color(0xFFE8E3FF), Color(0xFFF8EDFF))
    }

    BackgroundPreset.GRAPHITE -> if (dark) {
        listOf(Color(0xFF191B21), Color(0xFF111318), Color(0xFF090A0C))
    } else {
        listOf(Color(0xFFF5F6F8), Color(0xFFEDEFF3), Color(0xFFF8F9FB))
    }
}

private fun paletteFor(preset: BackgroundPreset, dark: Boolean): LauncherPalette = if (dark) {
    LauncherPalette(
        isDark = true,
        gradient = backgroundColors(preset, true),
        card = ZenKitColors.DarkSurface,
        cardBorder = Color(0xFF3B3B41),
        dock = Color(0xEB2A2A2D),
        dockBorder = Color(0xFF3B3B41),
        mutedText = Color(0xFFB2B3B9),
        faintText = Color(0xFF94959B),
        divider = Color(0xFF3B3B41),
        innerTile = Color(0xFF212125),
        glow = Color(0x66FF9A45),
        accent = ZenKitColors.DarkAccent,
        onAccent = Color(0xFF231300),
        accentSoft = Color(0xFF4A3019),
        onAccentSoft = Color(0xFFFFC38F),
        error = Color(0xFFFF8A80),
        errorSoft = Color(0xFF4A1F1C),
        success = Color(0xFF7ADFA8),
        successSoft = Color(0xFF1D3A2A),
        outline = Color(0xFF4A4B52),
        scrim = Color(0x99000000),
        wallpaperScrimTop = Color(0xB3000000),
        wallpaperScrimMid = Color(0x80000000),
        wallpaperScrimBottom = Color(0xA6000000),
        text = ZenKitColors.DarkText,
    )
} else {
    LauncherPalette(
        isDark = false,
        gradient = backgroundColors(preset, false),
        card = ZenKitColors.LightSurface,
        cardBorder = Color(0xFFE4E6E9),
        dock = Color(0xF0FFFFFF),
        dockBorder = Color(0xFFE4E6E9),
        mutedText = Color(0xFF62646A),
        faintText = Color(0xFF7A7C82),
        divider = Color(0xFFE4E6E9),
        innerTile = Color(0xFFF2F3F5),
        glow = Color(0x55FE8B28),
        accent = ZenKitColors.Accent,
        onAccent = Color(0xFF231300),
        accentSoft = Color(0xFFFFEFE0),
        onAccentSoft = Color(0xFF964400),
        error = Color(0xFFBA1A1A),
        errorSoft = Color(0xFFFFE4E1),
        success = Color(0xFF1D7A4C),
        successSoft = Color(0xFFE1F4E9),
        outline = Color(0xFFC5C8CD),
        scrim = Color(0x66000000),
        wallpaperScrimTop = Color(0x99FFFFFF),
        wallpaperScrimMid = Color(0x73FFFFFF),
        wallpaperScrimBottom = Color(0xA6FFFFFF),
        text = ZenKitColors.LightText,
    )
}

private fun launcherColorScheme(p: LauncherPalette) = if (p.isDark) {
    darkColorScheme(
        primary = p.accent,
        onPrimary = p.onAccent,
        primaryContainer = p.accentSoft,
        onPrimaryContainer = p.onAccentSoft,
        secondary = p.mutedText,
        onSecondary = p.card,
        secondaryContainer = p.innerTile,
        onSecondaryContainer = p.text,
        tertiary = p.success,
        onTertiary = Color(0xFF062015),
        tertiaryContainer = p.successSoft,
        onTertiaryContainer = p.success,
        background = p.gradient[0],
        onBackground = p.text,
        surface = p.card,
        onSurface = p.text,
        surfaceVariant = p.innerTile,
        onSurfaceVariant = p.mutedText,
        surfaceContainerLowest = Color(0xFF1A1A1D),
        surfaceContainerLow = Color(0xFF222226),
        surfaceContainer = p.card,
        surfaceContainerHigh = Color(0xFF333338),
        surfaceContainerHighest = Color(0xFF3C3C43),
        surfaceDim = Color(0xFF161619),
        surfaceBright = Color(0xFF3A3A40),
        outline = p.outline,
        outlineVariant = p.divider,
        error = p.error,
        onError = Color(0xFF3B0906),
        errorContainer = p.errorSoft,
        onErrorContainer = p.error,
        scrim = p.scrim,
        inverseSurface = p.text,
        inverseOnSurface = Color(0xFF1D1D1D),
        inversePrimary = p.accent,
        surfaceTint = p.accent,
    )
} else {
    lightColorScheme(
        primary = p.accent,
        onPrimary = p.onAccent,
        primaryContainer = p.accentSoft,
        onPrimaryContainer = p.onAccentSoft,
        secondary = p.mutedText,
        onSecondary = p.card,
        secondaryContainer = p.innerTile,
        onSecondaryContainer = p.text,
        tertiary = p.success,
        onTertiary = Color.White,
        tertiaryContainer = p.successSoft,
        onTertiaryContainer = p.success,
        background = p.gradient[0],
        onBackground = p.text,
        surface = p.card,
        onSurface = p.text,
        surfaceVariant = p.innerTile,
        onSurfaceVariant = p.mutedText,
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF7F7F9),
        surfaceContainer = p.card,
        surfaceContainerHigh = Color(0xFFECEDEF),
        surfaceContainerHighest = Color(0xFFE5E6E9),
        surfaceDim = Color(0xFFE3E4E6),
        surfaceBright = Color(0xFFFFFFFF),
        outline = p.outline,
        outlineVariant = p.divider,
        error = p.error,
        onError = Color.White,
        errorContainer = p.errorSoft,
        onErrorContainer = p.error,
        scrim = p.scrim,
        inverseSurface = Color(0xFF2A2A2D),
        inverseOnSurface = Color(0xFFF5F5F5),
        inversePrimary = p.accent,
        surfaceTint = p.accent,
    )
}

private fun tabular(style: TextStyle) = style.copy(fontFeatureSettings = "tnum")

private val LauncherTypography = Typography(
    headlineMedium = tabular(
        TextStyle(fontSize = 40.sp, lineHeight = 44.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.8).sp),
    ),
    titleLarge = tabular(TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold)),
    titleMedium = tabular(TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold)),
    titleSmall = tabular(TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold)),
    bodyLarge = tabular(TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Normal)),
    bodyMedium = tabular(TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Normal)),
    bodySmall = tabular(TextStyle(fontSize = 12.5.sp, lineHeight = 17.sp, fontWeight = FontWeight.Normal)),
    labelLarge = tabular(TextStyle(fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium)),
    labelMedium = tabular(TextStyle(fontSize = 12.5.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.4.sp)),
    labelSmall = tabular(TextStyle(fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium)),
)

private val LauncherShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = LauncherCardShape,
    extraLarge = LauncherLargeShape,
)

/** 桌面主题：随背景预设变化的渐变底色 + 白色卡片 + ZenKit 橙色强调色，深浅色同源切换。 */
@Composable
fun LauncherTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    background: BackgroundPreset = BackgroundPreset.AURORA,
    content: @Composable () -> Unit,
) {
    val palette = paletteFor(background, darkTheme)
    CompositionLocalProvider(LocalLauncherPalette provides palette) {
        MaterialTheme(
            colorScheme = launcherColorScheme(palette),
            shapes = LauncherShapes,
            typography = LauncherTypography,
            content = content,
        )
    }
}

val LocalLauncherPalette = staticCompositionLocalOf { paletteFor(BackgroundPreset.AURORA, false) }

object LauncherDesign {
    val palette: LauncherPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalLauncherPalette.current
}
