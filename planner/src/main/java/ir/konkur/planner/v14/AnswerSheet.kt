package ir.konkur.planner.v14

/**
 * v14 پیمانه‌ی زمان‌دار: 20 questions (default), 1.5 min per question by default (→ 30 minutes), bubbles 1–4 per question.
 * After time is up (or «تمام»), the student enters the key (1–4 per question) or just the score; the result becomes a
 * report-card row (feature 1). A question whose own time passed 1.5× the standard is flagged «کند». Pure Kotlin.
 */
object AnswerSheet {
    const val DEFAULT_COUNT = 20
    const val DEFAULT_SEC_PER_Q = 90
    fun totalSeconds(count: Int, secPerQ: Int) = count * secPerQ

    data class Result(val correct: Int, val wrong: Int, val blank: Int, val wrongQuestions: List<Int>, val slowQuestions: List<Int>)

    /** answers / key: 0 = blank, 1..4 = choice; key 0 = «no key for this question» (counted blank) */
    fun grade(answers: IntArray, key: IntArray, secondsPerQuestion: IntArray? = null, standardSec: Int = DEFAULT_SEC_PER_Q): Result {
        require(answers.size == key.size)
        var c = 0; var w = 0; var b = 0; val wrongQ = ArrayList<Int>()
        for (q in answers.indices) {
            val a = answers[q]; val k = key[q]
            when {
                a == 0 || k == 0 -> b++
                a == k -> c++
                else -> { w++; wrongQ += q + 1 }
            }
        }
        val slow = secondsPerQuestion?.withIndex()?.filter { it.value > standardSec * 3 / 2 }?.map { it.index + 1 } ?: emptyList()
        return Result(c, w, b, wrongQ, slow)
    }

    /** «score only»: the student typed correct / wrong; blank = the rest */
    fun fromScore(count: Int, correct: Int, wrong: Int): Result {
        val c = correct.coerceIn(0, count); val w = wrong.coerceIn(0, count - c)
        return Result(c, w, count - c - w, emptyList(), emptyList())
    }

    /** answers encoded for the table («1,0,3,…») */
    fun encode(a: IntArray) = a.joinToString(",")
    fun decode(s: String?, n: Int): IntArray { val p = s?.split(',')?.map { it.trim().toIntOrNull() ?: 0 } ?: emptyList(); return IntArray(n) { p.getOrElse(it) { 0 }.coerceIn(0, 4) } }

    /** mm:ss with the given digit mapper */
    fun clock(sec: Int, digits: (String) -> String = { it }): String { val s = sec.coerceAtLeast(0); return digits(String.format(java.util.Locale.US, "%02d:%02d", s / 60, s % 60)) }
}
