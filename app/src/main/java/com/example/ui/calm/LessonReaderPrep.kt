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
import kotlinx.coroutines.withTimeoutOrNull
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
    val palette: com.example.ui.calm.reading.MarkPalette
)

internal object LessonReaderPrepCache {
    private const val MAX = 12
    private val lru = object : LinkedHashMap<String, LessonReaderPrep>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, LessonReaderPrep>?): Boolean = size > MAX
    }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val glossaryJobs = ConcurrentHashMap<String, Deferred<Pair<Map<String, GlossaryEntry>, List<String>>?>>()

    /** حافظهٔ کم (onTrimMemory): آماده‌سازی‌های کش‌شده دوباره ساخته می‌شوند. */
    fun clear() {
        synchronized(lru) { lru.clear() }
        glossaryJobs.clear()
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

    /** آماده‌سازی کامل روی Dispatchers.Default. */
    suspend fun load(
        raw: ZeroLesson,
        all: List<ZeroLesson>,
        progress: Map<String, com.example.data.firebase.CloudLessonProgress>,
        context: Context,
        warm: ReadingWarmParams?
    ): LessonReaderPrep = withContext(Dispatchers.Default) {
        val lesson = runCatching { FlashcardAndQuizBank.getEnrichedLesson(raw) }.getOrDefault(raw)
        // واژه‌نامه هم‌زمان با بقیه
        val glossaryDeferred = glossaryJob(lesson, all)
        val sections = runCatching { buildSections(lesson) }.getOrDefault(emptyList())
        val links = runCatching { lesson.getPrerequisiteLinks(all) }.getOrDefault(emptyList())
        val hasPrereq = runCatching { StuckResolver.hasAnyLink(lesson, all) }.getOrDefault(false)
        val share = runCatching { com.example.planner.bridge.PlannerProgressHub.readShare(context, lesson.id) }.getOrDefault(0)
        val prereqs = runCatching { prerequisitesFor(lesson, all, progress, links) }.getOrDefault(emptyList())
        val chain = runCatching { prerequisiteChain(lesson) }.getOrDefault(emptyList())
        // تک‌نمونه‌های سنگینی که بخش اول درس بی‌درنگ لمس می‌کند
        runCatching { com.example.data.curriculum.KonkoorQuestionLessonMap1406.questionsForLesson(lesson.id) }
        runCatching { com.example.data.curriculum.LessonPracticeBank1406.forLesson(lesson.id) }
        runCatching { com.example.data.curriculum.ConceptMindMap1406.build(lesson) }
        runCatching { com.example.data.curriculum.UniversalLessonMindMapAndCodingEngine.getBlueprintForLesson(lesson) }
        runCatching { com.example.data.figures.LessonFigureRegistry.forLesson(lesson.id) }
        runCatching { lessonMarksStoreFor(context) }
        runCatching { com.example.data.memorization.MemorizedStore.get(context) }
        // واژه‌نامه تا کمی صبر؛ اگر دیرتر برسد، خواننده همان کار را منتظر می‌ماند.
        val glossary = withTimeoutOrNull(GLOSSARY_WAIT_MS) { glossaryDeferred.await() }
        if (warm != null) {
            runCatching { prewarmSectionsText(lesson, sections.take(2), warm, glossary, context) }
        }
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

    /** پس از نمایش: متن بخش‌های بعدی هم در پس‌زمینه سبک‌دهی و کش می‌شود تا «متوجه شدم» بی‌درنگ باشد. */
    fun prewarmRest(prep: LessonReaderPrep, warm: ReadingWarmParams, glossary: Pair<Map<String, GlossaryEntry>, List<String>>?, context: Context) {
        scope.launch {
            runCatching { prewarmSectionsText(prep.lesson, prep.sections, warm, glossary, context) }
        }
    }

    /** پیش‌ساخت درس‌های همسایه (قبلی/بعدی)؛ بلافاصله برمی‌گردد. */
    fun prefetch(
        lessons: List<ZeroLesson>,
        all: List<ZeroLesson>,
        progress: Map<String, com.example.data.firebase.CloudLessonProgress>,
        context: Context,
        warm: ReadingWarmParams?
    ) {
        val todo = lessons.filter { ifReady(it.id, all) == null }
        if (todo.isEmpty()) return
        scope.launch {
            for (l in todo) runCatching { load(l, all, progress, context, warm) }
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

    private const val GLOSSARY_WAIT_MS = 250L
}

/**
 * گرم‌کردن تک‌نمونه‌های سنگین خوانندهٔ درس روی ترد کم‌اولویت گرم‌کننده، پس از آماده شدن فهرست
 * (پیش از آن‌که کاربر اولین درس را باز کند): عمق/تکمیل گام‌ها و رمزها (چند مگابایت متن)، سؤال‌های کنکور
 * هر درس، شکل‌ها، نمایهٔ واژه‌نامه و «پایه‌های لازم». هرگز خطا نمی‌دهد.
 */
fun warmLessonReaderData(all: List<ZeroLesson>) {
    if (all.isEmpty()) return
    runCatching { FlashcardAndQuizBank.getEnrichedLesson(all.first()) }
    runCatching { com.example.data.curriculum.KonkoorQuestionLessonMap1406.questionsForLesson("") }
    runCatching { com.example.data.figures.LessonFigureRegistry.forStep("", 0) }
    runCatching { GlossaryIndex.build(all) }
    runCatching { com.example.data.curriculum.LessonPrerequisites.build(all) }
    runCatching { com.example.data.curriculum.conceptmap.ConceptMapData1406.maps }
    runCatching { com.example.data.curriculum.LessonPracticeBank1406.byLessonId }
    runCatching { com.example.data.curriculum.UniversalLessonMindMapAndCodingEngine.getBlueprintForLesson(all.first()) }
    // perf: «تمرین» built the whole memorization bank (~20 ms) during its first composition on the UI thread.
    runCatching { com.example.data.memorization.MemoBank.books; com.example.data.memorization.MemoBank.byBook }
}
