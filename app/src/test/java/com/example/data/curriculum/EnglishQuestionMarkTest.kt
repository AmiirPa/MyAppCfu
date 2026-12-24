package com.example.data.curriculum

import com.example.data.catalog.OptionalLibrary1406
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * جملهٔ پرسشیِ انگلیسی با «?» انگلیسی تمام می‌شود، نه «؟» فارسی (مثلاً «What is your name?»).
 * «؟» بعد از متن فارسی دست نمی‌خورد، و پرسش فارسی‌ای که با یک متغیر ریاضی یا گزینهٔ انگلیسی تمام می‌شود
 * («x؟»، «a یا an؟»، «گذشتهٔ go؟») هم فارسی است.
 *
 * قاعده (هم‌خوان با اسکریپتی که جایگزینی را انجام داد):
 *  متنِ درست پیش از «؟» (با رد شدن از فاصله، «…» و «.») باید به حرف لاتین ختم شود؛ دنبالهٔ لاتینِ پیوسته
 *  (حرف و رقم لاتین، فاصله، ' ’ - , … . /) پیش از آن با حرف بزرگ لاتین شروع شود، و یا
 *   (الف) دست‌کم دو واژهٔ لاتین داشته باشد و واژهٔ پیش از آن «یا» یا «برای» نباشد، یا
 *   (ب) کل پاره تا جداکنندهٔ قبلی (« » " سطر . ! ? ؟ ؛ : ( ) [ ] — | ;) بی‌حرف فارسی و دارای واژهٔ ۲+ حرفی باشد.
 */
class EnglishQuestionMarkTest {

    private val persian = Regex("[\u0600-\u06EF\u06FA-\u06FF\uFB50-\uFDFF\uFE70-\uFEFF]")
    private val runChars = ("abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789 '’-,…./").toSet()
    private val delims = "«»\"\n.!?؟؛:()[]—|;".toSet()
    private val latinWord = Regex("[A-Za-z][A-Za-z'’\\-]*")
    private val latinLetters = Regex("[A-Za-z]+")

    private fun isLatin(c: Char) = c in 'a'..'z' || c in 'A'..'Z'
    private fun isPersian(c: Char) = persian.matches(c.toString())

    private fun prevWord(s: String, from: Int): String {
        var k = from
        while (k >= 0 && (s[k] == ' ' || s[k] == '\u200c')) k--
        val e = k
        while (k >= 0 && (isPersian(s[k]) || s[k] == '\u200c')) k--
        return s.substring(k + 1, e + 1)
    }

    /** true وقتی «؟» در اندیس [i] پایان یک جملهٔ انگلیسی است و باید «?» باشد. */
    internal fun isEnglishQuestionMark(s: String, i: Int): Boolean {
        var j = i - 1
        while (j >= 0 && (s[j] == ' ' || s[j] == '…' || s[j] == '.')) j--
        if (j < 0 || !isLatin(s[j])) return false
        var k = j
        while (k >= 0 && s[k] in runChars) k--
        val run = s.substring(k + 1, j + 1).trimStart(' ', ',', '.', '\'', '’', '-', '…')
        if (run.isEmpty() || run[0] !in 'A'..'Z') return false
        if (latinWord.findAll(run).count() >= 2) return prevWord(s, k) !in setOf("یا", "برای")
        var m = j
        while (m >= 0 && s[m] !in delims) m--
        val seg = s.substring(m + 1, j + 1)
        if (persian.containsMatchIn(seg)) return false
        return latinLetters.findAll(seg).any { it.value.length >= 2 }
    }

    private fun offenders(label: String, text: String, out: MutableList<String>) {
        for (i in text.indices) {
            if (text[i] == '؟' && isEnglishQuestionMark(text, i)) {
                out.add("$label: …" + text.substring(maxOf(0, i - 40), i + 1))
            }
        }
    }

    @Test
    fun rule_flags_english_questions_and_keeps_persian_ones() {
        fun flagged(t: String) = t.indices.any { t[it] == '؟' && isEnglishQuestionMark(t, it) }
        assertTrue(flagged("جمله «What is your name؟» یعنی نام تو چیست؟"))
        assertTrue(flagged("به انگلیسی می‌پرسد What is wrong with you؟ یعنی چه شده"))
        assertTrue(flagged("ریتم «کجا؟ Where؟ کجا؟»"))
        assertTrue(flagged("سؤالش Can you…؟ است"))
        assertFalse(flagged("نام تو چیست؟"))
        assertFalse(flagged("۴x + ۲ = ۱۰ ؛ x؟"))
        assertFalse(flagged("مثال گام‌به‌گام: a یا an؟"))
        assertFalse(flagged("گذشتهٔ go؟"))
        assertFalse(flagged("کالای واسطه‌ای در GDP؟"))
        assertFalse(flagged("کدام کلمه فعل است: book, run, blue؟"))
        assertFalse(flagged("What is your name? یعنی نام تو چیست؟"))
    }

    @Test
    fun no_persian_question_mark_ends_an_english_sentence_in_lessons() {
        val errors = mutableListOf<String>()
        val lessons = (FlashcardAndQuizBank.allLessons + OptionalLibrary1406.lessons).distinctBy { it.id }
        lessons.forEach { l ->
            val p = "Lesson ${l.id}"
            offenders("$p title", l.title, errors)
            offenders("$p subtitle", l.subtitle, errors)
            offenders("$p why", l.whyStudentsStruggle, errors)
            l.steps.forEach { st ->
                offenders("$p step ${st.stepNumber} title", st.title, errors)
                offenders("$p step ${st.stepNumber} exp", st.simpleExplanation, errors)
                offenders("$p step ${st.stepNumber} diagram", st.visualDiagramText, errors)
                offenders("$p step ${st.stepNumber} trick", st.memoryTrick, errors)
            }
            l.goldenFormulas.forEach { offenders("$p formula", it, errors) }
            l.workedExamples.forEach { e ->
                offenders("$p example q", e.question, errors)
                offenders("$p example sol", e.stepByStepSolution, errors)
                offenders("$p example trap", e.commonTrapAlert, errors)
            }
            offenders("$p mini q", l.miniCheck.question, errors)
            l.miniCheck.options.forEach { offenders("$p mini opt", it, errors) }
            offenders("$p mini exp", l.miniCheck.explanation, errors)
            l.keyPoints.forEach { offenders("$p key", it, errors) }
            l.examTraps.forEach { offenders("$p trap", it, errors) }
            l.glossary.forEach { g -> offenders("$p glossary", g.term + " " + g.meaning, errors) }
        }
        SimpleLayer1406.allIds.forEach { id ->
            val s = SimpleLayer1406.forLesson(id) ?: return@forEach
            val texts = s.intro + s.ideas.flatMap { listOf(it.text, it.example) } + s.workedTitle + s.worked +
                s.remember + s.mistake + s.diagramTitle + s.diagram.flatMap { listOf(it.label, it.text) } +
                s.recall.flatMap { listOf(it.question, it.stem, it.answer) + it.options }
            texts.forEach { offenders("SimpleLayer $id", it, errors) }
        }
        LessonStepDepth1406.depth.forEach { (id, m) ->
            m.forEach { (title, text) ->
                offenders("StepDepth $id key", title, errors)
                offenders("StepDepth $id", text, errors)
            }
        }
        assertTrue(
            "Found ${errors.size} English sentences ending in Persian «؟» (use «?»):\n" + errors.take(40).joinToString("\n"),
            errors.isEmpty()
        )
    }
}
