package com.example.ui.quiz

import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.KonkoorPastExamsArchive
import com.example.data.curriculum.QuizQuestionItem
import com.example.data.curriculum.WrittenContent
import com.example.data.exam.ExamCatalog1406
import com.example.data.exam.QuestionDisplayText
import com.example.ui.quiz.QuestionLayout.Item
import com.example.ui.quiz.QuestionLayout.Note
import com.example.ui.quiz.QuestionLayout.OptionArrangement
import com.example.ui.quiz.QuestionLayout.Text
import com.example.ui.quiz.QuestionLayout.Verse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * v78.2 «چیدمان دفترچهٔ کنکور»: تجزیهٔ نمایشی صورت سؤال (plain JVM، بدون Compose؛ دادهٔ سؤال‌ها دست نمی‌خورد).
 *  - نمونه‌های واقعی دفترچه (سؤال ۲۸ ادبیات ۱۴۰۴ تیر و …) به موردها و بیت‌ها شکسته می‌شوند.
 *  - «/» کسر، تاریخ و فرمول، «الف» داخل واژه، LaTeX و ترتیب به‌هم‌ریخته → همان پاراگراف (fallback).
 *  - روی همهٔ بانک‌ها: هیچ حرف/رقمی از متن گم یا جابه‌جا نمی‌شود، مصراع‌ها عدد و عملگر ندارند؛ آمار پوشش در
 *    build/qlayout/coverage.txt و نمونه‌ها برای بازبینی دستی.
 */
class QuestionLayoutTest {

    private fun p(s: String) = QuestionLayout.parse(s)

    // ───────── real booklet samples ─────────

    private val q28 = "در کدام ابیات شاخص‌ترین درونمایه‌های شعر عصر بیداری مشهود است؟ الف: یک روز بود مرز وطن کاغذین حصار / امروز مرزها همه رویینه‌پیکر است؛ ب: سعی فرما تا به قانون افکنی بنیان کار / شه که از قانون بپیچد سر سزای کیفر است؛ ج: جز به فنا چهر جان نبینی از یراک / جان تو زندانی است و جسم تو زندان؛ د: صدف خانه است و صاحب‌خانه غواص / تو در وی گوهر یکتایی ای زن؛ هـ: کوه از درخت گویی مردی مبارز است / پرهای گونه‌گون زده چون جنگیان به خود."

    @Test
    fun q28_persianVerses_stemThenFiveLabelledVerses() {
        val r = p(q28)
        assertTrue(r.structured)
        assertEquals(Text("در کدام ابیات شاخص‌ترین درونمایه‌های شعر عصر بیداری مشهود است؟"), r.blocks[0])
        val items = r.blocks.filterIsInstance<Item>()
        assertEquals(listOf("الف)", "ب)", "ج)", "د)", "هـ)"), items.map { it.label })
        items.forEach { assertTrue(it.body.single() is Verse) }
        assertEquals(listOf("یک روز بود مرز وطن کاغذین حصار", "امروز مرزها همه رویینه‌پیکر است"), (items[0].body[0] as Verse).hemistichs)
        assertEquals(listOf("کوه از درخت گویی مردی مبارز است", "پرهای گونه‌گون زده چون جنگیان به خود"), (items[4].body[0] as Verse).hemistichs)
    }

    @Test
    fun q28_fromTheRealBank_isStructured() {
        val q = ExamCatalog1406.allRealPapers.flatMap { it.questions }.firstOrNull { it.id == "q_real_1404_tir_fonoon_28" }
        assertNotNull("Q28 1404 tir must exist", q)
        val r = p(QuestionDisplayText.forQuestion(q!!.id, q.questionText).text)
        assertEquals(5, r.itemCount)
        assertTrue(r.hasVerse)
    }

    @Test
    fun parenthesisedNumbers_verseOptionsInStem() {
        val r = p("کدام بیت فاقد مجاز است؟ (۱) مکش سر از خط فرمان که گردون بلنداختر / ندارد فرصت خاریدن سر از سجود اینجا؛ (۲) زبان تا بود گویا تیغ می‌بارید بر فرقم / جهان دارالامان شد تا زبان در کام دزدیدم؛ (۳) دست چنار هرگز بی‌زر برون نیامد / ابر ار به یاد دستت بارد ز آسمان نم")
        assertEquals(listOf("۱)", "۲)", "۳)"), r.blocks.filterIsInstance<Item>().map { it.label })
        assertTrue(r.blocks.filterIsInstance<Item>().all { it.body.single() is Verse })
    }

    @Test
    fun singleQuotedVerse_afterStem() {
        val r = p("مفهوم کدام بیت با بیت زیر یکسان است؟ «گر تیغ پر کشد که محبان همی زنم / اول کسی که الف محبت زند منم»")
        assertEquals(2, r.blocks.size)
        assertEquals(Verse(listOf("گر تیغ پر کشد که محبان همی زنم", "اول کسی که الف محبت زند منم")), r.blocks[1])
    }

    @Test
    fun verseInsideSentence_andDoubleSlash_andColon() {
        val r = p("در بیت «سعدیا گر بکند سیل فنا خانه عمر // دل قوی دار که بنیاد بقا محکم از اوست»:\nالف) دو اضافه تشبیهی بیابید.\nب) نقش دستوری «سعدیا» را بنویسید.")
        assertEquals(Text("در بیت:"), r.blocks[0])
        assertTrue(r.blocks[1] is Verse)
        assertEquals(listOf("الف)", "ب)"), r.blocks.filterIsInstance<Item>().map { it.label })
    }

    @Test
    fun multiLineQuotedVerses_andRubai() {
        val r = p("کدام مورد را نمی‌توان از ویژگی‌های ابیات زیر دانست؟\n«کبک موری خورد و باز آمد قصاص از کبک خواست / پس عقابی رفت و با باز آن عمل بنیاد کرد\nتیر، صیادی برو انداخت جانش کرد قبض / دور گردون هم برآرد روزی از صیاد گرد»")
        assertEquals(4, (r.blocks[1] as Verse).hemistichs.size)
        val rubai = p("رباعی زیر «فاقد» کدام اختیار شاعری است؟ «مردان رهش میل به هستی نکنند / خودبینی و خویشتن‌پرستی نکنند / آنجا که مجردان حق می‌نوشند / خمخانه تهی کنند و مستی نکنند»")
        assertEquals(4, (rubai.blocks.last() as Verse).hemistichs.size)
    }

    @Test
    fun verseItem_withTrailingNote() {
        val r = p("آرایه‌های کدام ابیات درست آمده است؟\nالف: پای آن نیست کسی را که به کوی تو رسد / بر سر کوی تو این طایفه بی‌پایانند (مجاز، ایهام)\nب: شمع را زان رو خوش افتاده است این خود سوختن / کز فنای تن هوای او همه جان گشتن است (استعاره، حسن تعلیل)")
        val a = r.blocks.filterIsInstance<Item>()[0]
        assertTrue(a.body[0] is Verse)
        assertEquals(Note("(مجاز، ایهام)"), a.body[1])
    }

    @Test
    fun proseItems_dashAndParen_andAlphabeticOrder() {
        val dash = p("کدام‌یک به وظایف دولت اشاره دارد؟\nالف ـ تأیید کیفیت محصولات\nب ـ ارائهٔ کالای عمومی\nج ـ تعریف حقوق مالکیت")
        assertEquals(listOf("الف)", "ب)", "ج)"), dash.blocks.filterIsInstance<Item>().map { it.label })
        val alpha = p("نقش تبعی واژه‌ها را بنویسید: الف) علی و «حسن» رفتند. ب) «بخوان، بخوان» که دانایی توانایی است. پ) سعدی، «شاعر بزرگ شیراز»، گلستان را نوشت.")
        assertEquals(listOf("الف)", "ب)", "پ)"), alpha.blocks.filterIsInstance<Item>().map { it.label })
        val roman = p("کدام عبارت‌ها درست‌اند؟ I) انسان موجودی اجتماعی است II) فرهنگ آموختنی است III) هویت ثابت است")
        assertEquals(listOf("I)", "II)", "III)"), roman.blocks.filterIsInstance<Item>().map { it.label })
    }

    @Test
    fun englishNumberedLines() {
        val r = p("Complete with past continuous or simple past:\n1) I .......... (read) a book when the phone .......... (ring).\n2) While my mother .......... (cook), my father .......... (watch) TV.")
        assertEquals(listOf("۱)", "۲)"), r.blocks.filterIsInstance<Item>().map { it.label })
        val dots = p("Combine each pair:\n1. The man is my uncle. He is talking.\n2. I bought a dictionary. It has many words.")
        assertEquals(2, dots.itemCount)
    }

    @Test
    fun slashList_afterQuestionMark() {
        val r = p("به‌ترتیب، هریک از موارد زیر، نتیجهٔ کدام بحران است؟ تأمین رفاه کارگران و اقشار ضعیف / به سخره گرفتن فیلسوفان مدافع نوانخانه‌ها / جنبش وال استریت")
        assertEquals(3, r.itemCount)
        assertTrue(r.blocks.filterIsInstance<Item>().all { it.label == "•" })
    }

    @Test
    fun twoQuotedVerses_andQuestionSlashList() {
        val r = p("همهٔ موارد در ابیات زیر «کاملاً» یافت می‌شود؛ به‌جز: «علاج واقعه پیش از وقوع باید کرد / دریغ سود ندارد چو رفت کار از دست» و «به روزگار سلامت سلاح جنگ بساز / وگرنه سیل چو برخاست پل نشاید بست»")
        assertEquals(2, r.blocks.count { it is Verse })
        val soc = p("پاسخ سؤال‌های زیر به ترتیب کدام است؟ وقتی فردی به دیگری مهر می‌ورزد از چه جهانی وارد می‌شود؟ / به چه دلیل مبادلات تجاری نامتعادل می‌شود؟ / چه عاملی موجب شد؟")
        assertEquals(Text("پاسخ سؤال‌های زیر به ترتیب کدام است؟"), soc.blocks[0])
        assertEquals(3, soc.itemCount)
    }

    // ───────── conservative fallbacks ─────────

    @Test
    fun fractionsDatesFormulas_areNotVerses() {
        listOf(
            "حاصل ۳ / ۴ + ۱ / ۴ کدام است؟",
            "در تاریخ ۱۴۰۴ / ۰۲ / ۱۲ کدام رویداد رخ داد؟",
            "در تساوی 7³ = ((2x)⁵ × 21³) / (15³ × 5²)، مقدار x کدام است؟",
            "سرعت ۳۶ km / h برابر چند متر بر ثانیه است؟",
            "مقدار \\(\\frac{a}{b}\\) / 2 برای a = 4 کدام است؟",
            "در جدول زیر (سطرها با / جدا شده‌اند) به جای «؟» چه می‌آید؟  ■ ؟ ▲ / ● ▲ ■ / ▲ ■ ●",
            "فعل امرِ مخاطب مفرد مذکر از «قالَ / یَقولُ» کدام است؟",
        ).forEach { s -> assertFalse("should fall back: $s", p(s).structured) }
    }

    @Test
    fun alefInsideWords_andSingleLabel_andOutOfOrder_fallBack() {
        assertFalse(p("مختلف‌ترین الفاظ در کدام گزینه آمده است؟ الف‌ها را بشمارید.").structured)
        assertFalse(p("کدام گزینه دربارهٔ بند الف: مادهٔ ۱۲ درست است؟").structured)
        assertFalse(p("در کدام مورد زمان رویدادها درست مقایسه شده است؟\n ب) تسلط فیلیپ دوم بر یونان الف) تشکیل سلسله موریا\n د) ورود طوایف بیابانگرد ج) ورود آریاییها به هند").structured)
        assertFalse(p("تابع f(1) = 2) و g(2) = 3) کدام است؟").structured)
        assertFalse(p("مجموع ریشه‌های معادله (2x − 1) بر (x + 2) منهای (x − 3) بر (x − 2) برابر ۲/۳ کدام است؟").structured)
        assertEquals(0, p("جدول را کامل کنید: ویژگی «تغییر ساختار سیاسی» (الف) — نمونهٔ تاریخی «جنبش تنباکو» (ب) — ویژگی «همکاری» (ج)").itemCount)
        assertFalse(p("مفهوم کدام ابیات یکسان است؟\n به سریر خسروان بر چو تو تاجور نیاید الف: به مصاف سرکشان در چو تو تیغ زن نخیزد\n شعله را زود نشانند ب: سرکشان را فکند").structured)
        assertFalse(p("کدام مورد عبارت زیر را کامل می‌کند؟\n«توده هوای،........اگرچه وارد ایران می‌شوند اما،......شرایط بارش را در\nبخشی از کشور فراهم می‌کند»").hasVerse)
    }

    @Test
    fun arabicHarakat_andMath_keptExactly() {
        val ar = "عَيِّنِ الصَّحيحَ فِي التَّرجَمَةِ: «إِنَّ اللهَ لا يُغَيِّرُ ما بِقَومٍ حَتّى يُغَيِّرُوا ما بِأَنفُسِهِم»"
        val r = p(ar)
        assertEquals(ar, r.blocks.joinToString("") { (it as Text).text })
        val math = "اگر \\(x^{2} - 5x + 6 = 0\\) باشد، الف) مجموع ریشه‌ها ب) حاصل‌ضرب ریشه‌ها را بیابید."
        val m = p(math)
        assertEquals(listOf("الف)", "ب)"), m.blocks.filterIsInstance<Item>().map { it.label })
        assertTrue((m.blocks[0] as Text).text.contains("\\(x^{2} - 5x + 6 = 0\\)"))
    }

    @Test
    fun optionVerses_andArrangement() {
        assertNotNull(QuestionLayout.verseOf("تا ز آفتاب رویت یک ذره تافت در دل / چون ذره نیست دل را امکان آرمیدن"))
        assertNull(QuestionLayout.verseOf("۳ / ۴"))
        assertNull(QuestionLayout.verseOf("«الف» – «ب» – «د»"))
        // 320 px wide, gap 8: four short → one row, medium → 2×2, long/verse → stacked
        assertEquals(OptionArrangement.ROW, QuestionLayout.arrange(listOf(20f, 18f, 22f, 20f), 320f, 8f, 60f, 40f))
        assertEquals(OptionArrangement.GRID2, QuestionLayout.arrange(listOf(70f, 80f, 60f, 75f), 320f, 8f, 60f, 40f))
        assertEquals(OptionArrangement.STACKED, QuestionLayout.arrange(listOf(70f, 300f, 60f, 75f), 320f, 8f, 60f, 40f))
        assertEquals(OptionArrangement.STACKED, QuestionLayout.arrange(listOf(20f, null, 20f, 20f), 320f, 8f, 60f, 40f))
        assertNull(QuestionLayout.measurableOption("نام شکر نبرم پیش عقیق تو که خسرو / تلخ‌کامی نچشد تا لب شیرین تو دارد"))
    }

    // ───────── whole bank: coverage + invariants ─────────

    private val bank: List<QuizQuestionItem> by lazy {
        val past = runCatching { (KonkoorPastExamsArchive.examPapers + KonkoorPastExamsArchive.standaloneYearlyAllSubjectsPapers).flatMap { it.questions } }.getOrDefault(emptyList())
        val lessonBank = runCatching { FlashcardAndQuizBank.quizQuestions }.getOrDefault(emptyList())
        (ExamCatalog1406.allRealPapers.flatMap { it.questions } + past + WrittenContent.allWrittenQuestions + lessonBank)
            .distinctBy { it.questionText }
    }

    /** حروف و رقم‌ها به ترتیب (بدون فاصله، نشانه، کشیده و نیم‌فاصله). */
    private fun letters(s: String) = s.filter { (it.isLetterOrDigit() || it.isSurrogate()) && it != 'ـ' }

    private fun flatten(blocks: List<QuestionLayout.Block>): String = blocks.joinToString("") { b ->
        when (b) {
            is Text -> b.text
            is Verse -> b.hemistichs.joinToString("")
            is Note -> b.text
            is Item -> b.label + flatten(b.body)
        }
    }

    /** برچسب نمایشی («۱)») ممکن است رقم لاتین متن («1)») را فارسی کند؛ مقایسه با رقم یکسان. */
    private fun digitsToLatin(s: String) = s.map { c -> val i = "۰۱۲۳۴۵۶۷۸۹".indexOf(c); if (i >= 0) '0' + i else c }.joinToString("")

    @Test
    fun wholeBank_noTextLost_versesClean_coverageReport() {
        val problems = ArrayList<String>()
        var structured = 0; var withVerse = 0; var withItems = 0
        val bySubject = HashMap<String, IntArray>()
        val fallbackSuspects = ArrayList<String>()
        val sampleStructured = ArrayList<String>()
        for (q in bank) {
            val text = QuestionDisplayText.forQuestion(q.id, q.questionText).text
            val r = p(text)
            val counts = bySubject.getOrPut(q.subjectId) { IntArray(2) }
            counts[0]++
            if (r.structured) {
                structured++; counts[1]++
                if (r.hasVerse) withVerse++
                if (r.itemCount > 0) withItems++
                if (digitsToLatin(letters(flatten(r.blocks))) != digitsToLatin(letters(text))) problems += "TEXT CHANGED ${q.id}: ${text.take(120)}"
                fun checkVerses(bs: List<QuestionLayout.Block>) {
                    bs.forEach { b ->
                        if (b is Verse) b.hemistichs.forEach { h -> if (h.any { it.isDigit() || it in "=+×÷\\" }) problems += "BAD HEMISTICH ${q.id}: $h" }
                        if (b is Item) checkVerses(b.body)
                    }
                }
                checkVerses(r.blocks)
                if (sampleStructured.size < 400 && (q.id.hashCode() and 7) == 0) sampleStructured += "${q.id}\n  ${text.take(300).replace('\n', '⏎')}\n" + r.blocks.joinToString("\n") { "    " + it.toString().take(220) }
            } else if (Regex("\\s/{1,2}\\s").containsMatchIn(text) || Regex("(^|\\s)ب\\s?[):ـ-]").containsMatchIn(text)) {
                fallbackSuspects += "${q.id}: ${text.take(220).replace('\n', '⏎')}"
            }
        }
        // stratified sample ≥ 200 across subjects (same parser, report only)
        val sample = bank.groupBy { it.subjectId }.values.flatMap { it.shuffled(java.util.Random(782)).take(25) }
        val sampleStructuredCount = sample.count { p(QuestionDisplayText.forQuestion(it.id, it.questionText).text).structured }
        val report = buildString {
            appendLine("QLAYOUT_COVERAGE questions=${bank.size} structured=$structured fallback=${bank.size - structured} withItems=$withItems withVerse=$withVerse")
            appendLine("QLAYOUT_SAMPLE size=${sample.size} subjects=${sample.map { it.subjectId }.distinct().size} structured=$sampleStructuredCount fallback=${sample.size - sampleStructuredCount}")
            bySubject.entries.sortedByDescending { it.value[0] }.forEach { (s, c) -> appendLine("  $s total=${c[0]} structured=${c[1]}") }
            appendLine("FALLBACK_WITH_SLASH_OR_B=${fallbackSuspects.size}")
            fallbackSuspects.take(120).forEach { appendLine("  $it") }
            appendLine("STRUCTURED_SAMPLES")
            sampleStructured.forEach { appendLine(it) }
        }
        println(report.lineSequence().take(40).joinToString("\n"))
        runCatching { File(System.getProperty("user.dir"), "build/qlayout").apply { mkdirs() }.resolve("coverage.txt").writeText(report) }
        assertTrue("bank too small: ${bank.size}", bank.size >= 200)
        assertTrue("sample must be ≥ 200 questions across subjects: ${sample.size}", sample.size >= 200)
        assertTrue("expected many structured questions, got $structured", structured >= 300)
        assertTrue(problems.take(30).joinToString("\n"), problems.isEmpty())
    }
}
