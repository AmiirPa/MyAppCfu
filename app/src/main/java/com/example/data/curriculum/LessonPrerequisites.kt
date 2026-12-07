package com.example.data.curriculum

import com.example.data.firebase.CloudLessonProgress
import java.util.concurrent.ConcurrentHashMap

/**
 * «پایه‌های لازم» (v7): درس‌های کتاب‌های **پایهٔ دهم** که بنای درس‌های یازدهم و دوازدهم‌اند.
 *
 * - فقط از درس‌های دهم ساخته می‌شود (دبستان و متوسطهٔ اول در v7 حذف شده‌اند).
 * - هر درس دهم «کلیدی» است اگر دست‌کم یک درس یازدهم/دوازدهم صریحاً به آن نیاز داشته باشد
 *   (PrerequisiteGraphResolver.explicitPrerequisiteIdsFor یا پیوند پیش‌نیاز همان درس).
 * - پیشرفت از همان lessonProgressMap خوانده می‌شود؛ چیزی جدا ذخیره نمی‌شود.
 *
 * کارگرهای محتوا: کافی است پیش‌نیاز درس یازدهم/دوازدهم را در PrerequisiteGraphResolver ثبت کنند؛
 * درس دهمِ مقصد خودبه‌خود «کلیدی» می‌شود و در صفحهٔ «پایه‌های لازم» و پیشنهاد امروز می‌آید.
 */
data class FoundationLesson(
    val lesson: ZeroLesson,
    /** درس‌های یازدهم/دوازدهمی که به این درس دهم نیاز دارند. */
    val neededBy: List<ZeroLesson>
) {
    val isKey: Boolean get() = neededBy.isNotEmpty()
}

data class FoundationSubject(
    val subjectId: String,
    val items: List<FoundationLesson>
) {
    fun doneCount(progress: Map<String, CloudLessonProgress>): Int =
        items.count { progress[it.lesson.id]?.isCompleted == true }
}

data class FoundationProgress(val done: Int, val total: Int, val keyDone: Int, val keyTotal: Int) {
    val fraction: Float get() = if (total == 0) 0f else done.toFloat() / total
    val keyFraction: Float get() = if (keyTotal == 0) 1f else keyDone.toFloat() / keyTotal
}

object LessonPrerequisites {

    /** ترتیب درس‌ها در صفحهٔ «پایه‌های لازم» (درس‌های پرضریب و زنجیره‌دار اول). */
    val SUBJECT_ORDER: List<String> = listOf(
        "arabic", "math", "fonoon", "philosophy", "economics",
        "sociology", "history", "geography", "farsi", "dini", "english"
    )

    private val cache = ConcurrentHashMap<Int, List<FoundationSubject>>()

    private fun isTenthLesson(l: ZeroLesson): Boolean =
        l.grade == Grade.G10 && l.sectionType == SectionType.LESSON

    /** پایه‌های لازم همهٔ درس‌ها (برای فهرست سراسری کش می‌شود). */
    fun build(allLessons: List<ZeroLesson>): List<FoundationSubject> {
        val key = System.identityHashCode(allLessons) * 31 + allLessons.size
        cache[key]?.let { return it }
        val bySubject = allLessons.groupBy { it.normalizedSubjectId() }
        val result = SUBJECT_ORDER.mapNotNull { sid ->
            val lessons = bySubject[sid].orEmpty()
            val tenth = lessons.filter(::isTenthLesson)
            if (tenth.isEmpty()) return@mapNotNull null
            val tenthIds = tenth.mapTo(HashSet()) { it.id }
            val neededBy = HashMap<String, MutableList<ZeroLesson>>()
            for (later in lessons) {
                if (later.grade != Grade.G11 && later.grade != Grade.G12) continue
                for (pid in PrerequisiteGraphResolver.explicitPrerequisiteIdsFor(later.id)) {
                    if (pid in tenthIds) neededBy.getOrPut(pid) { mutableListOf() }.add(later)
                }
            }
            FoundationSubject(sid, tenth.map { FoundationLesson(it, neededBy[it.id].orEmpty()) })
        }
        if (cache.size > 4) cache.clear()
        cache[key] = result
        return result
    }

    /** پیش‌نیازهای پایهٔ دهمِ یک درس یازدهم/دوازدهم (برای نشان «پایه‌های لازم» در صفحهٔ درس). */
    fun tenthGradeFoundationsFor(lesson: ZeroLesson, allLessons: List<ZeroLesson>): List<ZeroLesson> {
        if (lesson.grade != Grade.G11 && lesson.grade != Grade.G12) return emptyList()
        val byId = if (FlashcardAndQuizBank.isGlobalCatalog(allLessons)) FlashcardAndQuizBank.lessonsById
        else allLessons.associateBy { it.id }
        val ids = LinkedHashSet<String>()
        ids += PrerequisiteGraphResolver.explicitPrerequisiteIdsFor(lesson.id)
        runCatching { lesson.getPrerequisiteLinks(allLessons) }.getOrDefault(emptyList())
            .forEach { ids += it.prerequisiteLessonId }
        return ids.mapNotNull { byId[it] }.filter(::isTenthLesson)
    }

    fun progress(subjects: List<FoundationSubject>, progress: Map<String, CloudLessonProgress>): FoundationProgress {
        var done = 0; var total = 0; var keyDone = 0; var keyTotal = 0
        for (s in subjects) for (item in s.items) {
            val ok = progress[item.lesson.id]?.isCompleted == true
            total++; if (ok) done++
            if (item.isKey) { keyTotal++; if (ok) keyDone++ }
        }
        return FoundationProgress(done, total, keyDone, keyTotal)
    }

    /**
     * پایهٔ بعدی برای خواندن: اول درس دهمِ «کلیدی» ناخوانده در [preferredSubjects] (درس‌های ضعیف)،
     * بعد هر درس کلیدی ناخوانده، و در نهایت اولین درس دهم ناخوانده.
     */
    fun nextFoundation(
        subjects: List<FoundationSubject>,
        progress: Map<String, CloudLessonProgress>,
        preferredSubjects: List<String> = emptyList()
    ): FoundationLesson? {
        fun open(item: FoundationLesson) = progress[item.lesson.id]?.isCompleted != true
        for (sid in preferredSubjects) {
            subjects.firstOrNull { it.subjectId == sid }?.items?.firstOrNull { it.isKey && open(it) }?.let { return it }
        }
        subjects.asSequence().flatMap { it.items.asSequence() }.firstOrNull { it.isKey && open(it) }?.let { return it }
        return subjects.asSequence().flatMap { it.items.asSequence() }.firstOrNull { open(it) }
    }
}
