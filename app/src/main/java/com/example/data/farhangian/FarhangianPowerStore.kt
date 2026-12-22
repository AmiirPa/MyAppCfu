package com.example.data.farhangian

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Immutable
data class FarhangianPowerSnapshot(
    val masteredInterviewIds: Set<String> = emptySet(),
    val completedHabitsToday: Set<String> = emptySet(),
    val solvedIqIds: Set<String> = emptySet(),
    val totalXp: Int = 0,
    val streakDays: Int = 0,
    val bestMockPercent: Float? = null,
    val mockAttemptsCount: Int = 0
) {
    val rankInfo: Pair<String, Int> get() = FarhangianMath.rankForXp(totalXp)
    val interviewPercent: Float get() = if (FarhangianPowerData.interviewQuestions.isEmpty()) 0f else (masteredInterviewIds.size.toFloat() / FarhangianPowerData.interviewQuestions.size) * 100f
}

class FarhangianPowerStore(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _snapshot = MutableStateFlow(loadSnapshot())
    val snapshot: StateFlow<FarhangianPowerSnapshot> = _snapshot.asStateFlow()

    private fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun loadSnapshot(): FarhangianPowerSnapshot {
        val today = todayKey()
        val savedHabitDay = prefs.getString(KEY_HABIT_DAY, null)
        val habitsToday = if (savedHabitDay == today) {
            prefs.getStringSet(KEY_HABITS_TODAY, emptySet()).orEmpty().toSet()
        } else {
            emptySet()
        }
        val best = if (prefs.contains(KEY_BEST_MOCK)) prefs.getFloat(KEY_BEST_MOCK, 0f) else null
        return FarhangianPowerSnapshot(
            masteredInterviewIds = prefs.getStringSet(KEY_MASTERED_INTERVIEW, emptySet()).orEmpty().toSet(),
            completedHabitsToday = habitsToday,
            solvedIqIds = prefs.getStringSet(KEY_SOLVED_IQ, emptySet()).orEmpty().toSet(),
            totalXp = prefs.getInt(KEY_XP, 0),
            streakDays = prefs.getInt(KEY_STREAK, 0),
            bestMockPercent = best,
            mockAttemptsCount = prefs.getInt(KEY_MOCK_ATTEMPTS, 0)
        )
    }

    fun toggleHabit(habit: PowerHabit) {
        val today = todayKey()
        val prevDay = prefs.getString(KEY_HABIT_DAY, null)
        val current = if (prevDay == today) {
            prefs.getStringSet(KEY_HABITS_TODAY, emptySet()).orEmpty().toMutableSet()
        } else {
            mutableSetOf()
        }
        var xp = prefs.getInt(KEY_XP, 0)
        var streak = prefs.getInt(KEY_STREAK, 0)
        if (current.contains(habit.id)) {
            current.remove(habit.id)
            xp = (xp - habit.xpReward).coerceAtLeast(0)
        } else {
            current.add(habit.id)
            xp += habit.xpReward
            if (prevDay != today) {
                streak += 1
            }
        }
        prefs.edit()
            .putString(KEY_HABIT_DAY, today)
            .putStringSet(KEY_HABITS_TODAY, current)
            .putInt(KEY_XP, xp)
            .putInt(KEY_STREAK, streak)
            .apply()
        _snapshot.value = loadSnapshot()
    }

    fun toggleInterviewMastered(id: String) {
        val current = prefs.getStringSet(KEY_MASTERED_INTERVIEW, emptySet()).orEmpty().toMutableSet()
        var xp = prefs.getInt(KEY_XP, 0)
        if (current.contains(id)) {
            current.remove(id)
        } else {
            current.add(id)
            xp += 15
        }
        prefs.edit()
            .putStringSet(KEY_MASTERED_INTERVIEW, current)
            .putInt(KEY_XP, xp)
            .apply()
        _snapshot.value = loadSnapshot()
    }

    fun recordIqSolved(id: String) {
        val current = prefs.getStringSet(KEY_SOLVED_IQ, emptySet()).orEmpty().toMutableSet()
        if (!current.contains(id)) {
            current.add(id)
            val xp = prefs.getInt(KEY_XP, 0) + 15
            prefs.edit()
                .putStringSet(KEY_SOLVED_IQ, current)
                .putInt(KEY_XP, xp)
                .apply()
            _snapshot.value = loadSnapshot()
        }
    }

    fun recordMockAttempt(netPercent: Float) {
        val attempts = prefs.getInt(KEY_MOCK_ATTEMPTS, 0) + 1
        val prevBest = if (prefs.contains(KEY_BEST_MOCK)) prefs.getFloat(KEY_BEST_MOCK, -100f) else -100f
        val newBest = maxOf(prevBest, netPercent)
        val xp = prefs.getInt(KEY_XP, 0) + 50
        prefs.edit()
            .putInt(KEY_MOCK_ATTEMPTS, attempts)
            .putFloat(KEY_BEST_MOCK, newBest)
            .putInt(KEY_XP, xp)
            .apply()
        _snapshot.value = loadSnapshot()
    }

    companion object {
        private const val PREFS_NAME = "farhangian_power_prefs"
        private const val KEY_MASTERED_INTERVIEW = "mastered_interview"
        private const val KEY_HABIT_DAY = "habit_day"
        private const val KEY_HABITS_TODAY = "habits_today"
        private const val KEY_SOLVED_IQ = "solved_iq"
        private const val KEY_XP = "total_xp"
        private const val KEY_STREAK = "streak_days"
        private const val KEY_BEST_MOCK = "best_mock_pct"
        private const val KEY_MOCK_ATTEMPTS = "mock_attempts"

        @Volatile
        private var instance: FarhangianPowerStore? = null

        fun get(context: Context): FarhangianPowerStore =
            instance ?: synchronized(this) {
                instance ?: FarhangianPowerStore(context).also { instance = it }
            }
    }
}
