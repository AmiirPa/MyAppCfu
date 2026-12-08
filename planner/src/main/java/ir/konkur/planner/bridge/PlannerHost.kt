package ir.konkur.planner.bridge

import android.content.Context

/**
 * integration (MyAppCfu): what the HOST app offers the planner. The planner library never depends on the host's classes;
 * the host implements this interface and names the class in its manifest:
 *
 * ```
 * <meta-data android:name="ir.konkur.planner.HOST" android:value="com.example.planner.bridge.MainAppPlannerHost" />
 * ```
 *
 * Every call may be made off the main thread and must not throw (the planner guards them anyway). All ids handed to the
 * planner are the host's own lesson ids; the planner stores none of the host's data.
 */
interface PlannerHost {
    /** the host lesson that teaches textbook lesson [ref], or null when the host has none */
    fun findLesson(context: Context, ref: TextbookLessonRef): HostLesson?

    /** the host lessons the student marked complete, each with the textbook lesson it teaches when known */
    fun completedLessons(context: Context): List<HostCompletedLesson>

    /** the host app's own spaced-review items due on or before [epochDay] (the ReviewScheduler queue) */
    fun dueReviews(context: Context, epochDay: Long): List<HostReview>

    /** opens host lesson [lessonId] in the host app; false when it cannot */
    fun openLesson(context: Context, lessonId: String): Boolean

    /**
     * the intent that opens the host's planner screen (the planner has no Activity of its own). The planner adds the
     * extras [ir.konkur.planner.PlannerEntry.EXTRA_ROUTE] and [ir.konkur.planner.PlannerEntry.EXTRA_TOKEN] and its own flags.
     */
    fun plannerIntent(context: Context): android.content.Intent

    /* ---- two-way sync (merge): the planner WRITES back to the host's single source of truth ---- */

    /**
     * The student logged planner study of host lesson [lesson]: [fraction] 0..1 of its textbook reading is done.
     * 1.0 → the host marks the lesson complete; less → the host may raise its own «how far» value. Never lowers anything.
     */
    fun onPlannerLessonStudied(context: Context, lesson: HostLesson, fraction: Double) {}

    /** The student logged a planner test block with answers: the host stores it as a test result of [hostSubjectId]. */
    fun onPlannerTestResult(context: Context, hostSubjectId: String, title: String, correct: Int, wrong: Int, blank: Int) {}

    /** lessons the host's own quizzes / diagnostic say are weak (low accuracy or failed reviews), weakest first */
    fun weakLessons(context: Context): List<HostWeakLesson> = emptyList()

    /**
     * The student did a planner review of host lesson [lesson]: the host may count it as one review of its own card for that
     * lesson (only when the card is due and was not reviewed today, so one review never counts twice).
     */
    fun onPlannerReviewDone(context: Context, lesson: HostLesson) {}

    /** host lesson ids the student reviewed in the HOST today (leaving out reviews the planner wrote through [onPlannerReviewDone]) */
    fun reviewedToday(context: Context): List<String> = emptyList()
}

/** a lesson the host thinks is weak: [accuracy] 0..1 over [attempts] answers in the host's own tests */
data class HostWeakLesson(val lessonId: String, val hostSubjectId: String, val title: String, val grade: Int?, val bookLessonNo: Int?,
                          val accuracy: Double, val attempts: Int)

/** one textbook lesson as the planner names it: book «arabi11», lesson 3 → grade 11, host subject «arabic» */
data class TextbookLessonRef(val bookId: String, val lessonNo: Int, val grade: Int, val hostSubjectId: String, val title: String)

data class HostLesson(val id: String, val subjectId: String, val title: String)

data class HostCompletedLesson(val lessonId: String, val hostSubjectId: String, val grade: Int?, val bookLessonNo: Int?)

data class HostReview(val itemId: String, val lessonId: String?, val hostSubjectId: String, val title: String, val dueEpochDay: Long)
