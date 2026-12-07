package com.example.ui.calm

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
    // صفحهٔ کناریِ از پیش ساخته‌شدهٔ pager (نادیده) پیش‌بارگذاری نمی‌کند؛ فقط صفحهٔ دیده‌شده.
    val pageVisible = com.example.ui.calm.art.LocalArtMotionActive.current
    LaunchedEffect(subjectId, pageVisible) {
        if (pageVisible) FlashcardAndQuizBank.prefetchSubject(subjectId)
    }
}

/** پیش‌بارگذاری درس [subjectId] به‌محض پایین آمدن انگشت (پیش از کلیک)؛ رویداد را مصرف نمی‌کند. */
fun Modifier.prefetchSubjectOnPress(subjectId: String): Modifier = pointerInput(subjectId) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        FlashcardAndQuizBank.prefetchSubject(subjectId)
    }
}

/** شمار کارت‌های یک درس، بدون ساخت روی ترد اصلی. */
@Composable
fun rememberFlashCount(subjectId: String): Int {
    val count by produceState(initialValue = 0, subjectId) {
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
    Column(
        modifier.padding(horizontal = ScreenPadding, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        repeat(blocks) { i -> SkeletonBlock(height = if (i == 0) 120.dp else 64.dp) }
    }
}
