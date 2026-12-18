package ir.konkur.planner.data

import android.content.Context
import ir.konkur.engine.Fa
import ir.konkur.engine.Portion
import ir.konkur.engine.PlanSettings
import ir.konkur.engine.TaskKind
import ir.konkur.engine.UserProfile
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.util.zip.GZIPInputStream

/* Small content sources for widgets, notifications and the advisor hub. All loads are lazy and off the main thread
 * (callers are coroutines on Dispatchers.Default / IO); every one tolerates a missing asset. */

private val lenient = Json { ignoreUnknownKeys = true; coerceInputValues = true; isLenient = true }

private fun readAsset(ctx: Context, name: String): String? = runCatching {
    if (name.endsWith(".gz")) GZIPInputStream(ctx.assets.open("data/$name")).bufferedReader().use { it.readText() }
    else ctx.assets.open("data/$name").bufferedReader().use { it.readText() }
}.getOrNull()

/** Blocks have no «optional» flag in the v3 schema; kept as a hook so widget code reads naturally. */
val BlockEntity.optional: Boolean get() = false

/** First day of the نهایی window (settings → research estimate). */
fun Repository.nahaeiDay(st: PlanSettings): Long = engine.planner.nahaeiWindow(st).first

/** Titles: always subject + grade + lesson, never parentheses («علوم و فنون ادبی ۲ — درس ۱»). */
object Titles {
    private val PAGE_TAIL = Regex("\\s*[—–-]\\s*(صفحه|ص)\\s.*$")
    private val gradeParen = Regex("\\s*[(（]\\s*([۰-۹0-9]{1,2})\\s*[)）]")
    private val main = setOf(TaskKind.READ_TEXTBOOK, TaskKind.READ_HELPER, TaskKind.VIDEO, TaskKind.TASHRIHI, TaskKind.REVIEW,
        TaskKind.TEST_TALIFI, TaskKind.TEST_KONKUR, TaskKind.PREREQ)

    /** «عربی (۳) — درس ۱» → «عربی ۳ — درس ۱»; other parentheses are dropped. */
    fun unparen(s: String?): String = ShortText.clean((s ?: "").replace(gradeParen) { " " + it.groupValues[1] })

    fun portion(p: Portion): String {
        var t = unparen(p.title).replace(PAGE_TAIL, "")
        if (p.lessonN != null && !t.contains("درس")) t += " — درس ${Fa.digits(p.lessonN!!)}"
        return t.trim()
    }

    /* ---- v6: every block says what to DO, with its amount («تست‌زنی منطق دهم درس ۱ — ۲۰ تست») ---- */
    /** book types a student may own per subject; «کتاب‌های من» stores the missing ones as flags «nobook:<sid>:<type>» */
    /** v9: a subject id that leaked into a UI line («sociology») → its Persian title; Persian text stays as it is */
    fun persianOrTitle(s: String, title: (String) -> String): String = if (SubjectFa.isKey(s)) SubjectFa.name(s.trim(), title(s.trim())) else SubjectFa.clean(s)
    val BOOK_TYPES = listOf("test" to "کتاب کمک‌درسی تست", "work" to "کتاب کار یا تشریحی", "summary" to "جزوه یا خلاصه")
    /** read from the cached app prefs (flags «nobook:<sid>:<type>») */
    val missingBooks: Set<String> get() = runCatching { FocusState.app(ir.konkur.planner.KonkurApp.instance).flags }.getOrDefault(emptySet())
        .filter { it.startsWith("nobook:") }.map { it.removePrefix("nobook:") }.toSet()
    fun owns(sid: String, type: String) = "$sid:$type" !in missingBooks
    private val VOCAB = setOf("arabic", "english")
    private val PROBLEMS = setOf("math", "economy")
    private val MEMORY = setOf("history", "geography", "sociology", "psychology", "dini", "philosophy_logic", "philosophy", "logic")
    private val LITERATURE = setOf("literature", "farsi", "fonoon", "aruz")

    /** «منطق دهم» from «منطق دهم — درس ۱: …» */
    private fun bookOf(p: Portion): String {
        val parts = unparen(p.title).split(" — ").map { it.trim() }.filter { it.isNotBlank() }
        val first = parts.firstOrNull { it != "پیش‌نیاز" && !it.startsWith("تست زمان") && !it.startsWith("تحلیل") } ?: parts.firstOrNull() ?: ""
        return first.substringBefore(":").trim()
    }

    fun action(p: Portion): String {
        val sid = p.subjectId
        val book = bookOf(p)
        val lesson = LessonName.label(p)   // MyAppCfu: «درس ۱: کسب و کار و کارآفرینی», the real lesson title
        // v7: one unambiguous format app-wide — «درس ۱ · ص ۱۲ تا ۱۳ · ۸ تست», never a bare number next to «درس»
        val pagesQ = ir.konkur.engine.V7Titles.pageRange(p)?.let { " · $it" } ?: ""
        val testsQ = (p.tests?.let { " · ${Fa.digits(it)} تست" } ?: "") + (ir.konkur.planner.notify.TaskCard.questions(p.qFrom, p.qTo)?.let { " · $it" } ?: "")
        fun inAny(set: Set<String>) = set.any { sid.startsWith(it) }
        if (p.title.contains("یادآوری") || p.title.contains("تیترهای امروز")) return portion(p)
        val pre = if (unparen(p.title).startsWith("پیش‌نیاز")) "پیش‌نیاز " else ""
        return pre + when (p.kind) {
            TaskKind.READ_TEXTBOOK -> when {
                inAny(VOCAB) -> "خواندن و حفظ لغت $book$lesson$pagesQ"
                inAny(PROBLEMS) -> "خواندن و حل مثال‌های $book$lesson$pagesQ"
                inAny(LITERATURE) -> "خواندن و معنی $book$lesson$pagesQ"
                inAny(MEMORY) -> (if (owns(sid, "summary")) "خواندن $book$lesson و مرور جزوه" else "خواندن و خلاصه‌نویسی $book$lesson") + pagesQ
                else -> "خواندن $book$lesson$pagesQ"
            }
            TaskKind.READ_HELPER -> "درسنامه‌ی کمک‌درسی $book$lesson$pagesQ"
            TaskKind.VIDEO -> "فیلم آموزشی $book$lesson" + (p.videoFrom?.let { " · دقیقه‌ی ${Fa.digits(it)} تا ${Fa.digits(p.videoTo ?: it)}" } ?: "")
            TaskKind.TEST_TALIFI, TaskKind.TEST_KONKUR ->
                if (owns(sid, "test")) "تست‌زنی $book$lesson$testsQ" else "سؤالات پایان درس $book$lesson در کتاب درسی" + (ir.konkur.planner.notify.TaskCard.questions(p.qFrom, p.qTo)?.let { " · $it" } ?: "")
            TaskKind.ANALYSIS -> "تحلیل تست‌های غلط $book" + (p.tests?.let { " · ${Fa.digits(it)} تست" } ?: "")
            TaskKind.TASHRIHI, TaskKind.FINAL_PREP -> "تشریحی $book$lesson · " + if (owns(sid, "work")) "سؤالات امتحانی" else "تمرین‌های کتاب درسی"
            TaskKind.REVIEW, TaskKind.WEEKLY_REVIEW, TaskKind.MONTHLY_REVIEW ->
                if (inAny(VOCAB)) "مرور کارت‌های حفظی لغت $book$lesson" else "مرور $book$lesson" + (if (inAny(MEMORY) && owns(sid, "summary")) " با جزوه" else "")
            TaskKind.DRILL -> if (inAny(VOCAB)) "تمرین قواعد $book$lesson" else if (inAny(PROBLEMS)) "حل مسائل $book$lesson" else "تمرین $book$lesson"
            TaskKind.ERROR_NOTEBOOK -> "مرور دفتر خطای $book"
            TaskKind.SKIM -> "تورق سریع $book$lesson$pagesQ"
            TaskKind.PREREQ -> (if (pre.isEmpty()) "پیش‌نیاز " else "") + unparen(p.title).substringAfter(" — ").ifBlank { book }
            else -> portion(p)
        }.replace("  ", " ").trim()
    }

    /** title of a block: what to do with its main portion (action + amount), else the subject name */
    /** v15.2 (speed): one title per (block, its stored text) — the Today list asked for it on every recomposition */
    private val blockMemo = object : LinkedHashMap<String, String>(256, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, String>?) = size > 512
    }
    fun block(repo: Repository, b: BlockEntity): String {
        // v7: the engine's one-line title («منطق دهم · درس ۱ · ص ۳ تا ۴») is the single source everywhere
        b.shortTitle?.takeIf { it.isNotBlank() && it.contains(" · ") }?.let { return it }
        val key = "${b.id}|${b.shortTitle}|${b.subjectId}|${b.title}|${b.portionsJson.hashCode()}|${b.portionsJson.length}|${missingBooks.hashCode()}"
        synchronized(blockMemo) { blockMemo[key]?.let { return it } }
        return blockUncached(repo, b).also { r -> synchronized(blockMemo) { blockMemo[key] = r } }
    }
    private fun blockUncached(repo: Repository, b: BlockEntity): String {
        val ps = repo.portions(b)
        val p = ps.firstOrNull { it.kind in main && it.kind != TaskKind.REVIEW } ?: ps.firstOrNull { it.kind in main }
            ?: ps.firstOrNull { it.kind == TaskKind.ANALYSIS }
        val fromPortion = p?.let { runCatching { action(it) }.getOrNull() ?: portion(it) }?.takeIf { it.isNotBlank() }
        return fromPortion ?: b.shortTitle?.takeIf { it.isNotBlank() }?.let { unparen(it) }
            ?: if (b.subjectId != null) unparen(repo.subjectTitle(b.subjectId)) else unparen(b.title)
    }
}

/** Rich numbers for one block: tests, analysis minutes, pages. */
data class BlockFacts(val tests: Int, val analysisMin: Int, val pages: Int, val reviewMin: Int) {
    companion object {
        fun of(repo: Repository, b: BlockEntity): BlockFacts {
            val ps = repo.portions(b)
            return BlockFacts(ps.filter { it.kind.isTest }.sumOf { it.tests ?: 0 },
                ps.filter { it.kind == TaskKind.ANALYSIS }.sumOf { it.minutes },
                repo.readingPages(ps), ps.filter { it.kind.isReview }.sumOf { it.minutes })
        }
    }
    fun line(): String = listOfNotNull(
        pages.takeIf { it > 0 }?.let { "${Fa.digits(it)} صفحه" },
        tests.takeIf { it > 0 }?.let { "${Fa.digits(it)} تست" },
        analysisMin.takeIf { it > 0 }?.let { "تحلیل ${Fa.digits(it)} دقیقه" }).joinToString(" · ")
}

/** Elapsed / remaining by the clock for a block and for the day. */
object ClockProgress {
    data class P(val elapsedMin: Int, val totalMin: Int) {
        val frac: Float get() = if (totalMin <= 0) 0f else (elapsedMin.toFloat() / totalMin).coerceIn(0f, 1f)
        val leftMin: Int get() = (totalMin - elapsedMin).coerceAtLeast(0)
    }
    fun block(repo: Repository, b: BlockEntity, nowMs: Long = System.currentTimeMillis()): P {
        val start = b.actualStart ?: repo.millis(b.epochDay, b.start)
        val total = b.minutes
        val el = ((nowMs - start) / 60_000L).toInt().coerceIn(0, total)
        return P(el, total)
    }
    /** from the first block's start to the last block's end today */
    fun day(blocks: List<BlockEntity>, nowMin: Int): P {
        if (blocks.isEmpty()) return P(0, 0)
        val a = blocks.minOf { it.start }; val z = blocks.maxOf { it.end }
        return P((nowMin - a).coerceIn(0, z - a), z - a)
    }
}

/* ------------------------------------------------------------------ tips */

@Serializable data class Tip(val id: String = "", val category: String = "", val subcategory: String = "", val text: String = "",
    val level: String? = null, val subject: String? = null, val detail: String? = null)
@Serializable private data class TipFile(val items: List<Tip> = emptyList())

object Tips {
    @Volatile private var cache: List<Tip>? = null
    private val banned = listOf("جا نمی‌شود", "نمی‌رسی", "کافی نیست", "نمی‌شه رسوند")
    fun all(ctx: Context): List<Tip> = cache ?: synchronized(this) {
        cache ?: run {
            val txt = readAsset(ctx, "tips.json.gz") ?: readAsset(ctx, "tips.json")
            val list = txt?.let { runCatching { lenient.decodeFromString(TipFile.serializer(), it).items }.getOrNull() }.orEmpty()
                .filter { t -> t.text.isNotBlank() && banned.none { t.text.contains(it) } }
                .map { it.copy(text = Titles.unparen(it.text)) }
            cache = list; list
        }
    }
    /** the student's level per subject (engine Level keys); set from the profile. Tips written for other levels are hidden. */
    @Volatile var levels: Map<String, String> = emptyMap()
    @Volatile private var userCache: Pair<Map<String, String>, List<Tip>>? = null
    private fun norm(l: String?) = when (l) { null -> "medium"; "zero" -> "very_weak"; else -> l }
    fun forUser(ctx: Context): List<Tip> {
        val lv = levels
        userCache?.let { if (it.first == lv) return it.second }
        val general = norm(lv.values.groupingBy { it }.eachCount().maxByOrNull { it.value }?.key)
        val l = all(ctx).filter { t -> t.level == null || t.level == norm(t.subject?.let { lv[it] } ?: general) }
        userCache = lv to l
        return l
    }
    fun categories(ctx: Context): List<String> = forUser(ctx).map { it.category }.distinct()
    private fun sp(ctx: Context) = ctx.getSharedPreferences(ir.konkur.planner.PlannerNs.sp("tips"), Context.MODE_PRIVATE)
    fun today(ctx: Context): Tip? {
        val l = forUser(ctx); if (l.isEmpty()) return null
        val off = sp(ctx).getInt("off", 0)
        val d = LocalDate.now().toEpochDay()
        val idx = (((d * 7919L) + off * 104729L) % l.size).toInt().let { if (it < 0) it + l.size else it }
        return l[idx]
    }
    fun next(ctx: Context) { sp(ctx).edit().putInt("off", sp(ctx).getInt("off", 0) + 1).apply() }
    fun search(ctx: Context, q: String, category: String?): List<Tip> = forUser(ctx).filter {
        (category == null || it.category == category) && (q.isBlank() || it.text.contains(q) || it.subcategory.contains(q))
    }
}

/* ------------------------------------------------------------------ daily feedback line */

@Serializable private data class FLine(val id: String = "", val text: String = "")
@Serializable private data class FFile(val praise: List<FLine> = emptyList(), val nudge: List<FLine> = emptyList(), val firm: List<FLine> = emptyList())

object Feedback {
    @Volatile private var cache: FFile? = null
    private fun file(ctx: Context): FFile = cache ?: synchronized(this) {
        cache ?: (readAsset(ctx, "feedback_lines.json")?.let { runCatching { lenient.decodeFromString(FFile.serializer(), it) }.getOrNull() } ?: FFile()).also { cache = it }
    }
    /** one encouraging line for the day, chosen by how today went; stable for the day */
    suspend fun line(ctx: Context, day: Long): String {
        val repo = ir.konkur.planner.KonkurApp.repo
        val bs = repo.db.blocks().range(day, day)
        val planned = bs.sumOf { it.minutes }
        val done = bs.sumOf { it.minutes * it.donePct / 100 }
        // v13: no praise on a day with nothing planned (r was 1.0) or nothing done after the day ended ([DaySummary])
        val r = if (planned == 0) 0.0 else done.toDouble() / planned
        val now = if (day == repo.today()) repo.minuteOf(System.currentTimeMillis()) else 24 * 60
        val st = DaySummary.state(bs.map { DaySummary.Session(it.start, it.end, it.status, it.actualStart != null, it.minutes, it.donePct, it.optional) }, now)
        val kind = DaySummary.feedbackPool(st, r)
        if (kind == "none" || kind == "kind") {
            val t = repo.db.blocks().range(day + 1, day + 1).minByOrNull { it.start }
            return DaySummary.kindLine(st, t?.let { Fa.clock(it.start) }, t?.let { Titles.block(repo, it) })
        }
        val f = file(ctx)
        val pool = when (kind) { "praise" -> f.praise; "nudge" -> f.nudge; else -> f.firm }.ifEmpty { if (kind == "praise") f.praise else f.nudge }
        if (pool.isEmpty()) return if (kind == "praise") "امروز خوب پیش رفتی؛ فردا همین ریتم را ادامه بده" else "یک جلسه‌ی کوتاه همین حالا، روز را نجات می‌دهد"
        return FeedbackTone.actionFirst(Titles.unparen(pool[((day * 31 + (r * 10).toInt()) % pool.size).toInt().let { if (it < 0) -it else it }].text))
    }
}


/* ------------------------------------------------------------------ سرباز معلم today */

object SarbazToday {
    fun of(a: AppPrefs, day: Long, nowMin: Int): ir.konkur.planner.widget.W4Snap.Sarbaz {
        val idx = Fa.WEEK.indexOf(LocalDate.ofEpochDay(day).dayOfWeek) + 1
        val d = Soldier.day(a.soldier, idx)
        val typeFa = when (d.kind) { "home" -> "روز خانه"; "last" -> "چهارشنبه، برگشت به خانه"; "travel" -> "روز رفتن به مدرسه"; else -> "روز مدرسه" }
        val items = ArrayList<Triple<Int, String, Int>>()
        d.busy.forEach { items += Triple(it.start, if (it.start < a.soldier.classStart) "رفت‌وآمد" else "مدرسه", 0xFF8A94A6.toInt()) }
        d.meals.forEach { (n, r) -> items += Triple(r.start, n, 0xFFF2A93B.toInt()) }
        d.windows.forEach { items += Triple(it.start, "مطالعه تا ${Fa.clock(it.end)}", 0xFF2BB673.toInt()) }
        val sorted = items.sortedBy { it.first }.filter { it.first >= nowMin - 90 }.ifEmpty { items.sortedBy { it.first } }
        val study = d.windows.sumOf { it.minutes }
        return ir.konkur.planner.widget.W4Snap.Sarbaz(typeFa, "${Fa.durationShort(study)} فرصت مطالعه",
            sorted.map { ir.konkur.planner.widget.W4Snap.Sarbaz.Item(it.second, Fa.clock(it.first), it.third) })
    }
}

/* ------------------------------------------------------------------ current book */

object BookProgress {
    suspend fun current(repo: Repository, prof: UserProfile, b: BlockEntity?): ir.konkur.planner.widget.W4Snap.BookNow? {
        b ?: return null
        val ps = repo.portions(b)
        val p = ps.firstOrNull { it.kind == TaskKind.READ_TEXTBOOK || it.kind == TaskKind.READ_HELPER } ?: return null
        val meta = repo.meta()
        // items of the same book share the id prefix before the last '-' / ':'
        val prefix = p.itemId.substringBeforeLast('-', p.itemId).substringBeforeLast(':')
        val items = meta.catalog.filter { it.subjectId == p.subjectId && it.id.startsWith(prefix) && !it.kind.isReview }
        val prog = repo.db.progress().all().associate { it.itemId to it.done }
        val total = items.sumOf { it.minutes }.coerceAtLeast(1.0)
        val done = items.sumOf { it.minutes * (prog[it.id] ?: 0.0) }
        val pagesLeft = items.sumOf { (it.pages * (1 - (prog[it.id] ?: 0.0))).toInt() }
        val title = Titles.portion(p).substringBefore(" — ")
        return ir.konkur.planner.widget.W4Snap.BookNow(title, repo.subjectTitle(p.subjectId),
            p.lessonN?.let { "درس ${Fa.digits(it)}" } ?: "پیشرفت کتاب", (done / total).toFloat().coerceIn(0f, 1f), pagesLeft,
            ir.konkur.planner.ui.theme.subjectArgb(p.subjectId))
    }
}

/* ------------------------------------------------------------------ سرباز quick actions */

/** «مدرسه سنگین بود» / «خسته‌ام» / «دیر شروع کردم»: lightens the rest of today and replans. Returns a short message. */
suspend fun Repository.sarbazAction(kind: String): String {
    val delta = when (kind) { "heavy" -> -60; "tired" -> -45; "late" -> -30; else -> 0 }
    runCatching { adjustToday(delta) }
    return when (kind) {
        "heavy" -> "برنامه‌ی امروز سبک‌تر شد؛ مهم‌ترین درس‌ها سر جایشان هستند"
        "tired" -> "جلسه‌ها کوتاه‌تر شد؛ یک جلسه‌ی سبک هم یعنی روز ادامه دارد"
        else -> "بقیه‌ی امروز از همین حالا چیده شد"
    }
}
