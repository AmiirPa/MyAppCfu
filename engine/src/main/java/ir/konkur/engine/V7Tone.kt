package ir.konkur.engine

import kotlinx.serialization.Serializable

/**
 * v7 message tone after «نخواندم» or opening a blocked app.
 *  آرام (default): kind lines only.
 *  جدی: plain facts with numbers, no sting.
 *  تند (opt-in): blunt reality checks with real numbers that sting but never insult, humiliate, name-call, threaten
 *  or touch self-harm. His own «چرا» and «برای کی» are shown back with the skipped minutes.
 * Escalation: level 1..4 by consecutive «نخواندم» today; any «خواندم» resets to 0. Two days in a row of mostly
 * «نخواندم» → the next message is one calm check-in instead of a harsher line. Never the same line twice in a row,
 * and nothing repeats until the level's pool is used up (via [MessagePicker]).
 */
enum class ToneMode(val fa: String) { CALM("آرام"), SERIOUS("جدی"), HARSH("تند") }

@Serializable
data class ToneState(
    val day: Long = 0,
    val missStreakToday: Int = 0,
    val skippedMinToday: Int = 0,
    /** epochDay → (missed, done) */
    val dayCounts: Map<Long, List<Int>> = emptyMap(),
    val lastCheckInDay: Long = -1,
    val history: PickHistory = PickHistory()
)

data class ToneFacts(
    val today: Long,
    val konkurDay: Long,
    val skippedWeekMin: Int,
    val blockMinutes: Int,
    val subject: String,
    val why: String = "",
    val who: String = ""
)

data class ToneMessage(val text: String, val level: Int, val checkIn: Boolean, val id: String)

object ToneEngine {
    /** words / themes a تند line may never contain (checked by tests on every line and every filled message) */
    val FORBIDDEN = listOf("احمق", "خنگ", "بی‌عرضه", "بی‌ارزش", "تنبل", "بدبخت", "بیچاره", "عوضی", "لیاقت", "آشغال", "مرگ", "بمیر", "خودکشی",
        "خودت رو بکش", "به درد نمی‌خوری", "هیچی نمی‌شی", "شکست‌خورده", "حقته", "خجالت بکش", "مسخره")

    /** level|structure|text — {d} days to Konkur, {m} skipped today, {w} skipped this week, {b} block minutes, {s} subject */
    private const val HARSH_RAW = """
1|fact|{m} دقیقه از امروز رفت. این ساعت دیگه برنمی‌گرده.
1|fact|{b} دقیقه {s} الان خالی موند. فردا خودش جا نمی‌شه.
1|days|{d} روز تا کنکور مونده، نه بیشتر.
1|q|همین الان {b} دقیقه‌ی {s} رو دادی به هیچی. ارزششو داشت؟
1|mirror|امروز داری به خودت دروغ می‌گی که بعداً جبران می‌کنی.
1|plain|نخوندی. اسمشو بذار نخوندم، نه «حالم خوب نبود».
1|count|ساعت شمار کنکور برای هیچ‌کس صبر نمی‌کنه، برای تو هم نه.
1|fact|{s} امروز صفر شد. صفر رو کسی جای تو پر نمی‌کنه.
1|cmp|یه نفر دیگه همین الان داره {s} می‌خونه، برای همون صندلی.
1|plain|این جلسه رفت. جلسه‌ی بعدی رو دیگه نده.
1|days|{d} روز یعنی {d} بار فرصت. یکیش همین الان سوخت.
1|q|فکر کردی امروز رو بعداً پس می‌گیری؟ نمی‌گیری.
1|fact|{b} دقیقه کم نیست؛ یه درس کامل جا می‌شد.
1|mirror|خودت این برنامه رو خواستی. الان خودت داری کنارش می‌ذاری.
1|plain|بهونه رو بذار کنار. فقط بگو کی جبران می‌کنی.
2|fact|دومین «نخوندم» امروز. {m} دقیقه پرید.
2|days|{d} روز مونده و امروز داره بی‌حساب می‌گذره.
2|q|اگه هر روز مثل امروز باشه، کنکور با کدوم درس می‌ری سر جلسه؟
2|mirror|داری همون کاری رو می‌کنی که سال‌های قبل کردی.
2|cmp|صندلی دانشگاه رو به کسی می‌دن که امروز خوند، نه به کسی که می‌خواست بخونه.
2|count|این هفته {w} دقیقه نخوندی. این عدد خودش حرف می‌زنه.
2|fact|{m} دقیقه امروز یعنی چند ده تست که هیچ‌وقت زده نمی‌شه.
2|plain|دوباره نه. این بار جدی بگیر.
2|q|این گوشی امروز چی بهت داد که {m} دقیقه‌ات رو گرفت؟
2|mirror|قول دیروزت یادته؟ امروز هم داره همون‌جوری می‌ره.
2|days|کنکور {d} روز دیگه‌ست. تقویم رو نمی‌شه عقب کشید.
2|plain|حسرتِ شب از همین الان شروع می‌شه. هنوز می‌شه جلوشو گرفت.
2|fact|{s} عقب افتاد. هرچی بیشتر بمونه، سنگین‌تر می‌شه.
2|cmp|معدلت با همین روزها ساخته می‌شه، نه با برنامه‌ی روی کاغذ.
2|q|اگه الان کسی برنامه‌ی امروزتو ببینه، چی می‌بینه؟
3|fact|سومین بار امروز. {m} دقیقه، یعنی تقریباً کل یه جلسه‌ی دیگه.
3|mirror|امروز رو خودت داری خراب می‌کنی، نه کس دیگه.
3|days|{d} روز. با این سرعت، همه‌ی درس‌ها نمی‌رسن به یه دور.
3|plain|بس کن. گوشی رو بذار اون‌ور و همین الان یه صفحه بخون.
3|count|{w} دقیقه این هفته. این وقتِ یه آدم دیگه نیست، وقت خودته.
3|q|وقتی جواب کنکور بیاد، می‌خوای به امروز چی بگی؟
3|cmp|اونی که قبول می‌شه از تو باهوش‌تر نیست؛ فقط امروز نشست.
3|fact|سه جلسه امروز خالی موند. فردا باید جای چهار جلسه کار کنی.
3|mirror|هر بار که می‌گی «بعداً»، این «بعداً» کوتاه‌تر می‌شه.
3|plain|دیگه وقت فکر کردن نیست. فقط شروع کن.
3|days|هر روزی که اینجوری بره، از {d} روز کم می‌شه و برنمی‌گرده.
3|q|این همون آینده‌ایه که برای خودت می‌خواستی؟
3|fact|{m} دقیقه امروز. اگه هر روز همین باشه، تا کنکور خیلی بیشتر می‌شه.
3|plain|حرف نزن، عمل کن. یه تیتر، یه صفحه، همین الان.
3|mirror|نمی‌شه هم قبول شد هم امروز رو ول کرد. یکیشو انتخاب کن.
4|fact|چهارمین «نخوندم». امروز تقریباً از دست رفته؛ آخرشو نجات بده.
4|plain|کافیه. الان فقط ۱۰ دقیقه. همین.
4|days|{d} روز تا کنکور و امروز هنوز صفره. صفر رو با ۱۰ دقیقه بشکن.
4|mirror|امروز به خودت بدهکار شدی. یه بخششو همین الان پس بده.
4|q|می‌خوای شب با «هیچی نخوندم» بخوابی؟
4|count|این هفته {w} دقیقه رفت. دیگه اجازه نده بیشتر شه.
4|cmp|فردا صبح از امروز پشیمون می‌شی. هنوز وقت داری که نشی.
4|plain|گوشی رو خاموش کن. کتاب رو باز کن. همین دو تا کار.
4|fact|{m} دقیقه امروز سوخت. ده دقیقه‌ی بعدی مال خودته.
4|mirror|تو از این بهتری و خودت هم می‌دونی. همینو نشون بده.
4|days|کنکور منتظر حال خوب تو نمی‌مونه. {d} روز، بدون تعارف.
4|q|اگه الان شروع نکنی، کی؟ فردا هم همینو می‌گی.
4|plain|آخرین جلسه‌ی امروز رو دیگه نده. فقط همین یکی.
4|fact|هنوز می‌شه امروز رو با یه جلسه‌ی کامل تموم کرد. شروع کن.
4|mirror|امروز رو بدون جنگیدن تحویل نده.
"""

    /** lines that show his own words back: {why} his reason, {who} the person, {m} skipped minutes */
    private const val OWN_RAW = """
1|own|خودت نوشتی: «{why}». {m} دقیقه امروز رفت.
2|own|«{why}» — این جمله‌ی خودته. با {m} دقیقه‌ی سوخته جور درنمیاد.
2|ownp|{who} منتظر خبر قبولیته. امروز {m} دقیقه ازش کم شد.
3|own|یادت بیاد چرا شروع کردی: «{why}». هنوز {d} روز داری.
3|ownp|برای {who} هم همین‌قدر راحت از درس می‌گذری؟
4|ownp|به {who} فکر کن و فقط ۱۰ دقیقه بخون.
4|own|«{why}». همینو بخون و برگرد سر درس.
"""

    private const val SERIOUS_RAW = """
1|fact|این جلسه ثبت شد: نخوندم. {b} دقیقه {s} می‌ره برای بعد.
1|fact|امروز تا الان {m} دقیقه عقب افتاد. جلسه‌ی بعد رو از دست نده.
1|days|{d} روز تا کنکور. جلسه‌ی بعدی مهمه.
2|fact|دومین جلسه‌ی امروز خالی موند. {m} دقیقه.
2|plain|برنامه رو کوچیک‌تر کن، ولی تعطیل نکن. یه جلسه‌ی کوتاه بذار.
2|fact|این هفته {w} دقیقه عقب‌افتادگی داری. برنامه دوباره چیده می‌شه.
3|plain|امروز سنگین بود. یه جلسه‌ی ۲۰ دقیقه‌ای الان کافیه.
3|fact|{m} دقیقه امروز. با یه جلسه‌ی دیگه، نصفش جبران می‌شه.
3|days|{d} روز مونده. هر جلسه‌ی کوچیک هم حساب می‌شه.
4|plain|امروز رو با یه کار کوچیک ببند: ۱۰ دقیقه مرور.
4|fact|چهار جلسه امروز خالی موند. فردا از اولین جلسه شروع کن.
4|plain|یه تیتر از امروز رو از حفظ بنویس. همین.
"""

    private const val CALM_RAW = """
1|c|اشکالی نداره. جلسه‌ی بعد رو با هم شروع می‌کنیم.
1|c|ثبت شد. یه نفس عمیق، بعد جلسه‌ی بعدی.
2|c|امروز سخت بود. یه جلسه‌ی کوتاه هم یه قدمه.
2|c|برنامه دوباره چیده می‌شه. فقط جلسه‌ی بعد رو نگه دار.
3|c|ده دقیقه هم کافیه. همون ده دقیقه رو شروع کن.
3|c|هنوز امروز تموم نشده. یه صفحه هم حسابه.
4|c|امروز رو ول کن، فردا تازه شروع کن. خوب بخواب.
4|c|فردا اولین جلسه رو نگه دار؛ همین برای شروع دوباره کافیه.
"""

    /** two days of mostly «نخواندم» → one calm check-in */
    private const val CHECKIN_RAW = """
0|ci|دو روزه درس نشده. حالت خوبه؟ اگه خسته‌ای، برنامه رو سبک‌تر کنیم.
0|ci|این دو روز سخت گذشت. چیزی اذیتت می‌کنه؟ می‌شه برنامه رو کوتاه‌تر چید.
0|ci|دو روزه کم خوندی. فردا رو با یه برنامه‌ی سبک شروع کنیم؟
0|ci|یه وقفه افتاده؛ اشکال نداره. از فردا با جلسه‌های کوتاه‌تر برگردیم؟
"""

    private fun parse(raw: String, prefix: String): List<Msg> = raw.lines().map { it.trim() }.filter { it.count { c -> c == '|' } >= 2 }
        .mapIndexed { i, l -> val (lv, st, tx) = l.split('|', limit = 3); Msg("$prefix${lv}_$i", lv.toInt(), st, tx.trim()) }

    val harsh: List<Msg> by lazy { parse(HARSH_RAW, "h") }
    val own: List<Msg> by lazy { parse(OWN_RAW, "o") }
    val serious: List<Msg> by lazy { parse(SERIOUS_RAW, "s") }
    val calm: List<Msg> by lazy { parse(CALM_RAW, "c") }
    val checkIns: List<Msg> by lazy { parse(CHECKIN_RAW, "ci") }

    fun level(missStreak: Int): Int = missStreak.coerceIn(1, 4)

    /** a day is «mostly missed» when at least 2 blocks were missed and more than done */
    fun mostlyMissed(counts: List<Int>?): Boolean = counts != null && counts.size >= 2 && counts[0] >= 2 && counts[0] > counts[1]

    private fun roll(s: ToneState, today: Long): ToneState =
        if (s.day == today) s else s.copy(day = today, missStreakToday = 0, skippedMinToday = 0,
            dayCounts = s.dayCounts.filterKeys { it >= today - 14 })

    fun onDone(s0: ToneState, today: Long): ToneState {
        val s = roll(s0, today)
        val c = s.dayCounts[today] ?: listOf(0, 0)
        return s.copy(missStreakToday = 0, dayCounts = s.dayCounts + (today to listOf(c[0], c[1] + 1)))
    }

    fun fill(t: String, f: ToneFacts, s: ToneState): String = Fa.text(t
        .replace("{d}", Fa.digits((f.konkurDay - f.today).coerceAtLeast(0)))
        .replace("{m}", Fa.digits(s.skippedMinToday)).replace("{w}", Fa.digits(f.skippedWeekMin))
        .replace("{b}", Fa.digits(f.blockMinutes)).replace("{s}", f.subject)
        .replace("{why}", f.why.trim().take(80)).replace("{who}", f.who.trim().take(30)))

    /**
     * «نخواندم» (or a blocked-app attempt with [countAsMiss] = false): updates the state and returns the message.
     */
    fun onMissed(s0: ToneState, tone: ToneMode, f: ToneFacts, seed: Long = System.nanoTime(), countAsMiss: Boolean = true): Pair<ToneState, ToneMessage> {
        var s = roll(s0, f.today)
        if (countAsMiss) {
            val c = s.dayCounts[f.today] ?: listOf(0, 0)
            s = s.copy(missStreakToday = s.missStreakToday + 1, skippedMinToday = s.skippedMinToday + f.blockMinutes,
                dayCounts = s.dayCounts + (f.today to listOf(c[0] + 1, c[1])))
        }
        val lvl = level(s.missStreakToday.coerceAtLeast(1))
        val picker = MessagePicker(s.history)
        // two days in a row of mostly «نخواندم» (yesterday + today) → one calm check-in per day, whatever the tone
        val twoBad = mostlyMissed(s.dayCounts[f.today - 1]) && mostlyMissed(s.dayCounts[f.today])
        if (tone != ToneMode.CALM && twoBad && s.lastCheckInDay != f.today) {
            val m = picker.pick("checkin", checkIns, seed)!!
            return s.copy(history = picker.history, lastCheckInDay = f.today) to ToneMessage(fill(m.text, f, s), 0, true, m.id)
        }
        val pool: List<Msg> = when (tone) {
            ToneMode.CALM -> calm.filter { it.level == lvl }
            ToneMode.SERIOUS -> serious.filter { it.level == lvl }
            ToneMode.HARSH -> {
                val base = harsh.filter { it.level == lvl }
                val mine = own.filter { it.level <= lvl && (if (it.structure == "ownp") f.who.isNotBlank() else f.why.isNotBlank()) }
                    .let { o -> if (s.skippedMinToday <= 0) o.filter { !it.text.contains("{m}") } else o }
                base + mine
            }
        }.let { p -> if (f.konkurDay <= f.today) p.filter { !it.text.contains("{d}") } else p }
        // own words: the strongest lever — every second harsh message uses them when written
        val key = "tone_${tone.name}_$lvl"
        val ownFirst = tone == ToneMode.HARSH && f.why.isNotBlank() && s.history.lastStructure[key]?.startsWith("own") != true &&
            Math.floorMod(seed, 2L) == 0L
        // no line twice in a row, across levels and pools too
        val lastAny = s.history.lastOpening["__last_id"]
        val pool2 = pool.filter { it.id != lastAny }.ifEmpty { pool }
        val pickFrom = if (ownFirst) pool2.filter { it.structure.startsWith("own") }.ifEmpty { pool2 } else pool2
        val chosen = picker.pick(key, pickFrom, seed) ?: Msg("x", lvl, "x", "ثبت شد")
        val h = picker.history.copy(lastOpening = picker.history.lastOpening + ("__last_id" to chosen.id))
        return s.copy(history = h) to ToneMessage(fill(chosen.text, f, s), lvl, false, chosen.id)
    }
}
