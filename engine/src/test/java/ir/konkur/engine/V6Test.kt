package ir.konkur.engine

import org.junit.Assert.*
import org.junit.Test

class V6Test {
    private val v = V5
    private val general = setOf("farsi", "dini", "english", "salamat")

    /** «شروع از اول از همین لحظه» / first run: no block before now, first block a few minutes from now, ramp pro-rated */
    @Test fun freshStartNoBlockBeforeNow() {
        val prof = UserProfile.sarbazDefaults(TestData.sampleUser(Preset.SOLDIER_TEACHER))
        val base = PlanInput(prof, PlanSettings(), v.start)
        for (now in listOf(9 * 60 + 13, 16 * 60 + 41, 19 * 60 + 2, 21 * 60 + 50)) {
            val inp = FreshStart.input(base, v.start, now)
            val r = v.planner.plan(inp.copy(horizonDays = 3, freshStartMinute = inp.startMinute))
            val today = r.blocks.filter { it.epochDay == v.start }
            for (b in today) assertTrue("block ${b.title} at ${Fa.clock(b.start)} before now ${Fa.clock(now)}", b.start >= now)
            val first = today.filter { !it.optional }.minByOrNull { it.start }
            // the first block starts a few minutes from now, or at the first study window after now (teaching hours have none)
            val win = v.planner.dayInfo(v.start, inp.copy(freshStartMinute = inp.startMinute)).windows.firstOrNull()?.start ?: now
            if (first != null) assertTrue("first block ${Fa.clock(first.start)} within 30′ of ${Fa.clock(maxOf(now, win))}", first.start - maxOf(now, win) <= 30)
            if (now <= 22 * 60) assertTrue("blocks after ${Fa.clock(now)}: ${today.size}", today.any { !it.optional })
            val full = v.planner.plan(PlanInput(prof, PlanSettings(), v.start, horizonDays = 1)).blocks.filter { it.epochDay == v.start && !it.optional }.sumOf { it.minutes }
            val got = today.filter { !it.optional }.sumOf { it.minutes }
            println("fresh start ${Fa.clock(now)}: ${today.size} blocks, $got′ (full day $full′), first ${first?.let { Fa.clock(it.start) }}")
            assertTrue("pro-rated $got ≤ full $full + 30", got <= full + 30)
            assertTrue("no ramp history after a fresh start", inp.loadHistory.isEmpty() && inp.planStartDay == v.start)
        }
    }

    /** «کیف کتاب»: no reading / test / تشریحی of a book that is not at the day's place (unless it is a PDF on the phone) */
    @Test fun booksOnlyWhereTheyAre() {
        val books = v.d.books.map { it.id }
        // memory books at school, everything else at home; one heavy book as a PDF
        val atSchool = v.d.books.filter { it.subjectId in setOf("history", "sociology", "psychology", "dini") }.map { it.id }.toSet()
        val pdf = v.d.books.filter { it.subjectId == "math" }.map { it.id }.toSet()
        val prof = v.prof.copy(booksTracked = true, bookPlaces = books.associateWith { if (it in atSchool) Place.SCHOOL else Place.HOME }, pdfBooks = pdf)
        val inp = PlanInput(prof, PlanSettings(), v.start, horizonDays = 28)
        val r = v.planner.plan(inp)
        var checked = 0
        for (b in r.blocks) {
            val place = Whereabouts.placeOf(v.planner, inp, b.epochDay)
            for (p in b.portions) {
                val bid = p.bookId ?: continue
                if (p.kind !in setOf(TaskKind.READ_TEXTBOOK, TaskKind.TEST_TALIFI, TaskKind.TASHRIHI, TaskKind.FINAL_PREP)) continue
                checked++
                if (!Whereabouts.bookAvailable(prof, bid, place)) println("VIOLATION ${p.itemId} ${p.kind} ${Fa.date(b.epochDay)} ${place}")
                else continue
                assertTrue("${Fa.date(b.epochDay)} ${p.title}: book $bid not at ${place.fa}", Whereabouts.bookAvailable(prof, bid, place))
            }
        }
        println("book-place portions checked: $checked")
        assertTrue(checked > 20)
        val schoolDays = (v.start until v.start + 28).count { Whereabouts.placeOf(v.planner, inp, it) == Place.SCHOOL }
        assertTrue("usual week has school nights: $schoolDays", schoolDays >= 8)
    }

    /** «کجا هستی؟»: answers change the day type and the place */
    @Test fun whereaboutsCheckIn() {
        val inp = PlanInput(v.prof, PlanSettings(), v.start)
        val sun = (v.start until v.start + 7).first { Routines.weekIndex(it) == 2 }
        val home = Whereabouts.apply(v.planner, inp, sun, WhereChoice.TONIGHT_HOME)
        println("usual sun..: " + (sun until sun + 7).map { v.planner.dayTypeFor(it, inp) })
        assertEquals("sun", DayType.SCHOOL_THEN_HOME, home[sun]?.dayType); assertEquals(Place.HOME, home[sun]?.place)
        assertEquals("mon", DayType.TRAVEL_TO_SCHOOL, home[sun + 1]?.dayType)
        val wed = (v.start until v.start + 7).first { Routines.weekIndex(it) == 5 }
        val stay = Whereabouts.apply(v.planner, inp, wed, WhereChoice.TONIGHT_SCHOOL)
        assertEquals("wed", DayType.SCHOOL, stay[wed]?.dayType); assertEquals(Place.SCHOOL, stay[wed]?.place)
        val week = Whereabouts.apply(v.planner, inp, sun, WhereChoice.WEEK_SCHOOL)
        val fri = (sun until sun + 7).first { Routines.weekIndex(it) == 7 }
        assertEquals("fri", Place.SCHOOL, week[fri]?.place)
        assertEquals("next sat", DayType.SCHOOL, week[fri + 1]?.dayType)
        // re-plan with the answer: still a plan for that day
        val r = v.planner.plan(inp.copy(overrides = home, startDay = sun, horizonDays = 3))
        assertTrue(r.blocks.any { it.epochDay == sun })
    }

    /** «کیف این هفته»: 2–3 light books, memory subjects first, heavy books stay home */
    @Test fun bagSuggestion() {
        val inp = PlanInput(v.prof, PlanSettings(), v.start)
        val s = Bag.suggest(v.planner, v.d, inp, v.start + 7, v.plan.blocks)
        println("bag: ${s.line} · stays home: ${s.stayHome}")
        assertTrue("2–3 books: ${s.take.size}", s.take.size in 2..3)
        assertTrue(s.take.none { v.d.bookById[it.bookId]?.subjectId in setOf("math", "arabic") })
        val p2 = Bag.confirm(v.prof, s)
        assertTrue(p2.booksTracked && s.take.all { p2.bookPlaces[it.bookId] == Place.SCHOOL })
        assertNull(Tone.bannedIn(s.line))
    }

    /** تشریحی ladder for Konkur subjects with a نهایی (grade 11 + 12): passes 2..5 + a timed mock final; one read serves both */
    @Test fun finalLadderForKonkurSubjects() {
        val cat = v.plan.catalog
        val konkurFinal = cat.filter { it.id.startsWith("ts:") && it.id.count { c -> c == ':' } == 3 && it.id.contains(":p") }
        val bySubject = konkurFinal.groupBy { it.subjectId }
        println("ladder subjects: ${bySubject.keys}")
        assertTrue("ladder for history, sociology, arabic …: ${bySubject.keys}", bySubject.keys.containsAll(listOf("history", "sociology", "arabic")))
        for ((sid, items) in bySubject) {
            val passes = items.map { it.pass }.toSet()
            assertEquals("$sid passes", setOf(2, 3, 4, 5), passes)
        }
        val mocks = cat.filter { it.id.startsWith("fx:") }.map { it.subjectId }.toSet()
        assertTrue("timed mock final per book: $mocks", mocks.containsAll(bySubject.keys))
        // no تشریحی of a lesson before its first Konkur reading
        val readDay = HashMap<String, Long>()
        for (b in v.plan.blocks) for (p in b.portions) if (p.kind == TaskKind.READ_TEXTBOOK && p.itemId.startsWith("rd:") && p.itemId.endsWith(":1"))
            readDay.putIfAbsent(p.itemId.removePrefix("rd:").removeSuffix(":1"), b.epochDay)
        for (b in v.plan.blocks) for (p in b.portions) if (p.kind == TaskKind.TASHRIHI && p.itemId.startsWith("ts:") && p.bookId != null && p.lessonN != null) {
            val key = "${p.bookId}:${p.lessonN}"
            val rd = readDay[key] ?: continue
            assertTrue("${p.title} on ${Fa.date(b.epochDay)} before its reading ${Fa.date(rd)}", b.epochDay >= rd)
        }
    }

    /** فارسی، دین و زندگی، زبان، سلامت are نهایی-only since 1403: no Konkur tests, no Konkur labels, final weights only */
    @Test fun generalSubjectsAreFinalOnly() {
        for (sid in general) {
            val s = v.d.subjectById[sid] ?: continue
            assertTrue("$sid must be نهایی-only", v.planner.isFinalOnly(s, v.prof.target))
        }
        for (b in v.plan.blocks) for (p in b.portions) if (p.subjectId in general) {
            assertFalse("${p.title}: Konkur test for a نهایی-only subject", p.kind == TaskKind.TEST_KONKUR || p.kind == TaskKind.TEST_TALIFI || p.kind == TaskKind.MOCK_EXAM)
            assertFalse("${p.title}: «کنکور» label", p.title.contains("کنکور") || p.detail.contains("کنکور"))
        }
        // not in the Konkur weekly allocation as a Konkur coefficient subject
        for (a in v.plan.allocations) for (r in a.rows) if (r.subjectId in general) assertTrue("${r.subjectId} coefficient ${r.coefficient}", r.coefficient <= 1.0)
        // pass report: no Konkur passes for them
        for (row in PassReport.of(v.plan, v.d)) if (row.subjectId in general) assertEquals("${row.subjectId} passes by Konkur", 0.0, row.passesByKonkur, 1e-9)
    }

    @Test fun passGrowthIsHonestAndConstructive() {
        val inp = PlanInput(v.prof, PlanSettings(), v.start)
        val g = PassGrowthApi.of(v.planner, v.d, inp, base = v.plan)
        println(g.totalLine); g.rows.take(4).forEach { println("${it.title}: ${it.line}") }
        // honest numbers: a single subject can move either way (the scheduler re-balances), the average grows
        val avg = (0..2).map { i -> g.rows.map { it.byFinals[i] }.average() }
        assertTrue("average passes grow with the load $avg", avg[2] + 1e-9 >= avg[0])
        for (r in g.rows) {
            for (bad in listOf("جا نمی‌شود", "نمی‌رسی", "کافی نیست", "نمی‌شه رسوند", "روزم خراب شد")) assertFalse(r.line.contains(bad))
            assertFalse(r.line.contains("(") || r.line.contains(")"))
        }
    }

    @Test fun lateStartAlertInEngine() {
        assertNull(LateStart.alert(4))
        val a = LateStart.alert(5)!!
        assertNull(Tone.bannedIn(a.message))
    }
}
