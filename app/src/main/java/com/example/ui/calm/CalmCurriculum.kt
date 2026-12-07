package com.example.ui.calm

import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.Grade
import com.example.data.curriculum.LearningPath1406
import com.example.data.curriculum.LearningPathStatus
import com.example.data.curriculum.LearningPathStep
import com.example.data.curriculum.SubjectMeta
import com.example.data.curriculum.ZeroLesson
import com.example.data.curriculum.normalizedSubjectId
import com.example.data.firebase.CloudLessonProgress
import java.util.concurrent.ConcurrentHashMap

/*
 * کمک‌کننده‌های فقط-نمایشی روی دادهٔ موجود. هیچ دادهٔ درسی اینجا ساخته یا تغییر داده نمی‌شود؛
 * فقط درس‌های موجود در دسته‌بندی‌های شفاف، فصل‌بندی‌شده و قابل انتخاب فهرست‌بندی می‌شوند.
 */

/** دسته‌بندی‌های اصلی فهرست دروس رسمی کنکور انسانی ۱۴۰۶، امتحان نهایی و فرهنگیان (فقط دهم تا دوازدهم). */
enum class SubjectGroup(val title: String, val shortLabel: String) {
    SPECIALIZED("دروس تخصصی", "دروس تخصصی"),
    GENERAL("دروس عمومی", "دروس عمومی"),
    FINAL_EXAM("دروس نهایی", "دروس نهایی"),
    FARHANGIAN("منابع فرهنگیان", "فرهنگیان"),
    // main ۱۴۰۵/۰۹/۱۰: درس‌های پایه (دبستان تا نهم) دوباره در مسیر اصلی‌اند، زیر گروه خودشان
    FOUNDATION("دروس پایه (دبستان تا نهم)", "پایه و پیش‌نیاز")
}

/** دروس تخصصی کنکور انسانی (مرتب‌شده بر اساس ضریب رسمی کنکور انسانی ۱۴۰۶). */
private val specializedIds = listOf(
    "fonoon", "math", "arabic", "philosophy", "sociology",
    "history", "geography", "psychology", "economics"
)

/** دروس عمومی مشترک کنکور و امتحان نهایی. */
private val generalIds = listOf(
    "farsi", "dini", "english"
)

/** دروس ویژهٔ امتحانات نهایی پایه دوازدهم (سوابق تحصیلی ۶۰٪). */
private val finalExamOnlyIds = listOf(
    "social_identity", "general_humanities"
)

/** تمام دروسی که در امتحانات نهایی پایه‌های یازدهم و دوازدهم حضور دارند. */
private val allFinalExamIds = setOf(
    "farsi", "dini", "english",
    "fonoon", "math", "arabic", "philosophy", "sociology", "history", "geography", "psychology",
    "social_identity", "general_humanities"
)

/** منابع اختصاصی دانشگاه فرهنگیان. */
private val farhangianIds = listOf(
    "farhangian"
)

/** دروس پایه و پیش‌نیاز (اول ابتدایی تا نهم). */
private val foundationIds = listOf(
    "social_studies", "hedyeh", "payam", "quran", "science", "tafakkor"
)

fun subjectGroupOf(subjectId: String): SubjectGroup = when (subjectId) {
    in specializedIds -> SubjectGroup.SPECIALIZED
    in generalIds -> SubjectGroup.GENERAL
    in finalExamOnlyIds -> SubjectGroup.FINAL_EXAM
    in farhangianIds -> SubjectGroup.FARHANGIAN
    in foundationIds -> SubjectGroup.FOUNDATION
    else -> SubjectGroup.FINAL_EXAM
}

/** آیا این درس جزو دروس دارای امتحان نهایی رسمی است؟ */
fun isFinalExamSubject(subjectId: String): Boolean = subjectId in allFinalExamIds

private fun groupOrder(subjectId: String): Int {
    val s = specializedIds.indexOf(subjectId)
    if (s >= 0) return s
    val g = generalIds.indexOf(subjectId)
    if (g >= 0) return g
    val fe = finalExamOnlyIds.indexOf(subjectId)
    if (fe >= 0) return fe
    val f = farhangianIds.indexOf(subjectId)
    if (f >= 0) return f
    val fd = foundationIds.indexOf(subjectId)
    if (fd >= 0) return fd
    return 100
}

/** ترتیب آموزشی واحد: پایه ← فصل ← بخش ← نوع محتوا ← ترتیب اصلی. */
val lessonTeachingOrder: Comparator<ZeroLesson> =
    compareBy<ZeroLesson>(
        { it.grade.number },
        { it.chapterNumber },
        { it.sectionNumber },
        { it.sectionType.ordinal },
        { it.orderIndex }
    )

/** perf: نمونه‌ها پس از ساخت هرگز تغییر نمی‌کنند؛ Compose می‌تواند ترکیب را رد کند. */
@androidx.compose.runtime.Immutable
data class SubjectSummary(
    val meta: SubjectMeta,
    val group: SubjectGroup,
    val lessons: List<ZeroLesson>,
    val chapters: List<ChapterGroup>,
    val done: Int
) {
    val total: Int get() = lessons.size
    val chapterCount: Int get() = chapters.size
    val fraction: Float get() = if (total == 0) 0f else done.toFloat() / total
}

private val cachedChaptersBySubjectId = ConcurrentHashMap<String, List<ChapterGroup>>()

fun buildSubjectSummaries(
    subjects: List<SubjectMeta>,
    allLessons: List<ZeroLesson>,
    progress: Map<String, CloudLessonProgress>
): List<SubjectSummary> {
    if (allLessons.isEmpty()) return emptyList()
    val useGlobalIndex = FlashcardAndQuizBank.isGlobalCatalog(allLessons)
    val bySubject = if (useGlobalIndex) null else allLessons.groupBy { it.normalizedSubjectId() }
    return subjects.mapNotNull { meta ->
        val lessons = if (useGlobalIndex) {
            FlashcardAndQuizBank.lessonsBySubjectSorted[meta.id].orEmpty()
        } else {
            bySubject?.get(meta.id).orEmpty().sortedWith(lessonTeachingOrder)
        }
        if (lessons.isEmpty()) return@mapNotNull null
        val chapters = if (useGlobalIndex) {
            cachedChaptersBySubjectId.getOrPut(meta.id) {
                buildChapters(lessons, alreadySorted = true)
            }
        } else {
            buildChapters(lessons, alreadySorted = true)
        }
        var doneCount = 0
        if (progress.isNotEmpty()) {
            for (i in lessons.indices) {
                if (progress[lessons[i].id]?.isCompleted == true) doneCount++
            }
        }
        SubjectSummary(
            meta = meta,
            group = subjectGroupOf(meta.id),
            lessons = lessons,
            chapters = chapters,
            done = doneCount
        )
    }.sortedWith(compareBy({ it.group.ordinal }, { groupOrder(it.meta.id) }))
}

/** perf: نمونه‌ها پس از ساخت هرگز تغییر نمی‌کنند؛ Compose می‌تواند ترکیب را رد کند. */
@androidx.compose.runtime.Immutable
data class ChapterGroup(
    val key: String,
    val title: String,
    val caption: String,
    val grade: Grade,
    val lessons: List<ZeroLesson>
)

fun gradeCaption(grade: Grade): String =
    if (grade == Grade.SUB_ZERO) "پیش‌نیاز" else "پایهٔ ${grade.label}"

private fun cleanChapterDisplayTitle(raw: String): String {
    var s = raw.trim()
    // حذف ایموجی‌ها و کاراکترهای تزئینی ابتدای عنوان فصل
    while (s.isNotEmpty()) {
        val cp = s.codePointAt(0)
        val charCount = Character.charCount(cp)
        val isEmojiOrSymbol = cp in 0x1F300..0x1FAFF ||
            cp in 0x2600..0x27BF ||
            cp == 0xFE0F ||
            cp == 0x200D ||
            Character.isWhitespace(cp)
        if (isEmojiOrSymbol) {
            s = s.substring(charCount)
        } else {
            break
        }
    }
    // حذف پرانتزهای توضیحات و سال چاپ مثل (چاپ ۱۴۰۵ ...) یا (از زیرِ صفر ...)
    while (true) {
        val openIdx = s.indexOf('(')
        val closeIdx = s.indexOf(')')
        if (openIdx >= 0 && closeIdx > openIdx) {
            val content = s.substring(openIdx + 1, closeIdx)
            val plainContent = content.replace("\u0650", "").replace("\u064E", "")
            if (
                plainContent.contains("چاپ") ||
                plainContent.contains("کنکور") ||
                plainContent.contains("زیر صفر") ||
                plainContent.contains("خودمونی") ||
                plainContent.contains("منفی صفر") ||
                plainContent.contains("ویژه") ||
                plainContent.contains("140") ||
                plainContent.contains("۱۴۰")
            ) {
                s = (s.substring(0, openIdx) + s.substring(closeIdx + 1)).trim()
                continue
            }
        }
        break
    }
    // اگر عنوان شامل پیشوند تکراری پایه/کتاب است
    for (sep in listOf(" — ", " – ", " - ")) {
        val idx = s.indexOf(sep)
        if (idx in 1..60) {
            val prefix = s.substring(0, idx)
            val rest = s.substring(idx + sep.length).trim()
            if (
                prefix.contains("پایه") ||
                prefix.contains("کلاس") ||
                prefix.contains("ابتدایی") ||
                prefix.contains("پیش‌نیاز") ||
                prefix.contains("مبانی") ||
                prefix.contains("کتاب") ||
                prefix.contains("زیر صفر") ||
                prefix.contains("زیرِ صفر")
            ) {
                s = rest
                break
            }
        }
    }
    if (s.length > 68) {
        val dashIdx = s.indexOf(" — ")
        if (dashIdx > 12) {
            s = s.substring(0, dashIdx).trim()
        } else {
            val spaceIdx = s.lastIndexOf(' ', 66)
            if (spaceIdx > 20) {
                s = s.substring(0, spaceIdx).trim()
            }
        }
    }
    return s.ifBlank { raw.trim() }
}

/** فصل‌های یک درس به ترتیب آموزشی، همراه با تفکیک پایه‌ها و بخش‌های بزرگ برای فهرست‌بندی خوانا. */
fun buildChapters(subjectLessons: List<ZeroLesson>, alreadySorted: Boolean = false): List<ChapterGroup> {
    if (subjectLessons.isEmpty()) return emptyList()
    val ordered = if (alreadySorted) subjectLessons else subjectLessons.sortedWith(lessonTeachingOrder)
    val groups = LinkedHashMap<String, MutableList<ZeroLesson>>()
    // درس‌های «جامع»/چنددرسی یک کتاب، کنار هم و بالای کتاب به‌عنوان «مرور جامع» می‌آیند
    // (فقط وقتی کتاب درس‌های تک‌فصلی هم دارد؛ ترتیب و متن درس‌ها دست نمی‌خورد).
    // per book (grade), so subject-level and book-level calls produce the same chapter keys
    val overviewGrades = ordered.groupBy { it.grade }
        .filterValues { ls -> ls.count { isOverviewLesson(it) } in 1 until ls.size }.keys
    for (i in ordered.indices) {
        val l = ordered[i]
        val key = if (l.grade in overviewGrades && isOverviewLesson(l)) "${l.grade.name}|$OVERVIEW_KEY" else "${l.grade.name}|${l.chapterNumber}|${l.chapterTitle}"
        groups.getOrPut(key) { ArrayList() }.add(l)
    }
    return groups.map { (key, lessons) ->
        val first = lessons.first()
        val rawTitle = when {
            first.chapterTitle.isNotBlank() -> first.chapterTitle
            first.chapterNumber > 0 -> "فصل ${faDigits(first.chapterNumber)}"
            first.bookTitle.isNotBlank() -> first.bookTitle
            else -> "درس‌های ${gradeCaption(first.grade)}"
        }
        val isOverview = key.endsWith("|$OVERVIEW_KEY")
        val title = if (isOverview) {
            "مرور جامع و جمع‌بندی کتاب"
        } else if (first.chapterNumber == 20 && groups.size > 1) {
            "تمرین‌ها و خودارزیابی (${gradeCaption(first.grade)})"
        } else {
            cleanChapterDisplayTitle(rawTitle)
        }
        val caption = buildString {
            append(gradeCaption(first.grade))
            append(" — ${faDigits(lessons.size)} درس")
        }
        ChapterGroup(
            key = key,
            title = title,
            caption = caption,
            grade = first.grade,
            lessons = lessons
        )
    }.sortedWith(compareBy({ it.grade.number }, { if (it.key.endsWith("|$OVERVIEW_KEY")) -1 else it.lessons.firstOrNull()?.chapterNumber ?: 0 }))
}

private const val OVERVIEW_KEY = "overview"
private val OVERVIEW_RANGE = Regex("(?:درس|فصل)(?:‌ها| ها)?\\s*([0-9۰-۹]+)\\s*تا\\s*([0-9۰-۹]+)")
private val OVERVIEW_WORDS = Regex("جامع(?!ه)|کل کتاب|صفحه\\s*[0۰]\\s*تا")

private fun faToInt(s: String): Int = s.map { c -> if (c in '۰'..'۹') ('0' + (c - '۰')) else c }.joinToString("").toIntOrNull() ?: 0

/** درسی که چند درس یا کل یک کتاب را یک‌جا پوشش می‌دهد (جامع / صفحه ۰ تا آخر / درس ۱ تا ۶ …). */
private val OVERVIEW_IDS = setOf("persian_internet_konkoor_gems")

fun isOverviewLesson(l: ZeroLesson): Boolean {
    if (l.id in OVERVIEW_IDS) return true
    val t = l.title
    if (OVERVIEW_WORDS.containsMatchIn(t)) return true
    val m = OVERVIEW_RANGE.find(t) ?: return false
    return faToInt(m.groupValues[2]) - faToInt(m.groupValues[1]) >= 3
}

/** یک قدم از مسیر «صفر تا صد» همراه با درس‌هایی که واقعاً در برنامه هست. */
/** perf: نمونه‌ها پس از ساخت هرگز تغییر نمی‌کنند؛ Compose می‌تواند ترکیب را رد کند. */
@androidx.compose.runtime.Immutable
data class PathStepView(
    val step: LearningPathStep,
    val stageLabel: String,
    val lessons: List<ZeroLesson>
)

/** perf: نمونه‌ها پس از ساخت هرگز تغییر نمی‌کنند؛ Compose می‌تواند ترکیب را رد کند. */
@androidx.compose.runtime.Immutable
data class PathState(
    val steps: List<PathStepView>,
    val nextLesson: ZeroLesson?,
    val nextStep: PathStepView?,
    val doneLessons: Int,
    val totalLessons: Int
) {
    val fraction: Float get() = if (totalLessons == 0) 0f else doneLessons.toFloat() / totalLessons
}

private val cachedPathViewsByStage = ConcurrentHashMap<PathStage, List<PathStepView>>()

private fun resolvePathViews(
    start: PathStage,
    lessonById: Map<String, ZeroLesson>,
    isGlobalCatalog: Boolean
): List<PathStepView> {
    if (isGlobalCatalog) {
        cachedPathViewsByStage[start]?.let { return it }
    }
    val stages = listOf("دهم تا دوازدهم، کنکور و فرهنگیان" to LearningPath1406.steps)
    val seen = HashSet<String>(512)
    val views = ArrayList<PathStepView>()
    for ((label, steps) in stages) {
        for (step in steps) {
            if (step.status != LearningPathStatus.READY || step.lessonIds.isEmpty()) continue
            val lessons = ArrayList<ZeroLesson>(step.lessonIds.size)
            for (id in step.lessonIds) {
                val l = lessonById[id]
                if (l != null && seen.add(id)) {
                    lessons.add(l)
                }
            }
            if (lessons.isNotEmpty()) {
                views.add(PathStepView(step, label, lessons))
            }
        }
    }
    if (isGlobalCatalog && views.isNotEmpty()) {
        cachedPathViewsByStage[start] = views
    }
    return views
}

/**
 * مسیر کامل از صفر: دبستان ← متوسطه اول ← متوسطه دوم/کنکور (از همان داده‌های مسیر موجود)،
 * از نقطهٔ شروعی که کاربر انتخاب کرده. اگر هیچ درس مسیری وجود نداشت، به ترتیب آموزشی
 * همهٔ درس‌ها برمی‌گردد تا کارت «درس بعدی» هرگز خالی نماند.
 */
fun buildPathState(
    start: PathStage,
    allLessons: List<ZeroLesson>,
    lessonById: Map<String, ZeroLesson>,
    progress: Map<String, CloudLessonProgress>
): PathState {
    if (allLessons.isEmpty()) {
        return PathState(emptyList(), null, null, 0, 0)
    }
    val isGlobalCatalog = FlashcardAndQuizBank.isGlobalCatalog(allLessons)
    val views = resolvePathViews(start, lessonById, isGlobalCatalog)
    if (views.isEmpty()) {
        val ordered = if (isGlobalCatalog) allLessons else allLessons.sortedWith(lessonTeachingOrder)
        val next = ordered.firstOrNull { progress[it.id]?.isCompleted != true }
        val doneCount = if (progress.isEmpty()) 0 else ordered.count { progress[it.id]?.isCompleted == true }
        return PathState(emptyList(), next, null, doneCount, ordered.size)
    }
    var nextLesson: ZeroLesson? = null
    var nextStep: PathStepView? = null
    var done = 0
    var total = 0
    for (i in views.indices) {
        val v = views[i]
        val stepLessons = v.lessons
        for (j in stepLessons.indices) {
            val l = stepLessons[j]
            total++
            if (progress[l.id]?.isCompleted == true) {
                done++
            } else if (nextLesson == null) {
                nextLesson = l
                nextStep = v
            }
        }
    }
    return PathState(views, nextLesson, nextStep, done, total)
}

/** ترتیب درس‌های یک درس (برای قبلی/بعدی داخل صفحهٔ درس). */
fun orderedSiblings(lesson: ZeroLesson, allLessons: List<ZeroLesson>): List<ZeroLesson> {
    return subjectLessonsInOrder(lesson.normalizedSubjectId(), allLessons)
}

fun faDigits(n: Int): String = faDigits(n.toString())

fun faDigits(s: String): String = com.example.ui.components.BidiFormatter.applyPreferredDigits(s)
