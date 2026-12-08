package ir.konkur.engine
import org.junit.Test
class DumpTest {
    @Test fun dump() {
        val v = V5
        val kd = v.planner.konkurDay(v.input.settings)
        val ps = v.plan.blocks.filter { it.epochDay <= kd }.flatMap { b -> b.portions.map { b.epochDay to it } }
        for ((sid, l) in ps.groupBy { it.second.subjectId }) {
            val byKind = l.groupBy { "${it.second.kind}/p${it.second.pass}" }.mapValues { e -> e.value.sumOf { it.second.minutes } }
            println("$sid total=${l.sumOf { it.second.minutes }} $byKind")
        }
        val weeks = v.plan.blocks.filter { !it.optional }.groupBy { (it.epochDay - v.start) / 7 }.toSortedMap().map { (k, b) -> "w${k + 1}=${b.sumOf { it.minutes }}" }
        println(weeks.joinToString(" "))
        println("unscheduled ${v.plan.unscheduled.size} mins=${v.plan.stats.unscheduledMinutes}")
    }
}
