package com.example.data.curriculum

import com.example.data.memorization.LessonMemo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * رمزهای تازهٔ معنادار (MeaningfulMnemonics1406): هر رمز به یک گامِ واقعی وصل است، رمزگشایی دارد،
 * روی صفحه همراه رمزگشایی‌اش دیده می‌شود، رمز قبلی در legacyMemoryTrick می‌ماند،
 * و هر کدِ نمایش‌داده‌شده در برنامه نشان می‌دهد چه چیزی را رمز می‌کند.
 */
class MeaningfulMnemonicsTest {

    private val bannedSimile = Regex("(?:^|\\s)(?:مثل|مثلِ|انگار|نامرئی|همچون)(?=\\s|$|[،؛])")

    @Test
    fun every_code_targets_an_existing_step_and_has_a_decode() {
        val byId = FlashcardAndQuizBank.allLessons.associateBy { it.id }
        var count = 0
        for ((lessonId, steps) in MeaningfulMnemonicsData1406.codes) {
            val lesson = byId[lessonId] ?: error("mnemonic for unknown lesson $lessonId")
            val titles = lesson.steps.map { MeaningfulMnemonics1406.titleKey(it.title) }.toSet()
            for ((title, code) in steps) {
                assertTrue("$lessonId has no step «$title»", MeaningfulMnemonics1406.titleKey(title) in titles)
                assertTrue("$lessonId «$title»: no decode", code.decode.isNotEmpty())
                if (code.kind != MeaningfulCodeKind.DATE) assertTrue("$lessonId «$title»: list/contrast needs ≥2 decode rows", code.decode.size >= 2)
                code.decode.forEach { (cue, fact) ->
                    assertTrue("$lessonId «$title»: blank decode row", cue.isNotBlank() && fact.isNotBlank())
                }
                val text = code.text
                assertTrue(text.startsWith(MeaningfulMnemonics1406.PREFIX))
                assertEquals("$lessonId «$title»: every decode row is shown", code.decode.size, text.lines().size - 1)
                assertTrue(MeaningfulMnemonics1406.isNewCode(text))
                assertTrue(MeaningfulMnemonics1406.hasDecode(text))
                assertFalse("$lessonId: url", text.contains("http"))
                assertFalse("$lessonId: underline markup", text.contains("<u>"))
                assertFalse("$lessonId: Arabic yeh/kaf", text.contains('ي') || text.contains('ك'))
                assertFalse("$lessonId: letter string", MnemonicPurge1406.isLetterString(text))
                assertFalse("$lessonId: simile", bannedSimile.containsMatchIn(text))
                assertTrue("$lessonId: source", code.source.isNotBlank())
                count++
            }
        }
        assertEquals(MeaningfulMnemonicsData1406.CODE_COUNT, count)
    }

    @Test
    fun new_codes_are_shown_with_decode_and_old_code_is_kept_in_legacy() {
        val byId = FlashcardAndQuizBank.allLessons.associateBy { it.id }
        for ((lessonId, steps) in MeaningfulMnemonicsData1406.codes) {
            val raw = byId.getValue(lessonId)
            val enriched = FlashcardAndQuizBank.getEnrichedLesson(raw)
            for ((title, code) in steps) {
                val key = MeaningfulMnemonics1406.titleKey(title)
                val i = raw.steps.indexOfFirst { MeaningfulMnemonics1406.titleKey(it.title) == key }
                val s = enriched.steps.first { MeaningfulMnemonics1406.titleKey(it.title) == key }
                assertEquals("$lessonId «$title»", code.text, s.memoryTrick)
                assertEquals("$lessonId «$title»: shown as is", code.text, MnemonicPurge1406.display(s.memoryTrick))
                val old = raw.steps[i].memoryTrick.trim()
                if (old.isNotEmpty()) assertTrue("$lessonId «$title»: old code kept in legacy", s.legacyMemoryTrick.isNotBlank())
            }
            // دوبار اعمال، همان نتیجه
            assertEquals(enriched, MnemonicPurge1406.apply(enriched))
        }
    }

    @Test
    fun every_shown_code_has_a_decode_mapping() {
        var shown = 0
        var fresh = 0
        for (raw in FlashcardAndQuizBank.allLessons) {
            val lesson = FlashcardAndQuizBank.getEnrichedLesson(raw)
            lesson.steps.forEach { s ->
                val d = MnemonicPurge1406.display(s.memoryTrick)
                if (d.isNotBlank()) {
                    shown++
                    if (MeaningfulMnemonics1406.isNewCode(d)) fresh++
                    assertTrue("${raw.id} «${s.title}»: shown code has no decode: ${d.take(120)}", MeaningfulMnemonics1406.hasDecode(d))
                    assertFalse("${raw.id}: templated chain shown: ${d.take(80)}", d.contains("زنجیرهٔ قفلی"))
                }
            }
            LessonMemo.groupsFor(raw, enrich = false).filter { it.title == "رمزهای حفظ" }.forEach { g ->
                g.items.forEach { assertTrue("memo ${raw.id}: ${it.detail.take(80)}", MeaningfulMnemonics1406.hasDecode(it.detail)) }
            }
        }
        FlashcardAndQuizBank.flashcardsBySubject.values.flatten().forEach { f ->
            val d = MnemonicPurge1406.display(f.memoryHook)
            if (d.isNotBlank()) assertTrue("flashcard ${f.id}: ${d.take(80)}", MeaningfulMnemonics1406.hasDecode(d))
        }
        println("MEANINGFUL_MNEMONICS codes=${MeaningfulMnemonicsData1406.CODE_COUNT} shownSteps=$shown newShown=$fresh")
        assertEquals(MeaningfulMnemonicsData1406.CODE_COUNT, fresh)
    }

    @Test
    fun old_meaningless_codes_stay_hidden() {
        listOf(
            "رمز «کذاالل»: کان، ذا، اذا، ال، لا",
            "زنجیرهٔ قفلی: تاریخ ⟵ تاریخ ایران ⟵ علمی ⟵ علم",
            "پایان ساسانیان و شروع دوره اسلامی؛ هجرت ۶۲۲، ظهور ۶۱۰!",
            "قفل معلمی ۱۴۰۶: هفته‌ای سه متن نوشتاری ۲۰ دقیقه‌ای."
        ).forEach { assertEquals("should be hidden: $it", "", MnemonicPurge1406.display(it)) }
        listOf(
            "«۲۲۴ آغاز، ۲۶۰ والرین، ۶۵۱ پایان».",
            "واجب: حتماً هست؛ ممتنع: حتماً نیست؛ ممکن: با علت هست.",
            "صغری = ری (عبدالعظیم) = عدالت‌خانه؛ کبری = قم = دارالشورا."
        ).forEach { assertTrue("should be shown: $it", MnemonicPurge1406.display(it).isNotBlank()) }
    }
}
