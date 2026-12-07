package com.example.ui

import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.ui.calm.subjectLessonsInOrder
import com.example.ui.components.BidiFormatter
import com.example.ui.components.MathRunIsolator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** فرمول‌ها و عبارت‌های لاتین داخل متن فارسی باید در جزیرهٔ LRI…PDI قرار بگیرند (فقط نمایش). */
class MathBidiRenderingTest {

    private val controls = Regex("[\u2066-\u2069\u202A-\u202E\u200E\u200F\u2060]")

    private fun isolated(s: String) = com.example.ui.math.MathEngine.unglue(MathRunIsolator.isolate(s))

    @Test
    fun isolates_equations_sets_and_functions() {
        assertEquals("در معادله \u2066۵x² − ۸x + ۳ = ۰\u2069 چون", isolated("در معادله ۵x² − ۸x + ۳ = ۰ چون"))
        assertEquals("نقطهٔ شکست تابع \u2066y = a|x − h| + k\u2069 برابر \u2066(h, k)\u2069 است.",
            isolated("نقطهٔ شکست تابع y = a|x − h| + k برابر (h, k) است."))
        // پرانتز باز با متن فارسی داخلش جزو فرمول نیست
        assertEquals("\u2066x − ۳\u2069  (اگر \u2066x ≥ ۳\u2069)", isolated("x − ۳  (اگر x ≥ ۳)"))
        // عملگر آویزان کنار فارسی بیرون می‌ماند
        assertEquals("واریانس جدید = \u2066k²\u2069 × واریانس قدیم", isolated("واریانس جدید = k² × واریانس قدیم"))
        // عدد تنها دست نمی‌خورد
        assertEquals("سال ۱۳۵۷ انقلاب (۲۲ بهمن) شد.", isolated("سال ۱۳۵۷ انقلاب (۲۲ بهمن) شد."))
        assertEquals("مثل \u2066never\u2069 و \u2066hardly\u2069 در جمله", isolated("مثل never و hardly در جمله"))
    }

    @Test
    fun formatting_never_drops_visible_characters() {
        val raw = "پ) a - 3 = 4 ⟹ a = 7 (۰.۷۵) | چون تابع ثابت است h(100) = 4 (۰.۷۵)."
        val out = BidiFormatter.formatMixedPersianText(raw, true).replace(controls, "")
        assertTrue("list marker ')' must survive: $out", out.startsWith("پ)"))
    }

    @Test
    fun math_lessons_25_to_28_have_isolated_latin_runs() {
        val lessons = subjectLessonsInOrder("math", FlashcardAndQuizBank.allLessons)
        assertTrue("math must have at least 28 lessons", lessons.size >= 28)
        val bad = ArrayList<String>()
        var checked = 0
        for (l in lessons.subList(24, 28)) {
            val texts = buildList {
                add(l.whyStudentsStruggle)
                l.steps.forEach { add(it.simpleExplanation); add(it.memoryTrick) }
                l.workedExamples.forEach { add(it.question); add(it.stepByStepSolution) }
                addAll(l.goldenFormulas); addAll(l.keyPoints); addAll(l.examTraps)
            }
            for (t in texts) {
                if (t.isBlank()) continue
                val formatted = BidiFormatter.formatMixedPersianText(BidiFormatter.convertCaretsToSuperscripts(t), true)
                for (line in formatted.lines()) {
                    val plain = line.replace(controls, "")
                    if (plain.none { BidiFormatter.isPersianOrArabicLetterOrPunct(it) }) continue
                    if (BidiFormatter.isPredominantlyLtrFormulaOrEnglish(plain)) continue
                    if (BidiFormatter.isProsodyScansionOrLine(plain)) continue
                    checked++
                    var depth = 0
                    for (ch in line) {
                        when (ch) {
                            '\u2066', '\u202D', '\u202A' -> depth++
                            '\u2069', '\u202C' -> if (depth > 0) depth--
                            else -> if (depth == 0 && (ch in 'a'..'z' || ch in 'A'..'Z')) {
                                bad.add("${l.id}: $plain"); break
                            }
                        }
                    }
                }
            }
        }
        println("MathBidiRenderingTest: checked $checked mixed lines in math lessons 25-28: ${lessons.subList(24, 28).joinToString { it.id }}")
        assertTrue("Latin/math outside LTR isolate (${bad.size}):\n" + bad.take(6).joinToString("\n"), bad.isEmpty())
    }
}
