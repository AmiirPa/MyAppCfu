package com.example.data.curriculum

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * «در کتاب نیست»: هر متن ردیابی‌نشدهٔ کامیت AI Studio (cb0d7c67، ردهٔ c در ممیزی) هنوز در درس هست
 * (چیزی پنهان یا حذف نشده) و برچسب دارد؛ درس‌های تألیفی کامل برچسب درس دارند.
 * فهرست: app/src/test/resources/notinbook/class_c_audit.tsv (از tools/notinbook/class_c_audit.tsv).
 */
class NotInBook1406Test {
    private data class Row(val lesson: String, val field: String, val file: String, val text: String)

    private fun rows(): List<Row> {
        val text = javaClass.classLoader!!.getResource("notinbook/class_c_audit.tsv")!!.readText(Charsets.UTF_8)
        return text.lineSequence().drop(1).filter { it.isNotBlank() }.map { ln ->
            val p = ln.split('\t')
            Row(p[0], p[1], p[2], p[3].replace("\\n", "\n").replace("\\t", "\t").replace("\\\\", "\\"))
        }.toList()
    }

    /** همهٔ متن‌های یک درس، همان‌طور که در داده هست. */
    private fun strings(l: ZeroLesson): List<String> =
        listOf(l.title, l.subtitle, l.whyStudentsStruggle, l.levelBadge, l.chapterTitle) +
            l.steps.flatMap { listOf(it.title, it.simpleExplanation, it.visualDiagramText, it.memoryTrick, it.legacyMemoryTrick) } +
            l.goldenFormulas + l.keyPoints + l.examTraps +
            l.workedExamples.flatMap { listOf(it.question, it.stepByStepSolution, it.commonTrapAlert) } +
            listOf(l.miniCheck.question, l.miniCheck.explanation) + l.miniCheck.options +
            l.glossary.flatMap { listOf(it.term, it.meaning) }

    private val raw: Map<String, ZeroLesson> by lazy {
        (PhiloMathBookIndex1406.lessons + Dini0Paye1406.lessons + English0Paye1406.lessons +
            GeographyZero1406.lessons + HistoryZero1406.lessons + SociologyZero1406.lessons).associateBy { it.id }
    }

    @Test
    fun auditListIsComplete() {
        val r = rows()
        // 433 ردهٔ c منهای ۲۸ برچسب رابط کاربری (نه متن درس) و ۲ متنِ اصلاح‌شده به متن خود درس، به‌علاوهٔ ۱ ردهٔ b با تغییر معنا
        assertEquals(404, r.size)
        assertEquals(8, NotInBook1406.lessonIds.size)
    }

    @Test
    fun everyClassCStringIsStillThereAndTagged() {
        val missing = mutableListOf<String>()
        val untagged = mutableListOf<String>()
        for (row in rows()) {
            if (row.field == "prereq") {
                val notes = PhiloMathBookIndex1406.prerequisites[row.lesson].orEmpty()
                val hit = notes.firstOrNull { it.second == row.text }
                if (hit == null) { missing += "${row.lesson} prereq «${row.text}»"; continue }
                if (!NotInBook1406.isTaggedNote(row.lesson, row.text) && !NotInBook1406.isLesson(hit.first)) untagged += "${row.lesson} prereq «${row.text}»"
                continue
            }
            val l = raw[row.lesson]
            if (l == null) { missing += "no lesson ${row.lesson}"; continue }
            val all = strings(l)
            if (all.none { it == row.text || it.contains(row.text) }) { missing += "${row.lesson} ${row.field} «${row.text.take(60)}»"; continue }
            if (!NotInBook1406.isLesson(row.lesson) && !NotInBook1406.isTagged(row.lesson, row.text)) untagged += "${row.lesson} ${row.field} «${row.text.take(60)}»"
        }
        assertTrue("class-c text missing (nothing may be removed): ${missing.size} e.g. ${missing.take(5)}", missing.isEmpty())
        assertTrue("class-c text without «در کتاب نیست»: ${untagged.size} e.g. ${untagged.take(5)}", untagged.isEmpty())
    }

    /** آنچه خواننده واقعاً نشان می‌دهد (درس غنی‌شده): هر جا متن برچسب‌دار دیده شود، برچسب هم پیدا می‌شود. */
    @Test
    fun enrichedLessonsStillShowTheTag() {
        val byId = FlashcardAndQuizBank.allLessons.associateBy { it.id }
        val notShown = mutableListOf<String>()
        for ((id, texts) in NotInBook1406.texts) {
            val base = byId[id] ?: raw[id]
            assertNotNull("tagged lesson $id is not in the catalog", base)
            val shown = strings(FlashcardAndQuizBank.getEnrichedLesson(base!!))
            for (t in texts) {
                val n = NotInBook1406.normalize(t)
                val hits = shown.filter { NotInBook1406.normalize(it).let { s -> s == n || s.contains(n) } }
                if (hits.isEmpty()) notShown += "$id «${t.take(40)}»"
                hits.forEach { s -> assertTrue("$id shows «${t.take(40)}» without its tag", NotInBook1406.isTagged(id, s)) }
            }
        }
        // حقه‌های حفظی که MnemonicPurge1406.display از پیش نشان نمی‌دهد (رفتار قبلی برنامه؛ متن در داده می‌ماند) فقط گزارش می‌شوند
        val hiddenTricks = NotInBook1406.texts.entries.sumOf { (id, ts) ->
            val l = byId[id] ?: raw[id] ?: return@sumOf 0
            ts.count { t -> l.steps.any { it.memoryTrick == t } && MnemonicPurge1406.display(t).isEmpty() }
        }
        println("tagged memory tricks not displayed by MnemonicPurge1406 (pre-existing rule): $hiddenTricks")
        // متنی که غنی‌سازی (مثلاً MnemonicQuality1406 → legacyMemoryTrick) جای دیگری گذاشته فقط گزارش می‌شود
        println("not-in-book texts not found in the enriched lesson: ${notShown.size} ${notShown.take(10)}")
        for (id in NotInBook1406.lessonIds) assertNotNull("lesson-level tag on missing lesson $id", byId[id])
    }

    @Test
    fun bookTextIsNotTagged() {
        // متن کتاب‌محور (درس‌های کتاب دهم) نباید برچسب بگیرد
        val book = PhiloMathBookIndex1406.lessons.filter { it.id.startsWith("eco-new-") || it.id.startsWith("phil1-") }
        assertTrue(book.isNotEmpty())
        for (l in book) {
            assertFalse(l.id, NotInBook1406.isLesson(l.id))
            for (s in l.steps) assertFalse("${l.id} «${s.title}»", NotInBook1406.isTagged(l.id, s.simpleExplanation))
        }
    }

    @Test
    fun labelIsPlainTextNoEmoji() {
        assertEquals("در کتاب نیست", NotInBook1406.LABEL)
        val emoji = NotInBook1406.LABEL.codePoints().anyMatch { it in 0x1F000..0x1FAFF || it in 0x2600..0x27BF || it == 0xFE0F }
        assertFalse(emoji)
        assertEquals("abc123", NotInBook1406.normalize("a b\u200cc ۱۲۳!"))
    }
}
