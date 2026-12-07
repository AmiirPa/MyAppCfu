package ir.konkur.engine

import kotlinx.serialization.Serializable
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/* =====================================================================================================================
 * v6 — «کجا هستی؟» (where the soldier-teacher sleeps tonight), «کیف کتاب» (where each book is), «کیف این هفته»,
 * «شروع از اول از همین لحظه», late-start alert, pass growth if the weekly load grows.
 * ===================================================================================================================== */

/** one-tap answers of «کجا هستی؟» */
@Serializable
enum class WhereChoice(val fa: String) {
    TONIGHT_HOME("امشب خونه‌ام"),
    TONIGHT_SCHOOL("امشب مدرسه می‌مونم"),
    WEEK_SCHOOL("کل هفته مدرسه‌ام"),
    /** v9: e.g. school closed — every day until Friday at home, no school, no ride */
    WEEK_HOME("کل هفته خونه‌ام")
}

object Whereabouts {
    val choices: List<WhereChoice> = WhereChoice.entries

    /** the place on [day]: the check-in answer, else the usual week (school nights Sat–Tue when he stays at school) */
    fun placeOf(planner: Planner, input: PlanInput, day: Long): Place {
        input.overrides[day]?.place?.let { return it }
        return usualPlace(planner, input, day)
    }

    fun usualPlace(planner: Planner, input: PlanInput, day: Long): Place {
        val p = input.profile
        if (!p.sarbazActive || !p.sarbaz.stayAtSchool) return Place.HOME
        return when (planner.dayTypeFor(day, input.copy(overrides = input.overrides.mapValues { it.value.copy(dayType = null) }))) {
            DayType.TRAVEL_TO_SCHOOL, DayType.SCHOOL -> Place.SCHOOL
            else -> Place.HOME
        }
    }

    /** a book can be studied at [place]: it is there, or it is a PDF on the phone, or locations are not tracked */
    fun bookAvailable(profile: UserProfile, bookId: String, place: Place): Boolean {
        if (!profile.booksTracked) return true
        if (bookId in profile.pdfBooks) return true
        return (profile.bookPlaces[bookId] ?: Place.HOME) == place
    }

    fun placeOfBook(profile: UserProfile, bookId: String): Place = profile.bookPlaces[bookId] ?: Place.HOME

    /**
     * Applies a «کجا هستی؟» answer given on [day] and returns the new overrides map (merged with the old ones).
     * TONIGHT_HOME: a school day becomes «روز برگشت به خانه»; the next school day starts with the ride back.
     * TONIGHT_SCHOOL: today (even Wednesday) is a school-stay day; a Saturday ride is not needed tomorrow.
     * WEEK_SCHOOL: every day until Friday is at school (school days = stay days, Thu/Fri keep their day type), next Saturday no ride.
     */
    /** v9: «کتاب‌ها پیشم نیست» from [from] to [toIncl] ("*" = every book; or the listed book ids); empty set clears it */
    fun booksAway(input: PlanInput, from: Long, toIncl: Long, books: Set<String>): Map<Long, DayOverride> {
        val ov = input.overrides.toMutableMap()
        for (d in from..toIncl) ov[d] = (ov[d] ?: DayOverride()).copy(booksAway = books.takeIf { it.isNotEmpty() })
        return ov
    }
    /** the last day (Friday) of the week of [day] */
    fun weekEnd(day: Long): Long { var d = day; while (Routines.weekIndex(d) != 7) d++; return d }

    fun apply(planner: Planner, input: PlanInput, day: Long, choice: WhereChoice): Map<Long, DayOverride> {
        val ov = input.overrides.toMutableMap()
        fun set(d: Long, type: DayType?, place: Place) {
            val cur = ov[d] ?: DayOverride()
            ov[d] = cur.copy(dayType = type ?: cur.dayType, place = place)
        }
        val clean = input.copy(overrides = input.overrides.mapValues { it.value.copy(dayType = null, place = null) })
        fun usual(d: Long) = planner.dayTypeFor(d, clean)
        val school = setOf(DayType.TRAVEL_TO_SCHOOL, DayType.SCHOOL, DayType.SCHOOL_THEN_HOME)
        when (choice) {
            WhereChoice.TONIGHT_HOME -> {
                val t = usual(day)
                set(day, if (t in school) DayType.SCHOOL_THEN_HOME else null, Place.HOME)
                val n = day + 1
                if (usual(n) in school) set(n, DayType.TRAVEL_TO_SCHOOL, Place.SCHOOL)
            }
            WhereChoice.TONIGHT_SCHOOL -> {
                val t = usual(day)
                set(day, if (t in school) DayType.SCHOOL else null, Place.SCHOOL)
                val n = day + 1
                if (usual(n) == DayType.TRAVEL_TO_SCHOOL) set(n, DayType.SCHOOL, Place.SCHOOL)
            }
            WhereChoice.WEEK_SCHOOL -> {
                var d = day
                while (true) {
                    val t = usual(d)
                    set(d, if (t in school) DayType.SCHOOL else null, Place.SCHOOL)
                    if (Routines.weekIndex(d) == 7) break
                    d++
                }
                if (usual(d + 1) == DayType.TRAVEL_TO_SCHOOL) set(d + 1, DayType.SCHOOL, Place.SCHOOL)
            }
            WhereChoice.WEEK_HOME -> {
                var d = day
                while (true) {
                    val t = usual(d)
                    set(d, if (t in school) DayType.HOME else null, Place.HOME)
                    if (Routines.weekIndex(d) == 7) break
                    d++
                }
            }
        }
        return ov
    }

    /** one line for the Home chip, e.g. «امشب: مدرسه» */
    fun line(planner: Planner, input: PlanInput, day: Long): String = "امشب: ${placeOf(planner, input, day).fa}"
}

/** «کیف این هفته»: 2–3 light books to take to school for next week */
data class BagItem(val bookId: String, val title: String, val minutes: Int, val reason: String)
data class BagSuggestion(val take: List<BagItem>, val stayHome: List<String>, val line: String)

object Bag {
    private val MEMORY = listOf("dini", "history", "sociology", "psychology", "geography", "economy", "farsi")
    private val HEAVY = setOf("math", "arabic", "english", "philosophy_logic")

    /**
     * From next week's plan (blocks of [weekStart]..+6): books studied on school-place days, memory subjects first;
     * heavy skill books (ریاضی، عربی…) stay home for Thursday/Friday unless they are a PDF on the phone.
     */
    fun suggest(planner: Planner, data: StudyData, input: PlanInput, weekStart: Long, blocks: List<PlannedBlock>, max: Int = 3): BagSuggestion {
        val p = input.profile
        val schoolDays = (weekStart until weekStart + 7).filter { Whereabouts.usualPlace(planner, input, it) == Place.SCHOOL }.toSet()
        val anyPlace = p.copy(booksTracked = false)
        val minutes = HashMap<String, Int>()
        // plan the week as if every book were everywhere, then count the minutes each book is wanted on school days
        val src = if (p.booksTracked) runCatching {
            planner.plan(input.copy(profile = anyPlace, startDay = weekStart, startMinute = 0, horizonDays = 7)).blocks
        }.getOrDefault(blocks) else blocks
        for (b in src) if (b.epochDay in schoolDays) for (pt in b.portions) {
            val bid = pt.bookId ?: continue
            if (pt.kind == TaskKind.VIDEO) continue
            minutes[bid] = (minutes[bid] ?: 0) + pt.minutes
        }
        val cands = minutes.keys.mapNotNull { data.bookById[it] }.filter { it.id !in p.pdfBooks }
        val ranked = cands.sortedWith(compareBy<Book> { if (it.subjectId in HEAVY) 2 else if (it.subjectId in MEMORY) 0 else 1 }
            .thenBy { MEMORY.indexOf(it.subjectId).let { i -> if (i < 0) 99 else i } }
            .thenByDescending { minutes[it.id] ?: 0 })
        val light = ranked.filter { it.subjectId !in HEAVY }
        val chosen = (if (light.size >= 2) light else ranked).take(max.coerceIn(2, 3))
        val take = chosen.map { b ->
            val m = minutes[b.id] ?: 0
            BagItem(b.id, Texts.bookShort(b), m, if (b.subjectId in MEMORY) "حفظی و سبک؛ مناسب عصرهای مدرسه" else "در برنامهٔ روزهای مدرسه")
        }
        val stay = ranked.filter { it.subjectId in HEAVY && it !in chosen }.map { Texts.bookShort(it) }
        val line = if (take.isEmpty()) "این هفته کتاب اضافه لازم نیست"
            else "کیف این هفته: " + take.joinToString("، ") { it.title }
        return BagSuggestion(take, stay, Tone.clean(Fa.digits(line)))
    }

    /** «بردم»: the suggested books are now at school */
    fun confirm(profile: UserProfile, s: BagSuggestion): UserProfile =
        profile.copy(booksTracked = true, bookPlaces = profile.bookPlaces + s.take.associate { it.bookId to Place.SCHOOL })

    /** books back home (Wednesday / «امشب خونه‌ام» with the bag) */
    fun allHome(profile: UserProfile): UserProfile = profile.copy(bookPlaces = profile.bookPlaces.mapValues { Place.HOME })
}

/** «شروع از اول از همین لحظه» and the first run: plan starts today, at the current minute */
object FreshStart {
    /** first block a few minutes from now */
    const val LEAD_MINUTES = 5
    /** last minute of a fresh first day when the routine has no window left (sleep 22:30) */
    const val FIRST_DAY_END = 22 * 60 + 30

    /** the input for a fresh start at [today] [nowMinute]: start = now + 5′, ramp back to its first step, no history */
    fun input(base: PlanInput, today: Long, nowMinute: Int): PlanInput {
        val sm = (nowMinute + LEAD_MINUTES).coerceAtMost(24 * 60 - 1)
        return base.copy(startDay = today, startMinute = sm, planStartDay = today, loadHistory = emptyList(), usedToday = 0,
            previous = emptyList(), overrides = base.overrides.filterKeys { it >= today }.mapValues { (d, o) -> if (d == today) o.copy(totalMinutes = null, deltaMinutes = 0) else o })
    }

    /** share of today's study wall time still ahead of [startMinute] (pro-rates the ramp minutes of the first day) */
    fun remainingShare(windows: List<TimeRange>, startMinute: Int): Double {
        val total = windows.sumOf { it.minutes }
        if (total <= 0) return 1.0
        val left = windows.sumOf { r -> if (r.end <= startMinute) 0 else r.end - max(r.start, startMinute) }
        return (left.toDouble() / total).coerceIn(0.0, 1.0)
    }
}

/** late-start alert (moved from the app): from the count of snoozed / late starts in the last 7 days */
object LateStart {
    const val THRESHOLD = 5
    fun alert(lateStartsLast7Days: Int): PerfWarning? =
        if (lateStartsLast7Days < THRESHOLD) null
        else PerfWarning(WarningLevel.INFO, null, "برای جلسهٔ بعد، پنج دقیقه زودتر کتاب و دفتر را آماده کن تا با زنگ شروع شود")
    const val TITLE = "شروع جلسه‌ها چند بار دیر شد"
}

/** passes by the finals / Konkur at the real load and if the weekly load grows (honest numbers, constructive lines) */
data class PassGrowthRow(val subjectId: String, val title: String, val byFinals: List<Double>, val line: String)
data class PassGrowth(val scales: List<Double>, val rows: List<PassGrowthRow>, val totalLine: String)

object PassGrowthApi {
    val SCALES = listOf(1.0, 1.15, 1.3)

    fun of(planner: Planner, data: StudyData, input: PlanInput, finalsEnd: Long = JalaliDate(1406, 3, 31).toEpochDay(), scales: List<Double> = SCALES,
           base: PlanResult? = null): PassGrowth {
        val results = scales.map { s ->
            if (s == 1.0 && base != null) base else planner.plan(input.copy(settings = input.settings.copy(loadScale = s)))
        }
        val reports = results.map { PassReport.of(it, data, finalsEnd).associateBy { r -> r.subjectId } }
        val ids = reports.first().keys
        val rows = ids.map { sid ->
            val v = reports.map { it[sid]?.passesByFinals ?: 0.0 }
            val title = reports.first()[sid]?.title ?: sid
            val parts = scales.indices.drop(1).joinToString(" · ") { i -> "با ${pct(scales[i] - 1)} بیشتر: ${passText(v[i])}" }
            PassGrowthRow(sid, title, v, Tone.clean(Fa.digits("الان ${passText(v[0])} · $parts")))
        }.sortedByDescending { it.byFinals.first() }
        val avg = scales.indices.map { i -> rows.map { it.byFinals[i] }.average().takeIf { !it.isNaN() } ?: 0.0 }
        val total = "هر ${pct(scales.getOrElse(1) { 1.15 } - 1)} ساعت بیشتر در هفته، میانگین دورها تا خرداد از ${fmt(avg[0])} به ${fmt(avg.getOrElse(1) { avg[0] })} می‌رسد"
        return PassGrowth(scales, rows, Tone.clean(Fa.digits(total)))
    }

    private fun pct(x: Double) = Fa.digits("${(x * 100).roundToInt()}") + "٪"
    private fun fmt(x: Double) = Fa.digits(((x * 10).roundToInt() / 10.0).toString())
    private fun passText(x: Double): String = when {
        x >= 1.0 -> "${fmt(x)} دور"
        else -> "${Fa.percent(x)} دور اول"
    }
}
