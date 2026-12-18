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

    /** the host's own short name of subject [hostSubjectId] (its «دروس» tab), so the planner shows the same names; null = unknown */
    fun subjectName(context: Context, hostSubjectId: String): String? = null

    /**
     * the host lessons the student marked complete, each with the textbook lesson it teaches when known. May throw when the
     * host cannot read its progress: a failed read must never look like «nothing is complete» (v58.1 undo of an untick).
     */
    fun completedLessons(context: Context): List<HostCompletedLesson>

    /** v58.1: the signed-in account (or "" for one local profile); the untick undo only touches what this account added */
    fun accountKey(context: Context): String = ""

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

    /* ---- one system of each (de-duplication, Android 8+): what the host hands over once, and what the planner shows ---- */

    /** the host's own unfinished to-do study tasks (its old «کارهای روزانه» list), first-run sample tasks left out */
    fun manualTasks(context: Context): List<HostManualTask> = emptyList()

    /** review history of the host's textbook lessons (its question review boxes), moved once into the planner's review chain */
    fun reviewHistory(context: Context): List<HostReviewHistory> = emptyList()

    /** lines for the planner's ONE report from the host's own evidence (questions inside lessons, achievements); never planner data */
    fun reportLines(context: Context): List<HostReportLine> = emptyList()

    /** lines the student wrote on the host's old home-screen widget (moved into the planner's quotes as «جمله‌ی خودت») */
    fun oldWidgetNotes(context: Context): List<String> = emptyList()

    /** true when the host's old home-screen widget had been placed (the planner then says once where its widgets are) */
    fun hadOldWidget(context: Context): Boolean = false

    /**
     * the host's own appearance settings (its «ظاهر»: light / dark / follow the phone, and its Persian font), so the
     * planner's widgets and notification cards look like the rest of the app instead of a separate app; null = unknown
     */
    fun appearance(context: Context): HostAppearance? = null

    /**
     * the host's colour (ARGB) of subject [hostSubjectId] — the colour its lesson lists use — so a subject has ONE colour
     * across the app (planner rows, week table, widgets); null = unknown. The student's own planner colour still wins.
     */
    fun subjectColor(context: Context, hostSubjectId: String): Int? = null
}

/**
 * the host's look: [dark] true / false = the host forces dark / light, null = it follows the phone; [font] = the planner
 * font id of the host's Persian font («vazirmatn», «estedad», «shabnam» …, or «file:/…» for a font file such as the host's
 * «نون» or a font the student imported), null = none the planner has.
 * [accent] / [accent2] = the host's colour theme (ARGB of its primary / tertiary) for widgets and notification cards, null =
 * unknown; [dynamicColor] = the host uses the phone's wallpaper colours (Android 12+).
 * [weekStart] = the host's «شروع هفته» (0 شنبه, 1 یکشنبه, 2 دوشنبه); [persianDigits] = the host's «اعداد فارسی».
 */
data class HostAppearance(
    val dark: Boolean?, val font: String?,
    val accent: Int? = null, val accent2: Int? = null, val dynamicColor: Boolean = false,
    val weekStart: Int = 0, val persianDigits: Boolean = true,
    /** the host's accents in its dark scheme (widgets / notification cards at night or in a dark look); null = same as [accent] */
    val accentDark: Int? = null, val accent2Dark: Int? = null
)

/** one unfinished to-do task of the host: [id] is stable (used so a task is moved only once) */
data class HostManualTask(val id: String, val title: String, val minutes: Int, val hostSubjectId: String, val note: String?)

/** reviews of one host textbook lesson: [goodReviews] successful reviews in a row (its review box − 1), last one on [lastReviewEpochDay] */
data class HostReviewHistory(val lessonId: String, val hostSubjectId: String, val grade: Int?, val bookLessonNo: Int?,
                             val goodReviews: Int, val lastReviewEpochDay: Long)

/** one line of the host's part of the report («درس‌های کامل‌شده» · «۲۴») with an optional short note */
data class HostReportLine(val title: String, val value: String, val note: String? = null)

/** a lesson the host thinks is weak: [accuracy] 0..1 over [attempts] answers in the host's own tests */
data class HostWeakLesson(val lessonId: String, val hostSubjectId: String, val title: String, val grade: Int?, val bookLessonNo: Int?,
                          val accuracy: Double, val attempts: Int)

/** one textbook lesson as the planner names it: book «arabi11», lesson 3 → grade 11, host subject «arabic» */
data class TextbookLessonRef(val bookId: String, val lessonNo: Int, val grade: Int, val hostSubjectId: String, val title: String)

data class HostLesson(val id: String, val subjectId: String, val title: String)

data class HostCompletedLesson(val lessonId: String, val hostSubjectId: String, val grade: Int?, val bookLessonNo: Int?)

data class HostReview(val itemId: String, val lessonId: String?, val hostSubjectId: String, val title: String, val dueEpochDay: Long)
