package com.example.data.curriculum

import org.junit.Assert.assertTrue
import org.junit.Test

/** «کلمه‌های تازه»: فرهنگ‌ها سالم‌اند، کارت‌ها فقط کلمهٔ به‌کاررفته در متن خودشان را نشان می‌دهند، و متن لایه دست نمی‌خورد. */
class SimpleGlossary1406Test {
    private fun emoji(s: String) = s.codePoints().anyMatch { it in 0x1F000..0x1FAFF || it in 0x2600..0x27BF || it == 0xFE0F || it == 0x200D }

    private fun lesson(id: String): ZeroLesson {
        val raw = FlashcardAndQuizBank.allLessons.firstOrNull { it.id == id } ?: com.example.data.catalog.OptionalLibrary1406.byId.getValue(id)
        return FlashcardAndQuizBank.getEnrichedLesson(raw)
    }

    @Test
    fun dictionariesAreWellFormed() {
        for ((name, terms) in SimpleGlossaryIndex1406.dicts) {
            val list = terms()
            val names = list.map { it.term }
            assertTrue("$name duplicate term", names.size == names.toSet().size)
            for (t in list) {
                assertTrue("$name ${t.term} empty", t.meaning.isNotBlank() && t.why.isNotBlank())
                assertTrue("$name ${t.term} has no source", t.source.isNotBlank() && t.sourceId.isNotBlank())
                t.match.forEach { assertTrue("$name ${t.term} short alt $it", SimpleGlossary1406.norm(it).trim('«', '»').length >= 2) }
                t.examples.forEach { assertTrue("$name ${t.term} example not one word", it.word.isNotBlank() && !it.word.trim().contains(' ')) }
                (listOf(t.term, t.meaning, t.why, t.confuse) + t.examples.flatMap { listOf(it.word, it.note) }).forEach { assertTrue("$name emoji", !emoji(it)) }
            }
        }
        SimpleGlossaryIndex1406.subjectDicts.values.flatten().forEach { d -> assertTrue(d, SimpleGlossaryIndex1406.dicts.any { it.first == d }) }
    }

    @Test
    fun everyCardListsOnlyWordsItUses() {
        for (id in SimpleLayer1406.allIds) {
            val l = lesson(id)
            val layer = SimpleLayer1406.forLesson(id)!!
            val txt = SimpleGlossary1406.norm(SimpleGlossary1406.layerText(layer))
            val entries = SimpleGlossary1406.forLesson(l)
            assertTrue(id, entries.map { it.term.term }.toSet().size == entries.size)
            // هر کلمه یا در متن خود کارت آمده یا در «یعنی چه؟» یکی از کلمه‌های همین کارت
            val withMeanings = txt + "\n" + SimpleGlossary1406.norm(entries.joinToString("\n") { it.term.meaning })
            entries.forEach { e -> assertTrue("$id ${e.term.term}", e.term.match.any { SimpleGlossary1406.norm(it) in withMeanings }) }
        }
    }

    @Test
    fun maryamTahaExplainsItsSourcedTajweedWords() {
        val terms = SimpleGlossary1406.forLesson(lesson("mid9-quran-11-maryam-taha")).map { it.term.term }
        listOf("استعلا", "همزه وصل").forEach { assertTrue("missing $it in $terms", it in terms) }
    }

    // ── قاعدهٔ کاربر: «چک کن با کتاب، از خودت هیچ چیزی رو ننویس» ──
    private val emojiRe = Regex("[\\x{1F000}-\\x{1FAFF}\\x{2600}-\\x{27BF}\\x{2B00}-\\x{2BFF}\\x{FE0F}\\x{200D}\\x{20E3}]")
    private fun canon(s: String) = SimpleGlossary1406.norm(emojiRe.replace(s, "").replace("**", "")).replace(Regex("\\s+"), " ").trim()

    /** همهٔ متن نمایشی یک درس (همان full_text در glossary_gen.py). */
    private fun fullText(l: ZeroLesson): String = (listOf(l.title, l.subtitle, l.whyStudentsStruggle) +
        l.steps.flatMap { listOf(it.title, it.simpleExplanation, it.visualDiagramText, it.memoryTrick) } + l.goldenFormulas +
        l.workedExamples.flatMap { listOf(it.question, it.stepByStepSolution, it.commonTrapAlert) } + l.miniCheck.explanation +
        l.keyPoints + l.examTraps + l.glossary.map { it.term + ": " + it.meaning }).joinToString("\n")

    @Test
    fun everyShownMeaningIsTakenFromItsSourceLesson() {
        val all by lazy { canon((FlashcardAndQuizBank.allLessons.map { runCatching { FlashcardAndQuizBank.getEnrichedLesson(it) }.getOrDefault(it) } +
            com.example.data.catalog.OptionalLibrary1406.byId.values +
            // since cb0d7c67 grades 1–9 («کتابخانهٔ اختیاری») are also in the main catalog, enriched above; the lessons' own raw
            // text (what this test read for them before) stays part of the app text too
            FlashcardAndQuizBank.allLessons)
            .joinToString("\n") { fullText(it) }) }
        var n = 0
        for ((name, terms) in SimpleGlossaryIndex1406.dicts) for (t in terms()) {
            // همان متنی که در dump آمده: درس‌های مسیر اصلی غنی‌شده، درس‌های کتابخانهٔ اختیاری (۷ تا ۹) خام
            val main = FlashcardAndQuizBank.allLessons.firstOrNull { it.id == t.sourceId }
            val src = if (main != null) runCatching { FlashcardAndQuizBank.getEnrichedLesson(main) }.getOrDefault(main)
                else com.example.data.catalog.OptionalLibrary1406.byId.getValue(t.sourceId)
            val ft = canon(fullText(src))
            // since AI Studio cb0d7c67 grades 1–9 are also in the main catalog (main != null, enriched copy checked above);
            // before cb0d7c67 such «کتابخانهٔ اختیاری» ids were checked against their raw lesson text, so that stays a valid source
            val opt = (listOfNotNull(com.example.data.catalog.OptionalLibrary1406.byId[t.sourceId]) +
                listOfNotNull(main)).joinToString("\n") { canon(fullText(it)) }
            assertTrue("$name ${t.term}: meaning not in source lesson ${t.sourceId}", canon(t.meaning) in ft || canon(t.meaning) in opt)
            assertTrue("$name ${t.term}: why is not the source line", t.why.startsWith("این کلمه در این درس آمده است: "))
            t.examples.forEach { e ->
                assertTrue("$name ${t.term}: example sentence not in lesson text", canon(e.note) in all)
                assertTrue("$name ${t.term}: example word not in its sentence", canon(e.word) in canon(e.note))
            }
            if (t.confuse.isNotBlank()) assertTrue("$name ${t.term}: confuse line not in lesson text", canon(t.confuse) in all)
            n++
        }
        assertTrue("no sourced terms", n > 0)
    }
}
