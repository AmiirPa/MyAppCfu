package ir.konkur.planner.v14

/**
 * v14 جابه‌جایی کم‌انرژی: when today's energy is low (the check-in «انرژی» = کم, or a day-log energy of 1–2 out of 5), the app
 * OFFERS to do the current/next heavy session as a lighter one for the same minutes (flash cards, wrong answers, a review,
 * or an easier subject). Never forced: the student can say «نه، همان درس». The original session is NOT credited by the swap
 * (it stays in the plan's debt and is re-placed by the normal reflow), and the swap is recorded as an event. Pure Kotlin.
 */
object EnergySwap {
    enum class Light { FLASH, WRONGS, REVIEW, EASY_SUBJECT }
    /** engine check-in energy: 1 = low, 2 = normal, 3 = high; day log energy 1..5 */
    fun isLow(checkinEnergy: Int?, dayLogEnergy: Int?): Boolean = checkinEnergy == 1 || (dayLogEnergy != null && dayLogEnergy in 1..2)

    /** heavy = reading a new lesson / a test / a mock, not already a review or a light optional block */
    fun isHeavy(kindName: String?, optional: Boolean): Boolean {
        if (optional || kindName == null) return false
        val k = kindName.uppercase()
        return !(k.contains("REVIEW") || k.contains("LEITNER") || k.contains("MICRO") || k.contains("BREAK"))
    }

    data class Offer(val light: Light, val title: String, val detail: String)
    /** offers for [minutes] minutes, best first; [subjectKey] = Konkur subject of the session */
    fun offers(minutes: Int, dueCards: Int, dueWrongs: Int, subjectKey: String?, digits: (Int) -> String = { it.toString() }): List<Offer> {
        val out = ArrayList<Offer>()
        val sub = subjectKey?.let { " ${KonkurSubjects.fa(it)}" } ?: ""
        if (dueCards > 0) out += Offer(Light.FLASH, "مرور کارت‌ها${sub}", "${digits(minutes)} دقیقه مرور کارت‌های امروز")
        if (dueWrongs > 0) out += Offer(Light.WRONGS, "دفتر غلط‌ها", "${digits(minOf(dueWrongs, maxOf(2, minutes / 2)))} سؤالِ نوبت‌رسیده را دوباره حل کن")
        out += Offer(Light.REVIEW, "مرور همین درس", "${digits(minutes)} دقیقه مرور درسنامه یا یادداشت${sub}")
        out += Offer(Light.EASY_SUBJECT, "درس سبک‌تر", "${digits(minutes)} دقیقه روان‌شناسی یا اقتصاد (حفظی و سبک)")
        return out
    }

    /** the event row's extra JSON (kept tiny; read back by the report) */
    fun extra(light: Light, minutes: Int, subjectKey: String?) = "{\"light\":\"${light.name}\",\"min\":$minutes,\"subject\":\"${subjectKey ?: ""}\"}"
    const val EVENT = "energy_swap"
}
