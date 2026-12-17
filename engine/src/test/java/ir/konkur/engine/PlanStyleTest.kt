package ir.konkur.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * MyAppCfu «مدل برنامه» (the user 2026-12-11): پومودورو ۲۵/۵، بلوکی ۵۰/۱۰، عمیق ۹۰/۲۰، مرور و آزمون (each test and its analysis
 * back to back), سبک (lighter load). For every style, over whole plans of three profiles: no overlap, every session inside its
 * study window and on the 5-minute grid, sessions and breaks of the style's lengths, a test and its analysis back to back,
 * minutes = Σ portion minutes, breakAfter = the real gap (V9InvariantsTest I7), no 1–4 minute break and a 0 gap only before an
 * analysis / after a mock (PlannerV2Test.breaksAreNeverTiny), placed minutes ≤ the day's budget (I1).
 */
object StylePlans {
    private val cache = HashMap<Pair<String, PlanStyle>, Pair<PlanResult, PlanInput>>()
    private fun inputs(): Map<String, PlanInput> = mapOf(
        "medium" to PlanInput(TestData.profile(Level.MEDIUM), Plans.settings, Plans.start),
        "userSoldier" to PlanInput(TestData.sampleUser(Preset.SOLDIER_TEACHER), Plans.settings, Plans.start),
        "v5hours" to V5.input.copy(settings = V5.input.settings.copy(dailyMinutes = List(7) { 360 })))
    fun plan(name: String, style: PlanStyle): Pair<PlanResult, PlanInput> = cache.getOrPut(name to style) {
        val inp0 = inputs().getValue(name)
        val inp = inp0.copy(settings = inp0.settings.copy(planStyle = style.id))
        Plans.planner.plan(inp) to inp
    }
    val names = listOf("medium", "userSoldier", "v5hours")
    /** the first 8 weeks are checked (the rhythm is the same every day; whole plans take long) */
    const val DAYS = 56
}

class PlanStyleTest {
    private val PINNED = setOf(TaskKind.MOCK_EXAM, TaskKind.INSTITUTE_EXAM)

    private fun check(style: PlanStyle) {
        val bad = mutableListOf<String>()
        var days = 0; var styled = 0; var gaps = 0
        val fallback = mutableListOf<String>()
        for (name in StylePlans.names) {
            val (r, inp) = StylePlans.plan(name, style)
            for ((d, l0) in r.blocks.filter { it.epochDay < inp.startDay + StylePlans.DAYS }.groupBy { it.epochDay }) {
                val l = l0.sortedBy { it.start }
                val ws = Plans.planner.dayInfo(d, inp).windows
                fun win(b: PlannedBlock) = ws.indexOfFirst { b.start >= it.start && b.end <= it.end }
                fun movable(b: PlannedBlock) = b.kind != TaskKind.MICRO && !b.optional && b.kind !in PINNED && win(b) >= 0
                val tag = "$name ${style.id} ${Fa.date(d)}"
                // a day the style could not take is the planner's own layout (checked by PlannerV2Test / TimeGridTest); it is
                // counted below and must stay rare. Every other day must be exactly in the style.
                val dayBad = mutableListOf<String>()
                for (b in l) {
                    if (b.end <= b.start || b.minutes != b.portions.sumOf { it.minutes }) bad += "$tag minutes ${b.start}-${b.end}"
                    if (!movable(b)) continue
                    // an analysis straight after its test starts where the test ends
                    val straightOn = b.kind == TaskKind.ANALYSIS && l.any { it.end == b.start && PlanStyles.analyses(b, it) }
                    if (b.start % TimeGrid.STEP != 0 && !straightOn) dayBad += "$tag off grid ${Fa.clock(b.start)}"
                    if (PlanStyles.splittable(b) && b.minutes > style.session + PlanStyles.MIN_PIECE - 1) dayBad += "$tag session ${b.minutes}′ > ${style.session}"
                }
                val placed = l.filter { !it.optional }.sumOf { it.minutes }
                val cls = runCatching { Plans.planner.inClassWindows(d, inp).sumOf { it.end - it.start } }.getOrDefault(0)
                val budget = Plans.planner.dayInfo(d, inp).budget
                if (inp.settings.dailyMinutes != null && placed > budget + cls) bad += "$tag placed $placed > $budget+$cls"
                for ((a, b) in l.zipWithNext()) {
                    val gap = b.start - a.end
                    if (gap < 0) { bad += "$tag overlap ${Fa.clock(a.start)} / ${Fa.clock(b.start)}"; continue }
                    if (gap in 1 until TimeGrid.STEP) bad += "$tag tiny break $gap"
                    if (gap == 0 && !(b.kind == TaskKind.ANALYSIS || a.kind == TaskKind.MOCK_EXAM)) dayBad += "$tag no break ${a.title} -> ${b.title}"
                    val same = win(a) >= 0 && win(a) == win(b)
                    if (same && gap <= 30 && a.breakAfter != gap) bad += "$tag breakAfter ${a.breakAfter} != gap $gap"
                    if (same && movable(a) && movable(b) && gap > 0) {
                        gaps++
                        // the break follows what came before it: a test and its analysis count as one sitting
                        val before = if (a.kind == TaskKind.ANALYSIS && l.getOrNull(l.indexOf(a) - 1)?.end == a.start) a.minutes + l[l.indexOf(a) - 1].minutes else a.minutes
                        val brk = style.breakAfter(before)
                        val ok = gap in brk until brk + TimeGrid.STEP || (style.longEvery > 0 && gap in style.longBreak until style.longBreak + TimeGrid.STEP)
                        if (!ok) dayBad += "$tag break $gap′ after ${a.minutes}′"
                    }
                }
                val laidOut = l.count { movable(it) } >= 2
                if (laidOut) days++
                if (dayBad.isEmpty()) { if (laidOut) styled++ } else fallback += dayBad.first()
            }
        }
        println("STYLE ${style.id}: $styled / $days days in the style's rhythm, $gaps breaks; left as laid out ${fallback.take(5)}; ${bad.size} failures ${bad.take(8)}")
        assertEquals("${style.id} failures: ${bad.take(8)}", 0, bad.size)
        assertTrue("${style.id}: no day to check", days > 0)
        // a day that cannot take the rhythm stays as laid out; nearly every day takes it
        assertTrue("${style.id}: only $styled of $days days in the style's rhythm", styled >= days * 0.9)
    }

    @Test fun pomodoro() = check(PlanStyle.POMODORO)
    @Test fun block() = check(PlanStyle.BLOCK)
    @Test fun deep() = check(PlanStyle.DEEP)
    @Test fun testReview() = check(PlanStyle.TEST_REVIEW)
    @Test fun light() {
        check(PlanStyle.LIGHT)
        for (name in StylePlans.names) {
            val (a, inp) = StylePlans.plan(name, PlanStyle.AUTO)
            val (l, _) = StylePlans.plan(name, PlanStyle.LIGHT)
            fun mins(r: PlanResult) = r.blocks.filter { !it.optional && it.epochDay < inp.startDay + 28 }.sumOf { it.minutes }
            println("LIGHT $name ${mins(l)} vs auto ${mins(a)}")
            assertTrue("$name light ${mins(l)} ≥ 85% of auto ${mins(a)}", mins(l) <= mins(a) * 0.85)
        }
    }

    @Test fun autoIsThePlannerAsItWas() {
        assertEquals(PlanStyle.AUTO, PlanStyle.of(PlanSettings().planStyle))
        assertEquals(PlanStyle.AUTO, PlanStyle.of("nonsense"))
        val (a, _) = StylePlans.plan("medium", PlanStyle.AUTO)
        assertEquals(Plans.medium.blocks.map { it.epochDay to it.start }, a.blocks.map { it.epochDay to it.start })
    }

    @Test fun testAndAnalysisStayBackToBack() {
        val (r, _) = StylePlans.plan("medium", PlanStyle.TEST_REVIEW)
        val l = r.blocks.sortedWith(compareBy<PlannedBlock> { it.epochDay }.thenBy { it.start })
        val pairs = l.zipWithNext().filter { (a, b) -> a.epochDay == b.epochDay && b.kind == TaskKind.ANALYSIS && PlanStyles.analyses(b, a) }
        assertTrue("no test + analysis pair", pairs.size >= 20)
        // every pair on a day in the style (a rare day the style cannot take keeps the planner's 5′ break)
        val apart = pairs.filter { (a, b) -> a.end != b.start }
        println("TEST_REVIEW pairs ${pairs.size}, apart ${apart.size}")
        assertTrue("apart: ${apart.take(3).map { (a, b) -> "${Fa.date(a.epochDay)} ${a.title} → ${b.title}" }}", apart.size * 50 <= pairs.size)
    }

    private fun blk(s: Int, m: Int, kind: TaskKind = TaskKind.READ_TEXTBOOK, brk: Int = 10) = PlannedBlock(100, s, s + m, "math", "t",
        listOf(Portion("i$s", kind, "math", "ریاضی", "ص ۱ تا ۱۰", m, 0.5, pages = (1..10).toList(), pageFrom = 1, pageTo = 10, tests = if (kind.isTest) 12 else null)),
        brk, "p", 1)

    @Test fun pomodoroSplitsAReadingIntoExactSessions() {
        val w = listOf(TimeRange(16 * 60, 22 * 60))
        val day = listOf(blk(16 * 60 + 11, 75), blk(17 * 60 + 40, 30, TaskKind.TEST_TALIFI, 0), blk(18 * 60 + 10, 10, TaskKind.ANALYSIS))
        val out = PlanStyles.layoutDay(day, w, PlanStyle.POMODORO)
        assertEquals(listOf(25, 25, 25, 30, 10), out.map { it.minutes })
        assertEquals(listOf(975, 1005, 1035, 1065, 1095), out.map { it.start })      // 16:15, 5′ breaks, test → analysis back to back
        assertEquals(listOf(5, 5, 5, 0), out.dropLast(1).map { it.breakAfter })
        val reading = out.take(3)
        assertEquals(0.5, reading.sumOf { it.portions.single().fraction }, 1e-9)
        assertEquals((1..10).toList(), reading.flatMap { it.portions.single().pages })
        assertEquals("بخش ۲ از ۳", reading[1].note)
        assertEquals(out.map { it.id }.distinct().size, out.size)
        // the long break after 4 sessions
        val long = PlanStyles.layoutDay(listOf(blk(8 * 60, 125)), listOf(TimeRange(8 * 60, 13 * 60)), PlanStyle.POMODORO)
        assertEquals(listOf(5, 5, 5, 20), long.dropLast(1).map { it.breakAfter })
    }

    @Test fun piecesFollowTheStyle() {
        assertEquals(listOf(25, 25, 12), PlanStyles.pieces(62, PlanStyle.POMODORO))
        assertEquals(listOf(25, 30), PlanStyles.pieces(55, PlanStyle.POMODORO))
        assertEquals(listOf(50, 40), PlanStyles.pieces(90, PlanStyle.BLOCK))
        assertEquals(listOf(90), PlanStyles.pieces(90, PlanStyle.DEEP))
        assertEquals(listOf(40), PlanStyles.pieces(40, PlanStyle.LIGHT))
        assertEquals(listOf(70), PlanStyles.pieces(70, PlanStyle.AUTO))
    }

    @Test fun aDayThatCannotTakeTheRhythmStaysAsLaidOut() {
        val day = listOf(blk(8 * 60, 90))
        assertEquals(day, PlanStyles.layoutDay(day, listOf(TimeRange(8 * 60, 8 * 60 + 95)), PlanStyle.POMODORO))
    }
}
