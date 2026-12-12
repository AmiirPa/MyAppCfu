package com.example.ui.calm

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.ui.calm.reading.ArabicAwareText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.calm.ds.Radius
import com.example.ui.calm.ds.Space
import com.example.ui.calm.ds.hairline

/*
 * اجزای بصری مینیمال و خوانا برای صفحه‌های تمرین، آزمون، نتیجه و فهرست‌ها.
 */

@Composable
fun Modifier.accentWash(accent: Color, strength: Float = 1f): Modifier = this

enum class SegmentState { PENDING, CURRENT, CORRECT, WRONG, SKIPPED }

@Composable
fun SegmentedProgress(
    states: List<SegmentState>,
    accent: Color,
    modifier: Modifier = Modifier,
    height: Dp = 5.dp
) {
    val c = MaterialTheme.colorScheme
    val done = states.count { it == SegmentState.CORRECT || it == SegmentState.WRONG || it == SegmentState.SKIPPED }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = "پیشرفت: ${faDigits(done)} از ${faDigits(states.size)}" },
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        states.forEach { s ->
            val target = when (s) {
                SegmentState.CORRECT -> CalmSuccess
                SegmentState.WRONG -> c.error
                SegmentState.SKIPPED -> c.onSurfaceVariant.copy(alpha = 0.40f)
                SegmentState.CURRENT -> accent
                SegmentState.PENDING -> c.surfaceVariant
            }
            val color by animateColorAsState(target, tween(if (transitionsEnabled()) 180 else 0), label = "segment")
            Box(
                Modifier
                    .weight(1f)
                    .height(if (s == SegmentState.CURRENT) height + 1.5.dp else height)
                    .clip(RoundedCornerShape(50))
                    .background(color)
                    .align(Alignment.CenterVertically)
            )
        }
    }
}

@Composable
fun ResultStatTile(
    value: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(Radius.m),
        color = c.surfaceContainerLow,
        border = BorderStroke(hairline(), c.outlineVariant.copy(alpha = 0.7f)),
        modifier = modifier.heightIn(min = 72.dp)
    ) {
        Column(
            Modifier.padding(horizontal = Space.s, vertical = Space.m),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = readableAccent(color),
                maxLines = 1
            )
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = c.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ResultStatRow(correct: Int, wrong: Int, skipped: Int, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val fontScale = LocalDensity.current.fontScale
    val tiles: List<@Composable (Modifier) -> Unit> = listOf(
        { m -> ResultStatTile(faDigits(correct), "درست", CalmSuccess, m) },
        { m -> ResultStatTile(faDigits(wrong), "نادرست", c.error, m) },
        { m -> ResultStatTile(faDigits(skipped), "بی‌پاسخ", c.onSurfaceVariant, m) }
    )
    if (fontScale >= 1.5f) {
        Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Space.s)) {
            tiles.forEach { it(Modifier.fillMaxWidth()) }
        }
    } else {
        Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.s)) {
            tiles.forEach { it(Modifier.weight(1f)) }
        }
    }
}

@Composable
fun AccentStrip(accent: Color, modifier: Modifier = Modifier, height: Dp = 2.dp) {
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(accent.copy(alpha = 0.55f))
    )
}

@Composable
fun HGap(w: Dp = Space.s) = Box(Modifier.width(w))

@Composable
fun CompositionBar(
    parts: List<Pair<Int, Color>>,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp
) {
    val total = parts.sumOf { it.first }.coerceAtLeast(1)
    val track = MaterialTheme.colorScheme.surfaceVariant
    Row(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(track),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        parts.filter { it.first > 0 }.forEach { (n, color) ->
            Box(
                Modifier
                    .weight(n.toFloat() / total)
                    .height(height)
                    .background(color)
            )
        }
        val sum = parts.sumOf { it.first }
        if (sum < total) Box(Modifier.weight((total - sum).toFloat() / total))
    }
}
