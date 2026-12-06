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
 * فقط نمایش: همان داده‌های قبلی صفحهٔ «امروز» (روزهای مانده تا کنکور، پیشرفت مسیر، دقیقه‌های امروز،
 * هدف روزانه، پیوستگی و تعداد درس‌ها) در یک قاب قهرمانی تازه و یک کارت نمودار Canvas.
 * هیچ رفتار، داده یا محتوایی تغییر نمی‌کند. حلقهٔ پیشرفت قاب همان HeroRing قبلی است (بدون تغییر).
 * با «کاهش حرکت» همهٔ حرکت‌ها ایستا می‌شوند. RTL، ۳۶۰/۴۱۱/۸۴۰dp و مقیاس قلم ۱٫۶ در نظر گرفته شده است.
 */

private fun heroGreeting(hour: Int): String = when (hour) {
    in 5..11 -> "صبح بخیر"
    in 12..16 -> "ظهر بخیر"
    in 17..19 -> "عصر بخیر"
    else -> "شب بخیر"
}

/** لایهٔ «شفق» متحرک: سه هالهٔ رنگی نرم که آرام جابه‌جا می‌شوند (فقط رسم؛ بدون بازترکیب در هر فریم). */
@Composable
private fun AuroraLayer(modifier: Modifier, a: Color, b: Color) {
    val t = rememberLoop(14000, still = 0.3f)
    Canvas(modifier) {
        val p = t.value * 2f * Math.PI.toFloat()
        val w = size.width
        val h = size.height
        val r = maxOf(w, h) * 0.55f
        fun blob(cx: Float, cy: Float, color: Color, alpha: Float) {
            drawCircle(
                Brush.radialGradient(listOf(color.copy(alpha = alpha), Color.Transparent), center = Offset(cx, cy), radius = r),
                radius = r,
                center = Offset(cx, cy)
            )
        }
        blob(w * (0.18f + 0.06f * cos(p)), h * (0.15f + 0.08f * sin(p)), a, 0.42f)
        blob(w * (0.85f + 0.05f * sin(p * 1.3f)), h * (0.95f + 0.06f * cos(p)), b, 0.36f)
        blob(w * (0.55f + 0.08f * sin(p + 1f)), h * (0.45f + 0.05f * cos(p * 0.7f)), Color.White, 0.07f)
    }
}

/**
 * قاب قهرمانی خانه: سلام، شمارش معکوس بزرگ کنکور ۱۴۰۶، حلقهٔ پیشرفت مسیر (HeroRing بدون تغییر)،
 * و سه کاشی شیشه‌ای: هدف امروز (با نوار)، پیوستگی، درس‌ها.
 */
@Composable
fun TodayHeroPro(
    daysLeft: Int,
    fraction: Float,
    minutes: Int,
    goal: Int,
    streak: Int,
    done: Int,
    total: Int,
    night: Boolean,
    hour: Int,
    onRing: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.colorScheme
    val dark = c.background.red < 0.5f
    val gradient = rememberHeroGradient(c.primary)
    val shape = RoundedCornerShape(Radius.xl)
    val pct = "${faDigits((fraction * 100).toInt())}٪"
    val goalFraction = if (goal <= 0) 0f else (minutes.toFloat() / goal).coerceIn(0f, 1f)
    val isNight = night || hour >= 19 || hour < 5
    val auroraA = remember(c.tertiary) { lerp(c.tertiary, Color.White, 0.15f) }
    val auroraB = remember(c.secondary) { lerp(c.secondary, Color.White, 0.10f) }

    Box(
        modifier
            .fillMaxWidth()
            .darkGlow(lerp(c.primary, Color.White, 0.25f), dark, radius = Radius.xl, spread = 12.dp)
            .layeredShadow(shape, gradient[0], elevation = Elevation.hero, enabled = !dark)
            .clip(shape)
            .background(Brush.linearGradient(gradient))
            .specular(Radius.xl, if (dark) 0.6f else 1f)
            .grain(if (dark) 0.45f else 0.6f)
            .testTag("today_hero")
    ) {
        AuroraLayer(Modifier.matchParentSize(), auroraA, auroraB)
        HeroTexture(Modifier.matchParentSize(), strong = dark)
        TwinkleStars(Modifier.matchParentSize(), color = Color.White, count = if (isNight) 12 else 6)
        Column(Modifier.fillMaxWidth().padding(Space.xl)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        heroGreeting(hour),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "امروز",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(Space.xs))
                    Text(
                        "یک قدم کوچک، هر روز.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.88f),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(Space.m))
                ArtMedallion(size = 104.dp) { m -> StudyDeskScene(m, night = isNight) }
            }

            Spacer(Modifier.height(Space.l))

            // شمارش معکوس + حلقهٔ پیشرفت مسیر
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(Radius.l))
                    .frosted(Radius.l, 0.14f)
                    .padding(horizontal = Space.l, vertical = Space.m),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    Modifier
                        .weight(1f)
                        .semantics { contentDescription = "${faDigits(daysLeft)} روز تا کنکور ۱۴۰۶، تاریخ تخمینی" }
                        .testTag("today_countdown")
                ) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            faDigits(daysLeft),
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            maxLines = 1
                        )
                        Spacer(Modifier.width(Space.s))
                        Text(
                            "روز",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.padding(bottom = 6.dp),
                            maxLines = 1
                        )
                    }
                    Text(
                        "تا کنکور ۱۴۰۶",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.92f),
                        maxLines = 2
                    )
                    if (KONKOOR_1406_IS_ESTIMATE) {
                        Text(
                            "تاریخ تخمینی · $KONKOOR_1406_LABEL",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.75f),
                            maxLines = 2
                        )
                    }
                }
                Spacer(Modifier.width(Space.m))
                Surface(
                    onClick = onRing,
                    shape = CircleShape,
                    color = Color.Transparent,
                    modifier = Modifier
                        .semantics { contentDescription = "پیشرفت کلی $pct؛ مسیر ۱ تا ۱۰۰" }
                        .testTag("today_header_progress_ring")
                ) {
                    HeroRing(fraction = fraction, size = 66.dp, stroke = 6.dp, label = pct)
                }
            }

            Spacer(Modifier.height(Space.m))

            // سه کاشی شیشه‌ای؛ در عرض کم یا قلم خیلی بزرگ زیر هم چیده می‌شوند.
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val fontScale = LocalDensity.current.fontScale
                val stacked = maxWidth / fontScale < 290.dp
                val goalTile: @Composable (Modifier) -> Unit = { m ->
                    HeroStatTile(
                        value = "${faDigits(minutes)}/${faDigits(goal)}",
                        label = "دقیقهٔ امروز",
                        modifier = m.testTag("today_hero_goal")
                    ) { HeroBar(goalFraction) }
                }
                val streakTile: @Composable (Modifier) -> Unit = { m ->
                    HeroStatTile(value = faDigits(streak), label = "روز پیوسته", modifier = m)
                }
                val lessonsTile: @Composable (Modifier) -> Unit = { m ->
                    HeroStatTile(value = "${faDigits(done)}/${faDigits(total)}", label = "درس خوانده‌شده", modifier = m)
                }
                if (stacked) {
                    Column(verticalArrangement = Arrangement.spacedBy(Space.s)) {
                        goalTile(Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                            streakTile(Modifier.weight(1f))
                            lessonsTile(Modifier.weight(1f))
                        }
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                        goalTile(Modifier.weight(1.25f))
                        streakTile(Modifier.weight(1f))
                        lessonsTile(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroStatTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    extra: (@Composable ColumnScope.() -> Unit)? = null
) {
    Column(
        modifier
            .clip(RoundedCornerShape(Radius.m))
            .frosted(Radius.m, 0.11f)
            .padding(horizontal = Space.m, vertical = Space.s + 2.dp)
            .semantics(mergeDescendants = true) {}
    ) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Color.White, maxLines = 1)
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.82f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        if (extra != null) {
            Spacer(Modifier.height(6.dp))
            extra()
        }
    }
}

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

/** ستون‌های گرادیانی با رشد پلکانی؛ اگر جا کم باشد افقی پیمایش می‌شود. */
@Composable
private fun SubjectBarsChart(items: List<SubjectSummary>) {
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

/** ۲۸ خانهٔ کوچک (۲ ردیف × ۱۴)؛ قدیمی‌ترین در ابتدای جهت خواندن (راست در RTL). */
@Composable
private fun ActivityStrip(studyDays: Set<Long>, today: Long) {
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
