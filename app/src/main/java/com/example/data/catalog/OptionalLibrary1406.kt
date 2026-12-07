package com.example.data.catalog

import com.example.data.LessonIdAliases
import com.example.data.curriculum.*

/**
 * «کتابخانهٔ اختیاری» v7 — همهٔ درس‌هایی که نوشته شده‌اند ولی جزو مسیر کتاب ۱۰ تا ۱۲ انسانی، کنکور ۱۴۰۶،
 * نهایی و فرهنگیان نیستند، کامل و بدون تغییر متن بازگردانده شده‌اند:
 *  - همهٔ درس‌های هرس‌شده در 09970ec/6d03124 (دبستان، متوسطهٔ اول، پایه‌ها و مسیر صفر، نگارش، دفاعی،
 *    رسانه/محیط زیست/خانواده، هنر، کار و فناوری، روش مطالعه، هویت اجتماعی، قرآن و هدیه‌ها و پیام‌ها، علوم، تفکر و…)؛
 *  - کتابخانهٔ تکمیلی قبلی ([SupplementaryLibrary])؛
 *  - درس‌های تکراری/قدیمی که بخش‌های محتوا با *BookIndex1406 کنار گذاشتند (RETIRED/aliases)؛
 *  - نسخه‌های قدیمی درس‌هایی که با همان شناسه بازنویسی شدند (فایل‌های حذف‌شدهٔ c784979، f5a6358، 038564b و [LegacyReplacedLessons1406]).
 *
 * قاعده‌ها:
 *  - هر درس نشان [BADGE] را دارد و فقط از مسیر «دروس ← کتابخانهٔ اختیاری» باز می‌شود.
 *  - در [FlashcardAndQuizBank.allLessons] نیستند؛ پس در مسیر کتاب، پیشنهادهای «امروز» و درصد پیشرفت شمرده نمی‌شوند.
 *  - شناسه‌ای که با درس زندهٔ v7 یا کلید [LessonIdAliases] برخورد کند پیشوند `opt-` می‌گیرد؛ پس نگاشت پیشرفت قدیمی به درس کتاب‌محور
 *    (LessonIdAliases.remapProgress) دست نمی‌خورد و درس اختیاری پیشرفت جدای خودش را دارد.
 */
object OptionalLibrary1406 {

    const val BADGE = "اختیاری — خواندنش برای کنکور/نهایی ضروری نیست"
    const val TITLE = "کتابخانهٔ اختیاری"
    const val ID_PREFIX = "opt-"

    data class Section(val id: String, val title: String, val subtitle: String, val lessons: List<ZeroLesson>)

    /**
     * درسی که در 09970ec هرس شده و نباید به مسیر اصلی برگردد (برای فیلتر allLessons).
     * اگر یک بخش محتوای v7 بعداً همین شناسه را برای درس کتاب‌محورش برداشته باشد، درس v7 برنده است.
     */
    fun isPrunedFromCore(id: String): Boolean = false
    // ۱۴۰۵/۰۹/۱۰: به درخواست کاربر همهٔ درس‌ها (دبستان، متوسطهٔ اول، نگارش، هنر، دفاعی، رسانه، روش مطالعه و…) در مسیر اصلی و
    // زیر درس خودشان دیده می‌شوند؛ کتابخانهٔ اختیاری فقط نسخه‌های قبلیِ درس‌های بازنویسی‌شده را نگه می‌دارد.
    @Suppress("unused")
    private fun wasPrunedIn09970ec(id: String): Boolean =
        id in OptionalLibraryIds1406.PRUNED_09970EC && !ownedByV7Book(id)

    private fun ownedByV7Book(id: String): Boolean =
        PhiloMathBookIndex1406.owns(id) || SocialBookIndex1406.owns(id) || DiniEnglishBookIndex1406.owns(id) ||
            ArabicBookIndex1406.owns(id) || FarhangianBookIndex1406.owns(id)

    /** فایل‌هایی که در شاخه‌های محتوای v7 حذف و با درس کتاب‌محور هم‌شناسه جایگزین شدند (نسخهٔ قبلی). */
    private val replacedLegacySources: List<ZeroLesson> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        LegacyDeletedFileLessons1406.lessons + LegacyReplacedLessons1406.lessons
    }

    private const val LEGACY = "legacy"
    private const val ELEMENTARY = "elementary"
    private const val MIDDLE = "middle"
    private const val FOUNDATIONS = "foundations"

    private val sectionMeta: LinkedHashMap<String, Pair<String, String>> = linkedMapOf(
        ELEMENTARY to ("دبستان (پایهٔ اول تا ششم)" to "فارسی، ریاضی و دیگر درس‌های دبستان"),
        MIDDLE to ("متوسطهٔ اول (هفتم تا نهم)" to "فارسی، ریاضی، عربی، انگلیسی و دیگر درس‌های هفتم تا نهم"),
        FOUNDATIONS to ("پایه‌ها و مسیر «از صفر»" to "درس‌نامه‌های پیش‌نیاز و مسیر صفر تا دهم"),
        "social_studies" to ("مطالعات اجتماعی (سوم تا نهم)" to "تاریخ، جغرافیا و زندگی اجتماعی پایه‌های سوم تا نهم"),
        "hedyeh" to ("هدیه‌های آسمان (دوم تا ششم)" to "مفاهیم دینی دبستان"),
        "payam" to ("پیام‌های آسمان (هفتم تا نهم)" to "مفاهیم دینی متوسطهٔ اول"),
        "quran" to ("آموزش قرآن (اول تا نهم)" to "روان‌خوانی، تجوید و قرآن هفتم تا نهم"),
        "science" to ("علوم تجربی (اول تا نهم)" to "علوم دبستان و متوسطهٔ اول"),
        "tafakkor" to ("تفکر و پژوهش / سبک زندگی" to "تفکر و پژوهش ششم و تفکر و سبک زندگی متوسطهٔ اول"),
        "negaresh" to ("نگارش" to "نگارش پایه‌ها و نگارش ۱، ۲ و ۳ — قالب‌ها، انشا و تمرین"),
        "defa" to ("آمادگی دفاعی" to "آمادگی دفاعی پایهٔ دهم"),
        "media_environment" to ("رسانه، محیط زیست، خانواده و کارآفرینی" to "تفکر و سواد رسانه‌ای، انسان و محیط زیست، مدیریت خانواده، کارگاه کارآفرینی"),
        "social_identity" to ("هویت اجتماعی دوازدهم" to "نهایی رشته‌های ریاضی و تجربی؛ رشتهٔ انسانی به‌جایش جامعه‌شناسی ۳ را امتحان می‌دهد"),
        "honar" to ("فرهنگ و هنر" to "درس‌های هنر دبستان و متوسطهٔ اول"),
        "karfan" to ("کار و فناوری" to "درس‌های کار و فناوری متوسطهٔ اول"),
        "study_methods" to ("روش مطالعه و تجربهٔ رتبه‌ها" to "روش‌های مطالعه، برنامه‌ریزی و تجربهٔ برترها"),
        LEGACY to ("نسخه‌های قبلی و درس‌نامه‌های تکراری" to "نسخه‌های پیشین درس‌های رسمی که درس کتاب‌محور v7 جایشان را گرفته (برای مرور)")
    )

    private class Cand(val lesson: ZeroLesson, val legacy: Boolean)

    private class Built(val lessons: List<ZeroLesson>, val byId: Map<String, ZeroLesson>, val sections: List<Section>, val sourceIdOf: Map<String, String>)

    private val builtLazy: Lazy<Built> = lazy(LazyThreadSafetyMode.SYNCHRONIZED) { build() }
    private val built: Built get() = builtLazy.value

    /** fast-startup: آیا کتابخانه ساخته شده؟ (ساختش همهٔ منبع‌ها را می‌خواهد؛ فقط در پس‌زمینه.) */
    val isBuilt: Boolean get() = builtLazy.isInitialized()

    /** درس اختیاری با شناسه، فقط اگر کتابخانه از قبل ساخته شده؛ هرگز نمی‌سازد (امن روی ترد اصلی). */
    fun byIdIfReady(lessonId: String): ZeroLesson? = if (builtLazy.isInitialized()) built.byId[lessonId] else null

    /** همهٔ درس‌های کتابخانهٔ اختیاری (با شناسهٔ نهایی و نشان «اختیاری»). */
    val lessons: List<ZeroLesson> get() = built.lessons
    val byId: Map<String, ZeroLesson> get() = built.byId
    val sections: List<Section> get() = built.sections
    val totalCount: Int get() = built.lessons.size

    /**
     * fast-startup: هرگز نمی‌سازد. پیش از ساخته شدن کتابخانه (در پس‌زمینه، پس از فهرست اصلی) false است؛
     * پیش‌تر این تابع در getter وضعیت UI (completedLessonsCount) روی ترد اصلی کل کتابخانه و همهٔ منبع‌ها را می‌ساخت.
     */
    fun isOptional(lessonId: String): Boolean =
        builtLazy.isInitialized() && built.byId.containsKey(lessonId)

    /** شناسهٔ اصلی (پیش از پیشوند opt-) برای ردیابی منبع. */
    fun sourceIdOf(lessonId: String): String? = built.sourceIdOf[lessonId]

    fun sectionOf(lessonId: String): Section? = built.sections.firstOrNull { s -> s.lessons.any { it.id == lessonId } }

    /** درس‌های همان بخش به ترتیب (برای «درس بعدی» در خوانندهٔ درس). */
    fun siblingsOf(lessonId: String): List<ZeroLesson> = sectionOf(lessonId)?.lessons.orEmpty()

    private fun build(): Built {
        val core = FlashcardAndQuizBank.allLessons
        val coreIds = core.mapTo(HashSet(core.size * 2)) { it.id }
        val aliasKeys = LessonIdAliases.all.keys
        val raw = FlashcardAndQuizBank.rawWiredLessons
        val firstRawById = HashMap<String, ZeroLesson>(raw.size * 2)
        for (l in raw) firstRawById.putIfAbsent(l.id, l)

        val cands = ArrayList<Cand>()
        val seenRaw = HashSet<String>()
        // ۱) درس‌های ثبت‌شده‌ای که به مسیر اصلی نرسیده‌اند (هرس‌شده، کنارگذاشته، درس خارج از فهرست) + نسخه‌های تکراری متفاوت
        for (l in raw) {
            if (seenRaw.add(l.id)) {
                if (l.id !in coreIds) cands += Cand(l, legacy = l.id in aliasKeys)
            } else {
                val first = firstRawById[l.id]
                if (first !== l && first != l) cands += Cand(l, legacy = true)
            }
        }
        // ۲) فایل‌هایی که هیچ‌وقت در allLessons ثبت نبوده‌اند (کتابخانهٔ تکمیلی قبلی)
        for (l in SupplementaryLibrary.unwiredSources) {
            if (l.id in coreIds || l.id in seenRaw) continue
            seenRaw += l.id
            cands += Cand(l, legacy = false)
        }
        // ۳) نسخه‌های قبلیِ درس‌هایی که با همان شناسه بازنویسی شدند
        for (l in replacedLegacySources) cands += Cand(l, legacy = true)

        val usedIds = HashSet<String>(coreIds)
        usedIds.addAll(aliasKeys)
        val out = ArrayList<Pair<String, ZeroLesson>>(cands.size)
        val sourceIdOf = HashMap<String, String>(cands.size * 2)
        for (c in cands) {
            val src = c.lesson
            val sid = runCatching { src.normalizedSubjectId() }.getOrDefault(src.subjectId)
            val grade = runCatching { src.hierarchyGrade() }.getOrDefault(src.grade)
            var newId = if (src.id in usedIds) ID_PREFIX + src.id else src.id
            var n = 2
            while (newId in usedIds) { newId = ID_PREFIX + src.id + "-" + n; n++ }
            usedIds += newId
            val section = when {
                c.legacy -> LEGACY
                sid in sectionMeta && sid != LEGACY -> sid
                grade.number in 1..6 -> ELEMENTARY
                grade.number in 7..9 -> MIDDLE
                coreSubjectIds.contains(sid) -> FOUNDATIONS
                else -> LEGACY
            }
            val lesson = src.copy(id = newId, subjectId = sid, grade = grade, levelBadge = BADGE)
            sourceIdOf[newId] = src.id
            out += section to lesson
        }
        val bySection = LinkedHashMap<String, MutableList<ZeroLesson>>()
        for ((sec, l) in out) bySection.getOrPut(sec) { ArrayList() }.add(l)
        val order = sectionMeta.keys.filter { bySection.containsKey(it) } + bySection.keys.filter { it !in sectionMeta }
        val sections = order.map { id ->
            val (t, st) = sectionMeta[id] ?: (SubjectCatalog.getSubjectById(id).title to "")
            val base = compareBy<ZeroLesson>({ it.grade.number }, { it.subjectId }, { it.chapterNumber }, { it.orderIndex }, { it.id })
            // دبستان و متوسطهٔ اول: ترتیب «مسیر گام‌به‌گام» (LearningPathElementary1406 / LearningPathMiddle1406)؛
            // درس‌های بیرون از مسیر پس از درس‌های مسیرِ همان پایه، به ترتیب قبلی.
            val ls = if (id == ELEMENTARY || id == MIDDLE) {
                bySection.getValue(id).sortedWith(
                    compareBy<ZeroLesson>({ it.grade.number }, { pathStepOrder[sourceIdOf[it.id] ?: it.id] ?: Int.MAX_VALUE }).then(base)
                )
            } else bySection.getValue(id).sortedWith(base)
            Section(id, t, st, ls)
        }
        val all = sections.flatMap { it.lessons }
        return Built(all, all.associateBy { it.id }, sections, sourceIdOf)
    }

    /**
     * شناسهٔ درس → جایگاهش در مسیرهای گام‌به‌گام دبستان و متوسطهٔ اول (قدم اول = ۰).
     * فقط هنگام ساخت کتابخانه (پس‌زمینه) خوانده می‌شود؛ در شروع برنامه بارگذاری نمی‌شود.
     */
    private val pathStepOrder: Map<String, Int> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        val out = HashMap<String, Int>()
        var i = 0
        for (step in com.example.data.curriculum.LearningPathElementary1406.steps + com.example.data.curriculum.LearningPathMiddle1406.steps) {
            for (lid in step.lessonIds + step.checkLessonId) if (lid.isNotBlank()) out.putIfAbsent(lid, i++)
        }
        out
    }

    private val coreSubjectIds: Set<String> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        SubjectCatalog.subjects.mapTo(HashSet()) { it.id }
    }
}
