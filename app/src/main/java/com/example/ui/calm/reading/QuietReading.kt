package com.example.ui.calm.reading

/*
 * قواعد «صفحهٔ کتاب آرام» برای متن درس (منطق خالص، قابل آزمون روی JVM):
 *  • رنگ متن همه‌جا همان رنگ متن است (بدون رنگ‌های جدا برای اصطلاح، مثال، واژهٔ عربی…)؛
 *  • بدون زمینهٔ کپسولی/ماژیکی پشت کلمه‌ها؛
 *  • فقط عنوان تعریف و مطالب «خیلی مهم» کمی پررنگ‌ترند؛
 *  • حداکثر یک خط صاف زیر مطلب خیلی مهم در هر سطر؛ اصطلاح‌های واژه‌نامه خط نمی‌گیرند (لمس‌شان کافی است).
 */
object QuietReading {
    const val MAX_UNDERLINES_PER_LINE = 1

    fun emphasized(cat: AnnotationCategory): Boolean =
        cat.veryImportant || cat == AnnotationCategory.DEFINITION

    /** واژهٔ پیداشده در [src] از [i] تا [end) مرز کلمه دارد؟ حرکت/نشانهٔ بعدش جزو همان کلمه است. */
    fun isWholeWord(src: String, i: Int, end: Int): Boolean {
        val beforeOk = i == 0 || !(src[i - 1].isLetter() || ArabicScript.isCombiningMark(src[i - 1]))
        val afterOk = end >= src.length || src[end] == '\u200C' ||
            !(src[end].isLetter() || ArabicScript.isCombiningMark(src[end]) || src[end] == '\u0640')
        return beforeOk && afterOk
    }
}
