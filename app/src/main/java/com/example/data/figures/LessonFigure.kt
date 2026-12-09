package com.example.data.figures

/**
 * شکل (figure) داخل درس — مدل مشترک v7 برای همهٔ کارگرهای محتوا.
 *
 * هر شکل یک SVG کوچک (زیرمجموعهٔ استاندارد SVG + انیمیشن SMIL ساده) است که داخل خود
 * برنامه با Compose رسم می‌شود (هیچ کتابخانهٔ خارجی، هیچ WebView). راهنمای کامل قالب:
 * docs/v7-figures.md
 *
 * @property id شناسهٔ پایدار و یکتا، مثل "geo12-l2-fig1"
 * @property lessonId شناسهٔ درسی که شکل در آن نمایش داده می‌شود (ZeroLesson.id)
 * @property afterStep محل نمایش: ۰ = بخش «مقدمه»؛ N = زیر متن گام N (شمارش از ۱، به ترتیب steps درس)
 * @property title عنوان کوتاه فارسی شکل (بالای شکل)
 * @property caption توضیح زیر شکل (اختیاری)
 * @property svg متن SVG (ریشه باید <svg viewBox="..."> باشد)
 * @property source منبع/الگو، مثل «کتاب جغرافیا ۳ چاپ ۱۴۰۵، ص ۲۴ (بازطراحی)»؛ خالی = طراحی آموزشی
 */
data class LessonFigure(
    val id: String,
    val lessonId: String,
    val afterStep: Int = 0,
    val title: String,
    val caption: String = "",
    val svg: String,
    val source: String = ""
)

/** هر کارگر محتوا یک object از این نوع در فایل درس خودش می‌سازد و یک خط به [LessonFigureRegistry.sets] اضافه می‌کند. */
interface LessonFigureSet {
    val figures: List<LessonFigure>
}

object LessonFigureRegistry {
    /**
     * فهرست مجموعه‌های شکل. برای افزودن: فقط یک خط `YourSubjectFigures,` اضافه کنید
     * (هر خط جدا تا ادغام شاخه‌ها بدون تداخل باشد).
     */
    private val sets: List<LessonFigureSet> by lazy {
        listOf(
            SampleFigures1406,
            Dini1Figures1403,
            Dini0PayeFigures1406,
            English0PayeFigures1406,
            Dini3Figures1405,
            Dini2Figures1404,
            EnglishVisionFigures1406,
            // ── کارگرهای محتوا: خط مجموعهٔ خودتان را زیر همین خط اضافه کنید ──
            PhiloMathFigures1406,
            ArabicFigures1406,
            com.example.data.curriculum.Fonoon1Ketab1406Figures,
            History3Ketab1406Figures,
            History2Ketab1406Figures,
            Sociology2Ketab1406Figures,
            Sociology3Ketab1406Figures,
            Geography3Ketab1406Figures,
            HistoryZero1406Figures,
            SociologyZero1406Figures,
            GeographyZero1406Figures,
            com.example.data.curriculum.Fonoon2Ketab1406Figures,
            com.example.data.curriculum.Fonoon3Ketab1406Figures,
            com.example.data.curriculum.Farsi3Ketab1406Figures,
            com.example.data.curriculum.Farsi2Ketab1406Figures,
            com.example.data.curriculum.Farsi1Ketab1406Figures,
            com.example.data.curriculum.FarsiZero1406Figures,
            FarhangianFigures1406,
        )
    }

    val all: List<LessonFigure> by lazy { sets.flatMap { it.figures } }

    val byLessonId: Map<String, List<LessonFigure>> by lazy {
        all.groupBy { it.lessonId }.mapValues { (_, v) -> v.sortedBy { it.afterStep } }
    }

    /** شکل‌های یک درس؛ برای نسخهٔ «کتابخانهٔ اختیاری» (شناسهٔ opt-…) شکل‌های درس منبع را هم برمی‌گرداند. */
    fun forLesson(lessonId: String): List<LessonFigure> =
        byLessonId[lessonId]
            // lesson-perf: فقط برای شناسهٔ «opt-…» و فقط اگر کتابخانهٔ اختیاری ساخته شده؛ پیش‌تر هر درسِ بی‌شکل
            // (بیشتر درس‌ها) در اولین ترکیب خواننده، کل کتابخانهٔ اختیاری را روی ترد UI می‌ساخت.
            ?: optionalSourceId(lessonId)?.let { byLessonId[it] }
            ?: emptyList()

    private fun optionalSourceId(lessonId: String): String? {
        val lib = com.example.data.catalog.OptionalLibrary1406
        // درسِ «opt-…» از خود کتابخانه آمده (پس ساخته شده)؛ بقیه فقط وقتی کتابخانه از پیش ساخته شده باشد.
        return if (lib.isBuilt || lessonId.startsWith(lib.ID_PREFIX)) lib.sourceIdOf(lessonId) else null
    }

    fun forStep(lessonId: String, afterStep: Int): List<LessonFigure> =
        forLesson(lessonId).filter { it.afterStep == afterStep }
}
