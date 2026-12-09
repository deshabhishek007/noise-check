package com.peenak.noisecheck.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text

/** Brand tagline. */
const val BRAND_TAGLINE = "Know your noise"

private val ZoneGreenLight = Color(0xFF8BD3A4)

/**
 * The Noise Check mark: four equaliser bars in green → orange → red, matching the launcher icon.
 */
@Composable
fun BrandLogo(modifier: Modifier = Modifier, sizeDp: Int = 28) {
    Canvas(modifier = modifier.size(sizeDp.dp)) {
        val w = size.width
        val h = size.height
        val barW = w * 0.16f
        val gap = (w - barW * 4) / 3f
        val radius = CornerRadius(barW * 0.3f, barW * 0.3f)
        // heights as fractions of h; bottoms aligned.
        val heights = listOf(0.45f, 0.7f, 1.0f, 0.6f)
        val colors = listOf(ZoneGreenLight, ZoneGreen, ZoneOrange, ZoneRed)
        heights.forEachIndexed { i, frac ->
            val barH = h * frac
            val x = i * (barW + gap)
            drawRoundRect(
                color = colors[i],
                topLeft = Offset(x, h - barH),
                size = Size(barW, barH),
                cornerRadius = radius,
            )
        }
    }
}

/** Logo + wordmark + tagline, used in the app header. */
@Composable
fun BrandMark(modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        BrandLogo(sizeDp = 30)
        Column {
            Text(
                text = "Noise Check",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 10.dp),
            )
            Text(
                text = BRAND_TAGLINE,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 10.dp),
            )
        }
    }
}
