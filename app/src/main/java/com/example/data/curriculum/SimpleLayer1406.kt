package com.example.data.curriculum

/*
 * لایهٔ «خیلی ساده» برای درس‌های «پایه از صفر» (افزوده؛ هیچ متن، عدد یا منطق موجودی تغییر نمی‌کند)
 * ------------------------------------------------------------------------------------------------
 * برای هر درس «پایه از صفر»: چند جملهٔ خیلی کوتاه، یک مثال روزمره برای هر ایده (و اگر شد، همان ایده بالای گام
 * مربوطش)، یک مثال گام‌به‌گام، «یادت باشه»، «اشتباه رایج»، یک شکل جعبه‌ای برچسب‌دار برای «با شکل ببین»
 * و چند کارت یادآوری ساده برای «حفظ کن». متن کامل خود درس همان‌طور زیر این لایه می‌ماند.
 * داده‌ها از tools/simple_layer (فایل‌های _layer.py) ساخته می‌شوند (SimpleLayerData1406_*.kt را دستی ویرایش نکن).
 */

/** یک ایدهٔ ساده؛ [stepIndex] = شمارهٔ گام درس (از صفر) که این ایده بالای آن هم نشان داده می‌شود، یا -۱. */
data class SimpleIdea(val text: String, val example: String, val stepIndex: Int = -1)

/** یک جعبهٔ برچسب‌دار شکل «خیلی ساده». */
data class SimpleBox(val label: String, val text: String)

/** کارت یادآوری ساده: پرسش، تکهٔ کوتاه درشت (اختیاری)، جواب، و گزینه‌ها (خالی = «بلد بودم / بلد نبودم»). */
data class SimpleRecall(val question: String, val stem: String, val answer: String, val options: List<String> = emptyList())

data class SimpleLessonLayer(
    val lessonId: String,
    val intro: List<String>,
    val ideas: List<SimpleIdea>,
    val workedTitle: String,
    val worked: List<String>,
    val remember: List<String>,
    val mistake: String,
    val diagramTitle: String,
    val diagram: List<SimpleBox>,
    /** true = جعبه‌ها پشت سر هم با فلش (مراحل)؛ false = یک جعبهٔ اصلی و جعبه‌های شاخه. */
    val diagramFlow: Boolean,
    val recall: List<SimpleRecall>
) {
    /** ایده‌هایی که بالای گام [stepIndex] هم نشان داده می‌شوند. */
    fun ideasForStep(stepIndex: Int): List<SimpleIdea> = ideas.filter { it.stepIndex == stepIndex }
}

object SimpleLayer1406 {
    private val sources: List<(String) -> SimpleLessonLayer?> = listOf(
        SimpleLayerData1406_Math::get,
        SimpleLayerData1406_Arabic::get,
        SimpleLayerData1406_Farsi::get,
        SimpleLayerData1406_English::get,
        SimpleLayerData1406_Social::get,
        SimpleLayerData1406_Dini::get,
        SimpleLayerData1406_Farhangian::get
    ) + SimpleLayerMiddle1406.sources + SimpleLayerSupp1406.sources

    private val cache = java.util.concurrent.ConcurrentHashMap<String, java.util.Optional<SimpleLessonLayer>>()

    /** لایهٔ «خیلی ساده» درس، یا null اگر این درس لایه ندارد. */
    fun forLesson(lessonId: String): SimpleLessonLayer? =
        cache.getOrPut(lessonId) {
            java.util.Optional.ofNullable(sources.firstNotNullOfOrNull { it(lessonId) })
        }.orElse(null)

    /** همهٔ شناسه‌های درس دارای لایه (برای آزمون‌ها و گزارش). */
    val allIds: List<String> get() =
        SimpleLayerData1406_Math.ids + SimpleLayerData1406_Arabic.ids + SimpleLayerData1406_Farsi.ids +
            SimpleLayerData1406_English.ids + SimpleLayerData1406_Social.ids + SimpleLayerData1406_Dini.ids +
            SimpleLayerData1406_Farhangian.ids + SimpleLayerMiddle1406.ids + SimpleLayerSupp1406.ids
}
