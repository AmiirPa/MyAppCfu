package com.example.ui.learn

import com.example.data.curriculum.ArabicBookIndex1406
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.ZeroLesson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * «همهٔ صیغه‌ها»: هر رشتهٔ نمایشی باید عیناً در متن درسِ منبعش (که کنارش ثبت است) وجود داشته باشد؛ هیچ کلمهٔ تألیفی.
 * متن درس = همهٔ فیلدهای متنی درس خام (عنوان، گام‌ها، فرمول‌ها، مثال‌ها، نکته‌ها، واژه‌نامه).
 */
class SighaOverviewSourceTest {

    private fun raw(id: String): ZeroLesson = ArabicBookIndex1406.lessons.first { it.id == id }

    private fun text(l: ZeroLesson): String = buildString {
        append(l.title).append('\n').append(l.subtitle).append('\n').append(l.whyStudentsStruggle).append('\n')
        l.steps.forEach { append(it.title).append('\n').append(it.simpleExplanation).append('\n').append(it.visualDiagramText).append('\n').append(it.memoryTrick).append('\n') }
        l.goldenFormulas.forEach { append(it).append('\n') }
        l.workedExamples.forEach { append(it.question).append('\n').append(it.stepByStepSolution).append('\n').append(it.commonTrapAlert).append('\n') }
        l.keyPoints.forEach { append(it).append('\n') }
        l.examTraps.forEach { append(it).append('\n') }
        l.glossary.forEach { append(it.term).append('\n').append(it.meaning).append('\n') }
    }

    private val cache = HashMap<String, String>()
    private fun src(id: String) = cache.getOrPut(id) { text(raw(id)) }

    private fun check(s: String, id: String, what: String, bad: MutableList<String>) {
        if (s !in src(id)) bad += "$what «$s» not in $id"
    }

    @Test
    fun every_shown_string_is_in_its_source_lesson() {
        val bad = ArrayList<String>()
        val d = SighaOverviewData
        listOf(d.what, d.count, d.g_speaker, d.g_speaker_fa, d.g_listener, d.g_listener_fa, d.g_absent, d.g_absent_fa)
            .forEach { check(it.text, it.src, "header", bad) }
        for (t in d.tables) {
            check(t.title.text, t.title.src, "title", bad)
            check(t.sense.text, t.sense.src, "sense", bad)
            check(t.key.text, t.key.src, "key", bad)
            check(t.stem, t.src, "stem", bad)
            for (r in t.rows) {
                check(r.pronoun, t.src, "pronoun", bad)
                r.from?.let { check(it, t.src, "from", bad) }
                check(r.form, t.src, "form", bad)
                r.meaning?.let { check(it, t.src, "meaning", bad) }
                // ضمیر و صیغه در یک سطر از متن درس کنار هم آمده‌اند (هیچ جفت‌سازی تألیفی)
                if (t.tense != SighaTense.NAHY) {
                    val line = src(t.src).lines().firstOrNull { it.contains(r.pronoun) && it.contains(r.form) }
                    if (line == null) bad += "row ${r.pronoun} / ${r.form}: not on one line of ${t.src}"
                } else {
                    val line = src(t.src).lines().firstOrNull { it.contains(r.from!! + " ← " + r.form) }
                    if (line == null) bad += "nahy ${r.from} ← ${r.form}: not in ${t.src}"
                }
            }
        }
        for (n in d.names) {
            check(n.persian, SighaOverviewData.NAMES_SRC, "name", bad)
            check(n.book, SighaOverviewData.NAMES_SRC, "book name", bad)
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    @Test
    fun shape_of_the_tables() {
        val t = SighaOverviewData.tables.associateBy { it.tense }
        assertEquals(setOf(SighaTense.MAZI, SighaTense.MOZARE, SighaTense.AMR, SighaTense.NAHY), t.keys)
        // ماضی و مضارع: ۱۳ سطر (أَنْتُما برای مذکر و مؤنث یک سطر است) = ۱۴ صیغه
        assertEquals(SighaSlot.values().toSet(), t.getValue(SighaTense.MAZI).rows.map { it.slot }.toSet())
        assertEquals(SighaSlot.values().toSet(), t.getValue(SighaTense.MOZARE).rows.map { it.slot }.toSet())
        // امر و نهی: فقط پنج صیغهٔ مخاطب
        for (k in listOf(SighaTense.AMR, SighaTense.NAHY)) assertTrue(t.getValue(k).rows.all { it.slot.group == 1 } && t.getValue(k).rows.size == 5)
        assertEquals(SighaSlot.values().toSet(), SighaOverviewData.names.map { it.slot }.toSet())
        // هر سطر یک صیغهٔ کامل است و رنگ حرف اول/پایان روی ریشهٔ همان جدول پیدا می‌شود
        for (tb in SighaOverviewData.tables) for (r in tb.rows) assertTrue("${r.form} has no stem ${tb.stem}", r.form.contains(tb.stem))
    }

    @Test
    fun attached_lessons_exist_and_source_lessons_are_the_live_ones() {
        val live = FlashcardAndQuizBank.allLessons.associateBy { it.id }
        for (id in SighaOverview.lessonIds) {
            val l = live[id] ?: com.example.data.catalog.OptionalLibrary1406.byId[id]
            assertNotNull("lesson $id not found", l)
        }
        // درس منبع همان درسی است که برنامه نشان می‌دهد (اولین شناسهٔ دیده‌شده برنده است: نمایهٔ v7 عربی)
        val srcIds = (SighaOverviewData.tables.flatMap { listOf(it.src, it.title.src, it.sense.src, it.key.src) } + SighaOverviewData.NAMES_SRC).toSet()
        for (id in srcIds) {
            val shown = FlashcardAndQuizBank.allLessons.first { it.id == id }
            fun n(x: String) = x.replace('ي', 'ی').replace('ك', 'ک')
            assertEquals("source $id differs from the lesson the app shows", raw(id).steps.map { n(it.simpleExplanation) }, shown.steps.map { n(it.simpleExplanation) })
        }
        assertTrue(SighaOverview.appliesTo("arabic0-00-paye-08-mozare"))
        assertTrue(!SighaOverview.appliesTo("arabic0-00-paye-06-zamir"))
    }
}
