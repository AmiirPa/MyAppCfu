package com.example.data.curriculum

import com.example.ui.calm.splitDetailedPart
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * writing-declutter: (۱) هیچ جملهٔ داربستی برنامه (غیر کتاب) در یک درس بیش از یک بار پیدا نیست؛
 * (۲) هر خط متن گام هنوز در درس هست (پیدا، پشت «بیشتر»، یا یک بار در «راهنمای خواندن درس»).
 * «پیدا» = عنوان گام + متن اصلی + «راه حل» + «تمرینی» (همان چیزی که بی‌لمس دیده می‌شود).
 */
class LessonDeclutter1406Test {

    private val sentenceSplit = Regex("(?<=[.!؟?])\\s+")
    private val linkTail = Regex("\\s*(←\\s*(اگر بلد نیستی:\\s*)?«?پایه از صفر[^\\n]*|\\(اگر نیاز داری:\\s*«[^»\\n]+»\\))\\s*$")

    private data class Lv(val id: String, val raws: List<String>, val titles: List<String>, val views: List<LessonDeclutter1406.StepView>)

    private val lessons: List<Lv> by lazy {
        LessonDeclutter1406.enabled = true
        FlashcardAndQuizBank.allLessons.map { raw ->
            val l = runCatching { FlashcardAndQuizBank.getEnrichedLesson(raw) }.getOrDefault(raw)
            val steps = l.steps.filter { it.title.isNotBlank() || it.simpleExplanation.isNotBlank() }
            val raws = steps.map { splitDetailedPart(it.simpleExplanation).first }
            Lv(l.id, raws, steps.map { LessonDeclutter1406.stepTitle(it.title) }, LessonDeclutter1406.forLesson(raws))
        }
    }

    private fun sentences(text: String): List<String> =
        text.split('\n').flatMap { ln -> ln.trim().split(sentenceSplit) }.map { it.trim() }.filter { it.length >= 15 }

    private fun visibleSentences(lv: Lv): List<String> =
        lv.titles.flatMap { sentences(it) } + lv.views.flatMap { v -> sentences(v.core) + sentences(v.example) + sentences(v.practice) }

    @Test
    fun noScaffoldSentenceVisibleTwiceInALesson() {
        val all = lessons.map { it.id to visibleSentences(it) }
        // جمله‌هایی که در دست‌کم ۲۵ درس پیدا هستند = کلیشه؛ در یک درس فقط یک بار
        val crossCount = HashMap<String, Int>()
        all.forEach { (_, ss) -> ss.toSet().forEach { crossCount[it] = (crossCount[it] ?: 0) + 1 } }
        val scaffoldMarkers = LessonDeclutter1406.FoldHeads + LessonDeclutter1406.FoldLinePrefixes +
            LessonDeclutter1406.StockLines + LessonDeclutter1406.TailSentence + LessonDeclutter1406.DropHeads
        val bad = ArrayList<String>()
        all.forEach { (id, ss) ->
            val counts = ss.groupingBy { it }.eachCount()
            counts.forEach { (s, n) ->
                if (n > 1 && (crossCount[s] ?: 0) >= 25) bad += "$id ×$n: $s"
            }
            // داربست شناخته‌شده اصلاً نباید پیدا باشد (جای آن «بیشتر» یا «راهنمای خواندن درس» است)
            ss.forEach { s -> if (scaffoldMarkers.any { m -> s == m || (m.length >= 15 && s.contains(m)) }) bad += "$id visible scaffold: $s" }
            // پیوند پیش‌نیاز تکراری آخر خط: در یک درس فقط یک بار
            val links = lessons.first { it.id == id }.views.flatMap { v -> v.core.split('\n') }
                .mapNotNull { linkTail.find(it)?.value?.trim() }
            links.groupingBy { it }.eachCount().filter { it.value > 1 }.forEach { (k, n) -> bad += "$id link ×$n: $k" }
        }
        assertTrue("visible repeated scaffolding (${bad.size}):\n" + bad.take(40).joinToString("\n"), bad.isEmpty())
    }

    @Test
    fun foldedTextStaysReachable() {
        val missing = ArrayList<String>()
        val guide = LessonDeclutter1406.StockDropped.joinToString("\n")
        lessons.forEach { lv ->
            val reach = buildString {
                lv.views.forEach { v ->
                    append(v.core).append('\n').append(v.example).append('\n').append(v.practice).append('\n')
                    v.more.forEach { append(it.heading).append('\n').append(it.body).append('\n') }
                }
            }
            val linksInLesson = HashSet<String>()
            lv.raws.forEach { raw ->
                raw.split('\n').forEach { line0 ->
                    var line = line0.replace(LessonDeclutter1406.TailSentence, "").trim()
                    if (line.isEmpty()) return@forEach
                    linkTail.find(line)?.let { m -> linksInLesson += m.value.trim(); line = line.substring(0, m.range.first).trim() }
                    if (line.isEmpty()) return@forEach
                    val head = LessonDeclutter1406.headOf(line)
                    val isHead = head in LessonDeclutter1406.FoldHeads || head in LessonDeclutter1406.DropHeads ||
                        head == LessonDeclutter1406.ExampleHead || head == LessonDeclutter1406.PracticeHead
                    if (!isHead && !reach.contains(line) && !guide.contains(line)) missing += "${lv.id}: $line"
                }
            }
            linksInLesson.forEach { k -> if (!reach.contains(k)) missing += "${lv.id} link: $k" }
        }
        // راهنما: هر کلیشهٔ برداشته‌شده یک بار
        LessonDeclutter1406.StockLines.forEach { assertTrue(it, guide.contains(it)) }
        assertTrue(guide.contains(LessonDeclutter1406.TailSentence))
        assertTrue("unreachable step text (${missing.size}):\n" + missing.take(40).joinToString("\n"), missing.isEmpty())
    }

    @Test
    fun offMeansUnchanged() {
        LessonDeclutter1406.enabled = false
        try {
            val raw = "• الف\n\n🎵 چهار کانال یادگیری این درس:\n• ب"
            val v = LessonDeclutter1406.step(raw)
            assertTrue(v.core == raw && v.more.isEmpty())
            assertTrue(LessonDeclutter1406.stepTitle("اول این‌ها رو بلد باش") == "اول این‌ها رو بلد باش")
        } finally {
            LessonDeclutter1406.enabled = true
        }
    }
}
