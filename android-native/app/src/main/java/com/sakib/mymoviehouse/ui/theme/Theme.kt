package com.sakib.mymoviehouse.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/** Apple Vision Pro style "Liquid Glass Neumorphism" theme. */
@Composable
fun LiquidGlassTheme(content: @Composable () -> Unit) {
    val scheme = darkColorScheme(
        primary = GlassColors.Accent,
        secondary = GlassColors.AccentCyan,
        background = GlassColors.BackgroundTop,
        surface = GlassColors.GlassFill,
        surfaceVariant = GlassColors.GlassFillStrong,
        onPrimary = Color.White,
        onSecondary = Color.White,
        onBackground = Color.White,
        onSurface = Color.White,
        onSurfaceVariant = GlassColors.TextSecondary,
        outline = GlassColors.GlassBorder,
    )
    MaterialTheme(colorScheme = scheme, typography = Typography, content = content)
}

/** Deep blurred gradient background used behind glass. */
@Composable
fun LiquidGlassBackground(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        GlassColors.BackgroundTop,
                        GlassColors.BackgroundMid,
                        GlassColors.BackgroundBottom,
                    )
                )
            )
    ) { content() }
}
