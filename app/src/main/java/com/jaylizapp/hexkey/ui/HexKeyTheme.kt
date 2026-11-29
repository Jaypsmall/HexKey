package com.jaylizapp.hexkey.ui

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val GoldGradientBrush = Brush.linearGradient(
    colors = listOf(
        Color(0xFF8C6221), // Oro Oscuro / Sombra
        Color(0xFFFFF3A8), // Oro Brillante / Luz
        Color(0xFFC29B47)  // Oro Medio / Base
    ),
    start = Offset(0f, 0f),
    end = Offset.Infinite
)

@Composable
fun HexKeyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFFC29B47),
            surface = Color(0xFF161616),
            background = Color(0xFF121212)
        ),
        content = content
    )
}
