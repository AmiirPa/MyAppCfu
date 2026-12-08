package ir.konkur.engine

import kotlinx.serialization.json.*

/**
 * v4 engine: research v5 (data/strategy_v5.json, applied after v3 and v4). Every value has a built-in default equal to
 * the research file, so the engine works without the file; the loaded file overrides only what it contains.
 */
data class BreakRow(
    val activity: String,
    val workMin: Int,
    val shortBreak: Int,
    val longBreak: Int,
    val longAfterBlocks: Int
)

data class VocabLevel(val enNew: Int, val arNew: Int, val reviewCap: Int, val minutes: Int)

data class ExtraDayType(val id: String, val fa: String, val floor: Int, val target: Int, val ceiling: Int)

data class StrategyV5(
    val loaded: Boolean = false,
    /** minutes per 60-minute block, per subject skill (arabic, arabic_vw, english, farsi, fonoon, math) */
    val splits: Map<String, Map<String, Int>> = DEFAULT_SPLITS,
    /** bookId -> lesson n -> topic name (قواعد / grammar / مبحث) */
    val topics: Map<String, Map<Int, String>> = DEFAULT_TOPICS,
    /** bookId -> chapter n -> chapter name (math 10 / 12 by chapter) */
    val chapters: Map<String, Map<Int, String>> = DEFAULT_CHAPTERS,
    val vocab: Map<Level, VocabLevel> = DEFAULT_VOCAB,
    val breaks: Map<String, BreakRow> = DEFAULT_BREAKS,
    /** minimum break shown in the app (research: 5; the user rejected tiny breaks, the planner keeps ≥ 10 between blocks) */
    val minBreak: Int = 10,
    val videoSegment: Int = 25,
    val videoOffScreenAfter60: Int = 10,
    val videoOffScreenAfter120: Int = 15,
    /** a day is never zero: floor of a heavy day */
    val floorNeverZero: Int = 20,
    val postTeachingGate: Int = 7,
    val maxNewPrioritiesPerWeek: Int = 2,
    val extraDayTypes: Map<String, ExtraDayType> = DEFAULT_EXTRA,
    val reasons: List<String> = DEFAULT_REASONS,
    val weeklyChecklist: List<String> = DEFAULT_CHECKLIST,
    /** rule id -> Persian text (advisor tips) */
    val rules: Map<String, String> = DEFAULT_RULES,
    val summerMode: String = "off_duty",
    val summerFrom: String = "1406/04/01",
    val summerTo: String = "1406/05/29"
) {
    fun split(key: String): Map<String, Int> = splits[key] ?: emptyMap()
    fun vocabFor(lv: Level): VocabLevel = vocab[lv] ?: vocab[Level.VERY_WEAK] ?: VocabLevel(8, 8, 40, 15)
    fun breakFor(activity: String): BreakRow = breaks[activity] ?: DEFAULT_BREAKS.getValue("memory_conceptual")

    companion object {
        val DEFAULT_SPLITS: Map<String, Map<String, Int>> = mapOf(
            "arabic" to linkedMapOf("grammar" to 20, "translation" to 20, "vocab" to 10, "comprehension" to 10),
            "arabic_vw" to linkedMapOf("grammar" to 20, "translation" to 25, "vocab" to 15),
            "english" to linkedMapOf("grammar" to 15, "vocab" to 15, "reading" to 15, "writing" to 8, "listening" to 7),
            "farsi" to linkedMapOf("mani_mafhoom" to 25, "dastoor" to 10, "arayeh" to 10, "loghat_emla" to 10, "tarikh_adabiat" to 5),
            "fonoon" to linkedMapOf("aruz_qafie" to 25, "arayeh" to 20, "tarikh_adabiat_sabk" to 15),
            "math" to linkedMapOf("lesson_or_video" to 25, "worked_examples" to 10, "tutorial_tests" to 20, "mixed_tests" to 5)
        )
        val DEFAULT_TOPICS: Map<String, Map<Int, String>> = mapOf(
            "arabi10" to mapOf(1 to "صیغه‌های فعل", 2 to "اعداد", 3 to "ثلاثی مجرد و مزید ۱", 4 to "ثلاثی مزید ۲", 5 to "جملهٔ اسمیه و فعلیه",
                6 to "اعراب اجزای جمله", 7 to "فعل مجهول", 8 to "جار و مجرور و نون وقایه"),
            "arabi11" to mapOf(1 to "اسم تفضیل و اسم مکان", 2 to "اسم فاعل، مفعول و مبالغه", 3 to "اسلوب شرط و ادات شرط", 4 to "معرفه و نکره، مضارع منصوب",
                5 to "معادل ماضی استمراری، بعید و مضارع التزامی", 6 to "لم، لِـ و لا", 7 to "افعال ناقصه"),
            "arabi12" to mapOf(1 to "حروف مشبهة بالفعل", 2 to "حال", 3 to "استثناء", 4 to "مفعول مطلق", 5 to "اسلوب ندا"),
            "english10" to mapOf(1 to "will / be going to", 2 to "comparative and superlative", 3 to "past continuous, reflexive pronouns", 4 to "modals, prepositions"),
            "english11" to mapOf(1 to "countable and uncountable nouns", 2 to "present perfect, phrasal verbs", 3 to "conditional type 1, infinitive"),
            "english12" to mapOf(1 to "passive voice, tag questions", 2 to "relative clauses, conditional type 2", 3 to "passive modals, past perfect"),
            "riazi11" to mapOf(1 to "گزاره‌ها و ترکیب گزاره‌ها", 2 to "استدلال ریاضی", 3 to "توابع ثابت، چندضابطه‌ای و همانی", 4 to "توابع پلکانی و قدرمطلقی",
                5 to "اعمال روی توابع", 6 to "شاخص‌های آماری", 7 to "سری‌های زمانی")
        )
        val DEFAULT_CHAPTERS: Map<String, Map<Int, String>> = mapOf(
            "riazi10" to mapOf(1 to "معادلهٔ درجهٔ دوم", 2 to "تابع", 3 to "کار با داده‌های آماری", 4 to "نمایش داده‌ها"),
            "riazi12" to mapOf(1 to "آمار و احتمال", 2 to "الگوهای خطی", 3 to "الگوهای غیرخطی")
        )
        val DEFAULT_VOCAB: Map<Level, VocabLevel> = mapOf(
            Level.ZERO to VocabLevel(8, 8, 40, 15), Level.VERY_WEAK to VocabLevel(8, 8, 40, 15), Level.WEAK to VocabLevel(12, 10, 50, 18),
            Level.MEDIUM to VocabLevel(15, 12, 60, 20), Level.GOOD to VocabLevel(20, 15, 80, 22), Level.EXCELLENT to VocabLevel(20, 15, 80, 25))
        val DEFAULT_BREAKS: Map<String, BreakRow> = mapOf(
            "heavy_analytic" to BreakRow("heavy_analytic", 50, 10, 25, 2),
            "memory_conceptual" to BreakRow("memory_conceptual", 50, 10, 20, 3),
            "light_review_vocab" to BreakRow("light_review_vocab", 30, 10, 15, 4),
            "video" to BreakRow("video", 25, 15, 20, 2),
            "timed_test" to BreakRow("timed_test", 0, 15, 15, 1),
            "tired_day" to BreakRow("tired_day", 25, 10, 15, 3)
        )
        val DEFAULT_EXTRA: Map<String, ExtraDayType> = mapOf(
            "heavy_work_day" to ExtraDayType("heavy_work_day", "روز پرکار مدرسه", 20, 60, 90),
            "stuck_in_transit" to ExtraDayType("stuck_in_transit", "ماندن در راه یا برف", 15, 45, 60),
            "sick_day" to ExtraDayType("sick_day", "روز بیماری", 0, 20, 30),
            "summer_home_full" to ExtraDayType("summer_home_full", "تابستان بدون مدرسه", 360, 540, 600)
        )
        val DEFAULT_REASONS = listOf("کار مدرسه", "راه و ماشین", "خستگی", "بیماری", "مهمان یا خانواده", "دیر شروع شد", "سخت بود، کوچکش کن")
        val DEFAULT_CHECKLIST = listOf("زمان واقعی هر جلسه ثبت شد؟", "کدام بازه پایدارتر بود؟", "کدام درس به‌خاطر خستگی ناقص ماند؟",
            "هر جلسه خروجی دیدنی داشت؟", "چند خطا وارد هفتهٔ بعد شد؟", "وقت جبران و استراحت حفظ شد؟")
        val DEFAULT_RULES: Map<String, String> = mapOf(
            "floor_never_zero" to "هیچ روزی صفر نیست؛ کف روز پرکار ۲۰ دقیقه است و همین زنجیره را نگه می‌دارد.",
            "one_main_one_light" to "روز مدرسه یک جلسه‌ی اصلی و یک جلسه‌ی سبک کافی است؛ روز خانه ۲ تا ۳ جلسه‌ی سنگین و آزمونک.",
            "post_teaching_gate" to "بعد از تدریس اول غذا و چرت، بعد ۵ تا ۱۰ دقیقه شروع آرام: خط آخر جلسهٔ قبل و ۳ سؤال از حفظ.",
            "floating_slot" to "وقت جبرانِ جمعه از قبل پر نمی‌شود؛ اگر خالی ماند مرور خطا یا استراحت.",
            "two_priorities_per_week" to "هر هفته حداکثر دو درس تازهٔ پیشرو؛ بقیه نگهداری و مرور.",
            "offline_first" to "کارهای روز مدرسه آفلاین است؛ فیلم‌ها را پنجشنبه و جمعه دانلود کن.",
            "pocket_material" to "برای راه و انتظار ماشین کارت، دفتر خطا و خلاصهٔ دست‌نویس همراه داشته باش.",
            "no_sleep_cut" to "جبران هیچ‌وقت با کم‌کردن خواب نیست.",
            "compare_to_last_week" to "پیشرفتت را فقط با هفتهٔ قبل خودت مقایسه کن.",
            "safety_night" to "پیش از خواب در مدرسه تهویهٔ بخاری و شیر گاز را چک کن.",
            "evening_family_call" to "وقت شام یک تماس کوتاه با خانواده بگیر.",
            "motivation_farhangian" to "هر روز کلاس، تمرین معلمی آینده است؛ این تجربه در فرهنگیان به کارت می‌آید.",
            "no_phone_break" to "فضای مجازی استراحت نیست؛ آب، راه‌رفتن و کشش.",
            "screen_rules" to "هر ۲۰ دقیقه ۲۰ ثانیه به ۶ متر دورتر نگاه کن؛ یک ساعت پیش از خواب بی‌صفحه.",
            "video_segmenting" to "فیلم بلند را قطعهٔ ۲۰ تا ۳۰ دقیقه‌ای ببین و آخر هر قطعه ۳ نکته از حفظ بنویس.",
            "arabic_two_day_cycle" to "هر درس عربی دو روزه: روز اول متن، لغت و ترجمه؛ روز دوم قواعد و تست.",
            "nightly_routine" to "روتین شب: یک درک مطلب عربی، ۵ تست ریاضی مختلط، آرایه یا دستور فارسی.",
            "no_two_heavy_adjacent" to "دو درس سنگین پشت سر هم نیایند؛ بینشان یک درس حفظی.",
            "after_lunch_light" to "بعد از ناهار درس ساده‌تر یا مرورشده.",
            "swap_not_drop" to "در خستگی جلسه‌ی سنگین با سبک جابه‌جا می‌شود، حذف نمی‌شود.",
            "ten_minute_start" to "بی‌حوصلگی؟ یک کار ۱۰ دقیقه‌ای با خروجی روشن، بعد تصمیم بگیر.",
            "keep_hard_weekly" to "هر هفته ریاضی و قواعد در روزهای پرانرژی سر جایشان می‌مانند."
        )

        private fun JsonObject.s(k: String) = (this[k] as? JsonPrimitive)?.contentOrNull
        private fun JsonElement?.intish(): Int? = when (this) {
            is JsonPrimitive -> this.intOrNull ?: this.doubleOrNull?.toInt() ?: this.contentOrNull?.toIntOrNull()
            is JsonArray -> this.mapNotNull { (it as? JsonPrimitive)?.intOrNull }.takeIf { it.isNotEmpty() }?.let { (it.first() + it.last()) / 2 }
            else -> null
        }
        private fun intMap(o: JsonObject?): Map<String, Int>? = o?.entries?.mapNotNull { (k, v) -> v.intish()?.let { k to it } }?.toMap(LinkedHashMap())?.takeIf { it.isNotEmpty() }
        private fun numMap(o: JsonObject?): Map<Int, String>? = o?.entries?.mapNotNull { (k, v) ->
            val n = k.toIntOrNull() ?: return@mapNotNull null; val t = (v as? JsonPrimitive)?.contentOrNull ?: return@mapNotNull null
            n to Tone.clean(t.replace("/", "، "))
        }?.toMap()?.takeIf { it.isNotEmpty() }

        /** Overlay strategy_v5.json on the defaults (tolerant: any missing/odd part keeps its default). */
        fun parse(text: String?): StrategyV5 {
            if (text.isNullOrBlank()) return StrategyV5()
            val o = runCatching { Json.parseToJsonElement(text) as? JsonObject }.getOrNull() ?: return StrategyV5()
            var r = StrategyV5(loaded = true)
            runCatching {
                val sp = o["subject_splits"] as? JsonObject
                if (sp != null) {
                    val m = DEFAULT_SPLITS.toMutableMap()
                    (sp["arabic"] as? JsonObject)?.let { a -> intMap(a["default"] as? JsonObject)?.let { m["arabic"] = it }; intMap(a["very_weak_first_8_weeks"] as? JsonObject)?.let { m["arabic_vw"] = it.filterValues { v -> v > 0 } } }
                    intMap((sp["english_nahaei"] as? JsonObject)?.get("default") as? JsonObject)?.let { m["english"] = it }
                    intMap((sp["farsi_nahaei"] as? JsonObject)?.get("default") as? JsonObject)?.let { m["farsi"] = it }
                    intMap((sp["fonoon"] as? JsonObject)?.get("default") as? JsonObject)?.let { m["fonoon"] = it }
                    intMap((sp["math"] as? JsonObject)?.get("default") as? JsonObject)?.let { m["math"] = it }
                    r = r.copy(splits = m)
                }
            }
            runCatching {
                val tm = o["topic_maps"] as? JsonObject
                if (tm != null) {
                    val topics = DEFAULT_TOPICS.toMutableMap(); val chs = DEFAULT_CHAPTERS.toMutableMap()
                    for ((bid, v) in tm) { val x = v as? JsonObject ?: continue
                        numMap(x["lessons"] as? JsonObject)?.let { topics[bid] = it }
                        numMap(x["chapters"] as? JsonObject)?.let { chs[bid] = it } }
                    r = r.copy(topics = topics, chapters = chs)
                }
            }
            runCatching {
                val lv = (o["vocab_daily"] as? JsonObject)?.get("levels") as? JsonObject
                if (lv != null) {
                    fun vl(k: String) = (lv[k] as? JsonObject)?.let { x -> VocabLevel(x["en_new"].intish() ?: 8, x["ar_new"].intish() ?: 8, x["review_cap"].intish() ?: 40, x["min"].intish() ?: 15) }
                    val m = DEFAULT_VOCAB.toMutableMap()
                    vl("very_weak")?.let { m[Level.ZERO] = it; m[Level.VERY_WEAK] = it }
                    vl("weak")?.let { m[Level.WEAK] = it }; vl("medium")?.let { m[Level.MEDIUM] = it }
                    vl("strong")?.let { m[Level.GOOD] = it; m[Level.EXCELLENT] = it }
                    r = r.copy(vocab = m)
                }
            }
            runCatching {
                val bb = o["blocks_and_breaks"] as? JsonObject
                val tab = bb?.get("table") as? JsonArray
                if (tab != null) {
                    val m = DEFAULT_BREAKS.toMutableMap()
                    for (e in tab) { val x = e as? JsonObject ?: continue; val a = x.s("activity") ?: continue
                        val d = m[a] ?: continue
                        m[a] = d.copy(workMin = x["work_min"].intish() ?: x["segment_min"].intish() ?: d.workMin,
                            shortBreak = maxOf(10, x["short_break"].intish() ?: x["break_before_analysis"].intish() ?: d.shortBreak),
                            longBreak = x["long_break"].intish() ?: d.longBreak, longAfterBlocks = x["long_after_blocks"].intish() ?: d.longAfterBlocks)
                        if (a == "video") r = r.copy(videoSegment = x["segment_min"].intish() ?: 25,
                            videoOffScreenAfter60 = x["off_screen_after_60"].intish() ?: 10, videoOffScreenAfter120 = x["off_screen_after_120"].intish() ?: 15)
                    }
                    r = r.copy(breaks = m)
                }
            }
            runCatching {
                val sw = o["soldier_and_working"] as? JsonObject
                val rules = (sw?.get("rules") as? JsonArray).orEmpty() + ((o["day_ordering"] as? JsonObject)?.get("rules") as? JsonArray).orEmpty() +
                    ((o["blocks_and_breaks"] as? JsonObject)?.get("rules") as? JsonArray).orEmpty() + ((o["low_capacity_days"] as? JsonObject)?.get("rules") as? JsonArray).orEmpty()
                val m = DEFAULT_RULES.toMutableMap()
                for (e in rules) { val x = e as? JsonObject ?: continue; val id = x.s("id") ?: continue; val fa = x.s("fa") ?: continue
                    if (id !in m) m[id] = Fa.digits(Tone.unparen(fa).replace("«", "").replace("»", "")) }
                r = r.copy(rules = m)
                val ex = ((sw?.get("day_types") as? JsonObject)?.get("extra_types") as? JsonObject)
                if (ex != null) {
                    val mm = DEFAULT_EXTRA.toMutableMap()
                    for ((id, v) in ex) { val x = v as? JsonObject ?: continue; val d = mm[id] ?: continue
                        val sm = x["study_min"] as? JsonObject; val sh = x["study_h"] as? JsonObject
                        mm[id] = if (sm != null) d.copy(floor = sm["floor"].intish() ?: d.floor, target = sm["target"].intish() ?: d.target, ceiling = sm["ceiling"].intish() ?: d.ceiling)
                        else if (sh != null) d.copy(floor = (sh["floor"].intish() ?: 6) * 60, target = (sh["target"].intish() ?: 9) * 60, ceiling = (sh["ceiling"].intish() ?: 10) * 60) else d }
                    r = r.copy(extraDayTypes = mm)
                }
                val summer = ((sw?.get("day_types") as? JsonObject)?.get("summer_setting") as? JsonObject)
                summer?.s("default")?.let { r = r.copy(summerMode = it) }
                summer?.s("applies")?.split("..")?.takeIf { it.size == 2 }?.let { r = r.copy(summerFrom = it[0].replace('-', '/'), summerTo = it[1].replace('-', '/')) }
            }
            runCatching {
                val rep = o["reports"] as? JsonObject
                val opts = (rep?.get("daily_fields") as? JsonArray)?.mapNotNull { it as? JsonObject }?.firstOrNull { it.s("key") == "reason_if_not" }?.get("options") as? JsonArray
                opts?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }?.takeIf { it.isNotEmpty() }?.let { r = r.copy(reasons = it) }
                (rep?.get("weekly_checklist_fa") as? JsonArray)?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }?.takeIf { it.isNotEmpty() }?.let { r = r.copy(weeklyChecklist = it) }
            }
            return r
        }

        private fun JsonArray?.orEmpty(): List<JsonElement> = this ?: emptyList()
    }
}
