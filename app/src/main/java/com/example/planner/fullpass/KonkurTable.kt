package com.example.planner.fullpass

/**
 * The bundled dates and weights table (assets/planner/konkur1406.json): konkur date, final-exam timetables (خرداد ۱۴۰۶
 * estimated from 1405, دی ۱۴۰۵ official for free / adult candidates), konkur and records coefficients, each with a
 * status (official / announced / estimated). Pure Kotlin with a tiny JSON reader, so it is unit-tested on the JVM.
 * Every date here is only a default: the student can change each one in the planner.
 */
data class TableDate(val jalali: String, val status: String, val note: String = "")

data class TableFinal(
    val session: String, val grade: Int, val title: String, val subjectId: String?, val jalali: String,
    val status: String, val farje: Int?,
)

data class KonkurTable(
    val generated: String,
    val source: String,
    val konkur: TableDate,
    val finals: List<TableFinal>,
    val konkurCoefficients: Map<String, Int>,
    val records: Map<String, Map<Int, Double>>,
    val recordsShare: Triple<Int, Int, Int>,
    val notes: List<String>,
) {
    fun finalsFor(session: String, subjectId: String, grade: Int): TableFinal? =
        finals.firstOrNull { it.session == session && it.subjectId == subjectId && it.grade == grade }

    companion object {
        fun statusLabel(s: String): String = when (s) {
            "official" -> "رسمی"
            "announced" -> "اعلام‌شده (ممکن است تغییر کند)"
            else -> "تأیید نشده (برآورد)"
        }

        fun isConfirmed(s: String): Boolean = s == "official"

        fun parse(text: String): KonkurTable {
            @Suppress("UNCHECKED_CAST")
            val root = MiniJson(text).value() as Map<String, Any?>
            fun m(o: Any?): Map<String, Any?> = (o as? Map<*, *>)?.entries?.associate { it.key.toString() to it.value } ?: emptyMap()
            fun l(o: Any?): List<Any?> = (o as? List<*>) ?: emptyList()
            fun s(o: Any?): String = o?.toString() ?: ""
            fun n(o: Any?): Double? = (o as? Number)?.toDouble() ?: o?.toString()?.toDoubleOrNull()
            val k = m(root["konkur"])
            val finals = l(root["finals"]).map { m(it) }.map { f ->
                TableFinal(s(f["session"]), n(f["grade"])?.toInt() ?: 12, s(f["title"]), f["subjectId"]?.toString()?.takeIf { it.isNotBlank() && it != "null" },
                    s(f["date"]), s(f["status"]), n(f["farje"])?.toInt())
            }
            val kc = m(root["konkurCoefficients"]).mapNotNull { (id, v) -> n(v)?.toInt()?.let { id to it } }.toMap()
            val rc = m(root["recordsCoefficients"]).mapValues { (_, v) -> m(v).mapNotNull { (g, c) -> val gi = g.toIntOrNull(); val cd = n(c); if (gi != null && cd != null) gi to cd else null }.toMap() }
            val r = m(root["records"])
            return KonkurTable(
                s(root["generated"]), s(root["source"]), TableDate(s(k["date"]), s(k["status"]), s(k["note"])), finals, kc, rc,
                Triple(n(r["grade11"])?.toInt() ?: 17, n(r["grade12"])?.toInt() ?: 43, n(r["konkur"])?.toInt() ?: 40),
                l(root["notes"]).map { s(it) },
            )
        }
    }
}

/** Minimal JSON reader (objects, arrays, strings with escapes, numbers, true/false/null). */
internal class MiniJson(private val t: String) {
    private var i = 0
    private fun ws() { while (i < t.length && t[i].isWhitespace()) i++ }
    fun value(): Any? {
        ws()
        require(i < t.length) { "end of JSON" }
        return when (val c = t[i]) {
            '{' -> obj()
            '[' -> arr()
            '"' -> str()
            't' -> { i += 4; true }
            'f' -> { i += 5; false }
            'n' -> { i += 4; null }
            else -> if (c == '-' || c.isDigit()) num() else error("bad JSON at $i")
        }
    }
    private fun obj(): Map<String, Any?> {
        val out = LinkedHashMap<String, Any?>()
        i++; ws()
        if (t[i] == '}') { i++; return out }
        while (true) {
            ws(); val k = str(); ws(); require(t[i] == ':'); i++
            out[k] = value(); ws()
            if (t[i] == ',') { i++; continue }
            require(t[i] == '}'); i++; return out
        }
    }
    private fun arr(): List<Any?> {
        val out = ArrayList<Any?>()
        i++; ws()
        if (t[i] == ']') { i++; return out }
        while (true) {
            out += value(); ws()
            if (t[i] == ',') { i++; continue }
            require(t[i] == ']'); i++; return out
        }
    }
    private fun str(): String {
        require(t[i] == '"'); i++
        val sb = StringBuilder()
        while (t[i] != '"') {
            val c = t[i++]
            if (c == '\\') {
                when (val e = t[i++]) {
                    'n' -> sb.append('\n'); 't' -> sb.append('\t'); 'r' -> sb.append('\r'); 'b' -> sb.append('\b'); 'f' -> sb.append('\u000C')
                    'u' -> { sb.append(t.substring(i, i + 4).toInt(16).toChar()); i += 4 }
                    else -> sb.append(e)
                }
            } else sb.append(c)
        }
        i++
        return sb.toString()
    }
    private fun num(): Number {
        val s = i
        while (i < t.length && (t[i].isDigit() || t[i] in "+-.eE")) i++
        val x = t.substring(s, i)
        return x.toLongOrNull() ?: x.toDouble()
    }
}
