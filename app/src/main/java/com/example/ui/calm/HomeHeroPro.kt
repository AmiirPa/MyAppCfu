package com.example.ui.calm

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.calm.art.ArtMedallion
import com.example.ui.calm.art.HeroBar
import com.example.ui.calm.art.HeroRing
import com.example.ui.calm.art.HeroTexture
import com.example.ui.calm.art.StudyDeskScene
import com.example.ui.calm.art.TwinkleStars
import com.example.ui.calm.art.darkGlow
import com.example.ui.calm.art.frosted
import com.example.ui.calm.art.grain
import com.example.ui.calm.art.layeredShadow
import com.example.ui.calm.art.reduceMotion
import com.example.ui.calm.art.rememberHeroGradient
import com.example.ui.calm.art.rememberLoop
import com.example.ui.calm.art.specular
import com.example.ui.calm.ds.Elevation
import com.example.ui.calm.ds.Radius
import com.example.ui.calm.ds.Space
import com.example.ui.calm.ds.Tint
import kotlin.math.cos
import kotlin.math.sin

/*
 * Graphics Pro — خانه
 * -------------------
 * فقط نمایش: کارت نمودار Canvas «نمای پیشرفت» با همان داده‌های پیشرفت و روزهای مطالعه.
 * (قاب قهرمانی خانه همان نسخهٔ main است؛ قاب جداگانهٔ Graphics Pro حذف شد تا تکراری نباشد.)
 * با «کاهش حرکت» همهٔ حرکت‌ها ایستا می‌شوند. RTL، ۳۶۰/۴۱۱/۸۴۰dp و مقیاس قلم ۱٫۶ در نظر گرفته شده است.
 */

/**
 * کارت «نمای پیشرفت»: نمودار ستونی Canvas درصد پیشرفت هر درس کنکور ۱۴۰۶ (رنگ همان درس، رشد فنری)
 * + نوار فعالیت ۲۸ روز اخیر. فقط نمایش همان داده‌های پیشرفت و روزهای مطالعه.
 */
@Composable
fun StudyInsightsCard(
    summaries: List<SubjectSummary>,
    studyDays: Set<Long>,
    today: Long,
    modifier: Modifier = Modifier
) {
    val konkoor = remember(summaries) { summaries.filter { countsInKonkoor1406(it.meta.id) && it.total > 0 } }
    if (konkoor.isEmpty()) return
    val c = MaterialTheme.colorScheme
    val active28 = remember(studyDays, today) { (0 until 28).count { (today - it) in studyDays } }
    val avg = remember(konkoor) {
        val t = konkoor.sumOf { it.total }
        if (t == 0) 0f else konkoor.sumOf { it.done }.toFloat() / t
    }
    Column(modifier.testTag("today_insights")) {
        SectionHeader("نمای پیشرفت")
        CalmCard(modifier = Modifier.padding(horizontal = ScreenPadding)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                InsightChip("${faDigits((avg * 100).toInt())}٪", "میانگین دروس", c.primary, Modifier.weight(1f))
                Spacer(Modifier.width(Space.s))
                InsightChip("${faDigits(active28)}/${faDigits(28)}", "روز فعال اخیر", c.tertiary, Modifier.weight(1f))
            }
            Spacer(Modifier.height(Space.l))
            SubjectBarsChart(konkoor)
            Spacer(Modifier.height(Space.l))
            Text(
                "۲۸ روز اخیر",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = c.onSurfaceVariant
            )
            Spacer(Modifier.height(Space.s))
            ActivityStrip(studyDays, today)
        }
    }
}

@Composable
private fun InsightChip(value: String, label: String, accent: Color, modifier: Modifier = Modifier) {
    if (com.example.ui.theme.isMinimalUi()) InsightChipMinimal(value = value, label = label, accent = accent, modifier = modifier) else InsightChipClassic(value = value, label = label, accent = accent, modifier = modifier)
}

@Composable
private fun InsightChipClassic(value: String, label: String, accent: Color, modifier: Modifier = Modifier) {
    Row(
        modifier
            .clip(RoundedCornerShape(Radius.m))
            .background(Brush.horizontalGradient(listOf(accent.copy(alpha = 0.16f), accent.copy(alpha = 0.05f))))
            .padding(horizontal = Space.m, vertical = Space.s)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(accent))
        Spacer(Modifier.width(Space.s))
        Column {
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun InsightChipMinimal(value: String, label: String, accent: Color, modifier: Modifier = Modifier) {
    Row(
        modifier
            .padding(vertical = Space.xs)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** ستون‌های گرادیانی با رشد پلکانی؛ اگر جا کم باشد افقی پیمایش می‌شود. */
@Composable
private fun SubjectBarsChart(items: List<SubjectSummary>) {
    if (com.example.ui.theme.isMinimalUi()) SubjectBarsChartMinimal(items = items) else SubjectBarsChartClassic(items = items)
}

@Composable
private fun SubjectBarsChartClassic(items: List<SubjectSummary>) {
    val c = MaterialTheme.colorScheme
    val reduce = reduceMotion()
    var started by remember { mutableStateOf(reduce) }
    LaunchedEffect(Unit) { started = true }
    val barArea = 112.dp
    val colWidth = 52.dp
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val needed = colWidth * items.size + Space.xs * (items.size - 1).coerceAtLeast(0)
        val scroll = needed > maxWidth
        val rowMod = if (scroll) Modifier.horizontalScroll(rememberScrollState()) else Modifier.fillMaxWidth()
        Row(
            rowMod.semantics {
                contentDescription = "نمودار پیشرفت دروس: " + items.joinToString("، ") {
                    "${it.meta.shortTitle} ${faDigits((it.fraction * 100).toInt())} درصد"
                }
            },
            horizontalArrangement = if (scroll) Arrangement.spacedBy(Space.xs) else Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            items.forEachIndexed { i, s ->
                val accent = readableAccent(s.meta.color)
                val target = if (started) s.fraction.coerceIn(0f, 1f) else 0f
                val v by animateFloatAsState(
                    targetValue = target,
                    animationSpec = if (reduce) tween(0) else tween(900, delayMillis = i * 70, easing = FastOutSlowInEasing),
                    label = "insightBar"
                )
                Column(Modifier.width(colWidth), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "${faDigits((s.fraction * 100).toInt())}٪",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(Space.xs))
                    val track = c.surfaceVariant
                    val grid = c.outlineVariant.copy(alpha = Tint.chartGrid)
                    Canvas(Modifier.width(22.dp).height(barArea)) {
                        val cr = CornerRadius(size.width / 2f, size.width / 2f)
                        // خطوط راهنمای ۲۵/۵۰/۷۵٪
                        for (k in 1..3) {
                            val y = size.height * (1f - k / 4f)
                            drawLine(grid, Offset(-size.width, y), Offset(size.width * 2f, y), strokeWidth = 1f)
                        }
                        drawRoundRect(track, cornerRadius = cr)
                        if (v > 0f) {
                            val h = (size.height * v).coerceAtLeast(size.width)
                            val top = size.height - h
                            drawRoundRect(
                                Brush.verticalGradient(listOf(lerp(accent, Color.White, 0.25f), accent), startY = top, endY = size.height),
                                topLeft = Offset(0f, top),
                                size = Size(size.width, h),
                                cornerRadius = cr
                            )
                            // سر درخشان
                            drawCircle(Color.White.copy(alpha = 0.85f), radius = size.width * 0.18f, center = Offset(size.width / 2f, top + size.width / 2f))
                        }
                    }
                    Spacer(Modifier.height(Space.xs))
                    Text(
                        s.meta.shortTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = c.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.heightIn(min = 30.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SubjectBarsChartMinimal(items: List<SubjectSummary>) {
    val c = MaterialTheme.colorScheme
    val reduce = true // minimal-ui: ستون‌های ایستا، بدون رشد پلکانی
    var started by remember { mutableStateOf(reduce) }
    LaunchedEffect(Unit) { started = true }
    val barArea = 112.dp
    val colWidth = 52.dp
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val needed = colWidth * items.size + Space.xs * (items.size - 1).coerceAtLeast(0)
        val scroll = needed > maxWidth
        val rowMod = if (scroll) Modifier.horizontalScroll(rememberScrollState()) else Modifier.fillMaxWidth()
        Row(
            rowMod.semantics {
                contentDescription = "نمودار پیشرفت دروس: " + items.joinToString("، ") {
                    "${it.meta.shortTitle} ${faDigits((it.fraction * 100).toInt())} درصد"
                }
            },
            horizontalArrangement = if (scroll) Arrangement.spacedBy(Space.xs) else Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            items.forEachIndexed { i, s ->
                val accent = readableAccent(s.meta.color) // مینیمال گرم: رنگ نرم هر درس
                val target = if (started) s.fraction.coerceIn(0f, 1f) else 0f
                val v by animateFloatAsState(
                    targetValue = target,
                    animationSpec = if (reduce) tween(0) else tween(900, delayMillis = i * 70, easing = FastOutSlowInEasing),
                    label = "insightBar"
                )
                Column(Modifier.width(colWidth), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "${faDigits((s.fraction * 100).toInt())}٪",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = c.onSurfaceVariant,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(Space.xs))
                    val track = c.surfaceVariant
                    val grid = c.outlineVariant.copy(alpha = Tint.chartGrid)
                    Canvas(Modifier.width(14.dp).height(barArea)) {
                        val cr = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                        // خطوط راهنمای ۲۵/۵۰/۷۵٪
                        for (k in 1..3) {
                            val y = size.height * (1f - k / 4f)
                            drawLine(grid, Offset(-size.width, y), Offset(size.width * 2f, y), strokeWidth = 1f)
                        }
                        drawRoundRect(track, cornerRadius = cr)
                        if (v > 0f) {
                            val h = (size.height * v).coerceAtLeast(size.width)
                            val top = size.height - h
                            drawRoundRect(accent, topLeft = Offset(0f, top), size = Size(size.width, h), cornerRadius = cr)
                        }
                    }
                    Spacer(Modifier.height(Space.xs))
                    Text(
                        s.meta.shortTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = c.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.heightIn(min = 30.dp)
                    )
                }
            }
        }
    }
}

/** ۲۸ خانهٔ کوچک (۲ ردیف × ۱۴)؛ قدیمی‌ترین در ابتدای جهت خواندن (راست در RTL). */
@Composable
private fun ActivityStrip(studyDays: Set<Long>, today: Long) {
    if (com.example.ui.theme.isMinimalUi()) ActivityStripMinimal(studyDays = studyDays, today = today) else ActivityStripClassic(studyDays = studyDays, today = today)
}

@Composable
private fun ActivityStripClassic(studyDays: Set<Long>, today: Long) {
    val c = MaterialTheme.colorScheme
    val fill = c.primary
    val fill2 = c.tertiary
    val track = c.surfaceVariant
    val ring = c.primary
    val days = remember(today) { (27 downTo 0).map { today - it } }
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(40.dp)
            .semantics { contentDescription = "${faDigits(days.count { it in studyDays })} روز مطالعه در ۲۸ روز اخیر" }
    ) {
        val cols = 14
        val gap = 4.dp.toPx()
        val cell = ((size.width - gap * (cols - 1)) / cols).coerceAtMost((size.height - gap) / 2f)
        val totalW = cell * cols + gap * (cols - 1)
        val x0 = (size.width - totalW) / 2f
        val rtl = layoutDirection == LayoutDirection.Rtl
        days.forEachIndexed { i, d ->
            val row = i / cols
            val col = i % cols
            val visualCol = if (rtl) cols - 1 - col else col
            val x = x0 + visualCol * (cell + gap)
            val y = row * (cell + gap)
            val studied = d in studyDays
            val cr = CornerRadius(cell * 0.3f, cell * 0.3f)
            if (studied) {
                drawRoundRect(
                    Brush.linearGradient(listOf(fill, lerp(fill, fill2, 0.6f)), start = Offset(x, y), end = Offset(x + cell, y + cell)),
                    topLeft = Offset(x, y), size = Size(cell, cell), cornerRadius = cr
                )
            } else {
                drawRoundRect(track, topLeft = Offset(x, y), size = Size(cell, cell), cornerRadius = cr)
            }
            if (d == today) {
                drawRoundRect(ring, topLeft = Offset(x - 1.5f, y - 1.5f), size = Size(cell + 3f, cell + 3f), cornerRadius = cr, style = Stroke(1.5.dp.toPx()))
            }
        }
    }
}

@Composable
private fun ActivityStripMinimal(studyDays: Set<Long>, today: Long) {
    val c = MaterialTheme.colorScheme
    val fill = c.primary
    val fill2 = c.tertiary
    val track = c.surfaceVariant
    val ring = c.primary
    val days = remember(today) { (27 downTo 0).map { today - it } }
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(40.dp)
            .semantics { contentDescription = "${faDigits(days.count { it in studyDays })} روز مطالعه در ۲۸ روز اخیر" }
    ) {
        val cols = 14
        val gap = 4.dp.toPx()
        val cell = ((size.width - gap * (cols - 1)) / cols).coerceAtMost((size.height - gap) / 2f)
        val totalW = cell * cols + gap * (cols - 1)
        val x0 = (size.width - totalW) / 2f
        val rtl = layoutDirection == LayoutDirection.Rtl
        days.forEachIndexed { i, d ->
            val row = i / cols
            val col = i % cols
            val visualCol = if (rtl) cols - 1 - col else col
            val x = x0 + visualCol * (cell + gap)
            val y = row * (cell + gap)
            val studied = d in studyDays
            val cr = CornerRadius(cell * 0.3f, cell * 0.3f)
            if (studied) {
                drawRoundRect(fill, topLeft = Offset(x, y), size = Size(cell, cell), cornerRadius = cr)
            } else {
                drawRoundRect(track, topLeft = Offset(x, y), size = Size(cell, cell), cornerRadius = cr)
            }
            if (d == today) {
                drawRoundRect(ring, topLeft = Offset(x - 1.5f, y - 1.5f), size = Size(cell + 3f, cell + 3f), cornerRadius = cr, style = Stroke(1.5.dp.toPx()))
            }
        }
    }
}
