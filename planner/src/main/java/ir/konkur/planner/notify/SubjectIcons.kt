package ir.konkur.planner.notify

/**
 * MyAppCfu 2026-12-11 (the user: «آیکون هر درس اختصاصی و مرتبط باشد»; an analysis session of a lesson showed a generic
 * document): ONE mapping subject → glyph for the planner (notification large icon, widgets, every subject badge that
 * asks [NotifStyles.iconKey]). The subject's own glyph always wins — what KIND of work it is (test, review, mock exam,
 * break) is the small status-bar icon and the words, so the same lesson never changes its picture between its reading
 * and its test. Subject ids are the engine's (books.json «konkur_subject» + the Farhangian / general subjects), with the
 * book-id prefixes and English names as aliases; anything unknown gets the book. Colours stay [subjectArgb] (one source).
 * Pure (SubjectIconsTest).
 */
object SubjectIcons {
    private val MAP: Map<String, String> = linkedMapOf(
        // انسانی (books.json konkur_subject) and their book-id prefixes
        "math" to "sigma", "riazi" to "sigma",
        "statistics" to "chart", "amar" to "chart",
        "economy" to "coins", "eqtesad" to "coins",
        "literature" to "feather", "fonoon" to "feather", "aruz" to "feather", "aroz" to "feather",
        "farsi" to "quill", "negaresh" to "quill",
        "arabic" to "arabic", "arabi" to "arabic",
        "history" to "scroll", "tarikh" to "scroll",
        "geography" to "globe", "joghrafi" to "globe",
        "sociology" to "people", "jameeh" to "people",
        "psychology" to "brain", "ravan" to "brain",
        "philosophy_logic" to "scales", "logic" to "scales", "mantegh" to "scales",
        "philosophy" to "bulb", "falsafe" to "bulb",
        "dini" to "crescent", "religion" to "crescent",
        "english" to "abc",
        "salamat" to "heart", "health" to "heart",
        // فرهنگیان
        "hoosh_moallemi" to "school", "talim_tarbiat" to "school",
        // other streams (when a profile has them)
        "physics" to "atom", "fizik" to "atom",
        "chemistry" to "flask", "shimi" to "flask",
        "biology" to "leaf", "zist" to "leaf",
        "geometry" to "triangle", "hendese" to "triangle"
    )
    /** activity glyphs (only when there is no subject, e.g. a whole-syllabus mock exam) */
    private val KINDS = mapOf("test" to "test", "analysis" to "test", "exam" to "exam", "review" to "review_book",
        "wake" to "sun", "bed" to "moon", "break" to "cup", "pause" to "pause")

    /** the glyph key of a subject id («economy», «eqtesad10», «philosophy_logic» …); "book" when unknown */
    fun key(subject: String?): String {
        val s = subject?.trim()?.lowercase() ?: return "book"
        MAP[s]?.let { return it }
        KINDS[s]?.let { return it }
        val base = s.trimEnd { it.isDigit() }   // a book id «joghrafi11» → «joghrafi»
        return MAP[base] ?: "book"
    }

    /** the large icon's glyph: the subject's own; the activity's only without a subject */
    fun forCard(subject: String?, activity: String?): String =
        subject?.takeIf { it != "all" && key(it) != "book" }?.let { key(it) } ?: activity?.let { KINDS[it] } ?: key(subject)

    /** every subject id the planner's data uses must have its own glyph (checked by the test) */
    val KNOWN: Set<String> get() = MAP.keys
}
