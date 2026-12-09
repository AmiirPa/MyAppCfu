package com.example.ui.exam

import com.example.ui.calm.accentWash
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.design.appTokens
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.ArrowBack

/** اجزای مشترک ظاهر «کاغذی و آرام» حالت آزمون؛ همهٔ رنگ‌ها از توکن‌های طراحی (appTokens). */

internal fun fa(n: Int): String = n.toString().map { c -> if (c in '0'..'9') '۰' + (c - '0') else c }.joinToString("")

internal fun faText(s: String): String = s.map { c -> if (c in '0'..'9') '۰' + (c - '0') else c }.joinToString("")

internal fun fa1(d: Double): String {
    val r = Math.round(d * 10.0) / 10.0
    val s = if (r == Math.floor(r)) r.toLong().toString() else r.toString()
    return faText(s.replace('.', '٫'))
}

internal fun clock(seconds: Int): String {
    val s = seconds.coerceAtLeast(0)
    val m = s / 60
    val r = s % 60
    return faText("%02d:%02d".format(m, r))
}

internal val OPTION_DIGITS = listOf("۱", "۲", "۳", "۴")

@Composable
internal fun PaperCard(
    modifier: Modifier = Modifier,
    wash: Color? = null,
    strip: Boolean = false,
    content: @Composable () -> Unit
) {
    if (com.example.ui.theme.isMinimalUi()) PaperCardMinimal(modifier = modifier, wash = wash, strip = strip, content = content) else PaperCardClassic(modifier = modifier, wash = wash, strip = strip, content = content)
}

@Composable
private fun PaperCardClassic(
    modifier: Modifier = Modifier,
    wash: Color? = null,
    strip: Boolean = false,
    content: @Composable () -> Unit
) {
    val t = appTokens
    // Graphics Pro (2): هالهٔ رنگی اختیاری گوشهٔ کارت و نوار گرادیانی بالای کارت‌های اصلی
    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(t.surface)
            .let { if (wash != null) it.accentWash(wash) else it }
            .border(1.dp, t.hairline, RoundedCornerShape(18.dp))
    ) {
        Column(Modifier.fillMaxWidth()) {
            if (strip && wash != null) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(wash, wash.copy(alpha = 0.35f))))
                )
            }
            Box(Modifier.padding(18.dp)) { content() }
        }
    }
}

/** مینیمال: سطح تخت + خط مویی ۱dp، بدون هاله و نوار گرادیانی؛ رنگ بخش (wash) فقط به‌صورت ته‌رنگ ملایم. */
@Composable
private fun PaperCardMinimal(
    modifier: Modifier = Modifier,
    wash: Color? = null,
    strip: Boolean = false,
    content: @Composable () -> Unit
) {
    val t = appTokens
    val shape = RoundedCornerShape(com.example.ui.calm.ds.MinimalTokens.radiusM)
    Box(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(t.surface)
            .let { if (wash != null) it.background(wash.copy(alpha = 0.06f)) else it }
            .border(com.example.ui.calm.ds.MinimalTokens.hairline, if (wash != null) wash.copy(alpha = 0.22f) else t.hairline, shape)
    ) {
        Box(Modifier.padding(com.example.ui.calm.ds.MinimalTokens.cardPadding)) { content() }
    }
}


@Composable
internal fun Pill(text: String, color: Color, modifier: Modifier = Modifier, filled: Boolean = false) {
    if (com.example.ui.theme.isMinimalUi()) PillMinimal(text = text, color = color, modifier = modifier, filled = filled) else PillClassic(text = text, color = color, modifier = modifier, filled = filled)
}

@Composable
private fun PillClassic(text: String, color: Color, modifier: Modifier = Modifier, filled: Boolean = false) {
    Box(
        modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (filled) color else color.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = if (filled) Color.White else color
        )
    }
}

/** مینیمال: برچسب با ته‌رنگ ملایم رنگ خودش (بدون گرادیان)؛ حالت انتخاب‌شده پر می‌شود. */
@Composable
private fun PillMinimal(text: String, color: Color, modifier: Modifier = Modifier, filled: Boolean = false) {
    val shape = RoundedCornerShape(com.example.ui.calm.ds.MinimalTokens.radiusXs)
    Box(
        modifier
            .clip(shape)
            .background(if (filled) color else color.copy(alpha = 0.10f))
            .border(com.example.ui.calm.ds.MinimalTokens.hairline, if (filled) color else color.copy(alpha = 0.30f), shape)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        G7IconLabelOpt(icon = g7LeadIcon(text), tint = if (filled) MaterialTheme.colorScheme.onPrimary else color) {
            Text(
                g7StripLeadingEmoji(text),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (filled) MaterialTheme.colorScheme.onPrimary else color
            )
        }
    }
}

/** برچسب ثابت و روشن «تخمینی» کنار تراز و رتبه. */
@Composable
internal fun EstimateBadge() {
    Pill("تخمینی", appTokens.warning)
}

@Composable
internal fun SoftButton(
    text: String,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    if (com.example.ui.theme.isMinimalUi()) SoftButtonMinimal(text = text, modifier = modifier, primary = primary, enabled = enabled, onClick = onClick) else SoftButtonClassic(text = text, modifier = modifier, primary = primary, enabled = enabled, onClick = onClick)
}

@Composable
private fun SoftButtonClassic(
    text: String,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val t = appTokens
    val bg = when {
        !enabled -> t.surfaceAlt
        primary -> t.accent
        else -> t.accentSoft
    }
    val fg = when {
        !enabled -> t.inkFaint
        primary -> Color.White
        else -> t.accent
    }
    Box(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = fg, textAlign = TextAlign.Center)
    }
}

/** مینیمال: دکمهٔ اصلی پر با رنگ تأکیدی؛ دکمهٔ فرعی خطی با خط مویی. */
@Composable
private fun SoftButtonMinimal(
    text: String,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val t = appTokens
    val shape = RoundedCornerShape(com.example.ui.calm.ds.MinimalTokens.radiusS)
    val bg = when {
        !enabled -> t.surfaceAlt
        primary -> t.accent
        else -> Color.Transparent
    }
    val fg = when {
        !enabled -> t.inkFaint
        primary -> MaterialTheme.colorScheme.onPrimary
        else -> t.accent
    }
    Box(
        modifier
            .heightIn(min = com.example.ui.calm.ds.MinimalTokens.buttonHeight)
            .clip(shape)
            .background(bg)
            .let { if (!primary && enabled) it.border(com.example.ui.calm.ds.MinimalTokens.hairline, t.hairline, shape) else it }
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = fg, textAlign = TextAlign.Center)
    }
}

/** یک حباب پاسخنامه. */
@Composable
internal fun Bubble(label: String, filled: Boolean, size: Int = 30, onClick: (() -> Unit)? = null) {
    val t = appTokens
    Box(
        Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(if (filled) t.ink else Color.Transparent)
            .border(1.4.dp, if (filled) t.ink else t.inkSoft, CircleShape)
            .let { if (onClick != null) it.clickable(onClick = onClick) else it },
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = if (filled) t.surface else t.inkSoft,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
internal fun KeyValueRow(key: String, value: String, valueColor: Color? = null) {
    val t = appTokens
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(key, style = MaterialTheme.typography.bodyMedium, color = t.inkSoft, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = valueColor ?: t.ink)
    }
}

@Composable
internal fun SectionTitle(text: String, trailing: String? = null) {
    if (com.example.ui.theme.isMinimalUi()) SectionTitleMinimal(text = text, trailing = trailing) else SectionTitleClassic(text = text, trailing = trailing)
}

@Composable
private fun SectionTitleClassic(text: String, trailing: String? = null) {
    val t = appTokens
    Row(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        // Graphics Pro (2): نشانهٔ گرادیانی هم‌خانوادهٔ سرتیترهای بخش‌های دیگر
        Box(
            Modifier.width(4.dp).height(16.dp).clip(RoundedCornerShape(2.dp))
                .background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(t.accent, t.accent.copy(alpha = 0.45f))))
        )
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = t.inkSoft, modifier = Modifier.weight(1f))
        if (trailing != null) Text(trailing, style = MaterialTheme.typography.labelMedium, color = t.inkFaint)
    }
}

/** مینیمال: سرتیتر متنی خاکستری، بدون نشانهٔ گرادیانی؛ فاصلهٔ بالای بخش ۳۲dp. */
@Composable
private fun SectionTitleMinimal(text: String, trailing: String? = null) {
    val t = appTokens
    Row(
        Modifier.fillMaxWidth().padding(
            top = com.example.ui.calm.ds.MinimalTokens.sectionTop,
            bottom = com.example.ui.calm.ds.MinimalTokens.sectionBottom
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        G7IconLabelOpt(icon = g7LeadIcon(text), tint = t.inkSoft, modifier = Modifier.weight(1f)) {
            Text(g7StripLeadingEmoji(text), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = t.inkSoft)
        }
        if (trailing != null) Text(trailing, style = MaterialTheme.typography.labelMedium, color = t.inkFaint)
    }
}

@Composable
internal fun TableRow(cells: List<String>, header: Boolean = false, weights: List<Float>, colors: List<Color?> = emptyList()) {
    val t = appTokens
    Row(
        Modifier
            .fillMaxWidth()
            .background(if (header) t.surfaceAlt else Color.Transparent)
            .padding(vertical = 8.dp, horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        cells.forEachIndexed { i, c ->
            Text(
                c,
                modifier = Modifier.weight(weights.getOrElse(i) { 1f }),
                style = if (header) MaterialTheme.typography.labelMedium else MaterialTheme.typography.bodyMedium,
                fontWeight = if (header || i == cells.lastIndex) FontWeight.Bold else FontWeight.Normal,
                color = colors.getOrNull(i) ?: if (header) t.inkSoft else t.ink,
                textAlign = if (i == 0) TextAlign.Start else TextAlign.Center
            )
        }
    }
}

@Composable
internal fun Gap(h: Int = 12) = Spacer(Modifier.height(h.dp))

@Composable
internal fun RowScope.Fill() = Spacer(Modifier.weight(1f))

@Composable
internal fun ColumnPad(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.Top) { content() }
}

/** تصویر سؤال شکلی (برش خودِ دفترچهٔ رسمی)؛ برای سؤال‌های متنی چیزی رسم نمی‌کند. */
@androidx.compose.runtime.Composable
internal fun ExamQuestionFigure(questionId: String, modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier) {
    val res = com.example.data.exam.ExamQuestionFigures1406.drawableFor(questionId) ?: return
    val t = appTokens
    androidx.compose.foundation.layout.Box(
        modifier
            .fillMaxWidth()
            .padding(top = 10.dp)
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
            .background(androidx.compose.ui.graphics.Color.White)
            .border(1.dp, t.inkSoft.copy(alpha = 0.25f), androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
            .padding(8.dp)
    ) {
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(res),
            contentDescription = "شکل سؤال از دفترچهٔ رسمی",
            contentScale = androidx.compose.ui.layout.ContentScale.FillWidth,
            modifier = androidx.compose.ui.Modifier.fillMaxWidth()
        )
    }
}


// ── Minimal: آیکون برداری (SVG) به‌جای ایموجی در پوستهٔ رابط؛ رشته‌ها دست‌نخورده‌اند و فقط هنگام نمایش در Minimal پیراسته می‌شوند. ──

private val g7BidiPrefix = Regex("^[\\x{200E}\\x{200F}\\x{202A}-\\x{202E}\\x{2066}-\\x{2069}\\s]*")
private val g7LeadEmoji = Regex("^([\\x{1F000}-\\x{1FAFF}\\x{2600}-\\x{27BF}\\x{2B00}-\\x{2BFF}\\x{2190}-\\x{21FF}\\x{2300}-\\x{23FF}]|[\\x{FE0F}\\x{200D}\\x{20E3}])+\\s*")
private val g7TrailMark = Regex("\\s*[\\x{2713}\\x{2714}\\x{2190}\\x{2192}\\x{2B05}\\x{27A1}][\\x{FE0F}]?\\s*$")

/** Minimal: ایموجی ابتدای برچسب پوسته را هنگام نمایش برمی‌دارد (نشانه‌های جهت‌نمای ابتدا حفظ می‌شوند). */
internal fun g7StripLeadingEmoji(s: String): String {
    val prefix = g7BidiPrefix.find(s)?.value ?: ""
    return prefix + s.substring(prefix.length).replace(g7LeadEmoji, "")
}

/** Minimal: آیکون برداری متناظر با ایموجی ابتدای برچسب (یا null). */
internal fun g7LeadIcon(s: String): androidx.compose.ui.graphics.vector.ImageVector? {
    val t = s.substring(g7BidiPrefix.find(s)?.value?.length ?: 0)
    return when {
        t.startsWith("🎉") -> Icons.Outlined.Celebration
        t.startsWith("✅") -> Icons.Outlined.CheckCircle
        t.startsWith("⚡") -> Icons.Outlined.Bolt
        t.startsWith("🟢") -> Icons.Outlined.PlayCircle
        t.startsWith("⏱") -> Icons.Outlined.Timer
        t.startsWith("⏰") -> Icons.Outlined.Alarm
        t.startsWith("📋") -> Icons.Outlined.Checklist
        t.startsWith("📘") -> Icons.Outlined.Book
        t.startsWith("📖") -> Icons.Outlined.AutoStories
        t.startsWith("💡") -> com.example.ui.calm.CalmSvgIcons.SectionExampleBulb
        t.startsWith("🏆") -> com.example.ui.calm.CalmSvgIcons.ExamTrophy
        t.startsWith("❌") -> Icons.Outlined.Cancel
        t.startsWith("⚪") -> Icons.Outlined.RadioButtonUnchecked
        t.startsWith("🎓") -> Icons.Outlined.School
        t.startsWith("📊") -> Icons.Outlined.BarChart
        t.startsWith("📄") -> Icons.Outlined.Description
        t.startsWith("📚") -> Icons.Outlined.LibraryBooks
        t.startsWith("☀") -> Icons.Outlined.WbSunny
        t.startsWith("🍁") -> Icons.Outlined.Eco
        t.startsWith("❄") -> Icons.Outlined.AcUnit
        t.startsWith("✍") -> Icons.Outlined.EditNote
        t.startsWith("📝") -> Icons.Outlined.EditNote
        t.startsWith("👁") -> Icons.Outlined.Visibility
        t.startsWith("❓") -> Icons.Outlined.Quiz
        t.startsWith("🧮") -> Icons.Outlined.Calculate
        t.startsWith("🔥") -> com.example.ui.calm.CalmSvgIcons.StreakFlame
        t.startsWith("⚠") -> Icons.Outlined.WarningAmber
        t.startsWith("🎯") -> com.example.ui.calm.CalmSvgIcons.SectionCheckTarget
        t.startsWith("📌") -> Icons.Outlined.PushPin
        t.startsWith("🔑") -> Icons.Outlined.Key
        t.startsWith("✓") -> Icons.Outlined.Check
        t.startsWith("✔") -> Icons.Outlined.Check
        t.startsWith("🚀") -> Icons.Outlined.RocketLaunch
        t.startsWith("✨") -> Icons.Outlined.AutoAwesome
        t.startsWith("🌟") -> Icons.Outlined.AutoAwesome
        t.startsWith("⭐") -> Icons.Outlined.AutoAwesome
        t.startsWith("📅") -> Icons.Outlined.CalendarToday
        t.startsWith("🧠") -> Icons.Outlined.Psychology
        t.startsWith("🔍") -> Icons.Outlined.Search
        else -> null
    }
}

/** Minimal: نشانهٔ انتهای برچسب (✓ یا پیکان) هنگام نمایش برداشته می‌شود. */
internal fun g7StripTrailingMark(s: String): String = s.replace(g7TrailMark, "")

/** Minimal: آیکون برداری برای نشانهٔ انتهای برچسب. */
internal fun g7TrailIcon(s: String): androidx.compose.ui.graphics.vector.ImageVector? {
    val t = s.trimEnd().removeSuffix("\uFE0F")
    return when {
        t.endsWith("✓") || t.endsWith("✔") -> Icons.Outlined.Check
        t.endsWith("←") || t.endsWith("⬅") -> Icons.AutoMirrored.Outlined.ArrowForward
        t.endsWith("→") || t.endsWith("➡") -> Icons.AutoMirrored.Outlined.ArrowBack
        else -> null
    }
}

/** Minimal: برچسب پوسته با آیکون برداری کنارش؛ وقتی آیکونی نیست فقط خود برچسب. */
@androidx.compose.runtime.Composable
internal fun G7IconLabelOpt(
    icon: androidx.compose.ui.graphics.vector.ImageVector?,
    tint: androidx.compose.ui.graphics.Color?,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
    iconAfter: Boolean = false,
    content: @androidx.compose.runtime.Composable () -> Unit
) {
    if (icon == null) {
        androidx.compose.foundation.layout.Box(modifier) { content() }
        return
    }
    val iconTint = tint ?: androidx.compose.material3.LocalContentColor.current
    androidx.compose.foundation.layout.Row(
        modifier = modifier,
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)
    ) {
        if (!iconAfter) androidx.compose.material3.Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = androidx.compose.ui.Modifier.size(16.dp))
        androidx.compose.foundation.layout.Box(androidx.compose.ui.Modifier.weight(1f, fill = false)) { content() }
        if (iconAfter) androidx.compose.material3.Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = androidx.compose.ui.Modifier.size(16.dp))
    }
}
