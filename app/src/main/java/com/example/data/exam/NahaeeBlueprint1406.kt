package com.example.data.exam

/**
 * بارم‌بندی رسمی امتحان نهایی پایهٔ دوازدهم انسانی (آزمون نوبت دوم، شهریور و دی).
 *
 * منبع: «راهنمای عمل ارزشیابی — دورهٔ دوم متوسطه نظری، پایهٔ دوازدهم»، دفتر برنامه‌ریزی و تألیف
 * کتاب‌های درسی ابتدایی و متوسطه نظری، سال تحصیلی ۱۴۰۵-۱۴۰۴ (چاپ سوم ۱۴۰۴):
 * https://www.oerp.ir/Portals/0/News/راهنمای عمل ارزشيابی پايه دوازدهم نظری.pdf
 * (صفحهٔ معرفی: https://www.oerp.ir/برنامه-درسی/راهنمای-عمل-ارزشیابی)
 * شمارهٔ صفحهٔ PDF هر جدول کنار درس آمده است. هر مقدار از تصویر جدول همان صفحه خوانده شد.
 */
object NahaeeBlueprint1406 {

    data class Item(val part: String, val score: Double)

    data class SubjectBlueprint(
        val key: String,
        val title: String,
        val book: String,
        val items: List<Item>,
        val pdfPages: String,
        /** اگر جمع بارم‌ها با ۲۰ نخواند یا جدول کامل خوانده نشد، اینجا توضیح داده می‌شود. */
        val verifyNote: String? = null,
        val minutes: Int = 120
    ) {
        val total: Double get() = items.sumOf { it.score }
        val isVerified: Boolean get() = verifyNote == null && kotlin.math.abs(total - 20.0) < 0.001
    }

    const val SOURCE_URL =
        "https://www.oerp.ir/Portals/0/News/%D8%B1%D8%A7%D9%87%D9%86%D9%85%D8%A7%DB%8C%20%D8%B9%D9%85%D9%84%20%D8%A7%D8%B1%D8%B2%D8%B4%D9%8A%D8%A7%D8%A8%DB%8C%20%D9%BE%D8%A7%D9%8A%D9%87%20%D8%AF%D9%88%D8%A7%D8%B2%D8%AF%D9%87%D9%85%20%D9%86%D8%B8%D8%B1%DB%8C.pdf"

    val subjects: List<SubjectBlueprint> = listOf(
        SubjectBlueprint(
            key = "sociology", title = "جامعه‌شناسی (۳)", book = "جامعه‌شناسی ۳ — پایهٔ دوازدهم",
            items = (1..5).map { Item("درس ${faNum(it)}", 1.5) } + (6..10).map { Item("درس ${faNum(it)}", 2.5) },
            pdfPages = "۱۹۳ تا ۲۰۵"
        ),
        SubjectBlueprint(
            key = "philosophy", title = "فلسفه (۲)", book = "فلسفه — پایهٔ دوازدهم",
            items = listOf(1.25, 1.0, 2.0, 1.0, 1.5, 1.75, 2.5, 2.5, 1.25, 2.0, 2.0, 1.25)
                .mapIndexed { i, s -> Item("درس ${faNum(i + 1)}", s) },
            pdfPages = "۲۰۷ تا ۲۱۸"
        ),
        SubjectBlueprint(
            key = "geography", title = "جغرافیا (۳)", book = "جغرافیای ایران و جهان — پایهٔ دوازدهم",
            items = listOf(
                Item("درس ۱", 2.5), Item("درس ۲", 2.5), Item("مهارت (فصل ۱)", 1.0),
                Item("درس ۳", 2.0), Item("درس ۴", 2.5), Item("مهارت (فصل ۲)", 1.5),
                Item("درس ۵", 4.0), Item("درس ۶", 3.0), Item("مهارت (فصل ۳)", 1.0)
            ),
            pdfPages = "۱۵۷ تا ۱۶۱"
        ),
        SubjectBlueprint(
            key = "fonoon", title = "علوم و فنون ادبی (۳)", book = "علوم و فنون ادبی ۳",
            items = listOf(
                Item("مبانی تحلیل متن، تاریخ ادبیات و سبک‌شناسی", 4.0),
                Item("موسیقی شعر", 6.0),
                Item("زیبایی‌شناسی", 6.0),
                Item("نقد و تحلیل نظم و نثر", 4.0)
            ),
            pdfPages = "۳۸"
        ),
        SubjectBlueprint(
            key = "arabic", title = "عربی، زبان قرآن (۳) — انسانی", book = "عربی ۳ انسانی",
            items = listOf(
                Item("مهارت واژه‌شناسی", 3.0),
                Item("مهارت ترجمه به فارسی", 8.5),
                Item("مهارت شناخت و کاربرد قواعد", 7.0),
                Item("مهارت درک و فهم", 1.5)
            ),
            pdfPages = "۶۹ تا ۷۱",
            verifyNote = "سرجمع مهارت‌ها از جدول ص ۶۹–۷۱ با بازنشر salamsch.org هم‌خوان است؛ ریز بارم هر سطر در اپ نیامده."
        ),
        SubjectBlueprint(
            key = "history", title = "تاریخ (۳) — ایران و جهان معاصر", book = "تاریخ ۳ (۱۱۲۲۱۹)",
            items = listOf(
                Item("درس ۱ و ۲", 2.5), Item("درس ۳ و ۴", 2.5), Item("درس ۵ و ۶", 3.0),
                Item("درس ۷", 3.0), Item("درس ۸", 2.5), Item("درس ۹", 2.5),
                Item("درس ۱۰", 3.0), Item("درس ۱۱", 1.5), Item("درس ۱۲", 1.5)
            ),
            pdfPages = "۱۶۴ تا ۱۷۵",
            verifyNote = "جمع اعدادی که از جدول خوانده شد ۲۲ می‌شود نه ۲۰؛ تا بازخوانی دوباره «تأیید نشده» است."
        )
    )

    fun forKey(key: String): SubjectBlueprint? = subjects.firstOrNull { it.key == key }

    private fun faNum(n: Int): String = n.toString().map { c -> if (c in '0'..'9') '۰' + (c - '0') else c }.joinToString("")
}
