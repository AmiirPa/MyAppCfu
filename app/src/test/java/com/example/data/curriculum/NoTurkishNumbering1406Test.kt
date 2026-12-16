package com.example.data.curriculum

import com.example.data.catalog.OptionalLibrary1406
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * بعد از حذف خط‌های ترکی (که اغلب بند «۱)» فهرست «چهار کانال یادگیری» یا یک گام راه‌حل بودند)
 * هیچ فهرست شماره‌داری نباید از «۲)» شروع شود یا شماره جا بیندازد.
 * فقط شماره‌ها مرتب شده‌اند (tools/noturkish/renumber.py)؛ هیچ کلمه‌ای اضافه نشده.
 *  - فهرست بعد از «کانال یادگیری»: ۱) ۲) ۳) …
 *  - راه‌حل گام‌به‌گام مثال‌ها: خط‌های «۱.»، «۲.»، … پشت‌سرهم.
 */
class NoTurkishNumbering1406Test {

    private val digits = "۰۱۲۳۴۵۶۷۸۹"
    private fun toInt(s: String) = s.map { digits.indexOf(it) }.joinToString("").toInt()
    private val paren = Regex("(?:^|(?<=[\\s:؛]))([۰-۹]{1,2})\\)")
    private val lineDot = Regex("(?:^|(?<=\\n))[ \\t]*([۰-۹]{1,2})\\.\\s")

    /** فهرست «کانال یادگیری» در یک متن؛ null یعنی فهرست شماره‌دار ندارد. */
    fun channelLists(text: String): List<List<Int>> {
        val out = mutableListOf<List<Int>>()
        Regex("کانال(?:\u200cهای)? یادگیری").findAll(text).forEach { m ->
            var seg = text.substring(m.range.last + 1, minOf(text.length, m.range.last + 1 + 700))
            listOf("\n\n", "📖").forEach { stop -> seg.indexOf(stop).let { if (it >= 0) seg = seg.substring(0, it) } }
            val first = paren.find(seg) ?: return@forEach
            if (first.range.first > 100 || seg.substring(0, first.range.first).contains('•')) return@forEach
            out += paren.findAll(seg).map { toInt(it.groupValues[1]) }.toList()
        }
        return out
    }

    fun solutionNumbers(text: String): List<Int> = lineDot.findAll(text).map { toInt(it.groupValues[1]) }.toList()

    private fun consecutive(n: List<Int>) = n == (1..n.size).toList()

    @Test
    fun numberedListsHaveNoGapAfterTurkishCut() {
        val bad = mutableListOf<String>()
        val seen = HashSet<String>()
        var channel = 0
        var solutions = 0
        val all = FlashcardAndQuizBank.allLessons.map { runCatching { FlashcardAndQuizBank.getEnrichedLesson(it) }.getOrDefault(it) } +
            OptionalLibrary1406.lessons
        all.forEach { l ->
            if (!seen.add(l.id)) return@forEach
            val texts = l.steps.flatMap { listOf(it.simpleExplanation, it.visualDiagramText, it.memoryTrick) } + l.goldenFormulas
            texts.forEach { t ->
                channelLists(t).forEach { n -> channel++; if (!consecutive(n)) bad += "${l.id} کانال یادگیری: $n" }
            }
            l.workedExamples.forEach { w ->
                val n = solutionNumbers(w.stepByStepSolution)
                if (n.size >= 2) { solutions++; if (!consecutive(n)) bad += "${l.id} راه‌حل «${w.question.take(30)}»: $n" }
            }
        }
        assertTrue("$channel channel lists checked", channel >= 10)
        assertTrue("$solutions solutions checked", solutions > 1000)
        assertTrue("numbered lists with a gap (${bad.size}):\n" + bad.take(40).joinToString("\n"), bad.isEmpty())
    }

    @Test
    fun checkerSeesAGap() {
        assertEquals(listOf(listOf(2, 3, 4)), channelLists("🎵 چهار کانال یادگیری\n۲) فارسی ساده: الف\n۳) شکل: ب\n۴) ریتم: ج"))
        assertEquals(listOf(listOf(1, 2, 3)), channelLists("کانال یادگیری این درس: باقی. ۱) فارسی خیلی ساده: الف. ۲) شکل: ب. ۳) ریتم: ج"))
        assertTrue(channelLists("کانال یادگیری این درس:\n• داستان: «قصه» (۵۶) ریتم").isEmpty())
        assertEquals(listOf(2, 3, 4), solutionNumbers("\n۲. الف\n۳. ب\n۴. ج"))
        assertEquals(listOf(1, 2), solutionNumbers("۱. گام اول: ۱. سرزمین؛ ۲. جمعیت\n۲. گام دوم"))
    }
}
