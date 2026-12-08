package ir.konkur.engine

import kotlinx.serialization.json.*

/** One Konkur exclusion («حذفیات») entry of a book. */
data class Exclusion(
    val bookId: String,
    /** null = applies to the whole book (general note) */
    val lessonN: Int? = null,
    val pageFrom: Int? = null,
    val pageTo: Int? = null,
    /** the whole lesson is out of the Konkur */
    val wholeLesson: Boolean = false,
    val note: String,
    val source: String? = null,
    /** "konkur" | "nahaei" | "both" */
    val scope: String = "konkur",
    /** v4: the page range is the whole lesson («کل درس») */
    val wholeByPages: Boolean = false
) {
    val hasPages: Boolean get() = pageFrom != null
    fun appliesTo(s: Scope): Boolean = scope == "both" || scope == (if (s == Scope.KONKUR) "konkur" else "nahaei")
}

object ExclusionParser {
    /**
     * Accepts several shapes:
     *  {"books":[{"book_id":"x","items":[{"lesson":3,"pages":[12,14],"note_fa":"..."}]}]}
     *  {"x":[{...}]}  or  [{"book_id":"x","lesson":3,"start_page":12,"end_page":14,"whole_lesson":true,"note_fa":"..."}]
     */
    /** no URLs or Latin digits in a note shown to the student */
    private fun clean(s: String): String = Fa.digits(s.replace(Regex("https?://\\S+"), "").replace(Regex("\\s+"), " ").trim().trimEnd(':', '،', '.'))

    fun parse(text: String?): List<Exclusion> {
        if (text.isNullOrBlank()) return emptyList()
        val el = runCatching { Json.parseToJsonElement(text) }.getOrNull() ?: return emptyList()
        val out = mutableListOf<Exclusion>()
        fun item(bookId: String, o: JsonObject) {
            val ps = o.str("pages")?.let { Fa.toLatinDigits(it) }
            if (ps != null && o["pages"] !is JsonArray) {
                val nums = Regex("\\d+").findAll(ps).map { it.value.toInt() }.toList()
                val lesson = o.int("lesson_n") ?: o.int("lesson")
                // v3 exclusions: the section name is the instruction; the long note_fa (sources, prints, URLs) is not shown
                val sec = clean(o.str("section_fa") ?: o.str("note_fa") ?: "حذف")
                val whole = o.bool("whole_lesson") == true || sec.contains("کل درس")
                out += Exclusion(o.str("book_id") ?: bookId, lesson, nums.firstOrNull(), nums.getOrNull(1) ?: nums.firstOrNull(),
                    whole && lesson != null && nums.isEmpty(), sec, o.str("source_url"), o.str("scope") ?: "konkur", wholeByPages = whole)
                return
            }
            val pages = o["pages"] as? JsonArray
            val pf = o.int("start_page") ?: o.int("page_from") ?: o.int("from_page") ?: (pages?.getOrNull(0) as? JsonPrimitive)?.intOrNullLenient() ?: o.int("page")
            val pt = o.int("end_page") ?: o.int("page_to") ?: o.int("to_page") ?: (pages?.getOrNull(1) as? JsonPrimitive)?.intOrNullLenient() ?: pf
            val lesson = o.int("lesson") ?: o.int("lesson_n") ?: o.int("n")
            val whole = o.bool("whole_lesson") ?: o.bool("entire_lesson") ?: (o.str("scope") == "lesson")
            val note = clean(o.str("section_fa") ?: o.str("note_fa") ?: o.str("title_fa") ?: o.str("description_fa") ?: o.str("text_fa") ?: o.str("note") ?: "حذف از کنکور")
            out += Exclusion(o.str("book_id") ?: o.str("book") ?: bookId, lesson, pf, pt, whole && pf == null, note, o.str("source") ?: o.str("source_url"), o.str("scope") ?: "konkur")
        }
        fun list(bookId: String, arr: JsonArray) = arr.forEach { e ->
            when (e) {
                is JsonObject -> item(bookId, e)
                is JsonPrimitive -> e.contentOrNull?.let { out += Exclusion(bookId, note = it) }
                else -> {}
            }
        }
        when (el) {
            is JsonArray -> el.forEach { e -> (e as? JsonObject)?.let { o ->
                val bid = o.str("book_id") ?: o.str("book") ?: return@let
                val inner = o["items"] as? JsonArray ?: o["exclusions"] as? JsonArray
                if (inner != null) list(bid, inner) else item(bid, o)
            } }
            is JsonObject -> {
                val booksObj = el["books"] as? JsonObject
                val books = el["books"] as? JsonArray ?: el["exclusions"] as? JsonArray
                if (booksObj != null) booksObj.forEach { (k, v) -> if (v is JsonArray) list(k, v) }
                else if (books != null) books.forEach { e -> (e as? JsonObject)?.let { o ->
                    val bid = o.str("book_id") ?: o.str("id") ?: o.str("book") ?: return@let
                    val inner = o["items"] as? JsonArray ?: o["exclusions"] as? JsonArray
                    o.str("general_note_fa")?.let { out += Exclusion(bid, note = it) }
                    if (inner != null) list(bid, inner) else item(bid, o)
                } }
                else el.forEach { (k, v) -> if (v is JsonArray) list(k, v) else if (v is JsonObject && k != "meta" && k != "sources") {
                    (v["items"] as? JsonArray)?.let { list(k, it) }
                } }
            }
            else -> {}
        }
        return out
    }
}
