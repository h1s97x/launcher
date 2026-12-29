package com.zenkit.launcher.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke

/**
 * 手写 Canvas 图标（24dp 网格、圆头描边），沿用 ZenKit 其他应用的做法，
 * 不引入 material-icons 扩展包，颜色统一由 tint 控制。
 */
@Composable
fun SearchGlyph(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Canvas(modifier) {
        val u = size.minDimension / 24f
        val sw = 2f * u
        drawCircle(tint, radius = 6.6f * u, center = Offset(10.6f * u, 10.6f * u), style = Stroke(sw))
        drawLine(tint, Offset(15.6f * u, 15.6f * u), Offset(20.4f * u, 20.4f * u), sw, StrokeCap.Round)
    }
}

@Composable
fun CloseGlyph(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Canvas(modifier) {
        val u = size.minDimension / 24f
        val sw = 2.2f * u
        drawLine(tint, Offset(6.5f * u, 6.5f * u), Offset(17.5f * u, 17.5f * u), sw, StrokeCap.Round)
        drawLine(tint, Offset(17.5f * u, 6.5f * u), Offset(6.5f * u, 17.5f * u), sw, StrokeCap.Round)
    }
}

@Composable
fun SettingsGlyph(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Canvas(modifier) {
        val u = size.minDimension / 24f
        val sw = 1.9f * u
        fun p(x: Float, y: Float) = Offset(x * u, y * u)
        drawLine(tint, p(3.5f, 8f), p(6.4f, 8f), sw, StrokeCap.Round)
        drawLine(tint, p(11.6f, 8f), p(20.5f, 8f), sw, StrokeCap.Round)
        drawCircle(tint, radius = 2.5f * u, center = p(9f, 8f), style = Stroke(sw))
        drawLine(tint, p(3.5f, 16f), p(12.4f, 16f), sw, StrokeCap.Round)
        drawLine(tint, p(17.6f, 16f), p(20.5f, 16f), sw, StrokeCap.Round)
        drawCircle(tint, radius = 2.5f * u, center = p(15f, 16f), style = Stroke(sw))
    }
}

@Composable
fun BackGlyph(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Canvas(modifier) {
        val u = size.minDimension / 24f
        val sw = 2f * u
        val stroke = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val path = Path().apply {
            moveTo(14.5f * u, 5f * u)
            lineTo(7.5f * u, 12f * u)
            lineTo(14.5f * u, 19f * u)
        }
        drawPath(path, tint, style = stroke)
    }
}

@Composable
fun PlayGlyph(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Canvas(modifier) {
        val u = size.minDimension / 24f
        val path = Path().apply {
            moveTo(8f * u, 5.6f * u)
            lineTo(18.6f * u, 12f * u)
            lineTo(8f * u, 18.4f * u)
            close()
        }
        drawPath(path, tint, style = Stroke(1.9f * u, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun InfoGlyph(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Canvas(modifier) {
        val u = size.minDimension / 24f
        val sw = 1.9f * u
        drawCircle(tint, radius = 8.6f * u, center = Offset(12f * u, 12f * u), style = Stroke(sw))
        drawLine(tint, Offset(12f * u, 11f * u), Offset(12f * u, 16.6f * u), sw, StrokeCap.Round)
        drawCircle(tint, radius = 1.15f * u, center = Offset(12f * u, 7.8f * u))
    }
}

@Composable
fun PinGlyph(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Canvas(modifier) {
        val u = size.minDimension / 24f
        val sw = 1.9f * u
        // 图钉：圆头 + 尖脚
        val head = Path().apply {
            moveTo(12f * u, 20.4f * u)
            lineTo(7.4f * u, 12.2f * u)
            quadraticTo(5.4f * u, 8.2f * u, 9f * u, 6.4f * u)
            lineTo(15f * u, 6.4f * u)
            quadraticTo(18.6f * u, 8.2f * u, 16.6f * u, 12.2f * u)
            close()
        }
        drawPath(head, tint, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(tint, Offset(8.4f * u, 4.6f * u), Offset(15.6f * u, 4.6f * u), sw, StrokeCap.Round)
    }
}

@Composable
fun TrashGlyph(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Canvas(modifier) {
        val u = size.minDimension / 24f
        val sw = 1.9f * u
        fun p(x: Float, y: Float) = Offset(x * u, y * u)
        drawLine(tint, p(4.6f, 7f), p(19.4f, 7f), sw, StrokeCap.Round)
        drawLine(tint, p(9.4f, 7f), p(9.8f, 4.4f), sw, StrokeCap.Round)
        drawLine(tint, p(9.8f, 4.4f), p(14.2f, 4.4f), sw, StrokeCap.Round)
        drawLine(tint, p(14.2f, 4.4f), p(14.6f, 7f), sw, StrokeCap.Round)
        val body = Path().apply {
            moveTo(6.4f * u, 7f * u)
            lineTo(7.4f * u, 19.4f * u)
            quadraticTo(7.6f * u, 20.6f * u, 8.8f * u, 20.6f * u)
            lineTo(15.2f * u, 20.6f * u)
            quadraticTo(16.4f * u, 20.6f * u, 16.6f * u, 19.4f * u)
            lineTo(17.6f * u, 7f * u)
        }
        drawPath(body, tint, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(tint, p(10.2f, 10.6f), p(10.5f, 17f), sw * 0.85f, StrokeCap.Round)
        drawLine(tint, p(13.8f, 10.6f), p(13.5f, 17f), sw * 0.85f, StrokeCap.Round)
    }
}

/** 应用网格图标：2×2 圆角方块（空态使用）。 */
@Composable
fun AppsGlyph(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Canvas(modifier) {
        val u = size.minDimension / 24f
        val sw = 1.9f * u
        val cell = 6.4f * u
        val radius = CornerRadius(2.4f * u, 2.4f * u)
        val starts = listOf(
            Offset(4.4f * u, 4.4f * u),
            Offset(13.2f * u, 4.4f * u),
            Offset(4.4f * u, 13.2f * u),
            Offset(13.2f * u, 13.2f * u),
        )
        starts.forEach { topLeft ->
            drawRoundRect(
                color = tint,
                topLeft = topLeft,
                size = Size(cell, cell),
                cornerRadius = radius,
                style = Stroke(sw),
            )
        }
    }
}

/** 对勾图标：渐变预设选中标记。 */
@Composable
fun CheckGlyph(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Canvas(modifier) {
        val u = size.minDimension / 24f
        val sw = 2.4f * u
        val path = Path().apply {
            moveTo(5.5f * u, 12.4f * u)
            lineTo(10.2f * u, 17f * u)
            lineTo(18.6f * u, 7.4f * u)
        }
        drawPath(path, tint, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/** 图片图标：圆角相框 + 太阳 + 山形（选择图片按钮）。 */
@Composable
fun ImageGlyph(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Canvas(modifier) {
        val u = size.minDimension / 24f
        val sw = 1.9f * u
        drawRoundRect(
            color = tint,
            topLeft = Offset(3.6f * u, 5f * u),
            size = Size(16.8f * u, 14f * u),
            cornerRadius = CornerRadius(3f * u, 3f * u),
            style = Stroke(sw),
        )
        drawCircle(tint, radius = 1.5f * u, center = Offset(8.6f * u, 9.4f * u))
        val ridge = Path().apply {
            moveTo(5.6f * u, 17f * u)
            lineTo(10.2f * u, 12.6f * u)
            lineTo(13.2f * u, 15.4f * u)
            lineTo(15.8f * u, 12.8f * u)
            lineTo(18.4f * u, 16f * u)
        }
        drawPath(ridge, tint, style = Stroke(1.7f * u, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/** 铅笔图标：重命名应用。 */
@Composable
fun EditGlyph(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Canvas(modifier) {
        val u = size.minDimension / 24f
        val sw = 1.9f * u
        val body = Path().apply {
            moveTo(5f * u, 19f * u)
            lineTo(6.2f * u, 14.6f * u)
            lineTo(15.6f * u, 5.2f * u)
            lineTo(18.8f * u, 8.4f * u)
            lineTo(9.4f * u, 17.8f * u)
            close()
        }
        drawPath(body, tint, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(tint, Offset(13.4f * u, 7.4f * u), Offset(16.6f * u, 10.6f * u), sw, StrokeCap.Round)
    }
}

/** 斜杠眼睛图标：隐藏应用 / 不可见。 */
@Composable
fun EyeOffGlyph(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Canvas(modifier) {
        val u = size.minDimension / 24f
        val sw = 1.9f * u
        val eye = Path().apply {
            moveTo(3.4f * u, 12f * u)
            quadraticTo(12f * u, 4.4f * u, 20.6f * u, 12f * u)
            quadraticTo(12f * u, 19.6f * u, 3.4f * u, 12f * u)
            close()
        }
        drawPath(eye, tint, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawCircle(tint, radius = 2.8f * u, center = Offset(12f * u, 12f * u), style = Stroke(sw))
        drawLine(tint, Offset(5f * u, 19f * u), Offset(19f * u, 5f * u), sw, StrokeCap.Round)
    }
}

@Composable
fun FolderGlyph(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Canvas(modifier) {
        val u = size.minDimension / 24f
        val stroke = Stroke(1.9f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val path = Path().apply {
            moveTo(3.4f * u, 7.2f * u)
            lineTo(9.2f * u, 7.2f * u)
            lineTo(11f * u, 9.4f * u)
            lineTo(20.6f * u, 9.4f * u)
            lineTo(20.6f * u, 19f * u)
            lineTo(3.4f * u, 19f * u)
            close()
        }
        drawPath(path, tint, style = stroke)
    }
}
