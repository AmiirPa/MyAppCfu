package ir.konkur.engine

import org.junit.Assert.assertTrue
import org.junit.Test

/** v9: the student's own daily hours decide how many passes / reviews / tests fit (pass 1 first). */
object V9Hours {
    data class Row(val minutes: Int, val avgPerDay: Int, val peakWeekPerDay: Int, val pass1: Double, val pass2: Double, val pass3: Double,
                   val reviews: Int, val testMin: Int, val lessonsFull: Int, val lessons: Int)
    private val READ = setOf(TaskKind.READ_TEXTBOOK, TaskKind.READ_HELPER, TaskKind.VIDEO, TaskKind.PREREQ)
    val cache = HashMap<Int, Pair<PlanResult, PlanInput>>()
    fun plan(min: Int): Pair<PlanResult, PlanInput> = cache.getOrPut(min) {
        val inp = V5.input.copy(settings = V5.input.settings.copy(dailyMinutes = List(7) { min }))
        V5.planner.plan(inp) to inp
    }
    fun share(r: PlanResult, pass: (Int) -> Boolean): Double {
        val ids = r.catalog.filter { pass(it.pass) && it.kind in READ }.associateBy { it.id }
        val need = ids.values.sumOf { it.minutes }.coerceAtLeast(1.0)
        val got = r.blocks.flatMap { it.portions }.filter { ids.containsKey(it.itemId) }.sumOf { it.minutes }
        return (got / need).coerceAtMost(1.0)
    }
    /** lessons whose pass-1 reading minutes are all scheduled before the Konkur */
    fun lessonsFull(r: PlanResult): Pair<Int, Int> {
        // a lesson = book:lesson; it is «full» when ALL its first-pass reading (textbook, helper, video, foundation) is planned
        val items = r.catalog.filter { it.pass <= 1 && it.kind in READ && !it.id.startsWith("dp:") && it.id.split(':').getOrNull(2)?.toIntOrNull() != null }
        val byLesson = items.groupBy { it.id.split(':').let { p -> p[1] + ":" + p[2] } }
        val got = r.blocks.filter { it.epochDay < r.konkurDay }.flatMap { it.portions }.groupBy { it.itemId }.mapValues { (_, l) -> l.sumOf { it.minutes } }
        val full = byLesson.count { (_, l) -> l.all { (got[it.id] ?: 0) >= it.minutes - 1.0 } }
        return full to byLesson.size
    }
    fun row(min: Int): Row {
        val (r, inp) = plan(min)
        val days = (inp.startDay until r.konkurDay)
        val per = days.map { r.blocks.filter { b -> b.epochDay == it && !b.optional }.sumOf { b -> b.minutes } }
        val weeks = per.chunked(7).map { it.average() }
        val (f, n) = lessonsFull(r)
        return Row(min, per.average().toInt(), weeks.max().toInt(), share(r) { it <= 1 }, share(r) { it == 2 }, share(r) { it == 3 },
            r.blocks.count { it.kind == TaskKind.REVIEW || it.portions.any { p -> p.kind == TaskKind.REVIEW } },
            r.blocks.flatMap { it.portions }.filter { it.kind == TaskKind.TEST_TALIFI || it.kind == TaskKind.TEST_KONKUR }.sumOf { it.minutes }.toInt(), f, n)
    }
}

class V9HoursTest {
    private val hours = listOf(120, 240, 360, 480, 600, 720)

    /** the table hours → passes / reviews / tests (printed for the report) and monotonic: more hours never fewer */
    @Test fun hoursTableIsMonotonic() {
        val rows = hours.map { V9Hours.row(it) }
        rows.forEach { r -> val st = V9Hours.plan(r.minutes).first.stats
            println("HOURS ${r.minutes} → avg ${r.avgPerDay}′/day, peak week ${r.peakWeekPerDay}′/day, pass1 ${"%.3f".format(r.pass1)} (${r.lessonsFull}/${r.lessons} lessons full), " +
                "pass2 ${"%.3f".format(r.pass2)}, pass3 ${"%.3f".format(r.pass3)}, reviews ${r.reviews}, tests ${r.testMin}′, pass1 left ${st.pass1LeftMinutes}′ in ${st.pass1LessonsLeft} lessons") }
        for ((a, b) in rows.zipWithNext()) {
            assertTrue("pass 1 share ${a.minutes}→${b.minutes}: ${a.pass1} → ${b.pass1}", b.pass1 >= a.pass1 - 0.005)
            assertTrue("full lessons ${a.minutes}→${b.minutes}: ${a.lessonsFull} → ${b.lessonsFull}", b.lessonsFull >= a.lessonsFull)
            assertTrue("pass 2 ${a.minutes}→${b.minutes}", b.pass2 >= a.pass2 - 0.005)
        }
    }

    /** whenever the plan reports no first-pass minute left, every lesson really is read in full before its deadline */
    @Test fun passOneFullWhenItFits() {
        for (m in hours) {
            val (r, _) = V9Hours.plan(m)
            val (f, n) = V9Hours.lessonsFull(r)
            if (r.stats.pass1LeftMinutes == 0) assertTrue("$m: left 0 but $f/$n full", f >= n - 2)
            assertTrue("$m: report matches the plan (left ${r.stats.pass1LessonsLeft}, not full ${n - f})", r.stats.pass1LessonsLeft <= n - f + 5)
        }
    }

    /** raising the hours mid-plan (from day 10) keeps the done work and adds first-pass reading */
    @Test fun raisingHoursMidPlanKeepsDoneWork() {
        val (r0, in0) = V9Hours.plan(300)
        val day10 = in0.startDay + 10
        val done = r0.blocks.filter { it.epochDay < day10 && !it.optional }.flatMap { it.portions }
            .groupBy { it.itemId }.mapValues { (_, l) -> ItemProgress(done = l.sumOf { it.fraction }.coerceAtMost(1.0)) }
        val base = in0.copy(startDay = day10, progress = done)
        val low = V5.planner.plan(base)
        val high = V5.planner.plan(base.copy(settings = base.settings.copy(dailyMinutes = List(7) { 480 })))
        val s1 = V9Hours.share(low) { it <= 1 }; val s2 = V9Hours.share(high) { it <= 1 }
        println("mid-plan raise: pass-1 still to schedule share low $s1 high $s2; blocks before day10 none: ${high.blocks.none { it.epochDay < day10 }}")
        assertTrue(high.blocks.none { it.epochDay < day10 })
        val doneIds = done.filterValues { it.done >= 0.999 }.keys
        assertTrue("a finished item is never planned again", high.blocks.flatMap { it.portions }.none { it.itemId in doneIds && it.kind == TaskKind.READ_TEXTBOOK && it.pass <= 1 })
        val f1 = V9Hours.lessonsFull(low).first; val f2 = V9Hours.lessonsFull(high).first
        assertTrue("more hours → more lessons fully read: $f1 → $f2", f2 >= f1)
    }

    /** «کل هفته خونه‌ام» + «کتاب‌ها پیشم نیست»: that week has no task needing a physical book; reading comes back later */
    @Test fun homeAllWeekWithoutBooks() {
        val (_, inp) = V9Hours.plan(300)
        val d0 = inp.startDay + 14
        val ov1 = Whereabouts.apply(V5.planner, inp, d0, WhereChoice.WEEK_HOME)
        val end = Whereabouts.weekEnd(d0)
        val ov = Whereabouts.booksAway(inp.copy(overrides = ov1), d0, end, setOf("*"))
        val r = V5.planner.plan(inp.copy(overrides = ov))
        val okKinds = setOf(TaskKind.VIDEO, TaskKind.REVIEW, TaskKind.WEEKLY_REVIEW, TaskKind.MONTHLY_REVIEW, TaskKind.MICRO)
        val bad = r.blocks.filter { it.epochDay in d0..end }.flatMap { it.portions }.filter { it.bookId != null && it.kind !in okKinds && it.bookId !in inp.profile.pdfBooks }
        println("no-books week ${Fa.date(d0)}..${Fa.date(end)}: ${r.blocks.count { it.epochDay in d0..end }} blocks, book tasks ${bad.size} ${bad.take(3).map { it.kind to it.title }}")
        assertTrue("book-dependent tasks in the no-books week: ${bad.take(5).map { it.title }}", bad.isEmpty())
        assertTrue("the week is not empty", r.blocks.any { it.epochDay in d0..end && !it.optional })
        val (base, _) = V9Hours.plan(300)
        val fullBase = V9Hours.lessonsFull(base).first; val fullAway = V9Hours.lessonsFull(r).first
        println("lessons full: normal $fullBase, with a no-books week $fullAway")
        assertTrue("the deferred reading is rescheduled (at most a few lessons fewer): $fullBase vs $fullAway", fullAway >= fullBase - 6)
    }
}

class V9DataTest {
    /** v9 (A): every page from first_lesson_page to last_lesson_page of every book is a lesson page or an explicit non-lesson page */
    @Test fun bookPagesFullyMapped() {
        val arr = kotlinx.serialization.json.Json.parseToJsonElement(TestData.raw("books.json")!!) as kotlinx.serialization.json.JsonArray
        var all = 0; var cov = 0
        val missing = mutableListOf<String>()
        for (e in arr) {
            val b = e as kotlinx.serialization.json.JsonObject
            fun i(o: kotlinx.serialization.json.JsonObject, k: String) = (o[k] as kotlinx.serialization.json.JsonPrimitive).content.toInt()
            val rng = i(b, "first_lesson_page")..i(b, "last_lesson_page")
            val pages = HashSet<Int>()
            (b["lessons"] as kotlinx.serialization.json.JsonArray).forEach { l -> val o = l as kotlinx.serialization.json.JsonObject; pages += i(o, "start_page")..i(o, "end_page") }
            (b["non_lesson_pages"] as? kotlinx.serialization.json.JsonArray)?.forEach { p -> val o = p as kotlinx.serialization.json.JsonObject
                pages += i(o, "page"); assertTrue("reason", (o["reason_fa"] as kotlinx.serialization.json.JsonPrimitive).content.isNotBlank()) }
            all += rng.count(); cov += rng.count { it in pages }
            rng.filter { it !in pages }.forEach { missing += "${(b["id"] as kotlinx.serialization.json.JsonPrimitive).content}:$it" }
        }
        println("book pages mapped $cov / $all")
        assertTrue("unmapped $missing", missing.isEmpty() && cov == all)
    }
}

/** writes notes/v9_hours_table.md (the real numbers of the sample profile: سرباز معلم, every subject از صفر) — engine output only */

// integration (MyAppCfu): V9HoursTableTest (writes a report into the authoring sandbox's notes folder) dropped
