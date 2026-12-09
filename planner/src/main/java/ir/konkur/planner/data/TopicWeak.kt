package ir.konkur.planner.data

import android.content.Context
import ir.konkur.engine.TopicScores

/**
 * v58.1: weak lessons from the planner's own per-topic test results ([TopicResultEntity], last 90 days), as «bookId:n» keys.
 * They join the app's weak lessons in every plan input (EngineBridge.hostWeakLessons), so the existing weak-lesson share
 * gives those lessons a bigger part of the plan and more tests — inside the student's own daily time, never more hours.
 */
object TopicWeak {
    private const val PREFS = "kp_topic_weak"
    private const val KEY = "weak_keys"
    private const val WINDOW_DAYS = 90
    @Volatile private var cache: Set<String>? = null

    fun keys(ctx: Context): Set<String> {
        cache?.let { return it }
        val s = runCatching {
            ctx.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getStringSet(KEY, emptySet())?.toSet()
        }.getOrNull() ?: emptySet()
        cache = s
        return s
    }

    /** recomputes the weak set from the stored rows; true when it changed */
    suspend fun refresh(ctx: Context, db: AppDatabase, today: Long): Boolean {
        val rows = db.topicResults().since(today - WINDOW_DAYS)
        val weak = TopicScores.weakKeys(rows.map { TopicScores.Row(it.weakKey, it.epochDay, it.correct, it.wrong, it.blank) })
        if (weak == keys(ctx)) return false
        ctx.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putStringSet(KEY, HashSet(weak)).apply()
        cache = weak
        return true
    }
}
