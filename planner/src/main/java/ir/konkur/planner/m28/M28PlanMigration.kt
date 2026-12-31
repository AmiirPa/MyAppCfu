package ir.konkur.planner.m28

import ir.konkur.engine.Level
import ir.konkur.engine.PlanSettings
import ir.konkur.engine.Target
import ir.konkur.engine.UserProfile
import ir.konkur.planner.bridge.PlannerLinkRules
import java.time.LocalDate

/**
 * v76: the planner tab is Moalem28's planner (PlannerConfig / PlanEngine, file `m28_planner.json`). A student who
 * already set up the Konkur planner (:planner — DataStore `kp_konkur_prefs`, Room db) keeps everything there untouched
 * (still readable by the old screens, widgets, alarms and backups); this pure function only SEEDS the new config once
 * from what the student already chose there, so the new planner opens on their own days, hours, exam date and levels
 * instead of a blank wizard.
 */
object M28PlanMigration {
    /** schema marker stored in [PlannerConfig]-less form by the view model (bump when the seed rules change) */
    const val VERSION = 1

    /**
     * @param profile the old planner's saved profile, or null when none was ever saved
     * @param settings the old planner's saved settings, or null
     * @param defaultExamJalali the app's estimated Konkur date (the working date while the student set none)
     */
    fun seed(
        profile: UserProfile?,
        settings: PlanSettings?,
        today: LocalDate,
        defaultExamJalali: String = "",
    ): PlannerConfig {
        val base = PlannerConfig()
        if (profile == null) {
            return base.copy(
                examDate = validJalali(settings?.konkurDateOverrideJalali) ?: "",
                placeholderDate = validJalali(defaultExamJalali) ?: "",
            )
        }
        val days = List(7) { i -> dayOf(profile, i) ?: base.days[i] }
        val levels = LinkedHashMap<String, Int>()
        profile.levels.forEach { (pid, lvl) ->
            val host = PlannerLinkRules.hostSubjectOfPlannerSubject(pid) ?: pid
            val v = levelOf(lvl)
            // several planner books can map to one host subject: the weakest wins
            levels[host] = minOf(levels[host] ?: v, v)
        }
        val split = when (profile.target) { Target.KONKUR -> 100; Target.FARHANGIAN -> 0; Target.BOTH -> 70 }
        // a date the student typed is «their» date; the app's estimated official date is only the working date
        val exam = validJalali(settings?.konkurDateOverrideJalali) ?: ""
        val wake = profile.wakeMinute.coerceIn(3 * 60, 12 * 60)
        val sleep = profile.sleepMinute.let { if (it < 12 * 60) 23 * 60 else it }.coerceIn(19 * 60, 24 * 60 - 1)
        val intervals = settings?.reviewIntervals?.filter { it > 0 }?.distinct()?.sorted()?.take(6)
        return base.copy(
            // a finished onboarding there = the student already answered the setup questions: skip the wizard
            setupDone = profile.onboardingDone,
            examDate = exam,
            placeholderDate = validJalali(defaultExamJalali) ?: "",
            days = days,
            wakeTime = wake,
            sleepStart = sleep,
            splitA28 = split,
            levels = levels,
            reviewIntervals = if (intervals.isNullOrEmpty()) base.reviewIntervals else intervals,
            testDay = (profile.weeklyReviewDay - 1).coerceIn(0, 6),
            createdDay = if (profile.onboardingDone) today.toEpochDay() else 0L,
        )
    }

    fun levelOf(l: Level): Int = when {
        l.isWeak -> -1
        l == Level.GOOD || l == Level.EXCELLENT -> 1
        else -> 0
    }

    private fun validJalali(s: String?): String? = s?.takeIf { it.isNotBlank() && Jalali.parse(it) != null }

    /** Saturday = 0 … Friday = 6 (DaySchedule.weekdayIndex is 1 = Saturday … 7 = Friday) */
    private fun dayOf(p: UserProfile, i: Int): DayProfile? {
        val d = p.week.firstOrNull { it.weekdayIndex == i + 1 } ?: return null
        if (d.isOff) return DayProfile(school = false, gaps = emptyList(), windows = emptyList(), rest = true)
        val busy = d.busy.filter { it.end > it.start }.minByOrNull { it.start }
        val school = busy != null && busy.start < 15 * 60
        val wins = d.windows.filter { it.end > it.start }.ifEmpty { listOfNotNull(d.studyWindow?.takeIf { it.end > it.start }) }
        val windows = if (wins.isEmpty()) {
            PlannerConfig().days[i].windows
        } else {
            wins.sortedBy { it.start }.take(4).map { w -> StudyWindow(kindOf(w.start), w.start, w.end, true) }
        }
        return DayProfile(
            school = school,
            schoolStart = busy?.start ?: (7 * 60 + 30),
            schoolEnd = busy?.end ?: (12 * 60 + 30),
            gaps = emptyList(),
            windows = windows,
            rest = false,
        )
    }

    private fun kindOf(start: Int): WindowKind = when {
        start < 12 * 60 -> WindowKind.MORNING
        start < 17 * 60 -> WindowKind.AFTERNOON
        start < 20 * 60 -> WindowKind.EVENING
        else -> WindowKind.NIGHT
    }
}

/** JSON of the Moalem28 planner file (the app module has no serialization runtime of its own). */
object M28PlannerJson {
    private val json = kotlinx.serialization.json.Json { ignoreUnknownKeys = true; encodeDefaults = true; coerceInputValues = true }
    fun decode(text: String): PlannerData = json.decodeFromString(PlannerData.serializer(), text)
    fun encode(d: PlannerData): String = json.encodeToString(PlannerData.serializer(), d)
    fun decodeConfig(text: String): PlannerConfig = json.decodeFromString(PlannerConfig.serializer(), text)
    fun encodeConfig(c: PlannerConfig): String = json.encodeToString(PlannerConfig.serializer(), c)
}
