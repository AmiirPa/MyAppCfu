package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * A dynamic ambient background container that renders gentle floating glowing
 * gradient orbs behind UI content to make the app environment lively, modern, and reactive.
 */
@Composable
fun DynamicAmbientBackground(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    if (!enabled) {
        Box(modifier = modifier) { content() }
        return
    }

    val infiniteTransition = rememberInfiniteTransition(label = "ambient_glow")

    val pulse1 by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse1"
    )

    val pulse2 by infiniteTransition.animateFloat(
        initialValue = 1.1f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse2"
    )

    val offsetX by infiniteTransition.animateFloat(
        initialValue = -40f,
        targetValue = 40f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "offsetX"
    )

    val primaryColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
    val tertiaryColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.06f)
    val secondaryColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.05f)

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Top-right glowing ambient orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primaryColor, Color.Transparent),
                    center = Offset(width * 0.85f + offsetX, height * 0.12f),
                    radius = (width * 0.65f) * pulse1
                ),
                center = Offset(width * 0.85f + offsetX, height * 0.12f),
                radius = (width * 0.65f) * pulse1
            )

            // Middle-left glowing ambient orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(tertiaryColor, Color.Transparent),
                    center = Offset(width * 0.15f - offsetX, height * 0.55f),
                    radius = (width * 0.75f) * pulse2
                ),
                center = Offset(width * 0.15f - offsetX, height * 0.55f),
                radius = (width * 0.75f) * pulse2
            )

            // Bottom-right secondary glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(secondaryColor, Color.Transparent),
                    center = Offset(width * 0.7f, height * 0.88f),
                    radius = (width * 0.55f) * pulse1
                ),
                center = Offset(width * 0.7f, height * 0.88f),
                radius = (width * 0.55f) * pulse1
            )
        }
        content()
    }
}
