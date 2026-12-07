package ir.konkur.engine

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * v9 row 51: where the pass minutes go, per subject and per kind, and how many passes fit per daily-hours setting.
 * Writes notes/v9_pass_budget.md (sample profile: سرباز معلم, every subject «از صفر», عروض از صفر).
 */
object PassBudget {
    val READ = setOf(TaskKind.READ_TEXTBOOK, TaskKind.READ_HELPER, TaskKind.VIDEO, TaskKind.PREREQ)
    fun cat(id: String, k: TaskKind): String = when {
        k == TaskKind.VIDEO -> "video"
        k == TaskKind.READ_TEXTBOOK -> "textbook"
        k == TaskKind.READ_HELPER -> "helper (درسنامه/کمک‌درسی)"
        k == TaskKind.PREREQ -> "foundation practice"
        k == TaskKind.ANALYSIS -> "analysis"
        k.isTest -> "tests"
        k == TaskKind.TASHRIHI -> "تشریحی"
        k == TaskKind.FINAL_PREP -> "نهایی-only pages"
        else -> k.name.lowercase()
    }
    /** a pass-k item is «done» when its minutes are planned before [until] */
    fun passShare(r: PlanResult, k: Int, until: Long): Double {
        val ids = r.catalog.filter { it.pass == k && it.kind in READ && !it.id.startsWith("dp:") }.associateBy { it.id }
        val need = ids.values.sumOf { it.minutes }
        if (need < 1) return Double.NaN
        val got = r.blocks.filter { it.epochDay < until }.flatMap { it.portions }.filter { ids.containsKey(it.itemId) }.groupBy { it.itemId }
            .entries.sumOf { (id, l) -> minOf(l.sumOf { it.minutes }.toDouble(), ids.getValue(id).minutes) }
        return got / need
    }
    fun lessonTests(r: PlanResult, k: Int): Double {
        val ts = r.blocks.flatMap { it.portions }.filter { it.kind == TaskKind.TEST_TALIFI && it.pass == k && it.itemId.startsWith("tt:") }
        val lessons = ts.map { it.itemId.split(':').let { p -> p[1] + ":" + p[2] } }.toSet().size
        return if (lessons == 0) 0.0 else ts.sumOf { it.tests ?: 0 }.toDouble() / lessons
    }
    fun reviewsPerLesson(r: PlanResult): Double {
        val rv = r.blocks.flatMap { it.portions }.filter { it.kind == TaskKind.REVIEW && it.itemId.startsWith("rv:") }
        val lessons = r.catalog.filter { it.pass <= 1 && it.kind == TaskKind.READ_TEXTBOOK }.size.coerceAtLeast(1)
        return rv.size.toDouble() / lessons
    }
    /** a sample profile's levels (memory 2026-11-28): از صفر in math, Arabic, English and عروض; weak elsewhere */
    fun sampleUser(): UserProfile = V5.prof.copy(levels = V5.d.subjects.associate { it.id to (if (it.id in setOf("math", "arabic", "english")) Level.ZERO else Level.WEAK) },
        zeroTopics = setOf("aroz"))
    fun fullPasses(r: PlanResult, until: Long): Int { var n = 0; for (k in 1..5) { val s = passShare(r, k, until); if (s.isNaN() || s < 0.98) break; n++ }; return n }
}

// integration (MyAppCfu): the report writer V9PassBudgetTest (wrote into the authoring sandbox) dropped; PassBudget is used by V9DayTimeTest
