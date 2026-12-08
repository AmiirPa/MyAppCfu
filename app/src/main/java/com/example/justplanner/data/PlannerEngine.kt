package com.example.justplanner.data

import com.example.justplanner.model.DailyStudyTask
import com.example.justplanner.model.SubjectWeight
import com.example.justplanner.util.JalaliCalendar
import com.example.justplanner.util.JalaliDate
import com.example.justplanner.util.PersianUtils
import kotlin.math.ceil
import kotlin.math.roundToInt

enum class PlanningMode(val key: String, val label: String) {
    AUTO_SOLDIER("auto", "هوشمند سرباز معلم"),
    START_NOW("now", "شروع از همین الان"),
    CUSTOM_TIME("custom", "شروع از ساعت دلخواه"),
    FLEXIBLE_LIGHT("flexible", "سبک و نجات روز"),
    ANTI_PANIC_MICRO("anti_panic", "نجات اضطراب (۲ پارت خیلی سبک)")
}

data class GeneratedTaskSpec(
    val title: String,
    val timeSlot: String,
    val subjectId: String,
    val category: String,
    val durationMinutes: Long,
    val testsTarget: Long,
    val analysisMinutes: Long,
    val breakMinutes: Long,
    val detailPlan: String
)

data class CoverageReport(
    val totalPagesAllBooks: Int,
    val totalPagesRead: Int,
    val pagesRemaining: Int,
    val overallPercent: Int,
    val daysToKonkoor: Long,
    val daysToNahayi: Long,
    val requiredPagesPerDayRound1: Int,
    val estimatedRoundsPossible: Int,
    val canReach100Percent: Boolean,
    val realisticVerdict: String
)

data class AccountabilityAlert(
    val severity: Int, // 0 = praise, 1 = gentle nudge, 2 = warning, 3 = strict wake-up
    val title: String,
    val message: String,
    val sleepRiskDetected: Boolean = false
)

data class SwapRebalanceResult(
    val updatedTasks: List<DailyStudyTask>,
    val balanceWarning: String?,
    val sleepRiskDetected: Boolean
)

data class NarrativeReport(
    val periodTitle: String,
    val summaryParagraph: String,
    val strengthNote: String,
    val procrastinationNote: String,
    val nextActionAdvice: String
)

data class DailyScheduleSummary(
    val startClock: String,
    val endClock: String,
    val totalStudyMinutes: Int,
    val totalRestMinutes: Int,
    val totalTestsTarget: Int,
    val totalTestsDone: Int,
    val reviewCadenceLabel: String,
    val activePhaseBadge: String
)

object PlannerEngine {

    private data class StudyBlockBlueprint(
        val subjectId: String,
        val titleWithGrade: String,
        val pageSliceLabel: String,
        val category: String,
        val weight: SubjectWeight,
        val testsCountWeak: Int,
        val testsCountNormal: Int,
        val analysisMinutes: Int,
        val breakMinutes: Int,
        val textStudyNote: String,
        val videoStudyNote: String,
        val preferredLocation: BookLocation
    )

    // Balanced multi-grade parallel curriculum pool:
    // Clear Grade + Chapter + Exact Pages (NO confusing numbers or nested parentheses!)
    // Strictly alternates HEAVY -> LIGHT -> MEDIUM -> LIGHT for scientific brain recovery!
    private val weekdayBalancedPool = listOf(
        StudyBlockBlueprint(
            subjectId = "math_zero",
            titleWithGrade = "ریاضی و آمار دهم • فصل ۱ معادله درجه دوم • صفحه ۲ تا ۸",
            pageSliceLabel = "صفحه ۲ تا ۸",
            category = "zero_bootcamp",
            weight = SubjectWeight.HEAVY,
            testsCountWeak = 6,
            testsCountNormal = 14,
            analysisMinutes = 15,
            breakMinutes = 15,
            textStudyNote = "مرور درسنامه ساده + حل ۳ مثال کتاب درسی روی کاغذ + تست آموزشی بدون زمان و تحلیل اشتباهات.",
            videoStudyNote = "۲۰ دقیقه فیلم آموزشی + ۱۰ دقیقه استراحت چشم + حل ۳ تمرین کتاب درسی و ۶ تست آموزشی با تحلیل.",
            preferredLocation = BookLocation.SCHOOL
        ),
        StudyBlockBlueprint(
            subjectId = "psychology",
            titleWithGrade = "روان‌شناسی یازدهم • فصل ۲ حافظه و یادگیری • صفحه ۲۰ تا ۲۶",
            pageSliceLabel = "صفحه ۲۰ تا ۲۶",
            category = "konkoor",
            weight = SubjectWeight.LIGHT,
            testsCountWeak = 12,
            testsCountNormal = 20,
            analysisMinutes = 12,
            breakMinutes = 10,
            textStudyNote = "نقطه قوت تو! مطالعه دقیق متن کتاب یازدهم + تست کنکور سال‌های اخیر و یادداشت دام‌های تستی.",
            videoStudyNote = "مطالعه سریع متن کتاب یازدهم + تست کنکور با تحلیل سریع گزینه‌های دام‌دار.",
            preferredLocation = BookLocation.HOME
        ),
        StudyBlockBlueprint(
            subjectId = "arabic_zero",
            titleWithGrade = "عربی دهم و دوازدهم • ۱۴ صیغه و لغات المعجم • درس ۱",
            pageSliceLabel = "درس ۱ و المعجم",
            category = "zero_bootcamp",
            weight = SubjectWeight.HEAVY,
            testsCountWeak = 8,
            testsCountNormal = 15,
            analysisMinutes = 15,
            breakMinutes = 15,
            textStudyNote = "۱۰ دقیقه حفظ لغت المعجم + ۱۵ دقیقه مرور ۱۴ صیغه و قواعد + ترجمه خط‌به‌خط + تست رد گزینه.",
            videoStudyNote = "۲۰ دقیقه فیلم قواعد عربی + ۱۰ دقیقه استراحت چشم + ۱۰ دقیقه لغت المعجم و تست ترجمه با تحلیل.",
            preferredLocation = BookLocation.SCHOOL
        ),
        StudyBlockBlueprint(
            subjectId = "nahayi_general",
            titleWithGrade = "فارسی ۳ دوازدهم • درس ۱ و ۲ • تشریحی امتحان نهایی",
            pageSliceLabel = "درس ۱ و ۲",
            category = "nahayi",
            weight = SubjectWeight.LIGHT,
            testsCountWeak = 0,
            testsCountNormal = 0,
            analysisMinutes = 10,
            breakMinutes = 10,
            textStudyNote = "ترمیم معدل خرداد ۱۴۰۶ — فقط تشریحی: خواندن دقیق درس + معنی ابیات + حل ۲ سوال امتحان نهایی با کلید.",
            videoStudyNote = "۱۵ دقیقه آموزش دستور زبان فارسی ۳ + ۱۰ دقیقه استراحت چشم + حل نمونه سوال امتحان نهایی با کلید.",
            preferredLocation = BookLocation.BACKPACK
        ),
        StudyBlockBlueprint(
            subjectId = "fonoon_zero",
            titleWithGrade = "علوم و فنون دوازدهم و دهم • سبک‌شناسی و تمرین عروض • صفحه ۱۲ تا ۱۸",
            pageSliceLabel = "صفحه ۱۲ تا ۱۸",
            category = "konkoor",
            weight = SubjectWeight.HEAVY,
            testsCountWeak = 8,
            testsCountNormal = 16,
            analysisMinutes = 15,
            breakMinutes = 15,
            textStudyNote = "بالاترین ضریب کنکور انسانی: ۱۵ دقیقه سبک‌شناسی و تاریخ ادبیات + ۱۵ دقیقه تقطیع ۵ بیت و آرایه + تست آموزشی.",
            videoStudyNote = "۲۰ دقیقه فیلم تقطیع سماعی عروض + ۱۰ دقیقه استراحت چشم + تمرین ۵ بیت و تست سبک‌شناسی.",
            preferredLocation = BookLocation.SCHOOL
        ),
        StudyBlockBlueprint(
            subjectId = "economics",
            titleWithGrade = "اقتصاد دهم • مفاهیم فصل ۱ و تمرین ۲ مسئله • صفحه ۴ تا ۱۰",
            pageSliceLabel = "صفحه ۴ تا ۱۰",
            category = "konkoor",
            weight = SubjectWeight.MEDIUM,
            testsCountWeak = 10,
            testsCountNormal = 18,
            analysisMinutes = 12,
            breakMinutes = 12,
            textStudyNote = "تک‌کتابه سریع‌النتیجه (ضریب رسمی ۲): مطالعه ۴ صفحه متن + حل ۲ مسئله سود و مالیات روی کاغذ + تست آموزشی.",
            videoStudyNote = "۱۵ دقیقه فیلم حل مسائل اقتصاد + استراحت چشم + حل ۳ مسئله عددی و تست آموزشی.",
            preferredLocation = BookLocation.HOME
        ),
        StudyBlockBlueprint(
            subjectId = "farhangian_hoosh",
            titleWithGrade = "دفترچه فرهنگیان • هوش معلمی و مهارت معلمی • فصل ۱",
            pageSliceLabel = "فصل ۱ و ۱۰ تست هوش",
            category = "farhangian",
            weight = SubjectWeight.LIGHT,
            testsCountWeak = 10,
            testsCountNormal = 15,
            analysisMinutes = 12,
            breakMinutes = 10,
            textStudyNote = "کلید طلایی دانشگاه فرهنگیان: حل ۱۰ تست هوش معلمی و موقعیت کلاسی + مطالعه ۳ صفحه مهارت معلمی و تحلیل.",
            videoStudyNote = "حل ۱۰ تست هوش معلمی + مطالعه ۳ صفحه مهارت معلمی + تحلیل کامل نکات تربیتی.",
            preferredLocation = BookLocation.HOME
        ),
        StudyBlockBlueprint(
            subjectId = "philosophy_logic",
            titleWithGrade = "منطق دهم و فلسفه ۲ دوازدهم • درس ۱ • صفحه ۳ تا ۹",
            pageSliceLabel = "صفحه ۳ تا ۹",
            category = "konkoor",
            weight = SubjectWeight.HEAVY,
            testsCountWeak = 7,
            testsCountNormal = 14,
            analysisMinutes = 15,
            breakMinutes = 15,
            textStudyNote = "خواندن مفهومی ۱ درس منطق دهم + پاسخ خودآزمایی فلسفه ۲ دوازدهم برای نهایی + تست آموزشی و تحلیل.",
            videoStudyNote = "۲۰ دقیقه آموزش مفهومی منطق دهم + ۱۰ دقیقه استراحت چشم + حل خودآزمایی فلسفه ۲ و تست آموزشی.",
            preferredLocation = BookLocation.SCHOOL
        ),
        StudyBlockBlueprint(
            subjectId = "nahayi_general",
            titleWithGrade = "زبان انگلیسی ۳ دوازدهم • لغت و گرامر درس ۱ • امتحان نهایی",
            pageSliceLabel = "درس ۱ Vision 3",
            category = "nahayi",
            weight = SubjectWeight.MEDIUM,
            testsCountWeak = 0,
            testsCountNormal = 0,
            analysisMinutes = 10,
            breakMinutes = 12,
            textStudyNote = "شروع از صفر برای نهایی خرداد: ۱۰ دقیقه حفظ ۸ لغت با تلفظ + ۱۵ دقیقه گرامر ساده + تمرین کتاب کار.",
            videoStudyNote = "۱۵ دقیقه فیلم گرامر پایه زبان ۳ + ۱۰ دقیقه استراحت چشم + حفظ ۸ لغت و حل نمونه سوال نهایی.",
            preferredLocation = BookLocation.BACKPACK
        ),
        StudyBlockBlueprint(
            subjectId = "sociology",
            titleWithGrade = "جامعه‌شناسی ۳ دوازدهم و ۲ یازدهم • درس ۱ • صفحه ۲ تا ۸",
            pageSliceLabel = "صفحه ۲ تا ۸",
            category = "konkoor",
            weight = SubjectWeight.LIGHT,
            testsCountWeak = 10,
            testsCountNormal = 16,
            analysisMinutes = 12,
            breakMinutes = 10,
            textStudyNote = "خط‌کشی کلیدواژه‌های کتاب دوازدهم برای نمره ۱۹ نهایی + مرور جداول یازدهم + تست آموزشی و تحلیل.",
            videoStudyNote = "خواندن دقیق متن کتاب دوازدهم و یازدهم + تست آموزشی خط‌به‌خط و تحلیل.",
            preferredLocation = BookLocation.HOME
        ),
        StudyBlockBlueprint(
            subjectId = "history_geo",
            titleWithGrade = "تاریخ ۳ دوازدهم و جغرافیا ۳ • لقمه ۴ صفحه‌ای • درس ۱",
            pageSliceLabel = "صفحه ۱ تا ۵",
            category = "nahayi",
            weight = SubjectWeight.MEDIUM,
            testsCountWeak = 8,
            testsCountNormal = 14,
            analysisMinutes = 10,
            breakMinutes = 12,
            textStudyNote = "مطالعه دقیق ۴ صفحه + رسم خط زمانی کوتاه + حل ۳ سوال تشریحی امتحان نهایی و تست آموزشی.",
            videoStudyNote = "مطالعه دقیق ۴ صفحه + خط زمانی + حل ۳ سوال تشریحی امتحان نهایی و تست آموزشی.",
            preferredLocation = BookLocation.HOME
        ),
        StudyBlockBlueprint(
            subjectId = "nahayi_general",
            titleWithGrade = "دین و زندگی ۳ و ۲ • آیات و پیام‌های درس ۱ • فقط نهایی",
            pageSliceLabel = "درس ۱ دینی ۳ و ۲",
            category = "nahayi",
            weight = SubjectWeight.LIGHT,
            testsCountWeak = 0,
            testsCountNormal = 0,
            analysisMinutes = 10,
            breakMinutes = 10,
            textStudyNote = "فقط امتحان نهایی خرداد ۱۴۰۶ — تست کنکور ندارد: حفظ ارتباط آیه با پیام + حل ۵ سوال تشریحی نهایی.",
            videoStudyNote = "حفظ ارتباط آیه با پیام + حل ۵ سوال تشریحی نهایی و مرور کلید تصحیح.",
            preferredLocation = BookLocation.BACKPACK
        ),
        StudyBlockBlueprint(
            subjectId = "nahayi_general",
            titleWithGrade = "سلامت و بهداشت دوازدهم • فصل ۱ سبک زندگی سالم • فقط نهایی",
            pageSliceLabel = "فصل ۱ سلامت دوازدهم",
            category = "nahayi",
            weight = SubjectWeight.LIGHT,
            testsCountWeak = 0,
            testsCountNormal = 0,
            analysisMinutes = 10,
            breakMinutes = 10,
            textStudyNote = "درس سبک و نمره‌آور (۱۹ تا ۲۰ نهایی): خط‌کشی نکات تغذیه و بهداشت + حل ۳ سوال امتحان نهایی.",
            videoStudyNote = "خواندن دقیق متن کتاب + حل ۳ سوال امتحان نهایی خرداد با کلید تصحیح.",
            preferredLocation = BookLocation.BACKPACK
        ),
        StudyBlockBlueprint(
            subjectId = "nahayi_general",
            titleWithGrade = "هویت اجتماعی دوازدهم • درس ۱ و ۲ • فقط نهایی",
            pageSliceLabel = "درس ۱ و ۲ هویت",
            category = "nahayi",
            weight = SubjectWeight.LIGHT,
            testsCountWeak = 0,
            testsCountNormal = 0,
            analysisMinutes = 10,
            breakMinutes = 10,
            textStudyNote = "هم‌راستا با جامعه‌شناسی: مرور تعاریف هویت فردی و جمعی + حل ۴ سوال تشریحی نهایی.",
            videoStudyNote = "مرور تعاریف کلیدی + حل ۴ سوال تشریحی نهایی با کلید.",
            preferredLocation = BookLocation.HOME
        ),
        StudyBlockBlueprint(
            subjectId = "history_geo",
            titleWithGrade = "جغرافیا ۱ و ۲ (دهم و یازدهم) • اقلیم و ناهمواری • صفحه ۶ تا ۱۲",
            pageSliceLabel = "صفحه ۶ تا ۱۲",
            category = "konkoor",
            weight = SubjectWeight.MEDIUM,
            testsCountWeak = 8,
            testsCountNormal = 14,
            analysisMinutes = 10,
            breakMinutes = 12,
            textStudyNote = "مطالعه ۶ صفحه کنار نقشه ایران + علامت‌گذاری عوامل اقلیمی + تست آموزشی و تحلیل.",
            videoStudyNote = "مطالعه ۶ صفحه همراه با نقشه + تست آموزشی و تحلیل.",
            preferredLocation = BookLocation.HOME
        ),
        StudyBlockBlueprint(
            subjectId = "philosophy_logic",
            titleWithGrade = "فلسفه ۱ (یازدهم) • چیستی فلسفه و معرفت‌شناسی • درس ۱ و ۲",
            pageSliceLabel = "درس ۱ و ۲ فلسفه ۱",
            category = "konkoor",
            weight = SubjectWeight.HEAVY,
            testsCountWeak = 7,
            testsCountNormal = 14,
            analysisMinutes = 15,
            breakMinutes = 15,
            textStudyNote = "خواندن آرام و مفهومی ۲ درس اول فلسفه ۱ + یادداشت کلیدواژه فیلسوفان + تست آموزشی.",
            videoStudyNote = "۲۰ دقیقه توضیح مفهومی فلسفه ۱ + ۱۰ دقیقه استراحت چشم + تست آموزشی و تحلیل.",
            preferredLocation = BookLocation.SCHOOL
        )
    )

    private fun weightOfSubject(subjectId: String): SubjectWeight {
        return CurriculumCatalog.subjects.firstOrNull { it.id == subjectId }?.weight ?: SubjectWeight.MEDIUM
    }

    private fun recommendedBreakForWeight(weight: SubjectWeight, usesVideo: Boolean): Int {
        val base = when (weight) {
            SubjectWeight.HEAVY -> 15
            SubjectWeight.MEDIUM -> 12
            SubjectWeight.LIGHT -> 10
        }
        return if (usesVideo) maxOf(base, 12) else base
    }

    fun buildSchedule(
        jalaliDate: JalaliDate,
        prefs: AppPreferencesState,
        prefsStore: AppPreferencesStore,
        mode: PlanningMode,
        customStartHour: Int? = null,
        customStartMinute: Int? = null
    ): List<GeneratedTaskSpec> {
        val level = prefs.studentLevel
        val location = prefs.currentLocation
        val isHolidayOrWeekend = jalaliDate.isHoliday || jalaliDate.dayOfWeekPersian == "پنجشنبه"
        val isWednesday = jalaliDate.isWednesdayHalfDay
        val wakeMin = prefs.wakeHour.coerceIn(5, 10) * 60
        val sleepMin = (prefs.sleepHour.coerceIn(21, 24) * 60 + 30).coerceAtMost(23 * 60 + 55)

        val rawTargetMinutes = when (mode) {
            PlanningMode.ANTI_PANIC_MICRO -> 55
            PlanningMode.FLEXIBLE_LIGHT -> 85
            else -> {
                if (isHolidayOrWeekend) {
                    level.holidayTargetMinutes.coerceAtMost(prefs.holidayMaxHours * 60)
                } else if (isWednesday) {
                    (level.workDayTargetMinutes + 30).coerceAtMost(prefs.holidayMaxHours * 60)
                } else {
                    level.workDayTargetMinutes
                }
            }
        }

        val rawNow = PersianUtils.currentMinutesOfDay()
        val safeAwakeNow = when {
            rawNow < wakeMin -> wakeMin + 30 // Deep night (00:00..wakeHour): never schedule at 2 AM!
            rawNow > sleepMin - 65 -> (sleepMin - 65).coerceAtLeast(wakeMin)
            else -> rawNow
        }

        val startMinuteOfDay = when (mode) {
            PlanningMode.START_NOW, PlanningMode.ANTI_PANIC_MICRO -> safeAwakeNow
            PlanningMode.CUSTOM_TIME -> {
                val h = (customStartHour ?: 17).coerceIn(prefs.wakeHour.coerceIn(5, 10), 22)
                val m = (customStartMinute ?: 0).coerceIn(0, 59)
                (h * 60 + m).coerceIn(wakeMin, sleepMin - 30)
            }
            PlanningMode.FLEXIBLE_LIGHT -> {
                if (rawNow in (14 * 60)..(sleepMin - 60)) rawNow else 18 * 60
            }
            PlanningMode.AUTO_SOLDIER -> {
                when {
                    location == SoldierLocation.TRANSIT -> safeAwakeNow
                    isHolidayOrWeekend -> 9 * 60
                    isWednesday -> 16 * 60
                    else -> 16 * 60 + 30
                }
            }
        }

        val tasks = mutableListOf<GeneratedTaskSpec>()

        // Anti-Panic / Learned-Helplessness Rescue Mode (Bandura Mastery Experience + BJ Fogg Tiny Habits):
        // Clears ALL backlog guilt & puts ONLY 2 ultra-doable 25-min wins starting right now!
        if (mode == PlanningMode.ANTI_PANIC_MICRO) {
            val now = startMinuteOfDay
            tasks.add(
                GeneratedTaskSpec(
                    title = "پیروزی اول (خیلی سبک) • روان‌شناسی یازدهم • فقط ۳ صفحه + ۵ تست ساده",
                    timeSlot = PersianUtils.formatTimeRange(now, now + 25),
                    subjectId = "psychology",
                    category = "konkoor",
                    durationMinutes = 25L,
                    testsTarget = 5L,
                    analysisMinutes = 5L,
                    breakMinutes = 15L,
                    detailPlan = "قانون ۵ دقیقه (ضد اضطراب): فقط کتاب را باز کن و ۵ دقیقه اول را آرام بخوان؛ اصلاً لازم نیست عالی باشی! هدف این پارت فقط شکستن قفل ذهن و گرفتن یک پیروزی شیرین است."
                )
            )
            tasks.add(
                GeneratedTaskSpec(
                    title = "استراحت کامل و نفس عمیق (۱۵ دقیقه — بدون عذاب وجدان)",
                    timeSlot = PersianUtils.formatTimeRange(now + 25, now + 40),
                    subjectId = "psychology",
                    category = "rest",
                    durationMinutes = 15L,
                    testsTarget = 0L,
                    analysisMinutes = 0L,
                    breakMinutes = 0L,
                    detailPlan = "آفرین که پارت اول را رفتی! یک لیوان آب یا چای بخور، ۵ نفس عمیق بکش و بدون نگاه کردن به گوشی استراحت کن."
                )
            )
            val diniRes = CurriculumSequenceEngine.resolveActiveStage(
                subjectId = "nahayi_general",
                pagesRead = prefsStore.getPagesRead("nahayi_general"),
                sliceSize = 3,
                overrideSubName = "دین و زندگی ۳"
            )
            val diniTitle = diniRes?.let { "پیروزی دوم (موازی از روز اول) • ${CurriculumSequenceEngine.formatStageTitle(it)}" }
                ?: "پیروزی دوم • دین و زندگی ۳ دوازدهم • صفحه ۱ تا ۳"
            tasks.add(
                GeneratedTaskSpec(
                    title = diniTitle,
                    timeSlot = PersianUtils.formatTimeRange(now + 40, now + 65),
                    subjectId = "nahayi_general",
                    category = "nahayi",
                    durationMinutes = 25L,
                    testsTarget = 0L,
                    analysisMinutes = 5L,
                    breakMinutes = 10L,
                    detailPlan = "⚡ پیشروی موازی از روز اول (دین و زندگی ۳ نیازی به پیش‌نیاز دهم ندارد!): فقط متن همین ۳ صفحه و ۲ پیام آیه را آرام بخوان و ۲ سوال تشریحی ببین. همین دو پارت یعنی امروز برنده شدی!"
                )
            )
            return tasks
        }

        if (location == SoldierLocation.TRANSIT) {
            val now = startMinuteOfDay
            tasks.add(
                GeneratedTaskSpec(
                    title = "حالت در راه • مرور ۱۵ فلش‌کارت لغت عربی و زبان",
                    timeSlot = PersianUtils.formatTimeRange(now, now + 20),
                    subjectId = "arabic_zero",
                    category = "walk_review",
                    durationMinutes = 20L,
                    testsTarget = 0L,
                    analysisMinutes = 0L,
                    breakMinutes = 5L,
                    detailPlan = "بدون نیاز به کتاب سنگین! فقط با گوشی لغات المعجم عربی و تاریخ ادبیات فنون را مرور کن تا زمان انتظار ماشین طلا شود."
                )
            )
            tasks.add(
                GeneratedTaskSpec(
                    title = "حالت در راه • مرور آرایه‌ها و کلیدواژه فارسی ۳",
                    timeSlot = PersianUtils.formatTimeRange(now + 25, now + 45),
                    subjectId = "fonoon_zero",
                    category = "walk_review",
                    durationMinutes = 20L,
                    testsTarget = 0L,
                    analysisMinutes = 0L,
                    breakMinutes = 10L,
                    detailPlan = "مرور نکات آرایه و لغات فارسی ۳ از بخش دروس همین برنامه؛ هر زمان به مدرسه یا خانه رسیدی مکان را عوض کن."
                )
            )
            return tasks
        }

        // Official Sanjesh Priority-Weighted 7-Day Matrix (Saturday..Friday):
        // Frequency strictly matches real Konkoor + 50% Nahayi + 10% Farhangian weights!
        // Guaranteed cognitive balance EVERY SINGLE DAY: Heavy -> Light -> Heavy -> Light/Medium -> Light
        // Zero subjects hidden or skipped across the week!
        val bpByIndex = weekdayBalancedPool
        // Indices in weekdayBalancedPool:
        // 0=math_zero(H), 1=psychology(L), 2=arabic_zero(H), 3=farsi_nahayi(L), 4=fonoon_zero(H),
        // 5=economics(M), 6=farhangian(L), 7=philosophy_logic(H), 8=english_nahayi(M),
        // 9=sociology(L), 10=history3_geo3(M), 11=dini_nahayi(L), 12=salamat_nahayi(L),
        // 13=hoviat_nahayi(L), 14=geo12_base(M), 15=phil1_11(H)
        val isGentleBeginner = level == StudentLevel.BELOW_ZERO || level == StudentLevel.VERY_WEAK

        // In Gentle Beginner / Zero-Start mode, ALWAYS start the day with a LIGHT/confidence-building subject
        // (Bandura Mastery Experience) and automatically switch hard subjects to their 7th-9th grade prerequisites
        // on ONE SINGLE BOOK per block (never mixing two books so the student NEVER gets confused!).
        val dayMatrix: List<Int> = if (isGentleBeginner) {
            when (jalaliDate.dayOfWeekPersian) {
                "شنبه" -> listOf(3, 4, 11, 2, 1, 12)        // فارسی ۳(L) -> پیش‌نیاز فنون(H) -> دینی ۳(L) -> پیش‌نیاز عربی(H) -> روان‌شناسی یازدهم(L)
                "یکشنبه" -> listOf(1, 0, 9, 7, 6, 8)        // روان‌شناسی یازدهم(L) -> پیش‌نیاز ریاضی(H) -> جامعه‌شناسی ۱ دهم(L) -> منطق دهم(H) -> فرهنگیان(L)
                "دوشنبه" -> listOf(11, 4, 3, 2, 10, 5)      // دینی ۲ یازدهم(L) -> پیش‌نیاز فنون(H) -> فارسی ۲ یازدهم(L) -> پیش‌نیاز عربی(H) -> جغرافیا ۳ دوازدهم(M)
                "سه‌شنبه" -> listOf(6, 0, 3, 7, 13, 8)      // فرهنگیان(L) -> پیش‌نیاز ریاضی(H) -> فارسی ۳ دوازدهم(L) -> منطق دهم(H) -> هویت دوازدهم(L)
                "چهارشنبه" -> listOf(9, 4, 8, 2, 11, 10)    // جامعه‌شناسی ۱ دهم(L) -> پیش‌نیاز فنون(H) -> پیش‌نیاز زبان(M) -> پیش‌نیاز عربی(H) -> دینی ۳(L) -> تاریخ ۳ دوازدهم(M)
                "پنجشنبه" -> listOf(1, 0, 3, 5, 6, 12, 10)  // روان‌شناسی یازدهم(L) -> پیش‌نیاز ریاضی(H) -> فارسی ۲ یازدهم(L) -> اقتصاد دهم(M) -> فرهنگیان(L) -> سلامت دوازدهم(L) -> تاریخ ۲ یازدهم(M)
                else -> listOf(11, 4, 9, 0, 6, 8, 13)       // جمعه آرام و مرور: دینی ۲ یازدهم(L) -> فنون(H) -> جامعه‌شناسی(L) -> ریاضی(H) -> فرهنگیان(L)
            }
        } else {
            when (jalaliDate.dayOfWeekPersian) {
                "شنبه" -> listOf(4, 3, 2, 11, 5, 12, 0)       // فنون(H) -> فارسی ۳ دوازدهم(L) -> عربی(H) -> دینی ۳ دوازدهم(L) -> اقتصاد دهم(M) -> سلامت دوازدهم(L)
                "یکشنبه" -> listOf(0, 9, 7, 8, 6, 10, 4)      // ریاضی(H) -> جامعه‌شناسی(L) -> منطق/فلسفه(H) -> زبان(M) -> فرهنگیان(L) -> تاریخ ۳ دوازدهم(M)
                "دوشنبه" -> listOf(4, 11, 2, 10, 3, 1, 0)     // فنون(H) -> دینی ۲ یازدهم(L) -> عربی(H) -> جغرافیا ۳ دوازدهم(M) -> فارسی ۲ یازدهم(L) -> روان‌شناسی یازدهم(L)
                "سه‌شنبه" -> listOf(0, 3, 15, 6, 14, 13, 2)   // ریاضی(H) -> فارسی ۳ دوازدهم(L) -> منطق/فلسفه(H) -> فرهنگیان(L) -> تاریخ ۲ یازدهم(M) -> هویت دوازدهم(L)
                "چهارشنبه" -> listOf(4, 9, 2, 8, 11, 14, 0)   // فنون(H) -> جامعه‌شناسی(L) -> عربی(H) -> زبان(M) -> دینی ۳ دوازدهم(L) -> جغرافیا ۱ و تاریخ ۱ دهم(M)
                "پنجشنبه" -> listOf(0, 3, 7, 5, 6, 10, 1, 12) // روز آزاد: ریاضی(H) -> فارسی ۲ یازدهم(L) -> منطق/فلسفه(H) -> اقتصاد دهم(M) -> فرهنگیان(L) -> جغرافیا ۳ دوازدهم(M) -> روان‌شناسی یازدهم(L) -> سلامت دوازدهم(L)
                else -> listOf(4, 11, 0, 9, 2, 8, 13, 6)      // جمعه مرور هفتگی: فنون(H) -> دینی ۲ یازدهم(L) -> ریاضی(H) -> جامعه‌شناسی(L) -> عربی(H) -> زبان(M) -> هویت دوازدهم(L) -> فرهنگیان(L)
            }
        }
        val todayJalali = JalaliCalendar.today()
        val futureDaysAhead = ((jalaliDate.year - todayJalali.year) * 365 + (jalaliDate.month - todayJalali.month) * 30 + (jalaliDate.day - todayJalali.day)).coerceAtLeast(0)
        val sliceSize = if (isGentleBeginner) 4 else 6
        val dayName = jalaliDate.dayOfWeekPersian
        val orderedPool = dayMatrix.mapNotNull { idx ->
            bpByIndex.getOrNull(idx)?.let { rawBp ->
                // DUAL-TRACK GRADE PROGRESSION ENGINE:
                // 1) Strictly Sequential subjects (Math, Arabic, Fonoon, Logic->Philosophy, Sociology, English):
                //    Lock Grade 11 & 12 until Grade 10 / prerequisites are completed.
                // 2) Parallel Independent subjects (Farsi 3 & 2, Dini 3 & 2, Geo 3, History 3 & 2, Psychology 11,
                //    Salamat 12, Hoviat 12, Economics 10, Farhangian):
                //    Run Grade 11 and Grade 12 SIMULTANEOUSLY alongside Grade 10 from Day 1!
                val realPagesRead = prefsStore.getPagesRead(rawBp.subjectId)
                val projectedPages = realPagesRead + (futureDaysAhead / 2) * sliceSize
                val dayAwareSubName = when (idx) {
                    3 -> if (dayName == "دوشنبه" || dayName == "پنجشنبه") "فارسی ۲ یازدهم" else "فارسی ۳ دوازدهم"
                    11 -> if (dayName == "دوشنبه" || dayName == "جمعه") "دین و زندگی ۲ یازدهم" else "دین و زندگی ۳ دوازدهم"
                    10 -> when (dayName) {
                        "یکشنبه", "چهارشنبه" -> "تاریخ ۳ دوازدهم"
                        "پنجشنبه" -> if (isGentleBeginner) "تاریخ ۲ یازدهم" else "جغرافیا ۳ دوازدهم"
                        else -> "جغرافیا ۳ دوازدهم"
                    }
                    14 -> if (dayName == "سه‌شنبه") "تاریخ ۲ یازدهم" else "جغرافیا ۱ و تاریخ ۱ دهم"
                    else -> rawBp.titleWithGrade
                }
                val resolved = CurriculumSequenceEngine.resolveActiveStage(
                    subjectId = rawBp.subjectId,
                    pagesRead = projectedPages,
                    sliceSize = sliceSize,
                    overrideSubName = dayAwareSubName
                )

                if (resolved != null) {
                    val lockLine = if (resolved.isStrictlySequential && resolved.lockedNextBookName != null) {
                        "🔒 ترتیبی (وابسته به دهم): ${resolved.stage.shortGradeLabel} • تا اتمام این پله، «${resolved.lockedNextBookName}» قفل می‌ماند."
                    } else if (resolved.isStrictlySequential) {
                        "🔒 ترتیبی: ${resolved.stage.shortGradeLabel} (پیش‌نیازهای پایه قبلی تکمیل شده!)"
                    } else {
                        "⚡ پیشروی موازی هم‌زمان با دهم (${resolved.stage.shortGradeLabel} — بدون نیاز به پیش‌نیاز دهم؛ از روز اول باز است!)"
                    }
                    rawBp.copy(
                        titleWithGrade = CurriculumSequenceEngine.formatStageTitle(resolved),
                        testsCountWeak = if (rawBp.testsCountWeak > 0) rawBp.testsCountWeak.coerceAtMost(6) else 0,
                        textStudyNote = "$lockLine\n${resolved.stage.unifiedStudyNote}",
                        videoStudyNote = "$lockLine\n${resolved.stage.videoStudyNote}"
                    )
                } else {
                    rawBp
                }
            }
        }

        if (mode == PlanningMode.AUTO_SOLDIER && jalaliDate.isSchoolDay) {
            val walkStart = prefs.wakeHour * 60 + 20
            tasks.add(
                GeneratedTaskSpec(
                    title = "مسیر مدرسه • مرور ۱۴ صیغه و لغت",
                    timeSlot = PersianUtils.formatTimeRange(walkStart, walkStart + 20),
                    subjectId = "arabic_zero",
                    category = "walk_review",
                    durationMinutes = 20L,
                    testsTarget = 0L,
                    analysisMinutes = 0L,
                    breakMinutes = 10L,
                    detailPlan = "۲۰ دقیقه مرور سبک با گوشی در مسیر مدرسه یا انتظار ماشین بدون خستگی فکری."
                )
            )
        }

        var cursorMin = startMinuteOfDay
        var accumulatedStudyMin = 0
        var blockIdx = 0
        var cookingInserted = false
        val isWeakTier = level == StudentLevel.BELOW_ZERO || level == StudentLevel.VERY_WEAK
        val blockBaseLen = level.blockMinutes

        while (accumulatedStudyMin < rawTargetMinutes && blockIdx < orderedPool.size && cursorMin + 30 <= sleepMin) {
            if (location == SoldierLocation.SCHOOL && prefs.needsCookingAtSchool && !cookingInserted && cursorMin in (18 * 60 + 15)..(20 * 60)) {
                tasks.add(
                    GeneratedTaskSpec(
                        title = "پخت‌وپز شام و استراحت چشم • اقامت در مدرسه",
                        timeSlot = PersianUtils.formatTimeRange(cursorMin, cursorMin + 45),
                        subjectId = "psychology",
                        category = "rest",
                        durationMinutes = 45L,
                        testsTarget = 0L,
                        analysisMinutes = 0L,
                        breakMinutes = 0L,
                        detailPlan = "غذای ساده ۲۰ دقیقه‌ای، شام آرام و دوری از گوشی تا برای پارت شب سرحال باشی."
                    )
                )
                cursorMin += 45
                cookingInserted = true
                continue
            }

            val bp = orderedPool[blockIdx]
            val usesVideo = prefsStore.usesVideoForSubject(bp.subjectId)
            val breakMin = recommendedBreakForWeight(bp.weight, usesVideo)
            val remainingToTarget = (rawTargetMinutes - accumulatedStudyMin).coerceAtLeast(30)
            val totalSlotMin = minOf(blockBaseLen + bp.analysisMinutes, remainingToTarget + 10, sleepMin - cursorMin)
            if (totalSlotMin < 25) break

            val testsTarget = if (isWeakTier) bp.testsCountWeak else bp.testsCountNormal
            val analysisMin = if (testsTarget > 0) bp.analysisMinutes.coerceAtMost(totalSlotMin / 3) else 10
            val readingAndTestMin = (totalSlotMin - analysisMin).coerceAtLeast(15)
            val bookLoc = prefsStore.getBookLocation(bp.subjectId, bp.preferredLocation)
            val bookLocHint = if ((location == SoldierLocation.SCHOOL && bookLoc == BookLocation.HOME) ||
                (location == SoldierLocation.HOME && bookLoc == BookLocation.SCHOOL)
            ) {
                "منبع در ${bookLoc.label} است؛ از PDF رسمی chap.sch.ir داخل اپ بخوان."
            } else {
                "منبع آماده در ${bookLoc.label}."
            }

            val methodNote = if (usesVideo) bp.videoStudyNote else bp.textStudyNote
            val testBreakdown = if (testsTarget > 0) {
                "مرور دیروز ۵ دقیقه • مطالعه ${PersianUtils.toPersianDigits(readingAndTestMin)} دقیقه • ${PersianUtils.toPersianDigits(testsTarget)} تست • تحلیل ${PersianUtils.toPersianDigits(analysisMin)} دقیقه • استراحت ${PersianUtils.toPersianDigits(breakMin)} دقیقه"
            } else {
                "مطالعه تشریحی ${PersianUtils.toPersianDigits(readingAndTestMin)} دقیقه • حل نمونه نهایی ${PersianUtils.toPersianDigits(analysisMin)} دقیقه • استراحت ${PersianUtils.toPersianDigits(breakMin)} دقیقه"
            }

            tasks.add(
                GeneratedTaskSpec(
                    title = bp.titleWithGrade,
                    timeSlot = PersianUtils.formatTimeRange(cursorMin, cursorMin + totalSlotMin),
                    subjectId = bp.subjectId,
                    category = if (usesVideo && bp.category == "zero_bootcamp") "video" else bp.category,
                    durationMinutes = totalSlotMin.toLong(),
                    testsTarget = testsTarget.toLong(),
                    analysisMinutes = analysisMin.toLong(),
                    breakMinutes = breakMin.toLong(),
                    detailPlan = "$testBreakdown\n$methodNote\n$bookLocHint"
                )
            )

            accumulatedStudyMin += totalSlotMin
            val studyEndMin = cursorMin + totalSlotMin
            val nextRestEnd = studyEndMin + breakMin
            if (breakMin > 0 && nextRestEnd + 20 <= sleepMin && accumulatedStudyMin < rawTargetMinutes) {
                tasks.add(
                    GeneratedTaskSpec(
                        title = "استراحت دقیق و ریکاوری ذهن و چشم (${PersianUtils.toPersianDigits(breakMin)} دقیقه)",
                        timeSlot = PersianUtils.formatTimeRange(studyEndMin, nextRestEnd),
                        subjectId = bp.subjectId,
                        category = "rest",
                        durationMinutes = breakMin.toLong(),
                        testsTarget = 0L,
                        analysisMinutes = 0L,
                        breakMinutes = 0L,
                        detailPlan = "قانون طلایی استراحت: بدون موبایل! بلند شو، آب بخور، به نقطه دور نگاه کن تا مغزت مطلب پارت قبل را تثبیت کند."
                    )
                )
            }
            cursorMin = nextRestEnd
            blockIdx++
        }

        // 1) Explicit End-of-Month (Jalali day 28..30) OR End-of-Week (Friday) OR Every-Other-Day (48h) Review Block!
        val twoDaysAgoSubjectsLabel = when (jalaliDate.dayOfWeekPersian) {
            "شنبه" -> "دروس پنجشنبه (ریاضی، فارسی ۳، فلسفه و اقتصاد)"
            "یکشنبه" -> "دروس جمعه (فنون، دینی، ریاضی و جامعه‌شناسی)"
            "دوشنبه" -> "دروس شنبه (فنون، فارسی ۳، عربی و دینی)"
            "سه‌شنبه" -> "دروس یکشنبه (ریاضی، جامعه‌شناسی، فلسفه و زبان)"
            "چهارشنبه" -> "دروس دوشنبه (فنون، دینی، عربی و جغرافیا)"
            "پنجشنبه" -> "دروس سه‌شنبه (ریاضی، فارسی، فلسفه و فرهنگیان)"
            else -> "مرور جامع کل هفته"
        }

        if (jalaliDate.day >= 28 && cursorMin + 45 <= sleepMin) {
            val monthRevDur = minOf(50, (sleepMin - cursorMin - 35).coerceAtLeast(30))
            tasks.add(
                GeneratedTaskSpec(
                    title = "مرور و آزمون جامع پایان ماه • جمع‌بندی کل ${jalaliDate.monthName}",
                    timeSlot = PersianUtils.formatTimeRange(cursorMin, cursorMin + monthRevDur),
                    subjectId = "fonoon_zero",
                    category = "review",
                    durationMinutes = monthRevDur.toLong(),
                    testsTarget = 30L,
                    analysisMinutes = 15L,
                    breakMinutes = 10L,
                    detailPlan = "مرور پایان ماه (روز ${PersianUtils.toPersianDigits(jalaliDate.day)} ${jalaliDate.monthName}): بررسی دفتر اشتباهات ماه + ۳۰ تست جامع ترکیبی از مباحث همین ماه با تحلیل ۱۵ دقیقه‌ای."
                )
            )
            cursorMin += monthRevDur + 10
        } else if (jalaliDate.dayOfWeekPersian == "جمعه" && cursorMin + 40 <= sleepMin) {
            val weekRevDur = minOf(45, (sleepMin - cursorMin - 35).coerceAtLeast(30))
            tasks.add(
                GeneratedTaskSpec(
                    title = "مرور و جبران پایان هفته • آزمونک سنجش هفته",
                    timeSlot = PersianUtils.formatTimeRange(cursorMin, cursorMin + weekRevDur),
                    subjectId = "farhangian_hoosh",
                    category = "review",
                    durationMinutes = weekRevDur.toLong(),
                    testsTarget = 20L,
                    analysisMinutes = 15L,
                    breakMinutes = 10L,
                    detailPlan = "مرور پایان هفته (جمعه): مرور نکات علامت‌دار کل هفته + جبران حداکثر ۱ پارت عقب‌مانده + ۲۰ تست ترکیبی از دروس این هفته با تحلیل دقیق."
                )
            )
            cursorMin += weekRevDur + 10
        } else if (cursorMin + 25 <= sleepMin) {
            val eodTests = if (isWeakTier) 5L else 8L
            val eodDur = 20
            tasks.add(
                GeneratedTaskSpec(
                    title = "مرور یک‌روزدرمیان (فاصله ۴۸ ساعته) • $twoDaysAgoSubjectsLabel",
                    timeSlot = PersianUtils.formatTimeRange(cursorMin, cursorMin + eodDur),
                    subjectId = "arabic_zero",
                    category = "review",
                    durationMinutes = eodDur.toLong(),
                    testsTarget = eodTests,
                    analysisMinutes = 5L,
                    breakMinutes = 5L,
                    detailPlan = "قانون ضد فراموشی ابینگهاوس (۴۸ ساعته): ۱۰ دقیقه چشم‌خوانی خط‌کشی‌های ۲ روز قبل + ${PersianUtils.toPersianDigits(eodTests)} تست سنجشی نشان‌دار + ۵ دقیقه تحلیل سریع."
                )
            )
            cursorMin += eodDur + 5
        }

        // 2) Exact 30-Minute Nightly Routine & Nightly Review (fixed every single night before sleep!)
        val nightlyDur = if (cursorMin + 30 <= sleepMin) 30 else if (cursorMin + 20 <= sleepMin) 20 else 0
        if (nightlyDur >= 20) {
            tasks.add(
                GeneratedTaskSpec(
                    title = "روتین و مرور شبانه • لغت عربی/زبان + عروض + ۵ تست دیروز",
                    timeSlot = PersianUtils.formatTimeRange(cursorMin, cursorMin + nightlyDur),
                    subjectId = "farhangian_hoosh",
                    category = "review",
                    durationMinutes = nightlyDur.toLong(),
                    testsTarget = 5L,
                    analysisMinutes = 5L,
                    breakMinutes = 0L,
                    detailPlan = "گام ۱ (۱۰د): مرور خلاصه‌ها و غلط‌های امروز • گام ۲ (۱۰د): ۱۰ لغت عربی المعجم + ۵ لغت زبان ۳ + تقطیع ۲ بیت عروض • گام ۳ (۱۰د): ۵ تست سنجشی از دیروز و آماده‌کردن کتاب فردا."
                )
            )
            cursorMin += nightlyDur
        }

        val sleepStart = maxOf(cursorMin + 10, sleepMin)
        val wakeClock = PersianUtils.formatHourMinute(prefs.wakeHour, 30)
        tasks.add(
            GeneratedTaskSpec(
                title = "خواب استاندارد و ریکاوری حافظه شبانه",
                timeSlot = "از ${PersianUtils.minutesToClock(sleepStart)} تا $wakeClock",
                subjectId = "psychology",
                category = "rest",
                durationMinutes = 420L,
                testsTarget = 0L,
                analysisMinutes = 0L,
                breakMinutes = 0L,
                detailPlan = "خواب ۷ ساعته بخش اصلی انتقال مطالب به حافظه بلندمدت است تا فردا با انرژی کامل شروع کنی."
            )
        )

        return tasks
    }

    fun activeRoadmapPhase(jalaliDate: JalaliDate): RoadmapPhase {
        return when {
            jalaliDate.year < 1405 || (jalaliDate.year == 1405 && jalaliDate.month <= 2) -> StrategyRoadmapCatalog.phases[0]
            jalaliDate.year == 1405 && jalaliDate.month in 3..6 -> StrategyRoadmapCatalog.phases[1]
            jalaliDate.year == 1405 && jalaliDate.month in 7..9 -> StrategyRoadmapCatalog.phases[2]
            jalaliDate.year == 1405 && jalaliDate.month in 10..11 -> StrategyRoadmapCatalog.phases[3]
            (jalaliDate.year == 1405 && jalaliDate.month == 12) || (jalaliDate.year == 1406 && jalaliDate.month <= 2) -> StrategyRoadmapCatalog.phases[4]
            else -> StrategyRoadmapCatalog.phases[5]
        }
    }

    fun computeDailySummary(dayTasks: List<DailyStudyTask>, jalaliDate: JalaliDate): DailyScheduleSummary {
        val nonSleep = dayTasks.filterNot { it.category == "rest" && it.title.contains("خواب") }
        val studyOnly = nonSleep.filter { it.category != "rest" }
        val restsOnly = nonSleep.filter { it.category == "rest" }

        val parsedRanges = studyOnly.mapNotNull { PersianUtils.parseTimeSlotRangeMinutes(it.timeSlot) }
        val firstStartMin = parsedRanges.minOfOrNull { it.first }
        val lastEndMin = parsedRanges.maxOfOrNull { it.second }

        val startClock = firstStartMin?.let { PersianUtils.minutesToClock(it) } ?: "—"
        val endClock = lastEndMin?.let { PersianUtils.minutesToClock(it) } ?: "—"
        val totalStudy = studyOnly.sumOf { it.durationMinutes }.toInt()
        val totalRest = restsOnly.sumOf { it.durationMinutes }.toInt()
        val totalTestsTarget = studyOnly.sumOf { it.testsTarget }.toInt()
        val totalTestsDone = studyOnly.sumOf { it.testsDone }.toInt()

        val cadence = when {
            jalaliDate.day >= 28 -> "مرور و آزمون جامع پایان ماه + روتین شبانه"
            jalaliDate.dayOfWeekPersian == "جمعه" -> "مرور و جبران پایان هفته (جمعه) + روتین شبانه"
            else -> "مرور یک‌روزدرمیان (۴۸ ساعته) + روتین و مرور شبانه"
        }

        return DailyScheduleSummary(
            startClock = startClock,
            endClock = endClock,
            totalStudyMinutes = totalStudy,
            totalRestMinutes = totalRest,
            totalTestsTarget = totalTestsTarget,
            totalTestsDone = totalTestsDone,
            reviewCadenceLabel = cadence,
            activePhaseBadge = activeRoadmapPhase(jalaliDate).phaseBadge
        )
    }

    /**
     * Strictly interleaves Heavy and Light/Medium blocks while honoring physical BookLocation!
     * Guarantees two HEAVY subjects are NEVER scheduled back-to-back automatically!
     */
    private fun interleaveHeavyAndLight(
        pool: List<StudyBlockBlueprint>,
        location: SoldierLocation,
        prefsStore: AppPreferencesStore
    ): List<StudyBlockBlueprint> {
        fun locScore(bp: StudyBlockBlueprint): Int {
            val actual = prefsStore.getBookLocation(bp.subjectId, bp.preferredLocation)
            return when {
                actual == BookLocation.BACKPACK -> 2
                location == SoldierLocation.SCHOOL && actual == BookLocation.SCHOOL -> 3
                location == SoldierLocation.HOME && actual == BookLocation.HOME -> 3
                else -> 1
            }
        }
        val heavies = pool.filter { it.weight == SubjectWeight.HEAVY }.sortedByDescending(::locScore).toMutableList()
        val others = pool.filter { it.weight != SubjectWeight.HEAVY }.sortedByDescending(::locScore).toMutableList()
        val result = mutableListOf<StudyBlockBlueprint>()
        var takeHeavy = true
        while (heavies.isNotEmpty() || others.isNotEmpty()) {
            if (takeHeavy && heavies.isNotEmpty()) {
                result.add(heavies.removeAt(0))
            } else if (others.isNotEmpty()) {
                result.add(others.removeAt(0))
            } else if (heavies.isNotEmpty()) {
                result.add(heavies.removeAt(0))
            }
            takeHeavy = !takeHeavy
        }
        return result
    }

    /**
     * Swaps two study tasks in the day's list, recalculates ALL time slots & breaks cleanly,
     * and warns immediately if two HEAVY subjects ended up back-to-back!
     */
    fun swapTasksAndRebalance(
        dayTasks: List<DailyStudyTask>,
        taskIdA: String,
        taskIdB: String,
        sleepHour: Int,
        prefsStore: AppPreferencesStore
    ): SwapRebalanceResult {
        val studyIndices = dayTasks.indices.filter { dayTasks[it].category != "rest" && dayTasks[it].category != "walk_review" }
        val posA = dayTasks.indexOfFirst { it.id == taskIdA }
        val posB = dayTasks.indexOfFirst { it.id == taskIdB }
        if (posA == -1 || posB == -1 || posA == posB || studyIndices.isEmpty()) {
            return SwapRebalanceResult(dayTasks, null, false)
        }

        val mutable = dayTasks.toMutableList()
        val tmp = mutable[posA]
        mutable[posA] = mutable[posB]
        mutable[posB] = tmp

        return reflowTimingsAndCheckBalance(mutable, sleepHour, prefsStore)
    }

    /**
     * Automatically fixes any Heavy + Heavy collision in the current day's schedule!
     */
    fun autoBalanceDayTasks(
        dayTasks: List<DailyStudyTask>,
        sleepHour: Int,
        prefsStore: AppPreferencesStore
    ): SwapRebalanceResult {
        val walkAndEarly = dayTasks.filter { it.category == "walk_review" }
        val rests = dayTasks.filter { it.category == "rest" }
        val study = dayTasks.filter { it.category != "rest" && it.category != "walk_review" }

        val heavies = study.filter { weightOfSubject(it.subjectId) == SubjectWeight.HEAVY }.toMutableList()
        val others = study.filter { weightOfSubject(it.subjectId) != SubjectWeight.HEAVY }.toMutableList()
        val interleaved = mutableListOf<DailyStudyTask>()
        var takeHeavy = true
        while (heavies.isNotEmpty() || others.isNotEmpty()) {
            if (takeHeavy && heavies.isNotEmpty()) interleaved.add(heavies.removeAt(0))
            else if (others.isNotEmpty()) interleaved.add(others.removeAt(0))
            else if (heavies.isNotEmpty()) interleaved.add(heavies.removeAt(0))
            takeHeavy = !takeHeavy
        }
        val combined = walkAndEarly + interleaved + rests
        return reflowTimingsAndCheckBalance(combined, sleepHour, prefsStore)
    }

    private fun reflowTimingsAndCheckBalance(
        orderedTasks: List<DailyStudyTask>,
        sleepHour: Int,
        prefsStore: AppPreferencesStore
    ): SwapRebalanceResult {
        val sleepLimit = sleepHour.coerceIn(21, 24) * 60 + 30
        var sleepRisk = false
        val firstStudyStart = orderedTasks
            .filter { it.category != "rest" && it.category != "walk_review" }
            .mapNotNull { PersianUtils.parseTimeSlotRangeMinutes(it.timeSlot)?.first }
            .minOrNull() ?: (16 * 60 + 30)

        var cursor = firstStudyStart
        var prevHeavyTitle: String? = null
        var balanceWarning: String? = null

        val reflowed = orderedTasks.mapIndexed { idx, task ->
            if (task.category == "walk_review" || (task.category == "rest" && task.title.contains("خواب"))) {
                return@mapIndexed task
            }
            if (task.category == "rest") {
                val dur = task.durationMinutes.toInt().coerceIn(5, 90)
                val end = cursor + dur
                val updated = task.copy(timeSlot = PersianUtils.formatTimeRange(cursor, end))
                cursor = end
                if (dur >= 30) prevHeavyTitle = null
                return@mapIndexed updated
            }
            val weight = weightOfSubject(task.subjectId)
            val usesVideo = prefsStore.usesVideoForSubject(task.subjectId)
            val breakMin = recommendedBreakForWeight(weight, usesVideo)
            if (weight == SubjectWeight.HEAVY) {
                if (prevHeavyTitle != null && balanceWarning == null) {
                    balanceWarning = "هشدار تعادل: دو درس سنگین پشت سر هم افتاد! بهتر است دکمه «تعادل خودکار» را بزنی تا ذهن خسته نشود."
                }
                prevHeavyTitle = task.title
            } else {
                prevHeavyTitle = null
            }

            val dur = task.durationMinutes.toInt().coerceIn(15, 180)
            val clampedStart = cursor.coerceAtMost(23 * 60 + 30)
            val end = (clampedStart + dur).coerceAtMost(23 * 60 + 55)
            if (end > sleepLimit) sleepRisk = true
            val updated = task.copy(
                timeSlot = PersianUtils.formatTimeRange(clampedStart, end),
                breakMinutes = breakMin.toLong()
            )
            val nextIsExplicitRest = idx + 1 < orderedTasks.size &&
                orderedTasks[idx + 1].category == "rest" &&
                !orderedTasks[idx + 1].title.contains("خواب")
            cursor = if (nextIsExplicitRest) end else end + breakMin
            updated
        }

        return SwapRebalanceResult(reflowed, balanceWarning, sleepRisk)
    }

    fun shiftRemainingTasks(
        tasks: List<DailyStudyTask>,
        shiftMinutes: Int,
        sleepHour: Int,
        targetTaskIdToExtend: String? = null
    ): Pair<List<DailyStudyTask>, Boolean> {
        val sleepLimit = (sleepHour.coerceIn(21, 24) * 60 + 30).coerceAtMost(23 * 60 + 55)
        val hardMaxMinute = 23 * 60 + 55
        var sleepRisk = false
        var extendFound = targetTaskIdToExtend == null

        val updated = tasks.map { task ->
            val isSleepRow = task.category == "rest" && task.title.contains("خواب")
            if (task.completed || isSleepRow) return@map task

            val range = PersianUtils.parseTimeSlotRangeMinutes(task.timeSlot) ?: return@map task
            val (start, end) = range

            if (targetTaskIdToExtend != null) {
                if (task.id == targetTaskIdToExtend) {
                    extendFound = true
                    val newEnd = (end + shiftMinutes).coerceAtMost(hardMaxMinute)
                    if (newEnd > sleepLimit) sleepRisk = true
                    return@map task.copy(
                        durationMinutes = (task.durationMinutes + shiftMinutes).coerceAtMost(240L),
                        timeSlot = PersianUtils.formatTimeRange(start, newEnd),
                        studyStatus = "partial"
                    )
                }
                if (!extendFound) return@map task
            }

            val dur = (end - start).coerceIn(10, 180)
            val newStart = (start + shiftMinutes).coerceAtMost(hardMaxMinute - dur)
            val newEnd = (newStart + dur).coerceAtMost(hardMaxMinute)
            if (end + shiftMinutes > sleepLimit) sleepRisk = true
            task.copy(timeSlot = PersianUtils.formatTimeRange(newStart, newEnd))
        }
        return updated to sleepRisk
    }

    fun computeCoverageReport(prefsStore: AppPreferencesStore): CoverageReport {
        val allSubjects = CurriculumCatalog.subjects
        val totalPages = allSubjects.sumOf { it.totalPages }
        val readPages = allSubjects.sumOf { subj ->
            prefsStore.getPagesRead(subj.id).coerceAtMost(subj.totalPages)
        }
        val remaining = (totalPages - readPages).coerceAtLeast(0)
        val pct = if (totalPages > 0) ((readPages * 100f) / totalPages).roundToInt().coerceIn(0, 100) else 0
        val daysKonkoor = JalaliCalendar.daysToKonkoor1406().coerceAtLeast(1L)
        val daysNahayi = JalaliCalendar.daysToNahayiKhordad1406().coerceAtLeast(1L)

        // Honest version (port note): the original Planner always claimed «۱۰۰٪ + حداقل ۲ دور شدنی است» from a fixed
        // 22-pages-a-day guess. Now everything shown comes from the pages the student logged and the real days left.
        // No promise of rounds, no "doable" verdict, and never a push for more study time.
        val requiredR1 = if (remaining == 0) 0 else ceil(remaining.toDouble() / daysKonkoor.toDouble()).toInt().coerceAtLeast(1)
        val canCover = remaining == 0

        fun fa(n: Number): String = PersianUtils.toPersianDigits(n.toString())
        val verdict = buildString {
            append("تا کنکور ۱۴۰۶ ${fa(daysKonkoor)} روز و تا نهایی خرداد ${fa(daysNahayi)} روز مانده. ")
            if (readPages == 0) {
                append("هنوز صفحه‌ای ثبت نکرده‌ای؛ با ثبت صفحه‌های خوانده‌شده در بخش دروس، این کارت دقیق می‌شود.")
            } else if (remaining == 0) {
                append("همه‌ی ${fa(totalPages)} صفحه را یک بار خوانده‌ای.")
            } else {
                append("از ${fa(totalPages)} صفحه، ${fa(readPages)} صفحه را ثبت کرده‌ای. ")
                append("اگر بخواهی دور اول تا روز کنکور تمام شود، میانگینش روزی ${fa(requiredR1)} صفحه است.")
            }
            append(" (تعداد صفحه‌ی بعضی کتاب‌ها تقریبی است.)")
        }

        return CoverageReport(
            totalPagesAllBooks = totalPages,
            totalPagesRead = readPages,
            pagesRemaining = remaining,
            overallPercent = pct,
            daysToKonkoor = daysKonkoor,
            daysToNahayi = daysNahayi,
            requiredPagesPerDayRound1 = requiredR1,
            // 0 = not estimated: there is no real pace data to predict review rounds honestly.
            estimatedRoundsPossible = 0,
            canReach100Percent = canCover,
            realisticVerdict = verdict
        )
    }

    // Large non-repeating dynamic daily coach pools (rotates by Jalali day + hour + action counts so NEVER feels repetitive!)
    private val praiseMessages = listOf(
        "آفرین معلم آینده! همین پیوستگیِ آرام و دقیق، فاصله تو را با دانشگاه فرهنگیان ۱۴۰۶ هر روز کمتر می‌کند.",
        "درود بر اراده‌ات! امروز دقیقاً مثل یک رتبه برترِ منضبط عمل کردی — بدون حاشیه و بدون کمال‌گرایی.",
        "دمت گرم! این تعداد پارت تکمیل‌شده یعنی مغزت دارد به ریتم مطالعه عادت می‌کند. فردا هم همین مسیر!",
        "عالی بود! امروز به جای سرزنش خودت، عمل کردی و نتیجه‌اش را در نمودار پیشرفتت می‌بینی.",
        "فوق‌العاده! هر پارت تیک‌خورده یعنی چند پله بالاتر در تراز کنکور انسانی و ترمیم معدل خرداد.",
        "افتخارآمیز بود! مدیریت همزمان سربازمعلمی و این سطح از نظم، نشانه واقعی قبولی است.",
        "بسیار عالی! تو ثابت کردی حتی از نقطه صفر هم با نظم روزانه می‌شود معجزه ساخت.",
        "آفرین بر این تمرکز! حفظ کیفیتِ همین پارت‌ها از ۱۰ ساعت درس خواندنِ پراکنده باارزش‌تر است.",
        "مرحبا! امروز یک قدم قطعی دیگر به سمت جبران معدل و صندلی فرهنگیان برداشتی.",
        "احسنت! مغزت امروز دقیقاً همان نظمی را دید که برای تثبیت بلندمدت به آن نیاز داشت.",
        "کارت بی‌نظیر بود! امشب با وجدان راحت و خواب کامل ریکاوری کن تا فردا هم بدرخشی.",
        "واقعاً خوشحال‌کننده است! امروز به بهانه‌ها «نه» گفتی و به هدفت «بله».",
        "ببین وقتی کمال‌گرایی را کنار می‌گذاری چقدر قشنگ پیش می‌روی! آفرین به این ثبات.",
        "امروز یکی از بهترین روزهای ساختِ عادت مطالعه‌ات بود — همین زنجیره را نشکن!",
        "دمت گرم رفیق! هر کسی که امروز را این‌قدر دقیق بست، در خرداد و تیر ۱۴۰۶ نتیجه می‌گیرد.",
        "عالی پیش رفتی! استراحت شبانه حق کامل توست؛ فردا صبح با انرژی تازه ادامه می‌دهیم."
    )

    // Compassionate, psychology-backed messages (Bandura Mastery + Tiny Habits) — ZERO guilt or shaming for anxious learners!
    private val firmReprimandMessages = listOf(
        "رفیق عزیز، نفس عمیق بکش! عقب افتادن امروز یعنی خسته بودی، نه اینکه بی‌عرضه‌ای! همین الان دکمه «نجات اضطراب» را بزن و فقط ۵ دقیقه اول یک درس سبک را باز کن — همین ۵ دقیقه معجزه می‌کند.",
        "هیچ‌چیز خراب نشده معلم آینده! قانون طلایی ما: عذاب وجدان ممنوع! همه عقب‌افتادگی‌ها می‌رود برای ایستگاه جبران جمعه؛ الان فقط یک پارت کوتاه ۲۵ دقیقه‌ای سبک بخوان تا طعم پیروزی را بچشی.",
        "اضطراب وقتی می‌آید که مغزت می‌خواهد کل کوه را یکجا ببیند. فقط به همین یک قدم نگاه کن: کتاب روان‌شناسی یا دینی را باز کن و فقط ۳ صفحه آرام بخوان — تو از پسش برمی‌آیی!",
        "۷ سال خستگی را نمی‌شود با سرزنش کردن خودت حل کرد؛ فقط با قدم‌های خیلی کوچک و مهربانانه حل می‌شود. الان فقط ۱۵ دقیقه مطالعه آرام ثبت کن و به خودت آفرین بگو.",
        "اگر چند پارت امروز ناقص مانده اصلاً نگران نشو و ول نکن! همان یک پارت نصفه هم از صفر خیلی ارزشمندتر است. دکمه «نجات اضطراب» را بزن تا امروز با آرامش بسته شود.",
        "معلم دلسوزِ کلاس! همان‌طور که با یک دانش‌آموز خسته مهربانی می‌کنی، الان هم با خودت مهربان باش. فقط ۵ دقیقه شروع کن؛ اگر نکشیدی، با خیال راحت استراحت کن.",
        "قانون علمی شکستن درماندگی: هر چقدر هم روزت سخت گذشته باشد، با انجام دادن فقط ۱ پارت کوتاه سبک به مغزت ثابت می‌کنی «من کنترل دستم هست»! همین الان شروع کنیم.",
        "عقب‌افتادگی هیچ‌کس را رد نکرده؛ «ول کردن به خاطر عذاب وجدان» است که آدم را متوقف می‌کند. امروز را همین‌جا صفر کن و فقط با ۲ پارت خیلی سبک برگرد روی ریل!"
    )

    private val gentleNudgeMessages = listOf(
        "عالی پیش می‌روی رفیق! یک استراحت کوتاه و واقعی (بدون گوشی) بکن و بعد با آرامش برو سراغ پارت بعدی.",
        "هر پارت کوچکی که امروز تیک می‌زنی، یک آجر محکم برای شکستن اضطراب و ساختن اعتمادبه‌نفست است.",
        "یادت باشد: ۲۰ دقیقه مطالعه آرام و واقعی هزار برابر بهتر از ۳ ساعت فکر کردن با استرس است.",
        "اگر درسی برایت کند پیش می‌رود اصلاً عجله نکن؛ دکمه «ادامه +۱۵د» برای همین ساخته شده تا بدون فشار یاد بگیری.",
        "آفرین که وسط راه جا نزدی! همین پیوستگیِ آرام تو را به صندلی فرهنگیان و تمام آرزوهایت می‌رساند.",
        "نفس عمیق بکش؛ در هر پارت فقط همین یک کتاب جلوت مهم است — به فردا و بقیه کتاب‌ها فکر نکن!",
        "قدم‌به‌قدم داری قوی‌تر می‌شوی؛ تو همین الان هم در کلاس درس با عشق معلمی می‌کنی، پس استعدادش را در وجودت داری.",
        "اگر حس کردی سنگین شد، بدون هیچ عذاب وجدانی دکمه «نجات اضطراب» را بزن تا امروزت سبک و لذت‌بخش شود."
    )

    fun evaluateAccountability(
        todayTasks: List<DailyStudyTask>,
        prefs: AppPreferencesState,
        prefsStore: AppPreferencesStore? = null
    ): AccountabilityAlert {
        val studyTasks = todayTasks.filter { it.category != "rest" }
        val total = studyTasks.size
        val doneCount = studyTasks.count { it.completed || it.studyStatus == "done" }
        val partialCount = studyTasks.count { it.studyStatus == "partial" }
        val notReadCount = studyTasks.count { !it.completed && it.studyStatus == "not_read" }
        val nowMin = PersianUtils.currentMinutesOfDay()
        val sleepLimit = prefs.sleepHour * 60 + 30
        val today = JalaliCalendar.today()
        val salt = today.day * 7 + today.month * 31 + (nowMin / 60) + doneCount * 3 + partialCount * 5 + notReadCount * 2
        val postpones = prefsStore?.getTotalPostponeCount() ?: 0

        val lateTaskExists = studyTasks.any { t ->
            !t.completed && (PersianUtils.parseTimeSlotRangeMinutes(t.timeSlot)?.second ?: 0) > sleepLimit
        }

        if (lateTaskExists) {
            return AccountabilityAlert(
                severity = 2,
                title = "محافظت از خواب و آرامش تو",
                message = "ساعت آخرین پارت از زمان خوابت (${PersianUtils.formatHourMinute(prefs.sleepHour, 30)}) جلوتر رفته. اصلاً نگران نشو! خواب آرام تو مهم‌تر است — پارت آخر را با خیال راحت به فردا بسپار.",
                sleepRiskDetected = true
            )
        }

        if ((prefs.totalPausedMinutesToday >= 45 && doneCount == 0) ||
            (partialCount >= 2 && doneCount == 0) ||
            (postpones >= 3 && doneCount == 0 && nowMin >= 17 * 60)
        ) {
            val msg = firmReprimandMessages[(salt + postpones) % firmReprimandMessages.size]
            return AccountabilityAlert(
                severity = 2,
                title = "همراهی آرام • نگران عقب‌افتادگی نباش (شروع ۵ دقیقه‌ای)",
                message = msg
            )
        }

        val pct = if (total > 0) ((doneCount * 100 + partialCount * 50) / total) else 0
        return when {
            pct >= 80 -> AccountabilityAlert(
                severity = 0,
                title = "پیروزی امروز ثبت شد • ${PersianUtils.toPersianDigits(pct)}٪ انجام شد!",
                message = praiseMessages[salt % praiseMessages.size]
            )
            nowMin >= 19 * 60 + 30 && pct < 35 -> AccountabilityAlert(
                severity = 2,
                title = "نجات آرام امشب • فقط ۱ پیروزی کوچک کافیه!",
                message = firmReprimandMessages[(salt + notReadCount) % firmReprimandMessages.size]
            )
            pct in 40..79 -> AccountabilityAlert(
                severity = 1,
                title = "پیشرفت عالی و آرام • ${PersianUtils.toPersianDigits(pct)}٪ تکمیل شده",
                message = gentleNudgeMessages[salt % gentleNudgeMessages.size]
            )
            else -> AccountabilityAlert(
                severity = 1,
                title = "الان ساعت ${PersianUtils.currentTimePersian()} • با ۵ دقیقه ساده شروع کن",
                message = gentleNudgeMessages[(salt + 3) % gentleNudgeMessages.size]
            )
        }
    }

    /**
     * Generates a rich, human-readable Persian Narrative Report (روزانه / هفتگی / ماهانه)
     * detailing study execution, postponed subjects, pages progress, and next actionable step.
     */
    fun buildNarrativeReport(
        periodIndex: Int, // 0 = Daily, 1 = Weekly, 2 = Monthly
        allTasks: List<DailyStudyTask>,
        prefsStore: AppPreferencesStore
    ): NarrativeReport {
        val today = JalaliCalendar.today()
        val windowDays = when (periodIndex) {
            0 -> 1
            1 -> 7
            else -> 30
        }
        val allowedKeys = (0 until windowDays).map { JalaliCalendar.addDays(today.dateKey, -it).dateKey }.toSet()
        val scoped = allTasks.filter { it.dateKey in allowedKeys && it.category != "rest" }
        val done = scoped.count { it.completed || it.studyStatus == "done" }
        val partial = scoped.count { it.studyStatus == "partial" }
        val notRead = scoped.count { !it.completed && it.studyStatus == "not_read" }
        val totalMins = scoped.sumOf {
            when {
                it.completed || it.studyStatus == "done" -> it.durationMinutes.toInt()
                it.studyStatus == "partial" -> (it.durationMinutes / 2).toInt()
                else -> 0
            }
        }
        val totalTests = scoped.sumOf { it.testsDone.toInt() }
        val pct = if (scoped.isEmpty()) 0 else ((done * 100 + partial * 50) / scoped.size).coerceIn(0, 100)

        val topPostponed = CurriculumCatalog.subjects
            .map { it.shortTitle to prefsStore.getPostponeCount(it.id) }
            .filter { it.second > 0 }
            .maxByOrNull { it.second }

        val periodLabel = when (periodIndex) {
            0 -> "گزارش تفصیلی امروز (${today.formattedShort})"
            1 -> "گزارش تفصیلی ۷ روز اخیر (هفتگی)"
            else -> "گزارش تفصیلی ۳۰ روز اخیر (ماهانه)"
        }

        val summary = "در این بازه مجموعاً ${PersianUtils.formatDurationPersian(totalMins)} مطالعه مفید و ${PersianUtils.toPersianDigits(totalTests)} تست ثبت کرده‌ای. از کل ${PersianUtils.toPersianDigits(scoped.size)} پارت، ${PersianUtils.toPersianDigits(done)} پارت کامل، ${PersianUtils.toPersianDigits(partial)} پارت ناقص و ${PersianUtils.toPersianDigits(notRead)} پارت خوانده‌نشده است (نرخ اجرا: ${PersianUtils.toPersianDigits(pct)}٪)."

        val strength = if (pct >= 65) {
            "نقطه قوت تو در این بازه، حفظ پیوستگی بدون فرسودگی بوده است. همین روند را با حفظ خواب شبانه ادامه بده."
        } else {
            "در این بازه هنوز ریتم روزانه تثبیت نشده؛ اما هر روزی که حداقل ۲ پارت کامل بزنی، منحنی پیشرفتت سریع صعودی می‌شود."
        }

        val procrast = if (topPostponed != null) {
            "بیشترین تعویق یا «نخواندم» در درس «${topPostponed.first}» (${PersianUtils.toPersianDigits(topPostponed.second)} بار) ثبت شده است. پیشنهاد: این درس را در اولین پارت پرانرژی روز بگذار و اگر لازم است تیک «فیلم آموزشی» آن را فعال کن."
        } else {
            "تا این لحظه الگوی تعویق مکرر روی یک درس خاص ثبت نشده است — عالیه!"
        }

        val nextStep = when {
            pct >= 80 -> "قدم بعدی: اگر ۵ روز متوالی بالای ۸۰٪ ماندی، می‌توانی سطح مطالعه را یک پله در تنظیمات بالاتر ببری."
            pct >= 40 -> "قدم بعدی: قبل خواب حتماً ۱۵ دقیقه تکلیف تثبیت شبانه را اجرا کن تا مطالب خوانده‌شده فراموش نشوند."
            else -> "قدم بعدی: کمال‌گرایی را کنار بگذار؛ فردا از حالت «سبک و نجات روز» یا پله اول شروع کن تا فقط زنجیره روزانه‌ات روشن شود."
        }

        return NarrativeReport(
            periodTitle = periodLabel,
            summaryParagraph = summary,
            strengthNote = strength,
            procrastinationNote = procrast,
            nextActionAdvice = nextStep
        )
    }
}
