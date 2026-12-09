package ir.konkur.engine

import org.junit.Assert.*
import org.junit.Test
import java.awt.Font
import java.awt.font.FontRenderContext
import java.awt.font.TextLayout
import java.io.File
import java.time.LocalDate

object V7 {
    val v = V5
    val font: Font by lazy {
        val f = listOf("../planner/src/main/res/font/kp_vazirmatn_medium.ttf", "src/main/res/font/kp_vazirmatn_medium.ttf", "planner/src/main/res/font/kp_vazirmatn_medium.ttf").map { File(it) }.first { it.exists() }
        Font.createFont(Font.TRUETYPE_FONT, f)
    }
    private val frc = FontRenderContext(null, true, true)
    /** advance width in px of [s] in Vazirmatn Medium at [px] (dp = px at density 1) */
    fun width(s: String, px: Float): Double = if (s.isBlank()) 0.0 else TextLayout(s, font.deriveFont(px), frc).advance.toDouble()
    /** row title budget at 360dp: 360 − 16·2 padding − 44 time − 24 icon − 44 duration chip − 20 gaps = 196dp at 14sp */
    const val ROW_BUDGET_DP = 196.0
    const val TITLE_SP = 14f
    fun weeks(n: Int) = v.plan.blocks.filter { it.epochDay in v.start until v.start + 7 * n }
}

class V7Test {
    private val v = V5

    @Test fun titlesAreOneLineAtRealFontWidth() {
        val bs = V7.weeks(6)
        assertTrue(bs.isNotEmpty())
        val bad = mutableListOf<String>()
        for (b in bs) {
            for (t in listOf(b.shortTitle, b.shortDetail)) {
                if (t.isBlank()) continue
                val w = V7.width(t, V7.TITLE_SP)
                if (w > V7.ROW_BUDGET_DP) bad += "$t (${w.toInt()}dp)"
                assertFalse("ellipsis in $t", t.contains("…") || t.contains("..."))
                assertFalse("parentheses in $t", t.contains("(") || t.contains(")"))
                assertFalse("newline in $t", t.contains("\n"))
            }
        }
        assertTrue("titles wider than ${V7.ROW_BUDGET_DP}dp at 360dp: ${bad.take(10)}", bad.isEmpty())
    }

    @Test fun fitNeverCutsInsideAWord() {
        val s = "منطق دهم · درس ۱ · ۲ صفحه · مرور ۱۰′ · تحلیل ۱۰′ · تست"
        val f = V7Titles.fit(s, 8.0)
        assertTrue(s.startsWith(f))
        assertTrue("cut at a word boundary: $f", s.length == f.length || s[f.length] == ' ')
        assertTrue(V7Titles.em(f) <= 8.0)
    }

    @Test fun titleShapes() {
        val read = PlannedBlock(1, 600, 625, "philosophy_logic", "x", listOf(Portion("rd:mantegh10:1:1", TaskKind.READ_TEXTBOOK, "philosophy_logic", "منطق ۱۰ — درس ۱: دانش و انواع آن", "", 25, 0.1, pageFrom = 3, pageTo = 4, lessonN = 1)), 10, "p", 1)
        assertEquals("منطق دهم · درس ۱ · ص ۳ تا ۴", V7Titles.title(read))
        val vid = PlannedBlock(1, 600, 630, "literature", "x", listOf(Portion("pre:literature:1:v", TaskKind.PREREQ, "literature", "پیش‌نیاز — عروض پایه", "", 30, 0.1, videoFrom = 0, videoTo = 15)), 10, "p", 1)
        val vt = V7Titles.title(vid)
        assertTrue(vt, vt.startsWith("فیلم آموزشی") && vt.endsWith("— دقیقه ۰ تا ۱۵"))
        assertTrue("book named once, in the title or the detail", (vt + V7Titles.detail(vid)).contains("عروض پایه"))
    }

    @Test fun detailNeverRepeatsTheTitle() {
        for (b in V7.weeks(4)) {
            val t = b.shortTitle; val d = b.shortDetail
            if (d.isBlank()) continue
            for (part in d.split(" · ")) assertFalse("«$part» repeated in «$t»", t.contains(part))
        }
    }

    @Test fun noUnlabelledGapAndExactBreaks() {
        for (day in v.start until v.start + 14) {
            val info = v.planner.dayInfo(day, v.input)
            val bs = v.plan.blocks.filter { it.epochDay == day && !it.optional }
            val all = v.plan.blocks.filter { it.epochDay == day }
            val gaps = V7Day.unlabelledGaps(all, info.windows)
            assertTrue("unlabelled gaps ≥ 10′ on ${Fa.date(day)}: $gaps", gaps.isEmpty())
            val sorted = all.sortedBy { it.start }
            for (i in 0 until sorted.size - 1) {
                val a = sorted[i]; val b = sorted[i + 1]
                assertTrue("overlap ${a.id} ${b.id}", a.end <= b.start)
                val inSame = info.windows.any { a.start >= it.start && b.start < it.end && a.start < it.end && b.start >= it.start }
                if (!inSame || a.optional) continue
                val gap = b.start - a.end
                assertTrue("break $gap ≥ 5 after ${a.shortTitle}", gap >= V7Day.MIN_BREAK)
                assertEquals("breakAfter equals the real gap after ${a.shortTitle}", gap, a.breakAfter)
                if (a.portions.any { it.itemId.startsWith("dp:t:") } && b.kind == TaskKind.ANALYSIS) assertEquals(5, gap)
                assertNotNull("break tip after ${a.shortTitle}", a.breakTip)
            }
            // the whole day is labelled from waking to bedtime
            val r = v.planner.routine(day, v.input)
            val tl = V7Day.timeline(r, all, v.prof.wakeMinute, SleepRules.bedtime(v.prof), true, day)
            assertEquals("unlabelled minutes ${Fa.date(day)}", 0, V7Day.unlabelledMinutes(tl, v.prof.wakeMinute, SleepRules.bedtime(v.prof)))
            assertTrue(bs.all { it.start >= v.prof.wakeMinute })
        }
    }

    @Test fun breakTable() {
        fun blk(kind: TaskKind, min: Int, id: String = "rd:x", act: String? = null) = PlannedBlock(1, 0, min, "history", "t", listOf(Portion(id, kind, "history", "t", "", min, 0.1)), 0, "p", 1, activity = act)
        val read = blk(TaskKind.READ_TEXTBOOK, 30)
        assertEquals(10, V7Day.breakAfter(read, read, 30, 1))
        assertEquals(15, V7Day.breakAfter(read, read, 60, 2))
        assertEquals(20, V7Day.breakAfter(read, read, 95, 1))
        assertEquals(25, V7Day.breakAfter(blk(TaskKind.VIDEO, 30, "vd:x", "video"), read, 100, 1))
        assertEquals(10, V7Day.breakAfter(blk(TaskKind.VIDEO, 30, "vd:x", "video"), read, 30, 1))
        assertEquals(5, V7Day.breakAfter(blk(TaskKind.TEST_TALIFI, 10, "dp:t:history:1"), blk(TaskKind.ANALYSIS, 10, "dp:a:history:1"), 50, 2))
        assertEquals(5, V7Day.breakAfter(blk(TaskKind.REVIEW, 10, "rc:1"), read, 10, 1))
        assertEquals(0, V7Day.breakAfter(read, null, 10, 1))
        // suggestions vary
        assertTrue((0 until 4).map { V7Day.breakTip(10, null, it) }.toSet().size >= 3)
    }

    @Test fun reflowOnOverrun() {
        val day = 1L
        fun b(s: Int, m: Int, brk: Int) = PlannedBlock(day, s, s + m, "history", "t", listOf(Portion("rd:$s", TaskKind.READ_TEXTBOOK, "history", "t", "", m, 0.1)), brk, "p", 1)
        val list = listOf(b(960, 30, 10), b(1000, 30, 15), b(1045, 30, 0))
        val r = V7Day.reflow(list, "1-960", 12, 1320)
        assertEquals(1002, r.blocks[0].end)
        // break shrinks to 5 first (absorbs 5), then the rest shifts
        assertEquals(1007, r.blocks[1].start)
        assertTrue(r.blocks.zipWithNext().all { (a, c) -> c.start - a.end >= 5 })
        val r2 = V7Day.reflow(list, "1-960", 200, 1200)
        assertTrue(r2.movedOut.isNotEmpty())
    }

    /** regression for the 1 Dec screenshot: a night «از الان» plan (01:49, 02:34, «۰۳:۰۳ تا ۰۶:۲۰») must not survive */
    @Test fun staleNightPlanIsDiscardedAndTodayReplanned() {
        val day = v.start   // a school day
        assertEquals(DayType.SCHOOL, v.planner.dayTypeFor(day, v.input))
        val rows = listOf(
            StalePlan.Row(1, day, 109, 139, pending = false, started = false, userLogged = false, optional = false, items = setOf("pre:literature:1:v:30")),
            StalePlan.Row(2, day, 154, 183, pending = false, started = false, userLogged = false, optional = false, items = setOf("rd:mantegh10:1:1")),
            StalePlan.Row(3, day, 380, 400, pending = false, started = false, userLogged = false, optional = true, items = setOf("mc:a")),
            StalePlan.Row(4, day, 853, 883, pending = true, started = false, userLogged = false, optional = false, items = setOf("pre:literature:1:v:30")),
            StalePlan.Row(5, day, 600, 630, pending = false, started = true, userLogged = true, optional = false, items = setOf("rd:done")))
        val gone = StalePlan.discard(rows, day, 867, 360, SleepRules.bedLimit(v.prof))
        assertEquals(setOf(1L, 2L), gone)
        assertTrue(StalePlan.overrideStale(109, 360, 22 * 60))
        assertFalse(StalePlan.overrideStale(853, 360, 22 * 60))
        // engine: night windows of an old «از الان» on a school day give nothing before waking and nothing in school time
        val night = v.input.copy(startDay = day, startMinute = 109,
            overrides = mapOf(day to DayOverride(windows = listOf(TimeRange(109, 183), TimeRange(183, 380), TimeRange(380, 420)))))
        val p = v.planner.plan(night)
        val today = p.blocks.filter { it.epochDay == day && !it.optional }
        assertTrue("no study before waking / in school hours: ${today.map { Fa.clock(it.start) }}", today.all { it.start >= 15 * 60 + 30 || it.start >= 21 * 60 })
        val r = v.planner.routine(day, v.input)
        for (b in today) assertTrue("block ${Fa.clock(b.start)} in a study window", r.studyWindows.any { b.start >= it.start && b.end <= it.end })
    }

    @Test fun everySubjectInWeeksOneAndTwo() {
        val subjects = v.planner.activeSubjects(v.prof, emptySet(), PlanSettings()).map { it.id }
        val seen = V7.weeks(2).filter { !it.optional }.flatMap { it.portions }.map { it.subjectId }.toSet()
        val missing = subjects.filter { it !in seen }
        println("subjects ${subjects.size}, missing in weeks 1–2: $missing")
        assertTrue("subjects missing in weeks 1–2: $missing", missing.isEmpty())
    }

    @Test fun prayerTimesFollowTheChosenCity() {
        // v58.1: no built-in hometown — the default is neutral (Tehran) and a chosen city moves the times
        val d = PrayerTimes.forDate(LocalDate.of(2026, 12, 1))
        println("default (Tehran) 2026-12-01 fajr ${Fa.clock(d.fajr)} sunrise ${Fa.clock(d.sunrise)} dhuhr ${Fa.clock(d.dhuhr)} maghrib ${Fa.clock(d.maghrib)} isha ${Fa.clock(d.isha)}")
        // Tehran is 1.1° west of the +3:30 meridian (52.5° E): noon ≈ 12:00 + 4′ − 11′ equation of time
        assertTrue(d.dhuhr in (11 * 60 + 47)..(11 * 60 + 59))
        assertTrue(d.fajr < d.sunrise && d.sunrise < d.dhuhr && d.dhuhr < d.asr && d.asr < d.sunset && d.sunset < d.maghrib && d.maghrib < d.isha)
        val tabriz = PrayerTimes.placeOf(HomeCity("تبریز", 38.0800, 46.2919))
        val t = PrayerTimes.forDate(LocalDate.of(2026, 12, 1), tabriz)
        // 6.2° further west → about 25′ later noon
        assertTrue(t.dhuhr in (12 * 60 + 8)..(12 * 60 + 20))
        assertEquals(PrayerTimes.DEFAULT, PrayerTimes.placeOf(null))
        val s = PrayerTimes.forDate(LocalDate.of(2027, 6, 21))
        assertTrue("summer sunset later", s.maghrib > d.maghrib + 120)
        // with the toggle the plan keeps the prayer slots free
        val inp = v.input.copy(settings = v.input.settings.copy(prayerSlots = true))
        val p = v.planner.plan(inp)
        for (b in p.blocks.filter { it.epochDay in v.start until v.start + 7 && !it.optional }) {
            for (sl in PrayerTimes.slots(b.epochDay, v.prof.wakeMinute)) assertFalse("block ${Fa.clock(b.start)} in ${sl.label}", b.start < sl.end && sl.start < b.end)
        }
    }

    @Test fun ladderThresholds() {
        val t = 100L
        fun d(day: Long, planned: Int, done: Int, nr: Int = 0, part: Int = 0, pp: Map<String, Int> = emptyMap()) = DayDiscipline(day, planned, done, nr, part, pp)
        // nothing wrong
        assertEquals(0, WarningLadder.evaluate(listOf(d(t, 60, 60)), t, Strictness.FIRM).level)
        // FIRM: 2 postpones of the same block → L1 with «شروع ۱۰ دقیقه»
        val l1 = WarningLadder.evaluate(listOf(d(t, 60, 40, pp = mapOf("b1" to 2))), t, Strictness.FIRM)
        assertEquals(1, l1.level); assertEquals("شروع ۱۰ دقیقه", l1.action)
        // GENTLE needs 3
        assertEquals(0, WarningLadder.evaluate(listOf(d(t, 60, 40, pp = mapOf("b1" to 2))), t, Strictness.GENTLE).level)
        // 3 «نخوندم» in a day (FIRM), 2 for VERY_FIRM
        assertEquals(1, WarningLadder.evaluate(listOf(d(t, 90, 50, nr = 3)), t, Strictness.FIRM).level)
        assertEquals(0, WarningLadder.evaluate(listOf(d(t, 90, 50, nr = 2)), t, Strictness.FIRM).level)
        assertEquals(1, WarningLadder.evaluate(listOf(d(t, 90, 50, nr = 2)), t, Strictness.VERY_FIRM).level)
        // 2 red days in a row → L2 with a coverage cost and a rescue plan
        val l2 = WarningLadder.evaluate(listOf(d(t - 1, 60, 10), d(t, 60, 20)), t, Strictness.FIRM, minutesPerPct = 600.0)
        assertEquals(2, l2.level); assertTrue(l2.coverageCostPct > 0); assertTrue(l2.rescue.size >= 3); assertEquals(10, l2.rescue.first().minutes)
        // falling coverage
        assertTrue(Trigger.COVERAGE_FALL in WarningLadder.evaluate(listOf(d(t, 60, 60)), t, Strictness.FIRM, 1.0, 3.0).triggers)
        // L3: red 3 days + a fresh postpone → strict focus, 1 postpone per block
        val l3 = WarningLadder.evaluate(listOf(d(t - 2, 60, 10), d(t - 1, 60, 10), d(t, 60, 10, pp = mapOf("b" to 1))), t, Strictness.FIRM)
        assertEquals(3, l3.level); assertTrue(l3.strictNextBlock); assertEquals(1, l3.postponeLimit)
        // GENTLE never goes above L2
        assertTrue(WarningLadder.evaluate(listOf(d(t - 2, 60, 10), d(t - 1, 60, 10), d(t, 60, 10, pp = mapOf("b" to 3))), t, Strictness.GENTLE).level <= 2)
    }

    @Test fun poolsAreLargeFirmAndClean() {
        val w = MessagePools.warnings; val e = MessagePools.encouragements
        println("warnings ${w.size} (L1 ${w.count { it.level == 1 }}, L2 ${w.count { it.level == 2 }}, L3 ${w.count { it.level == 3 }}), encouragements ${e.size}")
        assertTrue("≥150 warnings", w.size >= 150)
        assertTrue("≥200 encouragements", e.size >= 200)
        assertEquals(w.size + e.size, (w + e).map { it.text }.toSet().size)
        for (m in w + e) {
            assertFalse("parentheses: ${m.text}", m.text.contains('(') || m.text.contains(')'))
            for (b in WarningLadder.BANNED) assertFalse("banned «$b»: ${m.text}", m.text.contains(b))
        }
        assertTrue("≥ 6 structures", (w + e).map { it.structure }.toSet().size >= 6)
    }

    @Test fun fiveHundredTriggersNoRepeat() {
        val pk = MessagePicker()
        val f = Fill("عربی", "۲", 25, 0.12, 4, 1.5)
        for ((key, pool) in listOf("cheer" to MessagePools.encouragements, "warn1" to MessagePools.warnings.filter { it.level == 1 })) {
            val ids = mutableListOf<String>(); var prev: Msg? = null
            repeat(500) { i ->
                val m = pk.pick(key, pool, i * 7919L)!!
                if (prev != null) { assertNotEquals("same structure twice", prev!!.structure, m.structure); assertNotEquals("same opening twice", prev!!.opening, m.opening) }
                ids += m.id; prev = m
            }
            // no repeat until the pool is exhausted: every full cycle of pool.size picks shows each message once
            for (cyc in ids.chunked(pool.size)) assertEquals("repeat inside one cycle", cyc.size, cyc.toSet().size)
            assertTrue(ids.zipWithNext().none { (a, b) -> a == b })
            // in the first pool.size picks every message is shown exactly once
            assertEquals(pool.size, ids.take(pool.size).toSet().size)
        }
        val s = pk.warning(2, f, 3)!!
        assertFalse(s.contains("{")); assertTrue(s.isNotBlank())
    }

    /** every number in a generated title / detail is labelled: درس N · ص X تا Y · N تست · N′ · N٪ — never «— N صفحه» */
    @Test fun everyNumberIsLabelled() {
        val num = Regex("[۰-۹]+")
        val bad = mutableListOf<String>()
        for (b in V7.weeks(8).filter { it.subjectId != "english" }) for (t in listOf(b.shortTitle, b.shortDetail) + listOfNotNull(b.breakTip)) {
            if (Regex("—\\s*[۰-۹]+\\s*صفحه").containsMatchIn(t)) bad += t
            if (t.contains("•") || (t.contains("—") && !t.contains("— دقیقه"))) bad += "separator: $t"
            if (Regex("[0-9\u0660-\u0669]").containsMatchIn(t)) bad += "non-Persian digit: $t"
            for (m in num.findAll(t)) {
                val before = t.substring(0, m.range.first).trimEnd()
                val after = t.substring(m.range.last + 1)
                val ok = before.endsWith("درس") || before.endsWith("ص") || before.endsWith("تا") || before.endsWith("–") || before.endsWith("فیلم") || before.endsWith("دقیقه") ||
                    after.startsWith(" تست") || after.startsWith("′") || after.startsWith(" دقیقه") || after.startsWith("٪") || after.startsWith("–")
                if (!ok) bad += "$t «${m.value}»"
            }
        }
        assertTrue("unlabelled numbers: ${bad.distinct().take(12)}", bad.isEmpty())
    }

    @Test fun noVideoWhenTheStudentHasNone() {
        val inp = v.input.copy(settings = v.input.settings.copy(videoPref = mapOf("literature" to "no", "math" to "no")))
        val p = v.planner.plan(inp)
        val vids = p.blocks.flatMap { it.portions }.filter { (it.subjectId == "literature" || it.subjectId == "math") && it.kind == TaskKind.VIDEO }
        assertTrue("no video blocks for literature/math: ${vids.take(3).map { it.itemId }}", vids.isEmpty())
        // the subjects are still studied (reading / practice instead)
        val lit = p.blocks.filter { it.epochDay < v.start + 28 }.flatMap { it.portions }.count { it.subjectId == "literature" }
        assertTrue("literature still planned", lit > 0)
        // default (unanswered) keeps videos for a zero-level skill subject
        assertTrue(v.plan.blocks.flatMap { it.portions }.any { it.subjectId == "math" && it.kind == TaskKind.VIDEO })
    }

    @Test fun deterministic() {
        val a = v.planner.plan(v.input).blocks.filter { it.epochDay < v.start + 21 }
        val b = v.planner.plan(v.input).blocks.filter { it.epochDay < v.start + 21 }
        assertEquals(a.map { "${it.id}|${it.shortTitle}|${it.breakAfter}" }, b.map { "${it.id}|${it.shortTitle}|${it.breakAfter}" })
    }
}
