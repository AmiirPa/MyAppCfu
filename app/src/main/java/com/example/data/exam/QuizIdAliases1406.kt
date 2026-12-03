package com.example.data.exam

/**
 * شناسهٔ قدیمیِ سؤال آزمون → شناسهٔ زندهٔ همان سؤال.
 *
 * وقتی یک سؤال واقعی کنکور دو بار (با دو شناسه) در بانک ثبت شده باشد، یک نسخه می‌ماند و شناسهٔ
 * نسخهٔ برداشته‌شده این‌جا ثبت می‌شود تا سابقهٔ پاسخ‌ها (QuestionAttempt در AdaptiveLocalStore) از دست نرود.
 * مقصد باید شناسهٔ یک سؤال زنده باشد و کلید نباید زنده باشد (QuizIdAliasesTest).
 */
object QuizIdAliases1406 {

    val map: Map<String, String> = mapOf(
        // منطق تیر ۱۴۰۴، سؤال ۱۲۷ تا ۱۳۲: نسخهٔ دفترچهٔ جدا (exam_real_1404_tir_b2_logic) برداشته شد؛
        // نسخهٔ دفترچهٔ کامل تیر ۱۴۰۴ ماند (همان صورت، گزینه‌ها و کلید).
        "q_real_1404_logic_01" to "q_real_1404_tir_logic_127",
        "q_real_1404_logic_02" to "q_real_1404_tir_logic_128",
        "q_real_1404_logic_03" to "q_real_1404_tir_logic_129",
        "q_real_1404_logic_04" to "q_real_1404_tir_logic_130",
        "q_real_1404_logic_05" to "q_real_1404_tir_logic_131",
        "q_real_1404_logic_06" to "q_real_1404_tir_logic_132",
    )

    fun resolve(id: String): String = map[id] ?: id
}
