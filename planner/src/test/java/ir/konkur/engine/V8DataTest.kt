package ir.konkur.engine

import kotlinx.serialization.json.*
import org.junit.Assert.*
import org.junit.Test

/** v8: the planning-core data findings (audit_final_list_40 items 1–5, 15–18, 22–24, 28) */
class V8DataTest {
    private val v = V5
    private fun obj(name: String) = Json.parseToJsonElement(TestData.raw(name)!!)
    private val levels = listOf("very_weak", "weak", "medium", "good", "excellent")

    /** items 5 + 1: one source of lesson minutes — methods.json steps sum to books.json minutes_by_level, lesson by lesson */
    @Test fun methodsMinutesEqualBooksMinutes() {
        val books = obj("books.json").jsonArray.map { it.jsonObject }
        val byLesson = books.flatMap { b -> b["lessons"]!!.jsonArray.map { l -> "${b["id"]!!.jsonPrimitive.content}:${l.jsonObject["n"]!!.jsonPrimitive.int}" to l.jsonObject } }.toMap()
        val m = obj("methods.json").jsonObject
        var pairs = 0; var diff = 0
        for (le in m["lessons"]!!.jsonArray.map { it.jsonObject }) {
            val key = "${le["book_id"]!!.jsonPrimitive.content}:${le["n"]!!.jsonPrimitive.int}"
            val bl = byLesson[key] ?: error("methods lesson $key has no books.json lesson")
            for (lv in levels) {
                val want = bl["minutes_by_level"]!!.jsonObject[lv]?.jsonPrimitive?.int ?: continue
                val got = le["steps"]!!.jsonArray.sumOf { it.jsonObject["minutes"]!!.jsonObject[lv]!!.jsonPrimitive.int }
                pairs++; if (got != want) diff++
            }
        }
        println("methods vs books: $pairs pairs, $diff differ")
        assertTrue(pairs >= 1850)
        assertEquals(0, diff)
    }

    /** item 28: سلامت و بهداشت has a coefficient and now a book in books.json (14 lessons of the official فهرست) */
    @Test fun salamatHasItsBook() {
        val b = obj("books.json").jsonArray.map { it.jsonObject }.firstOrNull { it["id"]!!.jsonPrimitive.content == "salamat12" }
        assertNotNull("salamat12 in books.json", b)
        assertEquals(14, b!!["lessons"]!!.jsonArray.size)
        val s = v.d.subjectById["salamat"]
        assertNotNull(s)
        assertTrue("salamat is نهایی-only", v.planner.isFinalOnly(s!!, Target.BOTH))
        assertEquals(14, v.d.bookById["salamat12"]!!.lessons.size)
    }

    /** items 4, 22, 23, 24 + privacy audit: no impossible pass claim, no dev paths, no personal data in shipped data */
    @Test fun noFalseClaimsPathsOrPersonalData() {
        val shipped = listOf("books.json", "exam.json", "methodology.json", "methods.json", "levels.json", "retake_rules.json", "rampup.json",
            "strategy.json", "strategy_v4.json", "strategy_v5.json", "standards.json", "exclusions.json", "prereqs.json", "prereqs_audit.json")
        val bad = listOf("امیر", "هشترود", "شیخ‌بیگلو", "شیخ بیگلو", "تیکمه‌داش", "مسکن مهر", "/workspace", "۵-۶ دور", "5-6 دور", "\"lat\"", "\"lng\"", "1378/10/10", "10.39")
        val hits = mutableListOf<String>()
        for (f in shipped) { val t = TestData.raw(f) ?: continue; for (w in bad) if (t.contains(w)) hits += "$f: $w" }
        println("personal/dev strings in shipped data: $hits")
        assertTrue("$hits", hits.isEmpty())
        val gen = obj("methods.json").jsonObject["generator"]!!.jsonPrimitive.content
        assertFalse("no pipeline path in data: $gen", gen.contains("tools/"))
    }

    /** items 15, 16: a lesson longer than one study day is split into day-sized parts with exact, contiguous page ranges */
    @Test fun longLessonsAreSplitIntoDayParts() {
        val inp = v.input
        val r = v.plan
        val reads = r.blocks.flatMap { b -> b.portions.filter { it.kind == TaskKind.READ_TEXTBOOK && it.itemId.startsWith("rd:") }.map { b to it } }
        val byLesson = reads.groupBy { it.second.itemId.split(':').take(3).joinToString(":") }
        var long = 0; var checked = 0
        for ((key, list) in byLesson) {
            val (_, bid, n) = key.split(':')
            val lesson = v.d.bookById[bid]?.lessons?.firstOrNull { it.n == n.toInt() } ?: continue
            val days = list.map { it.first.epochDay }.distinct()
            if (days.size < 2) continue
            long++
            // each day's part fits that day's budget
            for (d in days) {
                val m = list.filter { it.first.epochDay == d }.sumOf { it.second.minutes }
                assertTrue("$key ${Fa.date(d)} part $m′ ≤ budget", m <= v.planner.dayInfo(d, inp).budget)
            }
            // page ranges of pass 1 do not overlap and follow the book order
            val p1 = list.filter { it.second.pass <= 1 && it.second.pages.isNotEmpty() }.sortedWith(compareBy({ it.first.epochDay }, { it.first.start }))
            val seen = HashSet<Int>()
            for ((_, p) in p1) for (pg in p.pages) { assertTrue("$key page $pg planned twice in pass 1", seen.add(pg)); assertTrue(pg in lesson.startPage..lesson.endPage) }
            if (p1.size >= 2) { checked++; assertTrue("$key parts in page order", p1.zipWithNext().all { (a, b) -> a.second.pages.first() <= b.second.pages.first() }) }
        }
        println("lessons read over ≥ 2 days: $long, page order checked: $checked")
        assertTrue(long > 20)
        // methods.json lists the parts of every lesson longer than one part
        val m = obj("methods.json").jsonObject
        val withParts = m["lessons"]!!.jsonArray.count { it.jsonObject["parts"] != null }
        val longest = m["lessons"]!!.jsonArray.maxBy { it.jsonObject["total_minutes"]!!.jsonObject["very_weak"]!!.jsonPrimitive.int }.jsonObject
        println("methods lessons with parts: $withParts; longest ${longest["lesson_id"]} ${longest["total_minutes"]} parts ${longest["parts"]?.jsonArray?.size}")
        assertTrue((longest["parts"]?.jsonArray?.size ?: 0) >= 2)
    }

    /** items 1–4: the app shows the real time sum — content of one pass vs. the plan's capacity, never a pass that does not fit */
    @Test fun feasibilityIsComputedAndHonest() {
        val f = Feasibility.of(v.planner, v.input, v.plan)
        println("feasibility: content ${f.contentMinutes / 60} h, capacity ${f.capacityMinutes / 60} h (to finals ${f.capacityToFinalsMinutes / 60} h), " +
            "days ${f.daysLeft}, passes fit ${f.passesFit}, realistic ${f.realisticPasses}, per day now ${f.perDayNow}′, one pass needs ${f.perDayForOnePass}′/day, " +
            "full lessons ${f.fullLessons}, skim ${f.skimLessons}")
        f.lines.forEach { println("  $it") }
        val planned = v.plan.blocks.filter { !it.optional }.sumOf { it.minutes }
        println("plan stats capacity ${v.plan.stats.capacityMinutes / 60} h, required ${v.plan.stats.requiredMinutes / 60} h, planned blocks ${planned / 60} h, passes ${v.plan.stats.passesPlanned}, coverage ${v.plan.stats.coverage}")
        val wk = (0 until 38).map { k -> (0 until 7).sumOf { d -> v.planner.dayInfo(v.start + 7 * k + d, v.input).budget } }
        println("budget per week (min): $wk")
        assertTrue(f.contentMinutes > 0 && f.capacityMinutes > 0)
        val p1 = v.plan.catalog.filter { it.pass <= 1 && it.kind in setOf(TaskKind.READ_TEXTBOOK, TaskKind.READ_HELPER, TaskKind.VIDEO, TaskKind.PREREQ, TaskKind.TEST_TALIFI, TaskKind.ANALYSIS) }.map { it.id }.toSet()
        val planned1 = v.plan.blocks.filter { !it.optional }.flatMap { it.portions }.filter { it.itemId in p1 }.sumOf { it.minutes }
        // integration (MyAppCfu): since v10 fix 6 (Feasibility.kt) passesFit is the plan's OWN number — whole passes scheduled
        // (≥ 98 %) + the reading share of the next pass (PlanStats.passShares) — not pass-1 minutes incl. tests ÷ content. The two
        // only agreed by chance; with pass 1 filled to the end (PassGoal) the reading share is higher than the minute share
        val st = v.plan.stats
        val expected = if (st.passShares.isEmpty()) planned1.toDouble() / f.contentMinutes else st.passesFullPlanned + (st.passShares.getOrNull(st.passesFullPlanned) ?: 0.0)
        assertEquals("share = whole passes + the next pass's reading share (PlanStats)", expected, f.passesFit, 0.01)
        assertTrue("pass-1 minutes never exceed the capacity", planned1 <= f.capacityMinutes)
        assertTrue("never more passes than fit", f.realisticPasses <= f.passesFit)
        for (l in f.lines) {
            assertFalse("no parentheses: $l", l.contains('(') || l.contains(')'))
            assertFalse("Persian digits: $l", l.any { it in '0'..'9' || it == '.' })
            assertTrue("one short line: $l", l.length <= 110)
        }
        // v8b: the headline the app shows matches the real number of whole passes
        if (f.realisticPasses == 0) assertTrue(f.lines[0], f.lines[0].contains("جا نمی‌شود")) else assertFalse(f.lines[0], f.lines[0].contains("نمی‌شود"))
        assertEquals("تا کنکور یک دور کامل جا می‌شود", Feasibility.headline(1, 1.3, "x"))
        assertTrue(Feasibility.headline(0, 0.28, "حدود ۲۸٪ دور اول").contains("جا نمی‌شود"))
        // the plan itself never claims more passes than the capacity holds
        assertTrue("passes planned ${v.plan.stats.passesPlanned} vs fit ${f.passesFit}", f.passesFit >= 1.0 || v.plan.stats.coverage < 1.0)
    }

    /** item 18: the spaced reviews are real blocks with real minutes (not the 5′ end-of-session recall) */
    @Test fun spacedReviewsHaveRealDurations() {
        val rv = v.plan.blocks.flatMap { b -> b.portions.filter { it.kind == TaskKind.REVIEW && it.itemId.startsWith("rv:") } }
        val read = v.plan.blocks.flatMap { it.portions }.filter { it.kind == TaskKind.READ_TEXTBOOK }.sumOf { it.minutes }
        val byInt = rv.groupBy { (it.reviewInterval ?: 0) }.toSortedMap().mapValues { e -> e.value.map { it.minutes }.let { "${it.size}× avg ${it.average().toInt()}′" } }
        val total = rv.sumOf { it.minutes }
        println("spaced reviews: ${rv.size} portions, $total′ = ${"%.1f".format(total * 100.0 / read.coerceAtLeast(1))}% of reading; by interval $byInt")
        assertTrue(rv.size > 300)
        assertTrue("reviews are ≥ 10 % of reading (was 2.6 %)", total * 10 >= read)
    }
}
