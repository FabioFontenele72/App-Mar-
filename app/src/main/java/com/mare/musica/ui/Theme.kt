package com.mare.musica.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val PurpleBlack = darkColorScheme(
    primary = Color(0xFFA855F7),
    onPrimary = Color.White,
    background = Color(0xFF09060F),
    onBackground = Color(0xFFF4ECFF),
    surface = Color(0xFF160E24),
    onSurface = Color(0xFFF4ECFF),
    surfaceVariant = Color(0xFF24153A),
    onSurfaceVariant = Color(0xFFA998C7),
    secondaryContainer = Color(0xFF3B2160),
    onSecondaryContainer = Color.White,
    error = Color(0xFFFF7A9A)
)

@Composable
fun MareTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = PurpleBlack, content = content)
