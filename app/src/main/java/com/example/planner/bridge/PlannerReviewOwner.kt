package com.example.planner.bridge

import android.content.Context
import com.example.data.adaptive.ReviewCardState
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.normalizedSubjectId

/**
 * One review system (Android 8+, once the Konkur planner is set up): numbered textbook lessons of grades 10–12 are reviewed
 * on the planner's chain (+1 / +3 / +7 / +21, in «برنامه‌ی امروز»); this app's own review list keeps only everything else
 * (zero / foundation lessons, Farhangian, extra lessons). Below Android 8, or before the planner is set up, nothing changes.
 * The cards themselves are never deleted: answers inside lessons still move them, and a weak lesson still reaches the
 * planner as «تقویت».
 */
object PlannerReviewOwner {
    fun active(context: Context): Boolean =
        PlannerLaunch.available && runCatching { ir.konkur.planner.bridge.PlannerSync.plannerOwnsReviews(context.applicationContext) }.getOrDefault(false)

    fun ownedByPlanner(lessonId: String): Boolean {
        val l = runCatching { FlashcardAndQuizBank.lessonsById[lessonId] }.getOrNull() ?: return false
        return ir.konkur.planner.bridge.PlannerLinkRules.ownsHostLesson(l.normalizedSubjectId(), l.grade.number.takeIf { it in 10..12 },
            PlannerLessonNumbers.bookLessonNo(l))
    }

    fun withoutPlannerLessons(context: Context, cards: List<ReviewCardState>): List<ReviewCardState> =
        if (!active(context)) cards else cards.filterNot { ownedByPlanner(it.topicId) }
}
