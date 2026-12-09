package com.peenak.noisecheck.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8BD3A4),
    background = Color(0xFF101312),
    surface = Color(0xFF171B1A),
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF2E9E5B),
    background = Color(0xFFF7F9F8),
    surface = Color(0xFFFFFFFF),
)

@Composable
fun NoiseCheckTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Keep brand colours consistent across devices rather than following Material You.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content,
    )
}
