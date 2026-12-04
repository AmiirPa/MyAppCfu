package com.example.data.exam

/**
 * ساختار رسمی دفترچه‌های آزمون اختصاصی (سراسری) گروه علوم انسانی و دفترچهٔ ویژهٔ فرهنگیان.
 *
 * منبع اصلی (دست اول): جدول روی جلد دفترچه‌های رسمی سازمان سنجش، نوبت اول ۱۴۰۴
 *   - دفترچه ۱ (کد کنترل 321A): ریاضی ۱–۲۰ (۳۰ دقیقه)، زبان و ادبیات فارسی ۲۱–۵۰ (۳۰ دقیقه)،
 *     علوم اجتماعی ۵۱–۶۵ و روان‌شناسی ۶۶–۸۰ (با هم ۲۵ دقیقه) — ۸۰ سؤال، ۸۵ دقیقه.
 *   - دفترچه ۲ (کد کنترل 322A): زبان عربی ۸۱–۱۰۰ (۲۰ دقیقه)، تاریخ ۱۰۱–۱۱۳ و جغرافیا ۱۱۴–۱۲۵
 *     (با هم ۲۰ دقیقه)، فلسفه و منطق ۱۲۶–۱۴۵ (۲۰ دقیقه)، اقتصاد ۱۴۶–۱۶۰ (۱۵ دقیقه) — ۸۰ سؤال، ۷۵ دقیقه.
 *   - هر دو جلد: «این آزمون نمره منفی دارد» و «استفاده از ماشین حساب ممنوع می‌باشد».
 *   https://dl.aligebra.com/PACKAGES/31/564/1.pdf  و  https://dl.aligebra.com/PACKAGES/31/564/2.pdf
 *   (صفحهٔ بازنشر: https://www.aligebra.com/konkur/ensani/dakhel-ordibehesht-1404/)
 * همین ساختار برای تیر ۱۴۰۴، مرداد ۱۴۰۵ و آزمون آزمایشی کانون/قلم‌چی ۱۴۰۴ هم در جلدها دیده شد.
 *
 * دروس عمومی (فارسی عمومی، عربی عمومی، دین و زندگی، زبان انگلیسی) از کنکور ۱۴۰۲ به بعد
 * در دفترچه‌ها نیستند و اثرشان فقط از راه سوابق تحصیلی (امتحان نهایی) است.
 *
 * دفترچهٔ ویژهٔ پذیرش دانشجو-معلم (کد 603A، سؤال ۱۶۱–۲۰۰): تعلیم و تربیت اسلامی ۲۰ سؤال (۲۰ دقیقه)
 * و هوش و استعداد معلمی ۲۰ سؤال (۴۰ دقیقه) — ۴۰ سؤال، ۶۰ دقیقه (برابر جلد دفترچهٔ ۱۴۰۴ و ۱۴۰۵
 * که در KonkoorRealFarhangian1406 ثبت شده است).
 */
object KonkoorExamBlueprint1406 {

    /** یک ماده امتحانی در دفترچه. [subjectIds] شناسه‌های subjectId سؤال‌های همین ماده در بانک اپ است. */
    data class Section(
        val title: String,
        val subjectIds: Set<String>,
        val from: Int,
        val to: Int,
        /** زمان رسمی این ماده یا گروه مواد؛ برای مواد هم‌گروه فقط روی اولی مقدار دارد و بقیه ۰. */
        val officialMinutes: Int,
        /** کلید درس برای نمایش درصد (یکسان با KONKOOR_SPECS در Konkoor1406TarazCalculator). */
        val scoreKey: String
    ) {
        val count: Int get() = to - from + 1
        fun contains(n: Int) = n in from..to
    }

    data class Booklet(
        val number: Int,
        val code: String,
        val title: String,
        val minutes: Int,
        val sections: List<Section>
    ) {
        val questionCount: Int get() = sections.sumOf { it.count }
        val firstNumber: Int get() = sections.first().from
        val lastNumber: Int get() = sections.last().to
        fun sectionFor(n: Int): Section? = sections.firstOrNull { it.contains(n) }
    }

    val BOOKLET_1 = Booklet(
        number = 1,
        code = "321A",
        title = "دفترچهٔ شمارهٔ ۱",
        minutes = 85,
        sections = listOf(
            Section("ریاضی", setOf("math"), 1, 20, 30, "math"),
            Section("زبان و ادبیات فارسی", setOf("fonoon", "arooz", "farsi"), 21, 50, 30, "fonoon"),
            Section("علوم اجتماعی", setOf("sociology"), 51, 65, 25, "sociology"),
            Section("روان‌شناسی", setOf("psychology"), 66, 80, 0, "psychology")
        )
    )

    val BOOKLET_2 = Booklet(
        number = 2,
        code = "322A",
        title = "دفترچهٔ شمارهٔ ۲",
        minutes = 75,
        sections = listOf(
            Section("زبان عربی", setOf("arabic"), 81, 100, 20, "arabic"),
            Section("تاریخ", setOf("history"), 101, 113, 20, "history"),
            Section("جغرافیا", setOf("geography"), 114, 125, 0, "geography"),
            Section("فلسفه و منطق", setOf("philosophy", "logic"), 126, 145, 20, "philosophy"),
            Section("اقتصاد", setOf("economics"), 146, 160, 15, "economics")
        )
    )

    val BOOKLET_FARHANGIAN = Booklet(
        number = 3,
        code = "603A",
        title = "دفترچهٔ ویژهٔ پذیرش دانشجو-معلم (فرهنگیان)",
        minutes = 60,
        sections = listOf(
            Section("تعلیم و تربیت اسلامی", setOf("farhangian"), 161, 180, 20, "farhangian_tt"),
            Section("هوش و استعداد معلمی", setOf("farhangian"), 181, 200, 40, "farhangian_iq")
        )
    )

    val ENSANI_BOOKLETS: List<Booklet> = listOf(BOOKLET_1, BOOKLET_2)

    /** نسبت نمرهٔ منفی: هر ۳ پاسخ غلط اثر ۱ پاسخ درست را از بین می‌برد. */
    const val WRONG_PENALTY_DIVISOR = 3

    const val SOURCE_NOTE =
        "ساختار برابر جلد دفترچه‌های رسمی سازمان سنجش (۳۲۱A، ۳۲۲A و ۶۰۳A، نوبت اول ۱۴۰۴)."
}
