package com.example.ui.calm

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.svgtext.Text

/*
 * ui-clarity (فقط سبک مینیمال): ابزارهای مشترک برای کم کردن سردرگمی.
 *  - کارت داخل کارت در مینیمال تخت کشیده می‌شود (LocalMinimalCardDepth).
 *  - راهنماهای طولانی همیشگی ← یک خط کوتاه + آیکون «i» که متن کامل اصلی را باز می‌کند (MinimalHint).
 *  - نام‌های نمایشی یکدست برای یک قابلیت (minimalToolTitle و MinimalNames)؛ داده و متن آموزشی دست نمی‌خورد.
 *  - سربرگ یکسان صفحه‌های داخلی: میزبان ابزار عنوان را در نوار بالا نشان می‌دهد و صفحهٔ داخلی عنوان را تکرار نمی‌کند.
 * سبک کلاسیک هیچ‌کدام از این‌ها را نمی‌خواند.
 */

/** عمق کارت فعلی در مینیمال: ۰ = بیرون از کارت؛ کارت داخلی (≥۱) بدون قاب، سایه و زمینه کشیده می‌شود. */
val LocalMinimalCardDepth = staticCompositionLocalOf { 0 }

/** عنوانی که میزبان (نوار بالا) نشان داده است؛ صفحهٔ داخلی همان عنوان را دوباره نمی‌نویسد. */
val LocalMinimalHostTitle = staticCompositionLocalOf<String?> { null }

/** «تأکید اصلی» برای یک ردیف تکراری (مثلاً فقط بلوک جاریِ برنامه دکمهٔ پررنگ دارد). */
val LocalMinimalEmphasis = staticCompositionLocalOf { true }

/** آستانهٔ «راهنمای طولانی»: بیش از این، فقط یک خط کوتاه دیده می‌شود. */
internal const val MINIMAL_HINT_LIMIT = 90

/** یک خط کوتاه از ابتدای متن (تا اولین پایان جمله، حداکثر ~۷۰ نویسه). */
internal fun minimalShortLine(text: String, max: Int = 70): String {
    val t = text.trim().replace('\n', ' ')
    val cut = t.indexOfAny(charArrayOf('.', '؛', '!', '؟', '?', ':', '\n')).let { if (it in 12..max) it + 1 else -1 }
    if (cut > 0) return t.substring(0, cut).trim()
    if (t.length <= max) return t
    val sp = t.lastIndexOf(' ', max).takeIf { it > max / 2 } ?: max
    return t.substring(0, sp).trim() + "…"
}

/**
 * راهنمای جمع‌وجور: یک خط کوتاه + آیکون «i»؛ لمس، متن کامل اصلی را همان‌جا باز می‌کند (چیزی حذف نمی‌شود).
 * متن کوتاه (کمتر از [MINIMAL_HINT_LIMIT]) همان‌طور کامل نشان داده می‌شود.
 */
@Composable
fun MinimalHint(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodySmall,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    short: String? = null,
    limit: Int = MINIMAL_HINT_LIMIT
) {
    if (text.length <= limit && short == null) {
        Text(text, style = style, color = color, modifier = modifier)
        return
    }
    var open by rememberSaveable(text) { mutableStateOf(false) }
    val c = MaterialTheme.colorScheme
    Column(
        modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { open = !open }
            .semantics { contentDescription = if (open) "بستن توضیح" else "نمایش توضیح کامل" }
            .animateContentSize()
            .testTag("minimal_hint")
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(
                Icons.Outlined.Info,
                contentDescription = null,
                tint = c.primary,
                modifier = Modifier.padding(top = 2.dp).size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            if (open) {
                Text(text, style = style, color = color, modifier = Modifier.weight(1f))
            } else {
                Text(
                    short ?: minimalShortLine(text),
                    style = style,
                    color = color,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/** سبک یکسان سرتیتر بخش در مینیمال (همهٔ سرتیترهای بخش از همین می‌خوانند). */
@Composable
fun minimalSectionTitleStyle(): TextStyle = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)

/** رنگ یکسان سرتیتر بخش در مینیمال. */
@Composable
fun minimalSectionTitleColor(): Color = MaterialTheme.colorScheme.onSurfaceVariant

/**
 * نام‌های نمایشی یکدست در مینیمال (هر قابلیت یک نام). نگاشت قدیم ← جدید در AUDIT.md آمده است.
 * فقط برچسب‌های رابط؛ متن درس‌ها و داده‌ها تغییری نمی‌کنند.
 */
object MinimalNames {
    const val MEMO = "حفظ‌کردنی‌ها"
    const val MEMO_LESSON = "حفظ‌کردنی‌های این درس"
    const val MEMO_BOOK_VIEW = "حفظ‌کردنی‌ها · نمای کتاب"
    const val MNEMONICS = "رمزهای حفظ"
    const val MEMORIZED = "حفظ شد"
    const val PLANNER = "برنامه‌ریز"
    const val PLANNER_TODAY_TAB = "امروز"
    const val PLANNER_PHASES = "۵ فاز تا ۱۴۰۶"
    const val PHASES_PROGRESS = "پیشرفت ۵ فاز"
    const val TASKS = "کارها و تقویم"
    const val ROADMAP = "نقشهٔ راه ۱۴۰۶"
    const val PATH_100 = "مسیر ۱ تا ۱۰۰"
    const val STAGED_PATH = "مسیر مرحله‌ای ۵ درس کلیدی"
    const val TODAY_STEPS = "قدم‌های امروز"
    const val ALL_LESSONS = "همهٔ درس‌ها"
    const val TEXTBOOKS = "کتاب‌های درسی (PDF)"
    const val EXAMS = "آزمون‌های کنکور و نهایی"
    const val FLASHCARDS = "فلش‌کارت"
    const val SAVED = "نشان‌شده‌ها"
    const val SETTINGS_GROUP = "تنظیمات و حساب"
}

/** عنوان نمایشی ابزار در مینیمال (کلاسیک همان [toolTitle] را نشان می‌دهد). */
fun minimalToolTitle(id: ToolId): String = when (id) {
    ToolId.PLANNER -> MinimalNames.PLANNER
    ToolId.DAILY_PLAN -> MinimalNames.TASKS
    ToolId.ROADMAP -> MinimalNames.ROADMAP
    ToolId.PATH_100 -> MinimalNames.PATH_100
    ToolId.LIBRARY -> MinimalNames.TEXTBOOKS
    ToolId.ALL_LESSONS -> MinimalNames.ALL_LESSONS
    ToolId.EXAM_ARCHIVE -> MinimalNames.EXAMS
    ToolId.STAGED_PATH -> MinimalNames.STAGED_PATH
    else -> toolTitle(id)
}

/** برچسب‌های تست را برای uiautomator (resource-id) آشکار می‌کند؛ فقط مینیمال، بدون اثر بصری. */
@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
fun Modifier.minimalTestTagsAsResourceId(): Modifier =
    this.semantics { testTagsAsResourceId = true }
