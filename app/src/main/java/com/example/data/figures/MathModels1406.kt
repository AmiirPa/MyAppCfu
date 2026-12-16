package com.example.data.figures

import com.example.data.figures.MathModel.ArrayGrid
import com.example.data.figures.MathModel.AreaGrid
import com.example.data.figures.MathModel.BaseTen
import com.example.data.figures.MathModel.Beads
import com.example.data.figures.MathModel.EqualGroups
import com.example.data.figures.MathModel.FractionArea
import com.example.data.figures.MathModel.Fractions
import com.example.data.figures.MathModel.Grid100
import com.example.data.figures.MathModel.NumberLine
import com.example.data.figures.MathModel.PlaceChart
import com.example.data.figures.MathModel.Tape

/**
 * شکل‌های مدل ریاضی درس‌های «پایه از صفر» ریاضی (found1406-math-*) و دو درس ریاضی دوم دبستان.
 * هر شکل فقط عددهای جمله‌های [MathModelFigure.evidence] را نشان می‌دهد؛ آن جمله‌ها عینِ متن همان گام‌اند
 * (MathModelsSourceTest با متن غنی‌شدهٔ درس می‌سنجد). هیچ متن آموزشی تازه‌ای اینجا نیست.
 */
object MathModels1406 {

    private fun f(n: Int, d: Int, label: String? = null) = MmFrac(n, d, label)
    private fun b(h: Int, t: Int, o: Int) = MmBaseTenNumber(h, t, o)
    private val CIRCLE = MathModelKind.CIRCLE
    private val BAR = MathModelKind.BAR
    private val LINE = MathModelKind.FRACTION_LINE

    private const val M01 = "found1406-math-01-add-subtract"
    private const val M02 = "found1406-math-02-multiplication-fractions"
    private const val M03 = "found1406-math-03-division"
    private const val M04 = "found1406-math-04-negative-numbers"
    private const val M05 = "found1406-math-05-fractions-1"
    private const val M06 = "found1406-math-06-fractions-2"
    private const val M07 = "found1406-math-07-fractions-3"
    private const val M08 = "found1406-math-08-decimals-1"
    private const val M10 = "found1406-math-10-ratio-proportion"
    private const val M11 = "found1406-math-11-percent-1"
    private const val M12 = "found1406-math-12-percent-2"
    private const val M13 = "found1406-math-13-powers-roots"
    private const val E2_02 = "elem2-math-02-jam-tafrigh-doraghami"
    private const val E2_04 = "elem2-math-04-adad-se-raghami"

    val figures: List<MathModelFigure> = listOf(
        // ── ریاضی پایه ۱: جمع و تفریق ──
        MathModelFigure(
            "mm-m01-s1-add", M01, 1,
            title = "مثال جمع: ۳ سیب + ۲ سیب = ۵ سیب",
            evidence = listOf("مثال جمع: ۳ سیب + ۲ سیب = ۵ سیب"),
            models = listOf(Beads(listOf(3, 2)), NumberLine(0, 10, 3, listOf(2)))
        ),
        MathModelFigure(
            "mm-m01-s1-sub", M01, 1,
            title = "مثال تفریق: ۵ مداد − ۲ مداد = ۳ مداد",
            evidence = listOf("مثال تفریق: ۵ مداد − ۲ مداد = ۳ مداد"),
            models = listOf(Beads(listOf(5), removed = 2), NumberLine(0, 10, 5, listOf(-2)))
        ),
        MathModelFigure(
            "mm-m01-s2-7plus5", M01, 2,
            title = "۷ + ۵ یعنی از ۷ پنج قدم جلو برو: ۸، ۹، ۱۰، ۱۱، ۱۲",
            evidence = listOf(
                "۷ + ۵ یعنی از ۷ پنج قدم جلو برو: ۸، ۹، ۱۰، ۱۱، ۱۲",
                "ده‌تایی کردن: ۷ + ۳ = ۱۰، بعد ۱۰ + ۲ = ۱۲"
            ),
            models = listOf(
                NumberLine(0, 12, 7, listOf(5)),
                NumberLine(0, 12, 7, listOf(3, 2), chipLabel = "ده‌تایی کردن"),
                Beads(listOf(7, 5))
            )
        ),
        MathModelFigure(
            "mm-m01-s2-27plus15", M01, 2,
            title = "جمع ستونی ۲۷ + ۱۵: یکان ۷ + ۵ = ۱۲ (۲ بنویس، ۱ نقلی)",
            evidence = listOf(
                "جمع ستونی ۲۷ + ۱۵: یکان ۷ + ۵ = ۱۲ (۲ بنویس، ۱ نقلی)",
                "دهگان: ۲ + ۱ + ۱ = ۴؛ جواب ۴۲"
            ),
            models = listOf(
                BaseTen(listOf(b(0, 2, 7), b(0, 1, 5)), chipLabel = "۲۷ + ۱۵"),
                BaseTen(listOf(b(0, 4, 2)), chipLabel = "جواب ۴۲")
            )
        ),
        MathModelFigure(
            "mm-m01-s3-13minus7", M01, 3,
            title = "برای ۱۳ − ۷، روی ۱۳ می‌ایستی و هفت قدم به عقب می‌روی",
            evidence = listOf(
                "برای ۱۳ − ۷، روی ۱۳ می‌ایستی و هفت قدم به عقب می‌روی: ۱۲، ۱۱، ۱۰، ۹، ۸، ۷، ۶. یعنی جواب ۶ است.",
                "اول ۱۳ − ۳ = ۱۰، بعد ۱۰ − ۴ = ۶"
            ),
            models = listOf(
                NumberLine(0, 13, 13, listOf(-7)),
                NumberLine(0, 13, 13, listOf(-3, -4), chipLabel = "ده‌تایی کردن"),
                Beads(listOf(13), removed = 7)
            )
        ),
        MathModelFigure(
            "mm-m01-s3-42minus17", M01, 3,
            title = "۴۲ − ۱۷: یکان ۲ − ۷ نمی‌شود ← از دهگان قرض بگیر",
            evidence = listOf(
                "۴۲ − ۱۷: یکان ۲ − ۷ نمی‌شود ← از دهگان قرض بگیر",
                "۲ می‌شود ۱۲ و ۴ می‌شود ۳",
                "یکان: ۱۲ − ۷ = ۵ | دهگان: ۳ − ۱ = ۲ | جواب: ۲۵"
            ),
            models = listOf(
                BaseTen(listOf(b(0, 4, 2)), chipLabel = "۴۲"),
                BaseTen(listOf(b(0, 3, 12)), chipLabel = "بعد از قرض"),
                BaseTen(listOf(b(0, 2, 5)), chipLabel = "جواب: ۲۵")
            )
        ),

        // ── ریاضی پایه ۲: ضرب و کسرهای ساده ──
        MathModelFigure(
            "mm-m02-s1-4x3", M02, 1,
            title = "۳ + ۳ + ۳ + ۳ = ۱۲ ← ۴ × ۳ = ۱۲",
            evidence = listOf("۴ بشقاب، در هر بشقاب ۳ سیب", "۳ + ۳ + ۳ + ۳ = ۱۲ ← ۴ × ۳ = ۱۲"),
            models = listOf(
                EqualGroups(4, 3),
                ArrayGrid(4, 3),
                NumberLine(0, 12, 0, listOf(3, 3, 3, 3)),
                AreaGrid(4, 3)
            )
        ),
        MathModelFigure(
            "mm-m02-s1-commute", M02, 1,
            title = "جابه‌جایی: ۳ × ۴ = ۴ × ۳ = ۱۲",
            evidence = listOf("جابه‌جایی: ۳ × ۴ = ۴ × ۳ = ۱۲"),
            models = listOf(ArrayGrid(3, 4, chipLabel = "۳ × ۴"), ArrayGrid(4, 3, chipLabel = "۴ × ۳"))
        ),
        MathModelFigure(
            "mm-m02-s3-half-quarter", M02, 3,
            title = "کسر یعنی تقسیم یک چیز به قسمت‌های مساوی",
            evidence = listOf(
                "کسر یعنی تقسیم یک چیز به قسمت‌های مساوی",
                "نصف: دایره به ۲ نیم، یک نیم رنگی",
                "ربع: دایره به ۴ قسمت، یک قسمت رنگی",
                "ثلث: دایره به ۳ قسمت، یک قسمت رنگی"
            ),
            models = listOf(CIRCLE, BAR, LINE).map { Fractions(listOf(f(1, 2, "نصف"), f(1, 4, "ربع"), f(1, 3, "ثلث")), it) }
        ),
        MathModelFigure(
            "mm-m02-s3-half-of-8", M02, 3,
            title = "نصف ۸ = ۴ | ربع ۸ = ۲",
            evidence = listOf("نصف ۸ = ۴ | ربع ۸ = ۲"),
            models = listOf(
                EqualGroups(2, 4, sharing = true, chipLabel = "نصف ۸ = ۴"),
                EqualGroups(4, 2, sharing = true, chipLabel = "ربع ۸ = ۲")
            )
        ),
        MathModelFigure(
            "mm-m02-s4-4x6", M02, 4,
            title = "۴ × ۶ = ۲۴؛ چک: ۶ + ۶ + ۶ + ۶ = ۲۴",
            evidence = listOf("مثال: در هر جعبه ۶ مداد است؛ در ۴ جعبه چند مداد است؟", "۴ × ۶ = ۲۴؛ چک: ۶ + ۶ + ۶ + ۶ = ۲۴"),
            models = listOf(EqualGroups(4, 6), ArrayGrid(4, 6), AreaGrid(4, 6))
        ),

        // ── تقسیم ──
        MathModelFigure(
            "mm-m03-s1-12div3", M03, 1,
            title = "۱۲ ÷ ۳ = ۴",
            evidence = listOf("مثال: ۱۲ سیب بین ۳ نفر", "۱۲ ÷ ۳ = ۴", "رابطه با ضرب: ۳ × ۴ = ۱۲"),
            models = listOf(EqualGroups(3, 4, sharing = true), ArrayGrid(3, 4))
        ),
        MathModelFigure(
            "mm-m03-s3-13div4", M03, 3,
            title = "۱۳ ÷ ۴ = ۳ و باقی‌مانده ۱",
            evidence = listOf("۱۳ سیب بین ۴ نفر", "۱۳ ÷ ۴ = ۳ و باقی‌مانده ۱", "چک: ۳ × ۴ + ۱ = ۱۳"),
            models = listOf(EqualGroups(4, 3, extra = 1, sharing = true), ArrayGrid(4, 3, extra = 1))
        ),
        MathModelFigure(
            "mm-m03-s4-56div7", M03, 4,
            title = "گام ۲: ۵۶ ÷ ۷ = ۸ چون ۷ × ۸ = ۵۶",
            evidence = listOf("گام ۲: ۵۶ ÷ ۷ = ۸ چون ۷ × ۸ = ۵۶"),
            models = listOf(EqualGroups(7, 8, sharing = true), ArrayGrid(7, 8))
        ),
        MathModelFigure(
            "mm-m03-s4-37div5", M03, 4,
            title = "هر نفر ۷ مداد می‌گیرد و ۲ مداد باقی می‌ماند",
            evidence = listOf("مثال دوم: ۳۷ مداد بین ۵ نفر", "هر نفر ۷ مداد می‌گیرد و ۲ مداد باقی می‌ماند", "چک: ۷ × ۵ + ۲ = ۳۷"),
            models = listOf(EqualGroups(5, 7, extra = 2, sharing = true), ArrayGrid(5, 7, extra = 2))
        ),

        // ── عددهای منفی ──
        MathModelFigure(
            "mm-m04-s1-abs", M04, 1,
            title = "قدر مطلق −۵ یعنی ۵، چون ۵ قدم از صفر فاصله دارد",
            evidence = listOf("قدر مطلق −۵ یعنی ۵، چون ۵ قدم از صفر فاصله دارد"),
            models = listOf(NumberLine(-5, 5, -5, listOf(5)))
        ),
        MathModelFigure(
            "mm-m04-s2-add", M04, 2,
            title = "قانون: جمع مثبت یعنی به راست برو، جمع منفی یعنی به چپ برو",
            evidence = listOf(
                "(−۳) + ۵ = ۲", "۳ + (−۵) = −۲", "(−۴) + (−۳) = −۷",
                "قانون: جمع مثبت یعنی به راست برو، جمع منفی یعنی به چپ برو"
            ),
            models = listOf(
                NumberLine(-8, 5, -3, listOf(5), chipLabel = "(−۳) + ۵ = ۲"),
                NumberLine(-8, 5, 3, listOf(-5), chipLabel = "۳ + (−۵) = −۲"),
                NumberLine(-8, 5, -4, listOf(-3), chipLabel = "(−۴) + (−۳) = −۷")
            )
        ),
        MathModelFigure(
            "mm-m04-s3-sub", M04, 3,
            title = "قانون: الف منهای ب یعنی الف به‌علاوه قرینه ب",
            evidence = listOf(
                "۵ − (−۳) = ۸", "منهای منفی یعنی به‌علاوه: ۵ + ۳ = ۸",
                "(−۲) − ۳ = −۵", "از −۲ سه قدم به چپ: −۳، −۴، −۵",
                "قانون: الف منهای ب یعنی الف به‌علاوه قرینه ب"
            ),
            models = listOf(
                NumberLine(-6, 9, 5, listOf(3), chipLabel = "۵ − (−۳) = ۸"),
                NumberLine(-6, 9, -2, listOf(-3), chipLabel = "(−۲) − ۳ = −۵")
            )
        ),
        MathModelFigure(
            "mm-m04-s4-life", M04, 4,
            title = "تمرین و حل سوال: منفی‌ها در زندگی روزمره",
            evidence = listOf(
                "مثال: دمای صبح −۲ درجه، ظهر ۶ درجه گرم‌تر شد", "(−۲) + ۶ = ۴",
                "۸ − ۱۱ = −۳ یعنی ۳ هزار تومان بدهکار است"
            ),
            models = listOf(
                NumberLine(-4, 9, -2, listOf(6), chipLabel = "(−۲) + ۶ = ۴"),
                NumberLine(-4, 9, 8, listOf(-11), chipLabel = "۸ − ۱۱ = −۳")
            )
        ),

        // ── کسرها ۱ ──
        MathModelFigure(
            "mm-m05-s1-3of4", M05, 1,
            title = "۳/۴ یعنی: ۳ قسمت برداشتی از ۴ قسمت",
            evidence = listOf("۳/۴ یعنی: ۳ قسمت برداشتی از ۴ قسمت"),
            models = listOf(CIRCLE, BAR, LINE).map { Fractions(listOf(f(3, 4)), it) }
        ),
        MathModelFigure(
            "mm-m05-s2-compare", M05, 2,
            title = "مقایسه کسرها: کدام بزرگ‌تر است؟",
            evidence = listOf("مخرج برابر: ۳/۷ بزرگ‌تر از ۲/۷ است", "صورت برابر: ۱/۲ بزرگ‌تر از ۱/۴ است"),
            models = listOf(
                Fractions(listOf(f(3, 7), f(2, 7)), BAR, chipLabel = "نوار: ۳/۷ و ۲/۷"),
                Fractions(listOf(f(1, 2), f(1, 4)), BAR, chipLabel = "نوار: ۱/۲ و ۱/۴"),
                Fractions(listOf(f(1, 2), f(1, 4)), CIRCLE, chipLabel = "دایره: ۱/۲ و ۱/۴")
            )
        ),
        MathModelFigure(
            "mm-m05-s3-simplify", M05, 3,
            title = "۲/۴ = ۱/۲",
            evidence = listOf("۲/۴ = ۱/۲", "صورت و مخرج هر دو بر ۲ تقسیم شدند"),
            models = listOf(BAR, CIRCLE, LINE).map { Fractions(listOf(f(2, 4), f(1, 2)), it) }
        ),
        MathModelFigure(
            "mm-m05-s3-mixed", M05, 3,
            title = "۷/۴ = ۱ و ۳/۴",
            evidence = listOf("۷/۴ = ۱ و ۳/۴", "یک کامل + سه‌چهارم"),
            models = listOf(CIRCLE, BAR, LINE).map { Fractions(listOf(f(7, 4)), it) }
        ),
        MathModelFigure(
            "mm-m05-s4-3or4of5", M05, 4,
            title = "مثال: کدام بزرگ‌تر است، ۳/۵ یا ۴/۵؟",
            evidence = listOf("مثال: کدام بزرگ‌تر است، ۳/۵ یا ۴/۵؟", "دایره به ۵ قسمت: ۴ قسمت رنگی از ۳ قسمت رنگی بیشتر است"),
            models = listOf(CIRCLE, BAR).map { Fractions(listOf(f(3, 5), f(4, 5)), it) }
        ),

        // ── کسرها ۲ ──
        MathModelFigure(
            "mm-m06-s1-same-den", M06, 1,
            title = "۲/۷ + ۳/۷ = ۵/۷",
            evidence = listOf("۲/۷ + ۳/۷ = ۵/۷", "صورت‌ها جمع شدند، مخرج همان ۷ ماند"),
            models = listOf(BAR, CIRCLE).map { Fractions(listOf(f(2, 7), f(3, 7), f(5, 7)), it) }
        ),
        MathModelFigure(
            "mm-m06-s1-quarters", M06, 1,
            title = "۱/۴ + ۱/۴ = ۲/۴ = ۱/۲",
            evidence = listOf("۱/۴ + ۱/۴ = ۲/۴ = ۱/۲", "ربع پیتزا + ربع پیتزا = نصف پیتزا"),
            models = listOf(CIRCLE, BAR).map { Fractions(listOf(f(1, 4), f(1, 4), f(2, 4), f(1, 2)), it) }
        ),
        MathModelFigure(
            "mm-m06-s2-common", M06, 2,
            title = "۲/۴ + ۱/۴ = ۳/۴",
            evidence = listOf("۱/۲ + ۱/۴", "مخرج مشترک ۴ است", "۱/۲ = ۲/۴", "۲/۴ + ۱/۴ = ۳/۴"),
            models = listOf(BAR, CIRCLE, LINE).map { Fractions(listOf(f(1, 2), f(2, 4), f(1, 4), f(3, 4)), it) }
        ),

        // ── کسرها ۳ ──
        MathModelFigure(
            "mm-m07-s1-product", M07, 1,
            title = "به زبان خیلی ساده: ضرب کسر یعنی چی؟",
            evidence = listOf("نصفِ نصف یعنی چه؟", "۱/۲ × ۱/۲ = ۱/۴", "۲/۳ × ۳/۴ = ۶/۱۲ = ۱/۲"),
            models = listOf(
                FractionArea(f(1, 2), f(1, 2), f(1, 4), chipLabel = "۱/۲ × ۱/۲ = ۱/۴"),
                FractionArea(f(2, 3), f(3, 4), f(6, 12), chipLabel = "۲/۳ × ۳/۴ = ۶/۱۲")
            )
        ),
        MathModelFigure(
            "mm-m07-s2-divide", M07, 2,
            title = "تقسیم کسر: کسر دوم را برعکس کن و ضرب کن",
            evidence = listOf("۱/۲ ÷ ۱/۴ = ۲", "چند تا ربع در نیم هست؟ دو تا", "۳ ÷ ۱/۲ = ۶", "هر ۱ یعنی دو تا نیم، پس در ۳ یعنی ۶ تا نیم"),
            models = listOf(
                Fractions(listOf(f(1, 2), f(1, 4)), BAR, chipLabel = "۱/۲ ÷ ۱/۴ = ۲"),
                Fractions(listOf(f(6, 2, "۶ تا نیم")), CIRCLE, chipLabel = "۳ ÷ ۱/۲ = ۶")
            )
        ),

        // ── اعشار ──
        MathModelFigure(
            "mm-m08-s1-2p5", M08, 1,
            title = "۲٫۵ = ۲ کامل + ۵ دهم",
            evidence = listOf("۲٫۵ = ۲ کامل + ۵ دهم"),
            models = listOf(BAR, LINE).map { Fractions(listOf(f(25, 10, "۲٫۵")), it) }
        ),
        MathModelFigure(
            "mm-m08-s3-frac-dec", M08, 3,
            title = "۱/۲ = ۰٫۵ | ۱/۴ = ۰٫۲۵ | ۳/۴ = ۰٫۷۵",
            evidence = listOf("۱/۲ = ۰٫۵ | ۱/۴ = ۰٫۲۵ | ۳/۴ = ۰٫۷۵"),
            models = listOf(
                Grid100(50, "۰٫۵", chipLabel = "۱/۲ = ۰٫۵"),
                Grid100(25, "۰٫۲۵", chipLabel = "۱/۴ = ۰٫۲۵"),
                Grid100(75, "۰٫۷۵", chipLabel = "۳/۴ = ۰٫۷۵"),
                Fractions(listOf(f(1, 2), f(1, 4), f(3, 4)), CIRCLE)
            )
        ),

        // ── نسبت و تناسب ──
        MathModelFigure(
            "mm-m10-s1-2to3", M10, 1,
            title = "تسهیم به نسبت: ۲۰ هزار تومان به نسبت ۲ : ۳",
            evidence = listOf(
                "تسهیم به نسبت: ۲۰ هزار تومان به نسبت ۲ : ۳",
                "سهم‌ها: ۲ + ۳ = ۵ سهم، هر سهم ۴ هزار تومان",
                "سهم اول ۸ و سهم دوم ۱۲ هزار تومان"
            ),
            models = listOf(Tape(listOf(2, 3), 4))
        ),
        MathModelFigure(
            "mm-m10-s3-2to3to4", M10, 3,
            title = "۳۶ هزار تومان به نسبت ۲ : ۳ : ۴",
            evidence = listOf(
                "۳۶ هزار تومان به نسبت ۲ : ۳ : ۴",
                "هر سهم: ۳۶ ÷ ۹ = ۴ هزار تومان",
                "سهم اول ۸، سهم دوم ۱۲، سهم سوم ۱۶ هزار تومان"
            ),
            models = listOf(Tape(listOf(2, 3, 4), 4))
        ),
        MathModelFigure(
            "mm-m10-s4-1to3", M10, 4,
            title = "مثال دوم: ۲۴ هزار تومان به نسبت ۱ : ۳",
            evidence = listOf(
                "مثال دوم: ۲۴ هزار تومان به نسبت ۱ : ۳",
                "سهم‌ها: ۱ + ۳ = ۴ سهم، هر سهم ۶ هزار تومان",
                "سهم اول ۶ و سهم دوم ۱۸ هزار تومان"
            ),
            models = listOf(Tape(listOf(1, 3), 6))
        ),

        // ── درصد ──
        MathModelFigure(
            "mm-m11-s1-25", M11, 1,
            title = "جدول ۱۰۰ خانه: ۲۵ خانه رنگی یعنی ۲۵٪",
            evidence = listOf("جدول ۱۰۰ خانه: ۲۵ خانه رنگی یعنی ۲۵٪", "۲۵٪ = ۲۵ تا از ۱۰۰ تا = یک‌چهارم"),
            models = listOf(
                Grid100(25, "۲۵٪"),
                Fractions(listOf(f(1, 4, "یک‌چهارم")), CIRCLE),
                Fractions(listOf(f(1, 4, "یک‌چهارم")), BAR)
            )
        ),
        MathModelFigure(
            "mm-m11-s2-to-percent", M11, 2,
            title = "کسر را به مخرج ۱۰۰ ببر",
            evidence = listOf("۱/۲ = ۵۰٪ | ۱/۴ = ۲۵٪ | ۳/۴ = ۷۵٪ | ۳/۵ = ۶۰٪", "کسر را به مخرج ۱۰۰ ببر"),
            models = listOf(
                Grid100(50, "۵۰٪", chipLabel = "۱/۲ = ۵۰٪"),
                Grid100(25, "۲۵٪", chipLabel = "۱/۴ = ۲۵٪"),
                Grid100(75, "۷۵٪", chipLabel = "۳/۴ = ۷۵٪"),
                Grid100(60, "۶۰٪", chipLabel = "۳/۵ = ۶۰٪"),
                Fractions(listOf(f(1, 2), f(1, 4), f(3, 4), f(3, 5)), BAR)
            )
        ),
        MathModelFigure(
            "mm-m12-s1-25of80", M12, 1,
            title = "۲۵٪ یعنی یک‌چهارم و یک‌چهارم ۸۰ می‌شود ۲۰",
            evidence = listOf("۲۵٪ از ۸۰ = ۲۰", "۲۵٪ یعنی یک‌چهارم و یک‌چهارم ۸۰ می‌شود ۲۰"),
            models = listOf(Tape(listOf(1, 1, 1, 1), 20, highlight = setOf(0)), Grid100(25, "۲۵٪"))
        ),

        // ── توان و جذر ──
        MathModelFigure(
            "mm-m13-s1-3sq", M13, 1,
            title = "۳ به توان ۲ یعنی: ۳ × ۳ = ۹",
            evidence = listOf("۳ به توان ۲ یعنی: ۳ × ۳ = ۹"),
            models = listOf(AreaGrid(3, 3), ArrayGrid(3, 3))
        ),
        MathModelFigure(
            "mm-m13-s3-sqrt25", M13, 3,
            title = "جذر ۲۵ = ۵ چون ۵ × ۵ = ۲۵",
            evidence = listOf("جذر ۲۵ = ۵ چون ۵ × ۵ = ۲۵"),
            models = listOf(AreaGrid(5, 5), ArrayGrid(5, 5))
        ),

        // ── ریاضی دوم دبستان: جمع و تفریق دو رقمی ──
        MathModelFigure(
            "mm-e2m02-s2-47plus25", E2_02, 2,
            title = "جمع با انتقال: ۴۷ + ۲۵",
            evidence = listOf(
                "جمع با انتقال: ۴۷ + ۲۵", "یکی‌ها: ۷ + ۵ = ۱۲", "۱۲ یعنی یک ده‌تایی + ۲ یکی",
                "ده‌تایی‌ها: ۴ + ۲ = ۶، به‌اضافه ۱ می‌شود ۷", "جواب: ۷۲"
            ),
            models = listOf(
                BaseTen(listOf(b(0, 4, 7), b(0, 2, 5)), chipLabel = "۴۷ + ۲۵"),
                BaseTen(listOf(b(0, 6, 12)), chipLabel = "یکی‌ها: ۷ + ۵ = ۱۲"),
                BaseTen(listOf(b(0, 7, 2)), chipLabel = "جواب: ۷۲")
            )
        ),
        MathModelFigure(
            "mm-e2m02-s3-63minus28", E2_02, 3,
            title = "تفریق با قرض: ۶۳ − ۲۸",
            evidence = listOf("تفریق با قرض: ۶۳ − ۲۸", "۶ ده‌تایی می‌شود ۵ ده‌تایی، ۳ یکی می‌شود ۱۳ یکی", "جواب: ۳۵"),
            models = listOf(
                BaseTen(listOf(b(0, 6, 3)), chipLabel = "۶۳"),
                BaseTen(listOf(b(0, 5, 13)), chipLabel = "بعد از قرض"),
                BaseTen(listOf(b(0, 3, 5)), chipLabel = "جواب: ۳۵")
            )
        ),

        // ── ریاضی دوم دبستان: عددهای سه رقمی ──
        MathModelFigure(
            "mm-e2m04-s1-234", E2_04, 1,
            title = "مثال: ۲۳۴ = ۲ صدتایی + ۳ ده‌تایی + ۴ یکی",
            evidence = listOf("مثال: ۲۳۴ = ۲ صدتایی + ۳ ده‌تایی + ۴ یکی"),
            models = listOf(BaseTen(listOf(b(2, 3, 4))), PlaceChart(b(2, 3, 4)))
        ),
        MathModelFigure(
            "mm-e2m04-s1-406", E2_04, 1,
            title = "مثال: ۴۰۶ = ۴ صدتایی + ۰ ده‌تایی + ۶ یکی",
            evidence = listOf("مثال: ۴۰۶ = ۴ صدتایی + ۰ ده‌تایی + ۶ یکی"),
            models = listOf(BaseTen(listOf(b(4, 0, 6))), PlaceChart(b(4, 0, 6)))
        ),
        MathModelFigure(
            "mm-e2m04-s3-456-389", E2_04, 3,
            title = "۴۵۶ چهار صدتایی دارد، ۳۸۹ سه صدتایی دارد",
            evidence = listOf("۴۵۶ چهار صدتایی دارد، ۳۸۹ سه صدتایی دارد"),
            models = listOf(
                BaseTen(listOf(b(4, 5, 6), b(3, 8, 9))),
                PlaceChart(b(4, 5, 6), chipLabel = "۴۵۶"),
                PlaceChart(b(3, 8, 9), chipLabel = "۳۸۹")
            )
        )
    )
}
