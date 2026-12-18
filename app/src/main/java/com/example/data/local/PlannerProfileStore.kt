package com.example.data.local

import android.content.Context
import com.example.data.adaptive.PlannerProfile
import com.example.data.adaptive.StudentStartLevel
import com.example.data.adaptive.StudyGoalTrack
import com.example.util.StreakCalculator

/**
 * ذخیره‌ساز سبک و دائمی تنظیمات برنامه‌ریز هوشمند و تیک بلوک‌های امروز.
 * تیک بلوک‌های غیر-درسی (مثل مرور، آزمون جامع، تست شبانه) روزبه‌روز ریست می‌شود.
 */
class PlannerProfileStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadProfile(): PlannerProfile {
        val goal = runCatching {
            StudyGoalTrack.valueOf(prefs.getString(KEY_GOAL, StudyGoalTrack.FARHANGIAN_TOP.name)!!)
        }.getOrDefault(StudyGoalTrack.FARHANGIAN_TOP)

        val level = runCatching {
            StudentStartLevel.valueOf(prefs.getString(KEY_LEVEL, StudentStartLevel.SUB_ZERO.name)!!)
        }.getOrDefault(StudentStartLevel.SUB_ZERO)

        val dailyHours = prefs.getInt(KEY_DAILY_HOURS, 5).coerceIn(2, 12)
        val startHour = prefs.getInt(KEY_START_HOUR, 8).coerceIn(5, 19)
        val weakRaw = prefs.getStringSet(KEY_WEAK_SUBJECTS, emptySet()).orEmpty()
        val restDay = prefs.getInt(KEY_REST_DAY, 6).coerceIn(0, 6)
        val today = StreakCalculator.todayEpochDay()
        val emergencyDay = prefs.getLong(KEY_EMERGENCY_DAY, -1L)
        val emergencyHalf = emergencyDay == today && prefs.getBoolean(KEY_EMERGENCY_HALF, false)

        return PlannerProfile(
            goal = goal,
            level = level,
            dailyHours = dailyHours,
            startHour = startHour,
            weakSubjectIds = weakRaw.toSet(),
            restDayIndex = restDay,
            emergencyHalfMode = emergencyHalf
        )
    }

    fun saveProfile(profile: PlannerProfile) {
        val today = StreakCalculator.todayEpochDay()
        prefs.edit()
            .putString(KEY_GOAL, profile.goal.name)
            .putString(KEY_LEVEL, profile.level.name)
            .putInt(KEY_DAILY_HOURS, profile.dailyHours.coerceIn(2, 12))
            .putInt(KEY_START_HOUR, profile.startHour.coerceIn(5, 19))
            .putStringSet(KEY_WEAK_SUBJECTS, profile.weakSubjectIds)
            .putInt(KEY_REST_DAY, profile.restDayIndex.coerceIn(0, 6))
            .putLong(KEY_EMERGENCY_DAY, today)
            .putBoolean(KEY_EMERGENCY_HALF, profile.emergencyHalfMode)
            .apply()
    }

    /**
     * true when the student ever saved the old planner's settings (anything besides its default). Roadmap merge: on
     * Android 8+ these are kept (never deleted) and shown read-only under «بیشتر»; the ONE planner owns the time.
     */
    fun hasSaved(): Boolean = prefs.contains(KEY_DAILY_HOURS) || prefs.contains(KEY_LEVEL) ||
        prefs.contains(KEY_START_HOUR) || prefs.contains(KEY_WEAK_SUBJECTS)

    /** only the exam goal (taken over from the Konkur planner's own target), nothing else of the old planner's settings */
    fun saveGoal(goal: StudyGoalTrack) { prefs.edit().putString(KEY_GOAL, goal.name).apply() }

    /** planner repair: the goal the student saved here (null = never saved, only the default) */
    fun savedGoalName(): String? = prefs.getString(KEY_GOAL, null)

    /** planner repair: the goal last handed to the planner ([com.example.planner.bridge.GoalPushRule]) */
    fun lastPushedGoal(): String? = prefs.getString(KEY_GOAL_PUSHED, null)

    fun setLastPushedGoal(goal: String?) { prefs.edit().putString(KEY_GOAL_PUSHED, goal).apply() }

    fun loadTodayCompletedSlots(): Set<String> {
        val today = StreakCalculator.todayEpochDay()
        val savedDay = prefs.getLong(KEY_SLOTS_DAY, -1L)
        if (savedDay != today) return emptySet()
        return prefs.getStringSet(KEY_COMPLETED_SLOTS, emptySet()).orEmpty().toSet()
    }

    fun toggleTodaySlot(slotId: String): Set<String> {
        val today = StreakCalculator.todayEpochDay()
        val current = loadTodayCompletedSlots().toMutableSet()
        if (!current.add(slotId)) {
            current.remove(slotId)
        }
        prefs.edit()
            .putLong(KEY_SLOTS_DAY, today)
            .putStringSet(KEY_COMPLETED_SLOTS, current)
            .apply()
        return current
    }

    companion object {
        private const val PREFS_NAME = "smart_roadmap_planner_prefs"
        private const val KEY_GOAL = "goal"
        private const val KEY_LEVEL = "level"
        private const val KEY_DAILY_HOURS = "daily_hours"
        private const val KEY_START_HOUR = "start_hour"
        private const val KEY_WEAK_SUBJECTS = "weak_subjects"
        private const val KEY_REST_DAY = "rest_day"
        private const val KEY_EMERGENCY_DAY = "emergency_day"
        private const val KEY_EMERGENCY_HALF = "emergency_half"
        private const val KEY_SLOTS_DAY = "slots_day"
        private const val KEY_COMPLETED_SLOTS = "completed_slots"
        private const val KEY_GOAL_PUSHED = "goal_pushed_to_planner"
    }
}
