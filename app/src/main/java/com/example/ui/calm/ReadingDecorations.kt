package com.example.ui.calm

import android.content.Context
import com.example.data.local.AccountScopedPrefs
import com.example.data.local.ActiveAccount
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.example.R
import com.example.ui.theme.DiacriticsColorPalette

/*
 * تزئین‌های متن درس (v7):
 *  ۱) متن عربیِ دارای حرکت → قلم انتخابی «فونت عبارات عربی» (پیش‌فرض: همان قلم برنامه = فونت گوشی).
 *  ۲) حرکات رنگی (اختیاری) یا «حرکات معمولی» هم‌رنگ متن — تنظیمات › درس و مطالعه.
 *  ۳) زیرخط نکته‌های مهم با رنگ انتخابی کاربر (Compose رنگ زیرخط را پشتیبانی نمی‌کند؛ اینجا خودمان می‌کشیم).
 *  ۴) «نکتهٔ من»: لمس طولانی روی هر بند درس آن را هایلایت و زیرخط می‌کند و برای همیشه ذخیره می‌شود.
 */

object ArabicNaskh {
    /** قلم عربی پیش‌فرض وقتی فونتی داده نشده: قلم نسخ خود اندروید (حرف و حرکت در یک قلم؛ نه شهرزاد). */
    val family: FontFamily get() = com.example.ui.calm.reading.SystemArabicFont.family

    /** شهرزاد جدید (SIL Scheherazade New، مجوز OFL)؛ هنوز در برنامه هست و از «فونت عبارات عربی» انتخاب می‌شود. */
    val scheherazadeNew: FontFamily by lazy(LazyThreadSafetyMode.PUBLICATION) {
        // با Bold واقعی (scheherazade_bold) تا عبارت عربی در عنوان‌های پررنگ کنار فارسیِ Bold نازک نماند
        com.example.ui.calm.reading.ArabicFontStore.builtInFamily(com.example.ui.calm.reading.ArabicFontChoice.SCHEHERAZADE_NEW)
    }
}

/** فتحه، کسره، ضمه، تنوین‌ها، تشدید، سکون و الف خنجری. */
fun isHarakat(c: Char): Boolean = c in '\u064B'..'\u0652' || c == '\u0670'

private fun isArabicLetter(c: Char): Boolean =
    c in '\u0621'..'\u064A' || c in '\u0671'..'\u06D3' || c == '\u0640' || c == '\u06CC' || c == '\u06A9'

private const val ARABIC_GAP_CHARS = " \u00A0،؛؟.!:«»()[]-–"

/**
 * بازه‌های «متن عربیِ حرکت‌دار»: کلمه‌هایی که دست‌کم یک حرکت دارند؛ کلمه‌های پشت‌سرهم با فاصله یا
 * نشانهٔ کوتاه بینشان یکی می‌شوند تا یک عبارت عربی یک‌جا با قلم نسخ نمایش داده شود.
 * متن فارسیِ بی‌حرکت دست نمی‌خورد.
 */
fun arabicVocalizedRanges(text: String): List<IntRange> {
    val words = ArrayList<IntRange>()
    var i = 0
    val n = text.length
    while (i < n) {
        if (isArabicLetter(text[i]) || isHarakat(text[i])) {
            val start = i
            var letters = 0
            var marks = 0
            while (i < n && (isArabicLetter(text[i]) || isHarakat(text[i]) || text[i] == '\u200C')) {
                if (isHarakat(text[i])) marks++ else if (text[i] != '\u200C') letters++
                i++
            }
            if (letters > 0 && marks > 0) words.add(start until i)
        } else {
            i++
        }
    }
    if (words.size < 2) return words
    val merged = ArrayList<IntRange>(words.size)
    var cur = words[0]
    for (k in 1 until words.size) {
        val next = words[k]
        val gap = text.substring(cur.last + 1, next.first)
        cur = if (gap.length <= 3 && gap.all { it in ARABIC_GAP_CHARS }) cur.first..next.last
        else { merged.add(cur); next }
    }
    merged.add(cur)
    return merged
}

/** تنظیمات تزئین متن درس که از کنترلر تم خوانده می‌شود. */
data class ReadingDecor(
    val coloredHarakat: Boolean,
    val palette: DiacriticsColorPalette,
    val isDark: Boolean,
    val arabicScale: Float,
    val underlineColor: Color?,
    val markBackground: Color,
    /** فونت تکه‌های عربی (تنظیمات › فونت عربی)؛ null = فونت گوشی. */
    val arabicFamily: FontFamily? = null,
    /** فونت آیه‌های داخل ﴿﴾؛ null = همان [arabicFamily]. */
    val verseFamily: FontFamily? = null,
    /** اندازهٔ جدای متن عربی نسبت به متن فارسی کنارش. */
    val arabicTextScale: Float = 1.12f,
    /** «حرکات رنگی» فقط با قلم عربیِ مخصوص (ArabicFontSpec.marksColorSafe)؛ وگرنه حرکات هم‌رنگ متن. */
    val marksColorSafe: Boolean = false
)

/**
 * قلم عربیِ انتخابی کاربر روی عبارت‌های عربی (یک قلم برای کل عبارت، هرگز وسط کلمه).
 * با قلم برنامه/گوشی حرکات رنگی نمی‌شوند (رنگ جدا حرکت را جدا از حرفش رسم می‌کند)؛
 * «حرکات رنگی» فقط با قلم عربیِ مخصوص (marksColorSafe) روشن می‌شود.
 */
fun AnnotatedString.Builder.applyArabicDecor(text: String, decor: ReadingDecor) {
    val regular = decor.arabicFamily ?: ArabicNaskh.family
    for (r in com.example.ui.calm.reading.ArabicScript.runs(text)) {
        val verse = r.isVerse && !com.example.ui.calm.reading.ArabicScript.verseNeedsRegularFont(text, r)
        val fam = if (verse) (decor.verseFamily ?: regular) else regular
        addStyle(
            SpanStyle(fontFamily = fam, fontSize = (decor.arabicTextScale * decor.arabicScale).em),
            r.start,
            r.end
        )
    }
    // رنگ جدای حرکت فقط داخل تکه‌های عربی و فقط با قلم عربیِ مخصوص (marksColorSafe)؛ با قلم برنامه/گوشی
    // رنگ جدا حرف و حرکتش را دو تکه می‌کشد، پس آنجا حرکات هم‌رنگ متن می‌مانند.
    if (decor.coloredHarakat && decor.marksColorSafe) {
        for (r in com.example.ui.calm.reading.ArabicScript.runs(text)) {
            for (idx in r.start until r.end) {
                val c = text[idx]
                if (isHarakat(c)) addStyle(SpanStyle(color = decor.palette.colorForDiacritic(c, decor.isDark)), idx, idx + 1)
            }
        }
    }
}

/** نام برچسب بازه‌های «نکتهٔ من» (نام قدیمی برای سازگاری؛ دیگر هیچ خطی زیرشان کشیده نمی‌شود). */
const val KEY_POINT_UNDERLINE_TAG = "kp_underline"

/**
 * زمینهٔ ملایم گرد پشت بازه‌های برچسب‌خورده با [KEY_POINT_UNDERLINE_TAG]، در هر سطر جدا (RTL و LTR).
 * کاربر هیچ زیرخطی نمی‌خواهد؛ پس به‌جای خط، یک تهِ رنگ نرم با گوشه‌های گرد.
 */
fun Modifier.keyPointTints(
    text: AnnotatedString,
    layout: () -> TextLayoutResult?,
    color: Color?
): Modifier {
    if (color == null) return this
    val ranges = text.getStringAnnotations(KEY_POINT_UNDERLINE_TAG, 0, text.length)
    if (ranges.isEmpty()) return this
    return drawBehind {
        val l = layout() ?: return@drawBehind
        val maxOffset = l.layoutInput.text.length
        val pad = 3.dp.toPx()
        for (a in ranges) {
            val start = a.start.coerceIn(0, maxOffset)
            val end = a.end.coerceIn(0, maxOffset)
            if (start >= end) continue
            val firstLine = l.getLineForOffset(start)
            val lastLine = l.getLineForOffset(end - 1)
            for (line in firstLine..lastLine) {
                val ls = maxOf(start, l.getLineStart(line))
                val le = minOf(end, l.getLineEnd(line, visibleEnd = true))
                if (ls >= le) continue
                var minX = Float.MAX_VALUE
                var maxX = -Float.MAX_VALUE
                for (o in ls until le) {
                    val b = l.getBoundingBox(o)
                    if (b.width <= 0f) continue
                    if (b.left < minX) minX = b.left
                    if (b.right > maxX) maxX = b.right
                }
                if (minX >= maxX) continue
                val top = l.getLineTop(line)
                val h = l.getLineBottom(line) - top
                drawRoundRect(
                    color.copy(alpha = color.alpha * 0.16f),
                    topLeft = androidx.compose.ui.geometry.Offset(minX - pad, top + h * 0.12f),
                    size = androidx.compose.ui.geometry.Size(maxX - minX + pad * 2, h * 0.76f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx())
                )
            }
        }
    }
}

/** «نکته‌های من»: بندهایی که کاربر با لمس طولانی علامت زده (ماندگار در SharedPreferences). */
@Stable
class LessonMarksStore(context: Context, accountId: String? = ActiveAccount.uid) {
    private val appContext = context.applicationContext

    /** Per-account (AccountScopedPrefs, same pattern as LocalKonkoorStore); `null` = guest. */
    var accountId: String? = accountId?.takeIf { it.isNotBlank() }
        private set

    private var prefs = AccountScopedPrefs.open(appContext, PREFS_NAME, this.accountId)
    var marks: Set<String> by mutableStateOf(prefs.getStringSet(KEY, emptySet())?.toSet() ?: emptySet())
        private set

    /** Shows [newAccountId]'s own marks (guest = `null`); called on every auth change. */
    @Synchronized
    fun switchAccount(newAccountId: String?) {
        val target = newAccountId?.takeIf { it.isNotBlank() }
        if (target == accountId) return
        accountId = target
        prefs = AccountScopedPrefs.open(appContext, PREFS_NAME, target)
        marks = prefs.getStringSet(KEY, emptySet())?.toSet() ?: emptySet()
    }

    fun key(lessonId: String, line: String): String = lessonId + "|" + line.trim().hashCode().toString(36)

    fun isMarked(lessonId: String, line: String): Boolean = key(lessonId, line) in marks

    fun toggle(lessonId: String, line: String): Boolean {
        val k = key(lessonId, line)
        val nowMarked = k !in marks
        marks = if (nowMarked) marks + k else marks - k
        prefs.edit().putStringSet(KEY, HashSet(marks)).apply()
        return nowMarked
    }

    fun countFor(lessonId: String): Int = marks.count { it.startsWith("$lessonId|") }

    companion object {
        private const val KEY = "marks"
        const val PREFS_NAME = "lesson_marks_v7"
    }
}

/** درس در حال خواندن + انبار نکته‌ها؛ بیرون از صفحهٔ درس null است و لمس طولانی کاری نمی‌کند. */
data class LessonMarkScope(val lessonId: String, val store: LessonMarksStore)

val LocalLessonMarks = staticCompositionLocalOf<LessonMarkScope?> { null }

@Volatile
private var marksStoreInstance: LessonMarksStore? = null

/** یک انبار مشترک برای کل برنامه (تا شمارندهٔ «نکته‌های من» و صفحهٔ درس هم‌گام بمانند). */
fun lessonMarksStoreFor(context: Context): LessonMarksStore =
    marksStoreInstance ?: synchronized(LessonMarksStore::class.java) {
        marksStoreInstance ?: LessonMarksStore(context.applicationContext).also { store ->
            marksStoreInstance = store
            ActiveAccount.addListener { store.switchAccount(it) }
            store.switchAccount(ActiveAccount.uid)
        }
    }
