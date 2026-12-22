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
        // انسانی (books.json konkur_subject), their book-id prefixes and the app's own subject ids (CalmSvgIcons / SubjectCatalog)
        "math" to "sigma", "riazi" to "sigma",
        "statistics" to "chart", "amar" to "chart",
        "economy" to "coins", "eqtesad" to "coins", "economics" to "coins",
        "literature" to "feather", "fonoon" to "feather", "aruz" to "feather", "aroz" to "feather", "arooz" to "feather",
        "farsi" to "quill", "negaresh" to "pencil", "honar" to "palette",
        "arabic" to "arabic", "arabi" to "arabic",
        "history" to "scroll", "tarikh" to "scroll", "history_geo" to "scroll",
        "geography" to "globe", "joghrafi" to "globe", "social_studies" to "globe",
        "sociology" to "people", "jameeh" to "people", "social_psych_econ" to "people",
        "psychology" to "brain", "ravan" to "brain",
        "philosophy_logic" to "scales", "logic" to "scales", "mantegh" to "scales",
        "philosophy" to "bulb", "falsafe" to "bulb", "tafakkor" to "question",
        "dini" to "crescent", "religion" to "crescent", "quran" to "quran", "payam" to "moon_stars", "hedyeh" to "star",
        "english" to "abc",
        "salamat" to "heart", "health" to "heart", "general_humanities" to "heart",
        "social_identity" to "flag", "defa" to "defense", "media_environment" to "plant", "karfan" to "tool",
        // فرهنگیان
        "hoosh_moallemi" to "puzzle", "talim_tarbiat" to "school", "farhangian" to "school", "study_methods" to "target",
        // other streams (when a profile has them)
        "science" to "microscope",
        "physics" to "atom", "fizik" to "atom",
        "chemistry" to "flask", "shimi" to "flask",
        "biology" to "dna", "zist" to "dna",
        "geometry" to "triangle", "hendese" to "triangle"
    )
    /** activity glyphs (only when there is no subject, e.g. a whole-syllabus mock exam, or a non-session card) */
    private val KINDS = mapOf("test" to "test", "analysis" to "analysis", "exam" to "exam", "review" to "review_book",
        "wake" to "sun", "bed" to "moon", "lights_out" to "bulb_off", "break" to "cup", "rest" to "cup", "pause" to "pause",
        "plan" to "calendar", "tomorrow" to "calendar_time", "backlog" to "inbox", "focus" to "shield", "dayend" to "calendar_x",
        "mock" to "exam", "commute" to "commute",
        // every engine TaskKind (lower-case name) has its own glyph — the same in notifications and the planner's lists
        "read_textbook" to "book", "read_helper" to "helper", "test_talifi" to "test", "test_konkur" to "test_konkur",
        "tashrihi" to "tashrihi", "weekly_review" to "weekly_review", "monthly_review" to "monthly_review", "video" to "video",
        "final_prep" to "final_prep", "mock_exam" to "exam", "institute_exam" to "institute_exam", "prereq" to "prereq",
        "skim" to "skim", "drill" to "drill", "mini_test" to "mini_test", "error_notebook" to "error_notebook",
        "homework" to "homework", "micro" to "micro")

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
    /** every glyph key this mapping can return (each must exist in [GlyphRes]) */
    val GLYPHS: Set<String> get() = (MAP.values + KINDS.values + "book").toSet()
    /** every activity id with its own glyph */
    val ACTIVITIES: Set<String> get() = KINDS.keys
    /** the glyph of an activity id (null when unknown) */
    fun activity(id: String?): String? = id?.let { KINDS[it] }
}
