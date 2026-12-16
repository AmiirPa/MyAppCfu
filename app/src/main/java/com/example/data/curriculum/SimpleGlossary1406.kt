package com.example.data.curriculum

/*
 * «کلمه‌های تازه»: واژه‌نامهٔ مبتدی بالای لایهٔ «خیلی ساده» (افزوده؛ هیچ متن درس یا لایه‌ای تغییر نمی‌کند).
 * ------------------------------------------------------------------------------------------------
 * هر موضوع یک فرهنگ دارد (SimpleGlossaryData1406_*.kt، تولیدشده از tools/simple_layer/glossary (یک فایل .py برای هر فرهنگ) با glossary_gen.py).
 * برای هر کارت، فقط کلمه‌هایی که خود متن همان کارت به کار برده پیدا می‌شوند (تطبیق در زمان اجرا، با همان قاعدهٔ
 * glossary_gen.py)، پس برای هر لایهٔ تازه‌ای هم بدون دادهٔ اضافه کار می‌کند.
 */

/** یک مثال: یک واژه و جملهٔ مثال، هر دو عیناً از متن درس‌های برنامه. */
data class SimpleTermExample(val word: String, val note: String)

/**
 * یک کلمهٔ تازه. قاعدهٔ کاربر: «چک کن با کتاب، از خودت هیچ چیزی رو ننویس» — پس همهٔ متن‌ها از متن خود درس‌ها آمده‌اند:
 * [meaning] («یعنی چه؟») جمله یا تکه‌ای عینی از درس [sourceId]، [why] («کجا به کارش می‌بری؟») نام همان درس،
 * [examples] جملهٔ مثالِ عینی درس (ممکن است خالی باشد)، [confuse] جملهٔ عینی درس دربارهٔ اشتباه گرفتن (اختیاری)،
 * [source] نام درس/کتابِ منبع برای نمایش. کلمه‌ای که منبع درسی نداشت اصلاً در این فهرست نیست.
 */
data class SimpleTerm(
    val term: String,
    val match: List<String>,
    val meaning: String,
    val why: String,
    val examples: List<SimpleTermExample>,
    val confuse: String = "",
    val source: String = "",
    val sourceId: String = ""
)

/** کلمهٔ پیداشده برای یک کارت، با مثالی که اگر شد از همان درس است (اگر درس مثالی نداشت، null). */
data class SimpleGlossaryEntry(val term: SimpleTerm, val example: SimpleTermExample?)

object SimpleGlossary1406 {
    private const val LET = "A-Za-z\u0621-\u064A\u0671-\u06D3\u06FA-\u06FF\u200c" // نیم‌فاصله جزو کلمه: «جمع‌بندی» ≠ «جمع»
    private const val SUFFIX = "(?:[\\s\u200c]?(?:ها|های|ی|ای|ات))?"
    private val har = Regex("[\u064B-\u065F\u0670\u06D6-\u06ED\u0640]")

    /** همان norm() در glossary_gen.py. */
    fun norm(s: String): String = har.replace(
        s.replace('ي', 'ی').replace('ك', 'ک').replace('ى', 'ی').replace('ۀ', 'ه')
            .replace("\u200f", "").replace("\u200e", ""), ""
    ).lowercase()

    private fun nfd(s: String) = java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD)
        .replace('ي', 'ی').replace('ك', 'ک').replace("\u0640", "")

    private val patterns = java.util.concurrent.ConcurrentHashMap<SimpleTerm, Regex>()
    private fun pattern(t: SimpleTerm): Regex = patterns.getOrPut(t) {
        val alts = t.match.map { norm(it) }.toSet().sortedByDescending { it.length }
        Regex("(?<![$LET])(?:" + alts.joinToString("|") { Regex.escape(it) } + ")" + SUFFIX + "(?![$LET])")
    }

    /** فرهنگ‌های یک درس به ترتیب نمایش (موضوع + تکهٔ شناسه + عمومی). */
    fun dictsFor(subject: String, lessonId: String): List<String> {
        val want = SimpleGlossaryIndex1406.subjectDicts[subject].orEmpty() +
            SimpleGlossaryIndex1406.idDicts.filter { lessonId.contains(it.first) }.flatMap { it.second } +
            SimpleGlossaryIndex1406.always
        return SimpleGlossaryIndex1406.dicts.map { it.first }.filter { it in want }
    }

    /** متن نمایشی کارت «خیلی ساده» (همان layer_text در glossary_gen.py). */
    fun layerText(s: SimpleLessonLayer): String = (s.intro + s.ideas.map { it.text } + s.ideas.map { it.example } + s.workedTitle + s.worked +
        s.remember + s.mistake + s.diagramTitle + s.diagram.flatMap { listOf(it.label, it.text) } +
        s.recall.flatMap { listOf(it.question, it.stem, it.answer) } + s.recall.flatMap { it.options }).joinToString("\n")

    fun lessonText(l: ZeroLesson): String = (listOf(l.title, l.subtitle, l.whyStudentsStruggle) +
        l.steps.map { it.title + "\n" + it.simpleExplanation + "\n" + it.visualDiagramText + "\n" + it.memoryTrick } + l.goldenFormulas +
        l.workedExamples.map { it.question + "\n" + it.stepByStepSolution + "\n" + it.commonTrapAlert } +
        listOf(l.miniCheck.question, l.miniCheck.explanation) + l.miniCheck.options).joinToString("\n")

    /**
     * کلمه‌های تازهٔ یک متن (هر لایه‌ای، حتی لایه‌ای که بعداً اضافه شود).
     * کلمهٔ موضوعی‌ای که در «یعنی چه؟» یک کلمهٔ پیداشده آمده هم اضافه می‌شود (مثلاً «نون ساکن» در معنی «ادغام»)،
     * تا معنی هیچ کلمه‌ای با کلمهٔ ناآشنای دیگری نماند (فقط از فرهنگ اصلی موضوع؛ بقیه فقط از متن خود کارت).
     */
    fun find(subject: String, lessonId: String, shownText: String, ownText: String = shownText): List<SimpleGlossaryEntry> {
        val own = nfd(shownText + "\n" + ownText)
        val byName = SimpleGlossaryIndex1406.dicts.toMap()
        val dicts = dictsFor(subject, lessonId)
        val main = SimpleGlossaryIndex1406.subjectDicts[subject]?.firstOrNull() // فقط فرهنگ اصلی موضوع در دورهای بعدی
        val found = LinkedHashSet<String>()
        var text = norm(shownText)
        var round = 0
        while (round < 4) {
            val added = ArrayList<SimpleTerm>()
            for (d in dicts) {
                if (round > 0 && d != main) continue
                for (t in byName.getValue(d)()) {
                    if (t.term in found) continue
                    if (pattern(t).containsMatchIn(text)) { found += t.term; added += t }
                }
            }
            if (added.isEmpty()) break
            text = norm(added.joinToString("\n") { it.meaning })
            round++
        }
        // ترتیب: کلمه‌های موضوعی به ترتیب اولین جای آمدنشان در کارت، بعد کلمه‌هایی که از «یعنی چه؟» آمده‌اند، بعد کلمه‌های عمومی
        val shown = norm(shownText)
        val all = dicts.flatMap { d -> byName.getValue(d)().map { d to it } }.filter { it.second.term in found }.distinctBy { it.second.term }
        val posCache = HashMap<String, Int>()
        fun pos(t: SimpleTerm) = posCache.getOrPut(t.term) { pattern(t).find(shown)?.range?.first ?: Int.MAX_VALUE }
        val ordered = all.sortedWith(compareBy<Pair<String, SimpleTerm>>(
            { if (it.first in SimpleGlossaryIndex1406.always) 2 else if (pos(it.second) == Int.MAX_VALUE) 1 else 0 },
            { pos(it.second) }
        ))
        val out = ordered.map { (_, t) -> SimpleGlossaryEntry(t, t.examples.firstOrNull { nfd(it.word) in own } ?: t.examples.firstOrNull()) }
        return out
    }

    /** پایهٔ ۷ تا ۹: subjectId خود درس؛ بقیه: normalizedSubjectId (همان «subject» در گزارش‌های lesson-gaps). */
    fun subjectOf(lesson: ZeroLesson): String =
        if (lesson.grade.number in 7..9) lesson.subjectId else lesson.normalizedSubjectId()

    private val cache = java.util.concurrent.ConcurrentHashMap<String, List<SimpleGlossaryEntry>>()

    /** همان نتیجهٔ [forLesson] اگر قبلاً ساخته شده (بی‌محاسبه؛ برای نشان دادن فوری بار دوم). */
    fun cachedForLesson(lessonId: String): List<SimpleGlossaryEntry>? = cache[lessonId]

    /** کلمه‌های تازهٔ کارت «خیلی ساده» این درس (خالی اگر لایه ندارد). */
    fun forLesson(lesson: ZeroLesson): List<SimpleGlossaryEntry> = cache.getOrPut(lesson.id) {
        val layer = SimpleLayer1406.forLesson(lesson.id) ?: return@getOrPut emptyList()
        find(subjectOf(lesson), lesson.id, layerText(layer), lessonText(lesson))
    }
}
