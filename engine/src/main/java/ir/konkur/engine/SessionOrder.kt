package ir.konkur.engine

/**
 * v11 (the user 2026-12-06): the order of a new-lesson (pass-1) session, written into the reading portion's text:
 * «متن کتاب درسی ← درسنامهٔ کوتاه کمک‌درسی ← تست». Memorization subjects read the textbook text first, line by line;
 * skill subjects keep the helper-book درسنامه next to the textbook.
 */
object SessionOrder {
    enum class Kind { SKILL, MEMO, OTHER }
    const val ORDER_FA = "ترتیب جلسه: متن کتاب درسی ← درسنامهٔ کوتاه کمک‌درسی ← تست"
    const val MEMO_FA = "اول متن کتاب درسی را خط به خط بخوان، بعد درسنامهٔ کوتاه"
    const val SKILL_FA = "درسنامهٔ کمک‌درسی کنار کتاب"
    /** ریاضی، عربی، علوم و فنون ادبی = skill; جامعه‌شناسی، فلسفه، منطق، تاریخ، جغرافیا، روان‌شناسی، اقتصاد = memorization */
    fun kindOf(sid: String): Kind = when (sid) {
        "math", "arabic", "literature" -> Kind.SKILL
        "sociology", "philosophy_logic", "history", "geography", "psychology", "economy" -> Kind.MEMO
        else -> Kind.OTHER
    }
    fun line(sid: String): String? = when (kindOf(sid)) {
        Kind.SKILL -> "$ORDER_FA؛ $SKILL_FA"
        Kind.MEMO -> "$ORDER_FA؛ $MEMO_FA"
        Kind.OTHER -> null
    }
}
