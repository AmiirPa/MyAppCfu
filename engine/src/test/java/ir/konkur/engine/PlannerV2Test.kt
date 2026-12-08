package ir.konkur.engine

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

/** Shared plans (each plan takes ~1 s). */
object Plans {
    val data get() = TestData.sample
    val planner by lazy { Planner(data) }
    val start: Long = JalaliDate(1405, 9, 8).toEpochDay()
    val settings = PlanSettings(rampUp = false, weeklyAllocation = false, parallelGrades = false)
    val medium by lazy { planner.plan(PlanInput(TestData.profile(Level.MEDIUM), settings, start)) }
    val userSoldier by lazy { planner.plan(PlanInput(TestData.sampleUser(Preset.SOLDIER_TEACHER), settings, start)) }
    val userStudent by lazy { planner.plan(PlanInput(TestData.sampleUser(Preset.STUDENT), settings, start)) }
    val shortKinds = setOf(TaskKind.REVIEW, TaskKind.ANALYSIS, TaskKind.DRILL, TaskKind.ERROR_NOTEBOOK, TaskKind.WEEKLY_REVIEW, TaskKind.MONTHLY_REVIEW, TaskKind.SKIM,
        TaskKind.HOMEWORK, TaskKind.MICRO)
    fun latin(s: String) = Regex("[0-9]").containsMatchIn(s.replace(Regex("[A-Za-z][A-Za-z0-9 .,:'’\\-]*"), ""))
}

class PlannerV2Test {
    private val p = Plans

    @Test fun blockLengthsAreStandard() {
        for (r in listOf(p.medium, p.userSoldier, p.userStudent)) for (b in r.blocks) {
            // v6 DailyPractice timed test / analysis («dp:», 10–20′) is short by design
            val main = b.portions.any { it.kind !in p.shortKinds } && !b.optional && b.portions.none { it.itemId.startsWith("dp:") }
            if (main && b.kind != TaskKind.MOCK_EXAM && b.kind != TaskKind.INSTITUTE_EXAM) {
                // v9 checklist 10: the ramp weeks (rampup.json, 25/10 → 50/10) start with short blocks; afterwards ≥ 40′
                val floor = if (b.epochDay < p.start + 35) 10 else 40
                assertTrue("reading/test block < $floor: ${b.title} ${b.minutes} on ${Fa.date(b.epochDay)}", b.minutes >= floor)
                assertTrue("block > 90: ${b.title} ${b.minutes}", b.minutes <= 90)
            }
            if (b.kind == TaskKind.REVIEW) assertTrue("review ${b.minutes}", b.minutes in 15..30)
            assertTrue("empty block", b.minutes > 0)
        }
    }

    @Test fun breaksAreNeverTiny() {
        for (r in listOf(p.medium, p.userSoldier)) for ((_, bs) in r.blocks.groupBy { it.epochDay }) {
            val sorted = bs.sortedBy { it.start }
            sorted.zipWithNext().forEach { (a, b) ->
                assertTrue("overlap $a / $b", a.end <= b.start)
                val gap = b.start - a.end
                // v7 break table (research v5 min_break_min = 5): 0 only between a test block and its analysis; otherwise ≥ 5 (never 3)
                if (gap in 1..4) fail("break of $gap minutes after ${a.title} on ${Fa.date(a.epochDay)}")
                if (gap == 0) assertTrue("no break after ${a.title} -> ${b.title}", b.kind == TaskKind.ANALYSIS || a.kind == TaskKind.MOCK_EXAM)
            }
            sorted.filter { it.breakAfter in 1..30 }.forEach { assertTrue(it.breakAfter >= 5) }
        }
    }

    @Test fun soldierTeacherRespectsDuty() {
        val prof = TestData.sampleUser(Preset.SOLDIER_TEACHER)
        for (b in p.userSoldier.blocks.filter { !it.optional }) {
            val ld = LocalDate.ofEpochDay(b.epochDay)
            val ds = prof.dayOf(ld.dayOfWeek)
            val holiday = p.data.holidays.containsKey(b.epochDay) || p.planner.dayInfo(b.epochDay, PlanInput(prof, p.settings, p.start)).off
            if (!ds.isOff && !holiday) {
                assertTrue("study during duty ${Fa.date(b.epochDay)} ${Fa.clock(b.start)}", ds.busy.none { TimeRange(b.start, b.end).overlaps(it) })
                // v3 (research v4): cooking + lunch 14:00–15:00, nap, warm-up review from 15:30
                if (ds.busy.any { it.end == 14 * 60 }) assertTrue("starts before 15:30: ${Fa.clock(b.start)}", b.start >= 15 * 60 + 30)
            }
            assertTrue(b.end <= prof.sleepMinute)
        }
    }

    @Test fun readingNamesBookLessonAndExactPages() {
        val reads = p.medium.blocks.flatMap { it.portions }.filter { it.kind == TaskKind.READ_TEXTBOOK && it.bookId != null && it.pages.isNotEmpty() }
        assertTrue(reads.size > 500)
        for (r in reads) {
            assertNotNull(r.lessonN); assertNotNull(r.pdfFrom); assertNotNull(r.pageFrom)
            assertTrue(r.detail, r.detail.contains("صفحهٔ") && r.detail.contains("PDF"))
            val l = p.data.bookById.getValue(r.bookId!!).lessons.first { it.n == r.lessonN }
            assertTrue("page outside Konkur pages ${r.bookId}:${r.lessonN} ${r.pages}", l.konkurPages.containsAll(r.pages))
        }
    }

    @Test fun exclusionsRespected() {
        val a12 = p.data.bookById.getValue("arabi12").lessons.first { it.n == 1 }
        assertFalse(18 in a12.konkurPages); assertFalse("exclusions v3: p18 out of both exams", 18 in a12.nahaeiPages)
        val r11 = p.data.bookById.getValue("riazi11").lessons.first { it.n == 7 }
        assertTrue(r11.konkurPages.isEmpty())
        val all = (p.medium.blocks + p.userStudent.blocks).flatMap { it.portions }
        assertTrue(all.none { it.bookId == "arabi12" && it.scope == Scope.KONKUR && 18 in it.pages })
        assertTrue(all.none { it.bookId == "riazi11" && it.lessonN == 7 && it.kind == TaskKind.READ_TEXTBOOK })
        // history activities (حذف کنکور) are not read for the Konkur
        val t10 = p.data.bookById.getValue("tarikh10")
        val activityPages = t10.lessons.flatMap { l -> l.skippedSections(Scope.KONKUR).flatMap { s -> (s.startPage..s.endPage).toList() } }.toSet()
        val readPages = all.filter { it.bookId == "tarikh10" && it.kind == TaskKind.READ_TEXTBOOK }.flatMap { it.pages }.toSet()
        val mustPages = t10.lessons.flatMap { it.konkurPages }.toSet()
        assertTrue((readPages - mustPages).isEmpty())
        assertTrue(activityPages.isNotEmpty())
    }

    @Test fun everySubjectEveryWeek() {
        for ((r, need0) in listOf(p.medium to 0.9, p.userSoldier to 0.75)) {
            val weekStart = { d: Long -> d - Fa.WEEK.indexOf(LocalDate.ofEpochDay(d).dayOfWeek) }
            val main = r.blocks.filter { it.portions.any { po -> po.kind.isMainStudy || po.kind == TaskKind.TEST_KONKUR } }
            val byWeek = main.groupBy { weekStart(it.epochDay) }
            val lastWork = main.flatMap { b -> b.portions.map { it.subjectId to b.epochDay } }.groupBy({ it.first }, { it.second }).mapValues { it.value.max() }
            val first = weekStart(p.start) + 7
            var ok = 0; var total = 0
            var w = first
            while (w + 6 < r.konkurDay - 15) {
                val touched = byWeek[w].orEmpty().flatMap { b -> b.portions.map { it.subjectId } }.toSet()
                // v5 (audit 7): سلامت is held until اسفند and capped at 3 % of the week, so it is not required every week
                val need = r.activeSubjects.filter { (lastWork[it] ?: 0) > w + 6 && it != "salamat" }
                total++
                if (touched.containsAll(need)) ok++ else println("week ${Fa.date(w)} missing ${need - touched}")
                w += 7
            }
            // the user's plan carries 16 subjects (Konkur + 4 نهایی-only + 2 فرهنگیان); the نهایی-only ones are also touched by the daily تشریحی
            println("weeks with every subject: $ok/$total")
            assertTrue("weeks with every subject: $ok/$total", ok >= total * need0)
        }
    }

    /** v7: each review is due «previous real step + offset gap» (reading → day+1 → day+2 …), never placed before it */
    @Test fun reviewDaysAreExact() {
        val r = p.medium
        val portions = r.blocks.flatMap { b -> b.portions.map { b.epochDay to it } }
        val finish = HashMap<String, Long>()
        for ((d, po) in portions) if (po.kind == TaskKind.READ_TEXTBOOK && po.pass == 1) finish[po.itemId] = maxOf(finish[po.itemId] ?: 0, d)
        val reviews = portions.filter { it.second.kind == TaskKind.REVIEW && (it.second.reviewInterval ?: 0) > 0 && it.second.itemId.startsWith("rv:") }
        assertTrue(reviews.size > 300)
        var exact = 0; var checked = 0
        // v9: a reading remainder moved by PrereqOrder (prerequisite order is hard) keeps the reviews of its first part
        val moved = portions.filter { it.second.detail.startsWith("دور اول · به ترتیب پیش‌نیاز") }.map { it.second.itemId }.toSet()
        for ((unit, list) in reviews.groupBy { it.second.itemId.removePrefix("rv:").substringBeforeLast(':') }) {
            if (unit in moved) continue
            var prevDay = finish[unit] ?: continue; var prevIv = 0
            for ((d, rv) in list.sortedBy { it.second.reviewInterval }) {
                val due = prevDay + (rv.reviewInterval!! - prevIv)
                assertEquals("due day of ${rv.itemId}", due, rv.dueDay)
                assertTrue("review before due ${rv.itemId}", d >= due)
                checked++; if (d == due) exact++
                prevDay = d; prevIv = rv.reviewInterval!!
            }
        }
        assertTrue("exact $exact/$checked", exact >= checked * 0.8)
        val ivs = portions.mapNotNull { it.second.reviewInterval }.toSet()
        assertTrue(ivs.containsAll(listOf(0, 1, 2, 4, 7, 12, 20)))
    }

    @Test fun passesAndPhases() {
        val r = p.medium
        assertTrue("passes ${r.stats.passesPlanned}", r.stats.passesPlanned in 3..4)
        // rule of main 2026-12-03 20:23: pass 1 of every lesson first, later passes only fill the time left — pass k is planned
        // whenever pass k−1 is in the plan in full (≥ 98 %), and pass 1 always
        val shares = r.stats.passShares
        for (k in 1..r.stats.passesPlanned) if (k == 1 || (shares.getOrNull(k - 2) ?: 0.0) >= 0.98)
            assertTrue("pass $k planned (shares $shares)", r.blocks.any { b -> b.portions.any { it.kind == TaskKind.READ_TEXTBOOK && it.pass == k } })
        // main passes finish by the 1406/04/11 safety margin (allow a couple of days)
        val lastPassRead = r.blocks.filter { b -> b.portions.any { it.kind == TaskKind.READ_TEXTBOOK && it.pass in 1..4 } }.maxOf { it.epochDay }
        assertTrue("last pass reading ${Fa.date(lastPassRead)}", lastPassRead <= r.konkurDay - 3)
        // last 2 days: only light skim, no tests
        for (d in (r.konkurDay - 2) until r.konkurDay) assertTrue(r.day(d).all { it.kind == TaskKind.SKIM })
        // تورق in the last 14 days, mocks at the exam hour in the last 30, last mock ≥ 7 days before
        assertTrue(r.blocks.any { it.kind == TaskKind.SKIM && it.epochDay in (r.konkurDay - 14)..(r.konkurDay - 3) && it.portions.any { po -> po.itemId.startsWith("sk:") } })
        val mocks = r.blocks.filter { it.kind == TaskKind.MOCK_EXAM }
        assertTrue(mocks.size >= 6)
        assertTrue(mocks.maxOf { it.epochDay } <= r.konkurDay - 7)
        assertTrue(mocks.filter { it.epochDay >= r.konkurDay - 30 }.any { it.start == 8 * 60 })
        // each mock is analysed the same day
        for (m in mocks.filter { it.portions.first().itemId.endsWith(":1") }) assertTrue(r.day(m.epochDay).any { it.kind == TaskKind.ANALYSIS && it.start > m.end })
    }

    @Test fun testsHaveExactCountsAndKonkurSlices() {
        val r = p.medium
        val ps = r.blocks.flatMap { it.portions }
        val talifi = ps.filter { it.kind == TaskKind.TEST_TALIFI }
        assertTrue(talifi.all { (it.tests ?: 0) > 0 && it.perTest != null && it.detail.contains("تست") })
        val konkur = ps.filter { it.kind == TaskKind.TEST_KONKUR && it.bookletId != null }
        assertTrue(konkur.isNotEmpty())
        for (k in konkur) {
            val b = p.data.booklets.first { it.id == k.bookletId }
            val s0 = b.subjectStart.getValue(k.subjectId)
            val n = b.questionsBySubject[k.subjectId] ?: p.data.subjectById.getValue(k.subjectId).konkurQuestions
            assertTrue("slice in range ${k.qFrom}-${k.qTo} start=$s0 n=$n item=${k.itemId} tests=${k.tests} frac=${k.fraction}", k.qFrom!! >= s0 && k.qTo!! < s0 + n)
            assertEquals(k.tests, k.qTo!! - k.qFrom!! + 1)
            assertTrue(k.detail.contains("سؤال ${Fa.digits(k.qFrom!!)} تا ${Fa.digits(k.qTo!!)}"))
            assertTrue(b.year >= 1402)
        }
        // every test block is followed by its analysis block on the same day (or carried to the next free slot)
        val blocks = r.blocks
        var withAnalysis = 0; var tb = 0
        for ((i, b) in blocks.withIndex()) if (b.portions.any { it.kind == TaskKind.TEST_TALIFI || it.kind == TaskKind.TEST_KONKUR }) {
            tb++; if (blocks.getOrNull(i + 1)?.kind == TaskKind.ANALYSIS) withAnalysis++
        }
        assertTrue("analysis after test $withAnalysis/$tb", withAnalysis >= tb * 0.9)
    }

    @Test fun videosForMathArabicAndEnglishNahaei() {
        val r = p.userStudent
        val vids = r.catalog.filter { it.kind == TaskKind.VIDEO }
        for (sid in listOf("math", "arabic", "english")) assertTrue("videos $sid", vids.any { it.subjectId == sid && it.id.startsWith("vd:") })
        // long videos are split across blocks with continuous minute ranges
        val parts = r.blocks.flatMap { it.portions }.filter { it.kind == TaskKind.VIDEO }.groupBy { it.itemId }
        val split = parts.values.filter { it.size >= 2 }
        assertTrue(split.isNotEmpty())
        for (ps in split) ps.zipWithNext().forEach { (a, b) -> assertEquals(a.videoTo, b.videoFrom) }
        // foundation (پیش‌نیاز) for from-zero subjects comes first
        val firstMath = r.blocks.flatMap { it.portions }.first { it.subjectId == "math" }
        assertTrue(firstMath.itemId.startsWith("pre:math"))
        assertTrue(r.blocks.flatMap { it.portions }.any { it.itemId.startsWith("pre:english") })
        assertTrue(r.blocks.flatMap { it.portions }.any { it.itemId.startsWith("dr:aroz") })
    }

    @Test fun nahaeiOnlyGrade12UnlessGpa() {
        val books = p.userStudent.blocks.flatMap { it.portions }.mapNotNull { it.bookId }.toSet()
        assertTrue("farsi12" in books && "dini12" in books && "english12" in books)
        assertFalse("farsi11" in books || "dini11" in books || "english11" in books)
        assertTrue(p.userStudent.blocks.any { b -> b.portions.any { it.kind == TaskKind.TASHRIHI } })
        val gpa = p.planner.plan(PlanInput(TestData.sampleUser(Preset.STUDENT).copy(gpaImprovement = true), p.settings, p.start, horizonDays = 200))
        assertTrue(gpa.catalog.any { it.id.startsWith("rd:farsi11:") })
        // v3: سرباز معلم preset = ترمیم معدل (grade 12 + the grade-11 retake courses) and سلامت و بهداشت
        assertTrue(p.userSoldier.activeSubjects.contains("farsi"))
        assertTrue(p.userSoldier.catalog.any { it.id.startsWith("rd:farsi11:") } && p.userSoldier.catalog.any { it.id.startsWith("rd:salamat12:") })
    }

    @Test fun persianDigitsEverywhere() {
        for (r in listOf(p.medium, p.userStudent)) {
            for (b in r.blocks.take(4000)) {
                assertFalse("latin digit in title: ${b.title}", p.latin(b.title))
                for (po in b.portions) if (po.subjectId != "english") {
                    assertFalse("latin digit: ${po.title}", p.latin(po.title))
                    assertFalse("latin digit: ${po.detail}", p.latin(po.detail))
                }
            }
            r.warnings.forEach { assertFalse(it, p.latin(it)) }
        }
    }

    @Test fun priorityOrder() {
        val pr = p.medium.priorities
        assertTrue(pr.getValue("literature") > pr.getValue("math"))
        assertTrue(pr.getValue("math") > pr.getValue("economy"))
        assertTrue(pr.getValue("arabic") > pr.getValue("psychology"))
        // weakness raises priority
        val sampleUser = p.userSoldier.priorities
        assertTrue(sampleUser.getValue("math") / sampleUser.getValue("history") > pr.getValue("math") / pr.getValue("history"))
    }

    @Test fun heavySubjectsEarlyInDay() {
        val r = p.medium
        var ok = 0; var n = 0
        for ((_, bs) in r.blocks.groupBy { it.epochDay }) {
            val main = bs.filter { it.portions.any { po -> po.kind.isMainStudy } && it.subjectId != null }.sortedBy { it.start }
            if (main.size < 3) continue
            val first = main.first().subjectId!!; val last = main.last().subjectId!!
            n++
            val h = mapOf("math" to 9, "arabic" to 8, "literature" to 7, "philosophy_logic" to 6, "economy" to 5, "sociology" to 3, "psychology" to 3, "history" to 2, "geography" to 1)
            if ((h[first] ?: 4) >= (h[last] ?: 4)) ok++
        }
        assertTrue("heavy first $ok/$n", ok >= n * 0.8)
    }

    @Test fun noInstituteAlignment() {
        // v3: قلم‌چی alignment and institute exams are gone; the old settings are ignored
        val prof = TestData.profile(Level.MEDIUM)
        @Suppress("DEPRECATION")
        val k = p.planner.plan(PlanInput(prof, p.settings.copy(mockInstitute = "kanoon", alignInstitute = true), p.start, horizonDays = 40))
        assertTrue(k.blocks.none { it.kind == TaskKind.INSTITUTE_EXAM })
        val plain = p.planner.plan(PlanInput(prof, p.settings, p.start, horizonDays = 40))
        assertEquals(plain.blocks.map { it.title to it.start }, k.blocks.map { it.title to it.start })
        val all = (k.blocks + p.userSoldier.blocks.take(3000)).flatMap { listOf(it.title, it.note ?: "") + it.portions.flatMap { po -> listOf(po.title, po.detail) } }
        assertTrue(all.none { it.contains("قلم‌چی") || it.contains("قلم چی") })
    }

    @Test fun weeklyAndMonthlyReview() {
        val r = p.medium
        val fridays = r.blocks.filter { LocalDate.ofEpochDay(it.epochDay).dayOfWeek == java.time.DayOfWeek.FRIDAY }.groupBy { it.epochDay }
        val withWeekly = fridays.count { (_, bs) -> bs.any { it.kind == TaskKind.WEEKLY_REVIEW || it.kind == TaskKind.MONTHLY_REVIEW || it.kind == TaskKind.MOCK_EXAM } }
        assertTrue("$withWeekly/${fridays.size}", withWeekly >= fridays.size * 0.8)
        assertTrue(r.blocks.any { it.kind == TaskKind.MONTHLY_REVIEW })
        assertTrue(r.blocks.any { it.kind == TaskKind.MINI_TEST })
        assertTrue(r.blocks.any { it.kind == TaskKind.ERROR_NOTEBOOK })
    }
}
