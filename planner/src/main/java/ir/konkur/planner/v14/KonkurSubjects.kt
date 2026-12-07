package ir.konkur.planner.v14

/**
 * v14: the eight subjects of the Konkur «علوم انسانی» exam with their 1405 coefficients and question counts.
 * Source (feature_research.md): ضرایب اختصاصی انسانی ۱۴۰۵ (the 1406 table was not published yet): ادبیات ۸ (۳۰ سؤال)،
 * ریاضی و آمار ۶ (۲۰)، عربی ۵ (۲۰)، تاریخ و جغرافیا ۵ (۲۵)، جامعه‌شناسی ۵ (۱۵)، فلسفه و منطق ۵ (۲۰)، اقتصاد ۲ (۱۵)، روان‌شناسی ۲ (۱۵).
 * The values are only DEFAULTS: the student edits them in «ضریب درس‌ها» (stored in prefs, [CoefStore]). Pure Kotlin.
 */
object KonkurSubjects {
    data class Subject(val key: String, val fa: String, val coef: Int, val questions: Int)
    const val TABLE_YEAR = "۱۴۰۵"
    val ALL = listOf(
        Subject("literature", "ادبیات", 8, 30),
        Subject("math", "ریاضی و آمار", 6, 20),
        Subject("arabic", "عربی", 5, 20),
        Subject("history_geography", "تاریخ و جغرافیا", 5, 25),
        Subject("sociology", "جامعه‌شناسی", 5, 15),
        Subject("philosophy_logic", "فلسفه و منطق", 5, 20),
        Subject("economy", "اقتصاد", 2, 15),
        Subject("psychology", "روان‌شناسی", 2, 15)
    )
    val KEYS = ALL.map { it.key }
    val DEFAULT_COEF: Map<String, Int> = ALL.associate { it.key to it.coef }
    fun fa(key: String?): String = ALL.firstOrNull { it.key == key }?.fa ?: "درس دیگر"
    fun questions(key: String): Int = ALL.firstOrNull { it.key == key }?.questions ?: 20

    /** the app's book / engine subject id («literature12», «fonoon», «history11», «geography», …) → the Konkur subject */
    fun ofAppSubject(id: String?): String? {
        val k = id?.lowercase() ?: return null
        return when {
            k.startsWith("literature") || k.startsWith("fonoon") || k.startsWith("farsi") || k.startsWith("aruz") -> "literature"
            k.startsWith("math") -> "math"
            k.startsWith("arabic") -> "arabic"
            k.startsWith("history") || k.startsWith("geography") -> "history_geography"
            k.startsWith("sociology") -> "sociology"
            k.startsWith("philosophy") || k.startsWith("logic") -> "philosophy_logic"
            k.startsWith("economy") -> "economy"
            k.startsWith("psychology") -> "psychology"
            else -> null
        }
    }

    /** coefficients as stored («literature=8;math=6;…»); unknown / bad entries fall back to the 1405 default */
    fun parse(s: String?): Map<String, Int> {
        val m = DEFAULT_COEF.toMutableMap()
        s?.split(';')?.forEach { e -> val (k, v) = e.split('=').let { (it.getOrNull(0) ?: "") to it.getOrNull(1)?.trim()?.toIntOrNull() }
            if (k in m && v != null && v in 0..20) m[k] = v }
        return m
    }
    fun encode(m: Map<String, Int>): String = KEYS.joinToString(";") { "$it=${m[it] ?: DEFAULT_COEF.getValue(it)}" }
}
