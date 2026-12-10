package com.example.data.curriculum

import org.junit.Assert.assertTrue

/** مشترک آزمون‌های عمق مسیرهای «پایه از صفر» (ZeroTrackDepth*Test). */
internal object ZeroTrackDepthAssert {
    /**
     * برای هر درس: درس در کاتالوگ هست، هر کلید عمق یک گام واقعی است، و (اگر allSteps) هر گام درس عمق گرفته؛
     * نشانهٔ عمق در متنی که صفحهٔ درس نشان می‌دهد (FlashcardAndQuizBank.getEnrichedLesson) آمده است. شمار عمق‌ها را برمی‌گرداند.
     */
    fun check(ids: List<String>, allSteps: Boolean = true): Int {
        val byId = FlashcardAndQuizBank.allLessons.associateBy { it.id }
        var n = 0
        for (id in ids) {
            val lesson = byId[id] ?: error("zero-track lesson $id is not in the catalog")
            val depth = LessonStepDepth1406.depth[id] ?: error("$id has no depth")
            val titles = lesson.steps.map { LessonStepDepth1406.titleKey(it.title) }
            for (t in depth.keys) assertTrue("$id: depth «$t» matches no step $titles", LessonStepDepth1406.titleKey(t) in titles)
            val keys = depth.keys.map { LessonStepDepth1406.titleKey(it) }.toSet()
            // پردازش نمایشی (ArabicTextProcessor) ممکن است عنوان گام را جابه‌جا کند («لا»ی ← «لا» ی)، پس گام‌ها به ترتیب جفت می‌شوند:
            // کلید عمق با عنوان منبع، و نشانه در متن نمایش‌داده.
            val shown = FlashcardAndQuizBank.getEnrichedLesson(lesson)
            assertTrue("$id: enriched lesson changed its step count", shown.steps.size == lesson.steps.size)
            for ((src, s) in lesson.steps.zip(shown.steps)) {
                val has = LessonStepDepth1406.titleKey(src.title) in keys
                if (allSteps) assertTrue("$id «${src.title}» has no depth", has)
                if (has) assertTrue("$id «${src.title}» depth not applied", LessonStepDepth1406.MARKER in s.simpleExplanation)
            }
            n += depth.size
        }
        return n
    }
}
