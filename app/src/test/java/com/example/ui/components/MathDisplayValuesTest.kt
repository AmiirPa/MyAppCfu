package com.example.ui.components

import com.example.data.curriculum.SimpleLayer1406
import com.example.data.figures.LessonFigureRegistry
import com.example.data.figures.MiniSvg
import com.example.data.memorization.MemoBank
import com.example.data.memorization.MemoSvgFigure
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * نمایش ریاضی (رقم فارسی، «−»، جزیرهٔ LRI…PDI) هیچ عدد یا معنایی را عوض نمی‌کند:
 * برای همهٔ متن‌های شکل‌های SVG درس‌ها، شکل‌های «حفظ‌کردنی‌ها»، لایهٔ «خیلی ساده» و برچسب‌های شکل‌های ریاضی Canvas،
 * متن نمایشی پس از برگرداندن رقم‌ها و علامت‌ها دقیقاً همان متن ذخیره‌شده است. گزارش: build/reports/math-display.txt
 */
class MathDisplayValuesTest {

    private fun texts(n: MiniSvg.Node, out: MutableList<String>) {
        if (n.tag == "text" && n.text.isNotBlank()) out += n.text
        n.children.forEach { texts(it, out) }
    }

    @Test
    fun displayKeepsEveryValue() {
        val all = ArrayList<String>()
        LessonFigureRegistry.all.forEach { f -> runCatching { texts(MiniSvg.parse(f.svg).root, all) } }
        MemoBank.all.forEach { e ->
            all += e.title
            (e.figure as? MemoSvgFigure)?.let { f -> all += f.title; runCatching { texts(MiniSvg.parse(f.svg).root, all) } }
        }
        SimpleLayer1406.allIds.forEach { id ->
            val s = SimpleLayer1406.forLesson(id) ?: return@forEach
            all += s.intro + s.ideas.flatMap { listOf(it.text, it.example) } + s.worked + s.remember + s.mistake +
                s.diagram.flatMap { listOf(it.label, it.text) } + s.recall.flatMap { listOf(it.question, it.answer) }
        }
        all += listOf("x > -2", "-5", "-1", "0", "5", "2x + 3 = 7", "2x = 7 − 3", "x = 4 ÷ 2", "y = x²", "3/4", "A∩B", "90°")
        var changed = 0
        val sample = StringBuilder()
        for (t in all) {
            val shown = MathDisplay.forDisplay(t)
            assertEquals("value changed: «$t» → «$shown»", MathDisplay.comparable(t), MathDisplay.comparable(shown))
            if (shown != t) { changed++; if (changed <= 80) sample.append(t).append("  →  ").append(shown.replace("\u2066", "⁅").replace("\u2069", "⁆")).append('\n') }
        }
        assertTrue(all.size > 1000)
        File("build/reports").mkdirs()
        File("build/reports/math-display.txt").writeText("texts: ${all.size}\nchanged for display: $changed\n\n$sample")
        println("MATH_DISPLAY: ${all.size} texts, $changed shown differently, all values equal")
    }

    @Test
    fun textbookOrder() {
        fun d(s: String) = MathDisplay.forDisplay(s).replace("\u2060", "")
        assertEquals("\u2066x > −۲\u2069", d("x > -2"))
        assertEquals("\u2066−۵\u2069", d("-5"))
        assertEquals("\u2066۲x + ۳ = ۷\u2069", d("2x + 3 = 7"))
        // انگلیسی دست نمی‌خورد
        assertEquals("Lesson 1", MathDisplay.forDisplay("Lesson 1"))
        // عدد تنها داخل متن فارسی دست نمی‌خورد
        assertEquals("سال ۱۳۵۷ انقلاب شد.", MathDisplay.forDisplay("سال ۱۳۵۷ انقلاب شد."))
        val mixed = d("۴x + ۲ = ۱۰ فقط وقتی درست است")
        assertTrue(mixed, mixed.startsWith("\u2066۴x + ۲ = ۱۰\u2069"))
    }
}
