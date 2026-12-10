package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/**
 * Geometric 6-petal Islamic girih rosette emblem for Al-Fatwa AI.
 */
@Composable
fun AlFatwaLogo(
    color: Color,
    size: Dp = 28.dp,
    contentDescriptionText: String? = null,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .size(size)
            .then(
                if (contentDescriptionText != null) {
                    Modifier.semantics { contentDescription = contentDescriptionText }
                } else {
                    Modifier
                }
            )
    ) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val scale = this.size.minDimension / 64f

        fun pt(r: Float, deg: Double): Offset {
            val rad = Math.toRadians(deg)
            return Offset(
                x = cx + (r * scale * cos(rad)).toFloat(),
                y = cy + (r * scale * sin(rad)).toFloat()
            )
        }

        // 3 pointed diamond kites (-90, 30, 150 deg) leaving a clean central white 6-pointed star
        for (baseDeg in listOf(-90.0, 30.0, 150.0)) {
            val top = pt(30.5f, baseDeg)
            val right = pt(21.5f, baseDeg + 20.0)
            val inner = pt(9.0f, baseDeg)
            val left = pt(21.5f, baseDeg - 20.0)
            val kite = Path().apply {
                moveTo(top.x, top.y)
                lineTo(right.x, right.y)
                lineTo(inner.x, inner.y)
                lineTo(left.x, left.y)
                close()
            }
            drawPath(kite, color = color)
        }

        // 3 wide geometric chevron shields (-30, 90, 210 deg)
        for (baseDeg in listOf(-30.0, 90.0, 210.0)) {
            val outer = pt(28.5f, baseDeg)
            val outerR = pt(25.0f, baseDeg + 23.0)
            val waistR = pt(15.0f, baseDeg + 25.0)
            val inner = pt(9.0f, baseDeg)
            val waistL = pt(15.0f, baseDeg - 25.0)
            val outerL = pt(25.0f, baseDeg - 23.0)
            val shield = Path().apply {
                moveTo(outer.x, outer.y)
                lineTo(outerR.x, outerR.y)
                lineTo(waistR.x, waistR.y)
                lineTo(inner.x, inner.y)
                lineTo(waistL.x, waistL.y)
                lineTo(outerL.x, outerL.y)
                close()
            }
            drawPath(shield, color = color)
        }
    }
}

/**
 * Coral-orange AI magnifying glass with sparkles icon matching the pinned starter pills.
 */
@Composable
fun AiMagnifierSparkleIcon(
    color: Color,
    size: Dp = 28.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokeWidth = w * 0.105f
        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Magnifying glass ring
        val ringCenter = Offset(w * 0.44f, h * 0.47f)
        val ringRadius = w * 0.30f
        drawCircle(
            color = color,
            radius = ringRadius,
            center = ringCenter,
            style = stroke
        )

        // Handle angled bottom-left
        drawLine(
            color = color,
            start = Offset(w * 0.22f, h * 0.69f),
            end = Offset(w * 0.08f, h * 0.87f),
            strokeWidth = strokeWidth * 1.25f,
            cap = StrokeCap.Round
        )

        // Crisp "A" and "I" vector strokes inside the lens
        val textStroke = Stroke(width = w * 0.075f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val aPath = Path().apply {
            moveTo(w * 0.30f, h * 0.57f)
            lineTo(w * 0.38f, h * 0.37f)
            lineTo(w * 0.46f, h * 0.57f)
            moveTo(w * 0.33f, h * 0.51f)
            lineTo(w * 0.43f, h * 0.51f)
        }
        drawPath(aPath, color = color, style = textStroke)

        drawLine(
            color = color,
            start = Offset(w * 0.55f, h * 0.37f),
            end = Offset(w * 0.55f, h * 0.57f),
            strokeWidth = w * 0.075f,
            cap = StrokeCap.Round
        )

        // Two four-point sparkles on the upper-right
        fun drawSparkle(cx: Float, cy: Float, r: Float) {
            val sp = Path().apply {
                moveTo(cx, cy - r)
                quadraticTo(cx, cy, cx + r, cy)
                quadraticTo(cx, cy, cx, cy + r)
                quadraticTo(cx, cy, cx - r, cy)
                quadraticTo(cx, cy, cx, cy - r)
                close()
            }
            drawPath(sp, color = color)
        }
        drawSparkle(w * 0.80f, h * 0.17f, w * 0.11f)
        drawSparkle(w * 0.90f, h * 0.36f, w * 0.07f)
    }
}

/**
 * Coral-orange speech bubble with question mark icon matching the third starter pill.
 */
@Composable
fun SpeechQuestionIcon(
    color: Color,
    size: Dp = 28.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = w * 0.105f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Rounded speech bubble with bottom-left tail
        val bubble = Path().apply {
            moveTo(w * 0.50f, h * 0.14f)
            cubicTo(w * 0.74f, h * 0.14f, w * 0.88f, h * 0.30f, w * 0.88f, h * 0.49f)
            cubicTo(w * 0.88f, h * 0.68f, w * 0.74f, h * 0.83f, w * 0.50f, h * 0.83f)
            cubicTo(w * 0.41f, h * 0.83f, w * 0.33f, h * 0.81f, w * 0.27f, h * 0.77f)
            lineTo(w * 0.13f, h * 0.84f)
            lineTo(w * 0.18f, h * 0.68f)
            cubicTo(w * 0.14f, h * 0.62f, w * 0.12f, h * 0.56f, w * 0.12f, h * 0.49f)
            cubicTo(w * 0.12f, h * 0.30f, w * 0.26f, h * 0.14f, w * 0.50f, h * 0.14f)
            close()
        }
        drawPath(bubble, color = color, style = stroke)

        // Question mark curve
        val qStroke = Stroke(width = w * 0.095f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val qPath = Path().apply {
            moveTo(w * 0.41f, h * 0.40f)
            cubicTo(w * 0.41f, h * 0.31f, w * 0.59f, h * 0.31f, w * 0.59f, h * 0.40f)
            cubicTo(w * 0.59f, h * 0.47f, w * 0.50f, h * 0.49f, w * 0.50f, h * 0.55f)
        }
        drawPath(qPath, color = color, style = qStroke)

        drawCircle(
            color = color,
            radius = w * 0.052f,
            center = Offset(w * 0.50f, h * 0.65f)
        )
    }
}
