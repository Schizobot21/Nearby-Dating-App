package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CyberVoid
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta

/**
 * Tactile 3D pressable button with thick glowing border, outset neon halo,
 * inset top highlight bevel, extruded base lip, and spring-depressed press state.
 */
@Composable
fun Cyber3DButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accentColor: Color = NeonCyan,
    secondaryAccent: Color = NeonMagenta,
    faceColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    lipColor: Color = accentColor.copy(alpha = 0.55f),
    cornerRadius: Dp = 16.dp,
    lipDepth: Dp = 4.dp,
    glowIntensity: Float = 0.85f,
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val offsetY by animateDpAsState(
        targetValue = if (pressed && enabled) lipDepth - 1.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "cyber3d_offset"
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "cyber3d_scale"
    )
    val glowAlpha = if (!enabled) 0f else if (pressed) 0.2f * glowIntensity else 0.42f * glowIntensity

    val shape = RoundedCornerShape(cornerRadius)
    val effectiveFace = if (enabled) faceColor else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    val effectiveBorder = if (enabled) accentColor else MaterialTheme.colorScheme.outline

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .drawBehind {
                if (glowAlpha > 0.04f) {
                    val r = cornerRadius.toPx()
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                accentColor.copy(alpha = glowAlpha * 0.65f),
                                secondaryAccent.copy(alpha = glowAlpha * 0.55f)
                            )
                        ),
                        cornerRadius = CornerRadius(r, r),
                        style = Stroke(width = 8.dp.toPx())
                    )
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                accentColor.copy(alpha = glowAlpha),
                                secondaryAccent.copy(alpha = glowAlpha * 0.85f)
                            )
                        ),
                        cornerRadius = CornerRadius(r, r),
                        style = Stroke(width = 3.dp.toPx())
                    )
                }
            }
    ) {
        // 3D Extruded Bottom Lip
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = lipDepth)
                .clip(shape)
                .background(if (enabled) lipColor else MaterialTheme.colorScheme.outlineVariant)
                .border(
                    width = 1.dp,
                    color = effectiveBorder.copy(alpha = 0.45f),
                    shape = shape
                )
        )

        // Top Pressable Face
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .offset(y = offsetY)
                .clip(shape)
                .background(effectiveFace)
                .drawBehind {
                    // Glowing inset top highlight bevel
                    drawLine(
                        brush = Brush.horizontalGradient(
                            listOf(
                                Color.White.copy(alpha = if (pressed) 0.14f else 0.42f),
                                accentColor.copy(alpha = if (pressed) 0.25f else 0.55f),
                                Color.White.copy(alpha = if (pressed) 0.10f else 0.30f)
                            )
                        ),
                        start = Offset(cornerRadius.toPx() * 0.5f, 2.dp.toPx()),
                        end = Offset(size.width - cornerRadius.toPx() * 0.5f, 2.dp.toPx()),
                        strokeWidth = 2.dp.toPx()
                    )
                }
                .border(
                    border = BorderStroke(
                        width = 2.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                effectiveBorder,
                                if (enabled) secondaryAccent.copy(alpha = 0.85f) else effectiveBorder
                            )
                        )
                    ),
                    shape = shape
                )
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick
                )
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

/**
 * Compact 3D pressable circular icon button (enforces 48.dp minimum touch target).
 */
@Composable
fun Cyber3DIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    accentColor: Color = NeonCyan,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    glowIntensity: Float = 0.7f,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val offsetY by animateDpAsState(
        targetValue = if (pressed) 3.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "cyber3d_icon_offset"
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "cyber3d_icon_scale"
    )

    Box(
        modifier = modifier
            .size(size.coerceAtLeast(48.dp))
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .drawBehind {
                if (glowIntensity > 0.05f) {
                    drawCircle(
                        color = accentColor.copy(alpha = (if (pressed) 0.16f else 0.30f) * glowIntensity),
                        radius = this.size.minDimension * 0.54f
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size - 4.dp)
                .offset(y = 3.dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.45f))
        )
        Box(
            modifier = Modifier
                .size(size - 4.dp)
                .offset(y = offsetY)
                .clip(CircleShape)
                .background(containerColor)
                .border(2.dp, accentColor, CircleShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick
                ),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}

/**
 * Shimmering loading skeleton card for Pulse feed refreshes and media loading.
 */
@Composable
fun CyberSkeletonCard(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "skeleton_shimmer")
    val alpha by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "skeleton_alpha"
    )
    val bone = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = alpha)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(bone))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(modifier = Modifier.width(120.dp).height(12.dp).clip(RoundedCornerShape(6.dp)).background(bone))
                    Box(modifier = Modifier.width(72.dp).height(10.dp).clip(RoundedCornerShape(5.dp)).background(bone))
                }
            }
            Box(modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)).background(bone))
            Box(modifier = Modifier.fillMaxWidth(0.75f).height(12.dp).clip(RoundedCornerShape(6.dp)).background(bone))
            Box(modifier = Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(14.dp)).background(bone))
            Spacer(Modifier.height(2.dp))
        }
    }
}

/**
 * Helper to pick contrasting text color over neon buttons.
 */
fun neonButtonContentColor(faceColor: Color): Color =
    if (faceColor == NeonCyan || faceColor == NeonMagenta) CyberVoid else Color.White
