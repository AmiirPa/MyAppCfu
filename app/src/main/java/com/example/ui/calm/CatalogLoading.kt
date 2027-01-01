package com.example.ui.calm

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.data.catalog.OptionalLibrary1406
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.ZeroLesson
import com.example.data.memorization.LessonMemo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/*
 * fast-startup: کمک‌های UI برای این‌که هیچ صفحه‌ای دادهٔ درس را روی ترد اصلی نسازد.
 * - تا فهرست کامل آماده نشده، صفحهٔ یک درس فقط همان درس را روی Dispatchers.Default می‌سازد (کش‌شده).
 * - کارت درسی که دیده شود یا انگشت رویش بیاید، همان درس را پیش‌بارگذاری می‌کند.
 */

/**
 * منبع درس‌های یک صفحهٔ درس (subject): فهرست کامل اگر آماده است، وگرنه فقط درس‌های همین درس
 * (بارگذاری در پس‌زمینه؛ تا آن موقع فهرست خالی = اسکلت). هرگز روی ترد اصلی نمی‌سازد.
 */
@Composable
fun rememberSubjectLessonsSource(subjectId: String, allLessons: List<ZeroLesson>): List<ZeroLesson> {
    if (allLessons.isNotEmpty()) return allLessons
    val ready = FlashcardAndQuizBank.lessonsForSubjectIfReady(subjectId)
    val loaded by produceState(initialValue = ready ?: emptyList(), subjectId) {
        if (ready == null) {
            value = runCatching { FlashcardAndQuizBank.loadSubjectLessons(subjectId) }.getOrDefault(emptyList())
        }
    }
    return loaded
}

/** true تا وقتی هنوز چیزی برای این درس آماده نیست (برای نمایش اسکلت به‌جای «پیدا نشد»). */
fun isSubjectLoading(subjectId: String, source: List<ZeroLesson>): Boolean =
    source.isEmpty() && FlashcardAndQuizBank.lessonsForSubjectIfReady(subjectId) == null

/** پیش‌بارگذاری درس [subjectId] وقتی این جزء ساخته (دیده) شد. */
@Composable
fun PrefetchSubjectWhenVisible(subjectId: String) {
    if (FlashcardAndQuizBank.lessonsForSubjectIfReady(subjectId) != null) return
    // صفحهٔ کناریِ از پیش ساخته‌شدهٔ pager (نادیده) پیش‌بارگذاری نمی‌کند؛ فقط صفحهٔ دیده‌شده.
    val pageVisible = com.example.ui.calm.art.LocalArtMotionActive.current
    LaunchedEffect(subjectId, pageVisible) {
        if (pageVisible) FlashcardAndQuizBank.prefetchSubject(subjectId)
    }
}

/**
 * پیش‌بارگذاری درس [subjectId] به‌محض پایین آمدن انگشت (پیش از کلیک)؛ رویداد را مصرف نمی‌کند.
 * v78.2: مدل صفحهٔ درس (کتاب‌ها، سرفصل‌ها) هم همان لحظه در پس‌زمینه ساخته می‌شود.
 */
fun Modifier.prefetchSubjectOnPress(subjectId: String): Modifier {
    return pointerInput(subjectId) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            FlashcardAndQuizBank.prefetchSubject(subjectId)
            SubjectDetailCache.prefetch(subjectId)
        }
    }
}

/**
 * v78.2 smoothness: [value] از همان قاب اول اگر آماده بود؛ اگر وسط گذار (محوشدن ورود صفحه) رسید، تا نشستن گذار
 * (LocalArtMotionActive = navSettled) نگه داشته می‌شود تا ساخت سنگین صفحه وسط انیمیشن نیفتد. حداکثر ۴۰۰ میلی‌ثانیه.
 */
@Composable
fun <T> rememberHeldUntilSettled(value: T?): T? {
    val settled = com.example.ui.calm.art.LocalArtMotionActive.current
    val readyAtFirstFrame = remember { value != null }
    var released by remember { mutableStateOf(readyAtFirstFrame || settled) }
    LaunchedEffect(settled) { if (settled) released = true }
    LaunchedEffect(Unit) { kotlinx.coroutines.delay(400); released = true }
    return if (released) value else null
}

/** شمار کارت‌های یک درس، بدون ساخت روی ترد اصلی. */
@Composable
fun rememberFlashCount(subjectId: String): Int {
    val count by produceState(initialValue = 0, subjectId) {
        // crash-jank-fix: اول (بدون بستن هیچ تردی) منتظر فهرست می‌مانیم؛ پیش‌تر هر کارت درس یک ترد
        // Dispatchers.Default را با runBlocking داخل allLessons قفل می‌کرد تا گرم‌کننده تمام شود.
        runCatching { FlashcardAndQuizBank.warmUpAsync(); FlashcardAndQuizBank.awaitCatalog() }
        value = withContext(Dispatchers.Default) { runCatching { LessonMemo.flashcards(subjectId).size }.getOrDefault(0) }
    }
    return count
}

/** حالت بارگذاری یک درس با شناسه (برای خوانندهٔ درس و حفظی‌ها). */
class LessonLookup(val lesson: ZeroLesson?, val loading: Boolean)

/**
 * پیدا کردن درس [lessonId]: اگر ساخته شده بی‌درنگ؛ وگرنه روی Dispatchers.Default
 * (درسِ بارگذاری‌شده ← فهرست کامل ← کتابخانهٔ اختیاری).
 */
@Composable
fun rememberLessonLookup(lessonId: String, lessonById: Map<String, ZeroLesson>): LessonLookup {
    val resolved = com.example.data.LessonIdAliases.resolve(lessonId)
    val immediate = lessonById[resolved]
        ?: FlashcardAndQuizBank.lessonByIdIfReady(resolved)
        ?: OptionalLibrary1406.byIdIfReady(lessonId)
    val state by produceState(LessonLookup(immediate, loading = immediate == null), lessonId, lessonById) {
        if (immediate != null) {
            value = LessonLookup(immediate, false)
            return@produceState
        }
        val found = withContext(Dispatchers.Default) {
            runCatching {
                FlashcardAndQuizBank.lessonByIdIfReady(resolved)
                    ?: run {
                        FlashcardAndQuizBank.warmUpAsync()
                        FlashcardAndQuizBank.awaitCatalog()
                        FlashcardAndQuizBank.lessonByIdIfReady(resolved)
                    }
                    ?: OptionalLibrary1406.byId[lessonId]
            }.getOrNull()
        }
        value = LessonLookup(found, false)
    }
    return state
}

/** اسکلت سادهٔ بدنهٔ صفحه تا دادهٔ درس از پس‌زمینه برسد. */
@Composable
fun CatalogLoadingSkeleton(modifier: Modifier = Modifier, blocks: Int = 4) {
    if (m28Look()) {
        // v77: Moalem28 skeleton (AppRoot splash): ShimmerBlock 54 dp + two 18 dp lines (the second shorter), per block
        Column(modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            repeat(blocks.coerceAtMost(3)) {
                com.example.ui.m28.ShimmerBlock(height = 54.dp)
                com.example.ui.m28.ShimmerBlock(height = 18.dp)
                com.example.ui.m28.ShimmerBlock(Modifier.padding(end = 60.dp), height = 18.dp)
            }
        }
        return
    }
    Column(
        modifier.padding(horizontal = ScreenPadding, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        repeat(blocks) { i -> SkeletonBlock(height = if (i == 0) 120.dp else 64.dp) }
    }
}

// ───────────── crash-jank-fix: کش‌های UI که پیش‌تر در اولین ورود به صفحه روی ترد UI ساخته می‌شدند ─────────────

private class TitleMapCache(val source: List<ZeroLesson>, val map: Map<String, String>)

@Volatile
private var titleMapCache: TitleMapCache? = null

/**
 * شناسه → عنوان همهٔ درس‌ها (برای پیوندهای درون متن درس). پیش‌تر با هر بار باز شدن یک درس
 * `allLessons.associate { … }` روی ترد UI (هزاران درس، وسط گذار صفحه) ساخته می‌شد؛ اکنون یک بار
 * برای هر فهرست ساخته و نگه داشته می‌شود و ViewModel آن را در پس‌زمینه از پیش می‌سازد.
 */
fun lessonTitleMap(all: List<ZeroLesson>): Map<String, String> {
    titleMapCache?.let { if (it.source === all) return it.map }
    val m = HashMap<String, String>(all.size * 2)
    for (l in all) m[l.id] = l.title
    titleMapCache = TitleMapCache(all, m)
    return m
}

/**
 * گرم‌کردن کش‌های صفحه‌ها روی ترد پس‌زمینه، درست پس از آماده شدن فهرست درس‌ها (پیش از آن‌که UI آن را ببیند):
 * فهرست مرتب هر درس، ترتیب پیش‌نیازی هر درس، فصل‌های هر درس و نقشهٔ عنوان‌ها. همه با کلید همان فهرست
 * سراسری کش می‌شوند، پس اولین ورود به «دروس»، صفحهٔ یک درس یا خوانندهٔ درس دیگر مرتب‌سازی سنگینی روی ترد UI ندارد.
 * هرگز خطا نمی‌دهد (هر بخش جدا runCatching).
 */
fun warmUiCaches(all: List<ZeroLesson>) {
    if (all.isEmpty()) return
    runCatching { lessonTitleMap(all) }
    if (!FlashcardAndQuizBank.isGlobalCatalog(all)) return
    SubjectDetailCache.globalSource = all
    runCatching { FlashcardAndQuizBank.lessonsBySubjectSorted }
    // v78.2 smoothness: every subject page model (ordering, books, chapters, zero book, Moalem28 topics) is built here on
    // the warm-up thread, so «درس‌ها» → subject opens on its content in the first frame (no skeleton→content swap).
    runCatching {
        com.example.data.curriculum.SubjectCatalog.subjects.forEach { meta ->
            runCatching { SubjectDetailCache.build(meta.id, all, meta.shortTitle) }
        }
    }
    runCatching {
        val subjects = com.example.data.curriculum.SubjectCatalog.subjects
        val emptyProgress = emptyMap<String, com.example.data.firebase.CloudLessonProgress>()
        val summaries = buildSubjectSummaries(subjects, all, emptyProgress)
        offMainMemo.putIfAbsent("subjects_summaries", arrayOf<Any?>(subjects, all, emptyProgress) to summaries)
    }
}

private val offMainMemo = java.util.concurrent.ConcurrentHashMap<String, Pair<Array<out Any?>, Any?>>()

private fun sameKeys(a: Array<out Any?>, b: Array<out Any?>): Boolean {
    if (a.size != b.size) return false
    for (i in a.indices) {
        val x = a[i]; val y = b[i]
        if (x === y) continue
        // فهرست‌ها/نقشه‌های بزرگ (کل درس‌ها، پیشرفت) فقط با «همان نمونه» برابرند؛ مقایسهٔ عمیقشان خودش سنگین است.
        if (x is Collection<*> || x is Map<*, *> || y is Collection<*> || y is Map<*, *>) return false
        if (x != y) return false
    }
    return true
}

/**
 * crash-jank-fix: نتیجهٔ یک محاسبهٔ سنگین صفحه (پیمایش کل فهرست درس‌ها) روی Dispatchers.Default، با حافظهٔ
 * سراسری «آخرین نتیجه» برای [memoKey]. وقتی کاربر به صفحه برمی‌گردد (صفحه‌ها پس از ناوبری از نو ساخته می‌شوند)
 * نتیجهٔ قبلی بی‌درنگ نشان داده می‌شود و اگر ورودی‌ها عوض شده باشند، در پس‌زمینه تازه می‌شود؛
 * پس هیچ‌کدام از این محاسبه‌ها دیگر در اولین فریم گذار روی ترد UI اجرا نمی‌شوند.
 * null یعنی هنوز هیچ نتیجه‌ای (حتی قدیمی) نیست.
 */
@Composable
fun <T> rememberComputedOffMain(memoKey: String, vararg keys: Any?, compute: () -> T): T? {
    val cached = offMainMemo[memoKey]
    val fresh = cached != null && sameKeys(cached.first, keys)
    @Suppress("UNCHECKED_CAST")
    val state = produceState(cached?.second as T?, memoKey, *keys) {
        if (fresh) {
            @Suppress("UNCHECKED_CAST")
            value = cached!!.second as T
            return@produceState
        }
        val result = withContext(Dispatchers.Default) { runCatching { compute() } }
        result.onSuccess {
            offMainMemo[memoKey] = keys.copyOf() to it
            value = it
        }.onFailure { e ->
            if (e is kotlinx.coroutines.CancellationException) throw e
            android.util.Log.w("CatalogLoading", "off-main compute failed: $memoKey", e)
        }
    }
    return state.value
}

/**
 * v78.2 smoothness: پیش‌بارگذاری خوانندهٔ درس به‌محض پایین آمدن انگشت روی ردیف درس (رویداد مصرف نمی‌شود)؛
 * خواننده همان کار را منتظر می‌ماند ([LessonReaderPrepCache.load])، پس معمولاً روی محتوای آماده باز می‌شود.
 * [all] باید همان فهرستی باشد که خواننده با آن کش را می‌خواند (uiState.allLessons)؛ null = کاری نکن.
 */
internal fun Modifier.prefetchLessonOnPress(
    lesson: ZeroLesson,
    all: List<ZeroLesson>?,
    progress: Map<String, com.example.data.firebase.CloudLessonProgress>,
    context: android.content.Context,
    warm: ReadingWarmParams?,
): Modifier {
    if (all.isNullOrEmpty()) return this
    return pointerInput(lesson.id, all) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            LessonReaderPrepCache.prefetchOnPress(lesson, all, progress, context, warm)
        }
    }
}
