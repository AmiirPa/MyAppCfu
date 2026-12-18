package ir.konkur.engine

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * HARD invariant «هیچ درسی پیش از پیش‌نیازش»: for every data-hard prerequisite edge (lesson ← base lesson, prereqs.json),
 * no first-pass session of the dependent lesson starts before
 *  1. every first-pass reading piece of the base lesson (textbook / helper / video) has been placed, and
 *  2. the base lesson's same-day «چک فوری» (ck:<book>:<lesson>) — when the plan has one.
 * Checked by position in the final plan (day, start, portion order), independently of [PrereqOrder.violations], on the
 * default plan, every daily-hours row 120′..720′, a «books away» week and a replan from day 10 with progress.
 * A base lesson already started in [PlanInput.progress] counts as read (its reading lies before the plan).
 */
class PrereqHardInvariantTest {
    private val d get() = V5.d

    /** position of a portion: day, then start, then its order inside the block */
    private fun ord(b: PlannedBlock, pi: Int): Long = (b.epochDay * 2000 + b.start) * 64 + pi

    private fun violations(r: PlanResult, inp: PlanInput): List<String> {
        val hard = d.prereqs.hard.mapValues { (_, l) -> l.filter { !it.startsWith("pre:") } }.filterValues { it.isNotEmpty() }
        val started = inp.progress.filterValues { it.done > 0.0 }.keys.mapNotNull { PrereqOrder.key(d, it) }.toSet()
        val firstRead = HashMap<String, Long>()   // key → earliest first-pass reading
        val lastRead = HashMap<String, Long>()    // key → latest first-pass reading piece
        val check = HashMap<String, Long>()       // key → its «چک فوری»
        val blocks = r.blocks.filter { !it.optional }.sortedWith(compareBy({ it.epochDay }, { it.start }))
        for (b in blocks) for ((pi, p) in b.portions.withIndex()) {
            val o = ord(b, pi)
            if (p.itemId.startsWith("ck:")) {
                val s = p.itemId.split(':')
                if (s.size >= 3) check.merge(s[1] + ":" + s[2], o) { a, c -> minOf(a, c) }
                continue
            }
            if (!PrereqOrder.isFirstRead(p)) continue
            val k = PrereqOrder.key(d, p.itemId) ?: continue
            firstRead.merge(k, o) { a, c -> minOf(a, c) }
            lastRead.merge(k, o) { a, c -> maxOf(a, c) }
        }
        val out = mutableListOf<String>()
        for ((k, bases) in hard) {
            if (k in started) continue
            val dep = firstRead[k] ?: continue
            for (base in bases) {
                if (base in started && lastRead[base] == null) continue
                val read = lastRead[base]
                if (read == null) { out += "$k ← $base: base never read"; continue }
                if (read > dep) out += "$k ← $base: reading of the base ends after the dependent starts"
                check[base]?.let { c -> if (c > dep) out += "$k ← $base: «چک فوری» of the base after the dependent starts" }
            }
        }
        return out
    }

    private fun assertNone(label: String, r: PlanResult, inp: PlanInput) {
        val v = violations(r, inp)
        println("PREREQ-HARD $label: ${v.size} ${v.take(5)}")
        assertTrue("$label: ${v.size} prerequisite violations, e.g. ${v.take(5)}", v.isEmpty())
    }

    @Test fun defaultPlan() = assertNone("default", V5.plan, V5.input)

    @Test fun everyDailyHoursRow() {
        for (m in listOf(120, 240, 360, 480, 600, 720)) { val (r, i) = V9Hours.plan(m); assertNone("hours $m", r, i) }
    }

    @Test fun booksAwayAndReplan() {
        val (r0, inp) = V9Hours.plan(300)
        val d0 = inp.startDay + 14
        val ov = Whereabouts.booksAway(inp.copy(overrides = Whereabouts.apply(V5.planner, inp, d0, WhereChoice.WEEK_HOME)), d0, Whereabouts.weekEnd(d0), setOf("*"))
        val away = inp.copy(overrides = ov)
        assertNone("books away", V5.planner.plan(away), away)
        val day10 = inp.startDay + 10
        val done = r0.blocks.filter { it.epochDay < day10 && !it.optional }.flatMap { it.portions }
            .groupBy { it.itemId }.mapValues { (_, l) -> ItemProgress(done = l.sumOf { it.fraction }.coerceAtMost(1.0)) }
        val re = inp.copy(startDay = day10, progress = done, settings = inp.settings.copy(dailyMinutes = List(7) { 480 }))
        assertNone("replan day 10 at 480", V5.planner.plan(re), re)
    }
}
