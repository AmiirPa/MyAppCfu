package com.example.ui.calm

import android.content.Context
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.LessonPrerequisiteLink
import com.example.data.curriculum.ZeroLesson
import com.example.data.curriculum.getPrerequisiteLinks
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

/*
 * lesson-perf: «باز کردن درس هنگ می‌کند».
 * پیش‌تر در اولین ترکیبِ خوانندهٔ درس (وسط گذار صفحه، روی ترد UI) این‌ها ساخته/خوانده می‌شدند:
 *  - KonkoorQuestionLessonMap1406.byLesson: همهٔ دفترچه‌های واقعی کنکور (۹ شیء بزرگ) + جدول پیوند سؤال‌ها
 *  - LessonFigureRegistry.byLessonId: همهٔ مجموعه‌های شکل؛ و برای درسِ بی‌شکل، ساخت کامل کتابخانهٔ اختیاری
 *  - PrerequisiteGraphResolver.resolve (۲ تا ۳ بار: «مشکل دارم»، «پایه‌های دهم»، کادر پیش‌نیاز) با پیمایش درس‌های هم‌درس
 *  - خواندن SharedPreferences از دیسک (سهم خواندن برنامه، نکته‌های من، «حفظ شد»)
 *  - ساخت بخش‌ها و پردازش متن (Regex/Bidi/عربی) هر خط بخش اول
 *  - واژه‌نامه دیرتر می‌رسید و همهٔ خط‌ها یک بار دیگر روی ترد UI سبک‌دهی می‌شدند.
 * اکنون همه یک‌جا روی Dispatchers.Default آماده می‌شوند (اسکلت سبک تا آن لحظه) و برای بازگشایی دوباره کش می‌شوند.
 */

/** همهٔ داده‌ای که خوانندهٔ درس پیش از اولین ترکیب لازم دارد. */
internal class LessonReaderPrep(
    val lessonId: String,
    /** فهرست سراسری‌ای که این آماده‌سازی با آن ساخته شد (مقایسه با «همان نمونه»). */
    val source: List<ZeroLesson>,
    val lesson: ZeroLesson,
    val sections: List<LessonSection>,
    val hasPrerequisites: Boolean,
    val readShare: Int,
    val prerequisiteLinks: List<LessonPrerequisiteLink>,
    val prereqs: List<PrereqItem>,
    val chain: List<ZeroLesson>,
    /** null = واژه‌نامه هنوز آماده نبود؛ خواننده همان کار در جریان را منتظر می‌ماند (بی‌محاسبهٔ دوباره). */
    val glossary: Pair<Map<String, GlossaryEntry>, List<String>>?
)

/** پارامترهای سبک متن درس (از ترکیب) تا خط‌های بخش اول همین‌جا در پس‌زمینه سبک‌دهی و کش شوند. */
internal class ReadingWarmParams(
    val persianDigits: Boolean,
    val titles: Map<String, String>?,
    val accent: androidx.compose.ui.graphics.Color,
    val highlightBg: androidx.compose.ui.graphics.Color?,
    val decor: ReadingDecor,
    val palette: com.example.ui.calm.reading.MarkPalette,
    /** v71: the «برای اینکه یادت بماند» setting, so the «معلم ۲۸» block list can be built here with the prep. */
    val showMnemonics: Boolean = true,
)

internal object LessonReaderPrepCache {
    private const val MAX = 12
    private val lru = object : LinkedHashMap<String, LessonReaderPrep>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, LessonReaderPrep>?): Boolean = size > MAX
    }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val glossaryJobs = ConcurrentHashMap<String, Deferred<Pair<Map<String, GlossaryEntry>, List<String>>?>>()

    private val prewarmedIds = ConcurrentHashMap.newKeySet<String>()

    /** حافظهٔ کم (onTrimMemory): آماده‌سازی‌های کش‌شده دوباره ساخته می‌شوند. */
    fun clear() {
        synchronized(lru) { lru.clear() }
        glossaryJobs.clear()
        prewarmedIds.clear()
    }

    /** آماده‌سازیِ کش‌شده برای همین درس و همین فهرست؛ هرگز چیزی نمی‌سازد (امن روی ترد UI). */
    fun ifReady(lessonId: String, all: List<ZeroLesson>): LessonReaderPrep? = synchronized(lru) {
        lru[lessonId]?.takeIf { it.source === all }
    }

    /** واژه‌نامهٔ درس: یک کار مشترک برای هر درس و فهرست (آماده‌سازی و خواننده هر دو منتظر همین می‌مانند). */
    fun glossaryJob(lesson: ZeroLesson, all: List<ZeroLesson>): Deferred<Pair<Map<String, GlossaryEntry>, List<String>>?> {
        val key = lesson.id + "#" + System.identityHashCode(all)
        glossaryJobs[key]?.let { return it }
        if (glossaryJobs.size > 24) glossaryJobs.clear()
        return glossaryJobs.computeIfAbsent(key) {
            scope.async {
                runCatching {
                    val idx = GlossaryIndex.build(all)
                    idx to GlossaryIndex.termsInLesson(lesson, idx)
                }.getOrNull()
            }
        }
    }

    /** v78.2: آماده‌سازی‌های در جریان (پیش‌بارگذاری با لمس ردیف درس + خود خواننده یک کار مشترک را منتظر می‌مانند). */
    private val inflight = ConcurrentHashMap<String, Deferred<LessonReaderPrep>>()

    /**
     * آماده‌سازی درس روی IO؛ اگر همان درس (برای همان فهرست) در حال ساخت است — مثلاً با لمس ردیف درس پیش از کلیک
     * ([prefetchOnPress]) — همان کار منتظر می‌ماند، نه ساخت دوم.
     */
    suspend fun load(
        raw: ZeroLesson,
        all: List<ZeroLesson>,
        progress: Map<String, com.example.data.firebase.CloudLessonProgress>,
        context: Context,
        warm: ReadingWarmParams?
    ): LessonReaderPrep {
        ifReady(raw.id, all)?.let { return it }
        val key = raw.id + "#" + System.identityHashCode(all) + (if (warm != null) "#w" else "")
        val job = inflight[key] ?: inflight.computeIfAbsent(key) {
            scope.async { try { build(raw, all, progress, context, warm) } finally { inflight.remove(key) } }
        }
        return job.await()
    }

    /** آماده‌سازی سبک و ترتیبی روی یک ترد Dispatchers.Default بدون اشغال هم‌زمان چند هسته. */
    private suspend fun build(
        raw: ZeroLesson,
        all: List<ZeroLesson>,
        progress: Map<String, com.example.data.firebase.CloudLessonProgress>,
        context: Context,
        warm: ReadingWarmParams?
    ): LessonReaderPrep = withContext(Dispatchers.IO) { // v70: IO pool — never queued behind Default warm-ups on 2–4 core phones
        val lesson = runCatching { FlashcardAndQuizBank.getEnrichedLesson(raw) }.getOrDefault(raw)
        val sections = runCatching { buildSections(lesson) }.getOrDefault(emptyList())
        val links = runCatching { lesson.getPrerequisiteLinks(all) }.getOrDefault(emptyList())
        val hasPrereq = runCatching { StuckResolver.hasAnyLink(lesson, all) }.getOrDefault(false)
        val share = runCatching { com.example.planner.bridge.PlannerProgressHub.readShare(context, lesson.id) }.getOrDefault(0)
        val prereqs = runCatching { prerequisitesFor(lesson, all, progress, links) }.getOrDefault(emptyList())
        val chain = runCatching { prerequisiteChain(lesson) }.getOrDefault(emptyList())
        // واژه‌نامه فقط اگر از قبل ساخته شده فوراً خوانده می‌شود؛ اسکن کل درس‌ها هنگام باز شدن اجرا نمی‌شود.
        val gKey = lesson.id + "#" + System.identityHashCode(all)
        val glossary = glossaryJobs[gKey]?.takeIf { it.isCompleted }?.let { runCatching { it.await() }.getOrNull() }
        // v70 smoothness: the text of the first two sections (intro + first step) is split into blocks and styled HERE,
        // on Dispatchers.Default, before the reader shows anything — before, the first frame of the reader parsed it on
        // the UI thread (prewarmRest only ran after that frame), which was the freeze on «ورود به درس».
        // v71: the «معلم ۲۸» block list (the default reader) is built here too, so the reader opens on its content
        if (warm != null) runCatching { buildM28LessonDoc(lesson, sections, warm.persianDigits, warm.titles, warm.showMnemonics) }
        if (warm != null) runCatching { prewarmSectionsText(lesson, sections.take(2), warm, glossary, context) }
        val prep = LessonReaderPrep(
            lessonId = raw.id,
            source = all,
            lesson = lesson,
            sections = sections,
            hasPrerequisites = hasPrereq,
            readShare = share,
            prerequisiteLinks = links,
            prereqs = prereqs,
            chain = chain,
            glossary = glossary
        )
        synchronized(lru) { lru[raw.id] = prep }
        prep
    }

    /** پس از نمایش اولین قاب: فقط کش سبک انبارها و متن‌های همین درس یک‌بار گرم می‌شوند. */
    fun prewarmRest(prep: LessonReaderPrep, warm: ReadingWarmParams, glossary: Pair<Map<String, GlossaryEntry>, List<String>>?, context: Context) {
        val gTag = if (glossary != null) ":g" else ""
        if (!prewarmedIds.add(prep.lessonId + gTag)) return
        if (prewarmedIds.size > 48) prewarmedIds.clear()
        scope.launch {
            val lesson = prep.lesson
            runCatching { lessonMarksStoreFor(context) }
            runCatching { com.example.data.memorization.MemorizedStore.get(context) }
            runCatching { prewarmSectionsText(lesson, prep.sections, warm, glossary, context) }
        }
    }

    /**
     * v78.2: پیش‌بارگذاری درس به‌محض پایین آمدن انگشت روی ردیف درس (حدود ۱۰۰ میلی‌ثانیه پیش از کلیک)، تا خواننده
     * معمولاً در اولین قاب گذار روی محتوای آماده باز شود و محتوا وسط انیمیشن جایگزین اسکلت نشود.
     */
    fun prefetchOnPress(lesson: ZeroLesson, all: List<ZeroLesson>, progress: Map<String, com.example.data.firebase.CloudLessonProgress>, context: Context, warm: ReadingWarmParams?) {
        if (all.isEmpty() || ifReady(lesson.id, all) != null) return
        scope.launch { runCatching { load(lesson, all, progress, context, warm) } }
    }

    /** پیش‌ساخت فقط درس بعدی (نه چند درس هم‌زمان) تا CPU و حافظه درگیر نشوند. */
    fun prefetch(
        lessons: List<ZeroLesson>,
        all: List<ZeroLesson>,
        progress: Map<String, com.example.data.firebase.CloudLessonProgress>,
        context: Context,
        warm: ReadingWarmParams?
    ) {
        val next = lessons.firstOrNull { ifReady(it.id, all) == null } ?: return
        scope.launch {
            runCatching { load(next, all, progress, context, warm) }
        }
    }

    private fun prewarmSectionsText(
        lesson: ZeroLesson,
        sections: List<LessonSection>,
        warm: ReadingWarmParams,
        glossary: Pair<Map<String, GlossaryEntry>, List<String>>?,
        context: Context
    ) {
        val marks = lessonMarksStoreFor(context)
        val texts = ArrayList<String>()
        for (s in sections) when (s) {
            LessonSection.Intro -> if (lesson.subtitle.isNotBlank()) texts += lesson.subtitle
            is LessonSection.Step -> texts += splitDetailedPart(s.step.simpleExplanation).first
            else -> Unit
        }
        val terms = glossary?.second
        for (t in texts) {
            prewarmReadingText(t, warm, terms) { line -> marks.isMarked(lesson.id, line) }
        }
    }
}

/**
 * گرم‌کردن تک‌نمونه‌های خوانندهٔ درس و حفظی‌ها روی ترد کم‌اولویت پس از بالا آمدن صفحهٔ اول
 * تا واژه‌نامه، تمرین‌های درس و بانک حفظی‌ها هنگام باز شدن کامل و آماده باشند.
 */
fun warmLessonReaderData(all: List<ZeroLesson>) {
    if (all.isEmpty()) return
    runCatching { com.example.data.curriculum.LessonPrerequisites.build(all) }
    runCatching { GlossaryIndex.build(all) }
    runCatching { com.example.data.curriculum.LessonPracticeBank1406.byLessonId }
    runCatching { com.example.data.memorization.MemoBank.books; com.example.data.memorization.MemoBank.byBook }
}
