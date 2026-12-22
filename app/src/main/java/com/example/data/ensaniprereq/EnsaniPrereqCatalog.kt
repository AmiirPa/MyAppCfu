package com.example.data.ensaniprereq

object EnsaniPrereqCatalog {
    val stages: List<EnsaniPrereqStage> = buildList {
        addAll(EnsaniPrereqPhase1Data.stages)
        addAll(EnsaniPrereqPhase2Data.stages)
        addAll(EnsaniPrereqPhase3Data.stages)
    }.sortedBy { it.order }

    val totalTopicsCount: Int by lazy(LazyThreadSafetyMode.PUBLICATION) {
        stages.sumOf { it.topics.size }
    }

    val totalChecklistCount: Int by lazy(LazyThreadSafetyMode.PUBLICATION) {
        stages.sumOf { it.readinessChecklist.size }
    }

    private val stagesById: Map<String, EnsaniPrereqStage> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        stages.associateBy { it.id }
    }

    private val stagesByOrder: Map<Int, EnsaniPrereqStage> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        stages.associateBy { it.order }
    }

    fun stageById(id: String): EnsaniPrereqStage? = stagesById[id]

    fun stageByOrder(order: Int): EnsaniPrereqStage? = stagesByOrder[order]

    fun nextStageAfter(stageId: String): EnsaniPrereqStage? {
        val idx = stages.indexOfFirst { it.id == stageId }
        return if (idx >= 0 && idx < stages.lastIndex) stages[idx + 1] else null
    }

    /**
     * برنامهٔ ۱۴روزهٔ پیشنهادی برای رفتنِ ترتیبی از دبستان و راهنمایی به دهم انسانی
     */
    val startPlan14Days: List<EnsaniStartDay> = listOf(
        EnsaniStartDay(1, "شروع حساب پایه", listOf(1), "گام ۱.۱ و ۱.۲: جدول ضرب، اولویت عملیات و کسر/اعشار", 60),
        EnsaniStartDay(2, "درصد و نمودار (مادر اقتصاد)", listOf(1), "گام ۱.۳ و ۱.۴: تناسب، درصدگیری ذهنی و میانگین/نمودار", 60),
        EnsaniStartDay(3, "صوت، هجا و جمله پایه", listOf(2), "گام ۲.۱ تا ۲.۴: ۶ مصوت، نهاد و گزاره، هم‌آواها و صفت/قید", 60),
        EnsaniStartDay(4, "ورود به عربی (اسم‌ها)", listOf(3), "گام ۳.۱ و ۳.۲: مفرد/مثنی/جمع، ضمایر و اسم‌های اشاره", 75),
        EnsaniStartDay(5, "قلب عربی (۱۴ صیغه)", listOf(3), "گام ۳.۳: ماضی و مضارع + مستقبل، کانَ و لَم", 75),
        EnsaniStartDay(6, "تکمیل عربی پایه", listOf(3), "گام ۳.۴ و ۳.۵: امر/نهی، حروف جر و صفت در برابر مضاف‌الیه", 75),
        EnsaniStartDay(7, "مرور هفته اول + رفع اشکال", listOf(1, 2, 3), "تست‌های کوتاه تمام گام‌های ۱ تا ۳ و پر کردن چک‌لیست‌ها", 50),
        EnsaniStartDay(8, "زبان انگلیسی (پایه و حال)", listOf(4), "گام ۴.۱ تا ۴.۳: S+V+O، افعال to be، حال ساده و استمراری", 65),
        EnsaniStartDay(9, "زبان انگلیسی (گذشته و آینده)", listOf(4), "گام ۴.۴ و ۴.۵: گذشته ساده، آینده برای Vision 1 و in/on/at", 65),
        EnsaniStartDay(10, "ریاضی ۷ تا ۹ (بخش اول)", listOf(5), "گام ۵.۱ تا ۵.۳: عدد منفی، معادله خطی و ۳ اتحاد طلایی", 75),
        EnsaniStartDay(11, "ریاضی ۷ تا ۹ + اقتصاد", listOf(5, 6), "گام ۵.۴ تا ۵.۶ (مجموعه/تابع/آمار) + اقتصاد (مالیات و تورم)", 80),
        EnsaniStartDay(12, "علوم و فنون و عروض", listOf(7), "گام ۷.۱ تا ۷.۴: خط عروضی، ۵ رکن، قافیه و ۴ آرایه مادر", 75),
        EnsaniStartDay(13, "منطق، تاریخ و جغرافیا", listOf(8, 9), "تصور/تصدیق، نسبت‌های ۴گانه، قرن، ایران باستان و اختلاف ساعت", 75),
        EnsaniStartDay(14, "جامعه، دینی و استارت دهم!", listOf(10, 11), "کنش اجتماعی، هدایت، روش مطالعه و ورود رسمی به کتاب‌های دهم!", 60)
    )
}
