package com.example.ui.calm

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.ui.svgtext.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.calm.art.GlyphBadge
import com.example.ui.calm.art.GlyphKind
import com.example.ui.components.BidiFormatter

/*
 * زبان تصویری صفحهٔ درس (v7 «درس آرام و مصوّر»):
 *  • هر نوع بخش یک نشانه (GlyphKind همان سیستم گرافیکی) و یک رنگ تأکیدی دارد که از رنگ‌های تم
 *    (روشن/تیره/AMOLED/پالت‌ها/رنگ پویا) ساخته می‌شود، نه رنگ ثابت.
 *  • «یک ایده در هر کارت»: کارت با نوار رنگی کنار و سربرگ نشانه‌دار.
 *  • بخش‌های فرعی (دام‌ها، توضیح کامل، واژه‌نامه) تاشو هستند؛ هیچ محتوایی حذف نمی‌شود.
 */

/** نوع بخش در صفحهٔ درس. */
enum class LessonPart(val glyph: GlyphKind) {
    INTRO(GlyphKind.INTRO),
    STEP(GlyphKind.STEP),
    EXAMPLE(GlyphKind.EXAMPLE),
    SUMMARY(GlyphKind.SUMMARY),
    CHECK(GlyphKind.CHECK),
    TRAP(GlyphKind.TRAP),
    MEMORY(GlyphKind.MEMORY),
    GLOSSARY(GlyphKind.GLOSSARY),
    FORMULA(GlyphKind.SUMMARY),
    DIAGRAM(GlyphKind.LAB),
    NOTE(GlyphKind.INTRO),
    SOLUTION(GlyphKind.EXAMPLE)
}

/** رنگ تأکیدی هر نوع بخش، ساخته‌شده از تم فعلی تا با همهٔ تم‌ها هماهنگ بماند. */
@Composable
fun lessonPartAccent(part: LessonPart): Color =
    if (com.example.ui.theme.isWarmTextColors()) lessonPartAccentWarm(part) else lessonPartAccentClassic(part)

/**
 * «رنگ‌بندی متن‌ها › هماهنگ با مینیمال»: همان معناها (قاعده، مثال، دام، حفظی، …) با پالت نرم برگرفته از
 * نقش‌های رنگ تم فعلی (مینیمال گرم)، خوانا در روشن و تیره.
 */
@Composable
private fun lessonPartAccentWarm(part: LessonPart): Color {
    val c = MaterialTheme.colorScheme
    return when (part) {
        LessonPart.INTRO, LessonPart.STEP, LessonPart.SUMMARY, LessonPart.NOTE -> c.primary
        LessonPart.EXAMPLE -> c.tertiary
        LessonPart.SOLUTION -> lerp(c.primary, c.tertiary, 0.4f)
        LessonPart.CHECK -> c.secondary
        LessonPart.TRAP -> lerp(c.error, c.tertiary, 0.25f)
        LessonPart.MEMORY -> lerp(c.secondary, c.error, 0.22f)
        LessonPart.GLOSSARY -> lerp(c.secondary, c.onSurfaceVariant, 0.3f)
        LessonPart.FORMULA -> lerp(c.tertiary, c.primary, 0.35f)
        LessonPart.DIAGRAM -> lerp(c.primary, c.secondary, 0.4f)
    }
}

@Composable
private fun lessonPartAccentClassic(part: LessonPart): Color {
    val c = MaterialTheme.colorScheme
    val dark = c.background.red + c.background.green + c.background.blue < 1.5f
    val amber = if (dark) Color(0xFFFFB74D) else Color(0xFFB26A00)
    val gold = if (dark) Color(0xFFFFD54F) else Color(0xFF9A7400)
    val violet = if (dark) Color(0xFFCE93D8) else Color(0xFF7B3FA0)
    val green = if (dark) Color(0xFF81C784) else Color(0xFF2E7D32)
    return when (part) {
        LessonPart.INTRO, LessonPart.STEP, LessonPart.SUMMARY, LessonPart.NOTE -> c.primary
        LessonPart.EXAMPLE -> c.tertiary
        LessonPart.SOLUTION -> lerp(c.tertiary, green, 0.35f)
        LessonPart.CHECK -> lerp(c.secondary, c.primary, 0.35f)
        LessonPart.TRAP -> lerp(amber, c.error, 0.35f)
        LessonPart.MEMORY -> lerp(violet, c.secondary, 0.25f)
        LessonPart.GLOSSARY -> c.secondary
        LessonPart.FORMULA -> lerp(gold, c.primary, 0.12f)
        LessonPart.DIAGRAM -> lerp(c.tertiary, c.primary, 0.4f)
    }
}

@Composable
private fun isDarkScheme(): Boolean {
    val b = MaterialTheme.colorScheme.background
    return b.red + b.green + b.blue < 1.5f
}

/** minimal-ui: رنگ پوستهٔ کارت‌ها = تنها رنگ تأکیدی؛ «دام تستی» تنها استثنا (رنگ هشدار). */
@Composable
private fun minimalChromeAccent(part: LessonPart): Color {
    // مینیمال گرم: هر بخش درس رنگ معنایی خودش را برمی‌گرداند (نرم‌شده)، نه یک رنگ واحد.
    return com.example.ui.calm.warmAccent(lessonPartAccent(part))
}

/** نوار تأکیدی باریک در لبهٔ آغازین کارت (در RTL سمت راست). */
private fun Modifier.startAccentBar(color: Color, width: Dp = 4.dp): Modifier = drawBehind {
    val w = width.toPx()
    val x = if (layoutDirection == LayoutDirection.Rtl) size.width - w else 0f
    drawRect(color = color, topLeft = Offset(x, 0f), size = Size(w, size.height))
}

/** سربرگ کارت: نشانهٔ متحرک در دایرهٔ رنگی + عنوان + زیرعنوان اختیاری. */
@Composable
private fun PartHeader(
    part: LessonPart,
    title: String,
    subtitle: String?,
    accent: Color,
    trailing: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        GlyphBadge(part.glyph, accent, size = 34.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        trailing?.invoke()
    }
}

/** کارت «یک ایده»: سطح آرام، گوشهٔ نرم، نوار رنگی کنار و سربرگ نشانه‌دار. */
@Composable
fun LessonPartCard(
    part: LessonPart,
    title: String?,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    tag: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    if (com.example.ui.theme.isMinimalUi()) LessonPartCardMinimal(part = part, title = title, modifier = modifier, subtitle = subtitle, tag = tag, content = content) else LessonPartCardClassic(part = part, title = title, modifier = modifier, subtitle = subtitle, tag = tag, content = content)
}

@Composable
private fun LessonPartCardClassic(
    part: LessonPart,
    title: String?,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    tag: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val accent = lessonPartAccent(part)
    val c = MaterialTheme.colorScheme
    val dark = isDarkScheme()
    val shape = RoundedCornerShape(com.example.ui.calm.ds.Radius.l)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.verticalGradient(listOf(accent.copy(alpha = if (dark) 0.14f else 0.07f), c.surfaceContainerLow)))
            .border(BorderStroke(1.dp, accent.copy(alpha = if (dark) 0.30f else 0.18f)), shape)
            .startAccentBar(accent.copy(alpha = 0.85f))
            .let { if (tag != null) it.testTag(tag) else it }
            .padding(start = 18.dp, end = 16.dp, top = 14.dp, bottom = 16.dp)
    ) {
        if (title != null) {
            PartHeader(part, title, subtitle, accent)
            Spacer(Modifier.height(12.dp))
        }
        content()
    }
}

@Composable
private fun LessonPartCardMinimal(
    part: LessonPart,
    title: String?,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    tag: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    // minimal-ui: کارت تخت (سطح + خط مویی) با نوار باریک تنها رنگ تأکیدی؛ رنگ محتوا (فرمول/نمودار) دست نمی‌خورد.
    val accent = minimalChromeAccent(part)
    val c = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(com.example.ui.calm.ds.Radius.l)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(c.surface)
            .background(com.example.ui.calm.warmTint(accent, 0.35f))
            .border(BorderStroke(1.dp, accent.copy(alpha = 0.16f)), shape)
            .startAccentBar(accent.copy(alpha = 0.75f), width = 3.dp)
            .let { if (tag != null) it.testTag(tag) else it }
            .padding(start = 18.dp, end = 16.dp, top = 14.dp, bottom = 16.dp)
    ) {
        if (title != null) {
            PartHeader(part, title, subtitle, accent)
            Spacer(Modifier.height(12.dp))
        }
        content()
    }
}

/**
 * کارت تاشو برای بخش‌های فرعی (دام‌ها، توضیح کامل، واژه‌نامه): سربرگ همیشه پیداست و
 * محتوا فقط بعد از لمس ساخته می‌شود. با «کاهش حرکت» بدون انیمیشن.
 */
@Composable
fun CollapsiblePartCard(
    part: LessonPart,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    key: String = title,
    initiallyExpanded: Boolean = false,
    tag: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    if (com.example.ui.theme.isMinimalUi()) CollapsiblePartCardMinimal(part = part, title = title, modifier = modifier, subtitle = subtitle, key = key, initiallyExpanded = initiallyExpanded, tag = tag, content = content) else CollapsiblePartCardClassic(part = part, title = title, modifier = modifier, subtitle = subtitle, key = key, initiallyExpanded = initiallyExpanded, tag = tag, content = content)
}

@Composable
private fun CollapsiblePartCardClassic(
    part: LessonPart,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    key: String = title,
    initiallyExpanded: Boolean = false,
    tag: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    var open by rememberSaveable(key) { mutableStateOf(initiallyExpanded) }
    val reduce = com.example.ui.calm.art.reduceMotion()
    val turn by animateFloatAsState(if (open) 180f else 0f, if (reduce) tween(0) else tween(220), label = "partChevron")
    val accent = lessonPartAccent(part)
    val c = MaterialTheme.colorScheme
    val dark = isDarkScheme()
    val shape = RoundedCornerShape(com.example.ui.calm.ds.Radius.l)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (open) accent.copy(alpha = if (dark) 0.10f else 0.05f).compositeOverSafe(c.surfaceContainerLow) else c.surfaceContainerLow)
            .border(BorderStroke(1.dp, accent.copy(alpha = if (open) 0.32f else 0.16f)), shape)
            .startAccentBar(accent.copy(alpha = if (open) 0.85f else 0.45f))
            .let { if (tag != null) it.testTag(tag) else it }
    ) {
        PartHeader(
            part = part,
            title = title,
            subtitle = subtitle,
            accent = accent,
            modifier = Modifier
                .clickable(role = Role.Button) { open = !open }
                .semantics { stateDescription = if (open) "باز" else "بسته" }
                .padding(start = 18.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
            trailing = {
                Box(
                    Modifier.size(32.dp).clip(CircleShape).background(accent.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.KeyboardArrowDown,
                        contentDescription = if (open) "بستن" else "باز کردن",
                        tint = accent,
                        modifier = Modifier.size(20.dp).rotate(turn)
                    )
                }
            }
        )
        AnimatedVisibility(
            visible = open,
            enter = if (reduce) fadeIn(tween(0)) else fadeIn(tween(220)) + expandVertically(tween(260)),
            exit = if (reduce) fadeOut(tween(0)) else fadeOut(tween(160)) + shrinkVertically(tween(200))
        ) {
            Column(Modifier.fillMaxWidth().padding(start = 18.dp, end = 16.dp, bottom = 16.dp), content = content)
        }
    }
}

@Composable
private fun CollapsiblePartCardMinimal(
    part: LessonPart,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    key: String = title,
    initiallyExpanded: Boolean = false,
    tag: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    var open by rememberSaveable(key) { mutableStateOf(initiallyExpanded) }
    val reduce = com.example.ui.calm.art.reduceMotion()
    val turn by animateFloatAsState(if (open) 180f else 0f, if (reduce) tween(0) else tween(220), label = "partChevron")
    // minimal-ui: کارت تاشوی تخت با خط مویی و نوار باریک رنگ تأکیدی.
    val accent = minimalChromeAccent(part)
    val c = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(com.example.ui.calm.ds.Radius.l)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(c.surface)
            .background(com.example.ui.calm.warmTint(accent, if (open) 0.35f else 0.2f))
            .border(BorderStroke(1.dp, accent.copy(alpha = if (open) 0.2f else 0.12f)), shape)
            .startAccentBar(accent.copy(alpha = if (open) 0.7f else 0.35f), width = 3.dp)
            .let { if (tag != null) it.testTag(tag) else it }
    ) {
        PartHeader(
            part = part,
            title = title,
            subtitle = subtitle,
            accent = accent,
            modifier = Modifier
                .clickable(role = Role.Button) { open = !open }
                .semantics { stateDescription = if (open) "باز" else "بسته" }
                // ui-clarity: برچسب پایدار سرِ بازشو (برای اسکریپت عکس‌برداری)، مثل lesson_more_card_toggle
                .let { if (tag != null) it.testTag(tag + "_toggle") else it }
                .padding(start = 18.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
            trailing = {
                Box(
                    Modifier.size(32.dp).clip(CircleShape).background(accent.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.KeyboardArrowDown,
                        contentDescription = if (open) "بستن" else "باز کردن",
                        tint = accent,
                        modifier = Modifier.size(20.dp).rotate(turn)
                    )
                }
            }
        )
        AnimatedVisibility(
            visible = open,
            enter = if (reduce) fadeIn(tween(0)) else fadeIn(tween(220)) + expandVertically(tween(260)),
            exit = if (reduce) fadeOut(tween(0)) else fadeOut(tween(160)) + shrinkVertically(tween(200))
        ) {
            Column(Modifier.fillMaxWidth().padding(start = 18.dp, end = 16.dp, bottom = 16.dp), content = content)
        }
    }
}

private fun Color.compositeOverSafe(bg: Color): Color =
    androidx.compose.ui.graphics.Color(
        red = red * alpha + bg.red * (1 - alpha),
        green = green * alpha + bg.green * (1 - alpha),
        blue = blue * alpha + bg.blue * (1 - alpha),
        alpha = 1f
    )

/** عدد درون دایرهٔ رنگی (برای فهرست‌های شماره‌دار و گام‌های راه‌حل). */
@Composable
fun NumberDot(n: Int, accent: Color, size: Dp = 26.dp, filled: Boolean = true) {
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .background(if (filled) accent else accent.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            faDigits(n),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = if (filled) MaterialTheme.colorScheme.surface else accent
        )
    }
}

/**
 * نشانگر پیشرفت گام‌به‌گام بالای درس: هر بخش یک قطعه به رنگ نوع خودش؛ قطعهٔ فعلی کشیده‌تر،
 * قطعه‌های گذشته پُر و آینده کم‌رنگ. لمس ← فهرست بخش‌ها.
 */
@Composable
fun LessonStepTrack(
    parts: List<LessonPart>,
    current: Int,
    finished: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    if (com.example.ui.theme.isMinimalUi()) LessonStepTrackMinimal(parts = parts, current = current, finished = finished, modifier = modifier, onClick = onClick) else LessonStepTrackClassic(parts = parts, current = current, finished = finished, modifier = modifier, onClick = onClick)
}

@Composable
private fun LessonStepTrackClassic(
    parts: List<LessonPart>,
    current: Int,
    finished: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val accents = parts.map { lessonPartAccent(it) }
    val track = MaterialTheme.colorScheme.surfaceVariant
    val reduce = com.example.ui.calm.art.reduceMotion()
    val pos by animateFloatAsState(
        if (finished) parts.size.toFloat() else current.toFloat(),
        if (reduce) tween(0) else tween(320),
        label = "stepTrackPos"
    )
    Canvas(
        modifier
            .fillMaxWidth()
            .height(12.dp)
            .let { if (onClick != null) it.clickable(role = Role.Button, onClickLabel = "فهرست بخش‌ها") { onClick() } else it }
            .testTag("lesson_step_track")
    ) {
        val n = parts.size.coerceAtLeast(1)
        val gap = if (n > 24) 2.dp.toPx() else 4.dp.toPx()
        val h = 6.dp.toPx()
        val curH = 10.dp.toPx()
        // قطعهٔ فعلی دو برابر پهن‌تر است
        val units = n + 1f
        val unitW = (size.width - gap * (n - 1)) / units
        val rtl = layoutDirection == LayoutDirection.Rtl
        var x = 0f
        for (i in 0 until n) {
            val isCur = !finished && i == current
            val w = if (isCur) unitW * 2f else unitW
            val done = finished || i < pos
            val color = when {
                isCur -> accents[i]
                done -> accents[i].copy(alpha = 0.75f)
                else -> track
            }
            val hh = if (isCur) curH else h
            val left = if (rtl) size.width - x - w else x
            drawRoundRect(
                color = color,
                topLeft = Offset(left, (size.height - hh) / 2f),
                size = Size(w, hh),
                cornerRadius = CornerRadius(hh / 2f, hh / 2f)
            )
            x += w + gap
        }
    }
}

@Composable
private fun LessonStepTrackMinimal(
    parts: List<LessonPart>,
    current: Int,
    finished: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    // minimal-ui: نوار پیشرفت تک‌رنگ (تنها رنگ تأکیدی)
    val accents = parts.map { minimalChromeAccent(it) }
    val track = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
    val reduce = com.example.ui.calm.art.reduceMotion()
    val pos by animateFloatAsState(
        if (finished) parts.size.toFloat() else current.toFloat(),
        if (reduce) tween(0) else tween(320),
        label = "stepTrackPos"
    )
    Canvas(
        modifier
            .fillMaxWidth()
            .height(12.dp)
            .let { if (onClick != null) it.clickable(role = Role.Button, onClickLabel = "فهرست بخش‌ها") { onClick() } else it }
            .testTag("lesson_step_track")
    ) {
        val n = parts.size.coerceAtLeast(1)
        val gap = if (n > 24) 2.dp.toPx() else 4.dp.toPx()
        val h = 6.dp.toPx()
        val curH = 10.dp.toPx()
        // قطعهٔ فعلی دو برابر پهن‌تر است
        val units = n + 1f
        val unitW = (size.width - gap * (n - 1)) / units
        val rtl = layoutDirection == LayoutDirection.Rtl
        var x = 0f
        for (i in 0 until n) {
            val isCur = !finished && i == current
            val w = if (isCur) unitW * 2f else unitW
            val done = finished || i < pos
            val color = when {
                isCur -> accents[i]
                done -> accents[i].copy(alpha = 0.75f)
                else -> track
            }
            val hh = if (isCur) curH else h
            val left = if (rtl) size.width - x - w else x
            drawRoundRect(
                color = color,
                topLeft = Offset(left, (size.height - hh) / 2f),
                size = Size(w, hh),
                cornerRadius = CornerRadius(hh / 2f, hh / 2f)
            )
            x += w + gap
        }
    }
}

/** پیکان کوچک کشیده‌شده رو به جهت خواندن (در RTL به چپ). */
@Composable
private fun FlowArrow(color: Color, modifier: Modifier = Modifier) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Canvas(modifier.size(width = 22.dp, height = 18.dp)) {
        val y = size.height / 2f
        val s = 2.dp.toPx()
        val (from, to) = if (rtl) size.width - s to s else s to size.width - s
        drawLine(color, Offset(from, y), Offset(to, y), strokeWidth = s, cap = StrokeCap.Round)
        val head = 5.dp.toPx()
        val dir = if (rtl) 1f else -1f
        val p = Path().apply {
            moveTo(to + dir * head, y - head)
            lineTo(to, y)
            lineTo(to + dir * head, y + head)
        }
        drawPath(p, color, style = Stroke(width = s, cap = StrokeCap.Round))
    }
}

private val FLOW_ARROW_SPLIT = Regex("\\s*(?:→|⟹|⇐|⇒|=>|-->|->|←)\\s*")
private val FLOW_LABELS = listOf("الگو", "مثال کتاب", "مثال", "نتیجه", "نکته", "یادت باشد", "قاعده", "فرمول", "دام")
private const val BOX_DRAWING = "│┌┐└┘├┤┬┴┼═║╔╗╚╝"

/** خط نمودار جریانی: برچسب اختیاری (الگو/مثال/نتیجه…) و گره‌های پشت‌سرهم. */
internal data class FlowLine(val label: String?, val nodes: List<String>)
internal data class FlowDiagram(val title: String?, val lines: List<FlowLine>)

/**
 * متن «نمودار» گام‌ها را (خطوطی با «→») به نمودار جریانی واقعی تبدیل می‌کند.
 * جدول‌ها (|) و کادرهای خط‌کشی‌شده به همان نمایشگر قبلی سپرده می‌شوند (null).
 */
internal fun parseFlowDiagram(raw: String): FlowDiagram? {
    if (raw.any { it in BOX_DRAWING }) return null
    val lines = raw.lines().map { it.trim().trimStart('•', '-', '▪', '◂').trim() }.filter { it.isNotEmpty() }
    if (lines.size < 2) return null
    if (lines.count { l -> l.count { it == '|' } >= 1 } >= 2) return null
    val arrowLines = lines.count { FLOW_ARROW_SPLIT.containsMatchIn(it) }
    if (arrowLines < 2 && arrowLines * 2 < lines.size) return null
    val first = lines.first()
    val title = first.takeIf { !FLOW_ARROW_SPLIT.containsMatchIn(it) && it.length <= 90 }
    val body = if (title != null) lines.drop(1) else lines
    val parsed = body.map { line ->
        var text = line
        var label: String? = null
        val colon = text.indexOf(':').takeIf { it in 1..18 } ?: text.indexOf('：').takeIf { it in 1..18 }
        if (colon != null) {
            val head = text.substring(0, colon).trim()
            if (FLOW_LABELS.any { head.startsWith(it) }) {
                label = head
                text = text.substring(colon + 1).trim()
            }
        }
        FlowLine(label, text.split(FLOW_ARROW_SPLIT).map { it.trim() }.filter { it.isNotEmpty() })
    }.filter { it.nodes.isNotEmpty() }
    if (parsed.isEmpty()) return null
    return FlowDiagram(title, parsed)
}

/**
 * کارت نمودار گام: اگر متن نمودار جریانی باشد، با گره‌ها و پیکان‌های رسم‌شده نمایش داده می‌شود؛
 * وگرنه (جدول، کادر، فرمول) همان نمایشگر هوشمند قبلی داخل قاب کارت.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LessonDiagramCard(rawText: String, modifier: Modifier = Modifier) {
    val accent = lessonPartAccent(LessonPart.DIAGRAM)
    val flow = remember(rawText) { runCatching { parseFlowDiagram(rawText) }.getOrNull() }
    if (flow == null) {
        LessonPartCard(LessonPart.DIAGRAM, "نمودار این گام", modifier = modifier, tag = "lesson_diagram_card") {
            com.example.ui.components.SmartDiagramAndFormulaBlock(rawText = rawText, accentColor = accent)
        }
        return
    }
    val c = MaterialTheme.colorScheme
    val dark = isDarkScheme()
    LessonPartCard(
        LessonPart.DIAGRAM,
        title = flow.title?.let { fmt(it) } ?: "نمودار این گام",
        subtitle = if (flow.title != null) "نمودار این گام" else null,
        modifier = modifier,
        tag = "lesson_flow_diagram"
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            flow.lines.forEachIndexed { li, line ->
                val isResult = line.label?.startsWith("نتیجه") == true
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (isResult) accent.copy(alpha = if (dark) 0.20f else 0.10f)
                            else c.surface.copy(alpha = if (dark) 0.55f else 0.85f)
                        )
                        .padding(10.dp)
                ) {
                    if (line.label != null) {
                        Surface(shape = RoundedCornerShape(50), color = accent.copy(alpha = 0.16f)) {
                            Text(
                                line.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        line.nodes.forEachIndexed { ni, node ->
                            val root = ni == 0 && line.nodes.size > 1
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (root) accent.copy(alpha = if (dark) 0.28f else 0.16f) else c.surfaceContainerHigh)
                                    .border(1.dp, accent.copy(alpha = if (root) 0.55f else 0.20f), RoundedCornerShape(12.dp))
                                    .heightIn(min = 36.dp)
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                val formatted = remember(node) { fmt(node) }
                                val ltr = remember(node) { BidiFormatter.isPredominantlyLtrFormulaOrEnglish(node) }
                                Text(
                                    formatted,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        textDirection = if (ltr) TextDirection.Ltr else TextDirection.Rtl
                                    ),
                                    fontWeight = if (root) FontWeight.Bold else FontWeight.Medium,
                                    color = c.onSurface,
                                    textAlign = TextAlign.Start
                                )
                            }
                            if (ni < line.nodes.lastIndex) FlowArrow(accent.copy(alpha = 0.8f), Modifier.padding(top = 9.dp))
                        }
                    }
                }
                if (li < flow.lines.lastIndex && flow.lines[li + 1].label?.startsWith("نتیجه") == true) {
                    // پیکان رو به پایین پیش از نتیجه
                    Canvas(Modifier.fillMaxWidth().height(14.dp)) {
                        val x = size.width / 2f
                        val s = 2.dp.toPx()
                        drawLine(accent.copy(alpha = 0.6f), Offset(x, 0f), Offset(x, size.height), strokeWidth = s, cap = StrokeCap.Round)
                        drawLine(accent.copy(alpha = 0.6f), Offset(x - 5.dp.toPx(), size.height - 5.dp.toPx()), Offset(x, size.height), strokeWidth = s, cap = StrokeCap.Round)
                        drawLine(accent.copy(alpha = 0.6f), Offset(x + 5.dp.toPx(), size.height - 5.dp.toPx()), Offset(x, size.height), strokeWidth = s, cap = StrokeCap.Round)
                    }
                }
            }
        }
    }
}

private fun fmt(s: String): String = runCatching { BidiFormatter.formatMixedPersianText(s) }.getOrDefault(s)

/** متن راه‌حل را به گام‌های جدا تقسیم می‌کند (هر خط/گلوله/«گام n» یک گام). */
internal fun splitSolutionSteps(raw: String): List<String> {
    val t = raw.trim()
    if (t.isEmpty()) return emptyList()
    if (t.any { it in BOX_DRAWING }) return listOf(t)
    val lines = t.lines().map { it.trim() }.filter { it.isNotEmpty() }
    // جدول (چند خط با |) را نشکن
    if (lines.count { it.count { ch -> ch == '|' } >= 2 } >= 2) return listOf(t)
    return if (lines.size >= 2) lines else listOf(t)
}

/** راه‌حل قدم‌به‌قدم به شکل خط زمانی عمودی با دایره‌های شماره‌دار و خط اتصال رسم‌شده. */
@Composable
fun SolutionTimeline(solution: String, accent: Color) {
    val steps = remember(solution) { splitSolutionSteps(solution) }
    if (steps.size <= 1) {
        if (solution.any { it in BOX_DRAWING }) {
            com.example.ui.components.SmartDiagramAndFormulaBlock(rawText = solution, accentColor = accent)
        } else {
            ReadingText(solution, accent)
        }
        return
    }
    val line = accent.copy(alpha = 0.35f)
    Column {
        steps.forEachIndexed { i, step ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                Column(Modifier.width(30.dp).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                    NumberDot(i + 1, accent, size = 26.dp)
                    if (i < steps.lastIndex) {
                        Canvas(Modifier.weight(1f).width(2.dp)) {
                            drawLine(line, Offset(size.width / 2f, 2.dp.toPx()), Offset(size.width / 2f, size.height), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                        }
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f).padding(bottom = if (i < steps.lastIndex) 14.dp else 0.dp)) {
                    Spacer(Modifier.height(1.dp))
                    ReadingText(step, accent)
                }
            }
        }
    }
}

/** دکمهٔ کوچک «حفظ شد؟» (همان انبار قسمت‌های حفظی، روی دستگاه). */
@Composable
fun MemorizedChip(memorized: Boolean, onToggle: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Surface(
        onClick = onToggle,
        shape = RoundedCornerShape(50),
        color = if (memorized) c.primary else c.primary.copy(alpha = 0.08f),
        modifier = Modifier.testTag("memorized_toggle")
    ) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
            if (memorized) {
                Icon(Icons.Filled.Check, null, tint = c.onPrimary, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
            }
            Text(
                if (memorized) "حفظ شد" else "حفظ شد؟",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (memorized) c.onPrimary else c.primary
            )
        }
    }
}

/**
 * توضیح گام: بخش «📖 آموزش کامل…» (تکرار خط‌به‌خط) از توضیح خودمانی جدا می‌شود
 * تا در کارت تاشو بیاید. اگر چنین بخشی نباشد، second خالی است.
 */
internal fun splitDetailedPart(raw: String): Pair<String, String> {
    val idx = Regex("(^|\\n)\\s*📖").find(raw)?.range?.first ?: return raw to ""
    val main = raw.substring(0, idx).trim()
    val detail = raw.substring(idx).trim()
    if (main.isEmpty() || detail.length < 40) return raw to ""
    return main to detail
}

/** خط عنوان‌مانند داخل متن درس (با شکلک شروع و با «:» تمام می‌شود). */
internal fun isInlineHeadingLine(line: String): Boolean {
    val t = line.trim()
    if (t.length > 150 || !(t.endsWith(":") || t.endsWith("："))) return false
    val first = t.codePointAt(0)
    return first > 0x2000 && !(first in 0x0600..0x06FF) && !(first in 0xFB50..0xFEFF)
}
