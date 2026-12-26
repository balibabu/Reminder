package com.reminders.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.sqrt

@Composable
fun ListGlyph(color: Color, size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size)) {
        val s = this.size.minDimension
        drawCircle(color)
        val dotR = s * 0.065f
        val stroke = s * 0.085f
        val start = s * 0.43f
        val end = s * 0.75f
        val cx = s * 0.29f
        listOf(0.31f, 0.5f, 0.69f).forEach { fy ->
            drawCircle(Color.White, radius = dotR, center = Offset(cx, s * fy))
            drawLine(
                Color.White,
                start = Offset(start, s * fy),
                end = Offset(end, s * fy),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
        }
    }
}

enum class ChevronDirection { LEFT, RIGHT, UP, DOWN }

@Composable
fun ChevronIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    direction: ChevronDirection = ChevronDirection.RIGHT,
    size: Dp = 24.dp,
    strokeWidth: Dp = 2.dp,
) {
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path()
        when (direction) {
            ChevronDirection.RIGHT -> {
                path.moveTo(w * 0.38f, h * 0.2f)
                path.lineTo(w * 0.68f, h * 0.5f)
                path.lineTo(w * 0.38f, h * 0.8f)
            }
            ChevronDirection.LEFT -> {
                path.moveTo(w * 0.62f, h * 0.2f)
                path.lineTo(w * 0.32f, h * 0.5f)
                path.lineTo(w * 0.62f, h * 0.8f)
            }
            ChevronDirection.UP -> {
                path.moveTo(w * 0.2f, h * 0.62f)
                path.lineTo(w * 0.5f, h * 0.32f)
                path.lineTo(w * 0.8f, h * 0.62f)
            }
            ChevronDirection.DOWN -> {
                path.moveTo(w * 0.2f, h * 0.38f)
                path.lineTo(w * 0.5f, h * 0.68f)
                path.lineTo(w * 0.8f, h * 0.38f)
            }
        }
        drawPath(path, tint, style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun SelectorIcon(tint: Color, modifier: Modifier = Modifier, size: Dp = 14.dp, strokeWidth: Dp = 1.8.dp) {
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = strokeWidth.toPx()
        val up = Path().apply {
            moveTo(w * 0.25f, h * 0.42f)
            lineTo(w * 0.5f, h * 0.17f)
            lineTo(w * 0.75f, h * 0.42f)
        }
        val down = Path().apply {
            moveTo(w * 0.25f, h * 0.58f)
            lineTo(w * 0.5f, h * 0.83f)
            lineTo(w * 0.75f, h * 0.58f)
        }
        drawPath(up, tint, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(down, tint, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun ClockIcon(tint: Color, modifier: Modifier = Modifier, size: Dp = 24.dp, strokeWidth: Dp = 1.8.dp) {
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val c = Offset(w / 2f, h / 2f)
        val stroke = strokeWidth.toPx()
        drawCircle(tint, radius = w * 0.4f, center = c, style = Stroke(stroke))
        drawLine(tint, c, Offset(c.x, h * 0.28f), stroke, cap = StrokeCap.Round)
        drawLine(tint, c, Offset(w * 0.68f, c.y + h * 0.08f), stroke, cap = StrokeCap.Round)
    }
}

@Composable
fun GlobeIcon(tint: Color, modifier: Modifier = Modifier, size: Dp = 24.dp, strokeWidth: Dp = 1.6.dp) {
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val c = Offset(w / 2f, h / 2f)
        val r = w * 0.4f
        val stroke = strokeWidth.toPx()
        drawCircle(tint, radius = r, center = c, style = Stroke(stroke))
        drawOval(tint, topLeft = Offset(c.x - r * 0.45f, c.y - r), size = Size(r * 0.9f, r * 2f), style = Stroke(stroke))
        drawLine(tint, Offset(c.x - r, c.y), Offset(c.x + r, c.y), stroke)
        listOf(-0.5f, 0.5f).forEach { fy ->
            val y = c.y + r * fy
            val half = r * sqrt(1f - fy * fy)
            drawLine(tint, Offset(c.x - half, y), Offset(c.x + half, y), stroke)
        }
    }
}

@Composable
fun EyeIcon(tint: Color, modifier: Modifier = Modifier, size: Dp = 24.dp, strokeWidth: Dp = 1.8.dp) {
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = strokeWidth.toPx()
        val path = Path().apply {
            moveTo(w * 0.12f, h * 0.5f)
            cubicTo(w * 0.3f, h * 0.2f, w * 0.7f, h * 0.2f, w * 0.88f, h * 0.5f)
            cubicTo(w * 0.7f, h * 0.8f, w * 0.3f, h * 0.8f, w * 0.12f, h * 0.5f)
            close()
        }
        drawPath(path, tint, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawCircle(tint, radius = w * 0.14f, center = Offset(w / 2f, h / 2f), style = Stroke(stroke))
    }
}

@Composable
fun SortIcon(tint: Color, modifier: Modifier = Modifier, size: Dp = 24.dp, strokeWidth: Dp = 1.8.dp) {
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = strokeWidth.toPx()
        val head = w * 0.16f
        listOf(Offset(w * 0.34f, h * 0.78f) to Offset(w * 0.34f, h * 0.22f), Offset(w * 0.66f, h * 0.22f) to Offset(w * 0.66f, h * 0.78f)).forEach { (from, to) ->
            drawLine(tint, from, to, stroke, cap = StrokeCap.Round)
            val dir = if (to.y < from.y) -1f else 1f
            drawLine(tint, to, Offset(to.x - head * 0.8f, to.y - dir * head), stroke, cap = StrokeCap.Round)
            drawLine(tint, to, Offset(to.x + head * 0.8f, to.y - dir * head), stroke, cap = StrokeCap.Round)
        }
    }
}

@Composable
fun RepeatIcon(tint: Color, modifier: Modifier = Modifier, size: Dp = 24.dp, strokeWidth: Dp = 1.8.dp) {
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = strokeWidth.toPx()
        val head = w * 0.16f
        val left = w * 0.18f
        val right = w * 0.82f
        val top = h * 0.32f
        val bottom = h * 0.68f
        drawLine(tint, Offset(left + head, top), Offset(right, top), stroke, cap = StrokeCap.Round)
        drawLine(tint, Offset(right, top), Offset(right - head * 0.7f, top - head * 0.7f), stroke, cap = StrokeCap.Round)
        drawLine(tint, Offset(right, top), Offset(right - head * 0.7f, top + head * 0.7f), stroke, cap = StrokeCap.Round)
        drawLine(tint, Offset(left, bottom), Offset(right - head, bottom), stroke, cap = StrokeCap.Round)
        drawLine(tint, Offset(left, bottom), Offset(left + head * 0.7f, bottom - head * 0.7f), stroke, cap = StrokeCap.Round)
        drawLine(tint, Offset(left, bottom), Offset(left + head * 0.7f, bottom + head * 0.7f), stroke, cap = StrokeCap.Round)
    }
}

@Composable
fun SelectIcon(tint: Color, modifier: Modifier = Modifier, size: Dp = 24.dp, strokeWidth: Dp = 1.8.dp) {
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = strokeWidth.toPx()
        drawCircle(tint, radius = w * 0.4f, center = Offset(w / 2f, h / 2f), style = Stroke(stroke))
        val check = Path().apply {
            moveTo(w * 0.32f, h * 0.52f)
            lineTo(w * 0.45f, h * 0.65f)
            lineTo(w * 0.7f, h * 0.37f)
        }
        drawPath(check, tint, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun AddListIcon(tint: Color, background: Color, modifier: Modifier = Modifier, size: Dp = 24.dp, strokeWidth: Dp = 1.8.dp) {
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = strokeWidth.toPx()
        drawRoundRect(
            tint,
            topLeft = Offset(w * 0.14f, h * 0.2f),
            size = Size(w * 0.6f, h * 0.56f),
            cornerRadius = CornerRadius(w * 0.14f),
            style = Stroke(stroke),
        )
        listOf(0.36f, 0.48f, 0.6f).forEach { fy ->
            drawLine(tint, Offset(w * 0.27f, h * fy), Offset(w * 0.6f, h * fy), stroke * 0.8f, cap = StrokeCap.Round)
        }
        drawCircle(background, radius = w * 0.19f, center = Offset(w * 0.76f, h * 0.76f))
        drawCircle(tint, radius = w * 0.16f, center = Offset(w * 0.76f, h * 0.76f))
        drawLine(background, Offset(w * 0.68f, h * 0.76f), Offset(w * 0.84f, h * 0.76f), stroke, cap = StrokeCap.Round)
        drawLine(background, Offset(w * 0.76f, h * 0.68f), Offset(w * 0.76f, h * 0.84f), stroke, cap = StrokeCap.Round)
    }
}

@Composable
fun CheckMark(tint: Color, modifier: Modifier = Modifier, size: Dp = 14.dp, strokeWidth: Dp = 2.dp) {
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.15f, h * 0.55f)
            lineTo(w * 0.42f, h * 0.8f)
            lineTo(w * 0.85f, h * 0.22f)
        }
        drawPath(path, tint, style = Stroke(strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}
