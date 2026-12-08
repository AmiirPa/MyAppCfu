package com.example.ui.calm

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.calm.ds.Radius
import com.example.ui.calm.ds.Space

/*
 * Graphics Pro (2): اجزای بصری مشترک صفحه‌های تمرین، آزمون، نتیجه، تنظیمات و فهرست‌ها.
 * فقط ظاهر — هیچ داده یا رفتاری را تغییر نمی‌دهد. همه از رنگ‌های تم ساخته می‌شوند
 * و در حالت روز/تیره/مشکی/رنگ پویا خوانا می‌مانند.
 */

/** شفافیت هالهٔ رنگی گوشهٔ کارت‌ها. */
private const val WASH_LIGHT = 0.10f
private const val WASH_DARK = 0.17f

/**
 * «هالهٔ رنگی» نرم در گوشهٔ آغاز کارت (در RTL گوشهٔ راست بالا) — به کارت‌ها عمق و رنگ می‌دهد
 * بی‌آنکه کنتراست متن را کم کند (حداکثر شفافیت ۱۷٪ و فقط در یک گوشه).
 */
@Composable
fun Modifier.accentWash(accent: Color, strength: Float = 1f): Modifier = if (com.example.ui.theme.isMinimalUi()) this.accentWashMinimal(accent = accent, strength = strength) else this.accentWashClassic(accent = accent, strength = strength)

@Composable
private fun Modifier.accentWashClassic(accent: Color, strength: Float = 1f): Modifier {
    val dark = MaterialTheme.colorScheme.background.luminanceApprox() < 0.5f
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val alpha = (if (dark) WASH_DARK else WASH_LIGHT) * strength
    return this.drawBehind {
        val center = Offset(if (rtl) size.width else 0f, 0f)
        val radius = maxOf(size.minDimension * 1.1f, 1f)
        drawRect(
            Brush.radialGradient(
                colors = listOf(accent.copy(alpha = alpha), accent.copy(alpha = alpha * 0.35f), Color.Transparent),
                center = center,
                radius = radius
            )
        )
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
private fun Modifier.accentWashMinimal(accent: Color, strength: Float = 1f): Modifier = this

private fun Color.luminanceApprox(): Float = 0.2126f * red + 0.7152f * green + 0.0722f * blue

/** وضعیت هر خانهٔ نوار پیشرفت قطعه‌ای. */
enum class SegmentState { PENDING, CURRENT, CORRECT, WRONG, SKIPPED }

/**
 * نوار پیشرفت قطعه‌ای آزمون: هر سؤال یک قطعه؛ درست سبز، نادرست قرمز، ردشده کم‌رنگ، فعلی رنگ تأکیدی.
 * در RTL از راست شروع می‌شود (Row خودش جهت را رعایت می‌کند). برای بیش از ۱۶ قطعه، ThinProgress بهتر است.
 */
@Composable
fun SegmentedProgress(
    states: List<SegmentState>,
    accent: Color,
    modifier: Modifier = Modifier,
    height: Dp = 6.dp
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
                SegmentState.SKIPPED -> c.onSurfaceVariant.copy(alpha = 0.45f)
                SegmentState.CURRENT -> accent
                SegmentState.PENDING -> c.surfaceVariant
            }
            val color by animateColorAsState(target, tween(if (transitionsEnabled()) 260 else 0), label = "segment")
            Box(
                Modifier
                    .weight(1f)
                    .height(if (s == SegmentState.CURRENT) height + 2.dp else height)
                    .clip(RoundedCornerShape(50))
                    .background(color)
                    .align(Alignment.CenterVertically)
            )
        }
    }
}

/** یک کاشی آمار کوچک (عدد درشت + برچسب) برای صفحه‌های نتیجه. */
@Composable
fun ResultStatTile(
    value: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    if (com.example.ui.theme.isMinimalUi()) ResultStatTileMinimal(value = value, label = label, color = color, modifier = modifier) else ResultStatTileClassic(value = value, label = label, color = color, modifier = modifier)
}

@Composable
private fun ResultStatTileClassic(
    value: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(Radius.m),
        color = color.copy(alpha = 0.10f),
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
                fontWeight = FontWeight.ExtraBold,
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
private fun ResultStatTileMinimal(
    value: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(Radius.m),
        color = color.copy(alpha = 0.10f),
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

/** ردیف سه‌تایی درست / نادرست / بی‌پاسخ زیر نمودار نتیجه؛ در فونت خیلی درشت زیر هم می‌چیند. */
@Composable
fun ResultStatRow(correct: Int, wrong: Int, skipped: Int, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val fontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale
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

/** نوار رنگی باریک گرادیانی بالای کارت‌های مهم (رنگ تأکیدی ← سوم). */
@Composable
fun AccentStrip(accent: Color, modifier: Modifier = Modifier, height: Dp = 4.dp) {
    if (com.example.ui.theme.isMinimalUi()) AccentStripMinimal(accent = accent, modifier = modifier, height = height) else AccentStripClassic(accent = accent, modifier = modifier, height = height)
}

@Composable
private fun AccentStripClassic(accent: Color, modifier: Modifier = Modifier, height: Dp = 4.dp) {
    val c = MaterialTheme.colorScheme
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(Brush.horizontalGradient(listOf(accent, androidx.compose.ui.graphics.lerp(accent, c.tertiary, 0.6f))))
    )
}

@Suppress("UNUSED_PARAMETER")
@Composable
private fun AccentStripMinimal(accent: Color, modifier: Modifier = Modifier, height: Dp = 4.dp) = Unit

/** فاصلهٔ کوچک افقی (کمکی). */
@Composable
fun HGap(w: Dp = Space.s) = Box(Modifier.width(w))

/**
 * نوار ترکیبی درست / نادرست / بی‌پاسخ (سهم هر کدام از کل) برای کارنامه‌ها.
 * در RTL از راست پر می‌شود؛ قطعه‌های صفر حذف می‌شوند.
 */
@Composable
fun CompositionBar(
    parts: List<Pair<Int, Color>>,
    modifier: Modifier = Modifier,
    height: Dp = 10.dp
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
