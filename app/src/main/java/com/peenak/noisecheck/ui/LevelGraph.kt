package com.peenak.noisecheck.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Hearing-safety thresholds (approximate dB). */
const val ORANGE_THRESHOLD = 70f
const val RED_THRESHOLD = 85f

val ZoneGreen = Color(0xFF2E9E5B)
val ZoneOrange = Color(0xFFE8912D)
val ZoneRed = Color(0xFFD6453D)

fun colorForDb(db: Float): Color = when {
    db >= RED_THRESHOLD -> ZoneRed
    db >= ORANGE_THRESHOLD -> ZoneOrange
    else -> ZoneGreen
}

/**
 * Draws the rolling dB [history] as a line over faint green/orange/red safety bands,
 * with dB axis labels on the left and dashed threshold gridlines at 70 & 85 dB.
 * The line color tracks the most recent reading's zone.
 */
@Composable
fun LevelGraph(
    history: List<Float>,
    modifier: Modifier = Modifier,
    minDb: Float = 20f,
    maxDb: Float = 120f,
    axisColor: Color = Color.Gray,
) {
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = TextStyle(fontSize = 10.sp, color = axisColor)

    Canvas(modifier = modifier.fillMaxWidth()) {
        val leftPad = 34f
        val plotWidth = size.width - leftPad
        val range = (maxDb - minDb).coerceAtLeast(1f)
        fun yFor(db: Float): Float {
            val clamped = db.coerceIn(minDb, maxDb)
            return size.height * (1f - (clamped - minDb) / range)
        }

        // Faint background zone bands (full width).
        drawZoneBands(yFor(RED_THRESHOLD), yFor(ORANGE_THRESHOLD))

        // dB axis labels every 20 dB on the left.
        var tick = (minDb / 20).toInt() * 20
        while (tick <= maxDb) {
            if (tick >= minDb) {
                val y = yFor(tick.toFloat())
                drawAxisLabel(textMeasurer, labelStyle, tick.toString(), y)
            }
            tick += 20
        }

        // Dashed threshold gridlines at 70 & 85.
        drawThreshold(yFor(ORANGE_THRESHOLD), leftPad, ZoneOrange)
        drawThreshold(yFor(RED_THRESHOLD), leftPad, ZoneRed)

        if (history.size < 2) return@Canvas

        val stepX = plotWidth / (history.size - 1)
        val path = Path()
        history.forEachIndexed { index, db ->
            val x = leftPad + index * stepX
            val y = yFor(db)
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }

        drawPath(
            path = path,
            color = colorForDb(history.last()),
            style = Stroke(width = 4f, cap = StrokeCap.Round),
        )
    }
}

private fun DrawScope.drawAxisLabel(
    measurer: TextMeasurer,
    style: TextStyle,
    text: String,
    y: Float,
) {
    val result = measurer.measure(text, style)
    drawText(result, topLeft = Offset(0f, labelTop(y, result.size.height, size.height)))
}

/** Top of a label centred on [y] but kept inside the graph, even one shorter than the label. */
internal fun labelTop(y: Float, labelHeight: Int, graphHeight: Float): Float =
    (y - labelHeight / 2f).coerceIn(0f, (graphHeight - labelHeight).coerceAtLeast(0f))

private fun DrawScope.drawThreshold(y: Float, leftPad: Float, color: Color) {
    drawLine(
        color = color.copy(alpha = 0.5f),
        start = Offset(leftPad, y),
        end = Offset(size.width, y),
        strokeWidth = 1.5f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)),
    )
}

private fun DrawScope.drawZoneBands(redY: Float, orangeY: Float) {
    val alpha = 0.14f
    drawRect(
        color = ZoneRed.copy(alpha = alpha),
        topLeft = Offset(0f, 0f),
        size = size.copy(height = redY),
    )
    drawRect(
        color = ZoneOrange.copy(alpha = alpha),
        topLeft = Offset(0f, redY),
        size = size.copy(height = (orangeY - redY).coerceAtLeast(0f)),
    )
    drawRect(
        color = ZoneGreen.copy(alpha = alpha),
        topLeft = Offset(0f, orangeY),
        size = size.copy(height = (size.height - orangeY).coerceAtLeast(0f)),
    )
}
