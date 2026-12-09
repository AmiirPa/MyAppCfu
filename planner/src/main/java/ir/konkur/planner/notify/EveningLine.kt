package ir.konkur.planner.notify

/**
 * v14 evening notification text (pure; V14EveningTest). See [Evening].
 */
object EveningLine {
    data class Text(val title: String, val body: String)
    /** [done] sessions completed of [planned]; [minutes] studied; [debt] sessions of today not done; tomorrow's first real lesson */
    fun build(planned: Int, done: Int, minutes: Int, debt: Int, tomorrowClock: String?, tomorrowName: String?, digits: (Int) -> String = { it.toString() }): Text? {
        if (planned <= 0 && tomorrowName == null) return null
        val parts = ArrayList<String>()
        if (planned > 0) {
            parts += "${digits(done)} از ${digits(planned)} جلسه"
            parts += "${digits(minutes)} دقیقه"
            parts += if (debt > 0) "بدهی ${digits(debt)}" else "بدون بدهی"
        }
        val title = if (planned > 0) "امروز: " + parts.joinToString("، ") else "امروز جلسه‌ای نداشتی"
        val body = if (tomorrowName != null) "فردا: $tomorrowName" + (tomorrowClock?.let { "، ساعت $it" } ?: "") else "برنامه‌ی فردا هنوز چیده نشده"
        return Text(title, body)
    }
    /** «nothing new»: the same text as the last posted one */
    fun isNew(text: Text, lastKey: String?): Boolean = key(text) != lastKey
    fun key(t: Text) = (t.title + "|" + t.body).hashCode().toString()
}

