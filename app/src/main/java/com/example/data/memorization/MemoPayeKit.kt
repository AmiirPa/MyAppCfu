package com.example.data.memorization

/*
 * ابزار کوچک ساخت محتوای «حفظ‌کردنی‌های اول تا نهم» (cfu-memo-paye).
 *
 * همان [MemoBuilder] رسمی را می‌پیچد و فقط یک چیز اضافه می‌کند: «رمز یادسپاری» (mn).
 * رمز یادسپاری باید معنادار باشد: جملهٔ واقعی فارسی، داستانک یا نشانهٔ تصویری که به خودِ مطلب وصل است
 * (هرگز سرواژهٔ ساختگی یا حروف بی‌معنا).
 *
 * رمز در فیلد اختیاری [MemoEntry.mnemonic] می‌رود (کارت آن را با برچسب «رمز یادسپاری:» جدا نشان می‌دهد)؛
 * همهٔ رمزها جداگانه هم در [mnemonics] (کلید = شناسهٔ پایدار مورد) نگه داشته می‌شوند.
 * شناسه‌ها همان قاعدهٔ MemoBank را دارند: «کد کتاب-درس-ردیف»، فقط افزودنی.
 */
internal const val PAYE_MNEMONIC_LABEL = "رمز یادسپاری: "

internal class PayeBook(val entries: List<MemoEntry>, val mnemonics: Map<String, String>)

internal class PayeBuilder(book: MemoBook) {
    private val b = MemoBuilder(book)
    val mnemonics = LinkedHashMap<String, String>()

    fun lesson(no: Int, title: String, block: PayeBuilder.() -> Unit) {
        b.lesson(no, title) { this@PayeBuilder.block() }
    }

    private fun add(kind: MemoKind, title: String, body: String, example: String, figure: MemoFigure?, arabic: Boolean, mn: String) {
        b.item(kind, title, body, example, figure, arabic = arabic, mnemonic = mn)
        if (mn.isNotBlank()) mnemonics[b.out.last().id] = mn
    }

    fun rule(title: String, body: String, example: String = "", figure: MemoFigure? = null, mn: String = "", arabic: Boolean = false) = add(MemoKind.RULE, title, body, example, figure, arabic, mn)
    fun def(title: String, body: String, example: String = "", figure: MemoFigure? = null, mn: String = "") = add(MemoKind.DEFINITION, title, body, example, figure, false, mn)
    fun formula(title: String, body: String, example: String = "", figure: MemoFigure? = null, mn: String = "") = add(MemoKind.FORMULA, title, body, example, figure, false, mn)
    fun list(title: String, body: String, example: String = "", figure: MemoFigure? = null, mn: String = "") = add(MemoKind.LIST, title, body, example, figure, false, mn)
    fun date(title: String, body: String, example: String = "", figure: MemoFigure? = null, mn: String = "") = add(MemoKind.DATE, title, body, example, figure, false, mn)
    fun words(title: String, body: String, example: String = "", figure: MemoFigure? = null, mn: String = "", arabic: Boolean = false) = add(MemoKind.WORDS, title, body, example, figure, arabic, mn)
    fun verse(title: String, body: String, example: String = "", figure: MemoFigure? = null, mn: String = "") = add(MemoKind.VERSE, title, body, example, figure, true, mn)

    fun build() = PayeBook(b.out.toList(), mnemonics.toMap())
}

internal fun payeBook(book: MemoBook, block: PayeBuilder.() -> Unit): PayeBook = PayeBuilder(book).apply(block).build()

/** کتاب‌های رسمی دورهٔ اول و دوم (کدهای واقعی chap.sch.ir، چاپ ۱۴۰۵ برای ۱۴۰۵–۱۴۰۶). */
internal object PayeBooks {
    private const val EB = "ابتدایی"
    private const val MA = "متوسطه اول"
    private val gName = listOf("", "اول", "دوم", "سوم", "چهارم", "پنجم", "ششم", "هفتم", "هشتم", "نهم")

    private fun bk(code: String, grade: Int, subject: String, name: String, short: String) =
        MemoBook(code, "$name ${gName[grade]}", grade, subject, if (grade <= 6) EB else MA, "$short ${MemoFig.fa(grade)}")

    fun math(g: Int) = bk("${g}05", g, "math", "ریاضی", "ریاضی")
    fun farsi(g: Int) = bk("${g}03", g, "farsi", "فارسی", "فارسی")
    fun negaresh(g: Int) = bk("${g}04", g, "negaresh", "نگارش", "نگارش")
    fun science(g: Int) = bk("${g}06", g, "science", "علوم تجربی", "علوم")
    fun social(g: Int) = bk("${g}07", g, "social_studies", "مطالعات اجتماعی", "مطالعات")
    fun quran(g: Int) = bk("${g}01", g, "quran", "آموزش قرآن", "قرآن")
    fun hedyeh(g: Int) = bk("${g}02", g, "hedyeh", "هدیه‌های آسمان", "هدیه‌ها")
    fun payam(g: Int) = bk("${g}02", g, "payam", "پیام‌های آسمان", "پیام‌ها")
    fun arabic(g: Int) = bk("${g}09", g, "arabic", "عربی، زبان قرآن", "عربی")
    fun english(g: Int) = MemoBook("${g}10", "انگلیسی ${gName[g]} (Prospect ${g - 6})", g, "english", MA, "Prospect ${g - 6}")
}
