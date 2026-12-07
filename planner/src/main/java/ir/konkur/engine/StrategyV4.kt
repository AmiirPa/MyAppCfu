package ir.konkur.engine

import kotlinx.serialization.json.*

/*
 * v3 engine: strategy_v4.json (research v4) — the سرباز معلم week, dead-time tasks, chronobiology placement,
 * consolidation session counts, nightly homework, daily تشریحی, score yield, ترمیم معدل passes, Farhangian ramp,
 * positive message templates and banned phrases. Every value has a built-in default equal to the research file,
 * so the engine works the same without the file; the file (when present) overrides the defaults.
 */

/** One slot of a day template (minutes from midnight; end may be < start for sleep across midnight). */
data class RoutineSlot(
    val start: Int, val end: Int, val kind: String, val label: String,
    val weight: String? = null, val deadTime: Boolean = false, val elastic: Boolean = false, val buffer: Boolean = false
)

data class DayKindTemplate(
    val id: String,
    val days: List<String>,
    /** study minutes: floor (a successful day), target (default plan), ceiling (max) */
    val floor: Int, val target: Int, val ceiling: Int,
    val slots: List<RoutineSlot>
)

data class DeadTask(val id: String, val title: String, val minutes: Int, val needsPen: Boolean = false)

data class ConsolLevel(val sessionMin: Int, val reviewMin: Int, val reviewTests: Int, val newReadMin: Int, val newTests: Int, val tashrihiMin: Int)

data class ConsolOverride(val newLessons: Double, val testsFactor: Double)

data class TarmimPass(val n: Int, val title: String, val from: Long?, val to: Long?, val share: Double)

data class FarhangianRamp(val fromMonth: Int, val toMonth: Int, val hooshHours: Double, val talimHours: Double)

data class StrategyV4(
    val dayKinds: Map<String, DayKindTemplate> = DEFAULT_DAY_KINDS,
    val deadTasks: List<DeadTask> = DEFAULT_DEAD_TASKS,
    val teachingBreakTasks: List<String> = listOf("leitner_arabic", "leitner_english", "mistake_notebook", "mental_recall"),
    /** engine subject id -> "heavy" | "medium" | "light" */
    val subjectWeight: Map<String, String> = DEFAULT_WEIGHT,
    val bannedPhrases: List<String> = DEFAULT_BANNED,
    val templates: List<String> = DEFAULT_TEMPLATES,
    val maxMessageChars: Int = 45,
    val consolByLevel: Map<Level, ConsolLevel> = DEFAULT_CONSOL,
    val consolOverrides: Map<String, ConsolOverride> = DEFAULT_CONSOL_OVERRIDES,
    val maxTestsOneSitting: Int = 40,
    val prevLessonsBack: Int = 2,
    val homeworkMinByLevel: Map<Level, Int> = lv(15, 15, 20, 20, 15, 15),
    val tashrihiSchoolMin: Map<Level, Int> = lv(40, 40, 40, 30, 25, 20),
    val tashrihiHomeMin: Map<Level, Int> = lv(75, 75, 75, 60, 45, 40),
    val tashrihiQuestionsPer30: Map<Level, Int> = lv(5, 5, 6, 8, 10, 12),
    /** easiest to score first (economy → psychology → sociology …) */
    val yieldOrder: List<String> = listOf("economy", "psychology", "sociology", "arabic", "literature", "philosophy_logic", "history", "geography", "math"),
    /** realistic Konkur percent target (mid of the research range) */
    val yieldTargets: Map<String, Double> = mapOf("economy" to 0.85, "psychology" to 0.8, "sociology" to 0.8, "history" to 0.55,
        "geography" to 0.55, "philosophy_logic" to 0.45, "literature" to 0.45, "arabic" to 0.4, "math" to 0.25),
    val grade11Retake: List<String> = listOf("farsi11", "arabi11", "dini11", "english11", "tarikh11", "jameeh11"),
    val nahaeiStart: JalaliDate = JalaliDate(1406, 3, 2),
    val nahaeiEnd: JalaliDate = JalaliDate(1406, 3, 31),
    val tarmimPasses: List<TarmimPass> = listOf(
        TarmimPass(1, "دور اول نهایی", JalaliDate(1405, 9, 9).toEpochDay(), JalaliDate(1405, 12, 15).toEpochDay(), 0.55),
        TarmimPass(2, "دور دوم نهایی", JalaliDate(1405, 12, 16).toEpochDay(), JalaliDate(1406, 2, 10).toEpochDay(), 0.3),
        TarmimPass(3, "دور سوم نهایی", JalaliDate(1406, 2, 11).toEpochDay(), null, 0.15)),
    val farhangianRamp: List<FarhangianRamp> = listOf(FarhangianRamp(9, 10, 1.5, 0.5), FarhangianRamp(11, 12, 2.5, 1.0),
        FarhangianRamp(13, 14, 3.0, 1.5), FarhangianRamp(15, 99, 3.0, 1.5)),
    val minimumViableDay: Int = 45,
    val rescueShrink: Double = 0.5,
    val fridayBufferMinutes: Int = 120,
    val loaded: Boolean = false
) {
    fun weightOf(sid: String): String = subjectWeight[sid] ?: "medium"

    companion object {
        private fun lv(zero: Int, vw: Int, w: Int, m: Int, g: Int, e: Int) = mapOf(Level.ZERO to zero, Level.VERY_WEAK to vw, Level.WEAK to w,
            Level.MEDIUM to m, Level.GOOD to g, Level.EXCELLENT to e)

        fun hm(s: String?): Int? {
            val t = s?.trim()?.let { Fa.toLatinDigits(it) } ?: return null
            val p = t.split(':'); if (p.size != 2) return null
            val h = p[0].toIntOrNull() ?: return null; val m = p[1].toIntOrNull() ?: return null
            return h * 60 + m
        }

        private fun s(a: String, b: String, k: String, l: String, w: String? = null, dead: Boolean = false, el: Boolean = false, buf: Boolean = false) =
            RoutineSlot(hm(a)!!, hm(b)!!, k, l, w, dead, el, buf)

        /** research v4 day templates (holiday_full added for holidays/نوروز: 10 h target, 12 h ceiling) */
        val DEFAULT_DAY_KINDS: Map<String, DayKindTemplate> = listOf(
            DayKindTemplate("sat_commute_day", listOf("sat"), 90, 210, 270, listOf(
                s("05:00", "05:20", "wake", "بیداری و صبحانهٔ سبک"),
                s("05:20", "07:00", "commute", "راه و انتظار ماشین", dead = true, el = true),
                s("07:00", "14:00", "teaching", "تدریس"),
                s("14:00", "15:00", "cook_lunch", "آشپزی و ناهار"),
                s("15:00", "15:25", "nap", "چرت کوتاه با زنگ ۲۵ دقیقه"),
                s("15:30", "18:15", "study", "مطالعه", "heavy"),
                s("18:15", "19:15", "cook_dinner", "شام و تماس با خانواده"),
                s("19:15", "21:00", "study", "تشریحی و تکلیف شب", "medium"),
                s("21:30", "05:00", "sleep", "خواب"))),
            DayKindTemplate("school_stay_day", listOf("sun", "mon", "tue"), 120, 270, 330, listOf(
                s("06:00", "06:20", "wake", "بیداری و صبحانه"),
                s("06:20", "06:45", "micro", "مرور کارت‌های لغت و آیات دینی", "light", dead = true),
                s("06:45", "07:00", "prep", "آماده‌شدن کلاس"),
                s("07:00", "14:00", "teaching", "تدریس"),
                s("14:00", "15:00", "cook_lunch", "آشپزی و ناهار"),
                s("15:00", "15:25", "nap", "چرت کوتاه"),
                s("15:30", "18:30", "study", "مطالعه", "heavy"),
                s("18:30", "19:15", "dinner", "شام گرم‌کردنی"),
                s("19:15", "21:30", "study", "مطالعه و تکلیف شب", "medium"),
                s("22:00", "06:00", "sleep", "خواب"))),
            DayKindTemplate("wed_half_day", listOf("wed"), 90, 210, 270, listOf(
                s("06:00", "06:20", "wake", "بیداری"),
                s("06:20", "06:45", "micro", "مرور سریع حفظیات", "light", dead = true),
                s("07:00", "12:00", "teaching", "تدریس"),
                s("12:00", "14:00", "commute", "برگشت به خانه", dead = true, el = true),
                s("14:00", "15:00", "lunch", "ناهار خانه"),
                s("15:00", "15:25", "nap", "چرت کوتاه"),
                s("15:30", "18:15", "study", "مطالعه", "heavy"),
                s("18:15", "19:30", "dinner", "استراحت و شام"),
                s("19:30", "21:15", "study", "تشریحی و مرور", "medium"),
                s("22:30", "07:00", "sleep", "خواب"))),
            DayKindTemplate("thu_full_home", listOf("thu"), 300, 510, 600, listOf(
                s("07:00", "07:30", "wake", "بیداری و صبحانه"),
                s("07:45", "12:45", "study", "مطالعه صبح", "heavy"),
                s("12:45", "14:00", "lunch", "ناهار و استراحت"),
                s("14:00", "14:25", "nap", "چرت کوتاه"),
                s("14:30", "17:15", "study", "مطالعه عصر", "medium"),
                s("17:15", "17:45", "free", "ورزش یا بیرون"),
                s("17:45", "19:30", "study", "مطالعه", "medium"),
                s("19:30", "20:15", "dinner", "شام"),
                s("20:15", "22:00", "study", "مطالعه سبک و تکلیف شب", "light"),
                s("23:00", "07:00", "sleep", "خواب"))),
            DayKindTemplate("fri_home_review", listOf("fri"), 240, 420, 600, listOf(
                s("07:30", "08:00", "wake", "بیداری"),
                s("08:00", "12:15", "study", "آزمونک و مرور هفته", "heavy"),
                s("12:15", "14:30", "lunch", "ناهار، خانواده و چرت"),
                s("14:30", "18:00", "study", "وقت جبران و مرور", "medium", buf = true),
                s("18:00", "19:30", "free", "آزاد"),
                s("19:30", "21:00", "study", "مطالعه سبک", "light"),
                s("21:00", "21:30", "plan", "بستن کوله برای شنبه"),
                s("22:00", "05:00", "sleep", "خواب زود برای شنبه"))),
            DayKindTemplate("holiday_full", listOf(), 360, 600, 720, listOf(
                s("06:45", "07:15", "wake", "بیداری و صبحانه"),
                s("07:30", "13:00", "study", "مطالعه صبح", "heavy"),
                s("13:00", "14:00", "lunch", "ناهار"),
                s("14:00", "14:25", "nap", "چرت کوتاه"),
                s("14:30", "19:45", "study", "مطالعه عصر", "medium"),
                s("19:45", "20:30", "dinner", "شام و استراحت"),
                s("20:30", "22:45", "study", "مطالعه سبک و تکلیف شب", "light"),
                s("23:15", "06:45", "sleep", "خواب")))
        ).associateBy { it.id }

        val DEFAULT_DEAD_TASKS = listOf(
            DeadTask("leitner_arabic", "مرور کارت‌های لغت عربی", 10), DeadTask("leitner_english", "مرور کارت‌های لغت انگلیسی", 10),
            DeadTask("mistake_notebook", "۵ اشتباه دفتر خطا", 5), DeadTask("definitions_cards", "کارت تعریف اقتصاد و روان", 10),
            DeadTask("sociology_concepts", "کارت مفهوم جامعه‌شناسی", 10), DeadTask("history_dates", "کارت تاریخ‌ها", 10),
            DeadTask("arayeh_cards", "کارت آرایه‌های ادبی", 10), DeadTask("dini_ayat", "آیات و ترجمهٔ دینی", 10),
            DeadTask("farsi_hefz", "حفظ شعر و معنی واژه", 10), DeadTask("voice_summary", "گوش دادن خلاصهٔ صوتی", 10),
            DeadTask("mental_recall", "یادآوری تیترهای دیروز", 5), DeadTask("mini_tests_printed", "۵ تست کوتاه چاپی", 10, needsPen = true))

        val DEFAULT_WEIGHT = mapOf("math" to "heavy", "arabic" to "heavy", "philosophy_logic" to "heavy", "hoosh_moallemi" to "heavy",
            "literature" to "medium", "history" to "medium", "geography" to "medium",
            "psychology" to "light", "economy" to "light", "sociology" to "light", "dini" to "light", "talim_tarbiat" to "light",
            "english" to "light", "farsi" to "medium", "salamat" to "light")

        val DEFAULT_BANNED = listOf("نمی‌رسی", "نمی‌شه رسوند", "جا نمی‌شود", "جا نمی‌شه", "عقب افتادی", "وقت کم است", "از دست دادی", "شکست",
            "نمی‌رسد", "تمام نمی‌شود", "کافی نیست", "نمی‌شود رساند", "عقب است", "عقب هستی", "عقب مانده", "خراب", "ناامید", "غیرممکن", "نخوانده‌ای",
            "اصلاً خوانده نشده", "عقب‌افتاده", "عقب‌ماندگی")

        val DEFAULT_TEMPLATES = listOf(
            "یک جلسه جابه‌جا شد؛ بقیهٔ روز آماده است.", "از همین الان شروع کنیم؛ برنامه تازه شد.", "کف امروز ۴۵ دقیقه است؛ همین کافی است.",
            "این کار رفت به وقت جبرانِ جمعه.", "۱۰ دقیقه مرور، بعد ادامه می‌دهیم.", "امروز هم یک قدم جلو رفتی.", "نسخهٔ کوتاه این درس آماده است.",
            "ماشین دیر کرد؟ کارت‌های حفظی آماده‌اند.", "خسته‌ای؟ اول چرت، بعد درس.", "یک تست بزن؛ شروع همیشه سخت‌ترین است.",
            "کف امروز پر شد؛ هرچه بیشتر، جایزه.", "جلسه‌ی بعدی سبک است؛ با خیال راحت.", "تکلیف امشب فقط ۱۵ دقیقه است.",
            "دیروز را بخشیدیم؛ امروز مال توست.", "یک ساعت فقط یک ساعت است؛ روز هنوز مال توست.", "درس جدید فردا، امشب فقط مرور.",
            "همین ۲ سؤال تشریحی امروز را ارزشمند کرد.", "هفته‌ات مرتب است؛ جمعه همه را جمع می‌کنیم.", "عالی بود؛ فردا ادامه می‌دهیم.",
            "برنامه با تو تنظیم شد، نه تو با برنامه.")

        val DEFAULT_CONSOL = mapOf(
            Level.ZERO to ConsolLevel(90, 10, 6, 40, 8, 10), Level.VERY_WEAK to ConsolLevel(90, 10, 6, 40, 8, 10),
            Level.WEAK to ConsolLevel(100, 10, 10, 40, 10, 10), Level.MEDIUM to ConsolLevel(105, 10, 12, 35, 15, 10),
            Level.GOOD to ConsolLevel(110, 8, 15, 30, 20, 8), Level.EXCELLENT to ConsolLevel(110, 8, 20, 25, 25, 8))

        val DEFAULT_CONSOL_OVERRIDES = mapOf("math" to ConsolOverride(0.5, 0.6), "arabic" to ConsolOverride(0.5, 0.7),
            "literature" to ConsolOverride(1.0, 0.8), "psychology" to ConsolOverride(1.0, 1.0), "economy" to ConsolOverride(2.0, 1.0),
            "sociology" to ConsolOverride(2.0, 1.0), "history" to ConsolOverride(2.0, 1.0), "geography" to ConsolOverride(2.0, 1.0))

        private val SUBJECT_KEY = mapOf("math" to "math", "arabic_grammar" to "arabic", "arabic" to "arabic", "fonoon_aruz" to "literature", "fonoon" to "literature",
            "logic" to "philosophy_logic", "philosophy" to "philosophy_logic", "hoosh_farhangian" to "hoosh_moallemi", "literature_arayeh" to "literature",
            "history" to "history", "geography" to "geography", "psychology" to "psychology", "economy" to "economy", "sociology" to "sociology",
            "dini" to "dini", "talim_tarbiat" to "talim_tarbiat", "english_nahaei" to "english", "farsi" to "farsi")

        private fun levelKey(k: String): List<Level> = when (k) {
            "very_weak" -> listOf(Level.ZERO, Level.VERY_WEAK); else -> listOfNotNull(Level.of(k))
        }

        private fun levelInts(o: JsonObject?): Map<Level, Int>? = o?.entries?.flatMap { (k, v) ->
            val n = (v as? JsonPrimitive)?.intOrNullLenient() ?: return@flatMap emptyList()
            levelKey(k).map { it to n }
        }?.toMap()?.takeIf { it.isNotEmpty() }

        /** Overlay strategy_v4.json on the defaults; unknown/missing parts keep the defaults. */
        fun parse(text: String?): StrategyV4 {
            if (text.isNullOrBlank()) return StrategyV4()
            val o = runCatching { Json.parseToJsonElement(text) as? JsonObject }.getOrNull() ?: return StrategyV4()
            var r = StrategyV4(loaded = true)
            runCatching {
                val st = o["soldier_teacher_week"] as? JsonObject
                val kinds = (st?.get("day_kinds") as? JsonObject)?.mapNotNull { (id, v) ->
                    val k = v as? JsonObject ?: return@mapNotNull null
                    val h = k["study_h"] as? JsonObject
                    val slots = (k["slots"] as? JsonArray)?.mapNotNull { e ->
                        val x = e as? JsonObject ?: return@mapNotNull null
                        val a = hm(x.str("start")) ?: return@mapNotNull null; val b = hm(x.str("end")) ?: return@mapNotNull null
                        RoutineSlot(a, b, x.str("kind") ?: "other", Tone.clean(x.str("label_fa") ?: ""), x.str("weight"),
                            x.bool("dead_time") ?: false, x.bool("elastic") ?: false, x.bool("buffer") ?: false)
                    }.orEmpty()
                    val def = DEFAULT_DAY_KINDS[id]
                    // the research slots are fine-grained (one per block); merge consecutive study slots into windows
                    DayKindTemplate(id, (k["days"] as? JsonArray)?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull } ?: def?.days.orEmpty(),
                        ((h?.dbl("floor") ?: (def?.floor ?: 120) / 60.0) * 60).toInt(), ((h?.dbl("target") ?: (def?.target ?: 240) / 60.0) * 60).toInt(),
                        ((h?.dbl("ceiling") ?: (def?.ceiling ?: 300) / 60.0) * 60).toInt(), mergeStudy(slots).ifEmpty { def?.slots.orEmpty() })
                }?.associateBy { it.id }
                if (!kinds.isNullOrEmpty()) {
                    // the user may study 10 h on Thursday/Friday (ceiling), the holiday template stays built in
                    val adj = kinds.mapValues { (id, k) -> if (id.startsWith("thu") || id.startsWith("fri")) k.copy(ceiling = maxOf(k.ceiling, 600)) else k }
                    r = r.copy(dayKinds = DEFAULT_DAY_KINDS + adj)
                }
                val cook = st?.get("cooking") as? JsonObject
                if (cook != null) Unit
            }
            runCatching {
                val d = o["dead_time_tasks"] as? JsonObject
                val ts = (d?.get("tasks") as? JsonArray)?.mapNotNull { e ->
                    val x = e as? JsonObject ?: return@mapNotNull null
                    DeadTask(x.str("id") ?: return@mapNotNull null, Tone.clean(x.str("fa") ?: return@mapNotNull null), x.int("min") ?: 10, x.bool("needs_pen") ?: false)
                }
                if (!ts.isNullOrEmpty()) r = r.copy(deadTasks = ts)
                val tb = ((d?.get("teaching_breaks") as? JsonObject)?.get("tasks") as? JsonArray)?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
                if (!tb.isNullOrEmpty()) r = r.copy(teachingBreakTasks = tb)
            }
            runCatching {
                val w = (o["chronobiology"] as? JsonObject)?.get("subject_weight") as? JsonObject
                if (w != null) {
                    val m = HashMap(DEFAULT_WEIGHT)
                    for (cat in listOf("light", "medium", "heavy")) (w[cat] as? JsonArray)?.forEach { e ->
                        val k = (e as? JsonPrimitive)?.contentOrNull ?: return@forEach
                        val sid = SUBJECT_KEY[k] ?: return@forEach
                        // arabic: grammar heavy wins over translation medium; literature: aruz heavy only when from zero (planner decides)
                        if (sid == "literature" && cat == "heavy") return@forEach
                        if (sid == "arabic" && cat != "heavy" && m[sid] == "heavy") return@forEach
                        m[sid] = cat
                    }
                    r = r.copy(subjectWeight = m)
                }
            }
            runCatching {
                val f = o["flex_and_perfectionism"] as? JsonObject
                val banned = (f?.get("banned_phrases") as? JsonArray)?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
                if (!banned.isNullOrEmpty()) r = r.copy(bannedPhrases = (DEFAULT_BANNED + banned).distinct())
                val tpl = (f?.get("message_templates_fa") as? JsonArray)?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
                if (!tpl.isNullOrEmpty()) r = r.copy(templates = tpl.map { Fa.digits(Tone.clean(it)) })
                (f?.get("message_style") as? JsonObject)?.int("max_chars")?.let { r = r.copy(maxMessageChars = it) }
                (f?.get("minimum_viable_day") as? JsonObject)?.int("minutes")?.let { r = r.copy(minimumViableDay = it) }
                (f?.get("rescue_the_day") as? JsonObject)?.dbl("shrink_ratio")?.let { r = r.copy(rescueShrink = it.coerceIn(0.3, 0.9)) }
            }
            runCatching {
                val c = o["consolidation_session"] as? JsonObject
                val by = (c?.get("by_level") as? JsonObject)?.entries?.flatMap { (k, v) ->
                    val x = v as? JsonObject ?: return@flatMap emptyList()
                    val cl = ConsolLevel(x.int("session_min") ?: 100, x.int("review_min") ?: 10, x.int("review_tests") ?: 10,
                        x.int("new_read_min") ?: 40, x.int("new_tests") ?: 10, x.int("tashrihi_min") ?: 10)
                    levelKey(k).map { it to cl }
                }?.toMap()
                if (!by.isNullOrEmpty()) r = r.copy(consolByLevel = DEFAULT_CONSOL + by)
                val ov = (c?.get("subject_overrides") as? JsonObject)?.mapNotNull { (k, v) ->
                    val x = v as? JsonObject ?: return@mapNotNull null
                    val sid = SUBJECT_KEY[k] ?: return@mapNotNull null
                    sid to ConsolOverride(x.dbl("new_lessons") ?: 1.0, x.dbl("tests_factor") ?: 1.0)
                }?.toMap()
                if (!ov.isNullOrEmpty()) r = r.copy(consolOverrides = DEFAULT_CONSOL_OVERRIDES + ov)
                val rules = c?.get("rules") as? JsonObject
                rules?.int("max_tests_one_sitting")?.let { r = r.copy(maxTestsOneSitting = it) }
                rules?.int("prev_lessons_back")?.let { r = r.copy(prevLessonsBack = it.coerceIn(1, 4)) }
                levelInts((c?.get("nightly_homework") as? JsonObject)?.get("min_by_level") as? JsonObject)?.let { r = r.copy(homeworkMinByLevel = r.homeworkMinByLevel + it) }
                val dt = c?.get("daily_tashrihi") as? JsonObject
                levelInts(dt?.get("min_school_day") as? JsonObject)?.let { r = r.copy(tashrihiSchoolMin = r.tashrihiSchoolMin + it) }
                levelInts(dt?.get("min_home_day") as? JsonObject)?.let { r = r.copy(tashrihiHomeMin = r.tashrihiHomeMin + it) }
                levelInts(dt?.get("questions_per_30min") as? JsonObject)?.let { r = r.copy(tashrihiQuestionsPer30 = r.tashrihiQuestionsPer30 + it) }
            }
            runCatching {
                val y = o["score_yield"] as? JsonObject
                val ord = (y?.get("easiest_to_score_order") as? JsonArray)?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
                    ?.flatMap { if (it == "history_geography") listOf("history", "geography") else listOf(it) }
                if (!ord.isNullOrEmpty()) r = r.copy(yieldOrder = ord)
                val tg = (y?.get("realistic_targets_for_user_fa") as? JsonObject)?.flatMap { (k, v) ->
                    val nums = Regex("\\d+").findAll(Fa.toLatinDigits((v as? JsonPrimitive)?.contentOrNull ?: "")).map { it.value.toDouble() }.toList()
                    if (nums.isEmpty()) emptyList() else {
                        val mid = nums.average() / 100.0
                        (if (k == "history_geography") listOf("history", "geography") else listOf(k)).map { it to mid }
                    }
                }?.toMap()
                if (!tg.isNullOrEmpty()) r = r.copy(yieldTargets = r.yieldTargets + tg)
            }
            runCatching {
                val t = o["tarmim_moadel"] as? JsonObject
                val g11 = ((t?.get("rules") as? JsonObject)?.get("grade11_effective_courses_ensani") as? JsonArray)?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
                if (!g11.isNullOrEmpty()) r = r.copy(grade11Retake = g11)
                val sch = t?.get("nahaei_1406_schedule") as? JsonObject
                JalaliDate.parseOrNull(sch?.str("estimate_start"))?.let { r = r.copy(nahaeiStart = it) }
                JalaliDate.parseOrNull(sch?.str("estimate_end"))?.let { r = r.copy(nahaeiEnd = it) }
                val ps = ((t?.get("passes_plan") as? JsonObject)?.get("passes") as? JsonArray)?.mapNotNull { e ->
                    val x = e as? JsonObject ?: return@mapNotNull null
                    TarmimPass(x.int("n") ?: return@mapNotNull null, Tone.clean(x.str("name_fa") ?: ""), JalaliDate.parseOrNull(x.str("from"))?.toEpochDay(),
                        JalaliDate.parseOrNull(x.str("to"))?.toEpochDay(), x.dbl("time_share") ?: 0.3)
                }
                if (!ps.isNullOrEmpty()) r = r.copy(tarmimPasses = ps)
            }
            runCatching {
                val p = ((o["farhangian_booklet"] as? JsonObject)?.get("plan") as? JsonObject)?.get("weekly_h_by_phase") as? JsonArray
                val ramps = p?.mapNotNull { e ->
                    val x = e as? JsonObject ?: return@mapNotNull null
                    fun mon(s: String?): Int? { val q = s?.split('/') ?: return null; val y = q.getOrNull(0)?.toIntOrNull() ?: return null; val m = q.getOrNull(1)?.toIntOrNull() ?: return null; return (y - 1405) * 12 + m }
                    FarhangianRamp(mon(x.str("from")) ?: return@mapNotNull null, mon(x.str("to")) ?: 99, x.dbl("hoosh") ?: 2.0, x.dbl("talim") ?: 1.0)
                }
                if (!ramps.isNullOrEmpty()) r = r.copy(farhangianRamp = ramps)
            }
            return r
        }

        /** merge consecutive study-like slots (study, warmup, homework, review, break inside study time) into one window slot */
        internal fun mergeStudy(slots: List<RoutineSlot>): List<RoutineSlot> {
            val studyKinds = setOf("study", "warmup", "homework", "review", "break", "buffer", "wake_study")
            val out = mutableListOf<RoutineSlot>()
            var cur: RoutineSlot? = null
            for (x in slots.sortedBy { if (it.kind == "sleep") 24 * 60 + it.start else it.start }) {
                val isStudy = x.kind in studyKinds && x.kind != "wake_study"
                if (isStudy) {
                    val c = cur
                    cur = if (c != null && x.start - c.end <= 15) c.copy(end = maxOf(c.end, x.end), buffer = c.buffer || x.buffer,
                        weight = c.weight ?: x.weight) else { c?.let { out += it.copy(kind = "study", label = "مطالعه") }; x.copy(kind = "study", label = "مطالعه") }
                } else {
                    cur?.let { out += it.copy(kind = "study", label = "مطالعه") }; cur = null
                    out += if (x.kind == "wake_study") x.copy(kind = "micro", deadTime = true) else x
                }
            }
            cur?.let { out += it.copy(kind = "study", label = "مطالعه") }
            return out
        }
    }
}
