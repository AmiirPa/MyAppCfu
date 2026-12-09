package ir.konkur.engine

import kotlinx.serialization.json.*

/**
 * v5: lesson prerequisites (data/prereqs.json, overridden key by key by data/prereqs_audit.json).
 * Keys are "bookId:lesson" or foundation units "pre:subjectId:n". Only hard prerequisites constrain the order.
 */
class Prereqs(val hard: Map<String, List<String>> = emptyMap(), val soft: Map<String, List<String>> = emptyMap(),
              val assumptions: List<String> = emptyList(), val loaded: Boolean = false,
              /** books whose lessons the file rules on (hard, soft or «none») */
              val books: Set<String> = (hard.keys + soft.keys).map { it.substringBefore(':') }.toSet()) {
    fun of(key: String): List<String> = hard[key].orEmpty()

    /** [other] wins for every key it defines */
    fun merge(other: Prereqs): Prereqs {
        if (!other.loaded) return this
        // the audit file rules alone on every book it mentions; ours fills the books it does not mention
        val keep = hard.filterKeys { it.substringBefore(':') !in other.books && !it.startsWith("pre:") }
        return Prereqs(keep + other.hard, soft.filterKeys { it.substringBefore(':') !in other.books } + other.soft, other.assumptions + assumptions, true, books + other.books)
    }

    companion object {
        private fun list(e: JsonElement?): List<String> = when (e) {
            is JsonArray -> e.mapNotNull { (it as? JsonPrimitive)?.contentOrNull ?: (it as? JsonObject)?.let { o -> (o["key"] ?: o["id"] ?: o["lesson"])?.let { x -> (x as? JsonPrimitive)?.contentOrNull } } }
            is JsonPrimitive -> e.contentOrNull?.split(',', '،')?.map { it.trim() }?.filter { it.isNotEmpty() }.orEmpty()
            else -> emptyList()
        }
        private fun map(e: JsonElement?): Map<String, List<String>> = when (e) {
            is JsonObject -> e.entries.associate { (k, v) -> k to list(if (v is JsonObject) (v["requires"] ?: v["prereqs"] ?: v["hard"]) else v) }.filterValues { it.isNotEmpty() }
            is JsonArray -> e.mapNotNull { x -> (x as? JsonObject)?.let { o ->
                val k = (o["lesson"] ?: o["key"] ?: o["id"])?.let { (it as? JsonPrimitive)?.contentOrNull } ?: return@let null
                k to list(o["requires"] ?: o["prereqs"] ?: o["hard"] ?: o["after"]) } }.filter { it.second.isNotEmpty() }.toMap()
            else -> emptyMap()
        }

        /** prereqs_audit.json foundation ids → engine foundation units */
        val FOUNDATION_IDS = mapOf(
            "math7_integers" to "pre:math:1", "math7_algebra" to "pre:math:2", "math8_powers_roots" to "pre:math:3", "math8_fractions" to "pre:math:4",
            "math8_algebra" to "pre:math:5", "math_stats_basic" to "pre:math:6", "math9_sets" to "pre:math:7", "math9_real_powers" to "pre:math:8",
            "math9_identities" to "pre:math:9", "math9_line" to "pre:math:10", "math9_rational" to "pre:math:11",
            "ar7_ism" to "pre:arabic:1", "ar7_fel_mazi" to "pre:arabic:2", "ar8_mozare_amr" to "pre:arabic:3", "ar8_nafy_mostaqbal" to "pre:arabic:4",
            "ar9_sarf_vazn" to "pre:arabic:5", "ar9_jomle" to "pre:arabic:6",
            "prospect1" to "pre:english:1", "prospect2" to "pre:english:3", "prospect3" to "pre:english:4", "aroz_haja" to "pre:literature:1")

        private fun norm(k: String): String = if (k.startsWith("PREREQ:")) FOUNDATION_IDS[k.removePrefix("PREREQ:")] ?: k else k

        /** audit format: {"subjects": {sid: {"edges": [{lesson, requires, kind}]}}, "cross_subject": [...]} */
        private fun auditFormat(o: JsonObject): Prereqs? {
            val subs = o["subjects"] as? JsonObject ?: return null
            val hard = LinkedHashMap<String, MutableList<String>>(); val soft = LinkedHashMap<String, MutableList<String>>(); val books = HashSet<String>()
            val edges = subs.values.flatMap { v -> ((v as? JsonObject)?.get("edges") as? JsonArray).orEmpty() + ((v as? JsonObject)?.get("cross") as? JsonArray).orEmpty() } +
                (o["cross_subject"] as? JsonArray).orEmpty()
            for (e in edges) { val x = e as? JsonObject ?: continue
                val k = (x["lesson"] as? JsonPrimitive)?.contentOrNull?.let { norm(it) } ?: continue
                val req = list(x["requires"]).map { norm(it) }
                books += k.substringBefore(':'); req.filter { !it.startsWith("pre:") && !it.startsWith("PREREQ") }.forEach { books += it.substringBefore(':') }
                when ((x["kind"] as? JsonPrimitive)?.contentOrNull ?: "hard") {
                    "hard" -> hard.getOrPut(k) { mutableListOf() } += req
                    "soft" -> soft.getOrPut(k) { mutableListOf() } += req
                    else -> {}
                }
            }
            val asm = (o["global_rules_fa"] as? JsonArray)?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }.orEmpty()
            return Prereqs(hard.mapValues { it.value.distinct() }, soft.mapValues { it.value.distinct() }, asm, hard.isNotEmpty(), books)
        }

        fun parse(text: String?): Prereqs {
            if (text.isNullOrBlank()) return Prereqs()
            val root = runCatching { Json.parseToJsonElement(text) }.getOrNull() ?: return Prereqs()
            val o = root as? JsonObject
            if (o != null) auditFormat(o)?.let { return it }
            val hard = when {
                o == null -> map(root)
                o["hard"] != null -> map(o["hard"])
                o["prereqs"] != null -> map(o["prereqs"])
                o["edges"] != null -> map(o["edges"])
                else -> map(JsonObject(o.filterKeys { it.contains(':') }))
            }
            val soft = map(o?.get("soft"))
            val asm = (o?.get("assumptions_fa") ?: o?.get("assumptions") ?: o?.get("flags"))?.let { e ->
                (e as? JsonArray)?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull ?: (it as? JsonObject)?.toString() } }.orEmpty()
            return Prereqs(hard, soft, asm, hard.isNotEmpty())
        }
    }
}

/**
 * v5: parallel grade streams. Orders the pass-1 lesson keys of one subject so grades 10, 11 and 12 (and the
 * foundation units) advance together while every hard prerequisite comes first.
 */
object Interleave {
    data class Item(val key: String, val stream: Int, val difficulty: Int = 3)

    /**
     * @param items in their base order (inside a stream the earliest eligible item goes first)
     * @param easyFirst weak levels: the first two picks of each stream take the easiest eligible lesson among the next four
     * @param streams how many grade streams may be open at once (1 = one grade after another)
     */
    fun order(items: List<Item>, prereqs: Prereqs, easyFirst: Boolean = false, streams: Int = 3, foundationBias: Double = 0.5): List<String> {
        val keys = items.map { it.key }.toSet()
        val req = items.associate { it.key to prereqs.of(it.key).filter { p -> p in keys && p != it.key } }
        val done = LinkedHashSet<String>()
        val byStream = items.groupBy { it.stream }.toSortedMap()
        val total = byStream.mapValues { it.value.size.toDouble() }
        val taken = byStream.keys.associateWith { 0 }.toMutableMap()
        val out = mutableListOf<String>()
        // foundation units some lesson needs (hard or soft) come first and run parallel to the grade streams
        val needed = (req.values.flatten() + items.flatMap { prereqs.soft[it.key].orEmpty() }).filter { it.startsWith("pre:") }.toSet()
        // cycle guard: an item whose prerequisites can never be met is released after everything else
        var guard = 0
        while (out.size < items.size && guard++ < items.size * 4) {
            val open = byStream.keys.filter { s -> byStream.getValue(s).any { it.key !in done } }
            // limit the number of streams open at once (lowest grades first)
            val allowed = open.filter { it == 0 }.plus(open.filter { it != 0 }.take(streams.coerceAtLeast(1)))
            val cands = allowed.mapNotNull { s ->
                val rest = byStream.getValue(s).filter { it.key !in done }
                val elig = rest.filter { i -> req.getValue(i.key).all { it in done } }
                if (elig.isEmpty()) null else {
                    val pick = when {
                        // foundation: the units some lesson needs come first (unneeded ones wait)
                        s == 0 -> elig.firstOrNull { it.key in needed } ?: elig.first()
                        easyFirst && taken.getValue(s) < 2 -> elig.take(4).minByOrNull { it.difficulty } ?: elig.first()
                        else -> elig.first()
                    }
                    s to pick
                }
            }
            if (cands.isEmpty()) {
                // unreachable prerequisites (outside this subject or a cycle): release the next item in base order
                val i = items.first { it.key !in done }; done += i.key; out += i.key; continue
            }
            val (s, pick) = cands.minBy { (s, _) ->
                val f = taken.getValue(s) / total.getValue(s)
                val needLeft = s == 0 && byStream.getValue(0).any { it.key !in done && it.key in needed }
                (if (s == 0) (if (needLeft) f * foundationBias else f + 0.5) else f) + s * 1e-4
            }
            done += pick.key; out += pick.key; taken[s] = taken.getValue(s) + 1
        }
        return out
    }

    /** true when every hard prerequisite of every key in [order] that is itself in [order] appears earlier */
    fun violations(order: List<String>, prereqs: Prereqs): List<String> {
        val pos = order.withIndex().associate { it.value to it.index }
        return order.flatMap { k -> prereqs.of(k).filter { p -> p in pos && pos.getValue(p) > pos.getValue(k) }.map { "$k before $it" } }
    }
}
