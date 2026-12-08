package ir.konkur.engine

/**
 * v3: wording rules for everything the engine shows. No discouraging text (banned phrases from research v4 + more),
 * no parentheses in titles/notifications, no teacher or course names, short one-line messages.
 */
object Tone {
    /** default banned list (the loaded strategy_v4 list is merged in by [StudyData.v4]) */
    val BANNED: List<String> get() = StrategyV4.DEFAULT_BANNED

    /** true when [s] contains none of the banned (discouraging) phrases */
    fun isEncouraging(s: String, banned: List<String> = BANNED): Boolean = banned.none { it.isNotBlank() && s.contains(it) }

    /** first banned phrase found (for tests/logging), or null */
    fun bannedIn(s: String, banned: List<String> = BANNED): String? = banned.firstOrNull { it.isNotBlank() && s.contains(it) }

    private val PAREN = Regex("\\s*[(（]([^()（）]*)[)）]")

    /**
     * Removes parentheses: a short numeric/one-word inside «(۳)» becomes « ۳», longer asides are dropped
     * (they are where course/teacher names and long explanations used to live).
     */
    fun clean(s: String): String {
        var t = s
        var guard = 0
        while (PAREN.containsMatchIn(t) && guard++ < 6) {
            t = PAREN.replace(t) { m ->
                val inner = m.groupValues[1].trim()
                when {
                    inner.isEmpty() -> ""
                    inner.length <= 6 && !inner.contains(' ') -> " $inner"
                    else -> ""
                }
            }
        }
        return t.replace("(", "").replace(")", "").replace("  ", " ").replace(" ،", "،").replace(" .", ".").trim()
    }

    /** keeps the information but drops the brackets: «x (y)» → «x، y»; «(۳)» → « ۳» */
    fun unparen(s: String): String {
        if (!s.contains('(') && !s.contains(')')) return s
        var t = s
        var guard = 0
        while (PAREN.containsMatchIn(t) && guard++ < 6) {
            t = PAREN.replace(t) { m ->
                val inner = m.groupValues[1].trim()
                when {
                    inner.isEmpty() -> ""
                    inner.length <= 6 && !inner.contains(' ') -> " $inner"
                    else -> "، $inner"
                }
            }
        }
        return t.replace("(", "").replace(")", "").replace("  ", " ").replace("،،", "،").replace("، ،", "،").replace("، .", ".").trim()
    }

    /** cut at a word boundary to at most [max] chars (no ellipsis when it already fits) */
    fun shorten(s: String, max: Int): String {
        val t = clean(s).replace('\n', ' ')
        if (t.length <= max) return t
        val cut = t.take(max - 1)
        val sp = cut.lastIndexOfAny(charArrayOf(' ', '،', '—', '·'))
        val base = (if (sp >= max / 2) cut.take(sp) else cut).trimEnd(' ', '،', '—', '·', '-', ':')
        return base
    }

    /** a positive template, rotated by [key] (deterministic) */
    fun template(templates: List<String>, key: Int): String = Fa.digits(templates[Math.floorMod(key, templates.size)])
}
