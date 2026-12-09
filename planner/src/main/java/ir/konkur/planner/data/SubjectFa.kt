package ir.konkur.planner.data

/**
 * v9 checklist 19: an internal subject key («sociology», «literature», …) is never shown. Every UI line that names a
 * subject goes through [name] (single fallback path) and free text that may carry a key goes through [clean].
 */
object SubjectFa {
    val NAMES: Map<String, String> = linkedMapOf(
        "math" to "ریاضی و آمار", "economy" to "اقتصاد", "literature" to "علوم و فنون ادبی", "fonoon" to "علوم و فنون ادبی",
        "arabic" to "عربی", "history" to "تاریخ", "geography" to "جغرافیا", "sociology" to "جامعه‌شناسی",
        "philosophy_logic" to "فلسفه و منطق", "philosophy" to "فلسفه", "logic" to "منطق", "psychology" to "روان‌شناسی",
        "farsi" to "فارسی", "negaresh" to "نگارش", "dini" to "دین و زندگی", "english" to "زبان انگلیسی",
        "salamat" to "سلامت و بهداشت", "aruz" to "عروض و قافیه", "all" to "همه درس‌ها",
        "talim_tarbiat" to "تعلیم و تربیت", "teaching" to "مهارت معلمی"
    )
    private val key = Regex("^[a-z][a-z0-9_]*$")
    private val token = Regex("(?<![A-Za-z0-9_])[a-z][a-z0-9]*(?:_[a-z0-9]+)*(?![A-Za-z0-9_])")

    fun isKey(s: String?): Boolean = s != null && key.matches(s.trim())

    /** Persian title for [id]: the data title when it is Persian, else the table, else «درس» (never the key) */
    fun name(id: String?, title: String? = null): String {
        val t = title?.trim()
        if (!t.isNullOrEmpty() && !hasLatin(t)) return t
        val k = id?.trim().orEmpty()
        NAMES[k]?.let { return it }
        // «literature12», «sociology_11» → base key
        NAMES.entries.firstOrNull { k.startsWith(it.key) }?.let { return it.value }
        return "درس"
    }

    /** replaces every known subject key inside a line by its Persian name (English words that are not keys stay) */
    /** v15.1 (F): plain words too («لایتنر» → «مرور کارت‌های حفظی», ir.konkur.engine.PlainWords) */
    fun clean(line0: String): String = ir.konkur.engine.PlainWords.plain(line0).let { line -> token.replace(line) { m -> NAMES[m.value] ?: NAMES.entries.firstOrNull { m.value.startsWith(it.key) && m.value.drop(it.key.length).all { c -> c.isDigit() || c == '_' } }?.value ?: m.value } }

    /** v9 row 41: « · » next to a (Persian) digit reads as «۰» — there it becomes «، » (same rule as notifications) */
    private val DOT_BY_DIGIT = Regex("(?<=[0-9۰-۹\u2069]) · | · (?=[0-9۰-۹\u2066\u2068])")
    /** v9: in Vazirmatn the middle dot «·» / «•» reads as a Persian zero «۰» (the user 2026-12-03) → every such separator
     *  shown in the app becomes a Persian comma, not only the ones next to a digit */
    private val ANY_DOT = Regex("\\s*[·•]\\s*")
    /** v15.2 (speed): memoized — called for every title of every row at every recomposition / widget render */
    private val sepMemo = object : LinkedHashMap<String, String>(256, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, String>?) = size > 512
    }
    fun sep(s: String): String {
        if (s.indexOf('·') < 0 && s.indexOf('•') < 0 && !s.contains("،،")) return s
        synchronized(sepMemo) { sepMemo[s]?.let { return it } }
        val r = s.replace(DOT_BY_DIGIT, "، ").replace(ANY_DOT, "، ").replace("،،", "،")
        synchronized(sepMemo) { sepMemo[s] = r }
        return r
    }

    fun hasLatin(s: String): Boolean = s.any { it in 'a'..'z' || it in 'A'..'Z' }
}
