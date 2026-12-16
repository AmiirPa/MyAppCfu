package com.example.data.curriculum

import com.example.data.catalog.OptionalLibrary1406
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * درخواست کاربر (۱۴۰۵/۰۹/۲۵): هیچ واژه یا عبارت ترکی در برنامه نماند.
 * همهٔ درس‌ها (مسیر اصلی غنی‌شده + کتابخانهٔ اختیاری)، تمرین‌های درس، لایهٔ «خیلی ساده» و «کلمه‌های تازه» را می‌گردد:
 * «ترکی» (کلمهٔ جدا) یا هر واژهٔ ترکی tools/noturkish/lexicon.txt یا ترکی آذری با خط لاتین، شکست می‌خورد.
 * استثنا فقط اشاره‌های واقعی در tools/noturkish/allowlist.txt (مثل نویسنده «محمدرضا ترکی»، «لغات ترکی و مغولی»، شهریار).
 */
class NoTurkish1406Test {

    private val toolDir = listOf(File("../tools/noturkish"), File("tools/noturkish")).first { it.isDirectory }
    private val p = "\u0600-\u06FF"
    private val allowLines = File(toolDir, "allowlist.txt").readLines(Charsets.UTF_8)
    private val allowRegex = Regex(allowLines.filter { it.startsWith("R ") }.joinToString("|") { it.substring(2) })
    private val allowLiterals = allowLines.filter { it.startsWith("= ") }.map { it.substring(2) }
    private val lexicon = File(toolDir, "lexicon.txt").readLines(Charsets.UTF_8).map { it.trim() }.filter { it.isNotEmpty() }

    private val turki = Regex("(?<!همان )(?<!یک )(?:(?<![$p])ترکی(?![$p])|ترکی(?=\u200c))")
    private val lex = Regex(
        "(?<![$p\u200c])(?:" + lexicon.sortedByDescending { it.length }.joinToString("|") { Regex.escape(it) } + ")(?![$p\u200c])"
    )
    private val az = "əƏğĞıİşŞçÇöÖüÜ"
    private val latinAzeri = Regex(
        "(?<![A-Za-z$az])(?:[A-Za-z\\-]*[$az][A-Za-z$az\\-]*|(?i:imtahan|faiz|sual|cavab|ehtimal|idman|bilet|pasport|dostluq|amma))(?![A-Za-z$az])"
    )

    private fun hits(text: String): List<String> {
        var t = text
        allowLiterals.forEach { t = t.replace(it, " ") }
        t = allowRegex.replace(t, " ")
        return (turki.findAll(t) + lex.findAll(t) + latinAzeri.findAll(t)).map { m ->
            val a = maxOf(0, m.range.first - 40); val b = minOf(t.length, m.range.last + 40)
            "«${m.value}» … " + t.substring(a, b).replace('\n', ' ')
        }.toList()
    }

    private fun lessonTexts(l: ZeroLesson): List<String> =
        listOf(SimpleGlossary1406.lessonText(l), l.levelBadge, l.chapterTitle) + l.keyPoints + l.examTraps +
            l.glossary.flatMap { listOf(it.term, it.meaning) }

    @Test
    fun noTurkishInLessons() {
        val bad = mutableListOf<String>()
        val seen = HashSet<String>()
        val all = FlashcardAndQuizBank.allLessons.map { runCatching { FlashcardAndQuizBank.getEnrichedLesson(it) }.getOrDefault(it) } +
            OptionalLibrary1406.lessons
        all.forEach { l ->
            if (!seen.add(l.id)) return@forEach
            lessonTexts(l).forEach { txt -> hits(txt).forEach { bad += "${l.id}: $it" } }
            LessonPracticeBank1406.forLesson(l.id).forEach { q ->
                (listOf(q.question, q.explanation) + q.options).forEach { txt -> hits(txt).forEach { bad += "${l.id} practice ${q.number}: $it" } }
            }
        }
        assertTrue("${seen.size} lessons scanned", seen.size > 1000)
        assertTrue("Turkish left in lessons (${bad.size}):\n" + bad.take(40).joinToString("\n"), bad.isEmpty())
    }

    @Test
    fun noTurkishInSimpleLayer() {
        val bad = mutableListOf<String>()
        SimpleLayer1406.allIds.forEach { id ->
            val s = SimpleLayer1406.forLesson(id) ?: return@forEach
            hits(SimpleGlossary1406.layerText(s)).forEach { bad += "$id: $it" }
        }
        assertTrue("Turkish left in «خیلی ساده» (${bad.size}):\n" + bad.take(40).joinToString("\n"), bad.isEmpty())
    }

    @Test
    fun noTurkishInGlossary() {
        val bad = mutableListOf<String>()
        SimpleGlossaryIndex1406.dicts.forEach { (name, terms) ->
            terms().forEach { t ->
                (listOf(t.term, t.meaning, t.why, t.confuse, t.source) + t.match + t.examples.flatMap { listOf(it.word, it.note) })
                    .forEach { txt -> hits(txt).forEach { bad += "$name/${t.term}: $it" } }
            }
        }
        assertTrue("Turkish left in «کلمه‌های تازه» (${bad.size}):\n" + bad.take(40).joinToString("\n"), bad.isEmpty())
    }

    @Test
    fun allowListStillCoversRealMentions() {
        // نمونه‌های واقعی که باید بمانند (نام نویسنده، تاریخ ادبیات) با فهرست مجاز پوشیده می‌شوند و خطا نمی‌گیرند
        assertTrue(hits("نویسنده درس «محمدرضا ترکی» است.").isEmpty())
        assertTrue(hits("ورود لغات ترکی و مغولی به فارسی").isEmpty())
        // و یک پل ترکی واقعی پیدا می‌شود
        assertTrue(hits("به ترکی می‌گوییم «آلما» یعنی سیب.").isNotEmpty())
        assertTrue(hits("«Qarışdırma» یعنی «قاطی نکن».").isNotEmpty())
    }
}
