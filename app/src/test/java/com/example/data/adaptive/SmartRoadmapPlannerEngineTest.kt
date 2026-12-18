package com.example.data.adaptive

import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.LearningPath1406
import com.example.data.firebase.CloudLessonProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class SmartRoadmapPlannerEngineTest {

    @Test
    fun buildMasterPlan_coversAll100LearningPathStepsAcross5Phases() {
        val lessons = FlashcardAndQuizBank.allLessons
        val plan = SmartRoadmapPlannerEngine.buildMasterPlan(
            profile = PlannerProfile(
                goal = StudyGoalTrack.FARHANGIAN_TOP,
                level = StudentStartLevel.SUB_ZERO,
                dailyHours = 5,
                startHour = 8
            ),
            allLessons = lessons,
            lessonProgressMap = emptyMap(),
            todayDate = LocalDate.of(2026, 11, 28) // Saturday = شنبه
        )

        assertEquals(5, plan.roadmapPhases.size)
        val totalMilestones = plan.roadmapPhases.sumOf { it.milestones.size }
        assertEquals(LearningPath1406.steps.size, totalMilestones)
        assertTrue("Expected positive total path lessons", plan.totalPathLessons > 0)
        assertEquals(RoadmapPhaseStatus.CURRENT, plan.roadmapPhases.first().status)
    }

    @Test
    fun todaySchedule_startsAtConfiguredHourAndHasNoEmptyMicroSteps() {
        val lessons = FlashcardAndQuizBank.allLessons
        val plan = SmartRoadmapPlannerEngine.buildMasterPlan(
            profile = PlannerProfile(
                goal = StudyGoalTrack.HUMANITIES_TOP_RANK,
                level = StudentStartLevel.INTERMEDIATE,
                dailyHours = 6,
                startHour = 7
            ),
            allLessons = lessons,
            lessonProgressMap = emptyMap(),
            todayDate = LocalDate.of(2026, 11, 28) // شنبه
        )

        assertTrue("Today schedule should not be empty", plan.todaySchedule.slots.isNotEmpty())
        assertEquals("۰۷:۰۰", plan.todaySchedule.slots.first().startClock)
        plan.todaySchedule.slots.forEach { slot ->
            assertTrue("Slot ${slot.id} should have micro-steps", slot.microSteps.isNotEmpty())
            assertTrue("Slot ${slot.id} should have positive duration", slot.durationMinutes > 0)
        }
        // تمام ۷ روز هفته ساخته شده و روز جمعه (ایندکس ۶) روز آزمون جامع و تحلیل است
        assertEquals(7, plan.weeklySchedules.size)
        assertTrue(plan.weeklySchedules[6].isRestOrReviewDay)
        assertTrue(plan.weeklySchedules[6].slots.any { it.kind == SmartBlockKind.MOCK_AND_ANALYSIS })
    }

    @Test
    fun weakSubjectBoost_increasesWeeklyAllocationAndEmergencyModeCompressesToday() {
        val lessons = FlashcardAndQuizBank.allLessons
        val basePlan = SmartRoadmapPlannerEngine.buildMasterPlan(
            profile = PlannerProfile(dailyHours = 6, weakSubjectIds = emptySet()),
            allLessons = lessons,
            lessonProgressMap = emptyMap(),
            todayDate = LocalDate.of(2026, 11, 28)
        )
        val boostedPlan = SmartRoadmapPlannerEngine.buildMasterPlan(
            profile = PlannerProfile(dailyHours = 6, weakSubjectIds = setOf("math"), emergencyHalfMode = true),
            allLessons = lessons,
            lessonProgressMap = emptyMap(),
            todayDate = LocalDate.of(2026, 11, 28)
        )

        val baseMath = basePlan.subjectAllocations.first { it.subjectId == "math" }
        val boostedMath = boostedPlan.subjectAllocations.first { it.subjectId == "math" }
        assertTrue("Boosted math minutes (${boostedMath.weeklyMinutes}) should exceed base (${baseMath.weeklyMinutes})",
            boostedMath.weeklyMinutes > baseMath.weeklyMinutes)
        assertTrue(boostedMath.isWeakBoosted)
        assertTrue(
            "Emergency half mode (${boostedPlan.todaySchedule.totalStudyMinutes}m) should be shorter than normal (${basePlan.todaySchedule.totalStudyMinutes}m)",
            boostedPlan.todaySchedule.totalStudyMinutes < basePlan.todaySchedule.totalStudyMinutes
        )
    }

    @Test
    fun completedLessons_advanceRoadmapProgressAndAreSkippedInQueue() {
        val lessons = FlashcardAndQuizBank.allLessons
        val firstStepLessonIds = LearningPath1406.steps.first().lessonIds
        val progress = firstStepLessonIds.associateWith { id ->
            CloudLessonProgress(
                id = id,
                userId = "test",
                lessonId = id,
                subjectId = "math",
                isCompleted = true,
                masteryPercent = 100
            )
        }

        val plan = SmartRoadmapPlannerEngine.buildMasterPlan(
            profile = PlannerProfile(dailyHours = 5, level = StudentStartLevel.SUB_ZERO),
            allLessons = lessons,
            lessonProgressMap = progress,
            todayDate = LocalDate.of(2026, 11, 28)
        )

        val firstMilestone = plan.roadmapPhases.first().milestones.first()
        assertTrue("First milestone should be completed", firstMilestone.isDone)
        assertEquals(firstStepLessonIds.size, plan.totalPathDoneLessons)
        val scheduledLessonIds = plan.todaySchedule.slots.mapNotNull { it.lessonId }.toSet()
        firstStepLessonIds.forEach { doneId ->
            assertTrue("Completed lesson $doneId should not be scheduled again as new study", doneId !in scheduledLessonIds)
        }
    }

    @Test
    fun todaySchedule_takesTheNextLessonsWhateverTheWeekday() {
        val lessons = FlashcardAndQuizBank.allLessons
        val profile = PlannerProfile(dailyHours = 5, level = StudentStartLevel.SUB_ZERO)
        val saturday = SmartRoadmapPlannerEngine.buildMasterPlan(
            profile = profile, allLessons = lessons, lessonProgressMap = emptyMap(),
            todayDate = LocalDate.of(2026, 11, 28) // شنبه
        )
        val wednesday = SmartRoadmapPlannerEngine.buildMasterPlan(
            profile = profile, allLessons = lessons, lessonProgressMap = emptyMap(),
            todayDate = LocalDate.of(2026, 12, 2) // چهارشنبه
        )
        assertEquals(4, wednesday.todayDayIndex)
        val satToday = saturday.todaySchedule.slots.mapNotNull { it.lessonId }
        val wedToday = wednesday.todaySchedule.slots.mapNotNull { it.lessonId }
        assertTrue("Today should have lessons", wedToday.isNotEmpty())
        // the next lessons of the queue go to TODAY, not to the days of this week that already passed
        assertEquals(satToday, wedToday)
        // the week is still listed Saturday → Friday
        assertEquals((0..6).toList(), wednesday.weeklySchedules.map { it.dayIndex })
    }

    /** roadmap merge: the roadmap-only view has the classic roadmap's progress but no daily hours / «روز تا اتمام» */
    @Test
    fun roadmapOnly_sameProgressAsClassicPlan_withoutPaceEstimates() {
        val lessons = FlashcardAndQuizBank.allLessons
        val firstStepLessonIds = LearningPath1406.steps.first().lessonIds
        val progress = firstStepLessonIds.associateWith { id ->
            CloudLessonProgress(id = id, userId = "test", lessonId = id, subjectId = "math", isCompleted = true, masteryPercent = 100)
        }
        val classic = SmartRoadmapPlannerEngine.buildMasterPlan(
            profile = PlannerProfile(dailyHours = 5),
            allLessons = lessons,
            lessonProgressMap = progress,
            todayDate = LocalDate.of(2026, 11, 28)
        )
        val only = SmartRoadmapPlannerEngine.buildRoadmapOnly(lessons, progress)

        assertEquals(5, only.size)
        assertEquals(classic.roadmapPhases.map { it.doneLessons }, only.map { it.doneLessons })
        assertEquals(classic.roadmapPhases.map { it.totalLessons }, only.map { it.totalLessons })
        assertEquals(classic.roadmapPhases.map { it.status }, only.map { it.status })
        assertEquals(firstStepLessonIds.size, only.sumOf { it.doneLessons })
        assertTrue("no pace estimate without daily hours", only.all { it.estimatedDaysAtCurrentPace == 0 })
        assertTrue("classic plan still estimates", classic.roadmapPhases.any { it.estimatedDaysAtCurrentPace > 0 })
    }
}
