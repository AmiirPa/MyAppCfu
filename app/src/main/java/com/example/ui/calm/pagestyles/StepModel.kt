package com.example.ui.calm.pagestyles

/*
 * «سبک‌های تازهٔ خواندن» — خوانش ساختار متن یک گام (بی هیچ متن تازه).
 * ---------------------------------------------------------------------
 * متن گام همان متن ذخیره‌شدهٔ برنامه است. این‌جا فقط تکه‌تکه می‌شود تا هر سبک آن را جور دیگری بچیند:
 *  • جدول: پاراگرافی که دست‌کم ۳ سطرش «• الف: ب = پ» است و «الف» و «ب» عربی‌اند (مثل جدول صیغه‌ها)؛
 *    اگر ضمیرها همان ضمیرهای شناختهٔ عربی باشند، «صرف» حساب می‌شود (شخص/عدد/جنس از خود ضمیر).
 *  • راهنمای پایان‌ها: جمله‌ای که دست‌کم دو «ـ…» داخل گیومه با برچسب دارد («ـونَ» جمع مذکر، …).
 *  • فهرست عنوان‌دار: سطر کوتاهِ «…:» و پس از آن گلوله‌ها (مثل «دام‌ها:»).
 *  • بخش‌های تکمیلی: از نخستین سطر عنوانِ تنها (مثل «توضیح بیشتر») به بعد، دست‌نخورده.
 * هر چیزی که در این قالب‌ها نگنجد، پاراگراف ساده می‌ماند؛ هیچ سطری دور ریخته نمی‌شود.
 */

/** شخص صیغه: ۱ متکلم، ۲ مخاطب، ۳ غائب. */
enum class ConjPerson(val label: String) { FIRST("متکلم"), SECOND("مخاطب"), THIRD("غائب") }

/** عدد صیغه؛ متکلمِ «نحن» مثنی و جمع با هم است. */
enum class ConjNumber(val label: String) { SINGULAR("مفرد"), DUAL("مثنی"), PLURAL("جمع"), DUAL_PLURAL("مثنی و جمع") }

/** جنس: ۰ مذکر، ۱ مؤنث، ۲ هر دو (زن یا مرد / مشترک). */
data class ConjRow(
    val pronoun: String,
    val form: String,
    val meaning: String,
    val person: ConjPerson? = null,
    val number: ConjNumber? = null,
    val gender: Int = 2
)

sealed interface StepBlock {
    /** متن خام همین تکه (برای جست‌وجو و پیش‌نمایش). */
    val raw: String

    data class Para(override val raw: String) : StepBlock
    data class Bullets(val items: List<String>, override val raw: String) : StepBlock
    data class TitledList(val title: String, val items: List<String>, override val raw: String) : StepBlock
    data class Legend(val caption: String, val items: List<Pair<String, String>>, override val raw: String) : StepBlock
    data class Table(val lead: String?, val rows: List<ConjRow>, val conjugation: Boolean, override val raw: String) : StepBlock
    /** بخش تکمیلی با عنوان تنها («توضیح بیشتر»، «راه حل»، …)؛ بدنه دست‌نخورده. */
    data class Section(val title: String, val body: String, override val raw: String) : StepBlock
}

data class ParsedStep(
    /** عنوان بی پرانتز پایانی («جدول کامل مضارع»). */
    val titleMain: String,
    /** پرانتز پایانی عنوان، اگر بود («۱۴ صیغه»). */
    val titleNote: String?,
    /** تکه‌های اصلی (پیش از بخش‌های تکمیلی). */
    val blocks: List<StepBlock>,
    /** بخش‌های تکمیلی (از «توضیح بیشتر» به بعد)، به همان ترتیب. */
    val sections: List<StepBlock.Section>
) {
    val table: StepBlock.Table? get() = blocks.firstOrNull { it is StepBlock.Table } as? StepBlock.Table
    val conjugation: StepBlock.Table? get() = table?.takeIf { it.conjugation }
    val legend: StepBlock.Legend? get() = blocks.firstOrNull { it is StepBlock.Legend } as? StepBlock.Legend

    /** پایان‌های راهنما بی کشیده («ونَ»، «ینَ»، …) به ترتیب راهنما. */
    val endings: List<String> get() = legend?.items?.map { StepModel.stripTatweel(it.first) }.orEmpty()
}

object StepModel {
    private val BULLET = Regex("^\\s*[•\\-*▪◦]\\s*")
    private val ROW = Regex("^\\s*[•\\-*▪◦]\\s*(.{1,40}?)\\s*[:：]\\s*(.+?)\\s*=\\s*(.+?)\\s*$")
    private val LEGEND_ITEM = Regex("«(ـ[^»]{1,8})»\\s*([^،,.؛«»\\n]{1,40})")
    private val TITLE_NOTE = Regex("^(.*?)\\s*[(（]([^()（）]{1,30})[)）]\\s*$")
    private val FORMS_SPLIT_RE = Regex("\\s+/\\s+|\\s*/\\s*")
    private val PAREN_MEANING_RE = Regex("^(.*?)\\s*\\(([^()]*)\\)\\s*$")
    private val PARAGRAPH_SPLIT_RE = Regex("\\n\\s*\\n")

    fun stripTatweel(s: String) = s.replace("ـ", "")

    private fun isArabicLetter(c: Char) = c in '\u0621'..'\u064A' || c in '\u0671'..'\u06D3' || c == '\u06CC' || c == '\u06A9'
    private fun isMark(c: Char) = c in '\u064B'..'\u065F' || c == '\u0670'
    private fun hasArabicLetters(s: String) = s.any { isArabicLetter(it) }

    /** کلید مقایسه: بی حرکت و کشیده، ي/ى ← ی، ك ← ک، أ/إ/آ/ٱ ← ا. */
    fun key(s: String): String = buildString {
        for (c in s) {
            if (isMark(c) || c == 'ـ' || c == '\u200C' || c == '\u200D') continue
            append(
                when (c) {
                    'ي', 'ى' -> 'ی'
                    'ك' -> 'ک'
                    'أ', 'إ', 'آ', 'ٱ' -> 'ا'
                    else -> c
                }
            )
        }
    }.trim()

    /** همان متن با ي/ى ← ی و ك ← ک (حرکات می‌مانند). */
    fun normYeh(s: String) = s.replace('ي', 'ی').replace('ى', 'ی').replace('ك', 'ک')

    private data class PronInfo(val person: ConjPerson, val number: ConjNumber, val gender: Int)

    private fun pronounInfo(pronoun: String, meaning: String): PronInfo? {
        val raw = pronoun.trim()
        val base = key(raw.substringBefore('(').substringBefore('（')).replace(" ", "")
        val paren = raw.substringAfter('(', "") + " " + meaning
        val fem = paren.contains("مؤنث") || paren.contains("زن")
        val masc = paren.contains("مذکر") || paren.contains("مرد")
        return when (base) {
            "انا" -> PronInfo(ConjPerson.FIRST, ConjNumber.SINGULAR, 2)
            "نحن" -> PronInfo(ConjPerson.FIRST, ConjNumber.DUAL_PLURAL, 2)
            "انت" -> {
                // أَنْتَ (فتحه) مذکر، أَنْتِ (کسره) مؤنث؛ بی حرکت از معنی
                val last = raw.substringBefore('(').trim().lastOrNull { isMark(it) }
                val g = when {
                    last == '\u0650' -> 1
                    last == '\u064E' -> 0
                    fem && !masc -> 1
                    masc && !fem -> 0
                    else -> return null
                }
                PronInfo(ConjPerson.SECOND, ConjNumber.SINGULAR, g)
            }
            "انتما" -> PronInfo(ConjPerson.SECOND, ConjNumber.DUAL, 2)
            "انتم" -> PronInfo(ConjPerson.SECOND, ConjNumber.PLURAL, 0)
            "انتن" -> PronInfo(ConjPerson.SECOND, ConjNumber.PLURAL, 1)
            "هو" -> PronInfo(ConjPerson.THIRD, ConjNumber.SINGULAR, 0)
            "هی" -> PronInfo(ConjPerson.THIRD, ConjNumber.SINGULAR, 1)
            "هما" -> PronInfo(ConjPerson.THIRD, ConjNumber.DUAL, if (fem && !masc) 1 else if (masc && !fem) 0 else 2)
            "هم" -> PronInfo(ConjPerson.THIRD, ConjNumber.PLURAL, 0)
            "هن" -> PronInfo(ConjPerson.THIRD, ConjNumber.PLURAL, 1)
            else -> null
        }
    }

    /** یک سطر «• الف: ب = پ»؛ «ب / ب'» با «پ (x / y)» به دو سطر جدا می‌شود. */
    private fun parseRow(line: String): List<ConjRow>? {
        val m = ROW.find(line) ?: return null
        val (p, f, mean) = m.destructured
        if (!hasArabicLetters(p) || !hasArabicLetters(f)) return null
        // «ب» باید عربیِ کوتاه باشد (نه جملهٔ فارسی)
        if (f.length > 40 || p.split(' ').size > 3) return null
        val forms = f.split(FORMS_SPLIT_RE).map { it.trim() }.filter { it.isNotEmpty() }
        if (forms.size >= 2) {
            val pm = PAREN_MEANING_RE.find(mean)
            val alts = pm?.groupValues?.get(2)?.split('/')?.map { it.trim() }?.filter { it.isNotEmpty() }
            return forms.mapIndexed { i, form ->
                val meaning = if (pm != null && alts != null && alts.size == forms.size) {
                    "${pm.groupValues[1].trim()} (${alts[i]})"
                } else mean.trim()
                ConjRow(p.trim(), form, meaning)
            }.let { rows ->
                // جنس از معنی جداشده؛ وگرنه به ترتیب (اولی مذکر، دومی مؤنث)
                rows.mapIndexed { i, r ->
                    val info = pronounInfo(r.pronoun, r.meaning)
                    val g = when {
                        info == null -> 2
                        info.gender != 2 -> info.gender
                        rows.size == 2 && info.number != ConjNumber.SINGULAR && info.person != ConjPerson.FIRST &&
                            !(info.person == ConjPerson.SECOND && info.number == ConjNumber.DUAL) -> i
                        else -> 2
                    }
                    r.copy(person = info?.person, number = info?.number, gender = g)
                }
            }
        }
        val info = pronounInfo(p, mean)
        return listOf(ConjRow(p.trim(), f.trim(), mean.trim(), info?.person, info?.number, info?.gender ?: 2))
    }

    private fun isSectionTitle(line: String): Boolean {
        val t = line.trim()
        if (t.isEmpty() || t.length > 34) return false
        if (BULLET.containsMatchIn(t)) return false
        val last = t.last()
        if (last in ":：.!؟?،,؛»)") return false
        if (t.contains('=') || t.contains('«')) return false
        return true
    }

    fun parse(title: String, raw: String): ParsedStep {
        val tm = TITLE_NOTE.find(title.trim())
        val titleMain = tm?.groupValues?.get(1)?.trim()?.takeIf { it.isNotEmpty() } ?: title.trim()
        val titleNote = tm?.groupValues?.get(2)?.trim()?.takeIf { tm.groupValues[1].isNotBlank() }

        val paragraphs = raw.replace("\r", "").split(PARAGRAPH_SPLIT_RE).map { it.trim('\n', ' ') }.filter { it.isNotBlank() }
        val blocks = mutableListOf<StepBlock>()
        val sections = mutableListOf<StepBlock.Section>()
        for (para in paragraphs) {
            val lines = para.lines().map { it.trimEnd() }.filter { it.isNotBlank() }
            if (lines.isEmpty()) continue
            // از نخستین عنوانِ تنها به بعد: بخش‌های تکمیلی
            if (sections.isNotEmpty() || (lines.size >= 2 && isSectionTitle(lines[0]))) {
                if (lines.size >= 2 && isSectionTitle(lines[0])) {
                    sections += StepBlock.Section(lines[0].trim(), lines.drop(1).joinToString("\n"), para)
                } else if (sections.isNotEmpty()) {
                    val last = sections.removeAt(sections.lastIndex)
                    sections += last.copy(body = last.body + "\n\n" + para, raw = last.raw + "\n\n" + para)
                }
                continue
            }
            // جدول
            val bulletLines = lines.filter { BULLET.containsMatchIn(it) }
            val parsedRows = bulletLines.map { parseRow(it) }
            if (bulletLines.size >= 3 && parsedRows.all { it != null } && bulletLines.size >= lines.size - 1) {
                val rows = parsedRows.flatMap { it!! }
                val leadInside = lines.firstOrNull { !BULLET.containsMatchIn(it) }
                var lead = leadInside
                var rawAll = para
                if (lead == null) {
                    val prev = blocks.lastOrNull()
                    if (prev is StepBlock.Para && !prev.raw.contains('\n') && prev.raw.trim().endsWith(":")) {
                        blocks.removeAt(blocks.lastIndex)
                        lead = prev.raw.trim()
                        rawAll = prev.raw + "\n\n" + para
                    }
                }
                val known = rows.count { it.person != null }
                val conj = rows.size >= 6 && known * 10 >= rows.size * 8
                blocks += StepBlock.Table(lead, rows, conj, rawAll)
                continue
            }
            // راهنمای پایان‌ها
            if (lines.size == 1) {
                val items = LEGEND_ITEM.findAll(lines[0]).map { it.groupValues[1].trim() to it.groupValues[2].trim() }.toList()
                if (items.size >= 2) {
                    val caption = lines[0].substringBefore('«').trim()
                    blocks += StepBlock.Legend(caption, items, para)
                    continue
                }
            }
            // فهرست عنوان‌دار
            val head = lines[0].trim()
            if (lines.size >= 2 && head.length <= 40 && (head.endsWith(":") || head.endsWith("：")) && !BULLET.containsMatchIn(head) &&
                lines.drop(1).all { BULLET.containsMatchIn(it) }
            ) {
                blocks += StepBlock.TitledList(head.trimEnd(':', '：').trim(), lines.drop(1).map { it.replace(BULLET, "").trim() }, para)
                continue
            }
            // گلوله‌های تنها
            if (lines.size >= 2 && lines.all { BULLET.containsMatchIn(it) }) {
                blocks += StepBlock.Bullets(lines.map { it.replace(BULLET, "").trim() }, para)
                continue
            }
            blocks += StepBlock.Para(para)
        }
        return ParsedStep(titleMain, titleNote, blocks, sections)
    }

    // ───────── تکه‌های یک صیغه (پیشوند / ریشه / پایان) فقط برای نمایش رنگی ─────────

    data class FormParts(val prefix: String, val stem: String, val ending: String, val endingIndex: Int) {
        val rootLetters: String
            get() = stem.filter { !(it in '\u064B'..'\u065F' || it == '\u0670') && it != 'ـ' }.toList().joinToString(" ")
    }

    private val PREFIX_LETTERS = setOf('أ', 'ا', 'ن', 'ت', 'ی', 'ي')

    /**
     * صیغهٔ مضارع: حرف اول (أ/ن/ت/ی + حرکتش) و پایانِ راهنما (اگر بود؛ وگرنه حرکت آخر).
     * اگر حرف اول از این‌ها نبود، null (رنگ و تکه‌بندی نشان داده نمی‌شود).
     */
    fun splitForm(form: String, endings: List<String>): FormParts? {
        val f = form.trim()
        if (f.length < 3 || f.contains(' ')) return null
        if (f[0] !in PREFIX_LETTERS) return null
        var p = 1
        while (p < f.length && isMark(f[p])) p++
        val nf = normYeh(f)
        var endIdx = -1
        for (e in endings.sortedByDescending { it.length }) {
            val ne = normYeh(e)
            if (ne.isNotEmpty() && nf.endsWith(ne) && nf.length - ne.length > p) { endIdx = nf.length - ne.length; break }
        }
        if (endIdx < 0) {
            // بی پایان راهنما: حرکت(های) آخر
            var e = f.length
            while (e > p && isMark(f[e - 1])) e--
            endIdx = e
        }
        if (endIdx <= p) return null
        return FormParts(f.substring(0, p), f.substring(p, endIdx), f.substring(endIdx), endIdx)
    }

    /** سطرهای متن (تکه‌ها، بخش‌ها و دام‌های درس) که برای این صیغه نکته دارند؛ اول همان صیغه، بعد پایانش. */
    fun tipFor(row: ConjRow, step: ParsedStep, lessonTraps: List<String>, endings: List<String>): String? {
        val legendRaw = step.legend?.raw
        val candidates = buildList {
            step.blocks.forEach { b ->
                when (b) {
                    is StepBlock.TitledList -> addAll(b.items)
                    is StepBlock.Bullets -> addAll(b.items)
                    is StepBlock.Para -> addAll(b.raw.lines())
                    else -> Unit
                }
            }
            step.sections.forEach { addAll(it.body.lines()) }
        }.map { it.trim() }.filter { it.length in 8..400 && it != legendRaw?.trim() }
        val formKey = "«${normYeh(row.form)}»"
        candidates.firstOrNull { normYeh(it).contains(formKey) }?.let { return it }
        val parts = splitForm(row.form, endings)
        val end = parts?.ending?.takeIf { e -> endings.any { normYeh(it) == normYeh(e) } }
        if (end != null) {
            val token = "«ـ${normYeh(end)}»"
            candidates.firstOrNull { normYeh(it).contains(token) }?.let { return it }
        }
        lessonTraps.map { it.trim() }.firstOrNull { normYeh(it).contains(formKey) }?.let { return it }
        return null
    }
}

/** کش کوچک (بی حالت ذخیره‌شده): خوانش هر متن گام فقط یک بار. */
object StepModelCache {
    private const val MAX = 96
    private val map = object : LinkedHashMap<String, ParsedStep>(32, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ParsedStep>?) = size > MAX
    }

    fun get(title: String, raw: String): ParsedStep {
        val k = title + "\u0001" + raw
        synchronized(map) { map[k] }?.let { return it }
        val p = runCatching { StepModel.parse(title, raw) }.getOrElse { ParsedStep(title, null, listOf(StepBlock.Para(raw)), emptyList()) }
        synchronized(map) { map[k] = p }
        return p
    }
}
