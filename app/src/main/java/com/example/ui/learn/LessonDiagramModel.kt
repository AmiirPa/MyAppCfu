package com.example.ui.learn

import com.example.data.curriculum.ZeroLesson
import com.example.data.curriculum.normalizedSubjectId

/*
 * نمودارهای توضیحی هر درس (افزوده؛ هیچ متن درسی تغییر نمی‌کند)
 * ----------------------------------------------------------------
 * LessonDiagramPlanner برای هر درس یک «برنامهٔ نمودار» می‌سازد:
 *  • لایهٔ مبتدی (قدم ۱ از N) برای درس‌های زبان (عربی، انگلیسی، قرآن): کلمهٔ کلیدی درشت + تلفظ با حروف فارسی
 *    + معنی فارسی + کاشی‌های حرف‌به‌حرف + راهنمای حرکات، و بعد نمودار مفهومی.
 *    کلمه و معنی فقط از واژه‌نامهٔ خود درس برداشته می‌شود. تلفظ عربی از نویسه‌گردانی حرف‌به‌حرف (جدول ثابت حروف)
 *    ساخته می‌شود؛ تلفظ انگلیسی فقط وقتی هست که خود داده‌های درس آن را با حروف فارسی (داخل «» یا پرانتز) داشته باشد،
 *    وگرنه «نیاز به بازبینی» علامت می‌خورد (چیزی ساخته نمی‌شود).
 *  • نمودار دستی بر اساس موضوع (از عنوان درس): صرف فعل/صیغه/ضمیر عربی با آدمک‌های جنسیت‌دار، ضمیرهای انگلیسی،
 *    و نمایش‌های ریاضی (شکل‌ها، مساحت و محیط با مربع‌ها، صفحهٔ مختصات، محور اعداد، کسر، معادله، آمار، مجموعه).
 *  • کارت مفهومی خودکار برای بقیه: خط زمان (سال‌های موجود در متن درس)، نقشهٔ مفهومی (واژه‌نامه/نکته‌ها) یا جریان گام‌ها.
 *  • «حفظ کن» (recall) جدا از نمودار است و در صفحهٔ «درس تمام شد» نشان داده می‌شود.
 * حرکات عربی همیشه همراه حرف پیش از خودشان می‌مانند (ArabicScript.isCombiningMark).
 */
sealed interface DBlock

/** کلمهٔ کلیدی: درشت، تلفظ (یا null = نیاز به بازبینی)، معنی فارسی و تصویر معنی. */
data class DKeyWord(val word: String, val pronunciation: String?, val meaning: String, val ltr: Boolean, val artKey: String) : DBlock
data class LetterTile(val letter: String, val name: String, val sound: String)
data class DLetters(val tiles: List<LetterTile>, val ltr: Boolean, val note: String?) : DBlock
data object DHarakat : DBlock
data class EqPart(val text: String, val caption: String, val role: Int) // ۰ ریشه، ۱ شناسه، ۲ نتیجه
data class DEquation(val title: String, val parts: List<EqPart>) : DBlock
/** یک خانهٔ آدمک: تعداد نفرات، مذکر/مؤنث/هر دو، برچسب عدد، کلمه، معنی فارسی (با مرد/زن صریح). */
data class GCell(val count: Int, val gender: Int, val label: String, val word: String, val gloss: String) // gender: ۰ مرد، ۱ زن، ۲ زن یا مرد
data class DGenderGrid(val title: String, val male: List<GCell>, val female: List<GCell>, val first: List<GCell>, val ltr: Boolean) : DBlock
data class DFlow(val title: String, val steps: List<String>) : DBlock
data class DTimeline(val title: String, val events: List<Pair<String, String>>) : DBlock
data class DConcept(val root: String, val nodes: List<Pair<String, String>>) : DBlock
enum class MathKind(val title: String) {
    GEOMETRY("شکل و اندازه‌ها"), AREA("مساحت و محیط با مربع‌ها"), COORDINATE("صفحهٔ مختصات"),
    NUMBER_LINE("محور اعداد"), FRACTION("کسر با دایره و نوار"), EQUATION("حل معادله گام‌به‌گام"),
    STATISTICS("جدول و نمودار"), SETS("نمودار ون (مجموعه‌ها)")
}
data class DMath(val kind: MathKind) : DBlock
data class DNote(val text: String) : DBlock
/** شکل جعبه‌ای برچسب‌دار «خیلی ساده» (لایهٔ افزودهٔ درس‌های «پایه از صفر»). flow = جعبه‌ها با فلش پشت سر هم. */
data class DBoxes(val title: String, val boxes: List<Pair<String, String>>, val flow: Boolean) : DBlock
/** کارت یادآوری: آدمک (یا متن) ← کاربر جواب را به یاد می‌آورد / انتخاب می‌کند؛ اشتباه = دوباره می‌آید. */
data class RecallCard(
    val count: Int, val gender: Int, // ۰ مرد، ۱ زن، ۲ زن یا مرد، -۱ بدون آدمک
    val prompt: String, val stem: String, val answer: String, val options: List<String>, val hint: String, val ltr: Boolean = false
)
data class DRecall(val title: String, val cards: List<RecallCard>, val mnemonic: String?) : DBlock

data class BeginnerStep(val title: String, val subtitle: String, val blocks: List<DBlock>)

data class LessonDiagramPlan(
    val steps: List<BeginnerStep>,
    /** «دستی» = نمودار موضوعی دست‌ساز؛ «خودکار» = کارت مفهومی ساخته از داده‌های درس. */
    val hand: Boolean,
    val flags: List<String>
)

object LessonDiagramPlanner {
    private val cache = java.util.concurrent.ConcurrentHashMap<String, LessonDiagramPlan>()
    private val recallCache = java.util.concurrent.ConcurrentHashMap<String, java.util.Optional<BeginnerStep>>()

    /** قدم‌های «با شکل ببین» (بدون «حفظ کن»). */
    fun plan(lesson: ZeroLesson): LessonDiagramPlan = cache.getOrPut(lesson.id) { build(lesson) }

    /** کارت «حفظ کن» صفحهٔ پایان درس (یا null اگر درس واژه/رمزی ندارد). */
    fun recall(lesson: ZeroLesson): BeginnerStep? =
        recallCache.getOrPut(lesson.id) { java.util.Optional.ofNullable(withSimpleRecall(lesson, memorizeStep(lesson, lesson.normalizedSubjectId()))) }.orElse(null)

    /** کارت‌های یادآوری «خیلی ساده» (افزوده) پس از کارت‌های قبلی همان درس. */
    private fun withSimpleRecall(lesson: ZeroLesson, base: BeginnerStep?): BeginnerStep? {
        val sl = com.example.data.curriculum.SimpleLayer1406.forLesson(lesson.id) ?: return base
        if (sl.recall.isEmpty()) return base
        val cards = sl.recall.map { r -> RecallCard(-1, -1, r.question, r.stem, r.answer, r.options, clip(r.answer, 18), ltr = r.stem.isNotBlank() && r.stem.all { !isArabicChar(it) } && hasLatin(r.stem)) }
        val block = DRecall("یادآوری خیلی ساده", cards, null)
        return base?.copy(blocks = base.blocks + block)
            ?: BeginnerStep("حفظ کن", "اول خودت در ذهنت بگو، بعد «جواب را نشان بده».", listOf(block))
    }

    private fun isArabicChar(c: Char) = c in '\u0600'..'\u06FF'
    private fun hasHaraka(s: String) = s.any { com.example.ui.calm.reading.ArabicScript.isCombiningMark(it) }
    private fun hasLatin(s: String) = s.any { it in 'a'..'z' || it in 'A'..'Z' }

    private fun build(lesson: ZeroLesson): LessonDiagramPlan {
        val subject = lesson.normalizedSubjectId()
        val title = lesson.title
        val flags = ArrayList<String>()
        val steps = ArrayList<BeginnerStep>()
        var hand = false
        when (subject) {
            "arabic", "quran" -> {
                beginnerArabic(lesson, flags)?.let { steps.addAll(it) }
                arabicTopic(title)?.let { steps.add(it); hand = true }
            }
            "english" -> {
                beginnerEnglish(lesson, flags)?.let { steps.addAll(it) }
                if (Regex("ضمیر|pronoun|to be|فعل", RegexOption.IGNORE_CASE).containsMatchIn(title)) {
                    steps.add(englishPronouns()); hand = true
                }
            }
            "math" -> {
                mathKinds(title + " " + lesson.steps.joinToString(" ") { it.title }).takeIf { it.isNotEmpty() }?.let { kinds ->
                    steps.add(BeginnerStep("با شکل ببین", "تصویر مفهومی (مثال نمونه، نه از متن درس)", kinds.map { DMath(it) }))
                    hand = true
                }
            }
        }
        if (!hand) {
            val auto = autoCard(lesson, subject)
            steps.add(auto)
        }
        // «خیلی ساده» (افزوده): شکل جعبه‌ای برچسب‌دار درس‌های «پایه از صفر»، قدم اول کارت.
        com.example.data.curriculum.SimpleLayer1406.forLesson(lesson.id)?.let { sl ->
            steps.add(0, BeginnerStep("خیلی ساده با شکل", "هر جعبه یک تکهٔ درس است.", listOf(DBoxes(sl.diagramTitle, sl.diagram.map { it.label to it.text }, sl.diagramFlow))))
        }
        return LessonDiagramPlan(steps, hand, flags)
    }

    // ───────── عربی ─────────

    private val letterNames: Map<Char, Pair<String, String>> = mapOf(
        'ا' to ("الف" to "آ / اَ"), 'أ' to ("همزه روی الف" to "اَ / اُ"), 'إ' to ("همزه زیر الف" to "اِ"), 'آ' to ("الف مدّ" to "آ"),
        'ب' to ("با" to "ب"), 'ت' to ("تا" to "ت"), 'ث' to ("ثا" to "مثل «س» (نوک زبان)"), 'ج' to ("جیم" to "ج"),
        'ح' to ("حا" to "مثل «ه» (از گلو)"), 'خ' to ("خا" to "خ"), 'د' to ("دال" to "د"), 'ذ' to ("ذال" to "مثل «ز» (نوک زبان)"),
        'ر' to ("را" to "ر"), 'ز' to ("زا" to "ز"), 'س' to ("سین" to "س"), 'ش' to ("شین" to "ش"), 'ص' to ("صاد" to "مثل «س» (پُر)"),
        'ض' to ("ضاد" to "مثل «ز» (پُر)"), 'ط' to ("طا" to "مثل «ت» (پُر)"), 'ظ' to ("ظا" to "مثل «ز» (پُر)"),
        'ع' to ("عین" to "ع (از گلو)"), 'غ' to ("غین" to "غ"), 'ف' to ("فا" to "ف"), 'ق' to ("قاف" to "ق"),
        'ك' to ("کاف" to "ک"), 'ک' to ("کاف" to "ک"), 'ل' to ("لام" to "ل"), 'م' to ("میم" to "م"), 'ن' to ("نون" to "ن"),
        'و' to ("واو" to "و"), 'ه' to ("ها" to "ه"), 'ي' to ("یا" to "ی"), 'ی' to ("یا" to "ی"), 'ة' to ("تاء گرد" to "ت / ه"),
        'ء' to ("همزه" to "ء"), 'ؤ' to ("همزه روی واو" to "ء"), 'ئ' to ("همزه روی یا" to "ء"), 'ى' to ("الف مقصوره" to "آ")
    )
    private val translit: Map<Char, Char> = mapOf(
        'ث' to 'س', 'ح' to 'ه', 'ذ' to 'ز', 'ص' to 'س', 'ض' to 'ز', 'ط' to 'ت', 'ظ' to 'ز', 'ة' to 'ه',
        'ك' to 'ک', 'ي' to 'ی', 'ى' to 'ا'
    )
    private val harakaName: Map<Char, String> = mapOf(
        '\u064E' to "فتحه: صدای «اَ»", '\u0650' to "کسره: صدای «اِ»", '\u064F' to "ضمه: صدای «اُ»", '\u0652' to "سکون: بی‌صدا",
        '\u0651' to "تشدید: حرف دوبار", '\u064B' to "تنوین: «اَن»", '\u064D' to "تنوین: «اِن»", '\u064C' to "تنوین: «اُن»"
    )

    /** نویسه‌گردانی حرف‌به‌حرف عربی به نزدیک‌ترین حروف فارسی (حرکات حفظ می‌شوند). */
    fun arabicToPersian(word: String): String = word.map { translit[it] ?: it }.joinToString("")

    fun arabicTiles(word: String): List<LetterTile> {
        val tiles = ArrayList<LetterTile>()
        var i = 0
        while (i < word.length) {
            val ch = word[i]
            if (ch == ' ' || com.example.ui.calm.reading.ArabicScript.isCombiningMark(ch)) { i++; continue }
            // هر کاشی = حرف + همهٔ نشانه‌های پس از آن (حرکت هرگز از حرفش جدا نمی‌شود)
            val sb = StringBuilder().append(ch)
            var j = i + 1
            val marks = ArrayList<String>()
            while (j < word.length && com.example.ui.calm.reading.ArabicScript.isCombiningMark(word[j])) { sb.append(word[j]); harakaName[word[j]]?.let { marks.add(it) }; j++ }
            val (name, sound) = letterNames[ch] ?: ("" to "")
            if (name.isNotEmpty()) tiles.add(LetterTile(sb.toString(), name, (listOf("صدای $sound") + marks).joinToString(" + ")))
            i = j
        }
        return tiles
    }

    private fun meaningArt(meaning: String): String = when {
        meaning.contains("رفت") -> "walk"
        meaning.contains("نوشت") -> "negaresh"
        meaning.contains("دانست") || meaning.contains("فهمید") -> "tafakkor"
        meaning.contains("کتاب") || meaning.contains("خواند") -> "library"
        else -> "arabic"
    }

    private fun beginnerArabic(lesson: ZeroLesson, flags: MutableList<String>): List<BeginnerStep>? {
        val g = lesson.glossary.firstOrNull { it.term.any(::isArabicChar) && hasHaraka(it.term) && it.meaning.isNotBlank() }
        if (g == null) {
            flags.add("کلمهٔ کلیدی با حرکت در واژه‌نامهٔ درس نیست؛ قدم «این کلمه را بخوان» نیاز به بازبینی دارد")
            return listOf(BeginnerStep("علامت‌های کوچک (حرکات)", "هیچ چیزی از قبل لازم نیست.", listOf(DHarakat)))
        }
        val word = g.term.trim().split(' ').first { it.isNotBlank() }
        val tiles = arabicTiles(word)
        return listOf(
            BeginnerStep(
                "اول: این کلمه را بخوان",
                "هیچ چیزی از قبل لازم نیست. حرف‌به‌حرف جلو می‌رویم.",
                listOf(
                    DKeyWord(word, "«${arabicToPersian(word)}»", g.meaning.trim(), ltr = false, artKey = meaningArt(g.meaning)),
                    DLetters(tiles, ltr = false, note = "${tiles.size.toFa()} حرف دارد؛ از راست به چپ:"),
                    DHarakat
                )
            )
        )
    }

    private fun arabicTopic(title: String): BeginnerStep? {
        val past = listOf(
            GCell(1, 0, "مفرد", "ذَهَبَ", "آن مرد رفت"), GCell(2, 0, "مثنی", "ذَهَبا", "آن دو مرد رفتند"), GCell(3, 0, "جمع", "ذَهَبوا", "آن مردها رفتند")
        )
        val pastF = listOf(
            GCell(1, 1, "مفرد", "ذَهَبَتْ", "آن زن رفت"), GCell(2, 1, "مثنی", "ذَهَبَتا", "آن دو زن رفتند"), GCell(3, 1, "جمع", "ذَهَبْنَ", "آن زن‌ها رفتند")
        )
        val first = listOf(GCell(1, 2, "من", "ذَهَبْتُ", "من رفتم (زن یا مرد)"), GCell(2, 2, "ما", "ذَهَبْنا", "ما رفتیم (زن یا مرد)"))
        val eq = DEquation(
            "شناسه یعنی «چه کسی؟»",
            listOf(EqPart("ذَهَبْ", "ریشه: رفت", 0), EqPart("تُ", "شناسه: من", 1), EqPart("ذَهَبْتُ", "من رفتم (زن یا مرد)", 2))
        )
        return when {
            Regex("ضمیر|ضمائر|ضمایر").containsMatchIn(title) -> BeginnerStep(
                "ضمیرها با آدمک", "آبی = مرد، صورتی = زن؛ «من/ما» برای زن و مرد یکی است.",
                listOf(
                    DGenderGrid(
                        "ضمیرهای غایب",
                        listOf(GCell(1, 0, "مفرد", "هُوَ", "او (مرد)"), GCell(2, 0, "مثنی", "هُما", "آن دو (مرد)"), GCell(3, 0, "جمع", "هُمْ", "آن‌ها (مردها)")),
                        listOf(GCell(1, 1, "مفرد", "هِیَ", "او (زن)"), GCell(2, 1, "مثنی", "هُما", "آن دو (زن)"), GCell(3, 1, "جمع", "هُنَّ", "آن‌ها (زن‌ها)")),
                        listOf(GCell(1, 2, "من", "أَنا", "من (زن یا مرد)"), GCell(2, 2, "ما", "نَحْنُ", "ما (زن یا مرد)")),
                        ltr = false
                    )
                )
            )
            Regex("ماضی|صیغه|صرف|شناسه|فعل").containsMatchIn(title) -> BeginnerStep(
                "ریشه + شناسه = فعل", "آخر فعل یک تکه می‌چسبد که می‌گوید کار را چه کسی کرده.",
                listOf(eq, DGenderGrid("هر آدمک یعنی یک نفر؛ آبی مرد، صورتی زن", past, pastF, first, ltr = false), DNote("تُ برای «من» در زن و مرد یکی است"))
            )
            Regex("مضارع").containsMatchIn(title) -> BeginnerStep(
                "مضارع با آدمک", "اول و آخر فعل با هم می‌گویند چه کسی.",
                listOf(
                    DGenderGrid(
                        "آبی مرد، صورتی زن",
                        listOf(GCell(1, 0, "مفرد", "یَذْهَبُ", "آن مرد می‌رود"), GCell(2, 0, "مثنی", "یَذْهَبانِ", "آن دو مرد می‌روند"), GCell(3, 0, "جمع", "یَذْهَبونَ", "آن مردها می‌روند")),
                        listOf(GCell(1, 1, "مفرد", "تَذْهَبُ", "آن زن می‌رود"), GCell(2, 1, "مثنی", "تَذْهَبانِ", "آن دو زن می‌روند"), GCell(3, 1, "جمع", "یَذْهَبْنَ", "آن زن‌ها می‌روند")),
                        listOf(GCell(1, 2, "من", "أَذْهَبُ", "من می‌روم (زن یا مرد)"), GCell(2, 2, "ما", "نَذْهَبُ", "ما می‌رویم (زن یا مرد)")),
                        ltr = false
                    )
                )
            )
            else -> null
        }
    }

    // ───────── حفظ کن ─────────

    /** رمز حفظ موجود خود درس (همان MnemonicPurge1406.display که خواننده نشان می‌دهد). */
    private fun lessonMnemonic(lesson: ZeroLesson): String? =
        lesson.steps.asSequence()
            .map { com.example.data.curriculum.MnemonicPurge1406.display(it.memoryTrick) }
            .firstOrNull { it.isNotBlank() }

    private fun memorizeStep(lesson: ZeroLesson, subject: String): BeginnerStep? {
        val mnemonic = lessonMnemonic(lesson)
        val title = lesson.title
        if (subject == "arabic" || subject == "quran") {
            // صرف ماضی/مضارع «ذَهَبَ» — همان صورت‌های جدول ۱۴ صیغهٔ موجود برنامه.
            val pastEndings = listOf("ـَ", "ـا", "ـوا", "ـَتْ", "ـَتا", "ـْنَ", "ـْتُ", "ـْنا")
            fun pastCard(count: Int, gender: Int, prompt: String, answer: String, hint: String) = RecallCard(
                count, gender, prompt, "ذَهَب", answer,
                (listOf(answer) + pastEndings.filter { it != answer }.shuffled(java.util.Random(answer.hashCode().toLong())).take(3)).sortedBy { it.hashCode() },
                hint
            )
            if (Regex("ماضی|صیغه|صرف|شناسه").containsMatchIn(title) || (Regex("فعل").containsMatchIn(title) && !Regex("مضارع|امر").containsMatchIn(title))) {
                return BeginnerStep(
                    "حفظ کن: شناسه‌ها", "اول خودت در ذهنت بگو، بعد دکمه را بزن.",
                    listOf(DRecall("این‌ها کی‌اند؟ فعلش را بگو", listOf(
                        pastCard(1, 0, "یک نفر، مرد، رفت", "ـَ", "بدون شناسه: ذَهَبَ"),
                        pastCard(2, 0, "دو نفر، مرد، رفتند", "ـا", "دو مرد: ذَهَبا"),
                        pastCard(3, 0, "چند نفر، مرد، رفتند", "ـوا", "مردها: ذَهَبوا"),
                        pastCard(1, 1, "یک نفر، زن، رفت", "ـَتْ", "تْ ساکن = زن: ذَهَبَتْ"),
                        pastCard(2, 1, "دو نفر، زن، رفتند", "ـَتا", "دو زن: ذَهَبَتا"),
                        pastCard(3, 1, "چند نفر، زن، رفتند", "ـْنَ", "زن‌ها: ذَهَبْنَ"),
                        pastCard(1, 2, "من رفتم (زن یا مرد)", "ـْتُ", "من: ذَهَبْتُ"),
                        pastCard(2, 2, "ما رفتیم (زن یا مرد)", "ـْنا", "ما: ذَهَبْنا")
                    ), mnemonic))
                )
            }
            if (Regex("مضارع").containsMatchIn(title)) {
                val forms = listOf("یَذْهَبُ", "تَذْهَبُ", "یَذْهَبانِ", "تَذْهَبانِ", "یَذْهَبونَ", "یَذْهَبْنَ", "أَذْهَبُ", "نَذْهَبُ")
                fun card(count: Int, gender: Int, prompt: String, answer: String, hint: String) = RecallCard(
                    count, gender, prompt, "", answer,
                    (listOf(answer) + forms.filter { it != answer }.shuffled(java.util.Random(answer.hashCode().toLong())).take(3)).sortedBy { it.hashCode() },
                    hint
                )
                return BeginnerStep(
                    "حفظ کن: مضارع", "اول خودت در ذهنت بگو، بعد دکمه را بزن.",
                    listOf(DRecall("این‌ها کی‌اند؟ فعلش را بگو", listOf(
                        card(1, 0, "یک نفر، مرد، می‌رود", "یَذْهَبُ", "یـ اول = غایب مرد"),
                        card(1, 1, "یک نفر، زن، می‌رود", "تَذْهَبُ", "تـ اول = غایب زن"),
                        card(2, 0, "دو نفر، مرد، می‌روند", "یَذْهَبانِ", "انِ آخر = دو نفر"),
                        card(2, 1, "دو نفر، زن، می‌روند", "تَذْهَبانِ", "تـ ... انِ = دو زن"),
                        card(3, 0, "چند نفر، مرد، می‌روند", "یَذْهَبونَ", "ونَ آخر = مردها"),
                        card(3, 1, "چند نفر، زن، می‌روند", "یَذْهَبْنَ", "نَ آخر = زن‌ها"),
                        card(1, 2, "من می‌روم (زن یا مرد)", "أَذْهَبُ", "أ اول = من"),
                        card(2, 2, "ما می‌رویم (زن یا مرد)", "نَذْهَبُ", "نـ اول = ما")
                    ), mnemonic))
                )
            }
        }
        // همهٔ درس‌های دیگر: کارت‌های یادآوری از واژه‌نامهٔ خود درس (واژه ← معنی؛ جواب با دکمه).
        val gl = lesson.glossary.filter { it.term.isNotBlank() && it.meaning.isNotBlank() }.take(8)
        if (gl.isEmpty() && mnemonic == null) return null
        val cards = gl.map { g -> RecallCard(-1, -1, "معنی‌اش چیست؟", g.term.trim(), g.meaning.trim(), emptyList(), clip(g.meaning, 18), ltr = hasLatin(g.term)) }
        return BeginnerStep("حفظ کن", "اول خودت در ذهنت بگو، بعد «جواب را نشان بده».", listOf(DRecall("واژه‌های این درس", cards, mnemonic)))
    }

    // ───────── انگلیسی ─────────

    private val englishLetterNames: Map<Char, String> = mapOf(
        'a' to "اِی", 'b' to "بی", 'c' to "سی", 'd' to "دی", 'e' to "ای", 'f' to "اِف", 'g' to "جی", 'h' to "اِیچ", 'i' to "آی",
        'j' to "جِی", 'k' to "کِی", 'l' to "اِل", 'm' to "اِم", 'n' to "اِن", 'o' to "اُو", 'p' to "پی", 'q' to "کیو", 'r' to "آر",
        's' to "اِس", 't' to "تی", 'u' to "یو", 'v' to "وی", 'w' to "دابلیو", 'x' to "اِکس", 'y' to "وای", 'z' to "زِد"
    )
    private val persianQuoted = Regex("[«(]([\\u0600-\\u06FF\\u064B-\\u0652\\s‌]{2,24})[»)]")

    private fun beginnerEnglish(lesson: ZeroLesson, flags: MutableList<String>): List<BeginnerStep>? {
        val g = lesson.glossary.firstOrNull { hasLatin(it.term) && it.meaning.isNotBlank() } ?: run {
            flags.add("واژهٔ انگلیسی در واژه‌نامهٔ درس نیست؛ قدم کلمهٔ کلیدی نیاز به بازبینی دارد")
            return null
        }
        val word = g.term.trim()
        val pron = persianQuoted.find(g.meaning)?.groupValues?.getOrNull(1)?.trim()?.let { "«$it»" }
        if (pron == null) flags.add("تلفظ فارسیِ «$word» در داده‌های درس نیست؛ نیاز به بازبینی")
        val letters = word.lowercase().filter { it in 'a'..'z' }.take(12).map { ch ->
            LetterTile(ch.toString(), "نام حرف: ${englishLetterNames[ch] ?: ""}", "")
        }
        return listOf(
            BeginnerStep(
                "اول: این کلمه را بخوان", "حرف‌به‌حرف، از چپ به راست.",
                listOf(
                    DKeyWord(word, pron, g.meaning.trim(), ltr = true, artKey = meaningArt(g.meaning).let { if (it == "arabic") "english" else it }),
                    DLetters(letters, ltr = true, note = "حرف‌های کلمه از چپ به راست (تلفظ کل کلمه با بالا مقایسه شود):")
                )
            )
        )
    }

    private fun englishPronouns(): BeginnerStep = BeginnerStep(
        "ضمیرها با آدمک", "he = مرد (آبی)، she = زن (صورتی)، they = گروه.",
        listOf(
            DGenderGrid(
                "I / you / he / she / they",
                listOf(GCell(1, 0, "he", "he", "او (مرد)"), GCell(3, 2, "they", "they", "آن‌ها (زن یا مرد)")),
                listOf(GCell(1, 1, "she", "she", "او (زن)")),
                listOf(GCell(1, 2, "I", "I", "من (زن یا مرد)"), GCell(1, 2, "you", "you", "تو / شما (زن یا مرد)"), GCell(2, 2, "we", "we", "ما (زن یا مرد)")),
                ltr = true
            )
        )
    )

    // ───────── ریاضی ─────────

    fun mathKinds(text: String): List<MathKind> {
        val out = LinkedHashSet<MathKind>()
        if (Regex("مساحت|محیط").containsMatchIn(text)) out.add(MathKind.AREA)
        if (Regex("مثلث|زاویه|چهارضلعی|دایره|هندسه|شکل|ارتفاع").containsMatchIn(text)) out.add(MathKind.GEOMETRY)
        if (Regex("مختصات|نمودار تابع|خط راست|شیب|سهمی|تابع").containsMatchIn(text)) out.add(MathKind.COORDINATE)
        if (Regex("محور|اعداد صحیح|منفی|نامعادله|قدرمطلق|قدر مطلق|بازه").containsMatchIn(text)) out.add(MathKind.NUMBER_LINE)
        if (Regex("کسر|درصد|نسبت").containsMatchIn(text)) out.add(MathKind.FRACTION)
        if (Regex("معادله").containsMatchIn(text)) out.add(MathKind.EQUATION)
        if (Regex("آمار|میانگین|میانه|نمودار|داده|فراوانی").containsMatchIn(text)) out.add(MathKind.STATISTICS)
        if (Regex("مجموعه|اجتماع|اشتراک|ون").containsMatchIn(text)) out.add(MathKind.SETS)
        return out.take(3)
    }

    // ───────── خودکار ─────────

    private val year = Regex("[۰-۹0-9]{3,4}")

    private fun clip(s: String, n: Int): String {
        val t = s.replace('\n', ' ').trim()
        return if (t.length <= n) t else t.substring(0, n).trimEnd() + "…"
    }

    private fun autoCard(lesson: ZeroLesson, subject: String): BeginnerStep {
        val texts = lesson.keyPoints + lesson.steps.map { it.title }
        if (subject == "history" || subject == "social_identity") {
            val events = texts.mapNotNull { t -> year.find(t)?.let { it.value to clip(t, 46) } }.distinctBy { it.first }.take(6)
            if (events.size >= 2) return BeginnerStep("خط زمان این درس", "سال‌ها از متن خود درس", listOf(DTimeline("به ترتیب متن درس", events)))
        }
        val glossary = lesson.glossary.filter { it.term.isNotBlank() && it.meaning.isNotBlank() }.take(6).map { clip(it.term, 24) to clip(it.meaning, 40) }
        if (glossary.size >= 2) return BeginnerStep("نقشهٔ مفهومی", "واژه‌های کلیدی همین درس", listOf(DConcept(clip(lesson.title, 40), glossary)))
        val points = lesson.keyPoints.filter { it.isNotBlank() }.take(5).map { clip(it, 28) to "" }
        if (points.size >= 2) return BeginnerStep("نقشهٔ مفهومی", "نکته‌های کلیدی همین درس", listOf(DConcept(clip(lesson.title, 40), points)))
        val steps = lesson.steps.map { it.title }.filter { it.isNotBlank() }.take(6).map { clip(it, 40) }
        return BeginnerStep("مسیر این درس", "گام‌ها به ترتیب", listOf(DFlow(clip(lesson.title, 40), steps.ifEmpty { listOf(clip(lesson.title, 40)) })))
    }

    /** شمارش پوشش برای گزارش (تست واحد آن را چاپ می‌کند). */
    data class Coverage(val total: Int, val hand: Int, val auto: Int, val beginner: Int, val flagged: Int, val recall: Int)

    fun coverage(lessons: List<ZeroLesson>, subjectFilter: ((String) -> Boolean)? = null): Coverage {
        var total = 0; var hand = 0; var auto = 0; var beginner = 0; var flagged = 0; var recall = 0
        for (l in lessons) {
            if (subjectFilter != null && !subjectFilter(l.normalizedSubjectId())) continue
            total++
            val p = build(l)
            if (p.hand) hand++ else auto++
            if (p.steps.any { s -> s.blocks.any { it is DKeyWord } }) beginner++
            if (memorizeStep(l, l.normalizedSubjectId()) != null) recall++
            if (p.flags.isNotEmpty()) flagged++
        }
        return Coverage(total, hand, auto, beginner, flagged, recall)
    }

    private fun Int.toFa(): String = toString().map { if (it in '0'..'9') '۰' + (it - '0') else it }.joinToString("")
}
