package com.example.data.exam

/**
 * نمودارهای ون سؤال‌های واقعی کنکور که در دفترچه شکل دارند ولی در بانک فقط «توصیف شکل» متنی داشتند.
 * هر شکل از روی همان توصیف (که با دفترچهٔ رسمی مقابله شده بود) بازسازی شده است؛ متن توصیف در داده می‌ماند
 * و contentDescription شکل است. مختصات در یک کادر ۳۲۰×۲۰۰ است.
 *
 * ناحیه‌ها با «ماسک عضویت» مشخص می‌شوند: بیت i یعنی «داخل دایرهٔ i»؛ ماسک ۰ یعنی بیرون همهٔ دایره‌ها (داخل U).
 */
object VennFigures1406 {
    const val WIDTH = 320f
    const val HEIGHT = 200f

    data class Circle(val label: String, val cx: Float, val cy: Float, val r: Float, val labelX: Float, val labelY: Float)

    data class Spec(
        val questionId: String,
        /** برچسب مجموعهٔ مرجع (U یا S)؛ null = مستطیل مرجع با برچسب کشیده نمی‌شود مگر [drawUniverse]. */
        val universe: String?,
        val drawUniverse: Boolean,
        val circles: List<Circle>,
        /** ماسک ناحیه‌های هاشورخورده. */
        val shaded: Set<Int>,
        /** توصیف متنی (برای TalkBack). */
        val description: String
    )

    private fun bits(vararg idx: Int): Int = idx.fold(0) { acc, i -> acc or (1 shl i) }

    private val THREE_PAIRWISE = listOf(
        Circle("A", 132f, 82f, 54f, 104f, 62f),
        Circle("B", 188f, 82f, 54f, 216f, 62f),
        Circle("C", 160f, 128f, 54f, 160f, 160f)
    )

    val all: List<Spec> = listOf(
        Spec(
            questionId = "q_real_1402_dey_fill_math_001",
            universe = "S", drawUniverse = true,
            circles = THREE_PAIRWISE,
            shaded = setOf(bits(0, 1), bits(0, 2), bits(0, 1, 2)),
            description = "سه دایرهٔ A، B و C که دوبه‌دو هم‌پوشانی دارند؛ هاشور روی بخش مشترک A و B و بخش مشترک A و C است، یعنی هر جای A که در B یا در C هم باشد."
        ),
        Spec(
            questionId = "q_real_1399_math_13",
            universe = null, drawUniverse = false,
            circles = THREE_PAIRWISE,
            shaded = setOf(bits(0)),
            description = "سه دایرهٔ A، B و C که دوبه‌دو هم‌پوشانی دارند؛ فقط بخشی از A که نه در B است و نه در C سایه خورده است."
        ),
        Spec(
            questionId = "q_real_1404_ord_math_02",
            universe = "U", drawUniverse = true,
            circles = listOf(
                Circle("A", 128f, 100f, 62f, 98f, 104f),
                Circle("B", 192f, 100f, 62f, 222f, 104f)
            ),
            shaded = setOf(0, bits(0, 1)),
            description = "دو دایرهٔ A و B؛ ناحیهٔ بیرون هر دو دایره و ناحیهٔ اشتراک دو دایره سایه خورده است؛ هلال‌های تنهای A و B سایه ندارند."
        ),
        Spec(
            questionId = "q_real_1404_tir_math_01",
            universe = "U", drawUniverse = true,
            circles = listOf(
                Circle("A", 160f, 76f, 52f, 160f, 50f),
                Circle("B", 194f, 128f, 52f, 226f, 146f),
                Circle("C", 126f, 128f, 52f, 94f, 146f)
            ),
            shaded = setOf(bits(2), bits(1)),
            description = "نمودار ون سه دایرهٔ A و B و C در مستطیل U؛ A بالا، B راست و C پایین چپ؛ فقط هلال C که نه در A است و نه در B، و هلال B که نه در A است و نه در C هاشور خورده است."
        ),
        Spec(
            questionId = "q_real_1405_math_01",
            universe = "S", drawUniverse = true,
            circles = listOf(
                Circle("A", 168f, 100f, 80f, 222f, 52f),
                Circle("B", 140f, 100f, 32f, 140f, 92f),
                Circle("C", 184f, 112f, 28f, 196f, 120f),
                Circle("D", 98f, 150f, 36f, 80f, 168f)
            ),
            shaded = emptySet(),
            description = "دایرهٔ B درون دایرهٔ A است؛ دایرهٔ C هم درون A است و با B اشتراک دارد؛ دایرهٔ D با A و B اشتراک دارد و بخشی از آن بیرون از A است."
        )
    )

    private val byId: Map<String, Spec> = all.associateBy { it.questionId }

    fun forQuestion(questionId: String): Spec? = byId[questionId]

    /** آیا نقطهٔ (x, y) در ناحیهٔ ماسک [mask] است؟ (برای آزمون واحد و بررسی هندسه) */
    fun maskAt(spec: Spec, x: Float, y: Float): Int =
        spec.circles.foldIndexed(0) { i, acc, c ->
            val dx = x - c.cx; val dy = y - c.cy
            if (dx * dx + dy * dy <= c.r * c.r) acc or (1 shl i) else acc
        }
}
