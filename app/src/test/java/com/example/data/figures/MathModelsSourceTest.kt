package com.example.data.figures

import com.example.data.curriculum.FlashcardAndQuizBank
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/**
 * «مدل‌های شکل آموزشی»: هر شکل فقط عددهای خود درس را نشان می‌دهد.
 * - هر جملهٔ evidence و عنوان، عینِ متن همان گام در درس غنی‌شده است (همان متنی که خواننده نشان می‌دهد)
 * - هر عددی که مدل می‌نویسد (tokens) در جمله‌های evidence هست
 * - مدل‌ها از نظر درونی سالم‌اند (جمع گروه‌ها، پرش‌ها روی محور، ...)
 */
class MathModelsSourceTest {

    private val lessonsById by lazy {
        val opt = com.example.data.catalog.OptionalLibrary1406
        val optBySource = opt.lessons.associateBy { opt.sourceIdOf(it.id) ?: it.id }
        optBySource + FlashcardAndQuizBank.allLessons.associateBy { it.id }
    }

    private fun stepText(lessonId: String, afterStep: Int): String? {
        val raw = lessonsById[lessonId] ?: return null
        val l = FlashcardAndQuizBank.getEnrichedLesson(raw)
        val st = l.steps.getOrNull(afterStep - 1) ?: return null
        return listOf(st.title, st.simpleExplanation, st.visualDiagramText).joinToString("\n")
    }

    @Test
    fun idsUniqueAndEnoughFigures() {
        val all = MathModelRegistry.all
        val dup = all.groupBy { it.id }.filterValues { it.size > 1 }.keys
        assertTrue("شناسهٔ تکراری: $dup", dup.isEmpty())
        val lessons = all.map { it.lessonId }.toSet()
        println("math-models: ${all.size} figures, ${all.sumOf { it.models.size }} models, ${lessons.size} lessons")
        assertTrue("دست‌کم ۱۲ درس", lessons.size >= 12)
        assertTrue("همهٔ ۱۱ نوع مدل به کار رفته", all.flatMap { f -> f.models.map { it::class } }.toSet().size >= 11)
    }

    @Test
    fun evidenceAndTitleAreVerbatimLessonText() {
        val problems = mutableListOf<String>()
        MathModelRegistry.all.forEach { f ->
            val text = stepText(f.lessonId, f.afterStep)
            if (text == null) { problems += "${f.id}: درس ${f.lessonId} یا گام ${f.afterStep} پیدا نشد"; return@forEach }
            (f.evidence + f.title).forEach { e -> if (e !in text) problems += "${f.id}: در متن گام نیست: «$e»" }
        }
        if (problems.isNotEmpty()) fail(problems.joinToString("\n"))
    }

    @Test
    fun everyDrawnNumberComesFromEvidence() {
        val problems = mutableListOf<String>()
        MathModelRegistry.all.forEach { f ->
            val ev = f.evidence.joinToString("\n")
            if (f.models.isEmpty()) problems += "${f.id}: بدون مدل"
            f.models.forEach { m ->
                m.problem()?.let { problems += "${f.id} ${m.label}: $it" }
                m.tokens().forEach { t -> if (t !in ev) problems += "${f.id} ${m.label}: «$t» در جمله‌های منبع نیست" }
                // عددها و کسرهای برچسب دکمه (مثل «۳ × ۴»، «نوار: ۳/۷ و ۲/۷») هم باید در جمله‌های منبع باشند
                m.chipLabel?.let { c ->
                    Regex("[−]?[۰-۹]+(?:[/٫][۰-۹]+)?").findAll(c).map { it.value }.forEach { t ->
                        if (t !in ev) problems += "${f.id}: عدد «$t» برچسب دکمهٔ «$c» در جمله‌های منبع نیست"
                    }
                }
            }
        }
        if (problems.isNotEmpty()) fail(problems.joinToString("\n"))
    }

    @Test
    fun numbersMatchTheArithmeticOfTheLesson() {
        // نمونه‌های کلیدی: عددهای مدل با جملهٔ درس یکی است
        fun fig(id: String) = MathModelRegistry.all.first { it.id == id }
        val add = fig("mm-m01-s1-add").models.filterIsInstance<MathModel.NumberLine>().single()
        assertTrue(add.start == 3 && add.end == 5)
        val sub = fig("mm-m01-s3-13minus7").models.filterIsInstance<MathModel.NumberLine>()
        assertTrue(sub.all { it.start == 13 && it.end == 6 })
        val div = fig("mm-m03-s3-13div4").models.filterIsInstance<MathModel.EqualGroups>().single()
        assertTrue(div.total == 13 && div.each == 3 && div.extra == 1)
        val neg = fig("mm-m04-s2-add").models.filterIsInstance<MathModel.NumberLine>().map { it.end }
        assertTrue(neg == listOf(2, -2, -7))
        val tape = fig("mm-m10-s3-2to3to4").models.filterIsInstance<MathModel.Tape>().single()
        assertTrue(tape.total == 36 && tape.shares.map { it * tape.unit } == listOf(8, 12, 16))
        val bt = fig("mm-e2m04-s1-234").models.filterIsInstance<MathModel.BaseTen>().single()
        assertTrue(bt.numbers.single().value == 234)
    }

    @Test
    fun noEmojiInAnyLabel() {
        val emoji = Regex("[\\x{1F300}-\\x{1FAFF}\\x{2600}-\\x{27BF}]")
        val bad = MathModelRegistry.all.flatMap { f ->
            (listOf(f.title) + f.models.flatMap { m -> listOf(m.label, m.describe()) + m.tokens() }).filter { emoji.containsMatchIn(it) }.map { "${f.id}: $it" }
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }
}
