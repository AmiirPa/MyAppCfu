package ir.konkur.planner.v14

import org.junit.Assert.*
import org.junit.Test

/** v14: wrong-answer returns (1/3/7/21), report-card scoring with negative marking, time packs, answer sheet, energy swap */
class V14LogicTest {
    @Test fun wrongAnswerComesBackOn1_3_7_21() {
        val d = 20000L
        var s = WrongReturn.create(d)
        assertEquals(d + 1, s.nextDue)
        assertFalse(WrongReturn.isDue(s, d, false)); assertTrue(WrongReturn.isDue(s, d + 1, false))
        s = WrongReturn.review(s, d + 1, true); assertEquals(d + 3, s.nextDue)
        s = WrongReturn.review(s, d + 3, true); assertEquals(d + 7, s.nextDue)
        s = WrongReturn.review(s, d + 7, true); assertEquals(d + 21, s.nextDue)
        assertFalse(WrongReturn.readyToMaster(s))
        s = WrongReturn.review(s, d + 21, true); assertNull(s.nextDue); assertTrue(WrongReturn.readyToMaster(s))
        assertFalse("mastered never due", WrongReturn.isDue(WrongReturn.create(d), d + 5, true))
        assertEquals(listOf(d + 1, d + 3, d + 7, d + 21), WrongReturn.plan(d))
    }

    @Test fun wrongAgainRestartsAndLateReviewNeverSchedulesInThePast() {
        val d = 100L
        var s = WrongReturn.review(WrongReturn.review(WrongReturn.create(d), d + 1, true), d + 3, false)
        assertEquals(0, s.stage); assertEquals(d + 4, s.nextDue); assertEquals(d + 3, s.baseDay)
        // stage 1 reviewed 10 days late: next (base+7) would be in the past → tomorrow
        s = WrongReturn.review(WrongReturn.review(WrongReturn.create(d), d + 1, true), d + 13, true)
        assertEquals(d + 14, s.nextDue)
    }

    @Test fun konkurPercentWithNegativeMarking() {
        assertEquals(100.0, ReportCard.percent(20, 0, 0), 1e-9)
        assertEquals(0.0, ReportCard.percent(5, 15, 0), 1e-9)          // 3 wrong cancel 1 correct: 15 wrong cancel 5
        assertEquals(50.0, ReportCard.percent(10, 0, 10), 1e-9)
        assertEquals(45.0, ReportCard.percent(10, 3, 7), 1e-9)          // (30-3)/60
        assertEquals(-100.0 / 3, ReportCard.percent(0, 20, 0), 1e-9)   // the floor
        assertEquals(0.0, ReportCard.percent(0, 0, 0), 1e-9)
        assertEquals("۴۵٪", ReportCard.label(45.0) { it.map { c -> if (c in '0'..'9') '۰' + (c - '0') else c }.joinToString("") })
        assertEquals("45٫8٪", ReportCard.label(45.83))
    }

    @Test fun weightedScoreUses1405Coefficients() {
        val c = KonkurSubjects.DEFAULT_COEF
        assertEquals(38, c.values.sum())
        assertEquals(8, c["literature"]); assertEquals(6, c["math"]); assertEquals(2, c["psychology"])
        val rows = listOf(ReportCard.Row("literature", 30, 0, 0), ReportCard.Row("economy", 0, 0, 15))
        // (8·100 + 2·0) / 10
        assertEquals(80.0, ReportCard.weighted(rows, c)!!, 1e-9)
        assertNull(ReportCard.weighted(emptyList(), c))
        assertEquals(KonkurSubjects.DEFAULT_COEF + ("math" to 4), KonkurSubjects.parse(KonkurSubjects.encode(KonkurSubjects.DEFAULT_COEF + ("math" to 4))))
        assertEquals(KonkurSubjects.DEFAULT_COEF, KonkurSubjects.parse("math=abc;foo=3;arabic=99"))
        val t = ReportCard.trend(listOf(2L to listOf(ReportCard.Row("math", 10, 0, 10)), 1L to listOf(ReportCard.Row("math", 20, 0, 0)), 3L to emptyList()), "math")
        assertEquals(listOf(1L, 2L), t.map { it.day }); assertEquals(-50.0, ReportCard.delta(t)!!, 1e-9)
        assertEquals("history_geography", KonkurSubjects.ofAppSubject("geography12")); assertEquals("literature", KonkurSubjects.ofAppSubject("fonoon"))
    }

    @Test fun timePackPicksTheBestShortTask() {
        val none = TimePacks.Input(0, 0, 0)
        assertEquals(TimePacks.Kind.QUICK_REVIEW, TimePacks.pick(5, none).kind)
        assertEquals(TimePacks.Kind.MINI_TEST, TimePacks.pick(15, none).kind)
        val both = TimePacks.Input(dueCards = 40, dueWrongs = 6, openDoubts = 2)
        assertEquals(TimePacks.Kind.FLASH, TimePacks.pick(5, both).kind)           // 5 min: cards fit better
        assertEquals(25, TimePacks.pick(5, both).count)                              // 5 min · 60 / 12 s
        assertEquals(TimePacks.Kind.WRONGS, TimePacks.pick(10, both).kind)          // ≥10 min: mistakes first
        assertEquals(5, TimePacks.pick(10, both).count)
        assertEquals(6, TimePacks.pick(20, both).count)                              // never more than due
        assertEquals(3, TimePacks.pick(10, TimePacks.Input(3, 0, 0)).count)
        val alt = TimePacks.alternatives(20, both.copy(weakSubject = "arabic"))
        assertEquals("arabic", alt.first { it.kind == TimePacks.Kind.MINI_TEST }.subject)
        assertTrue(alt.any { it.kind == TimePacks.Kind.DOUBTS })
        TimePacks.MINUTES.forEach { m -> assertTrue(TimePacks.alternatives(m, none).isNotEmpty()) }
    }

    @Test fun answerSheetGradesAndFlagsSlowQuestions() {
        assertEquals(30 * 60, AnswerSheet.totalSeconds(AnswerSheet.DEFAULT_COUNT, AnswerSheet.DEFAULT_SEC_PER_Q))
        val a = intArrayOf(1, 2, 0, 4, 3); val k = intArrayOf(1, 3, 2, 4, 0)
        val r = AnswerSheet.grade(a, k, intArrayOf(10, 200, 30, 136, 20), 90)
        assertEquals(2, r.correct); assertEquals(1, r.wrong); assertEquals(2, r.blank)
        assertEquals(listOf(2), r.wrongQuestions); assertEquals(listOf(2, 4), r.slowQuestions)
        val f = AnswerSheet.fromScore(20, 12, 30)
        assertEquals(12, f.correct); assertEquals(8, f.wrong); assertEquals(0, f.blank)
        assertEquals("1,0,3", AnswerSheet.encode(intArrayOf(1, 0, 3))); assertArrayEquals(intArrayOf(1, 0, 3, 0), AnswerSheet.decode("1,x,3", 4))
        assertEquals("01:05", AnswerSheet.clock(65))
    }

    @Test fun energySwapOnlyWhenLowAndHeavy() {
        assertTrue(EnergySwap.isLow(1, null)); assertTrue(EnergySwap.isLow(null, 2)); assertFalse(EnergySwap.isLow(2, 4)); assertFalse(EnergySwap.isLow(null, null))
        assertTrue(EnergySwap.isHeavy("READ_TEXTBOOK", false)); assertFalse(EnergySwap.isHeavy("REVIEW", false)); assertFalse(EnergySwap.isHeavy("TEST", true))
        val o = EnergySwap.offers(45, 0, 0, "math")
        assertEquals(listOf(EnergySwap.Light.REVIEW, EnergySwap.Light.EASY_SUBJECT), o.map { it.light })   // no cards / wrongs → not offered
        assertEquals(EnergySwap.Light.FLASH, EnergySwap.offers(45, 3, 2, null).first().light)
        assertTrue(EnergySwap.extra(EnergySwap.Light.FLASH, 45, "math").contains("\"min\":45"))
    }

    @Test fun noHoursPushAnywhere() {
        val p = ir.konkur.planner.data.NoHoursPush
        assertTrue(p.isPush("اعمال: روزی ۴۰ دقیقه بیشتر"))
        assertTrue(p.isPush("برای یک دور کامل ۷ ساعت در روز لازم است"))
        assertFalse(p.isPush("دور اول: ۸۴٪ کامل"))
        assertEquals(listOf("دور اول: ۸۴٪"), p.clean(listOf("دور اول: ۸۴٪", "روزی حدود ۲ ساعت بیشتر لازم است.")))
    }
}

class V14EveningTest {
    @org.junit.Test fun oneEveningLineAndNothingWhenNothingIsNew() {
        val t = ir.konkur.planner.notify.EveningLine.build(5, 3, 140, 2, "۰۸:۰۰", "عربی ۱۲ درس ۳")!!
        org.junit.Assert.assertEquals("امروز: 3 از 5 جلسه، 140 دقیقه، بدهی 2", t.title)
        org.junit.Assert.assertEquals("فردا: عربی ۱۲ درس ۳، ساعت ۰۸:۰۰", t.body)
        val k = ir.konkur.planner.notify.EveningLine.key(t)
        org.junit.Assert.assertFalse(ir.konkur.planner.notify.EveningLine.isNew(t, k))
        org.junit.Assert.assertTrue(ir.konkur.planner.notify.EveningLine.isNew(t.copy(body = "x"), k))
        org.junit.Assert.assertEquals("بدون بدهی", ir.konkur.planner.notify.EveningLine.build(2, 2, 90, 0, null, null)!!.title.substringAfterLast("، "))
        org.junit.Assert.assertNull(ir.konkur.planner.notify.EveningLine.build(0, 0, 0, 0, null, null))
    }
}

class V14WidgetFillTest {
    private val W = ir.konkur.planner.art.WidgetFill
    private val full = ir.konkur.planner.art.WidgetFill.In(hasPlan = true, hasNext = true, todayOver = false, debt = 2, tomorrow = 4, hasTip = true)
    @org.junit.Test fun everySizeIsFilledAndNoPlanSaysMakeIt() {
        val sizes = listOf(2 to 1, 2 to 2, 4 to 1, 4 to 2, 4 to 3, 5 to 5)
        for ((c, r) in sizes) {
            val p = W.plan(c, r, full)
            org.junit.Assert.assertEquals("$c×$r filled", W.capacity(c, r), p.size)
            org.junit.Assert.assertEquals("$c×$r next first", ir.konkur.planner.art.WidgetFill.Part.NEXT, p.first())
            org.junit.Assert.assertEquals(listOf(ir.konkur.planner.art.WidgetFill.Part.MAKE_PLAN), W.plan(c, r, full.copy(hasPlan = false)))
        }
        org.junit.Assert.assertTrue(W.plan(5, 5, full).contains(ir.konkur.planner.art.WidgetFill.Part.TOMORROW))
        org.junit.Assert.assertTrue(W.plan(2, 1, full.copy(todayOver = true)).first() == ir.konkur.planner.art.WidgetFill.Part.PROGRESS)
        org.junit.Assert.assertEquals("بعدی: ۱۷:۰۶ تا ۱۷:۴۰، عربی ۱۲", W.sessionRow("۱۷:۰۶ تا ۱۷:۴۰", "عربی ۱۲", false, true))
    }
}
