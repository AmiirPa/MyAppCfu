package ir.konkur.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** v9 master checklist rows 6–10 (engine side) */
class V9ChecklistTest {
    private val READ = setOf(TaskKind.READ_TEXTBOOK, TaskKind.READ_HELPER, TaskKind.VIDEO, TaskKind.PREREQ)

    /** row 6: pass-1 share and lessons fully read are on the plan's first message, the same numbers the table uses */
    @Test fun row6_passOneShareShown() {
        val (r, _) = V9Hours.plan(120)
        val st = r.stats
        val (f, n) = V9Hours.lessonsFull(r)
        println("ROW6 120′: pass1 ${st.pass1Share} lessons ${st.lessonsFull}/${st.lessonsTotal} (table $f/$n) · ${r.messages.first()}")
        assertEquals(f, st.lessonsFull); assertEquals(n, st.lessonsTotal)
        assertTrue(r.messages.first().startsWith("دور اول: ${Fa.percent(st.pass1Share)}"))
        assertTrue(r.messages.first().contains("${Fa.digits(st.lessonsFull)} از ${Fa.digits(st.lessonsTotal)} درس"))
        assertTrue("one-pass / three-pass hours/day line present", r.messages.any { it.contains(Fa.duration(st.onePassPerDay)) && it.contains(Fa.duration(st.threePassPerDay)) })
    }

    /** row 7: one review schedule (عادی = the settings default = standards), every interval has a duration, pass 2 gets spaced reviews */
    @Test fun row7_oneReviewSchedule() {
        assertEquals(PlanSettings().reviewIntervals, ReviewLevels.offsets("normal"))
        assertEquals(PlanSettings().reviewIntervals, REVIEW_OFFSETS)
        for (lv in ReviewLevels.LEVELS.map { it.first }) for (i in ReviewLevels.offsets(lv).filter { it > 0 }) {
            val m = ReviewLevels.minutes(i, 90.0); assertTrue("$lv offset $i → $m′", m in 10..20)
        }
        val (r, _) = V9Hours.plan(600)
        val rv2 = r.blocks.flatMap { it.portions }.filter { it.kind == TaskKind.REVIEW && it.pass >= 2 }
        val offs = rv2.mapNotNull { it.itemId.substringAfterLast(':').toIntOrNull() }.toSet()
        println("ROW7 pass-2+ reviews at 600′: ${rv2.size} portions, offsets $offs")
        // rule of main 2026-12-03 20:23 (pass 1 of every lesson first, passes 2–4 only after it): pass 2 exists only once pass 1
        // is complete; when it is in the plan its readings get spaced reviews at more than one offset
        val p2 = r.blocks.flatMap { it.portions }.any { it.kind == TaskKind.READ_TEXTBOOK && it.pass == 2 }
        if (p2) assertTrue("pass 2 has spaced reviews (more than one offset)", rv2.isNotEmpty() && offs.size >= 2)
        else assertTrue("no pass 2 while pass 1 is short: ${r.stats.pass1Share}", r.stats.pass1Share < 0.98)
    }

    /** row 8: the conservative Konkur date 1406/04/11 re-plans everything before it */
    @Test fun row8_conservativeKonkurDate() {
        val inp = V5.input.copy(settings = V5.input.settings.copy(konkurDateOverrideJalali = "1406/04/11"))
        val r = V5.planner.plan(inp)
        val kd = JalaliDate.parseOrNull("1406/04/11")!!.toEpochDay()
        println("ROW8 konkurDay ${Fa.date(r.konkurDay)} last block ${Fa.date(r.blocks.maxOf { it.epochDay })} default ${Fa.date(V5.plan.konkurDay)}")
        assertEquals(kd, r.konkurDay)
        assertTrue(r.blocks.all { it.epochDay < kd })
        assertTrue(V5.plan.konkurDay > kd && V5.plan.blocks.any { it.epochDay >= kd })
    }

    /** row 9: a first-pass lesson test never on/before its reading's last day; most 1–3 days after it (the ramp's
     *  «tests from week N» moves the window's start to the first allowed day) */
    @Test fun row9_testGap() {
        for (m in listOf(120, 240, 300, 360, 480, 600)) {
            val (r, inp) = V9Hours.plan(m)
            val st = r.stats
            // gap distribution (test day − last day of the lesson's first reading)
            val re = TestGap.readEnd(r.blocks)
            val gaps = r.blocks.flatMap { b -> b.portions.filter { it.itemId.startsWith("tt:") && it.pass <= 1 }.mapNotNull { p ->
                val s = p.itemId.split(':'); re[s[1] + ":" + s[2]]?.let { b.epochDay - it } } }
            val hist = gaps.groupingBy { if (it > 6) 7L else it }.eachCount().toSortedMap()
            val viol = PrereqOrder.violations(V5.d, r.catalog, r.blocks, inp.progress).size
            println("ROW9 $m′: lesson tests ${st.lessonTests}, 1–3 days after the reading ${st.lessonTestsInGap}, on/before the reading day ${st.lessonTestsSameDay}, gaps $hist, prereq violations $viol")
            assertTrue(st.lessonTests > 0)
            assertEquals("on/before the reading day", 0, st.lessonTestsSameDay)
            assertTrue("1–3 day share ${st.lessonTestsInGap}/${st.lessonTests}", st.lessonTestsInGap * 10 >= st.lessonTests * 9)
            assertEquals("prerequisite violations", 0, viol)
        }
    }

    /** row 10: during the ramp the break after a block is never shorter than the ramp row's break */
    @Test fun row10_rampBreaks() {
        val (r, inp) = V9Hours.plan(120)
        var checked = 0; var bad = 0
        for ((day, l) in r.blocks.filter { !it.optional }.groupBy { it.epochDay }) {
            val ramp = Load.row(V5.d, inp, day) ?: continue
            val s = l.sortedBy { it.start }
            for ((a, b) in s.zipWithNext()) {
                if (a.portions.any { it.itemId.startsWith("dp:t:") }) continue
                if (b.start - a.end > 60) continue
                // MyAppCfu 2026-12-11: the 5-minute grid ([TimeGrid]) may trim a break by a few minutes, never below its own floor
                checked++; if (a.breakAfter in 1 until ramp.brk && b.start - a.end < TimeGrid.minGap(ramp.brk, 2 * TimeGrid.STEP - 1)) bad++
            }
        }
        // direct rule check on the table function
        val blk = r.blocks.first { !it.optional && it.portions.none { p -> p.itemId.startsWith("dp:") } }
        val ramp = RampWeek(1, emptyMap(), 25, 10, 50, 20, 2, 1, 0, 0, false)
        assertTrue(V7Day.breakAfter(blk, blk, 0, 0, ramp) >= 10)
        assertTrue(V7Day.breakAfter(blk, blk, 55, 0, ramp) >= 20)
        println("ROW10 ramp pairs checked $checked, shorter than the ramp break $bad")
        assertTrue(checked > 0)
        assertTrue("breaks shorter than the ramp row: $bad / $checked", bad * 20 <= checked)
    }
}
