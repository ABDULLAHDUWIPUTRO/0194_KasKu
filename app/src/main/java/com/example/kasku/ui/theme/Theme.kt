package com.example.kasku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val KasKuColorScheme = lightColorScheme(
    primary = PrimaryGreen,
    onPrimary = Color.White,
    secondary = SecondaryTeal,
    onSecondary = Color.White,
    background = SurfaceLight,
    surface = Color.White,
    error = PengeluaranRed,
)

@Composable
fun KasKuTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KasKuColorScheme,
        typography = Typography,
        content = content
    )
}