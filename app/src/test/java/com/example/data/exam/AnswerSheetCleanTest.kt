package com.example.data.exam

import com.example.data.curriculum.KonkoorPastExamsArchive
import com.example.data.curriculum.QuizQuestionItem
import com.example.data.curriculum.WrittenContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * پاسخ‌نامهٔ تمیز: هیچ پیوند خامی در متن نمایشی سؤال، گزینه، راه حل، نکته و منبع نیست؛ داده دست نمی‌خورد.
 */
class AnswerSheetCleanTest {

    private val allQuestions: List<QuizQuestionItem> by lazy {
        val past = runCatching { (KonkoorPastExamsArchive.examPapers + KonkoorPastExamsArchive.standaloneYearlyAllSubjectsPapers).flatMap { it.questions } }.getOrDefault(emptyList())
        (WrittenContent.allWrittenQuestions + ExamCatalog1406.allRealPapers.flatMap { it.questions } + past)
            .distinctBy { Triple(it.id, it.questionText, it.zeroLevelSolution) }
    }

    private fun rendered(q: QuizQuestionItem): List<String> {
        val sheet = AnswerSheetParser.parse(q.zeroLevelSolution, q.shortcutTechnique, q.correctOptionIndex)
        return listOf(QuestionDisplayText.forQuestion(q.id, q.questionText).text) +
            q.options.map { SourceText.strip(it) } +
            sheet.steps + listOfNotNull(sheet.note, sheet.tip, sheet.source)
    }

    @Test
    fun noRenderedTextContainsAUrl_inAnyBank() {
        var rawUrls = 0
        var questionsWithUrl = 0
        val bad = ArrayList<String>()
        for (q in allQuestions) {
            val raw = listOf(q.questionText, q.zeroLevelSolution, q.shortcutTechnique) + q.options
            val n = raw.sumOf { SourceText.countUrls(it) }
            rawUrls += n
            if (n > 0) questionsWithUrl++
            rendered(q).filter { it.contains("http", ignoreCase = true) || it.contains("www.") || SourceText.containsUrl(it) }
                .forEach { bad.add("${q.id}: ${it.take(140)}") }
        }
        println("ANSWER_SHEET_URLS questions=${allQuestions.size} withUrl=$questionsWithUrl urlsStripped=$rawUrls")
        assertTrue("expected the banks to carry source links", rawUrls > 0)
        assertEquals("raw URLs in rendered text:\n" + bad.take(20).joinToString("\n"), 0, bad.size)
    }

    @Test
    fun nahaeeAndExamSourceLabels_haveNoUrl() {
        for (p in NahaeeRealPapers1406.papers) {
            assertFalse(SourceText.strip(p.sourceNote).contains("http"))
            p.questions.forEach { q -> q.parts.forEach { assertFalse(SourceText.containsUrl(SourceText.strip(it.modelAnswer))) } }
        }
        for (s in ExamCatalog1406.sets) {
            val label = SourceText.strip(s.sourceNote)
            assertFalse("${s.id}: $label", SourceText.containsUrl(label))
            assertTrue("${s.id}: label emptied", label.isNotBlank())
        }
    }

    @Test
    fun screenshotQuestion_becomesTidySheet() {
        val q = allQuestions.first { it.id == "q_real_1402_dey_fill_math_001" }
        val sheet = AnswerSheetParser.parse(q.zeroLevelSolution, q.shortcutTechnique, q.correctOptionIndex)
        assertEquals(4, sheet.correctNumber)
        assertNull("«کلید رسمی: گزینهٔ ۴» repeats the answer and must not be shown", sheet.tip)
        assertTrue("steps: ${sheet.steps}", sheet.steps.size >= 3)
        assertEquals("منبع: کنکور سراسری انسانی دی ۱۴۰۱ (نوبت اول ۱۴۰۲)، دفترچهٔ ۱، سؤال ۱ · کلید اولیهٔ رسمی سنجش", sheet.source)
        assertTrue(sheet.sourceUrls.contains("https://dl.aligebra.com/PACKAGES/31/558/1.pdf"))
        assertFalse(sheet.steps.any { it.startsWith("پاسخ:") })
        // شکل واقعی دارد: توصیف متنی از صورت سؤال برداشته و به contentDescription می‌رود
        val stem = QuestionDisplayText.forQuestion(q.id, q.questionText)
        assertFalse(stem.text.contains("توصیف شکل"))
        assertNotNull(stem.figureDescription)
        assertTrue(q.questionText.contains("توصیف شکل")) // داده دست نخورده است
    }

    @Test
    fun strip_removesDanglingFragments() {
        assertEquals(
            "پاسخ: گزینهٔ ۴ (کلید اولیهٔ رسمی سنجش).",
            SourceText.strip("پاسخ: گزینهٔ ۴ (کلید اولیهٔ رسمی سنجش — https://dl.aligebra.com/PACKAGES/31/558/3.pdf).")
        )
        assertEquals(
            "دفترچه‌های رسمی 321A/322A تیر ۱۴۰۳ و کلید رسمی سنجش",
            SourceText.strip("دفترچه‌های رسمی 321A/322A تیر ۱۴۰۳ (dl.aligebra.com/PACKAGES/31/562) و کلید رسمی سنجش")
        )
        val plain = "متن بدون پیوند (A ∩ B)."
        assertEquals(plain, SourceText.strip(plain))
    }

    @Test
    fun answerSplitsIntoShortSteps_andKeepsDecimalsAndAbbreviations() {
        val s = AnswerSheetParser.splitSentences("در سال ۱۶ هـ.ق. تیسفون فتح شد. عدد ۰.۵ است. پایان")
        assertEquals(listOf("در سال ۱۶ هـ.ق. تیسفون فتح شد.", "عدد ۰.۵ است.", "پایان"), s)
    }

    @Test
    fun vennFigures_pointToRealQuestions_andLabelsSitInTheirCircles() {
        val ids = allQuestions.mapTo(HashSet()) { it.id }
        for (spec in VennFigures1406.all) {
            assertTrue("${spec.questionId} not in bank", spec.questionId in ids)
            spec.circles.forEachIndexed { i, c ->
                val m = VennFigures1406.maskAt(spec, c.labelX, c.labelY)
                assertTrue("${spec.questionId} label ${c.label}", m and (1 shl i) != 0)
            }
            // هر ناحیهٔ هاشوری واقعاً نقطه‌ای در کادر دارد
            for (mask in spec.shaded) {
                var found = false
                var x = 10f
                while (x < VennFigures1406.WIDTH - 10f && !found) {
                    var y = 10f
                    while (y < VennFigures1406.HEIGHT - 10f && !found) {
                        if (VennFigures1406.maskAt(spec, x, y) == mask) found = true
                        y += 2f
                    }
                    x += 2f
                }
                assertTrue("${spec.questionId}: empty shaded region $mask", found)
            }
        }
    }
}
