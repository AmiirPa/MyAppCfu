package ir.konkur.engine

import kotlinx.serialization.Serializable

/**
 * v7 no-repeat message pools. Every message has a stable id, a level (1–3 warnings, 0 encouragement), a sentence
 * structure tag and an opening word. [MessagePicker] keeps a persisted history of shown ids per pool: nothing repeats
 * until the pool (filtered by level) is exhausted, and two consecutive messages never share their structure or their
 * opening word. Placeholders are filled with real values ({s} subject, {l} lesson, {m} minutes, {c} coverage,
 * {k} streak, {x} coverage cost). The same picker serves tips and quotes (any id list).
 */
data class Msg(val id: String, val level: Int, val structure: String, val text: String) {
    val opening: String get() = text.trim().split(' ', '،', '.', '!', '؟').firstOrNull { it.isNotBlank() } ?: ""
}

data class Fill(val subject: String = "درس", val lesson: String = "بعدی", val minutes: Int = 25, val coverage: Double = 0.0,
                val streak: Int = 0, val cost: Double = 0.0)

object MessagePools {
    private fun parse(raw: String, prefix: String): List<Msg> = raw.lines().map { it.trim() }.filter { it.isNotBlank() && it.contains('|') }
        .mapIndexed { i, line ->
            val (lv, st, tx) = line.split('|', limit = 3)
            Msg("$prefix${lv}_${i + 1}", if (lv == "E") 0 else lv.toInt(), st, tx.trim())
        }

    val warnings: List<Msg> by lazy { parse(V7Warn.RAW_1, "w") + parse(V7Warn.RAW_2, "w") + parse(V7Warn.RAW_3, "w") }
    val encouragements: List<Msg> by lazy {
        val a = parse(V7Cheer.RAW_1, "e1_"); val b = parse(V7Cheer.RAW_2, "e2_"); val c = parse(V7Cheer.RAW_3, "e3_")
        a + b + c
    }

    fun fill(t: String, f: Fill): String {
        var s = t.replace("{s}", f.subject).replace("{l}", f.lesson).replace("{m}", Fa.digits(f.minutes))
            .replace("{c}", Fa.percent(f.coverage)).replace("{k}", Fa.digits(f.streak))
            .replace("{x}", Fa.digits(((f.cost * 10).toInt() / 10.0).toString()).replace('.', '٫'))
        s = s.replace("٪٪", "٪")
        return Fa.text(s)
    }
}

@Serializable
data class PickHistory(val shown: Map<String, List<String>> = emptyMap(), val lastStructure: Map<String, String> = emptyMap(),
                       val lastOpening: Map<String, String> = emptyMap())

class MessagePicker(var history: PickHistory = PickHistory()) {
    /**
     * Picks from [pool] (key [poolKey] for the history): not shown since the pool was last exhausted, different
     * structure and opening word than the previous pick. [seed] makes the choice deterministic for tests.
     */
    fun pick(poolKey: String, pool: List<Msg>, seed: Long = System.nanoTime()): Msg? {
        if (pool.isEmpty()) return null
        val shown = history.shown[poolKey].orEmpty().toMutableList()
        var fresh = pool.filter { it.id !in shown.toSet() }
        if (fresh.isEmpty()) { shown.clear(); fresh = pool }
        val ls = history.lastStructure[poolKey]; val lo = history.lastOpening[poolKey]
        val best0 = fresh.filter { it.structure != ls && it.opening != lo }.ifEmpty { fresh.filter { it.opening != lo } }.ifEmpty { fresh }
        // pick from the most common remaining structure first, so the end of a cycle never runs out of variety
        val count = fresh.groupingBy { it.structure }.eachCount()
        val top = best0.maxOf { count[it.structure] ?: 0 }
        val best = best0.filter { (count[it.structure] ?: 0) == top }
        val m = best[Math.floorMod(seed, best.size.toLong()).toInt()]
        shown += m.id
        history = history.copy(shown = history.shown + (poolKey to shown.takeLast(pool.size)),
            lastStructure = history.lastStructure + (poolKey to m.structure), lastOpening = history.lastOpening + (poolKey to m.opening))
        return m
    }

    fun warning(level: Int, f: Fill, seed: Long = System.nanoTime()): String? =
        pick("warn$level", MessagePools.warnings.filter { it.level == level }, seed)?.let { MessagePools.fill(it.text, f) }

    fun encouragement(f: Fill, seed: Long = System.nanoTime()): String? =
        pick("cheer", MessagePools.encouragements, seed)?.let { MessagePools.fill(it.text, f) }

    /** tips / quotes: any list of ids with their texts; no repeat until exhausted */
    fun pickId(poolKey: String, ids: List<String>, seed: Long = System.nanoTime()): String? =
        pick(poolKey, ids.map { Msg(it, 0, "x", it) }, seed)?.id
}
