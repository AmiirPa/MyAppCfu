package com.example.ui.calm.art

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.calm.CalmCard
import com.example.ui.calm.ProgressRing
import com.example.ui.calm.faDigits
import com.example.ui.calm.reading.ArabicAwareText as Text

/*
 * نمایش نتیجهٔ مینیمال و تمیز (بدون کاغذرنگی، پرتو نور، ذرات و پویانمایی‌های سنگین).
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

    CalmCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("result_celebration"),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 22.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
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
                        StarGlyph(lit = i < stars, modifier = Modifier.size(22.dp))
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
fun StarGlyph(lit: Boolean, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    Icon(
        imageVector = if (lit) Icons.Filled.Star else Icons.Outlined.StarBorder,
        contentDescription = null,
        tint = if (lit) Color(0xFFD97706) else c.outlineVariant,
        modifier = modifier
    )
}

@Composable
fun ArtStage(modifier: Modifier = Modifier, accent: Color = MaterialTheme.colorScheme.primary, art: @Composable (Modifier) -> Unit) = Unit
