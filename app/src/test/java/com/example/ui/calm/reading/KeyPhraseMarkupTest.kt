package com.example.ui.calm.reading

import com.example.data.curriculum.FlashcardAndQuizBank
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** سازندهٔ هایلایت/زیرخط: نشانه‌های محتوا، RTL، چندسطری، بدون هم‌پوشانی، بدون هایلایت کل جمله، سقف تراکم. */
class KeyPhraseMarkupTest {

    private fun kinds(line: MarkedLine) = line.spans.map { line.text.substring(it.start, it.end) to it.kind }

    @Test
    fun markers_are_stripped_uniformly_and_content_is_unchanged() {
        val m = KeyPhraseMarkup.parse("در این درس **مسند** و ==نهاد== و __فعل__ را می‌شناسیم.")
        assertEquals("در این درس مسند و نهاد و فعل را می‌شناسیم.", m.text)
        // جملهٔ کوتاه زیر سقف تراکم (maxSpansFor) فقط یک نشانه نشان می‌دهد؛ هر سه نشانه باید یکسان «تأکید» خوانده شوند.
        val k = kinds(m)
        assertTrue(k.isNotEmpty() && k.size <= KeyPhraseMarkup.maxSpansFor(m.text.length))
        assertTrue(k.all { it.second == MarkKind.EMPHASIS && it.first in setOf("مسند", "نهاد", "فعل") })
        for (mk in listOf("**", "==", "__")) {
            val one = KeyPhraseMarkup.parse("در این درس ${mk}مسند$mk را می‌شناسیم.")
            assertEquals("در این درس مسند را می‌شناسیم.", one.text)
            assertEquals(listOf("مسند" to MarkKind.EMPHASIS), kinds(one))
        }
    }

    @Test
    fun unpaired_marker_is_left_as_text() {
        val m = KeyPhraseMarkup.parse("۲ ** ۳ یعنی توان")
        assertEquals("۲ ** ۳ یعنی توان", m.text)
    }

    @Test
    fun nested_markup_never_produces_highlight_inside_highlight() {
        val m = KeyPhraseMarkup.parse("تعریف: **واژهٔ ==وابسته== به هسته** در گروه اسمی می‌آید و نقش‌های گوناگون دارد.")
        assertNoOverlap(m)
        assertFalse(m.text.contains("==") || m.text.contains("**"))
    }

    @Test
    fun lead_in_kinds_definition_trap_rule() {
        assertEquals(MarkKind.DEFINITION, KeyPhraseMarkup.parse("• تشبیه: مانند کردن چیزی به چیز دیگر در صفتی مشترک").spans.first().kind)
        val trap = KeyPhraseMarkup.parse("⚠ دام: «است» همیشه فعل اسنادی نیست؛ گاهی به معنای «وجود دارد» است.")
        assertEquals(MarkKind.TRAP, trap.spans.first().kind)
        assertEquals("دام", trap.text.substring(trap.spans.first().start, trap.spans.first().end))
        assertEquals(MarkKind.RULE, KeyPhraseMarkup.parse("قاعده: فعل مجهول از صفت مفعولی + شدن ساخته می‌شود.").spans.first().kind)
    }

    @Test
    fun guillemet_terms_and_dates() {
        val m = KeyPhraseMarkup.parse("انقلاب مشروطه در سال ۱۲۸۵ هجری شمسی پیروز شد و «مجلس شورای ملی» تشکیل شد.")
        val k = kinds(m)
        assertTrue(k.toString(), k.any { it.first.startsWith("۱۲۸۵") && it.second == MarkKind.NUMBER_DATE })
        assertTrue(k.toString(), k.contains("مجلس شورای ملی" to MarkKind.TERM))
        // شمارهٔ فهرست در آغاز سطر عدد مهم نیست
        assertTrue(KeyPhraseMarkup.parse("۱) اسم را بشناس.").spans.none { it.kind == MarkKind.NUMBER_DATE })
    }

    @Test
    fun no_whole_sentence_highlight_long_emphasis_becomes_bold_only() {
        val m = KeyPhraseMarkup.parse("**این یک جملهٔ بلند است که نویسنده کل آن را پررنگ کرده تا مهم به نظر برسد**")
        assertEquals(1, m.spans.size)
        assertEquals(MarkKind.BOLD_ONLY, m.spans[0].kind)
    }

    @Test
    fun density_is_capped_per_paragraph() {
        val line = "«الف» و «ب» و «پ» و «ت» و «ث» و «ج» و «چ» همه اصطلاح‌اند."
        val m = KeyPhraseMarkup.parse(line)
        assertTrue(m.spans.count { it.kind != MarkKind.BOLD_ONLY } <= KeyPhraseMarkup.maxSpansFor(m.text.length))
    }

    @Test
    fun multi_line_underline_split_is_exact_and_rtl_independent() {
        // متن فارسی سه سطری؛ یک تعریف که از سطر ۰ تا ۲ ادامه دارد
        val spans = listOf(MarkSpan(5, 47, MarkKind.DEFINITION), MarkSpan(50, 55, MarkKind.TERM), MarkSpan(56, 60, MarkKind.TRAP))
        val segs = UnderlineSegments.split(spans, intArrayOf(0, 20, 40, 70))
        assertEquals(
            listOf(
                UnderlineSegment(0, 5, 20, MarkKind.DEFINITION),
                UnderlineSegment(1, 20, 40, MarkKind.DEFINITION),
                UnderlineSegment(2, 40, 47, MarkKind.DEFINITION),
                UnderlineSegment(2, 56, 60, MarkKind.TRAP)
            ),
            segs
        )
        // تکه‌ها روی هم نمی‌افتند و کل بازه را می‌پوشانند
        val covered = segs.filter { it.kind == MarkKind.DEFINITION }.sumOf { it.end - it.start }
        assertEquals(42, covered)
    }

    @Test
    fun all_lesson_lines_produce_valid_non_overlapping_capped_marks() {
        var lines = 0
        FlashcardAndQuizBank.allLessons.take(1500).forEach { l ->
            val texts = l.steps.flatMap { it.simpleExplanation.lines() } + l.keyPoints + l.examTraps
            texts.map { it.trim() }.filter { it.isNotEmpty() }.forEach { raw ->
                val m = KeyPhraseMarkup.parse(raw)
                assertNoOverlap(m)
                val visual = m.spans.filter { it.kind != MarkKind.BOLD_ONLY }
                assertTrue("${l.id}: too many marks in «${raw.take(60)}»", visual.size <= KeyPhraseMarkup.maxSpansFor(m.text.length))
                visual.forEach { sp ->
                    assertTrue("${l.id}: whole-sentence highlight «${raw.take(60)}»",
                        sp.length <= maxOf(14, (m.text.length * KeyPhraseMarkup.MAX_SPAN_FRACTION).toInt()))
                }
                lines++
            }
        }
        assertTrue(lines > 1000)
    }

    @Test
    fun meta_labels_are_not_terms_or_definitions() {
        val m = KeyPhraseMarkup.parse("«پایه – تألیفی»: الفبای عربی (همان فارسی منهای پ، چ، ژ، گ)، حرکت‌های کوتاه")
        assertTrue(m.spans.toString(), m.spans.none { m.text.substring(it.start, it.end).contains("تألیفی") })
        assertTrue(KeyPhraseMarkup.isMetaLabel("پایه – تألیفی"))
        assertTrue(KeyPhraseMarkup.isMetaLabel("«تمرینی»"))
        assertFalse(KeyPhraseMarkup.isMetaLabel("تشدید"))
        // تعریف واقعی دست نمی‌خورد
        assertEquals(MarkKind.DEFINITION, KeyPhraseMarkup.parse("تشبیه: مانند کردن").spans.first().kind)
    }

    private fun assertNoOverlap(m: MarkedLine) {
        m.spans.forEach { assertTrue(it.start >= 0 && it.end <= m.text.length && it.start < it.end) }
        for (i in m.spans.indices) for (j in i + 1 until m.spans.size) {
            assertFalse("overlap ${m.spans[i]} / ${m.spans[j]} in «${m.text}»", m.spans[i].overlaps(m.spans[j]))
        }
    }
}
