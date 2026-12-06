package com.example.data.curriculum

/**
 * کیفیت «برای اینکه یادت بماند» در گام‌ها (درخواست کاربر ۱۴۰۵/۰۹/۱۴: «کدینگ‌ها بی‌معنی‌اند»).
 *
 * سه رمزِ قالبیِ تکراری در صدها گام عینِ هم آمده بود و هیچ ربطی به خودِ گام نداشت:
 *  • «فرمول ۲۰ نهایی و تست: اول شکار کلیدواژه، دوم حذف گزینهٔ معکوس، سوم تطبیق دقیق با حکم کتاب!» (و گونه‌هایش)
 *  • «هر اصطلاح بار اول در متن هم با [یعنی: …] معنی شده است.»
 *  • «یک واژهٔ نامفهوم = یک تست از دست رفته؛ اول این فهرست، بعد درس.»
 * و چند «رمز» حرف‌به‌حرفِ ساختگی (مثل «ر-ا-ب» یا «شَم‌مَتَب») که واژهٔ واقعی نمی‌سازند.
 *
 * این شیء هنگام بارگذاری درس (FlashcardAndQuizBank.getEnrichedLesson) جای آن‌ها را می‌گیرد با:
 *  ۱) رمز معنادارِ همان مبحث از [CuratedMnemonics1406]، اگر هست؛
 *  ۲) وگرنه جفت‌های «نشانه ← واقعیت» که از متن، جدول یا واژه‌نامهٔ خودِ همان گام (یا همان درس) برداشته می‌شوند؛
 *  ۳) رمزِ حرف‌به‌حرف ساختگی به فهرست شماره‌دار «ترتیب» تبدیل می‌شود.
 * متن قبلی همیشه در [ZeroStep.legacyMemoryTrick] می‌ماند؛ فایل‌های منبع درس دست نمی‌خورند و اگر چیزی
 * مرتبط پیدا نشود رمز قبلی همان‌طور می‌ماند.
 */
object MnemonicQuality1406 {

    enum class TemplateKind { EXAM_FORMULA, GLOSSARY_INLINE, GLOSSARY_LIST, FAKE_LETTERS }

    /** پیشوند خروجی‌ها (برای آزمون و گزارش). */
    const val CUE_PREFIX = "نشانه ← واقعیت: "
    const val ORDER_PREFIX = "ترتیب: "
    const val CURATED_PREFIX = "رمز "

    /** آیا این رمز یکی از رمزهای قالبیِ بی‌ربط است؟ */
    fun templateKind(trick: String): TemplateKind? {
        val t = trick.trim()
        if (t.isEmpty()) return null
        return when {
            t.contains("شکار کلیدواژه") && t.contains("حذف گزینه") -> TemplateKind.EXAM_FORMULA
            t.startsWith("اول کلیدواژه، بعد تله") -> TemplateKind.EXAM_FORMULA
            t.startsWith("هر اصطلاح بار اول در متن") -> TemplateKind.GLOSSARY_INLINE
            t.startsWith("یک واژهٔ نامفهوم = یک تست") -> TemplateKind.GLOSSARY_LIST
            isFakeLetterCode(t) -> TemplateKind.FAKE_LETTERS
            else -> null
        }
    }

    private val fakeHead = Regex("""^«([^»]{1,24})»\s*[:=]""")

    private fun isLetter(c: Char): Boolean = c in '\u0621'..'\u064A' || c in '\u0671'..'\u06D3'
    private fun normLetter(c: Char): Char = when (c) {
        'آ', 'أ', 'إ', 'ٱ' -> 'ا'
        '\u0643' -> 'ک'
        '\u064A', '\u0649' -> 'ی'
        else -> c
    }

    /** حروف خودِ «رمز» (بی‌اعراب، بی‌خط‌تیره، بی‌نیم‌فاصله). */
    private fun codeLetters(inner: String): String = inner.filter { isLetter(it) }

    /** قلم‌های فهرستِ بعد از رمز (تا اولین «؛» یا نقطه). */
    private fun codeItems(tail: String): List<String> =
        tail.substringBefore('؛').trim().trimEnd('!', '.', '،')
            .split('،', '|', '←', '⟵')
            .map { it.trim().removePrefix("و ").trim().trimEnd('.', '!') }
            .map { it.dropWhile { ch -> !isLetter(ch) } }
            .filter { it.isNotBlank() }

    /**
     * «ر-ا-ب»: رمزگردانی، اندوزش، بازیابی — سرواژهٔ حرف‌به‌حرفی که واژهٔ واقعی نیست.
     * فقط وقتی رمز ساختگی شمرده می‌شود که حروفش دقیقاً سرحرفِ قلم‌های بعد از آن باشد
     * (پس «قَدَّمَ = جلو فرستاد» یا «أَتَیْن» که واژه/ریشهٔ واقعی عربی‌اند دست نمی‌خورند).
     */
    fun isFakeLetterCode(trick: String): Boolean {
        val t = trick.trim()
        val m = fakeHead.find(t) ?: return false
        val inner = m.groupValues[1]
        if (inner.contains(' ')) return false
        if (inner.any { it in "\u064A\u0629\u0623\u0625" || it.isDigit() }) return false
        val letters = codeLetters(inner)
        if (letters.length !in 3..8) return false
        val items = codeItems(t.substring(m.range.last + 1))
        if (items.size != letters.length) return false
        return items.zip(letters.toList()).all { (item, ch) -> normLetter(item.first()) == normLetter(ch) }
    }

    // ────────────────────────────── اعمال روی درس ──────────────────────────────

    fun apply(lesson: ZeroLesson): ZeroLesson {
        if (lesson.steps.none { templateKind(it.memoryTrick) != null }) return lesson
        val curated = runCatching { CuratedMnemonics1406.forLesson(lesson) }.getOrDefault(emptyList())
        var changed = false
        val steps = lesson.steps.map { s ->
            val kind = templateKind(s.memoryTrick) ?: return@map s
            val fresh = runCatching { improve(kind, s, lesson, curated) }.getOrNull()
            if (fresh.isNullOrBlank() || fresh.trim() == s.memoryTrick.trim()) return@map s
            changed = true
            s.copy(memoryTrick = fresh, legacyMemoryTrick = s.legacyMemoryTrick.ifBlank { s.memoryTrick })
        }
        return if (changed) lesson.copy(steps = steps) else lesson
    }

    internal fun improve(kind: TemplateKind, step: ZeroStep, lesson: ZeroLesson, curated: List<CuratedMnemonic>): String? {
        val text = step.simpleExplanation
        val curatedHit = CuratedMnemonics1406.forStep(curated, step.title, text)
        return when (kind) {
            TemplateKind.EXAM_FORMULA ->
                curatedHit?.let { renderCurated(it) }
                    ?: cueLine(quotedMeaningPairs(text))
                    ?: cueLine(checkmarkPairs(text))
                    ?: cueLine(topicPairs(text))
                    ?: curated.firstOrNull()?.let { renderCurated(it) }
                    ?: cueLine(lessonRulePairs(lesson))
                    ?: cueLine(lessonTablePairs(lesson, step))
            TemplateKind.GLOSSARY_INLINE, TemplateKind.GLOSSARY_LIST ->
                cueLine(glossaryPairs(text, lesson, step))
                    ?: cueLine(lesson.glossary.filter { it.term.isNotBlank() && it.meaning.isNotBlank() }
                        .take(3).map { it.term.trim() to shorten(it.meaning, 42) })
            TemplateKind.FAKE_LETTERS ->
                curatedHit?.let { renderCurated(it) } ?: orderedList(step.memoryTrick)
        }
    }

    fun renderCurated(cm: CuratedMnemonic): String {
        val code = cm.code.trim()
        val quoted = if (code.startsWith("«")) code else "«$code»"
        return "$CURATED_PREFIX$quoted — ${cm.howItMaps.trim()}"
    }

    private fun cueLine(pairs: List<Pair<String, String>>): String? {
        val clean = pairs
            .map { (a, b) -> tidy(a) to tidy(b) }
            .filter { (a, b) -> a.length in 2..48 && b.length in 2..80 && a != b && !isProcedural(a) && !isProcedural(b) }
            .distinctBy { it.first }
            .take(3)
        if (clean.size < 2) return null
        return CUE_PREFIX + clean.joinToString(" | ") { (a, b) -> "$a ← $b" }
    }

    /** عبارت‌های «روش حل»ی که خودشان رمز قالبی‌اند و نباید نشانه حساب شوند. */
    private fun isProcedural(s: String): Boolean =
        s.contains("کلیدواژه") || s.contains("گزینه") || s.contains("نمره کامل") || s.contains("برگهٔ تشریحی") ||
            s.contains("تعریف یا حکم") || s.contains("مصداق خواسته") || s.contains("نتیجه‌گیری") ||
            s.contains("بخش اصلی") || s.contains("دو بخش") || s.contains("──") || s.startsWith("└") || s.startsWith("┌")

    private fun tidy(s: String): String = s
        .replace('\n', ' ')
        .replace(" | ", "، ").replace('|', '،')
        .replace(Regex("\\s{2,}"), " ")
        .trim()
        .trim('،', '؛', '.', ':', '-', '–', '—', ' ', '!', '؟', '│', '├', '└', '┌')
        .replace(Regex("^[۰-۹0-9]+\\s*[.)]\\s*"), "")
        .removePrefix("مثال:").trim()
        .let { balance(it) }

    private fun shorten(s: String, max: Int): String {
        val one = s.replace('\n', ' ').trim()
        val cut = one.split(Regex("""[.؛]\s|\s—\s|\(اگر نیاز""")).first().trim()
        if (cut.length <= max) return cut
        val sp = cut.lastIndexOf(' ', max)
        return (if (sp > max / 2) cut.substring(0, sp) else cut.substring(0, max)).trim() + "…"
    }

    /** گیومه و پرانتزِ نیمه‌تمام را می‌بندد و بستهٔ بی‌جفت را حذف می‌کند تا برچسب شکسته دیده نشود. */
    internal fun balance(s: String): String {
        val out = StringBuilder()
        val stack = ArrayList<Char>()
        for (ch in s) {
            when (ch) {
                '«', '(' -> { stack.add(ch); out.append(ch) }
                '»', ')' -> {
                    val open = if (ch == '»') '«' else '('
                    if (stack.isNotEmpty() && stack.last() == open) { stack.removeAt(stack.size - 1); out.append(ch) }
                }
                else -> out.append(ch)
            }
        }
        for (i in stack.indices.reversed()) out.append(if (stack[i] == '«') '»' else ')')
        return out.toString().trim()
    }

    // ── ۱) «X» یعنی Y / «X» = Y در متن گام ──
    private val quotedMeaning = Regex("""«([^»\n]{1,32})»\s*(?:یعنی|=|←|⟵|⬅|→)\s*«?([^،؛.\n»(]{2,60})""")

    internal fun quotedMeaningPairs(text: String): List<Pair<String, String>> =
        quotedMeaning.findAll(text).map { m -> "«${m.groupValues[1].trim()}»" to m.groupValues[2].trim() }.toList()

    // ── ۲) «✓ سه مرحله: رمزگردانی، اندوزش، بازیابی» ──
    internal fun checkmarkPairs(text: String): List<Pair<String, String>> =
        text.lines().map { it.trim() }
            .filter { it.startsWith("✓") || it.startsWith("✔") }
            .mapNotNull { line ->
                val body = line.trimStart('✓', '✔').trim()
                val i = body.indexOf(':')
                if (i in 2..40) body.substring(0, i).trim() to shorten(body.substring(i + 1), 70) else null
            }

    // ── ۳) موضوع‌های «A: B» که خود متن کارگاه به آن‌ها اشاره کرده (مثل «قرن ششم: سبک بینابینی») ──
    private val quotedTopic = Regex("""«([^»\n]{4,90})»""")

    internal fun topicPairs(text: String): List<Pair<String, String>> =
        quotedTopic.findAll(text).mapNotNull { m ->
            val t = m.groupValues[1]
            val i = t.indexOf(':')
            if (i in 3..40 && t.length - i > 4) t.substring(0, i).trim() to shorten(t.substring(i + 1), 70) else null
        }.toList()

    // ── ۴) جدول‌های همین درس (ستون اول ← ستون دوم) ──
    internal fun lessonTablePairs(lesson: ZeroLesson, self: ZeroStep): List<Pair<String, String>> =
        lesson.steps.asSequence()
            .filter { it !== self && templateKind(it.memoryTrick) == null }
            .flatMap { tableRows(it.visualDiagramText).asSequence() }
            .toList()

    internal fun tableRows(table: String): List<Pair<String, String>> {
        val rows = table.lines().map { it.trim().trim('│', '|', ' ') }.filter { it.contains('|') }
        if (rows.size < 2) return emptyList()
        // سطر اول جدول‌های «a | b» معمولاً سرستون است؛ اگر کوتاه و بدون عدد بود کنار گذاشته می‌شود.
        val body = if (rows.size >= 3) rows.drop(1) else rows
        return body.mapNotNull { r ->
            val cells = r.split('|').map { it.trim() }.filter { it.isNotBlank() }
            if (cells.size >= 2) cells[0] to shorten(cells[1], 70) else null
        }
    }

    // ── ۵) قاعده‌های طلایی/نکته‌های کلیدی همین درس که خودشان «X = Y» یا «X: Y» هستند ──
    internal fun lessonRulePairs(lesson: ZeroLesson): List<Pair<String, String>> =
        (lesson.goldenFormulas + lesson.keyPoints).mapNotNull { r ->
            val line = r.replace('\n', ' ').trim()
            val i = listOf(line.indexOf(" = "), line.indexOf(": "), line.indexOf(" ← ")).filter { it > 0 }.minOrNull()
                ?: return@mapNotNull null
            if (i !in 2..40) return@mapNotNull null
            val head = line.substring(0, i).trim()
            val tail = line.substring(i).trimStart(' ', '=', ':', '←').trim()
            head to shorten(tail, 70)
        }

    // ── واژه‌نامهٔ گام ۱: «• اصطلاح: تعریف. مثال: …» ← مثال ← اصطلاح ──
    private val glossaryBullet = Regex("""^[•\-]\s*([^:：\n]{2,32})\s*[:：]\s*(.+)$""")

    internal fun glossaryPairs(text: String, lesson: ZeroLesson, self: ZeroStep): List<Pair<String, String>> {
        val rest = lesson.steps.filter { it !== self }.joinToString("\n") { it.title + "\n" + it.simpleExplanation }
        val entries = text.lines().mapNotNull { glossaryBullet.find(it.trim()) }.map { m ->
            val term = m.groupValues[1].trim()
            val body = m.groupValues[2]
            val example = body.substringAfter("مثال:", "").let { ex ->
                if (ex.isBlank()) "" else {
                    val core = ex.substringBefore('←').substringBefore("(اگر نیاز").trim()
                    Regex("""«([^»]{2,30})»""").find(core)?.let { "«${it.groupValues[1]}»" + core.substringAfter("»", "").let { t ->
                        val eq = t.substringAfter("=", "").substringBefore('.').trim()
                        if (eq.isNotBlank() && eq.length <= 22) " = $eq" else ""
                    } } ?: shorten(core, 36)
                }
            }
            val definition = shorten(body.substringBefore("مثال:").substringBefore('←'), 44)
            Triple(term, example, definition)
        }.filter { it.first.isNotBlank() }
        if (entries.size < 2) return emptyList()
        // اصطلاح‌هایی که در خودِ درس به کار رفته‌اند جلوتر می‌آیند.
        val ranked = entries.sortedByDescending { (term, ex, _) ->
            (if (rest.contains(term)) 2 else 0) + (if (ex.isNotBlank()) 1 else 0)
        }
        // اگر خودِ مثال اصطلاح را لو می‌دهد (مثل «انقلاب اسلامی» ← انقلاب)، جفت «اصطلاح ← تعریف» به کار می‌رود.
        return ranked.map { (term, ex, def) ->
            if (ex.isNotBlank() && !ex.contains(term) && ex.length <= 40) ex to term else term to def
        }
    }

    // ── رمز حرف‌به‌حرف ساختگی ← فهرست شماره‌دار ──
    internal fun orderedList(trick: String): String? {
        val t = trick.trim()
        val m = fakeHead.find(t) ?: return null
        val tail = t.substring(m.range.last + 1).trim()
        val items = codeItems(tail)
        if (items.size < 2) return null
        val note = tail.substringAfter('؛', "").trim()
        val fa = "۰۱۲۳۴۵۶۷۸۹"
        val numbered = items.mapIndexed { i, s -> "${(i + 1).toString().map { fa[it - '0'] }.joinToString("")}) $s" }
        return ORDER_PREFIX + numbered.joinToString("  ") + (if (note.isNotBlank()) " — $note" else "")
    }
}
