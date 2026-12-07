package ir.konkur.planner.data

/**
 * v14 (the user, 2026-12-07, angry: «اعمال: روزی X بیشتر» — never again): the app NEVER suggests or changes his daily hours
 * outside Settings. Every engine / plan line that asks for more time per day is dropped before it reaches Home, a hub,
 * a sheet, a widget or a notification. Pass progress lines («دور اول: ۸۴٪») stay. The only place the needed minutes are
 * shown is one quiet read-only line in Settings ([CapacitySummary.settingsLine]). Pure Kotlin (V14NoHoursPushTest).
 */
object NoHoursPush {
    private val PUSH = listOf("در روز لازم است", "بیشتر لازم است", "ساعت بیشتر", "وقت بیشتر", "افزایش ساعت", "اعمال: روزی", "روزی حدود",
        "هر روز لازم", "به وقت مطالعه اضافه", "ساعت اضافه", "دقیقه بیشتر در روز", "ساعت‌های مطالعه را")
    fun isPush(line: String): Boolean = PUSH.any { line.contains(it) }
    fun clean(lines: List<String>): List<String> = lines.filterNot { isPush(it) }
}
