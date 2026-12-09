package ir.konkur.engine

/**
 * v15.1 (F, the user: «لایتنر یعنی چه؟» — no jargon): every user-visible «لایتنر» becomes plain Persian. The literals in the
 * engine and the app were rewritten; this table also cleans text that was STORED before (old block titles in the database,
 * old data files) on its way to the screen, notifications and widgets ([Fa.text], SubjectFa.clean). Internal ids
 * (leitner_arabic, vocab_leitner, Leitner classes) are not touched. Longest phrases first. Unit-tested.
 */
object PlainWords {
    val MAP: List<Pair<String, String>> = listOf(
        "جعبهٔ لایتنر" to "جعبهٔ کارت‌های حفظی",
        "جعبه‌ی لایتنر" to "جعبه‌ی کارت‌های حفظی",
        "جعبه لایتنر" to "جعبه‌ی کارت‌های حفظی",
        "خانهٔ اول لایتنر" to "خانهٔ اول کارت‌ها",
        "سررسید لایتنر" to "کارت‌های حفظیِ امروز",
        "کارت‌های لایتنر" to "کارت‌های حفظی",
        "کارتهای لایتنر" to "کارت‌های حفظی",
        "کارت لایتنر" to "کارت حفظی",
        "لایتنر صبح" to "مرور سریع حفظیات (صبح)",
        "مرور لایتنر" to "مرور کارت‌های حفظی",
        "لایتنر لغت" to "مرور کارت‌های لغت",
        "لایتنر اپ" to "کارت‌های حفظیِ اپ",
        "با لایتنر" to "با کارت‌های حفظی",
        "به لایتنر" to "به کارت‌های حفظی",
        "لایتنر" to "مرور کارت‌های حفظی",
        "پیمانه‌ی زمان‌دار" to "تست زمان‌دار",
        "پیمانه زمان‌دار" to "تست زمان‌دار"
    )
    /** v15.2: words no screen, notification or widget may show (review/v15_1_wording.md); kept here, the one file the jargon scan skips */
    val BANNED_UI: List<String> = listOf("لایتنر", "پیمانه", "SRS", "ظرفیت", "اسلات", "بلاک", "بلوک")
    fun plain(s: String): String {
        if (!s.contains("لایتنر") && !s.contains("پیمانه")) return s
        var t = s
        for ((a, b) in MAP) if (t.contains(a)) t = t.replace(a, b)
        return t
    }
}
