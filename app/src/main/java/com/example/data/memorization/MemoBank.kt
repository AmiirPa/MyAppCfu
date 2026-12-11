package com.example.data.memorization

/*
 * «دفترچهٔ حفظی کتاب‌محور» — هر مورد دقیقاً مطابق یک کتاب رسمی (چاپ ۱۴۰۵ برای سال تحصیلی ۱۴۰۵–۱۴۰۶)
 * با کد کتاب، پایه، شمارهٔ درس، نوع و شکل اختیاری. افزودن محتوا:
 *   ۱) یک object : MemoEntrySet در فایل جدید خودتان (مثلاً MemoPaye7Science.kt) بسازید؛
 *   ۲) یک خط به [MemoBank.sets] اضافه کنید (هر خط جدا تا ادغام شاخه‌ها بی‌تداخل باشد).
 * شناسه‌ها ([MemoEntry.id]) پایدارند: هرگز تغییر نام یا حذف نشوند (وضعیت «حفظ شد» به آن‌ها بسته است).
 * قالب پیشنهادی شناسه: «<کد کتاب>-<شمارهٔ درس دو رقمی>-<ردیف>» مثل "112207-03-02".
 */

data class MemoBook(
    /** کد رسمی کتاب در chap.sch.ir، مثل "112207". */
    val code: String,
    /** عنوان رسمی کتاب، مثل «عربی، زبان قرآن (۳)». */
    val title: String,
    /** پایه ۱ تا ۱۲ (۰ = منابع فرهنگیان/بدون پایه). */
    val grade: Int,
    /** شناسهٔ درس در SubjectCatalog (مثل "arabic"). */
    val subjectId: String,
    /** رشته/دوره: «انسانی»، «عمومی»، «ابتدایی»، «متوسطه اول»، «فرهنگیان». */
    val track: String = "انسانی",
    /** نام کوتاه برای تراشه‌ها، مثل «عربی ۳». */
    val shortTitle: String = title
)

data class MemoEntry(
    /** شناسهٔ پایدار و یکتا در کل برنامه. */
    val id: String,
    val book: MemoBook,
    /** شمارهٔ درس/فصل در کتاب (۰ = کل کتاب). */
    val lesson: Int,
    val lessonTitle: String = "",
    val kind: MemoKind,
    /** روی کارت (سؤال خودآزمایی). */
    val title: String,
    /** پشت کارت (پاسخ / متن کامل قاعده). */
    val body: String,
    /** مثال کتاب یا مثال حل‌شده (اختیاری). */
    val example: String = "",
    val figure: MemoFigure? = null,
    /** نشانی صفحه یا بخش کتاب (اختیاری)، مثل «ص ۲۳» یا «قواعد درس ۲». */
    val ref: String = "",
    /** متن عربی است (برای قلم نسخ). */
    val arabic: Boolean = false,
    /** رمز یادسپاری معنادار (جملهٔ واقعی فارسی، داستان کوتاه یا نشانه → واقعیت)؛ اختیاری. هرگز سرواژهٔ ساختگی. */
    val mnemonic: String = ""
) {
    val grade: Int get() = book.grade
    val storeKey: String get() = "memo:$id"
}

interface MemoEntrySet {
    val entries: List<MemoEntry>
}

object MemoBank {

    /** مجموعه‌ها — برای افزودن فقط یک خط زیر خط راهنما. */
    private val sets: List<MemoEntrySet> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        listOf(
            // ── دهم تا دوازدهم انسانی (cfu-memo-hi) ──
            MemoArabic1406,
            MemoFonoon1406,
            MemoFarsi1406,
            MemoLogicPhilosophy1406,
            MemoEconomics1406,
            MemoMath1406,
            MemoHistory1406,
            MemoGeography1406,
            MemoSociology1406,
            MemoPsychology1406,
            MemoDini1406,
            MemoEnglish1406,
            // ── دروس اختصاصی امتحان نهایی و منابع دانشگاه فرهنگیان ──
            MemoFinalAndFarhangian1406,
            // ── اول تا نهم (cfu-memo-paye): خط مجموعهٔ خودتان را زیر همین خط اضافه کنید ──
            MemoPaye7Math,
            MemoPaye8Math,
            MemoPaye9Math,
            MemoPaye7Farsi,
            MemoPaye8Farsi,
            MemoPaye9Farsi,
            MemoPaye7to9Negaresh,
        )
    }

    val all: List<MemoEntry> by lazy(LazyThreadSafetyMode.PUBLICATION) { sets.flatMap { it.entries } }

    val byId: Map<String, MemoEntry> by lazy(LazyThreadSafetyMode.PUBLICATION) { all.associateBy { it.id } }

    /** کتاب‌ها به ترتیب پایه و کد. */
    val books: List<MemoBook> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        all.map { it.book }.distinctBy { it.code }.sortedWith(compareBy({ it.grade }, { it.code }))
    }

    val byBook: Map<String, List<MemoEntry>> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        all.groupBy { it.book.code }.mapValues { (_, v) -> v.sortedWith(compareBy({ it.lesson })) }
    }

    fun forSubject(subjectId: String): List<MemoEntry> = all.filter { it.book.subjectId == subjectId }

    fun grades(): List<Int> = books.map { it.grade }.distinct().sorted()

    /** جستجو بی‌حساس به ی/ي، ک/ك، نیم‌فاصله و حرکات. */
    fun normalize(s: String): String = buildString(s.length) {
        for (c in s) {
            when (c) {
                'ي', 'ى' -> append('ی')
                'ك' -> append('ک')
                'ة' -> append('ه')
                'أ', 'إ', 'آ', 'ٱ' -> append('ا')
                'ؤ' -> append('و')
                '\u200c', '\u200f', '\u200e', 'ـ' -> append(' ')
                in '\u064B'..'\u0652', '\u0670' -> {}
                else -> append(c.lowercaseChar())
            }
        }
    }.replace(Regex("\\s+"), " ").trim()

    fun matches(e: MemoEntry, query: String): Boolean {
        if (query.isBlank()) return true
        val q = normalize(query)
        return q.split(' ').all { term ->
            normalize(e.title).contains(term) || normalize(e.body).contains(term) || normalize(e.example).contains(term) ||
                normalize(e.lessonTitle).contains(term) || normalize(e.book.shortTitle).contains(term) ||
                normalize(e.mnemonic).contains(term)
        }
    }

    fun filter(
        query: String = "",
        grade: Int? = null,
        bookCode: String? = null,
        lesson: Int? = null,
        kind: MemoKind? = null,
        onlyWithFigure: Boolean = false
    ): List<MemoEntry> = all.filter { e ->
        (grade == null || e.grade == grade) &&
            (bookCode == null || e.book.code == bookCode) &&
            (lesson == null || e.lesson == lesson) &&
            (kind == null || e.kind == kind) &&
            (!onlyWithFigure || e.figure != null) &&
            matches(e, query)
    }

    fun gradeLabel(g: Int): String = when (g) {
        0 -> "فرهنگیان"
        1 -> "اول"; 2 -> "دوم"; 3 -> "سوم"; 4 -> "چهارم"; 5 -> "پنجم"; 6 -> "ششم"
        7 -> "هفتم"; 8 -> "هشتم"; 9 -> "نهم"; 10 -> "دهم"; 11 -> "یازدهم"; 12 -> "دوازدهم"
        else -> MemoFig.fa(g)
    }
}

/** سازندهٔ کوتاه برای فایل‌های محتوا. */
class MemoBuilder(private val book: MemoBook) {
    val out = ArrayList<MemoEntry>()
    private var lesson = 0
    private var lessonTitle = ""
    private var counter = 0

    fun lesson(no: Int, title: String, block: MemoBuilder.() -> Unit) {
        lesson = no; lessonTitle = title; counter = 0
        block()
    }

    /** شناسه = کد-درس-ردیف؛ [n] را فقط وقتی بدهید که بخواهید ردیف را ثابت نگه دارید. */
    fun item(
        kind: MemoKind,
        title: String,
        body: String,
        example: String = "",
        figure: MemoFigure? = null,
        ref: String = "",
        arabic: Boolean = false,
        n: Int? = null,
        mnemonic: String = ""
    ) {
        counter = n ?: (counter + 1)
        val id = "${book.code}-${lesson.toString().padStart(2, '0')}-${counter.toString().padStart(2, '0')}"
        out += MemoEntry(id, book, lesson, lessonTitle, kind, title, body, example, figure, ref, arabic, mnemonic)
    }

    fun rule(title: String, body: String, example: String = "", figure: MemoFigure? = null, arabic: Boolean = false, mnemonic: String = "") = item(MemoKind.RULE, title, body, example, figure, arabic = arabic, mnemonic = mnemonic)
    fun def(title: String, body: String, example: String = "", figure: MemoFigure? = null, mnemonic: String = "") = item(MemoKind.DEFINITION, title, body, example, figure, mnemonic = mnemonic)
    fun formula(title: String, body: String, example: String = "", figure: MemoFigure? = null, mnemonic: String = "") = item(MemoKind.FORMULA, title, body, example, figure, mnemonic = mnemonic)
    fun list(title: String, body: String, example: String = "", figure: MemoFigure? = null, mnemonic: String = "") = item(MemoKind.LIST, title, body, example, figure, mnemonic = mnemonic)
    fun date(title: String, body: String, example: String = "", figure: MemoFigure? = null, mnemonic: String = "") = item(MemoKind.DATE, title, body, example, figure, mnemonic = mnemonic)
    fun words(title: String, body: String, example: String = "", figure: MemoFigure? = null, arabic: Boolean = false, mnemonic: String = "") = item(MemoKind.WORDS, title, body, example, figure, arabic = arabic, mnemonic = mnemonic)
    fun meter(title: String, body: String, example: String = "", figure: MemoFigure? = null, mnemonic: String = "") = item(MemoKind.METER, title, body, example, figure, mnemonic = mnemonic)
    fun verse(title: String, body: String, example: String = "", figure: MemoFigure? = null, mnemonic: String = "") = item(MemoKind.VERSE, title, body, example, figure, arabic = true, mnemonic = mnemonic)
}

fun memoBook(book: MemoBook, block: MemoBuilder.() -> Unit): List<MemoEntry> = MemoBuilder(book).apply(block).out
