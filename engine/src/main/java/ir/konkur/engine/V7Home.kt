package ir.konkur.engine

/**
 * v7 Home: layouts and colour themes (pure data, so contrast is unit-tested on the JVM).
 * Rule: the default and most layouts never show the whole workload; progress is shown positively («۲ تا انجام شد»).
 */
object HomeLayouts {
    data class L(val id: String, val fa: String, val showsWholeDay: Boolean)
    val ALL = listOf(
        L("now", "فقط همین الان", false), L("two", "دو تا بعدی", false), L("calm3", "تایم‌لاین آروم", false), L("full", "کامل", true),
        L("focus", "تمرکز", false), L("card", "کارت تکی", false), L("dial", "حلقه‌ی روز", false), L("note", "یادداشت", false),
        L("dark", "مینیمال تیره", false), L("steps", "قدم‌به‌قدم", false))
    const val DEFAULT = "now"
    fun of(id: String) = ALL.firstOrNull { it.id == id } ?: ALL.first()
    /** blocks shown on Home for a layout (the rest stays behind «بقیه‌ی امروز») */
    fun visibleCount(id: String): Int = when (id) { "two" -> 2; "calm3" -> 3; "full" -> Int.MAX_VALUE; else -> 1 }
    /** «۲ تا انجام شد» — never «۸ تا مونده» */
    fun progressLine(done: Int): String = if (done <= 0) "امروز رو با یه جلسه شروع کن" else "${Fa.digits(done)} تا انجام شد"
}

object HomeThemes {
    /** bg, surface, primary, onPrimary, text, text2 — light and dark */
    data class P(val bg: Int, val surface: Int, val primary: Int, val onPrimary: Int, val text: Int, val text2: Int)
    data class T(val id: String, val fa: String, val light: P, val dark: P)
    private fun c(x: Long) = x.toInt()
    val ALL = listOf(
        T("app", "رنگ برنامه", P(c(0xFFF7F7FB), c(0xFFFFFFFF), c(0xFF4B4FC4), c(0xFFFFFFFF), c(0xFF15171F), c(0xFF4A4F5E)),
            P(c(0xFF111318), c(0xFF1C1F26), c(0xFFB9BDFF), c(0xFF161A4A), c(0xFFF1F2F6), c(0xFFC2C6D2))),
        T("blue", "آرام آبی", P(c(0xFFF2F7FC), c(0xFFFFFFFF), c(0xFF1F5C99), c(0xFFFFFFFF), c(0xFF0F1E2E), c(0xFF3F5468)),
            P(c(0xFF0D1620), c(0xFF15212E), c(0xFF8EC2F5), c(0xFF0A2238), c(0xFFE8F1FA), c(0xFFB4C6D8))),
        T("green", "طبیعت سبز", P(c(0xFFF3F8F3), c(0xFFFFFFFF), c(0xFF2E6B3A), c(0xFFFFFFFF), c(0xFF132016), c(0xFF44584A)),
            P(c(0xFF0E1710), c(0xFF17231A), c(0xFF9BD5A6), c(0xFF0F2A16), c(0xFFE9F4EB), c(0xFFB8CCBC))),
        T("sunset", "غروب", P(c(0xFFFFF6F0), c(0xFFFFFFFF), c(0xFFA6431F), c(0xFFFFFFFF), c(0xFF2A160E), c(0xFF5E4438)),
            P(c(0xFF1A110D), c(0xFF261913), c(0xFFFFB38F), c(0xFF3D1708), c(0xFFFBEDE6), c(0xFFD9C0B4))),
        T("night", "شب", P(c(0xFFEEF0F7), c(0xFFFFFFFF), c(0xFF3D3F8F), c(0xFFFFFFFF), c(0xFF14152A), c(0xFF464966)),
            P(c(0xFF07080F), c(0xFF10121D), c(0xFFA9ACFF), c(0xFF14164A), c(0xFFE6E7F5), c(0xFFB2B5CC))),
        T("paper", "کاغذی", P(c(0xFFF8F3E7), c(0xFFFFFCF4), c(0xFF6B4E1E), c(0xFFFFFFFF), c(0xFF2B2215), c(0xFF5A4E3A)),
            P(c(0xFF1A1712), c(0xFF242019), c(0xFFE3C58E), c(0xFF33260C), c(0xFFF4EDDF), c(0xFFCFC3AC))),
        T("mono", "تک‌رنگ", P(c(0xFFF5F5F5), c(0xFFFFFFFF), c(0xFF222222), c(0xFFFFFFFF), c(0xFF111111), c(0xFF4D4D4D)),
            P(c(0xFF0B0B0B), c(0xFF171717), c(0xFFE6E6E6), c(0xFF111111), c(0xFFF2F2F2), c(0xFFBDBDBD))))
    fun of(id: String) = ALL.firstOrNull { it.id == id } ?: ALL.first()

    private fun lin(v: Int): Double { val c = v / 255.0; return if (c <= 0.03928) c / 12.92 else Math.pow((c + 0.055) / 1.055, 2.4) }
    fun relLum(c: Int): Double = 0.2126 * lin((c shr 16) and 0xFF) + 0.7152 * lin((c shr 8) and 0xFF) + 0.0722 * lin(c and 0xFF)
    fun contrast(a: Int, b: Int): Double { val la = relLum(a); val lb = relLum(b); return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05) }
}
