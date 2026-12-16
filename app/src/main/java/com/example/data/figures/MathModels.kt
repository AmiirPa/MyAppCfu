package com.example.data.figures

/**
 * «مدل‌های شکل آموزشی» ریاضی: شکل‌های برداری قابل‌تعویض (مهره، محور اعداد، آرایه، مستطیل خانه‌ای،
 * گروه‌های مساوی، دایره و نوار و محور کسر، بلوک‌های ده‌تایی، جدول ارزش مکانی، جدول صدتایی، نوار سهم‌ها).
 *
 * قرارداد:
 * - هیچ متن آموزشی تازه‌ای اینجا نوشته نمی‌شود. [MathModelFigure.evidence] جمله‌های عینِ متن همان گام درس است
 *   و [MathModelFigure.title] یکی از همان جمله‌هاست؛ برچسب‌های داخل شکل فقط عددهای همان جمله‌ها هستند.
 * - هر عددی که شکل نشان می‌دهد ([MathModel.tokens]) باید در [MathModelFigure.evidence] پیدا شود
 *   (MathModelsSourceTest).
 * - رسم: com.example.ui.learn.MathModelCard (Compose Canvas، بدون حرکت، روشن/تیره).
 * - افزودنی است: متن درس دست نمی‌خورد؛ شکل زیر «نمودار این گام» همان گام نشان داده می‌شود.
 */

/** نوع مدل؛ [label] نام کوتاه دکمهٔ انتخاب مدل است (برچسب رابط، نه متن درس). */
enum class MathModelKind(val label: String) {
    BEADS("مهره‌ها"),
    NUMBER_LINE("محور اعداد"),
    ARRAY("آرایهٔ نقطه‌ای"),
    AREA("مستطیل خانه‌ای"),
    GROUPS("گروه‌های مساوی"),
    SHARE("پخش مساوی"),
    CIRCLE("دایره"),
    BAR("نوار"),
    FRACTION_LINE("روی محور"),
    FRACTION_AREA("مستطیل کسر"),
    BASE_TEN("بلوک‌های ده‌تایی"),
    PLACE_CHART("جدول ارزش مکانی"),
    GRID100("جدول صدخانه"),
    TAPE("نوار سهم‌ها")
}

/** عدد با رقم فارسی؛ منفی با «−» (همان نشانهٔ متن درس‌ها). */
fun mmFa(n: Int): String {
    val s = kotlin.math.abs(n).toString().map { "۰۱۲۳۴۵۶۷۸۹"[it - '0'] }.joinToString("")
    return if (n < 0) "−$s" else s
}

/** کسر؛ [label] اگر خالی باشد «صورت/مخرج» با رقم فارسی است (همان نوشتار درس‌ها، مثل «۳/۴»). */
data class MmFrac(val num: Int, val den: Int, val label: String? = null) {
    val text: String get() = label ?: (mmFa(num) + "/" + mmFa(den))
}

/**
 * یک عدد در بلوک‌های ده‌تایی. اگر ده‌تایی یا یکی بیش از ۹ باشد (مثل «بعد از قرض»: ۵ ده‌تایی و ۱۳ یکی)
 * زیر ردیف شمار هر نوع بلوک نوشته می‌شود، وگرنه خود عدد.
 */
data class MmBaseTenNumber(val hundreds: Int, val tens: Int, val ones: Int) {
    val value: Int get() = hundreds * 100 + tens * 10 + ones
    val standard: Boolean get() = tens <= 9 && ones <= 9
    val caption: String get() = if (standard) mmFa(value) else buildList {
        if (hundreds > 0) add("${mmFa(hundreds)} صدتایی")
        add("${mmFa(tens)} ده‌تایی")
        add("${mmFa(ones)} یکی")
    }.joinToString(" و ")
    val tokens: List<String> get() = if (standard) listOf(mmFa(value)) else listOfNotNull(
        if (hundreds > 0) mmFa(hundreds) else null, mmFa(tens), mmFa(ones)
    )
}

sealed class MathModel {
    abstract val kind: MathModelKind
    /** برچسب دکمه؛ پیش‌فرض نام نوع مدل. */
    abstract val chipLabel: String?
    val label: String get() = chipLabel ?: kind.label
    /** عددها/عبارت‌هایی که شکل می‌نویسد؛ همه باید در جمله‌های منبع باشند. */
    abstract fun tokens(): List<String>
    /** خطای سازگاری درونی (مثلاً جمع گروه‌ها)؛ null یعنی سالم. */
    open fun problem(): String? = null
    /** توضیح دسترس‌پذیری فارسی. */
    abstract fun describe(): String

    /** مهره‌ها: گروه‌ها کنار هم؛ [removed] مهرهٔ آخر خط می‌خورد (تفریق). */
    data class Beads(val groups: List<Int>, val removed: Int = 0, override val chipLabel: String? = null) : MathModel() {
        override val kind get() = MathModelKind.BEADS
        val total: Int get() = groups.sum()
        override fun tokens(): List<String> =
            (groups.map { mmFa(it) } + mmFa(total) + if (removed > 0) listOf(mmFa(removed), mmFa(total - removed)) else emptyList()).distinct()
        override fun problem(): String? = when {
            groups.isEmpty() || groups.any { it <= 0 } -> "گروه خالی"
            removed !in 0..total -> "خط‌خورده بیش از کل"
            total > 40 -> "بیش از ۴۰ مهره"
            else -> null
        }
        override fun describe(): String = buildString {
            append("مهره‌ها: ")
            append(groups.joinToString(" و ") { mmFa(it) + " مهره" })
            if (groups.size > 1) append("؛ روی هم ${mmFa(total)} مهره")
            if (removed > 0) append("؛ ${mmFa(removed)} مهره خط خورده و ${mmFa(total - removed)} مهره مانده")
        }
    }

    /** محور اعداد با پرش‌ها؛ پرش مثبت به راست، منفی به چپ. */
    data class NumberLine(val from: Int, val to: Int, val start: Int, val jumps: List<Int>, override val chipLabel: String? = null) : MathModel() {
        override val kind get() = MathModelKind.NUMBER_LINE
        val stops: List<Int> get() = jumps.runningFold(start) { a, j -> a + j }
        val end: Int get() = stops.last()
        // صفر خود محور است و جزو عددهای مثال شمرده نمی‌شود
        override fun tokens(): List<String> =
            (listOf(start) + jumps.map { kotlin.math.abs(it) } + end).filter { it != 0 }.map { mmFa(it) }.distinct()
        override fun problem(): String? = when {
            to - from < 2 || to - from > 16 -> "بازهٔ محور نامناسب"
            stops.any { it < from || it > to } -> "پرش بیرون از محور"
            jumps.any { it == 0 } -> "پرش صفر"
            else -> null
        }
        override fun describe(): String = buildString {
            append("محور اعداد از ${mmFa(from)} تا ${mmFa(to)}؛ شروع از ${mmFa(start)}")
            jumps.forEach { j -> append("، ${mmFa(kotlin.math.abs(j))} قدم به ${if (j > 0) "راست" else "چپ"}") }
            append("؛ رسیدن به ${mmFa(end)}")
        }
    }

    /** آرایهٔ نقطه‌ای: [rows] ردیف، هر ردیف [cols] نقطه؛ [extra] نقطهٔ جدا (باقی‌مانده). */
    data class ArrayGrid(val rows: Int, val cols: Int, val extra: Int = 0, override val chipLabel: String? = null) : MathModel() {
        override val kind get() = MathModelKind.ARRAY
        override fun tokens(): List<String> =
            (listOf(mmFa(rows), mmFa(cols)) + if (extra > 0) listOf(mmFa(extra), mmFa(rows * cols + extra)) else listOf(mmFa(rows * cols))).distinct()
        override fun problem(): String? = if (rows !in 1..12 || cols !in 1..12 || extra < 0) "اندازهٔ آرایه نامناسب" else null
        override fun describe(): String = buildString {
            append("آرایهٔ نقطه‌ای: ${mmFa(rows)} ردیف و در هر ردیف ${mmFa(cols)} نقطه؛ روی هم ${mmFa(rows * cols)} نقطه")
            if (extra > 0) append("؛ و ${mmFa(extra)} نقطهٔ جدا؛ همه ${mmFa(rows * cols + extra)}")
        }
    }

    /** مستطیل خانه‌ای (مدل مساحت): [rows] × [cols] خانهٔ یک‌واحدی. */
    data class AreaGrid(val rows: Int, val cols: Int, override val chipLabel: String? = null) : MathModel() {
        override val kind get() = MathModelKind.AREA
        override fun tokens(): List<String> = listOf(mmFa(rows), mmFa(cols), mmFa(rows * cols)).distinct()
        override fun problem(): String? = if (rows !in 1..12 || cols !in 1..12) "اندازهٔ مستطیل نامناسب" else null
        override fun describe(): String =
            "مستطیل خانه‌ای: ${mmFa(rows)} ردیف و ${mmFa(cols)} ستون؛ روی هم ${mmFa(rows * cols)} خانه"
    }

    /** گروه‌های مساوی (ضرب) یا پخش مساوی (تقسیم): [groups] ظرف، در هر ظرف [each]؛ [extra] بیرون می‌ماند. */
    data class EqualGroups(val groups: Int, val each: Int, val extra: Int = 0, val sharing: Boolean = false, override val chipLabel: String? = null) : MathModel() {
        override val kind get() = if (sharing) MathModelKind.SHARE else MathModelKind.GROUPS
        val total: Int get() = groups * each + extra
        override fun tokens(): List<String> =
            (listOf(mmFa(groups), mmFa(each), mmFa(total)) + if (extra > 0) listOf(mmFa(extra)) else emptyList()).distinct()
        override fun problem(): String? = when {
            groups !in 1..10 || each !in 1..12 -> "اندازهٔ گروه نامناسب"
            sharing && extra >= groups -> "باقی‌مانده باید از تعداد گروه‌ها کمتر باشد"
            else -> null
        }
        override fun describe(): String = buildString {
            if (sharing) append("پخش مساوی: ${mmFa(total)} تا بین ${mmFa(groups)} ظرف؛ در هر ظرف ${mmFa(each)}")
            else append("گروه‌های مساوی: ${mmFa(groups)} ظرف و در هر ظرف ${mmFa(each)}؛ روی هم ${mmFa(total)}")
            if (extra > 0) append("؛ ${mmFa(extra)} تا باقی می‌ماند")
        }
    }

    /** کسرها به شکل دایره، نوار یا نقطه روی محور. */
    data class Fractions(val items: List<MmFrac>, val style: MathModelKind, override val chipLabel: String? = null) : MathModel() {
        override val kind get() = style
        override fun tokens(): List<String> = items.map { it.text }.distinct()
        override fun problem(): String? = when {
            style !in setOf(MathModelKind.CIRCLE, MathModelKind.BAR, MathModelKind.FRACTION_LINE) -> "سبک کسر نامعتبر"
            items.isEmpty() || items.size > 4 -> "تعداد کسر نامناسب"
            items.any { it.den !in 1..12 || it.num < 0 || it.num > it.den * 3 } -> "کسر نامناسب"
            else -> null
        }
        override fun describe(): String {
            val shape = when (style) { MathModelKind.CIRCLE -> "دایره"; MathModelKind.BAR -> "نوار"; else -> "محور" }
            return items.joinToString("؛ ") { f ->
                if (style == MathModelKind.FRACTION_LINE) "کسر ${f.text} روی محور: هر واحد ${mmFa(f.den)} قسمت، ${mmFa(f.num)} قسمت از صفر"
                else "کسر ${f.text}: $shape به ${mmFa(f.den)} قسمت مساوی، ${mmFa(f.num)} قسمت رنگی"
            }
        }
    }

    /** ضرب دو کسر با مستطیل: ردیف‌ها کسر اول، ستون‌ها کسر دوم، خانه‌های مشترک جواب. */
    data class FractionArea(val a: MmFrac, val b: MmFrac, val result: MmFrac, override val chipLabel: String? = null) : MathModel() {
        override val kind get() = MathModelKind.FRACTION_AREA
        override fun tokens(): List<String> = listOf(a.text, b.text, result.text).distinct()
        override fun problem(): String? = when {
            a.num > a.den || b.num > b.den -> "کسر بیش از یک"
            result.num * a.den * b.den != result.den * a.num * b.num -> "جواب با حاصل‌ضرب نمی‌خواند"
            a.den * b.den > 48 -> "خانه‌ها زیاد"
            else -> null
        }
        override fun describe(): String =
            "مستطیل ${mmFa(a.den)} ردیف و ${mmFa(b.den)} ستون؛ ${mmFa(a.num)} ردیف و ${mmFa(b.num)} ستون رنگی؛ " +
                "${mmFa(a.num * b.num)} خانه از ${mmFa(a.den * b.den)} خانه در هر دو رنگ؛ ${a.text} × ${b.text} = ${result.text}"
    }

    /** بلوک‌های ده‌تایی: هر ردیف یک عدد (صدتایی مربع، ده‌تایی میله، یکی مکعب کوچک). */
    data class BaseTen(val numbers: List<MmBaseTenNumber>, override val chipLabel: String? = null) : MathModel() {
        override val kind get() = MathModelKind.BASE_TEN
        override fun tokens(): List<String> = numbers.flatMap { it.tokens }.distinct()
        override fun problem(): String? = when {
            numbers.isEmpty() || numbers.size > 3 -> "تعداد عدد نامناسب"
            numbers.any { it.hundreds !in 0..9 || it.tens !in 0..12 || it.ones !in 0..19 } -> "بلوک زیاد"
            else -> null
        }
        override fun describe(): String = "بلوک‌های ده‌تایی: " + numbers.joinToString("؛ ") { n ->
            buildList {
                if (n.hundreds > 0) add("${mmFa(n.hundreds)} صدتایی")
                add("${mmFa(n.tens)} ده‌تایی")
                add("${mmFa(n.ones)} یکی")
            }.joinToString(" و ") + " (${n.caption})"
        }
    }

    /** جدول ارزش مکانی سه‌ستونه (از چپ: صدتایی، ده‌تایی، یکی؛ همان ترتیب درس). */
    data class PlaceChart(val number: MmBaseTenNumber, override val chipLabel: String? = null) : MathModel() {
        override val kind get() = MathModelKind.PLACE_CHART
        override fun tokens(): List<String> = listOf(mmFa(number.value))
        override fun problem(): String? = if (number.hundreds !in 0..9 || number.tens !in 0..9 || number.ones !in 0..9) "رقم نامعتبر" else null
        override fun describe(): String =
            "جدول ارزش مکانی عدد ${mmFa(number.value)}: صدتایی ${mmFa(number.hundreds)}، ده‌تایی ${mmFa(number.tens)}، یکی ${mmFa(number.ones)}"
    }

    /** جدول صدخانه (۱۰ × ۱۰): [filled] خانه رنگی؛ [caption] زیر جدول (عین متن درس، مثل «۲۵٪»). */
    data class Grid100(val filled: Int, val caption: String, override val chipLabel: String? = null) : MathModel() {
        override val kind get() = MathModelKind.GRID100
        override fun tokens(): List<String> = listOf(caption)
        override fun problem(): String? = if (filled !in 0..100) "بیش از صد" else null
        override fun describe(): String = "جدول صدخانه: ${mmFa(filled)} خانه از ۱۰۰ خانه رنگی؛ $caption"
    }

    /**
     * نوار سهم‌ها: کل [total]؛ [shares] سهم‌ها (به نسبت)، هر جزء [unit]؛ [highlight] شمارهٔ سهم‌های پررنگ.
     */
    data class Tape(val shares: List<Int>, val unit: Int, val highlight: Set<Int> = emptySet(), override val chipLabel: String? = null) : MathModel() {
        override val kind get() = MathModelKind.TAPE
        val total: Int get() = shares.sum() * unit
        override fun tokens(): List<String> =
            (listOf(mmFa(total), mmFa(unit)) + shares.filter { it > 1 }.flatMap { listOf(mmFa(it), mmFa(it * unit)) }).distinct()
        override fun problem(): String? = if (shares.isEmpty() || shares.any { it <= 0 } || shares.sum() > 12) "سهم نامناسب" else null
        override fun describe(): String =
            "نوار سهم‌ها: کل ${mmFa(total)}، ${mmFa(shares.sum())} جزء مساوی و هر جزء ${mmFa(unit)}؛ سهم‌ها " +
                shares.joinToString(" و ") { mmFa(it * unit) }
    }
}

/**
 * یک شکل در یک گام درس.
 * @property afterStep شمارهٔ گام (از ۱) پس از غنی‌سازی درس؛ شکل زیر نمودار همان گام می‌آید.
 * @property evidence جمله‌های عینِ متن همان گام (عنوان، توضیح یا نمودار متنی).
 */
data class MathModelFigure(
    val id: String,
    val lessonId: String,
    val afterStep: Int,
    val title: String,
    val evidence: List<String>,
    val models: List<MathModel>
)

object MathModelRegistry {
    val all: List<MathModelFigure> by lazy { MathModels1406.figures }

    private val byLesson: Map<String, List<MathModelFigure>> by lazy { all.groupBy { it.lessonId } }

    fun forLesson(lessonId: String): List<MathModelFigure> =
        byLesson[lessonId] ?: optionalSourceId(lessonId)?.let { byLesson[it] } ?: emptyList()

    fun forStep(lessonId: String, afterStep: Int): List<MathModelFigure> =
        forLesson(lessonId).filter { it.afterStep == afterStep }

    private fun optionalSourceId(lessonId: String): String? {
        val lib = com.example.data.catalog.OptionalLibrary1406
        return if (lib.isBuilt || lessonId.startsWith(lib.ID_PREFIX)) lib.sourceIdOf(lessonId) else null
    }
}
