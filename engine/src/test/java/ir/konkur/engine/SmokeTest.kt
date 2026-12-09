package ir.konkur.engine

import org.junit.Test

class SmokeTest {
    @Test fun smoke() {
        val d = TestData.sample
        val start = JalaliDate(1405, 9, 8).toEpochDay()
        val preset = System.getenv("PRESET")?.let { Preset.valueOf(it) } ?: Preset.SOLDIER_TEACHER
        val prof = if (System.getenv("MED") != null) TestData.profile(Level.valueOf(System.getenv("MED"))) else TestData.sampleUser(preset)
        val r = Planner(d).plan(PlanInput(prof, PlanSettings(rampUp = false, weeklyAllocation = false, parallelGrades = false), start))
        println("blocks=${r.blocks.size} stats=${r.stats}")
        r.warnings.forEach { println("W: $it") }
        val byKind = r.blocks.flatMap { it.portions }.groupBy { it.kind }.mapValues { e -> e.value.sumOf { it.minutes } }
        println("KINDS: " + byKind.entries.sortedByDescending { it.value }.joinToString { "${it.key}=${it.value}" })
        val byId = r.blocks.flatMap { it.portions }.groupBy { it.itemId.substringBefore(':') }.mapValues { e -> e.value.sumOf { it.minutes } }
        println("IDS: " + byId.entries.sortedByDescending { it.value }.joinToString { "${it.key}=${it.value}" })
        r.catalog.groupBy { it.subjectId }.forEach { (sid, its) -> println("C: $sid " + its.groupBy { it.pass }.toSortedMap().map { (p, l) -> "p$p=" + l.groupBy { it.kind }.map { (k, x) -> "${k.name.take(6)}:${x.sumOf { it.minutes }.toInt() / 60}h" }.joinToString("/") }.joinToString("  ")) }
        val days = (System.getenv("DAYS") ?: "0").toInt()
        val from = System.getenv("FROM")?.let { JalaliDate.parseOrNull(it)!!.toEpochDay() } ?: start
        for (day in from until from + days) for (b in r.day(day)) {
            println("${Fa.dateWithWeekday(day)} ${Fa.range(b.start, b.end)} [${b.kind}] ${b.title} brk=${b.breakAfter}${b.note?.let { " ($it)" } ?: ""}")
            b.portions.forEach { println("    - ${it.minutes}′ ${it.title} :: ${it.detail}") }
        }
        r.subjectStatus.forEach { println("S: ${it.subjectId} prio=${"%.2f".format(it.priority)} total=${it.totalMinutes} finish=${it.projectedFinishDay?.let { d2 -> Fa.date(d2) }} left=${it.unscheduledMinutes}") }
    }
}
