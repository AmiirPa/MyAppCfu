package com.example.ui.exam

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.data.exam.ExamCatalog1406

/**
 * وضعیت جلسهٔ آزمون در حافظهٔ فرایند (با چرخش صفحه و تغییر اندازهٔ پنجره از بین نمی‌رود).
 * فقط یک جلسه در هر لحظه باز است؛ شروع جلسهٔ تازه وضعیت قبلی را پاک می‌کند.
 */
object ExamSessionStore {
    var setId by mutableStateOf<String?>(null)
    var bookletIndex by mutableIntStateOf(0)
    var questionIndex by mutableIntStateOf(0)
    var remainingSeconds by mutableIntStateOf(0)
    var finished by mutableStateOf(false)
    /** شمارهٔ سؤال → گزینهٔ انتخابی (۰ تا ۳). */
    val answers = mutableStateMapOf<Int, Int>()
    /** شمارهٔ سؤال‌های علامت‌خورده برای «برمی‌گردم». */
    val marked = mutableStateMapOf<Int, Boolean>()
    /** ثانیه‌های مصرف‌شدهٔ هر دفترچه (برای کارنامه). */
    val usedSeconds = mutableStateMapOf<Int, Int>()

    fun start(set: ExamCatalog1406.ExamSet) {
        setId = set.id
        bookletIndex = 0
        questionIndex = 0
        remainingSeconds = set.booklets.firstOrNull()?.minutes?.times(60) ?: 0
        finished = false
        answers.clear()
        marked.clear()
        usedSeconds.clear()
    }

    fun nextBooklet(set: ExamCatalog1406.ExamSet): Boolean {
        val run = set.booklets.getOrNull(bookletIndex) ?: return false
        usedSeconds[bookletIndex] = run.minutes * 60 - remainingSeconds
        return if (bookletIndex + 1 < set.booklets.size) {
            bookletIndex += 1
            questionIndex = 0
            remainingSeconds = set.booklets[bookletIndex].minutes * 60
            true
        } else {
            finished = true
            false
        }
    }

    fun toggleAnswer(number: Int, option: Int) {
        if (answers[number] == option) answers.remove(number) else answers[number] = option
    }

    fun toggleMark(number: Int) {
        if (marked[number] == true) marked.remove(number) else marked[number] = true
    }

    fun isActive(id: String): Boolean = setId == id && !finished
}
