package com.example.data.catalog

import com.example.data.curriculum.*

/**
 * «کتابخانهٔ تکمیلی»: درس‌هایی که نوشته شده‌اند ولی در فهرست اصلی دروس کنکور/نهایی نیستند
 * (نگارش، فرهنگ و هنر، کار و فناوری، رسانه و محیط زیست و خانواده، آمادگی دفاعی، روش مطالعه)
 * و فایل‌هایی که هیچ‌وقت در allLessons ثبت نشده بودند (نسخه‌های قدیمی/جامع). متن هیچ درسی تغییر نمی‌کند؛
 * فقط از مسیر «دروس ← منابع درسی ← کتابخانهٔ تکمیلی» قابل دسترس می‌شوند.
 */
object SupplementaryLibrary {

    data class Shelf(val id: String, val title: String, val subtitle: String, val lessons: List<ZeroLesson>)

    /** فایل‌هایی که پیش از این هیچ‌جا ثبت نشده بودند. */
    internal val unwiredSources: List<ZeroLesson> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        buildList {
            addAll(NegareshCompletion1406.lessons)
            addAll(Negaresh3Completion1406.lessons)
            addAll(Negaresh12Part1Completion1406.lessons)
            addAll(Negaresh12Part2Completion1406.lessons)
            addAll(NegareshBaseSkillsPart1Completion1406.lessons)
            addAll(NegareshBaseSkillsPart2Completion1406.lessons)
            addAll(NegareshPracticeCompletion1406.lessons)
            addAll(GapResanehPart1Completion1406.lessons)
            addAll(GapResanehPart2Completion1406.lessons)
            addAll(GapResanehPart3Completion1406.lessons)
            addAll(GapKarafariniPart1Completion1406.lessons)
            addAll(GapKarafariniPart2Completion1406.lessons)
            addAll(GapKarafariniPart3Completion1406.lessons)
            addAll(GapKarafariniPart4Completion1406.lessons)
            addAll(GapFamilyGirlsCompletion1406.lessons)
            addAll(GapFamilyBoysPart1Completion1406.lessons)
            addAll(GapFamilyBoysPart2Completion1406.lessons)
            addAll(GapFamilyBoysPart3Completion1406.lessons)
            addAll(Grade10DefaFull1406.lessons)
            addAll(StudyMethodsCompletion1406.lessons)
            addAll(StudyMethodsPlanningCompletion1406.lessons)
            addAll(SocialStudyTipsCompletion1406.lessons)
            addAll(SiteFreeResourcesCompletion1406.lessons)
            addAll(SiteGozinehMethodsCompletion1406.lessons)
            addAll(SiteKanoonMethodsCompletion1406.lessons)
            addAll(SiteKanoonPathCompletion1406.lessons)
            addAll(SiteTopperExperienceCompletion1406.lessons)
            addAll(Dini3Completion1406.lessons)
            addAll(EconomicsCompletion1406.lessons)
        }
    }

    private val shelfMeta = linkedMapOf(
        "negaresh" to ("نگارش" to "نگارش پایه‌ها و نگارش ۱، ۲ و ۳ — قالب‌ها، انشا و تمرین"),
        "media_environment" to ("رسانه، محیط زیست، خانواده و کارآفرینی" to "تفکر و سواد رسانه‌ای، انسان و محیط زیست، مدیریت خانواده، کارگاه کارآفرینی"),
        "honar" to ("فرهنگ و هنر" to "دروس هنر ابتدایی و متوسطهٔ اول"),
        "karfan" to ("کار و فناوری" to "دروس کار و فناوری متوسطهٔ اول"),
        "defa" to ("آمادگی دفاعی" to "آمادگی دفاعی پایهٔ دهم"),
        "study_methods" to ("روش مطالعه و تجربهٔ رتبه‌ها" to "روش‌های مطالعه، برنامه‌ریزی و تجربهٔ برترها"),
        LEGACY to ("نسخه‌های قبلی و درس‌نامه‌های جامع" to "نسخه‌های چاپ قبلی و درس‌نامه‌های تکمیلی دروس رسمی (برای مرور)")
    )

    const val LEGACY = "legacy"

    val shelves: List<Shelf> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        val mainIds = FlashcardAndQuizBank.allLessons.mapTo(HashSet()) { it.id }
        val allowed = SubjectCatalog.allowedCatalogSubjectIds
        val seen = HashSet<String>()
        val byShelf = LinkedHashMap<String, MutableList<ZeroLesson>>()
        (FlashcardAndQuizBank.rawWiredLessons.asSequence().filter { it.normalizedSubjectId() !in allowed } + unwiredSources.asSequence())
            .forEach { l ->
                if (l.id in mainIds || !seen.add(l.id)) return@forEach
                val sid = l.normalizedSubjectId()
                val shelf = if (sid in allowed || sid !in shelfMeta) {
                    if (sid in allowed) LEGACY else if (sid.isBlank()) LEGACY else sid
                } else sid
                byShelf.getOrPut(shelf) { ArrayList() }.add(l)
            }
        val ordered = shelfMeta.keys.filter { byShelf.containsKey(it) } + byShelf.keys.filter { it !in shelfMeta }
        ordered.map { id ->
            val (t, st) = shelfMeta[id] ?: (id to "")
            Shelf(id, t, st, byShelf.getValue(id).map { l -> runCatching { l.copy(grade = l.hierarchyGrade()) }.getOrDefault(l) }
                .sortedWith(compareBy({ it.grade.number }, { it.chapterNumber }, { it.orderIndex })))
        }
    }

    val lessonsById: Map<String, ZeroLesson> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        shelves.flatMap { it.lessons }.associateBy { it.id }
    }

    fun shelfOf(lessonId: String): Shelf? = shelves.firstOrNull { s -> s.lessons.any { it.id == lessonId } }

    val totalCount: Int get() = shelves.sumOf { it.lessons.size }
}
