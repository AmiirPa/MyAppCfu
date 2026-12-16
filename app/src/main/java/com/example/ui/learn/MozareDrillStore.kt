package com.example.ui.learn

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.util.StreakCalculator

/*
 * ذخیرهٔ کوچک «تمرین تسلط» (SharedPreferences «mozare_drill_v1»، چند ده بایت):
 *  session = صف و need جلسهٔ نیمه‌کاره (بعد از هر جواب نوشته می‌شود تا با بسته‌شدن برنامه از دست نرود)
 *  mastered_day = روز تسلط (epochDay، ‎-1 یعنی هنوز نه)، stage = چند مرور انجام شده (۰ تا ۴).
 * اعلان ندارد (برنامه سازوکار/مجوز اعلان ندارد)؛ فقط نشان «مرور امروز».
 */
internal object MozareDrillStore {
    private const val PREFS = "mozare_drill_v1"
    private const val K_SESSION = "session"
    private const val K_MASTERED = "mastered_day"
    private const val K_STAGE = "stage"

    @Volatile private var loaded = false

    var session by mutableStateOf<DrillSession?>(null)
        private set
    var masteredDay by mutableStateOf(-1L)
        private set
    var stage by mutableStateOf(0)
        private set

    /** یک بار «باز کن» از کارت «مرور امروز» صفحهٔ امروز؛ کارت شگرد آن را می‌خواند و پاک می‌کند. */
    @Volatile var openTrickOnce: Boolean = false

    fun init(context: Context) {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            runCatching {
                val p = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                session = DrillSession.decode(p.getString(K_SESSION, null))
                masteredDay = p.getLong(K_MASTERED, -1L)
                stage = p.getInt(K_STAGE, 0).coerceIn(0, MozareReviewSchedule.offsets.size)
            }
            loaded = true
        }
    }

    fun today(): Long = StreakCalculator.todayEpochDay()

    fun isReviewDue(today: Long = today()): Boolean = MozareReviewSchedule.isDue(masteredDay, stage, today)

    fun startSession(context: Context, order: List<Int> = MozareDrillData.items.indices.shuffled()) {
        val s = DrillSession.start(order)
        session = s
        save(context)
    }

    /** جواب را ثبت می‌کند؛ اگر جلسه تمام شد، تسلط یا مرور را ثبت و جلسه را پاک می‌کند. برمی‌گرداند: درست بود؟ */
    fun answer(context: Context, prefix: String, ending: String): Boolean {
        val s = session ?: return false
        val (next, ok) = s.answer(prefix, ending)
        if (next.done) {
            val t = today()
            if (masteredDay < 0) { masteredDay = t; stage = 0 }
            else if (MozareReviewSchedule.isDue(masteredDay, stage, t)) stage = MozareReviewSchedule.stageAfterReview(masteredDay, stage, t)
            session = null
            justFinished = true
        } else {
            session = next
        }
        save(context)
        return ok
    }

    /** فقط برای نمایش پیام «تمام شد» بعد از آخرین جواب (ذخیره نمی‌شود). */
    var justFinished by mutableStateOf(false)

    fun cancelSession(context: Context) {
        session = null
        save(context)
    }

    private fun save(context: Context) {
        runCatching {
            context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString(K_SESSION, session?.encode())
                .putLong(K_MASTERED, masteredDay)
                .putInt(K_STAGE, stage)
                .apply()
        }
    }
}
