package com.example.ui.exam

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
import com.example.ui.calm.reading.ArabicAwareText as Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.design.appTokens

/** اجزای مشترک حالت آزمون به سبک «معلم ۲۸» (ui/m28 + ui/m28look)؛ رنگ‌ها از تم (appTokens / colorScheme). */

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

/**
 * کارت آزمون به سبک «معلم ۲۸» (FancyCard): سطح surfaceContainerLow، گوشهٔ ۱۸، رنگ‌مایهٔ ملایم و نوار رنگی کنارهٔ شروع.
 * [wash] رنگ تأکید کارت است (پیش‌فرض: رنگ اصلی تم)؛ [strip] دیگر نوار بالایی نمی‌کشد چون نوار کناری همیشه هست.
 */
@Composable
internal fun PaperCard(
    modifier: Modifier = Modifier,
    wash: Color? = null,
    strip: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    com.example.ui.m28look.M28Panel(
        modifier = modifier,
        accent = wash ?: MaterialTheme.colorScheme.primary,
        onClick = onClick,
    ) { content() }
}


/** قرص «معلم ۲۸»: زمینهٔ رنگی کم‌رنگ، متن خوانا، حاشیهٔ نازک؛ [filled] = نوار پررنگ با متن سفید. */
@Composable
internal fun Pill(text: String, color: Color, modifier: Modifier = Modifier, filled: Boolean = false) {
    com.example.ui.m28look.M28Tag(text = text, color = color, modifier = modifier, filled = filled)
}

/** برچسب ثابت و روشن «تخمینی» کنار تراز و رتبه. */
@Composable
internal fun EstimateBadge() {
    Pill("تخمینی", appTokens.warning)
}

/** دکمهٔ «معلم ۲۸»: اصلی = قرص پررنگ (Button)، فرعی = قرص خط‌دار (OutlinedButton). */
@Composable
internal fun SoftButton(
    text: String,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    com.example.ui.m28look.M28Button(text = text, modifier = modifier, primary = primary, enabled = enabled, onClick = onClick)
}

/** یک حباب پاسخنامه. */
@Composable
internal fun Bubble(label: String, filled: Boolean, size: Int = 30, onClick: (() -> Unit)? = null) {
    val t = appTokens
    Box(
        Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(if (filled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.06f))
            .border(1.4.dp, if (filled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), CircleShape)
            .let { if (onClick != null) it.clickable(onClick = onClick) else it },
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = if (filled) MaterialTheme.colorScheme.onPrimary else t.inkSoft,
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

/** عنوان بخش به سبک «معلم ۲۸»: خط‌تیرهٔ کوچک رنگی + برچسب پررنگ. */
@Composable
internal fun SectionTitle(text: String, trailing: String? = null) {
    com.example.ui.m28look.M28SectionLabel(text = text, trailing = trailing)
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
