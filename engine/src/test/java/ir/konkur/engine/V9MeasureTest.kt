package ir.konkur.engine

import org.junit.Test

/** v9 scratch: numbers behind the pass-coverage design (prints only). */
class V9MeasureTest {
    private val v = V5
    @Test fun measure() {
        val main = setOf(TaskKind.READ_TEXTBOOK, TaskKind.READ_HELPER, TaskKind.VIDEO, TaskKind.PREREQ, TaskKind.TEST_TALIFI, TaskKind.ANALYSIS, TaskKind.TEST_KONKUR)
        val byPass = v.plan.catalog.filter { it.kind in main && !it.id.startsWith("dp:") }.groupBy { it.pass }.mapValues { (_, l) -> l.sumOf { it.minutes } / 60 }
        println("catalog MAIN hours by pass: $byPass")
        val kinds = v.plan.catalog.groupBy { it.pass to it.kind }.mapValues { (_, l) -> (l.sumOf { it.minutes } / 60).toInt() }
        println("catalog hours by pass/kind: $kinds")
        val kd = v.plan.konkurDay
        val ramp = (v.start until kd).sumOf { v.planner.dayInfo(it, v.input).budget }
        val noRampIn = v.input.copy(settings = v.input.settings.copy(rampUp = false))
        val flat = (v.start until kd).sumOf { v.planner.dayInfo(it, noRampIn).budget }
        println("days ${kd - v.start}; capacity ramp ${ramp / 60} h, no-ramp (routine targets) ${flat / 60} h")
        val wk = (0 until ((kd - v.start) / 7).toInt()).map { k -> (0 until 7).sumOf { d -> v.planner.dayInfo(v.start + 7 * k + d, noRampIn).budget } / 7 }
        println("no-ramp avg min/day per week: $wk")
        val types = (v.start until v.start + 7).map { v.planner.dayTypeFor(it, v.input) to v.planner.dayInfo(it, noRampIn).budget }
        println("week1 types: $types")
        val planned = v.plan.blocks.filter { !it.optional }.groupBy { b -> b.portions.firstOrNull()?.pass ?: 0 }.mapValues { (_, l) -> l.sumOf { it.minutes } / 60 }
        println("planned hours by pass of first portion: $planned; stats ${v.plan.stats}")
    }
}
