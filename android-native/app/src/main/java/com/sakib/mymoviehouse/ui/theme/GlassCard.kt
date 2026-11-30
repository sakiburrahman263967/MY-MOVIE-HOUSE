package com.sakib.mymoviehouse.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.BlurredEdgeTreatment
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Reusable Apple Vision Pro "Liquid Glass Neumorphism" card.
 * - translucent bg-white/5 fill
 * - backdrop blur (RenderEffect on API 31+; no-op below)
 * - thin border-white/10 + inset top highlight (1px white 0.2)
 * - soft outer shadow (8dp) + inset look
 * - rounded-3xl (24dp) pill-friendly
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    blur: Dp = 16.dp,
    contentPadding: Dp = 16.dp,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .shadow(elevation = 8.dp, shape = shape, ambientColor = GlassColors.Shadow, spotColor = GlassColors.Shadow, clip = false)
            .clip(shape)
            .background(GlassColors.GlassFill)
            .border(BorderStroke(1.dp, GlassColors.GlassBorder), shape)
            .drawWithContent {
                drawContent()
                // inset top highlight (1px white 0.2)
                drawLine(
                    color = GlassColors.GlassHighlight,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 1.dp.toPx(),
                )
            }
            .padding(contentPadding),
    ) { content() }
}

/** Modifier form: glass + blur applied to a container. */
fun Modifier.liquidGlass(
    shape: Shape = RoundedCornerShape(24.dp),
    blur: Dp = 16.dp,
): Modifier = this
    .shadow(elevation = 8.dp, shape = shape, ambientColor = GlassColors.Shadow, spotColor = GlassColors.Shadow, clip = false)
    .clip(shape)
    .background(GlassColors.GlassFill)
    .border(BorderStroke(1.dp, GlassColors.GlassBorder), shape)
    .blur(blur, BlurredEdgeTreatment.Unbounded)
    .drawWithContent {
        drawContent()
        drawLine(GlassColors.GlassHighlight, Offset(0f, 0f), Offset(size.width, 0f), strokeWidth = 1.dp.toPx())
    }

/** Pill button shape helper. */
val PillShape = RoundedCornerShape(50)

/** Glass pill button styling. */
@Composable
fun GlassPillButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = PillShape,
        color = GlassColors.GlassFillStrong,
        border = BorderStroke(1.dp, GlassColors.GlassBorder),
        shadowElevation = 6.dp,
        modifier = modifier,
    ) { content() }
}
