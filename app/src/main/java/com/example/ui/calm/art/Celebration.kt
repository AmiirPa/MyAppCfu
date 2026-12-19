package com.example.ui.calm.art

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.calm.CalmCard
import com.example.ui.calm.ProgressRing
import com.example.ui.calm.faDigits
import com.example.ui.calm.flatLook
import com.example.ui.calm.reading.ArabicAwareText as Text
import kotlinx.coroutines.delay

/*
 * نمایش نتیجهٔ زنده و خوش‌احساس: هالهٔ رنگی ملایم و پویانمایی فنری سبک ستاره‌ها بدون شلوغی.
 */

@Composable
fun ConfettiBurst(modifier: Modifier = Modifier, count: Int = 46, seed: Int = 7, originY: Float = 0.42f) = Unit

@Composable
fun ResultCelebration(
    fraction: Float,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
    caption: String? = null,
    ringSize: Dp = 112.dp,
    height: Dp = 200.dp
) {
    val c = MaterialTheme.colorScheme
    val f = fraction.coerceIn(0f, 1f)
    val good = f >= 0.5f
    val stars = when {
        f >= 0.85f -> 3
        f >= 0.5f -> 2
        f > 0f -> 1
        else -> 0
    }
    val ringColor = if (good) Color(0xFF15803D) else c.primary
    val flat = flatLook()
    val dark = c.background.red < 0.5f

    CalmCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("result_celebration"),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 22.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (flat || f <= 0f) Modifier
                    else Modifier.drawBehind {
                        val r = size.minDimension * 0.65f
                        val glowCenter = Offset(size.width * 0.5f, size.height * 0.34f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(ringColor.copy(alpha = if (dark) 0.16f else 0.09f), Color.Transparent),
                                center = glowCenter,
                                radius = r
                            ),
                            radius = r,
                            center = glowCenter
                        )
                    }
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ProgressRing(
                fraction = f,
                size = ringSize,
                stroke = 8.dp,
                label = "${faDigits((f * 100).toInt())}٪",
                barColor = ringColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = c.onSurface,
                textAlign = TextAlign.Center
            )
            if (stars > 0) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(3) { i ->
                        StarGlyph(lit = i < stars, delayMs = i * 95L, modifier = Modifier.size(22.dp))
                    }
                }
            }
            if (!caption.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = caption,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun StarGlyph(lit: Boolean, modifier: Modifier = Modifier, delayMs: Long = 0L) {
    val c = MaterialTheme.colorScheme
    val reduce = reduceMotion()
    val scale = remember(lit) { Animatable(if (!lit || reduce) 1f else 0.45f) }
    LaunchedEffect(lit, reduce) {
        if (lit && !reduce) {
            if (delayMs > 0L) delay(delayMs)
            scale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 420f)
            )
        } else {
            scale.snapTo(1f)
        }
    }
    Icon(
        imageVector = if (lit) Icons.Filled.Star else Icons.Outlined.StarBorder,
        contentDescription = null,
        tint = if (lit) Color(0xFFD97706) else c.outlineVariant,
        modifier = modifier.graphicsLayer {
            val s = scale.value
            scaleX = s
            scaleY = s
        }
    )
}

@Composable
fun ArtStage(modifier: Modifier = Modifier, accent: Color = MaterialTheme.colorScheme.primary, art: @Composable (Modifier) -> Unit) = Unit
