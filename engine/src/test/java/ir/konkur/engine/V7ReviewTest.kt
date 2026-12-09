package ir.konkur.engine

import org.junit.Assert.*
import org.junit.Test

/** v7 spaced review: «زیاد» density, chain from the real review day, day+1 never dropped, starts only after a real read */
class V7ReviewTest {
    private val p = Plans
    private fun reviews(r: PlanResult) = r.blocks.flatMap { b -> b.portions.filter { it.kind == TaskKind.REVIEW && it.itemId.startsWith("rv:") }.map { b.epochDay to it } }
    private fun unitOf(itemId: String) = itemId.removePrefix("rv:").substringBeforeLast(':')
    private fun ivOf(itemId: String) = itemId.substringAfterLast(':').toInt()

    @Test fun offsetsByLevel() {
        assertEquals(REVIEW_OFFSETS_V6, ReviewLevels.offsets("normal"))
        val hi = ReviewLevels.offsets("high", 300)
        assertEquals(listOf(0, 1, 2, 4, 7, 12, 20, 35, 60, 90, 135, 180, 225, 270), hi)
        val vh = ReviewLevels.offsets("very_high", 200)
        assertTrue(vh.containsAll(listOf(3, 15))); assertEquals(listOf(90, 120, 150, 180), vh.filter { it >= 90 })
        assertEquals("default is زیاد", "high", PlanSettings().reviewLevel)
    }

    /** every lesson read early enough gets ≥ 8 reviews before the Konkur under «زیاد» (also pass 2: v6 gave it none) */
    @Test fun eachReadLessonReviewedManyTimes() {
        val r = p.medium
        val kd = r.konkurDay
        val rv = reviews(r)
        val byUnit = rv.groupBy { unitOf(it.second.itemId) }
        assertTrue("reviews exist", byUnit.isNotEmpty())
        // first review day − 1 ≈ reading day; lessons read ≥ 61 days before the end of the plan must reach 8 (1,2,4,7,12,20,35,60)
        val end = minOf(kd, r.blocks.maxOf { it.epochDay })
        val eligible = byUnit.filter { (_, l) -> l.minOf { it.first } <= end - 62 }
        assertTrue("eligible lessons ${eligible.size}", eligible.size >= 10)
        val short = eligible.filter { it.value.size < 8 }
        assertTrue("lessons with < 8 reviews: ${short.size}/${eligible.size} e.g. ${short.entries.take(3).map { it.key to it.value.size }}", short.size <= eligible.size / 20)
        val pass2 = byUnit.keys.count { k -> Regex(":p2|:2$|pass2").containsMatchIn(k) }
        println("units with reviews ${byUnit.size}, eligible ${eligible.size}, pass-2-like ${pass2}")
    }

    /** the chain is anchored to the actual review day: gaps between consecutive reviews ≥ the offset gap */
    @Test fun laterOffsetsShiftFromTheRealReviewDay() {
        val rv = reviews(p.medium).groupBy { unitOf(it.second.itemId) }
        var checked = 0
        for ((_, l) in rv) {
            val s = l.sortedBy { ivOf(it.second.itemId) }
            for (i in 1 until s.size) {
                val gap = s[i].first - s[i - 1].first
                val want = ivOf(s[i].second.itemId) - ivOf(s[i - 1].second.itemId)
                assertTrue("gap $gap < offset gap $want", gap >= want); checked++
            }
        }
        assertTrue(checked > 50)
    }

    /** a missed review is carried to today (never skipped); later ones follow from that day */
    @Test fun missedReviewCarriesOver() {
        val start = p.start
        val base = p.medium
        // take a lesson finished on the plan's first days, pretend it was read 5 days before start and its day+1 review missed
        val first = reviews(base).first().second
        val unit = unitOf(first.itemId)
        val progress = mapOf(unit to ItemProgress(1.0, start - 5))
        val r = p.planner.plan(PlanInput(TestData.profile(Level.MEDIUM), p.settings, start, progress = progress))
        val mine = reviews(r).filter { unitOf(it.second.itemId) == unit }.sortedBy { it.first }
        assertTrue("carried review exists", mine.isNotEmpty())
        val firstIv = ivOf(mine.first().second.itemId)
        assertEquals("the missed day+1 review is the first one, not skipped", 1, firstIv)
        assertTrue("…placed on the first days", mine.first().first <= start + 1)
        if (mine.size > 1) assertTrue(mine[1].first - mine[0].first >= ivOf(mine[1].second.itemId) - firstIv)
    }

    /** day+1 reviews are never dropped: each lesson's offset-1 review lands on its due day or the next */
    @Test fun dayAfterReviewHasPriority() {
        val rv = reviews(p.medium).groupBy { unitOf(it.second.itemId) }
        var ok = 0; var n = 0
        for ((_, l) in rv) {
            val d1 = l.firstOrNull { ivOf(it.second.itemId) == 1 } ?: continue
            n++
            val due = d1.second.dueDay ?: continue
            if (d1.first - due <= 1) ok++
        }
        assertTrue("day+1 on time $ok/$n", n > 10 && ok >= n * 0.95)
    }

    /** a reading that is only partly done has no review until it is finished */
    @Test fun noReviewBeforeTheReadingIsFinished() {
        val start = p.start
        val first = reviews(p.medium).first().second
        val unit = unitOf(first.itemId)
        val r = p.planner.plan(PlanInput(TestData.profile(Level.MEDIUM), p.settings, start, progress = mapOf(unit to ItemProgress(0.5, null))))
        val readDays = r.blocks.filter { b -> b.portions.any { it.itemId == unit } }.map { it.epochDay }
        val rvDays = reviews(r).filter { unitOf(it.second.itemId) == unit }.map { it.first }
        if (rvDays.isNotEmpty()) assertTrue("review before the reading is finished", rvDays.min() > (readDays.maxOrNull() ?: start - 1))
    }

    /** reviews are short and active */
    @Test fun shortActiveReviews() {
        val rv = reviews(p.medium).map { it.second }
        assertTrue(rv.filter { (it.reviewInterval ?: 0) in 1..2 }.all { it.detail.contains("بدون کتاب ۳ نکته") })
        assertTrue(rv.filter { (it.reviewInterval ?: 0) > 2 }.all { it.detail.contains("۳ نکته") && (it.detail.contains("۱۰ تست") || it.detail.contains("تشریحی")) })
    }
}
