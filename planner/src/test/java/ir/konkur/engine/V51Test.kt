package ir.konkur.engine

import org.junit.Assert.*
import org.junit.Test

/** v5.1: تشریحی pass ladder of نهایی-only subjects, −14/−3 reviews before each final, retake weights in the daily تشریحی slot */
class V51Test {
    private val v = V5
    private val rr by lazy { RetakeRules.parse(TestData.raw("retake_rules.json")) }

    @Test fun finalLadderReviewsAndWeights() {
        if (!rr.loaded) return
        val s = rr.applyTo(v.input.settings)
        assertTrue("weights set", s.finalWeights.size >= 17)
        val r = v.planner.plan(v.input.copy(settings = s))

        // 1) ladder: every نهایی-only subject has passes 1..5, minutes ≈ 100/60/40/25/15 % of pass 1, mock final in the last pass
        val finalOnly = v.d.subjects.filter { v.planner.isFinalOnly(it, v.prof.target) && r.activeSubjects.contains(it.id) }
        assertTrue("final-only subjects present", finalOnly.isNotEmpty())
        for (sub in finalOnly) {
            val reads = r.catalog.filter { it.subjectId == sub.id && it.kind == TaskKind.READ_TEXTBOOK && it.id.startsWith("rd:") }
            if (reads.isEmpty()) continue
            val byPass = reads.groupBy { it.pass }.mapValues { e -> e.value.sumOf { it.minutes } }
            assertEquals("${sub.id} passes ${byPass.keys}", (1..FINAL_LADDER.size).toSet(), byPass.keys)
            val p1 = byPass.getValue(1)
            for (k in 2..FINAL_LADDER.size) {
                val ratio = byPass.getValue(k) / p1
                println("${sub.id} pass $k ratio ${"%.2f".format(ratio)} (ladder ${FINAL_LADDER[k - 1]})")
                assertTrue("${sub.id} pass $k ratio $ratio ≈ ${FINAL_LADDER[k - 1]}", ratio in FINAL_LADDER[k - 1] * 0.5..FINAL_LADDER[k - 1] * 1.5)
                assertTrue("${sub.id} pass $k shorter than pass ${k - 1}", byPass.getValue(k) <= byPass.getValue(k - 1) + 1e-6)
            }
            val fx = r.catalog.filter { it.subjectId == sub.id && it.id.startsWith("fx:") }
            assertTrue("${sub.id} mock final in last pass", fx.isNotEmpty() && fx.all { it.pass == FINAL_LADDER.size })
        }

        // 2) spaced reviews 14 and 3 days before each final (when the day has room)
        val exam = s.finalExamDates.mapNotNull { (k, d) -> JalaliDate.parseOrNull(d)?.let { k to it.toEpochDay() } }.toMap()
        for (off in FINAL_REVIEW_OFFSETS) {
            val hits = exam.count { (bid, d) -> r.blocks.any { b -> (b.epochDay == d - off || b.epochDay == d - off + 1) && b.portions.any { it.itemId == "rv$off:$bid" } } }
            println("reviews −$off: $hits of ${exam.size}")
            assertTrue("reviews −$off placed for most finals: $hits / ${exam.size}", hits * 2 >= exam.size)
        }
        // no review lands after its exam
        for (b in r.blocks) for (p in b.portions) if (p.itemId.startsWith("rv")) {
            val bid = p.itemId.substringAfter(':'); exam[bid]?.let { assertTrue("review before exam", b.epochDay < it) }
        }

        // 3) retake weights steer the daily تشریحی slot: heavier finals get at least as many slots as the lightest ones
        val dt = r.blocks.flatMap { it.portions }.filter { it.itemId.startsWith("dt:") }.groupingBy { it.bookId }.eachCount()
        println("daily tashrihi per book: $dt")
        if (dt.size >= 2) {
            val w = s.finalWeights
            val heavy = dt.keys.filterNotNull().maxBy { w[it] ?: 0.0 }
            val light = dt.keys.filterNotNull().minBy { w[it] ?: 0.0 }
            // rule of main 2026-12-03 20:23 (pass 1 of every Konkur lesson first) moves when a نهایی book is first read, and a
            // تشریحی needs a read lesson: compare slots per day the book was eligible (first reading → its exam), not raw counts
            fun rate(bid: String): Double {
                val first = r.blocks.filter { b -> b.portions.any { it.bookId == bid && it.kind == TaskKind.READ_TEXTBOOK } }.minOfOrNull { it.epochDay } ?: return 0.0
                val end = exam[bid] ?: r.konkurDay
                return (dt[bid] ?: 0).toDouble() / (end - first).coerceAtLeast(1)
            }
            println("tashrihi rate heavy $heavy ${"%.4f".format(rate(heavy))} light $light ${"%.4f".format(rate(light))}")
            if ((w[heavy] ?: 0.0) > (w[light] ?: 0.0)) assertTrue("heavy $heavy ${dt[heavy]} (${rate(heavy)}/day) ≥ light $light ${dt[light]} (${rate(light)}/day)", rate(heavy) >= rate(light))
        }
    }
}
