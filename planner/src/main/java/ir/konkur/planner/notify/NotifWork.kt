package ir.konkur.planner.notify

import ir.konkur.engine.Fa
import ir.konkur.engine.Portion
import ir.konkur.engine.TaskKind

/**
 * v10 (the user 2026-12-05, device shot 1000009931: «دقیقه ۰ تا ۱۵ — ۳۰ دقیقه تا ۱۶:۳۰» — what does it mean?):
 * every notification must be readable without opening the app. Pure (no Android), unit-tested:
 *  - the session is always a clock range «جلسه ۱۶:۰۰ تا ۱۶:۳۰», never «۳۰ دقیقه تا ۱۶:۳۰»;
 *  - a video range says it is the video's minutes: «فیلم: دقیقه‌ی ۰ تا ۱۵»;
 *  - no abbreviations («ص ۱۲» → «صفحه‌ی ۱۲», «+۱» → «و ۱ درس دیگر», «پایه:» → «پیش‌نیاز:»);
 *  - every number has the word of what it counts (صفحه، تست، سؤال، دقیقه‌ی فیلم).
 */
object NotifWork {
    private const val D = "[0-9۰-۹]"
    private val ISO = Regex("[\u2066\u2067\u2068\u2069]")

    /** «جلسه ۱۶:۰۰ تا ۱۶:۳۰» */
    fun session(startClock: String, endClock: String) = "جلسه $startClock تا $endClock"

    /** «فیلم: دقیقه‌ی ۰ تا ۱۵» — the minutes of the video itself, not the clock */
    fun video(from: Int, to: Int?) = if (to == null || to == from) "فیلم: دقیقه‌ی ${Fa.digits(from)}" else "فیلم: دقیقه‌ی ${Fa.digits(from)} تا ${Fa.digits(to)}"

    /** minute of day of a clock string («۱۷:۱۵», with or without bidi isolates); null if it is not a clock */
    fun minuteOf(clock: String): Int? {
        val t = Fa.latinDigits(clock.replace(ISO, "")).trim()
        val m = Regex("^(\\d{1,2}):(\\d{2})$").find(t) ?: return null
        return m.groupValues[1].toInt() * 60 + m.groupValues[2].toInt()
    }
    /** the start clock of a block that ends at [endClock] after [minutes] (same isolate style as the end clock) */
    fun startOf(endClock: String, minutes: String): String? {
        val e = minuteOf(endClock) ?: return null
        val m = Fa.latinDigits(minutes).trim().toIntOrNull() ?: return null
        val s = Fa.clock(e - m)
        return if (endClock.contains('\u2066') || endClock.contains('\u2068')) "\u2068$s\u2069" else s
    }

    private val PAGE_ABBR = Regex("(^|[\\s،·:])ص\\.?\\s*($D+)(?:\\s*(?:تا|–|-)\\s*($D+))?")
    private val PAGE_BARE = Regex("(^|[\\s،·:])صفحه(?:ٔ|ی)?\\s+($D)")
    private val PAGES_PLURAL = Regex("(^|[\\s،·:])صفحات\\s+($D)")
    private val PLUS_N = Regex("(?:\\s*[·،]\\s*|\\s+)\\+($D+)(?=\\s|$)")
    private val VIDEO_TAIL = Regex("^(?:—\\s*)?دقیقه(?:‌ی|ی|ٔ)?\\s+($D+)(?:\\s*تا\\s*($D+))?$")

    /** plain full words for one notification line (idempotent) */
    fun words(s: String): String {
        if (s.isBlank()) return s
        var t = s
        t = PAGE_ABBR.replace(t) { m -> m.groupValues[1] + "صفحه‌ی " + m.groupValues[2] + (m.groupValues[3].takeIf { it.isNotEmpty() && it != m.groupValues[2] }?.let { " تا $it" } ?: "") }
        t = PAGE_BARE.replace(t) { m -> m.groupValues[1] + "صفحه‌ی " + m.groupValues[2] }
        t = PAGES_PLURAL.replace(t) { m -> m.groupValues[1] + "صفحه‌ی " + m.groupValues[2] }
        t = PLUS_N.replace(t) { m -> " و ${m.groupValues[1]} درس دیگر" }
        t = t.replace(Regex("(^|\\s)پایه:\\s*"), "$1پیش‌نیاز: ")
        // a video range on its own («دقیقه ۰ تا ۱۵», «— دقیقه ۰ تا ۵۰») says it is the video's minutes
        VIDEO_TAIL.find(t.trim())?.let { m -> return "فیلم: دقیقه‌ی ${m.groupValues[1]}" + (m.groupValues[2].takeIf { it.isNotEmpty() }?.let { " تا $it" } ?: "") }
        t = t.replace(Regex("(^|[\\s·،—])دقیقه\\s+($D+\\s*تا\\s*$D+)")) { m -> m.groupValues[1] + "دقیقه‌ی " + m.groupValues[2] }
        t = t.replace("…", "").replace("...", "")
        return t.replace(Regex("\\s+"), " ").trim()
    }

    private fun rng(a: Int, b: Int?) = if (b == null || b == a) Fa.digits(a) else "${Fa.digits(a)} تا ${Fa.digits(b)}"

    /** what to do with one portion, in full words: pages / video minutes / tests with their source; null = nothing countable */
    fun part(p: Portion): String? {
        val a = p.pages.minOrNull() ?: p.pageFrom
        val z = p.pages.maxOrNull() ?: p.pageTo
        return when {
            p.kind == TaskKind.VIDEO && p.videoFrom != null -> video(p.videoFrom!!, p.videoTo)
            p.kind == TaskKind.PREREQ && p.videoFrom != null -> video(p.videoFrom!!, p.videoTo)
            p.kind == TaskKind.ANALYSIS -> if (p.tests != null) "تحلیل ${Fa.digits(p.tests!!)} تست غلط و نوشتن در دفتر خطا" else "تحلیل تست‌های غلط و نوشتن در دفتر خطا"
            p.kind.isTest && p.tests != null -> {
                val src = when (p.kind) {
                    TaskKind.TEST_KONKUR -> "از تست‌های کنکور"
                    TaskKind.MOCK_EXAM, TaskKind.INSTITUTE_EXAM -> "آزمون جامع"
                    TaskKind.MINI_TEST -> "آزمونک"
                    else -> if (p.source?.contains("پایان درس") == true || p.source?.contains("کتاب درسی") == true) "از سؤالات پایان درس کتاب درسی" else "از کتاب تست"
                }
                val q = TaskCard.questions(p.qFrom, p.qTo)?.let { "، $it" } ?: ""
                "${Fa.digits(p.tests!!)} تست $src$q"
            }
            a != null -> "صفحه‌ی ${rng(a, z)}"
            p.kind.isReview -> "مرور فعال: اول ۳ نکته از حفظ، بعد چک کن"
            else -> null
        }
    }

    /** the countable parts of a block (main study first), distinct, at most [max] */
    fun parts(ps: List<Portion>, max: Int = 3): List<String> =
        ps.sortedBy { if (it.kind.isMainStudy) 0 else if (it.kind.isTest) 1 else 2 }.mapNotNull { part(it) }.distinct().take(max)

    private fun nums(s: String) = Regex("\\d+").findAll(Fa.latinDigits(s)).map { it.value }.toList()
    private val UNITS = listOf("صفحه", "تست", "دقیقه", "سؤال")

    /** [parts] that do not repeat a fact already in [shown]: same unit word and the same numbers in a row */
    fun newParts(parts: List<String>, shown: String): List<String> {
        val have = words(shown); val hn = nums(have)
        return parts.filter { p ->
            val pn = nums(p)
            val unit = UNITS.firstOrNull { p.contains(it) }
            val dup = pn.isNotEmpty() && unit != null && have.contains(unit) && (0..hn.size - pn.size).any { k -> hn.subList(k, k + pn.size) == pn }
            !dup && !have.contains(p)
        }
    }

    /* ---------------- v10 (the user's format, shot 1796475829357): «هم‌اکنون: … · ۱۶:۰۰ تا ۱۶:۳۰» / «بعدی: … · از ۱۶:۵۵» ---------------- */

    private val GRADE = mapOf("۷" to "هفتم", "۸" to "هشتم", "۹" to "نهم", "۱۰" to "دهم", "۱۱" to "یازدهم", "۱۲" to "دوازدهم")

    /** the book of a portion in plain words («عربی یازدهم», «ریاضی هفتم»), like the engine's V7Titles.bookName */
    fun book(p: Portion): String {
        val raw = Fa.text(p.title).replace(Regex("\\s*[(（]\\s*([۰-۹0-9]{1,2})\\s*[)）]")) { " " + Fa.digits(it.groupValues[1]) }
            .replace(Regex("\\s*[(\\[][^)\\]]*[)\\]]"), "")
        // MyAppCfu: an analysis / timed-test portion titled «تحلیل — …» named its book «تحلیل» («تحلیل ۵ تست غلط تحلیل»)
        var first = raw.split(" — ", " · ", ":").map { it.trim() }.firstOrNull { it.isNotBlank() && it != "پیش‌نیاز" && !it.startsWith("تحلیل") && !it.startsWith("تست زمان") } ?: raw
        first = first.removePrefix("پیش‌نیاز").trim().removePrefix("فیلم آموزشی").removePrefix("فیلم پایهٔ").removePrefix("فیلم").removePrefix("خواندن").trim()
        first = first.replace(Regex("\\s*درس\\s*[۰-۹0-9]+.*$"), "").trim()
        val g = p.bookId?.let { Regex("(10|11|12)$").find(it)?.value }
        if (g != null) first = first.replace(Regex(" [۱۲۳]$"), " ${Fa.digits(g.toInt())}")
        first = first.replace(Regex(" ([۰-۹]{1,2})$")) { m -> GRADE[m.groupValues[1]]?.let { " $it" } ?: m.value }
        return first.replace(Regex("\\s+"), " ").trim()
    }

    /** « درس ۱: کسب و کار و کارآفرینی» — the lesson with its real title ([ir.konkur.planner.data.LessonName]) */
    private fun lesson(p: Portion) = ir.konkur.planner.data.LessonName.label(p)
    private fun pre(p: Portion) = p.itemId.startsWith("pre:") || p.kind == TaskKind.PREREQ || Fa.text(p.title).trim().startsWith("پیش‌نیاز")
    private fun pagesOf(p: Portion): String? {
        val a = p.pages.minOrNull() ?: p.pageFrom ?: return null
        val z = p.pages.maxOrNull() ?: p.pageTo ?: a
        return if (a == z) "صفحه‌ی ${Fa.digits(a)}" else "از صفحه‌ی ${Fa.digits(a)} تا ${Fa.digits(z)}"
    }
    private fun videoOf(p: Portion): String? = p.videoFrom?.let { a -> val z = p.videoTo ?: a; if (a == z) "دقیقه‌ی ${Fa.digits(a)}" else "از دقیقه‌ی ${Fa.digits(a)} تا ${Fa.digits(z)}" }
    private fun testSource(p: Portion) = when (p.kind) {
        TaskKind.TEST_KONKUR -> "از تست‌های کنکور"
        TaskKind.MINI_TEST -> "آزمونک"
        else -> if (p.source?.contains("پایان درس") == true || p.source?.contains("کتاب درسی") == true) "از سؤالات پایان درس" else "از کتاب تست"
    }

    /** one portion as the user wants it read: what + book + lesson + amount, plain words, no separators inside */
    fun phrase(p: Portion): String {
        val b = book(p); val l = lesson(p); val pr = pre(p)
        val name = (b + l).trim()
        val t = when {
            p.videoFrom != null && (p.kind == TaskKind.VIDEO || p.kind == TaskKind.PREREQ) -> "فیلم ${if (pr) "پیش‌نیاز " else ""}$name ${videoOf(p)}"
            p.kind == TaskKind.VIDEO -> "فیلم ${if (pr) "پیش‌نیاز " else ""}$name"
            p.kind == TaskKind.PREREQ -> "تمرین پیش‌نیاز $name"
            p.kind == TaskKind.READ_TEXTBOOK -> "${if (pr) "پیش‌نیاز " else ""}$name ${pagesOf(p) ?: ""}"
            p.kind == TaskKind.READ_HELPER -> "درسنامه‌ی $name ${pagesOf(p) ?: ""}"
            p.kind == TaskKind.SKIM -> "تورق سریع $name ${pagesOf(p) ?: ""}"
            p.kind == TaskKind.MOCK_EXAM || p.kind == TaskKind.INSTITUTE_EXAM -> "آزمون جامع" + (p.tests?.let { " ${Fa.digits(it)} سؤال" } ?: "")
            p.kind.isTest -> (p.tests?.let { "${Fa.digits(it)} تست " } ?: "تست ") + "$name ${testSource(p)}" + (TaskCard.questions(p.qFrom, p.qTo)?.let { "، $it" } ?: "")
            p.kind == TaskKind.ANALYSIS -> (p.tests?.let { "تحلیل ${Fa.digits(it)} تست غلط " } ?: "تحلیل تست‌های غلط ") + name
            p.kind.isReview -> "مرور $name"
            p.kind == TaskKind.TASHRIHI || p.kind == TaskKind.FINAL_PREP -> "تشریحی $name"
            p.kind == TaskKind.DRILL -> "تمرین $name"
            p.kind == TaskKind.ERROR_NOTEBOOK -> "مرور دفتر خطای $name"
            else -> "${p.kind.fa} $name"
        }
        return t.replace(Regex("\\s+"), " ").trim()
    }

    /** a whole block: its main portion, then «و ۸ تست» for the tests that come with it; [fallback] = the block title */
    /** the portion a block is named after (main study, else tests, analysis, review) */
    fun mainPortion(ps: List<Portion>): Portion? = ps.firstOrNull { it.kind.isMainStudy && !it.kind.isReview } ?: ps.firstOrNull { it.kind.isTest }
        ?: ps.firstOrNull { it.kind == TaskKind.ANALYSIS } ?: ps.firstOrNull { it.kind.isReview } ?: ps.firstOrNull()

    fun phrase(ps: List<Portion>, fallback: String): String {
        val main = mainPortion(ps) ?: return phraseOfTitle(fallback)
        val base = phrase(main)
        if (book(main).isBlank() && main.lessonN == null && main.kind != TaskKind.MOCK_EXAM) return phraseOfTitle(fallback)
        val tests = ps.filter { it !== main && it.kind.isTest }.sumOf { it.tests ?: 0 }
        val more = ps.filter { it !== main && it.kind.isReview }.map { book(it) + lesson(it) }.filter { it.isNotBlank() }.distinct()
        return base + (if (tests > 0 && !main.kind.isTest) " و ${Fa.digits(tests)} تست" else "") + (if (main.kind.isReview && more.isNotEmpty()) " و ${Fa.digits(more.size)} درس دیگر" else "")
    }

    private val VERB = Regex("^(خواندن و حفظ لغت|خواندن و حل مثال‌های|خواندن و معنی|خواندن و خلاصه‌نویسی|خواندن|تست‌زنی|حل)\\s+")

    /** the same form from a block title alone («خواندن عربی یازدهم درس ۳ · ص ۲۵ تا ۳۲» → «عربی یازدهم درس ۳ از صفحه‌ی ۲۵ تا ۳۲») */
    fun phraseOfTitle(title: String): String {
        var t = words(title.trim())
        t = t.replace(Regex("^پیش‌نیاز\\s+فیلم آموزشی\\s+"), "فیلم پیش‌نیاز ").replace(Regex("^فیلم آموزشی\\s+"), "فیلم ")
        val parts = t.split(Regex("\\s+[·—]\\s+")).map { it.trim() }.filter { it.isNotBlank() }
        if (parts.isEmpty()) return t
        var name = parts.first().replace(VERB, "")
        var front = ""; val tail = mutableListOf<String>()
        for (x in parts.drop(1)) when {
            Regex("^[0-9۰-۹]+ (تست|سؤال)$").matches(x) -> front = "$x "
            x.startsWith("صفحه‌ی ") && Regex("تا").containsMatchIn(x) -> tail += "از $x"
            x.startsWith("فیلم: دقیقه‌ی ") -> tail += x.removePrefix("فیلم: ").let { if (it.contains(" تا ")) "از $it" else it }
            x.startsWith("دقیقه‌ی ") -> tail += if (x.contains(" تا ")) "از $x" else x
            else -> tail += x
        }
        if (front.isNotEmpty()) name = name.removePrefix("تست‌های ").removePrefix("تست ")
        return (front + listOf(name).plus(tail).joinToString(" ")).replace(Regex("\\s+"), " ").trim()
    }

    /** «هم‌اکنون: X · ۱۶:۰۰ تا ۱۶:۳۰» (the « · » is shown as «، » by Notifications.sep) */
    fun now(label: String, phrase: String, startClock: String?, endClock: String?) =
        "$label: $phrase" + if (startClock != null && endClock != null) " · $startClock تا $endClock" else if (endClock != null) " · تا $endClock" else ""

    private val LABELED = Regex("(هم‌اکنون|تموم‌شده|بعدی|اولین جلسه)\\s*[:：]\\s*(.+)")

    /** v10: the task-kind icon key of one notification line (drawable «nv_k_<key>»), null = no icon */
    fun iconKind(line: String?, kind: NotifCard.Kind? = null): String? {
        val t = line?.trim().orEmpty()
        if (t.isEmpty()) return null
        if (t.startsWith("استراحت")) return "break"
        val m = LABELED.find(t)
        if (m == null) return when (kind) { NotifCard.Kind.WAKE -> "sun"; NotifCard.Kind.BED, NotifCard.Kind.LIGHTS_OUT -> "moon"; else -> null }
        val r = m.groupValues[2].trim()
        return when {
            r.startsWith("فیلم") -> "video"
            r.startsWith("مرور") -> "review"
            r.startsWith("تحلیل") -> "analysis"
            r.startsWith("آزمون") -> "exam"
            r.startsWith("تست") || Regex("^[0-9۰-۹]+ (تست|سؤال)").containsMatchIn(r) -> "test"
            kind == NotifCard.Kind.WAKE -> "sun"
            kind == NotifCard.Kind.BED || kind == NotifCard.Kind.LIGHTS_OUT -> "moon"
            else -> "read"
        }
    }
}
