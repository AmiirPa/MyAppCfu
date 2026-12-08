package ir.konkur.planner.art

/**
 * v13 (the user 2026-12-06: «۳۰ تا ویجت شلوغ است»; correction: «هیچ کارکردی حذف نشود، فقط تکراری‌ها ادغام شوند»).
 *
 * The widget picker shows ten resizable FAMILIES. Every one of the 30 v12 widget kinds is still there, as a VARIANT of one
 * family, chosen in the widget's configuration screen («نوع ویجت») — no kind is removed. Each family is hosted by an
 * existing provider class (so widgets already placed with that provider keep their kind: the default variant of a host
 * is the host kind itself). The other 20 provider classes stay registered (exported, same component names) so widgets
 * already on a home screen keep updating; their provider info carries `hide_from_picker` (API 28+) so they no longer
 * clutter the picker. Pure Kotlin (names only): used by W4 (Android) and by the JVM tests.
 */
object WidgetFamilies {
    /** host kind → its variants (first = the host itself = the default) */
    val FAMILIES: LinkedHashMap<String, List<String>> = linkedMapOf(
        "TODAY" to listOf("TODAY", "NEXT3", "TOMORROW", "REVIEWS", "SARBAZ"),
        "NEXT" to listOf("NEXT", "TIMER", "DAYPROG"),
        "QUICK" to listOf("QUICK", "SARBAZ_QUICK"),
        "OVERALL" to listOf("OVERALL", "RING", "SUBJECTS", "BARS", "BOOK", "PASS", "TESTS", "REPORT"),
        "STREAK" to listOf("STREAK", "HEAT", "WEEK"),
        "KONKUR" to listOf("KONKUR", "NAHAEI"),
        "QUOTE" to listOf("QUOTE", "TIP"),
        "FEEDBACK" to listOf("FEEDBACK"),
        "TIMELINE" to listOf("TIMELINE"),
        "CLOCK" to listOf("CLOCK", "DATE", "MONTH"),
    )

    /** short Persian name of each variant (the chips of «نوع ویجت») */
    val VARIANT_FA: Map<String, String> = mapOf(
        "TODAY" to "همه‌ی جلسه‌های امروز", "NEXT3" to "سه جلسه‌ی بعد", "TOMORROW" to "خلاصه‌ی فردا", "REVIEWS" to "مرورهای امروز", "SARBAZ" to "روز سرباز معلم",
        "NEXT" to "جلسه‌ی بعدی و دکمه‌ها", "TIMER" to "زمان‌سنج", "DAYPROG" to "پیشرفت جلسه و روز",
        "QUICK" to "ثبت، تمدید، توقف", "SARBAZ_QUICK" to "دکمه‌های سرباز معلم",
        "OVERALL" to "کل کتاب‌ها", "RING" to "پیشرفت امروز", "SUBJECTS" to "حلقه‌ی درس‌ها", "BARS" to "میله‌ی درس‌ها", "BOOK" to "کتاب در دست",
        "PASS" to "دور مطالعه", "TESTS" to "تست‌های امروز", "REPORT" to "گزارش کوتاه امروز",
        "STREAK" to "زنجیره", "HEAT" to "نقشه‌ی تلاش", "WEEK" to "نمودار هفته",
        "KONKUR" to "تا کنکور", "NAHAEI" to "تا امتحان نهایی",
        "QUOTE" to "آیه و جمله‌ی امید", "TIP" to "نکته‌ی روز",
        "FEEDBACK" to "پیام امروز", "TIMELINE" to "خط زمانی",
        "CLOCK" to "ساعت", "DATE" to "تاریخ امروز", "MONTH" to "تقویم ماه",
    )

    /** the family names as the picker shows them in Persian (values-fa/strings.xml w4_<host>) */
    val FAMILY_FA: Map<String, String> = mapOf("TODAY" to "برنامه‌ی امروز", "NEXT" to "جلسه‌ی بعدی", "QUICK" to "دکمه‌های سریع", "OVERALL" to "پیشرفت",
        "STREAK" to "زنجیره", "KONKUR" to "شمارش معکوس", "QUOTE" to "آیه", "FEEDBACK" to "پیام امروز", "TIMELINE" to "خط زمانی", "CLOCK" to "ساعت و تاریخ")

    val HOSTS: Set<String> get() = FAMILIES.keys
    fun isHost(kind: String) = kind in FAMILIES
    fun hostOf(kind: String): String = FAMILIES.entries.firstOrNull { kind in it.value }?.key ?: kind
    fun variants(kind: String): List<String> = FAMILIES[kind] ?: listOf(kind)
    /** the kind a widget of provider [providerKind] shows: its stored variant when that belongs to the family, else itself */
    fun resolve(providerKind: String, stored: String?): String = variants(providerKind).firstOrNull { it == stored } ?: providerKind
}

/**
 * v13 widget header rule (the user: «روان‌شنا…», «کل کتا…», «تا امتحا…» — titles cut mid-word even in the picker; the refresh
 * icon looked like a broken «C»). Priority: the whole title > the sub text > the refresh button. The title is never cut
 * while the sub or the refresh button could make room; only a title wider than the whole header is cut, at a word
 * boundary with «…». Pure: used by W4.B.head and by the JVM preview renderer with the same numbers (px).
 */
object HeaderFit {
    data class Plan(val showSub: Boolean, val showRefresh: Boolean, val titleFits: Boolean, val titleWidthPx: Float)

    /** [avail] = content width − icon; [title] / [sub] natural widths; [refresh] = button width; [gap] between title and sub */
    fun plan(avail: Float, title: Float, sub: Float, refresh: Float, gap: Float, narrow: Boolean = false): Plan {
        // a narrow widget (≤ 2 cells, < 200dp) has no refresh button at all: a tap on the widget opens the app, which refreshes it
        if (narrow) return plan(avail, title, sub, Float.POSITIVE_INFINITY, gap, false)
        val hasSub = sub > 0f
        return when {
            title + (if (hasSub) sub + gap else 0f) + refresh <= avail -> Plan(hasSub, true, true, avail - refresh - (if (hasSub) sub + gap else 0f))
            hasSub && title + sub + gap <= avail -> Plan(true, false, true, avail - sub - gap)
            title + refresh <= avail -> Plan(false, true, true, avail - refresh)
            title <= avail -> Plan(false, false, true, avail)
            else -> Plan(false, false, false, avail)
        }
    }
}

/**
 * v13 countdown caption (the user: «روز · ۳۰ مرداد» came out in the wrong order): «روز تا ۳۰ مرداد», the date wrapped in
 * FSI…PDI so the bidi algorithm keeps «۳۰ مرداد» as one run; the longest candidate that [fits] wins.
 */
object CountdownCaption {
    const val FSI = '\u2068'; const val PDI = '\u2069'
    fun iso(s: String) = "$FSI$s$PDI"
    fun candidates(what: String, date: String, withHeader: Boolean): List<String> =
        if (date.isBlank()) listOf(if (withHeader) "روز" else "روز تا $what", "روز")
        else if (withHeader) listOf("روز تا ${iso(date)}", "روز")
        else listOf("روز تا $what، ${iso(date)}", "روز تا $what", "روز")
    fun of(what: String, date: String, withHeader: Boolean, fits: (String) -> Boolean): String =
        candidates(what, date, withHeader).let { c -> c.firstOrNull(fits) ?: c.last() }
}
