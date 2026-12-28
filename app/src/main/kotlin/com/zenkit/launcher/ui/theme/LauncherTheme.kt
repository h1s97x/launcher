package com.zenkit.launcher.ui.theme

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
import com.zenkit.launcher.domain.BackgroundPreset

/** 与 ZenKit 其他应用一致的大圆角体系。 */
val LauncherCardShape = RoundedCornerShape(24.dp)
val LauncherLargeShape = RoundedCornerShape(30.dp)
val LauncherSmallShape = RoundedCornerShape(16.dp)
val LauncherPillShape = RoundedCornerShape(percent = 50)

object LauncherMotion {
    const val PRESS_SCALE = 0.90f
    const val ENTER_DURATION_MS = 320
    const val ENTER_STAGGER_MS = 26L
    const val MAX_STAGGER_INDEX = 12
    const val SCREEN_DURATION_MS = 260
}

@Immutable
data class LauncherPalette(
    val isDark: Boolean,
    val gradient: List<Color>,
    val card: Color,
    val cardBorder: Color,
    val dock: Color,
    val dockBorder: Color,
    val mutedText: Color,
    val divider: Color,
    val innerTile: Color,
    val glow: Color,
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
        card = Color(0xFF17191F),
        cardBorder = Color(0xFF2A2E38),
        dock = Color(0xE617191F),
        dockBorder = Color(0xFF2A2E38),
        mutedText = Color(0xFF9AA0AC),
        divider = Color(0xFF23262E),
        innerTile = Color(0xFF23262C),
        glow = Color(0x6679A2FF),
    )
} else {
    LauncherPalette(
        isDark = false,
        gradient = backgroundColors(preset, false),
        card = Color(0xF2FFFFFF),
        cardBorder = Color(0x14121418),
        dock = Color(0xE6FFFFFF),
        dockBorder = Color(0x14121418),
        mutedText = Color(0xFF6E7480),
        divider = Color(0xFFEDEFF3),
        innerTile = Color(0xFFF1F4F8),
        glow = Color(0x552E6BE6),
    )
}

private val LightColors = lightColorScheme(
    primary = Color(0xFF2E6BE6),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE1EBFF),
    onPrimaryContainer = Color(0xFF0D2C6B),
    secondary = Color(0xFF4C82F0),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFFF2F3F6),
    onBackground = Color(0xFF121418),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF121418),
    surfaceVariant = Color(0xFFF2F4F7),
    onSurfaceVariant = Color(0xFF6C7280),
    outline = Color(0xFFD9DCE3),
    outlineVariant = Color(0xFFEAECF0),
    error = Color(0xFFE5484D),
    onError = Color(0xFFFFFFFF),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF79A2FF),
    onPrimary = Color(0xFF0A1B3F),
    primaryContainer = Color(0xFF1C3059),
    onPrimaryContainer = Color(0xFFDCE7FF),
    secondary = Color(0xFF8FB0FF),
    onSecondary = Color(0xFF0A1B3F),
    background = Color(0xFF0D0F13),
    onBackground = Color(0xFFF2F3F6),
    surface = Color(0xFF17191F),
    onSurface = Color(0xFFF2F3F6),
    surfaceVariant = Color(0xFF22252D),
    onSurfaceVariant = Color(0xFF9AA0AC),
    outline = Color(0xFF3A3F4B),
    outlineVariant = Color(0xFF262A33),
    error = Color(0xFFFF6B6F),
    onError = Color(0xFF2A0505),
)

private val LauncherTypography = Typography(
    headlineMedium = TextStyle(fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp),
    titleLarge = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontSize = 12.5.sp, lineHeight = 17.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium),
    labelMedium = TextStyle(fontSize = 12.5.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.3.sp),
    labelSmall = TextStyle(fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium),
)

private val LauncherShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = LauncherCardShape,
    extraLarge = LauncherLargeShape,
)

/** 桌面主题：随背景预设变化的渐变底色 + 白色半透明卡片，深浅色同源切换。 */
@Composable
fun LauncherTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    background: BackgroundPreset = BackgroundPreset.AURORA,
    content: @Composable () -> Unit,
) {
    val palette = paletteFor(background, darkTheme)
    CompositionLocalProvider(LocalLauncherPalette provides palette) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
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
