package com.example.ui.calm

import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.Grade
import com.example.data.curriculum.LessonPrerequisites
import com.example.data.curriculum.ZeroLesson
import com.example.data.curriculum.normalizedSubjectId
import com.example.data.firebase.CloudLessonProgress
import android.content.Context
import ir.konkur.planner.bridge.HostExamDates
import java.util.Calendar

/*
 * «از صفر» (v7-ui)
 * ----------------
 * درس «پایه از صفر» = درسی که پیش از کتاب دهم خوانده می‌شود و از مفاهیم پایه شروع می‌کند.
 * قرارداد با کارگرهای محتوا (یک جا، تا هر تغییر فقط اینجا اعمال شود):
 *   • grade = Grade.SUB_ZERO، یا
 *   • شناسه شامل «-00-paye-» (مثل dini1-00-paye-01…) یا «far0-…»، یا
 *   • عنوان با «پایه از صفر» شروع شود، یا bookTitle/chapterTitle شامل «از صفر»/«زیرِ صفر» باشد.
 * رابط کاربری فقط وقتی ادعای «از صفر» می‌کند که برای آن درس چنین درس‌هایی واقعاً وجود داشته باشد.
 */
fun ZeroLesson.isFromZeroFoundation(): Boolean =
    grade == Grade.SUB_ZERO ||
        id.contains("-00-paye-") ||
        id.startsWith("far0-") ||
        id.startsWith("econ-z") ||
        id.startsWith("psych-z") ||
        id.startsWith("logic-z") ||
        id.startsWith("phil-z") ||
        id.startsWith("math1-z") ||
        id.startsWith("math1-r") ||
        id.startsWith("hist0-") ||
        id.startsWith("hist_00") ||
        id.startsWith("soc0-") ||
        id.startsWith("soc_00") ||
        id.startsWith("geo0-") ||
        id.startsWith("ar0-") ||
        id.startsWith("arabic0-") ||
        id.startsWith("ar-zero-") ||
        id.startsWith("arozero-") ||
        id.startsWith("arooz_00") ||
        id.startsWith("arooz_01") ||
        title.startsWith("پایه از صفر") ||
        title.startsWith("عربی از صفر") ||
        bookTitle.contains("از صفر") ||
        chapterTitle.contains("از صفر") ||
        chapterTitle.contains("زیرِ صفر") ||
        chapterTitle.contains("زیر صفر") ||
        levelBadge.contains("زیر صفر") ||
        levelBadge.contains("زیرِ صفر") ||
        levelBadge.contains("منفی صفر")

/** درس‌های «پایه از صفر» یک درس به ترتیب آموزشی. */
fun fromZeroLessonsOf(subjectId: String, all: List<ZeroLesson>): List<ZeroLesson> =
    subjectLessonsInOrder(subjectId, all).filter { it.isFromZeroFoundation() }

/** آیا اصلاً درس «از صفر» در برنامه هست؟ (برای اینکه هیچ متنی بی‌پشتوانه «از صفر» نگوید.) */
fun hasAnyFromZero(all: List<ZeroLesson>): Boolean = all.any { it.isFromZeroFoundation() }

/** پیشنهاد امروز به همراه دلیلش. */
/** perf: نمونه‌ها پس از ساخت هرگز تغییر نمی‌کنند؛ Compose می‌تواند ترکیب را رد کند. */
@androidx.compose.runtime.Immutable
data class TodayPick(
    val lesson: ZeroLesson,
    /** چرا این درس؟ (یک جملهٔ کوتاه) */
    val reason: String,
    val kind: Kind
) {
    enum class Kind { FROM_ZERO, FOUNDATION, WEAKNESS, PATH }
}

/**
 * انتخاب درس بعدی امروز:
 *  ۱) مبتدی («از صفر»): اولین درس «پایه از صفر» ناتمام (اول درس‌های ضعیف، بعد ترتیب پایه‌ها).
 *  ۲) مبتدی: اولین پایهٔ کلیدی دهم ناتمام (LessonPrerequisites.nextFoundation).
 *  ۳) ضعف: اولین درسِ «یادگیری» برنامهٔ تطبیقی که هنوز تمام نشده (با دلیل خود موتور).
 *  ۴) در غیر این صورت، درس بعدی مسیر.
 */
@Volatile private var cachedZeroCatalogRef: List<ZeroLesson>? = null
@Volatile private var cachedZeroBySubject: Map<String, List<ZeroLesson>> = emptyMap()

private fun fromZeroBySubject(all: List<ZeroLesson>): Map<String, List<ZeroLesson>> {
    if (cachedZeroCatalogRef === all && cachedZeroBySubject.isNotEmpty()) return cachedZeroBySubject
    val built = HashMap<String, MutableList<ZeroLesson>>()
    for (l in all) {
        if (l.isFromZeroFoundation()) {
            built.getOrPut(l.normalizedSubjectId()) { mutableListOf() }.add(l)
        }
    }
    val sorted = HashMap<String, List<ZeroLesson>>(built.size)
    for ((sid, list) in built) {
        sorted[sid] = subjectLessonsInOrder(sid, list)
    }
    if (FlashcardAndQuizBank.isGlobalCatalog(all)) {
        cachedZeroCatalogRef = all
        cachedZeroBySubject = sorted
    }
    return sorted
}

fun pickTodayLesson(
    all: List<ZeroLesson>,
    progress: Map<String, CloudLessonProgress>,
    fromZero: Boolean,
    weakSubjects: List<String>,
    planLearn: List<Pair<String, String>>,
    pathNext: ZeroLesson?,
    dayIndex: Long = java.util.concurrent.TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis() + java.util.TimeZone.getDefault().getOffset(System.currentTimeMillis()))
): TodayPick? {
    if (all.isEmpty()) return null
    fun open(l: ZeroLesson) = progress[l.id]?.isCompleted != true
    val byId = if (FlashcardAndQuizBank.isGlobalCatalog(all)) FlashcardAndQuizBank.lessonsById else all.associateBy { it.id }

    if (fromZero) {
        // هر روز یک درس دیگر (نه همیشه عربی): درس‌هایی که «پایه از صفر»ِ باز دارند به نوبت می‌آیند؛
        // اگر نقطه‌ضعفی ثبت شده باشد، نوبت فقط بین همان درس‌هاست.
        val zeroBySubject = fromZeroBySubject(all)
        val candidates = (weakSubjects + LessonPrerequisites.SUBJECT_ORDER).distinct().mapNotNull { sid ->
            zeroBySubject[sid]?.firstOrNull(::open)?.let { sid to it }
        }
        if (candidates.isNotEmpty()) {
            val weakOnes = candidates.filter { it.first in weakSubjects }
            val pool = weakOnes.ifEmpty { candidates }
            val next = pool[((dayIndex % pool.size + pool.size) % pool.size).toInt()].second
            return TodayPick(next, "پایه از صفر: اول این را بخوان تا درس‌های کتاب ساده شوند.", TodayPick.Kind.FROM_ZERO)
        }
        val foundation = runCatching {
            LessonPrerequisites.nextFoundation(LessonPrerequisites.build(all), progress, weakSubjects)
        }.getOrNull()
        if (foundation != null) {
            val reason = foundation.neededBy.firstOrNull()?.let { "پایهٔ لازم: «${displayLessonTitle(it)}» به این درس نیاز دارد." }
                ?: "پایهٔ دهم؛ بنای درس‌های یازدهم و دوازدهم."
            return TodayPick(foundation.lesson, reason, TodayPick.Kind.FOUNDATION)
        }
    }
    for ((lessonId, reason) in planLearn) {
        val l = byId[lessonId] ?: continue
        if (open(l)) return TodayPick(l, reason.ifBlank { "بر اساس نقطه‌ضعف‌های تمرین‌هایت" }, TodayPick.Kind.WEAKNESS)
    }
    pathNext?.let { return TodayPick(it, "درس بعدی مسیر کتاب", TodayPick.Kind.PATH) }
    return null
}

/** عنوان تمیز درس برای نمایش: حذف «(پایه دهم)»/«(پایهٔ یازدهم)» تکراری و فاصله‌های اضافه. */
fun displayLessonTitle(l: ZeroLesson): String = cleanLessonTitle(l.title)

private val gradeParen = Regex("""\s*\((?:پایه|پایهٔ|پایه‌ی)\s*(?:دهم|یازدهم|دوازدهم)\)""")
private val spaces = Regex("""\s{2,}""")

fun cleanLessonTitle(raw: String): String =
    raw.replace(gradeParen, "").replace(spaces, " ").replace(" :", ":").trim()

/*
 * شمارش معکوس کنکور ۱۴۰۶ — یک تاریخ برای همهٔ اپ: همان تاریخی که در تنظیمات برنامه‌ریز انتخاب شده
 * (پیش‌فرض «۱۱ تیر ۱۴۰۶»، غیررسمی؛ تاریخ رسمی هنوز اعلام نشده). برنامه‌ریز، این شمارش و نقشهٔ راه همه از
 * [HostExamDates] می‌خوانند تا عددها یکی باشند.
 */
/** ۱۱ تیر ۱۴۰۶ = 2 July 2027, the planner's default; used only when no context is at hand */
private const val DEFAULT_KONKOOR_1406_EPOCH_DAY: Long = 21_001L

fun konkoor1406EpochDay(context: Context?): Long =
    // v76: the approximate date the student typed in «تنظیمات › اطلاعات من» (Moalem28 target) wins when set
    context?.let { c -> runCatching { M28Profile.targetEpochDay(c) }.getOrNull() }
        ?: context?.let { runCatching { HostExamDates.konkurEpochDay(it) }.getOrNull() } ?: DEFAULT_KONKOOR_1406_EPOCH_DAY

/** «تاریخ تخمینی · ۱۱ تیر ۱۴۰۶», or «تاریخ انتخابی تو · …» when the student picked another date in the planner */
fun konkoor1406DateLine(context: Context): String = runCatching {
    M28Profile.ensure(context)
    if (M28Profile.targetEpochDay(context) != null) return@runCatching "تاریخ انتخابی تو · " + faDigits(M28Profile.target)
    val label = HostExamDates.konkurLabel(context)
    if (HostExamDates.konkurChosenByStudent(context)) "تاریخ انتخابی تو · $label" else "تاریخ تخمینی · $label"
}.getOrDefault("تاریخ تخمینی · ۱۱ تیر ۱۴۰۶")

fun daysUntilKonkoor1406(context: Context? = null, now: Calendar = Calendar.getInstance()): Int {
    // the local calendar day as an epoch day, without java.time (this app still starts on API 24)
    val utc = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
        clear(); set(now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH), 0, 0, 0)
    }
    val today = utc.timeInMillis / 86_400_000L
    return (konkoor1406EpochDay(context) - today).toInt().coerceAtLeast(0)
}
