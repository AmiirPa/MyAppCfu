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
                assertTrue("$name ${t.term} empty", t.meaning.isNotBlank() && t.why.isNotBlank() && t.examples.isNotEmpty())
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
    fun maryamTahaExplainsItsTajweedWords() {
        val terms = SimpleGlossary1406.forLesson(lesson("mid9-quran-11-maryam-taha")).map { it.term.term }
        listOf("ادغام", "استعلا", "همزه وصل", "وصل", "غنه").forEach { assertTrue("missing $it in $terms", it in terms) }
    }
}
