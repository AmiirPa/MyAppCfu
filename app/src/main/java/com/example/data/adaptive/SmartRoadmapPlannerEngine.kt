package com.example.data.adaptive

import com.example.data.curriculum.LearningPath1406
import com.example.data.curriculum.LearningPathStatus
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.ZeroLesson
import com.example.data.curriculum.normalizedSubjectId
import com.example.data.firebase.CloudExamResult
import com.example.data.firebase.CloudLessonProgress
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

/** هدف اصلی داوطلب برای تنظیم وزن‌دهی هوشمند دروس. */
enum class StudyGoalTrack(
    val title: String,
    val shortTitle: String,
    val subtitle: String
) {
    FARHANGIAN_TOP(
        title = "قبولی قطعی فرهنگیان ۱۴۰۶",
        shortTitle = "فرهنگیان",
        subtitle = "تمرکز ویژه روی هوش و استعداد معلمی، قرائتی و ضرایب طلایی نهایی"
    ),
    HUMANITIES_TOP_RANK(
        title = "رتبه زیر ۱۰۰۰ انسانی (حقوق/روان‌شناسی)",
        shortTitle = "رتبه برتر",
        subtitle = "بیشترین وزن روی دروس ترازآور اختصاصی (فنون، عربی، ریاضی، فلسفه) و نهایی ۲۰"
    ),
    NAHAEE_TWENTY(
        title = "شکار معدل ۲۰ امتحانات نهایی",
        shortTitle = "نهایی ۲۰",
        subtitle = "تمرکز بر ۶۰٪ سوابق تحصیلی (فارسی ۱۸.۶۴، دینی ۱۴.۲۳، فنون ۱۰.۴۳، زبان ۱۰.۱۷)"
    ),
    ZERO_TO_SAFE(
        title = "از زیرِ صفر تا قبولی مطمئن",
        shortTitle = "از زیر صفر",
        subtitle = "شروع آرام از پیش‌نیازها و پایه‌سازی بدون فشار تا تسلط کامل"
    )
}

/** سطح فعلی داوطلب برای تعیین نقطه شروع هوشمند در نقشه راه. */
enum class StudentStartLevel(
    val title: String,
    val subtitle: String
) {
    SUB_ZERO("از زیرِ صفر", "شروع از فاز ۰ (پیش‌نیازهای ریاضی، عربی، عروض و زبان)"),
    INTERMEDIATE("پایه متوسط", "شروع سریع از دهم و یازدهم + رفع نقاط ضعف"),
    ADVANCED("قوی و جمع‌بندی", "تمرکز روی دوازدهم، نهایی ۲۰، فرهنگیان و تست‌های زمان‌دار")
}

/** پروفایل شخصی‌سازی‌شدهٔ برنامه‌ریز هوشمند (ذخیرهٔ دائمی). */
data class PlannerProfile(
    val goal: StudyGoalTrack = StudyGoalTrack.FARHANGIAN_TOP,
    val level: StudentStartLevel = StudentStartLevel.SUB_ZERO,
    val dailyHours: Int = 5,
    val startHour: Int = 8,
    val weakSubjectIds: Set<String> = emptySet(),
    val restDayIndex: Int = 6, // 0=شنبه .. 6=جمعه
    val emergencyHalfMode: Boolean = false
)

/** نوع هر بلوک زمانی در برنامهٔ مو به مو. */
enum class SmartBlockKind(val label: String) {
    SPACED_REVIEW("مرور هوشمند لایتنر"),
    PREREQUISITE_FIX("رفع ضعف پیش‌نیاز"),
    DEEP_STUDY("مطالعهٔ عمیق مفهومی"),
    TIMED_TEST("تست‌زنی آموزشی و زمان‌دار"),
    NAHAEE_WRITING("تشریحی امتحان نهایی"),
    FARHANGIAN_SPECIAL("اختصاصی فرهنگیان"),
    MOCK_AND_ANALYSIS("آزمون جامع + تحلیل"),
    SHORT_BREAK("استراحت و بازیابی ذهن")
}

/** یک بلوک دقیق ساعتی-دقیقه‌ای در برنامهٔ مو به مو. */
data class TimeBlockedSlot(
    val id: String,
    val startClock: String,
    val endClock: String,
    val durationMinutes: Int,
    val kind: SmartBlockKind,
    val subjectId: String,
    val subjectTitle: String,
    val lessonId: String?,
    val title: String,
    val microSteps: List<String>,
    val rationale: String,
    val recommendedTests: Int,
    val isCompleted: Boolean
)

/** برنامهٔ کامل یک روز از هفته. */
data class DaySchedulePlan(
    val dayIndex: Int,
    val dayName: String,
    val focusTheme: String,
    val isRestOrReviewDay: Boolean,
    val totalStudyMinutes: Int,
    val totalRecommendedTests: Int,
    val slots: List<TimeBlockedSlot>
)

enum class RoadmapPhaseStatus { COMPLETED, CURRENT, UPCOMING }

/** یک ایستگاه شماره‌دار درون فازهای نقشه راه. */
data class RoadmapMilestoneView(
    val stepNumber: Int,
    val title: String,
    val subjectId: String,
    val doneLessons: Int,
    val totalLessons: Int,
    val nextLessonId: String?,
    val nextLessonTitle: String?,
    val lessons: List<ZeroLesson>,
    val isDone: Boolean,
    val isCurrent: Boolean
)

/** یکی از ۵ فاز کلان نقشهٔ راه ۱۴۰۶. */
data class RoadmapPhaseView(
    val phaseIndex: Int,
    val badge: String,
    val title: String,
    val subtitle: String,
    val stepRangeLabel: String,
    val targetOutcome: String,
    val estimatedDaysAtCurrentPace: Int,
    val doneLessons: Int,
    val totalLessons: Int,
    val status: RoadmapPhaseStatus,
    val nextLessonId: String?,
    val milestones: List<RoadmapMilestoneView>
) {
    val fraction: Float get() = if (totalLessons == 0) 0f else doneLessons.toFloat() / totalLessons
}

/** سهم هفتگی هر درس بر اساس ضرایب واقعی کنکور و نهایی ۱۴۰۶. */
data class SubjectTimeAllocation(
    val subjectId: String,
    val subjectTitle: String,
    val weeklyMinutes: Int,
    val sharePercent: Int,
    val coefficientNote: String,
    val isWeakBoosted: Boolean
)

/** خروجی یکپارچهٔ موتور برنامه‌ریز هوشمند و نقشهٔ راه مو به مو. */
data class MasterSmartPlan(
    val profile: PlannerProfile,
    val todayDayIndex: Int,
    val daysToKonkoor1406: Int,
    val daysToNahaee1406: Int,
    val totalPathDoneLessons: Int,
    val totalPathLessons: Int,
    val projectedCompletionDays: Int,
    val todaySchedule: DaySchedulePlan,
    val weeklySchedules: List<DaySchedulePlan>,
    val roadmapPhases: List<RoadmapPhaseView>,
    val subjectAllocations: List<SubjectTimeAllocation>,
    val smartCoachingAdvice: String
) {
    val overallRoadmapFraction: Float
        get() = if (totalPathLessons == 0) 0f else totalPathDoneLessons.toFloat() / totalPathLessons
}

/**
 * موتور برنامه‌ریز هوشمند «مو به مو» و نقشهٔ راه ۵ فازی کنکور انسانی و فرهنگیان ۱۴۰۶.
 *
 * ویژگی‌ها:
 * ۱) زمان‌بندی دقیق ساعتی-دقیقه‌ای (Time-Blocking) با استراحت‌های علمی بین هر بلوک
 * ۲) اولویت‌بندی واقعی بر اساس ضرایب رسمی کنکور و نهایی ۱۴۰۶ + بوست ۴۰٪ نقاط ضعف
 * ۳) اتصال مستقیم هر بلوک به درس‌های واقعی بانک درسی و صف مرور لایتنر
 * ۴) چیدمان شناختی: دروس تحلیلی سنگین (ریاضی، فلسفه/منطق، عربی، فنون) در اوج انرژی صبح
 * ۵) نقشهٔ راه ۵ فازی متصل به تمام ۱۰۰ ایستگاه مسیر ۱۴۰۶ با محاسبهٔ زندهٔ روزهای باقی‌مانده
 */
object SmartRoadmapPlannerEngine {

    private val PERSIAN_WEEK_DAYS = listOf(
        "شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه"
    )

    // دروس تحلیلی سنگین — بهترین زمان مطالعه: بلوک‌های ابتدایی روز
    private val HEAVY_ANALYTICAL_SUBJECTS = setOf(
        "math", "arabic", "fonoon", "arooz", "philosophy", "logic", "economics"
    )

    // پیش‌فرض‌های برنامه‌ریز (۲ خرداد و ۱۱ تیر ۱۴۰۶، غیررسمی). صفحه تاریخ‌های واقعی را از HostExamDates می‌دهد —
    // همان تاریخی که برنامه‌ریز با آن برنامه می‌چیند و شمارش «امروز» نشان می‌دهد.
    val DEFAULT_NAHAEE_1406_DATE: LocalDate = LocalDate.of(2027, 5, 23)
    val DEFAULT_KONKOOR_1406_DATE: LocalDate = LocalDate.of(2027, 7, 2)

    private data class PhaseSpec(
        val index: Int,
        val badge: String,
        val title: String,
        val subtitle: String,
        val range: IntRange,
        val targetOutcome: String
    )

    private val PHASE_SPECS = listOf(
        PhaseSpec(
            index = 0,
            badge = "فاز ۰",
            title = "شالوده‌سازی از زیرِ صفر",
            subtitle = "پیش‌نیازهای حیاتی ریاضی، عربی، عروض، زبان و منطق",
            range = 1..15,
            targetOutcome = "رفع کامل قفل‌های پایه تا دیگر در هیچ درس دهم تا دوازدهمی گیر نکنی"
        ),
        PhaseSpec(
            index = 1,
            badge = "فاز ۱",
            title = "تسلط کامل پایه دهم انسانی",
            subtitle = "فنون ۱، عربی ۱، منطق، ریاضی ۱، اقتصاد، تاریخ، جغرافیا، جامعه‌شناسی ۱ و عمومی‌ها",
            range = 16..35,
            targetOutcome = "تسلط مفهومی + تست‌های آموزشی کل کتاب‌های دهم (حدود ۳۰٪ کنکور)"
        ),
        PhaseSpec(
            index = 2,
            badge = "فاز ۲",
            title = "فتح پایه یازدهم + آمادگی نهایی",
            subtitle = "فنون ۲، عربی ۲، فلسفه ۱، ریاضی ۲، روان‌شناسی، تاریخ ۲، جغرافیا ۲، جامعه ۲ و عمومی‌ها",
            range = 36..55,
            targetOutcome = "تسلط تستی و تشریحی پایه یازدهم با آمادگی کامل برای امتحانات نهایی"
        ),
        PhaseSpec(
            index = 3,
            badge = "فاز ۳",
            title = "پایه دوازدهم + شکار معدل ۲۰ نهایی",
            subtitle = "کل دروس دوازدهم با اولویت ضرایب طلایی فارسی (۱۸.۶۴)، دینی (۱۴.۲۳)، فنون (۱۰.۴۳) و زبان (۱۰.۱۷)",
            range = 56..75,
            targetOutcome = "تضمین تراز سوابق تحصیلی بالای ۹۵۰۰ + پوشش کامل مباحث دوازدهم کنکور"
        ),
        PhaseSpec(
            index = 4,
            badge = "فاز ۴",
            title = "اختصاصی فرهنگیان، جمع‌بندی و شبیه‌ساز",
            subtitle = "هوش و استعداد معلمی، مهارت معلمی قرائتی، جمع‌بندی سریع و آزمون‌های کنکور ۱۳۹۸–۱۴۰۵",
            range = 76..100,
            targetOutcome = "تسلط بر دفترچه اختصاصی فرهنگیان، مدیریت زمان نقصانی و شبیه‌سازی روز کنکور"
        )
    )

    private data class SubjectWeightSpec(
        val subjectId: String,
        val baseWeight: Double,
        val coeffNote: String
    )

    private val CORE_SUBJECT_SPECS = listOf(
        SubjectWeightSpec("fonoon", 14.5, "ضریب ۸ کنکور • ۱۰.۴۳ نهایی دوازدهم"),
        SubjectWeightSpec("arabic", 13.0, "ضریب ۵ کنکور • ۷.۸۰ نهایی دوازدهم"),
        SubjectWeightSpec("math", 12.0, "ضریب ۶ کنکور • ۵.۱۶ نهایی دوازدهم"),
        SubjectWeightSpec("philosophy", 11.5, "ضریب ۵ کنکور (با منطق) • ۵.۶۲ نهایی"),
        SubjectWeightSpec("farsi", 11.0, "ضریب ۱۸.۶۴ نهایی (بزرگ‌ترین ضریب سوابق)"),
        SubjectWeightSpec("dini", 9.0, "ضریب ۱۴.۲۳ نهایی (دومین ضریب سوابق)"),
        SubjectWeightSpec("farhangian", 9.0, "دفترچه اختصاصی فرهنگیان (هوش + قرائتی)"),
        SubjectWeightSpec("english", 7.5, "ضریب ۱۰.۱۷ نهایی دوازدهم"),
        SubjectWeightSpec("sociology", 6.5, "ضریب ۵ کنکور • ۵.۵۲ نهایی دوازدهم"),
        SubjectWeightSpec("history", 6.0, "ضریب ۵ کنکور (با جغرافیا) • ۵.۴۰ نهایی"),
        SubjectWeightSpec("psychology", 5.5, "ضریب ۲ کنکور (درصدآور سریع)"),
        SubjectWeightSpec("economics", 5.5, "ضریب ۲ کنکور (تست‌های فرمولی سریع)"),
        SubjectWeightSpec("geography", 5.0, "ضریب ۵ کنکور (با تاریخ) • ۴.۸۵ نهایی")
    )

    fun buildMasterPlan(
        profile: PlannerProfile,
        allLessons: List<ZeroLesson>,
        lessonProgressMap: Map<String, CloudLessonProgress>,
        dueReviews: List<ReviewCardState> = emptyList(),
        examResults: List<CloudExamResult> = emptyList(),
        completedTodaySlotIds: Set<String> = emptySet(),
        todayDate: LocalDate = LocalDate.now(),
        konkoorDate: LocalDate = DEFAULT_KONKOOR_1406_DATE,
        nahaeeDate: LocalDate = DEFAULT_NAHAEE_1406_DATE
    ): MasterSmartPlan {
        val lessonById = allLessons.associateBy { it.id }

        // روز هفته به شمسی: شنبه=۰ .. جمعه=۶
        val todayDayIndex = when (todayDate.dayOfWeek.value) {
            6 -> 0 // Saturday = شنبه
            7 -> 1 // Sunday = یکشنبه
            1 -> 2 // Monday = دوشنبه
            2 -> 3 // Tuesday = سه‌شنبه
            3 -> 4 // Wednesday = چهارشنبه
            4 -> 5 // Thursday = پنجشنبه
            else -> 6 // Friday = جمعه
        }

        val daysToNahaee = ChronoUnit.DAYS.between(todayDate, nahaeeDate).toInt().coerceAtLeast(1)
        val daysToKonkoor = ChronoUnit.DAYS.between(todayDate, konkoorDate).toInt().coerceAtLeast(1)

        // شناسایی خودکار دروس ضعیف از کارنامه آزمون‌های واقعی + انتخاب دستی کاربر
        val autoWeakFromExams = examResults
            .groupBy { it.subjectId }
            .filter { (subId, list) ->
                subId != "all" && list.isNotEmpty() && list.map { it.scorePercent }.average() < 55.0
            }
            .keys
        val effectiveWeakSubjects = profile.weakSubjectIds + autoWeakFromExams

        // ۱) ساخت نقشه راه ۵ فازی با وضعیت زنده هر ایستگاه
        val roadmapPhases = buildRoadmapPhases(
            dailyHours = profile.dailyHours,
            lessonById = lessonById,
            lessonProgressMap = lessonProgressMap
        )
        val totalPathLessons = roadmapPhases.sumOf { it.totalLessons }
        val totalPathDone = roadmapPhases.sumOf { it.doneLessons }
        val remainingPathLessons = (totalPathLessons - totalPathDone).coerceAtLeast(0)

        // ۲) صف اولویت‌بندی‌شده درس‌های باقی‌مانده بر اساس سطح، هدف و نقاط ضعف
        val prioritizedQueue = buildPrioritizedLessonQueue(
            profile = profile,
            roadmapPhases = roadmapPhases,
            lessonProgressMap = lessonProgressMap,
            weakSubjects = effectiveWeakSubjects
        )

        // برآورد واقعی روزهای لازم برای اتمام کل مسیر با ساعت مطالعه فعلی
        val effectiveDailyMinutes = (profile.dailyHours.coerceIn(2, 12) * 60)
        val avgLessonTotalCostMinutes = 42 // درسنامه + تمرین + مرور اولیه
        val remainingStudyMinutes = remainingPathLessons * avgLessonTotalCostMinutes
        val projectedDays = if (remainingPathLessons == 0) 0
        else ceil(remainingStudyMinutes.toDouble() / (effectiveDailyMinutes * 0.72)).toInt().coerceAtLeast(1)

        // ۳) محاسبه سهم هفتگی هوشمند هر درس بر اساس هدف و ضرایب
        val allocations = buildSubjectAllocations(profile, effectiveWeakSubjects)

        // ۴) ساخت برنامهٔ مو به موی ۷ روز هفته (هر روز با درس‌های جدید و پیوسته از صف)
        val cursor = QueueCursor(prioritizedQueue)
        // ترتیب ساخت از «امروز» شروع می‌شود (امروز، فردا، … و روزهای گذشتهٔ هفته در آخر) تا درس‌های بعدیِ صف اول به
        // امروز برسند؛ قبلاً از شنبه ساخته می‌شد و مثلاً چهارشنبه، درس‌های بعدی را شنبه تا سه‌شنبهٔ گذشته برمی‌داشتند و
        // برنامهٔ امروز از وسط صف شروع می‌شد. خروجی همچنان به ترتیب شنبه تا جمعه است.
        val buildOrder = (0..6).map { (todayDayIndex + it) % 7 }
        val weeklySchedules = buildOrder.map { dayIdx ->
            val isToday = dayIdx == todayDayIndex
            val isRestDay = dayIdx == profile.restDayIndex
            val targetMinutes = when {
                isToday && profile.emergencyHalfMode -> (effectiveDailyMinutes / 2).coerceAtLeast(60)
                isRestDay -> (effectiveDailyMinutes * 0.55).roundToInt().coerceIn(90, 240)
                else -> effectiveDailyMinutes
            }
            buildDaySchedule(
                dayIndex = dayIdx,
                isToday = isToday,
                isRestDay = isRestDay,
                targetStudyMinutes = targetMinutes,
                profile = profile,
                weakSubjects = effectiveWeakSubjects,
                dueReviews = if (isToday) dueReviews else emptyList(),
                lessonById = lessonById,
                lessonProgressMap = lessonProgressMap,
                completedTodaySlotIds = if (isToday) completedTodaySlotIds else emptySet(),
                cursor = cursor
            )
        }.sortedBy { it.dayIndex }

        val todaySchedule = weeklySchedules[todayDayIndex]

        // ۵) توصیه مشاوره‌ای دقیق و غیرکلیشه‌ای بر اساس وضعیت واقعی داوطلب
        val advice = buildSmartCoachingAdvice(
            profile = profile,
            doneLessons = totalPathDone,
            totalLessons = totalPathLessons,
            daysToKonkoor = daysToKonkoor,
            projectedDays = projectedDays,
            weakSubjects = effectiveWeakSubjects,
            dueReviewsCount = dueReviews.size
        )

        return MasterSmartPlan(
            profile = profile,
            todayDayIndex = todayDayIndex,
            daysToKonkoor1406 = daysToKonkoor,
            daysToNahaee1406 = daysToNahaee,
            totalPathDoneLessons = totalPathDone,
            totalPathLessons = totalPathLessons,
            projectedCompletionDays = projectedDays,
            todaySchedule = todaySchedule,
            weeklySchedules = weeklySchedules,
            roadmapPhases = roadmapPhases,
            subjectAllocations = allocations,
            smartCoachingAdvice = advice
        )
    }

    /**
     * Roadmap merge (Android 8+, the ONE planner owns time): the 5-phase roadmap as a view of lesson progress only — the
     * same «دروس» progress the planner syncs with — with no daily hours and no «روز تا اتمام» estimate.
     */
    fun buildRoadmapOnly(
        allLessons: List<ZeroLesson>,
        lessonProgressMap: Map<String, CloudLessonProgress>
    ): List<RoadmapPhaseView> = buildRoadmapPhases(
        dailyHours = null,
        lessonById = allLessons.associateBy { it.id },
        lessonProgressMap = lessonProgressMap
    )

    private fun buildRoadmapPhases(
        dailyHours: Int?,
        lessonById: Map<String, ZeroLesson>,
        lessonProgressMap: Map<String, CloudLessonProgress>
    ): List<RoadmapPhaseView> {
        val readySteps = LearningPath1406.steps.filter {
            it.status == LearningPathStatus.READY && it.lessonIds.isNotEmpty()
        }
        val currentGlobalStepNumber = readySteps.firstOrNull { step ->
            step.lessonIds.any { id -> lessonById.containsKey(id) && lessonProgressMap[id]?.isCompleted != true }
        }?.stepNumber ?: readySteps.lastOrNull()?.stepNumber ?: 1

        val dailyStudyMinutes = dailyHours?.let { (it.coerceIn(2, 12) * 60 * 0.72).coerceAtLeast(60.0) }

        var foundActivePhase = false
        return PHASE_SPECS.map { spec ->
            val phaseSteps = readySteps.filter { it.stepNumber in spec.range }
            val milestones = phaseSteps.map { step ->
                val resolvedLessons = step.lessonIds.mapNotNull { lessonById[it] }
                val doneCount = resolvedLessons.count { lessonProgressMap[it.id]?.isCompleted == true }
                val nextUnfinished = resolvedLessons.firstOrNull { lessonProgressMap[it.id]?.isCompleted != true }
                val stepDone = resolvedLessons.isNotEmpty() && doneCount == resolvedLessons.size
                val subjectId = resolvedLessons.firstOrNull()?.normalizedSubjectId() ?: "general_humanities"
                RoadmapMilestoneView(
                    stepNumber = step.stepNumber,
                    title = step.title,
                    subjectId = subjectId,
                    doneLessons = doneCount,
                    totalLessons = resolvedLessons.size,
                    nextLessonId = nextUnfinished?.id ?: resolvedLessons.firstOrNull()?.id,
                    nextLessonTitle = nextUnfinished?.title ?: resolvedLessons.firstOrNull()?.title,
                    lessons = resolvedLessons,
                    isDone = stepDone,
                    isCurrent = step.stepNumber == currentGlobalStepNumber
                )
            }
            val totalLessons = milestones.sumOf { it.totalLessons }
            val doneLessons = milestones.sumOf { it.doneLessons }
            val remainingLessons = (totalLessons - doneLessons).coerceAtLeast(0)
            val estDays = if (remainingLessons == 0 || dailyStudyMinutes == null) 0
            else ceil((remainingLessons * 42.0) / dailyStudyMinutes).toInt().coerceAtLeast(1)

            val status = when {
                totalLessons > 0 && doneLessons == totalLessons -> RoadmapPhaseStatus.COMPLETED
                !foundActivePhase -> {
                    foundActivePhase = true
                    RoadmapPhaseStatus.CURRENT
                }
                else -> RoadmapPhaseStatus.UPCOMING
            }
            val nextPhaseLessonId = milestones.firstOrNull { !it.isDone }?.nextLessonId
                ?: milestones.firstOrNull()?.nextLessonId

            RoadmapPhaseView(
                phaseIndex = spec.index,
                badge = spec.badge,
                title = spec.title,
                subtitle = spec.subtitle,
                stepRangeLabel = "قدم ${toPersianDigits(spec.range.first)} تا ${toPersianDigits(spec.range.last)}",
                targetOutcome = spec.targetOutcome,
                estimatedDaysAtCurrentPace = estDays,
                doneLessons = doneLessons,
                totalLessons = totalLessons,
                status = status,
                nextLessonId = nextPhaseLessonId,
                milestones = milestones
            )
        }
    }

    private fun buildPrioritizedLessonQueue(
        profile: PlannerProfile,
        roadmapPhases: List<RoadmapPhaseView>,
        lessonProgressMap: Map<String, CloudLessonProgress>,
        weakSubjects: Set<String>
    ): List<ZeroLesson> {
        val phaseOrder = when (profile.level) {
            StudentStartLevel.SUB_ZERO -> listOf(0, 1, 2, 3, 4)
            StudentStartLevel.INTERMEDIATE -> listOf(1, 2, 3, 4, 0)
            StudentStartLevel.ADVANCED -> listOf(3, 4, 2, 1, 0)
        }
        val goalPreferredSubjects = when (profile.goal) {
            StudyGoalTrack.FARHANGIAN_TOP -> setOf("farhangian", "farsi", "dini", "fonoon", "arabic")
            StudyGoalTrack.HUMANITIES_TOP_RANK -> setOf("fonoon", "math", "arabic", "philosophy", "logic")
            StudyGoalTrack.NAHAEE_TWENTY -> setOf("farsi", "dini", "fonoon", "english", "arabic")
            StudyGoalTrack.ZERO_TO_SAFE -> setOf("math", "arabic", "fonoon", "farsi", "logic")
        }

        val seen = HashSet<String>()
        val uncompleted = mutableListOf<Pair<Int, ZeroLesson>>()
        for (phaseIdx in phaseOrder) {
            val phase = roadmapPhases.firstOrNull { it.phaseIndex == phaseIdx } ?: continue
            for (milestone in phase.milestones) {
                for (lesson in milestone.lessons) {
                    if (lessonProgressMap[lesson.id]?.isCompleted == true) continue
                    if (!seen.add(lesson.id)) continue
                    val subId = lesson.normalizedSubjectId()
                    val priorityBucket = when {
                        subId in weakSubjects && phaseIdx <= 1 -> 0
                        subId in weakSubjects -> 1
                        subId in goalPreferredSubjects -> 2
                        else -> 3
                    }
                    // حفظ ترتیب فاز و ایستگاه در کنار جلو آوردن نقاط ضعف
                    val score = (phaseOrder.indexOf(phaseIdx) * 1000) + (priorityBucket * 100) + milestone.stepNumber
                    uncompleted.add(score to lesson)
                }
            }
        }
        return uncompleted.sortedBy { it.first }.map { it.second }
    }

    private class QueueCursor(private val lessons: List<ZeroLesson>) {
        private val usedIds = HashSet<String>()

        fun pollNext(
            preferHeavy: Boolean? = null,
            preferSubjects: Set<String> = emptySet(),
            avoidSubjects: Set<String> = emptySet()
        ): ZeroLesson? {
            if (lessons.isEmpty()) return null
            // ۱) اولویت: تطابق با هر دو شرط (سبک شناختی + درس هدف + غیرتکراری در امروز)
            val best = lessons.firstOrNull { l ->
                if (l.id in usedIds) return@firstOrNull false
                val sub = l.normalizedSubjectId()
                if (sub in avoidSubjects) return@firstOrNull false
                val heavyOk = preferHeavy == null || ((sub in HEAVY_ANALYTICAL_SUBJECTS) == preferHeavy)
                val prefOk = preferSubjects.isEmpty() || sub in preferSubjects
                heavyOk && prefOk
            }
            if (best != null) {
                usedIds.add(best.id)
                return best
            }
            // ۲) تطابق با سبک شناختی بدون تکرار درس امروز
            val second = lessons.firstOrNull { l ->
                if (l.id in usedIds) return@firstOrNull false
                val sub = l.normalizedSubjectId()
                if (sub in avoidSubjects) return@firstOrNull false
                preferHeavy == null || ((sub in HEAVY_ANALYTICAL_SUBJECTS) == preferHeavy)
            }
            if (second != null) {
                usedIds.add(second.id)
                return second
            }
            // ۳) هر درس مصرف‌نشده بعدی
            val fallback = lessons.firstOrNull { it.id !in usedIds } ?: return null
            usedIds.add(fallback.id)
            return fallback
        }
    }

    private fun buildDaySchedule(
        dayIndex: Int,
        isToday: Boolean,
        isRestDay: Boolean,
        targetStudyMinutes: Int,
        profile: PlannerProfile,
        weakSubjects: Set<String>,
        dueReviews: List<ReviewCardState>,
        lessonById: Map<String, ZeroLesson>,
        lessonProgressMap: Map<String, CloudLessonProgress>,
        completedTodaySlotIds: Set<String>,
        cursor: QueueCursor
    ): DaySchedulePlan {
        val slots = mutableListOf<TimeBlockedSlot>()
        var clockMinute = profile.startHour.coerceIn(5, 19) * 60
        var usedStudyMinutes = 0
        var totalTests = 0
        val usedSubjectsToday = mutableSetOf<String>()

        fun addBreak(minutes: Int, title: String) {
            val start = formatClock(clockMinute)
            clockMinute += minutes
            val end = formatClock(clockMinute)
            slots.add(
                TimeBlockedSlot(
                    id = "d${dayIndex}_break_$clockMinute",
                    startClock = start,
                    endClock = end,
                    durationMinutes = minutes,
                    kind = SmartBlockKind.SHORT_BREAK,
                    subjectId = "general_humanities",
                    subjectTitle = "استراحت فعال",
                    lessonId = null,
                    title = title,
                    microSteps = listOf(
                        "دوری کامل از گوشی و نوشیدن یک لیوان آب",
                        "۲ دقیقه کشش گردن و تنفس عمیق برای تثبیت حافظه کوتاه‌مدت"
                    ),
                    rationale = "قانون علمی بازیابی ذهن بین بلوک‌های مطالعه برای جلوگیری از افت تمرکز",
                    recommendedTests = 0,
                    isCompleted = false
                )
            )
        }

        // روز جمعه / روز استراحت و جمع‌بندی: آزمون جامع + تحلیل کارنامه + جبران
        if (isRestDay) {
            val mockMinutes = (targetStudyMinutes * 0.45).roundToInt().coerceIn(45, 90)
            val start1 = formatClock(clockMinute)
            clockMinute += mockMinutes
            val mockId = "d${dayIndex}_mock_exam"
            val mockTests = (mockMinutes * 0.7).roundToInt().coerceIn(30, 60)
            totalTests += mockTests
            usedStudyMinutes += mockMinutes
            slots.add(
                TimeBlockedSlot(
                    id = mockId,
                    startClock = start1,
                    endClock = formatClock(clockMinute),
                    durationMinutes = mockMinutes,
                    kind = SmartBlockKind.MOCK_AND_ANALYSIS,
                    subjectId = "general_humanities",
                    subjectTitle = "آزمون جامع هفتگی",
                    lessonId = null,
                    title = "آزمون شبیه‌ساز زمان‌دار مباحث این هفته",
                    microSteps = listOf(
                        "۱) اجرای آزمون در زمان استاندارد بدون نگاه به پاسخ‌نامه",
                        "۲) اعمال تکنیک ضربدر-منها روی سؤالات زمان‌بر",
                        "۳) ثبت درصد واقعی برای به‌روزرسانی خودکار نقاط ضعف"
                    ),
                    rationale = "سنجش واقعی تسلط هفتگی پیش از ورود به مباحث هفته آینده",
                    recommendedTests = mockTests,
                    isCompleted = mockId in completedTodaySlotIds
                )
            )

            addBreak(15, "استراحت پس از آزمون جامع")

            val analysisMinutes = (targetStudyMinutes - usedStudyMinutes).coerceAtLeast(45)
            val start2 = formatClock(clockMinute)
            clockMinute += analysisMinutes
            val analysisId = "d${dayIndex}_mock_analysis"
            usedStudyMinutes += analysisMinutes
            slots.add(
                TimeBlockedSlot(
                    id = analysisId,
                    startClock = start2,
                    endClock = formatClock(clockMinute),
                    durationMinutes = analysisMinutes,
                    kind = SmartBlockKind.SPACED_REVIEW,
                    subjectId = "general_humanities",
                    subjectTitle = "تحلیل کارنامه + جبران",
                    lessonId = null,
                    title = "تحلیل غلط‌ها، نزده‌ها و جبران عقب‌افتادگی هفته",
                    microSteps = listOf(
                        "۱) بررسی تک‌تک سؤالات غلط و نوشتن دلیل اشتباه (بی‌دقتی / ضعف پیش‌نیاز / فراموشی)",
                        "۲) بازگشت به درسنامه مباحث مشکل‌دار و مرور نکات طلایی",
                        "۳) بعدازظهر: استراحت کامل و شارژ روحیه برای هفته جدید"
                    ),
                    rationale = "بخش اصلی رشد تراز کنکور در تحلیل آزمون است نه صرفاً تست زدن",
                    recommendedTests = 0,
                    isCompleted = analysisId in completedTodaySlotIds
                )
            )

            return DaySchedulePlan(
                dayIndex = dayIndex,
                dayName = PERSIAN_WEEK_DAYS[dayIndex],
                focusTheme = "آزمون جامع + تحلیل کارنامه + نیم‌روز استراحت",
                isRestOrReviewDay = true,
                totalStudyMinutes = usedStudyMinutes,
                totalRecommendedTests = totalTests,
                slots = slots
            )
        }

        // ── بلوک ۱: مرور هوشمند سررسید (منحنی فراموشی ۱-۳-۷-۱۴-۳۰ روز) ──
        val reviewBudget = (targetStudyMinutes * 0.18).roundToInt().coerceIn(20, 45)
        if (usedStudyMinutes + reviewBudget <= targetStudyMinutes) {
            val firstDue = dueReviews.firstOrNull()
            val dueLesson = firstDue?.let { lessonById[it.itemId] }
            val start = formatClock(clockMinute)
            clockMinute += reviewBudget
            usedStudyMinutes += reviewBudget
            val slotId = "d${dayIndex}_review"
            val revTests = 10
            totalTests += revTests
            val reviewTitle = when {
                dueLesson != null -> "مرور سررسید: ${dueLesson.title}"
                dueReviews.isNotEmpty() -> "مرور ${toPersianDigits(dueReviews.size)} کارت سررسید لایتنر"
                else -> "مرور سریع خلاصه‌ها و فلش‌کارت‌های دیروز (منحنی فراموشی)"
            }
            slots.add(
                TimeBlockedSlot(
                    id = slotId,
                    startClock = start,
                    endClock = formatClock(clockMinute),
                    durationMinutes = reviewBudget,
                    kind = SmartBlockKind.SPACED_REVIEW,
                    subjectId = dueLesson?.normalizedSubjectId() ?: firstDue?.subjectId ?: "farsi",
                    subjectTitle = dueLesson?.let { SubjectCatalog.getSubjectById(it.normalizedSubjectId()).shortTitle } ?: "مرور هوشمند",
                    lessonId = dueLesson?.id,
                    title = reviewTitle,
                    microSteps = listOf(
                        "۱) مرور فعال بدون نگاه کردن به پاسخ (بازیابی از حافظه)",
                        "۲) حل ${toPersianDigits(revTests)} تست مروری سریع از مباحث روزهای قبل",
                        "۳) نشانه‌گذاری نکات فرار برای مرور ۷ روز بعد"
                    ),
                    rationale = if (dueReviews.isNotEmpty())
                        "${toPersianDigits(dueReviews.size)} مورد دقیقاً امروز سررسید مرور دارند تا وارد حافظه بلندمدت شوند"
                    else
                        "شروع روز با مرور فعال، نرخ فراموشی ۷۰٪ را به زیر ۱۵٪ کاهش می‌دهد",
                    recommendedTests = revTests,
                    isCompleted = slotId in completedTodaySlotIds ||
                        (dueLesson != null && lessonProgressMap[dueLesson.id]?.isCompleted == true && isToday && dueReviews.isEmpty())
                )
            )
            addBreak(10, "استراحت کوتاه بعد از مرور صبحگاهی")
        }

        // ── بلوک‌های اصلی مطالعه (چیدمان شناختی: اول دروس تحلیلی سنگین، بعد مفهومی/نهایی/فرهنگیان) ──
        var studySlotCounter = 0
        while (usedStudyMinutes + 40 <= targetStudyMinutes && studySlotCounter < 7) {
            val remaining = targetStudyMinutes - usedStudyMinutes
            val blockDuration = when {
                remaining >= 75 -> 60
                remaining >= 50 -> 50
                else -> remaining
            }

            val preferHeavy = studySlotCounter < 2 // دو بلوک اول اوج تمرکز ذهن: دروس تحلیلی سنگین
            val wantFarhangian = profile.goal == StudyGoalTrack.FARHANGIAN_TOP && studySlotCounter == 2
            val wantNahaee = (profile.goal == StudyGoalTrack.NAHAEE_TWENTY || studySlotCounter == 3) && !wantFarhangian

            val prefSubs = when {
                wantFarhangian -> setOf("farhangian")
                wantNahaee -> setOf("farsi", "dini", "english", "fonoon", "arabic")
                studySlotCounter == 0 && weakSubjects.isNotEmpty() -> weakSubjects
                else -> emptySet()
            }

            val lesson = cursor.pollNext(
                preferHeavy = if (prefSubs.isNotEmpty()) null else preferHeavy,
                preferSubjects = prefSubs,
                avoidSubjects = usedSubjectsToday
            )

            val start = formatClock(clockMinute)
            clockMinute += blockDuration
            usedStudyMinutes += blockDuration

            if (lesson != null) {
                val subId = lesson.normalizedSubjectId()
                usedSubjectsToday.add(subId)
                val subject = SubjectCatalog.getSubjectById(subId)
                val isWeak = subId in weakSubjects
                val kind = when {
                    subId == "farhangian" -> SmartBlockKind.FARHANGIAN_SPECIAL
                    isWeak && studySlotCounter == 0 -> SmartBlockKind.PREREQUISITE_FIX
                    wantNahaee && subId in setOf("farsi", "dini", "english") -> SmartBlockKind.NAHAEE_WRITING
                    else -> SmartBlockKind.DEEP_STUDY
                }
                val testsForBlock = when (kind) {
                    SmartBlockKind.NAHAEE_WRITING -> 12
                    SmartBlockKind.FARHANGIAN_SPECIAL -> 20
                    else -> (blockDuration / 3).coerceIn(15, 25)
                }
                totalTests += testsForBlock

                val readMin = (blockDuration * 0.45).roundToInt()
                val practiceMin = (blockDuration * 0.20).roundToInt()
                val testMin = (blockDuration - readMin - practiceMin).coerceAtLeast(10)

                val microSteps = when (kind) {
                    SmartBlockKind.NAHAEE_WRITING -> listOf(
                        "۱) ${toPersianDigits(readMin)} دقیقه تسلط خط‌به‌خط بر متن درس و کلیدواژه‌های مصحح نهایی",
                        "۲) ${toPersianDigits(practiceMin)} دقیقه نوشتن پاسخ تشریحی استاندارد روی کاغذ",
                        "۳) ${toPersianDigits(testMin)} دقیقه زدن ${toPersianDigits(testsForBlock)} تست تثبیتی و بررسی دام‌ها"
                    )
                    SmartBlockKind.FARHANGIAN_SPECIAL -> listOf(
                        "۱) ${toPersianDigits(readMin)} دقیقه یادگیری الگوی سؤالات هوش معلمی یا محورهای استاد قرائتی",
                        "۲) ${toPersianDigits(practiceMin)} دقیقه تحلیل مثال‌های حل‌شده و ترفند سرعتی",
                        "۳) ${toPersianDigits(testMin)} دقیقه حل ${toPersianDigits(testsForBlock)} تست زمان‌دار سبک دفترچه فرهنگیان"
                    )
                    else -> listOf(
                        "۱) ${toPersianDigits(readMin)} دقیقه مطالعهٔ درسنامه گام‌به‌گام و فرمول‌های طلایی",
                        "۲) ${toPersianDigits(practiceMin)} دقیقه حل مثال‌های کارگاهی بدون نگاه به جواب",
                        "۳) ${toPersianDigits(testMin)} دقیقه زدن ${toPersianDigits(testsForBlock)} تست آموزشی + تحلیل کامل پاسخ‌ها"
                    )
                }

                val rationale = buildString {
                    if (isWeak) append("اولویت نقطه ضعف (+۴۰٪ زمان) • ")
                    if (preferHeavy && subId in HEAVY_ANALYTICAL_SUBJECTS) append("زمان اوج تمرکز ذهن برای درس تحلیلی • ")
                    append(CORE_SUBJECT_SPECS.firstOrNull { it.subjectId == subId }?.coeffNote ?: subject.shortTitle)
                }

                val slotId = "d${dayIndex}_lesson_${lesson.id}"
                val done = slotId in completedTodaySlotIds || lessonProgressMap[lesson.id]?.isCompleted == true
                slots.add(
                    TimeBlockedSlot(
                        id = slotId,
                        startClock = start,
                        endClock = formatClock(clockMinute),
                        durationMinutes = blockDuration,
                        kind = kind,
                        subjectId = subId,
                        subjectTitle = subject.shortTitle,
                        lessonId = lesson.id,
                        title = lesson.title,
                        microSteps = microSteps,
                        rationale = rationale,
                        recommendedTests = testsForBlock,
                        isCompleted = done
                    )
                )
            } else {
                // همه درس‌های مسیر تمام شده: بلوک تست زمان‌دار جامع
                val slotId = "d${dayIndex}_timed_test_$studySlotCounter"
                val tests = 30
                totalTests += tests
                slots.add(
                    TimeBlockedSlot(
                        id = slotId,
                        startClock = start,
                        endClock = formatClock(clockMinute),
                        durationMinutes = blockDuration,
                        kind = SmartBlockKind.TIMED_TEST,
                        subjectId = "general_humanities",
                        subjectTitle = "تست زمان‌دار جامع",
                        lessonId = null,
                        title = "آزمون زمان‌دار جمع‌بندی و افزایش سرعت تست‌زنی",
                        microSteps = listOf(
                            "۱) حل ${toPersianDigits(tests)} تست ترکیبی با کرنومتر استاندارد کنکور",
                            "۲) تحلیل دقیق پاسخ‌نامه و استخراج نکات ترکیبی جدید"
                        ),
                        rationale = "تمام درس‌های مسیر کامل شده؛ اکنون دوره تثبیت سرعت و درصدگیری است",
                        recommendedTests = tests,
                        isCompleted = slotId in completedTodaySlotIds
                    )
                )
            }

            studySlotCounter++
            if (usedStudyMinutes + 40 <= targetStudyMinutes && studySlotCounter < 7) {
                val breakMins = if (studySlotCounter % 2 == 0) 15 else 10
                addBreak(
                    minutes = breakMins,
                    title = if (breakMins >= 15) "استراحت میانی و تجدید انرژی" else "استراحت کوتاه بین دو درس"
                )
            }
        }

        // ── بلوک پایانی: جمع‌بندی و تست تثبیت شبانه (اگر ۲۰ تا ۳۹ دقیقه باقی مانده باشد) ──
        val leftover = targetStudyMinutes - usedStudyMinutes
        if (leftover >= 20) {
            val start = formatClock(clockMinute)
            clockMinute += leftover
            usedStudyMinutes += leftover
            val slotId = "d${dayIndex}_closing_test"
            val tests = (leftover * 0.6).roundToInt().coerceIn(10, 20)
            totalTests += tests
            slots.add(
                TimeBlockedSlot(
                    id = slotId,
                    startClock = start,
                    endClock = formatClock(clockMinute),
                    durationMinutes = leftover,
                    kind = SmartBlockKind.TIMED_TEST,
                    subjectId = "general_humanities",
                    subjectTitle = "تثبیت پایان روز",
                    lessonId = null,
                    title = "تست‌زنی تثبیتی + ثبت تیک پیشرفت امروز",
                    microSteps = listOf(
                        "۱) زدن ${toPersianDigits(tests)} تست زمان‌دار از درس‌هایی که همین امروز خواندی",
                        "۲) مرور ۵ دقیقه‌ای فرمول‌ها و لغات مهم قبل از خواب"
                    ),
                    rationale = "مرور کوتاه پیش از خواب باعث انتقال عمیق مطالب به حافظه بلندمدت می‌شود",
                    recommendedTests = tests,
                    isCompleted = slotId in completedTodaySlotIds
                )
            )
        }

        val theme = when (dayIndex) {
            0 -> "شروع پرقدرت هفته • تحلیلی صبح + مفهومی عصر"
            1 -> "تقویت ضرایب اصلی کنکور + تمرین تشریحی نهایی"
            2 -> "تعادل اختصاصی‌ها + تثبیت مرورهای ۳ روزه"
            3 -> "تمرکز روی نقاط ضعف + تست‌زنی سرعتی"
            4 -> "تکمیل مباحث هفته + آمادگی ویژه فرهنگیان"
            5 -> "جمع‌بندی نیم‌هفته + رفع اشکال پیش از آزمون"
            else -> "آزمون جامع و تحلیل کارنامه"
        }

        return DaySchedulePlan(
            dayIndex = dayIndex,
            dayName = PERSIAN_WEEK_DAYS[dayIndex],
            focusTheme = theme,
            isRestOrReviewDay = false,
            totalStudyMinutes = usedStudyMinutes,
            totalRecommendedTests = totalTests,
            slots = slots
        )
    }

    private fun buildSubjectAllocations(
        profile: PlannerProfile,
        weakSubjects: Set<String>
    ): List<SubjectTimeAllocation> {
        val weeklyTotalMinutes = (profile.dailyHours.coerceIn(2, 12) * 60 * 6.55).roundToInt()

        val weighted = CORE_SUBJECT_SPECS.map { spec ->
            var w = spec.baseWeight
            when (profile.goal) {
                StudyGoalTrack.FARHANGIAN_TOP -> {
                    if (spec.subjectId == "farhangian") w *= 1.65
                    if (spec.subjectId in setOf("farsi", "dini")) w *= 1.15
                }
                StudyGoalTrack.HUMANITIES_TOP_RANK -> {
                    if (spec.subjectId in setOf("fonoon", "math", "arabic", "philosophy")) w *= 1.30
                    if (spec.subjectId == "farhangian") w *= 0.45
                }
                StudyGoalTrack.NAHAEE_TWENTY -> {
                    if (spec.subjectId in setOf("farsi", "dini", "english", "fonoon", "arabic")) w *= 1.35
                    if (spec.subjectId in setOf("farhangian", "economics", "psychology")) w *= 0.50
                }
                StudyGoalTrack.ZERO_TO_SAFE -> {
                    if (spec.subjectId in setOf("math", "arabic", "fonoon", "farsi")) w *= 1.15
                }
            }
            val boosted = spec.subjectId in weakSubjects
            if (boosted) w *= 1.40
            Triple(spec, w, boosted)
        }

        val sumW = weighted.sumOf { it.second }.coerceAtLeast(1.0)
        return weighted
            .sortedByDescending { it.second }
            .map { (spec, w, boosted) ->
                val share = ((w / sumW) * 100.0).roundToInt().coerceAtLeast(2)
                val mins = ((w / sumW) * weeklyTotalMinutes).roundToInt().coerceAtLeast(30)
                val meta = SubjectCatalog.getSubjectById(spec.subjectId)
                SubjectTimeAllocation(
                    subjectId = spec.subjectId,
                    subjectTitle = meta.shortTitle,
                    weeklyMinutes = mins,
                    sharePercent = share,
                    coefficientNote = spec.coeffNote,
                    isWeakBoosted = boosted
                )
            }
    }

    private fun buildSmartCoachingAdvice(
        profile: PlannerProfile,
        doneLessons: Int,
        totalLessons: Int,
        daysToKonkoor: Int,
        projectedDays: Int,
        weakSubjects: Set<String>,
        dueReviewsCount: Int
    ): String {
        val weakNames = weakSubjects.take(2).joinToString(" و ") {
            SubjectCatalog.getSubjectById(it).shortTitle
        }
        return when {
            dueReviewsCount >= 5 ->
                "امروز ${toPersianDigits(dueReviewsCount)} مبحث در صف مرور لایتنر داری؛ اول همان ۲۰ دقیقه مرور صبح را انجام بده تا زحمت روزهای قبلت هدر نرود."
            projectedDays > daysToKonkoor && profile.dailyHours < 8 ->
                "با ${toPersianDigits(profile.dailyHours)} ساعت مطالعه روزانه، اتمام کل مسیر حدود ${toPersianDigits(projectedDays)} روز طول می‌کشد؛ اگر فقط ۱ تا ۲ ساعت به برنامه اضافه کنی با خیال راحت قبل از نهایی ۱۴۰۶ کل کتاب‌ها را می‌بندی."
            weakNames.isNotBlank() ->
                "سهم مطالعه $weakNames به‌صورت خودکار ۴۰٪ تقویت شد و در ساعت‌های پرانرژی صبح چیده شده تا به نقطه قوتت تبدیل شوند."
            doneLessons == 0 ->
                "سخت‌ترین قسمت، شروع بلوک اول است! همین حالا روی اولین بلوک امروز بزن و فقط گام ۱ آن را تمام کن تا موتور پیوستگی روشن شود."
            else ->
                "تا الان ${toPersianDigits(doneLessons)} از ${toPersianDigits(totalLessons)} درس مسیر را فتح کرده‌ای. با همین ریتم ${toPersianDigits(profile.dailyHours)} ساعته، تا کنکور ۱۴۰۶ فرصت کامل برای جمع‌بندی و شبیه‌ساز داری."
        }
    }

    fun formatClock(totalMinutesFromMidnight: Int): String {
        val wrapped = ((totalMinutesFromMidnight % (24 * 60)) + (24 * 60)) % (24 * 60)
        val h = wrapped / 60
        val m = wrapped % 60
        val raw = "%02d:%02d".format(h, m)
        return toPersianDigits(raw)
    }

    private fun toPersianDigits(value: Int): String = toPersianDigits(value.toString())

    private fun toPersianDigits(text: String): String {
        val sb = StringBuilder(text.length)
        for (ch in text) {
            sb.append(if (ch in '0'..'9') ('۰' + (ch - '0')) else ch)
        }
        return sb.toString()
    }
}
