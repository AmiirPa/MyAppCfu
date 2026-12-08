package ir.konkur.engine

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * v9 row 41 (the user's focus-screen screenshot 17:46: «تست کوتاه» / «۵ تست از درس امروز … ۳۰ ۰ دقیقه»): in the default
 * plan every block that holds tests or a lesson's reading names its lesson (book + «درس n») or its booklet question
 * range, never «درس امروز»; the test count fits the block's minutes at the subject's seconds-per-question standard.
 */
class V9Row41Test {
    private val GENERIC = listOf("درس امروز", "درس‌های امروز", "درسی که امروز")
    private val lessonRef = Regex("درس [۰-۹]+")
    private val qRange = Regex("سؤال [۰-۹]+ تا [۰-۹]+")

    @Test fun noGenericOrLessonlessBlocks() {
        val r = V5.plan
        val bad = mutableListOf<String>()
        var tests = 0; var gaps = 0
        for (b in r.blocks) {
            val texts = listOf(b.title, b.shortTitle, b.shortDetail) + b.portions.flatMap { listOf(it.title, it.detail) }
            texts.firstOrNull { t -> GENERIC.any { t.contains(it) } }?.let { bad += "${Fa.date(b.epochDay)} ${Fa.clock(b.start)} generic «$it»" }
            for (p in b.portions) {
                val isLessonTest = p.kind == TaskKind.TEST_TALIFI || (p.kind == TaskKind.DRILL && p.itemId.startsWith("gf:"))
                if (p.kind == TaskKind.DRILL && p.itemId.startsWith("gf:")) gaps++
                if (isLessonTest && p.lessonN != null) tests++
                // a gap-filler test must name its lesson (book + «درس n») and its pages
                if (p.itemId.startsWith("gf:") && p.kind == TaskKind.DRILL) {
                    if (p.lessonN == null || p.bookId == null || !lessonRef.containsMatchIn(p.title) || p.pageFrom == null) bad += "gap test without lesson: «${p.title}» «${p.detail}»"
                    if (!lessonRef.containsMatchIn(b.shortTitle)) bad += "gap test title «${b.shortTitle}»"
                }
                if (p.kind == TaskKind.TEST_TALIFI && p.lessonN != null && !lessonRef.containsMatchIn(p.detail)) bad += "talifi detail without lesson «${p.detail}»"
                if (p.kind == TaskKind.TEST_KONKUR && p.qFrom != null && !qRange.containsMatchIn(p.detail)) bad += "konkur slice without range «${p.detail}»"
                // count vs minutes at the subject's pace: solving fits the time, and the time is not mostly empty
                val n = p.tests ?: continue
                if (p.kind != TaskKind.TEST_TALIFI && p.kind != TaskKind.TEST_KONKUR && !(p.kind == TaskKind.DRILL && p.itemId.startsWith("gf:"))) continue
                val pace = p.perTest ?: V5.d.standards.pacingMinutes(p.subjectId)
                val solve = n * pace
                if (solve > p.minutes * 1.05 + 1) bad += "${n} tests × ${"%.2f".format(pace)}′ > ${p.minutes}′ «${p.title}»"
                if (p.minutes >= 15 && solve < p.minutes * 0.5) bad += "${n} tests in ${p.minutes}′ (pace ${"%.2f".format(pace)}′) «${p.title}»"
            }
        }
        println("ROW41 blocks ${r.blocks.size}, lesson tests $tests, gap tests $gaps, problems ${bad.size}: ${bad.take(10)}")
        assertTrue("generic / lesson-less / count≠time: ${bad.take(12)}", bad.isEmpty())
    }

    @Test fun gapFillerNamesLessonAndCountsByPace() {
        val d = V5.d
        val book = d.books.first { it.lessons.size >= 3 && it.subjectId == "history" }
        val l = book.lessons[2]
        val read = PlannedBlock(V5.start, 600, 645, book.subjectId, "x", listOf(Portion("rd:${book.id}:${l.n}:1", TaskKind.READ_TEXTBOOK, book.subjectId, "t", "d", 45, 0.5,
            bookId = book.id, lessonN = l.n)), 0, "", 1)
        for (start in 0 until 3) {
            val f = V7Day.filler(V5.start, 660 + start, 30, listOf(read), PlanSettings(), d)
            val p = f.portions.single()
            println("ROW41 filler: «${f.shortTitle}» «${p.detail}» tests ${p.tests}")
            assertTrue(f.shortTitle.contains("درس ${Fa.digits(l.n)}"))
            assertTrue(GENERIC.none { p.detail.contains(it) })
            if (p.kind == TaskKind.DRILL) {
                val pace = d.standards.pacingMinutes(book.subjectId)
                assertTrue("${p.tests} tests for 30′ at $pace′", (p.tests!! * pace) in 15.0..30.0)
                assertTrue(p.detail.contains("صفحه‌ی ${Fa.digits(l.startPage)} تا ${Fa.digits(l.endPage)}"))
            }
        }
        // no lesson known → never «tests of today's lesson»
        val none = V7Day.filler(V5.start, 662, 30, emptyList(), PlanSettings(), d)
        assertTrue(none.kind != TaskKind.DRILL && GENERIC.none { none.portions.single().detail.contains(it) })
    }
}
