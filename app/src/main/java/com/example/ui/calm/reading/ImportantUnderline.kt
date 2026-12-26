package com.example.ui.calm.reading

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.TextUnitType

/*
 * ─────────────────────────────────────────────────────────────────────────────
 *  خط زیر «مطالب خیلی مهم» (درخواست کاربر ۱۴۰۵/۰۹/۱۶، اصلاح‌شده):
 *  «گفتم مطالب شدیداً مهم خط کشیده بشه زیرش». آنچه کاربر نمی‌خواست ترکیب «خط موج‌دار + کادر رنگی»
 *  بود. پس:
 *   • فقط یک خط صاف و یکدست (نه موج‌دار، نه خط‌چین، نه نقطه‌چین)، حدود ۲dp، با سرهای گرد؛
 *   • کمی پایین‌تر از دنباله و نقطه‌های زیر حروف فارسی تا نقطه‌ها را نبُرد؛
 *   • به رنگ دستهٔ معنایی؛ در هر سطر جدا (شکستن سطر راست‌به‌چپ)؛
 *   • هرگز با زمینهٔ رنگی هم‌زمان: کادر یا خط، نه هر دو.
 * ─────────────────────────────────────────────────────────────────────────────
 */

/** برچسب بازه‌هایی که زیرشان خط صاف «خیلی مهم» کشیده می‌شود (مقدار = رنگ ARGB به‌صورت هگز). */
const val IMPORTANT_LINE_TAG = "kp_important_line"

object ImportantUnderline {
    /** ضخامت خط (dp). */
    const val STROKE_DP = 2f

    /** فاصلهٔ اضافهٔ زیر پایین‌ترین نقطه/دنبالهٔ حروف (dp). */
    const val GAP_DP = 1.5f

    /** عمق تقریبی نقطه‌ها و دنباله‌های زیر خط کرسی در قلم‌های فارسی/عربی، نسبت به اندازهٔ قلم. */
    const val DESCENT_EM = 0.36f

    /** واژه‌هایی که یک عنوان پیش از «:» را «خیلی مهم» می‌کنند (نکتهٔ کلیدی، رابطه، قاعدهٔ طلایی، کنکوری). */
    val VERY_IMPORTANT_WORDS = listOf(
        "کلیدی", "مهم", "طلایی", "اصلی", "نکته", "رمز", "رابطه", "قاعده", "فرمول", "قانون", "حکم",
        "کنکور", "پرتکرار", "حتماً", "حتماً", "یادت باشد", "کلید", "🔑", "⭐", "📌"
    )

    /** آیا عنوان/عبارت [head] به‌خاطر واژه‌هایش «خیلی مهم» است؟ */
    fun isVeryImportantHead(head: String): Boolean = VERY_IMPORTANT_WORDS.any { head.contains(it) }

    fun encode(color: Color): String = Integer.toHexString(colorArgb(color))

    fun decode(item: String): Color? = item.toLongOrNull(16)?.let { Color(it.toInt()) }

    private fun colorArgb(c: Color): Int {
        val a = (c.alpha * 255f + 0.5f).toInt().coerceIn(0, 255)
        val r = (c.red * 255f + 0.5f).toInt().coerceIn(0, 255)
        val g = (c.green * 255f + 0.5f).toInt().coerceIn(0, 255)
        val b = (c.blue * 255f + 0.5f).toInt().coerceIn(0, 255)
        return (a shl 24) or (r shl 16) or (g shl 8) or b
    }

    /**
     * جای عمودی خط (px): زیر خط کرسی به اندازهٔ عمق نقطه‌ها + فاصله + نصف ضخامت، ولی هرگز
     * بیرون از پایین سطر (تا به سطر بعد نخورد) — مگر سطر آن‌قدر فشرده باشد که چاره‌ای نباشد،
     * که آن‌وقت باز هم زیر نقطه‌ها می‌ماند.
     */
    fun lineY(baseline: Float, lineBottom: Float, fontPx: Float, strokePx: Float, gapPx: Float): Float {
        val belowDots = baseline + fontPx * DESCENT_EM + gapPx + strokePx / 2f
        val limit = lineBottom - strokePx / 2f
        return if (belowDots <= limit) belowDots else maxOf(limit, baseline + fontPx * DESCENT_EM + strokePx / 2f)
    }

    /** یک تکه خط در یک سطر. */
    data class Segment(val line: Int, val left: Float, val right: Float, val color: Color)

    /** بازه‌های برچسب‌خورده ← تکه‌های هر سطر (از اولین تا آخرین گلیف دیدنی بازه در همان سطر). */
    fun segments(text: AnnotatedString, l: TextLayoutResult): List<Segment> {
        val ranges = text.getStringAnnotations(IMPORTANT_LINE_TAG, 0, text.length)
        if (ranges.isEmpty()) return emptyList()
        val len = l.layoutInput.text.length
        val out = ArrayList<Segment>()
        for (a in ranges) {
            val color = decode(a.item) ?: continue
            val s0 = a.start.coerceIn(0, len)
            val e0 = a.end.coerceIn(0, len)
            if (s0 >= e0) continue
            val first = l.getLineForOffset(s0)
            val last = l.getLineForOffset(e0 - 1).coerceAtMost(l.lineCount - 1)
            for (line in first..last) {
                val s = maxOf(s0, l.getLineStart(line))
                val e = minOf(e0, l.getLineEnd(line, visibleEnd = true))
                if (s >= e) continue
                var minX = Float.MAX_VALUE
                var maxX = -Float.MAX_VALUE
                for (o in s until e) {
                    if (text[o].isWhitespace() && (o == s || o == e - 1)) continue
                    val b = l.getBoundingBox(o)
                    if (b.width <= 0f) continue
                    if (b.left < minX) minX = b.left
                    if (b.right > maxX) maxX = b.right
                }
                if (minX >= maxX) continue
                out.add(Segment(line, minX, maxX, color))
            }
        }
        return out
    }
}

/**
 * خط صاف زیر بازه‌های [IMPORTANT_LINE_TAG]. اگر [enabled] خاموش باشد یا بازه‌ای نباشد، هیچ کاری نمی‌کند.
 * [layout] همان TextLayoutResult متن است (از onTextLayout).
 */
fun Modifier.importantUnderlines(text: AnnotatedString, layout: () -> TextLayoutResult?, enabled: Boolean = true): Modifier {
    if (!enabled) return this
    if (text.getStringAnnotations(IMPORTANT_LINE_TAG, 0, text.length).isEmpty()) return this
    return drawBehind {
        val l = layout() ?: return@drawBehind
        val stroke = ImportantUnderline.STROKE_DP * density
        val gap = ImportantUnderline.GAP_DP * density
        val fs = l.layoutInput.style.fontSize
        val fontPx = when (fs.type) {
            TextUnitType.Sp -> fs.toPx()
            TextUnitType.Em -> fs.value * 16f * fontScale * density
            else -> 16f * fontScale * density
        }
        for (seg in ImportantUnderline.segments(text, l)) {
            val y = ImportantUnderline.lineY(l.getLineBaseline(seg.line), l.getLineBottom(seg.line), fontPx, stroke, gap)
            val half = stroke / 2f
            val x0 = seg.left + half
            val x1 = (seg.right - half).coerceAtLeast(x0)
            drawLine(seg.color, Offset(x0, y), Offset(x1, y), strokeWidth = stroke, cap = StrokeCap.Round)
        }
    }
}
