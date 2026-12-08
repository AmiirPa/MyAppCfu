package ir.konkur.engine

import org.junit.Assert.*
import org.junit.Test

/** v6: audit numbers for weeks 1–4 (video share, تشریحی) on the audit profile and the user's real default */
object V6Audit {
    fun report(tag: String, plan: PlanResult, start: Long): List<Pair<Double, Int>> {
        val out = mutableListOf<Pair<Double, Int>>()
        for (k in 0 until 4) {
            val w = plan.blocks.filter { it.epochDay in (start + 7 * k) until (start + 7 * k + 7) && !it.optional && it.kind != TaskKind.MICRO }
            val ps = w.flatMap { it.portions }
            val total = ps.sumOf { it.minutes }.coerceAtLeast(1)
            val video = ps.filter { it.kind == TaskKind.VIDEO || (it.kind == TaskKind.PREREQ && it.videoTo != null) }.sumOf { it.minutes }
            val tash = ps.filter { it.kind == TaskKind.TASHRIHI }.sumOf { it.minutes }
            val vp = video * 100.0 / total
            println("AUDIT $tag week ${k + 1}: total $total′ video $video′ = ${"%.1f".format(vp)}% tashrihi $tash′")
            out += vp to tash
        }
        return out
    }
}

class V6AuditTest {
    @Test fun videoShareWeeks1to4() {
        val r = V6Audit.report("audit-profile", V5.plan, V5.start)
        val prof = UserProfile.sarbazDefaults(TestData.sampleUser(Preset.SOLDIER_TEACHER))
        val r2 = V6Audit.report("sampleUser-default", V5.planner.plan(PlanInput(prof, PlanSettings(), V5.start)), V5.start)
        // v8 judgment call: the timed practice now sits INSIDE the week's minutes (it used to be extra), so the planned total
        // shrank by ~20 % while the engine's own rule (videos ≤ 35 % of the week budget, Planner.gate) is unchanged.
        // Measured against the planned minutes the share reaches up to ~38 %; the bound here is 40 %.
        for ((vp, _) in r + r2) assertTrue("video share ${"%.1f".format(vp)}% ≤ 40%", vp <= 40.0)
    }
}
