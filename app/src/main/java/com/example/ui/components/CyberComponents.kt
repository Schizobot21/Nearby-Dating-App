package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ui.theme.CyberVoid
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta

/**
 * Full-bleed neon cyberpunk image backdrop with a smooth dark scrim for crisp foreground legibility.
 */
@Composable
fun CyberImageBackdrop(
    @DrawableRes imageRes: Int,
    scrimAlpha: Float = 0.72f,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(imageRes)
    } else null

    Box(modifier = modifier.fillMaxSize()) {
        AsyncImage(
            model = imageRes,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            CyberVoid.copy(alpha = (scrimAlpha + 0.08f).coerceAtMost(0.95f)),
                            CyberVoid.copy(alpha = scrimAlpha),
                            CyberVoid.copy(alpha = (scrimAlpha + 0.14f).coerceAtMost(0.98f))
                        )
                    )
                )
        )
    }
}

/**
 * Draws a subtle layered neon border glow matching the Cyberpunk cyan/magenta aesthetic.
 */
fun Modifier.neonGlowBorder(
    primaryColor: Color = NeonCyan,
    secondaryColor: Color = NeonMagenta,
    cornerRadius: Dp = 20.dp,
    borderWidth: Dp = 1.25.dp,
    glowIntensity: Float = 0.8f
): Modifier = this
    .drawBehind {
        if (glowIntensity > 0.05f) {
            val r = cornerRadius.toPx()
            val outerStroke = (6.dp * glowIntensity).toPx()
            val midStroke = (2.5.dp * glowIntensity).toPx()
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = 0.22f * glowIntensity),
                        secondaryColor.copy(alpha = 0.22f * glowIntensity)
                    )
                ),
                cornerRadius = CornerRadius(r, r),
                style = Stroke(width = outerStroke)
            )
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = 0.35f * glowIntensity),
                        secondaryColor.copy(alpha = 0.35f * glowIntensity)
                    )
                ),
                cornerRadius = CornerRadius(r, r),
                style = Stroke(width = midStroke)
            )
        }
    }
    .border(
        border = BorderStroke(
            width = borderWidth,
            brush = Brush.linearGradient(
                colors = listOf(
                    primaryColor.copy(alpha = 0.85f),
                    secondaryColor.copy(alpha = 0.75f)
                )
            )
        ),
        shape = RoundedCornerShape(cornerRadius)
    )
