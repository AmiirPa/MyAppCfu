package com.example.data.zeroacademy

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Immutable
import com.example.data.local.AccountScopedPrefs
import com.example.data.local.ActiveAccount
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * پنج ستون اصلی برنامه مطالعاتی از صفر مطلق:
 * ریاضی، علوم و فنون، عروض و قافیه، عربی و زبان انگلیسی.
 */
enum class ZeroPillar(
    val id: String,
    val title: String,
    val shortTitle: String,
    val track: ZeroTrack,
    val dayLabel: String
) {
    MATH("math", "ریاضی", "ریاضی", ZeroTrack.MATH, "شنبه"),
    FONOON("fonoon", "علوم و فنون", "فنون", ZeroTrack.FONOON, "یک‌شنبه"),
    AROOZ("arooz", "عروض و قافیه", "عروض", ZeroTrack.AROOZ, "دوشنبه"),
    ARABIC("arabic", "عربی", "عربی", ZeroTrack.ARABIC, "سه‌شنبه"),
    ENGLISH("english", "زبان انگلیسی", "انگلیسی", ZeroTrack.ENGLISH, "چهارشنبه")
}

@Immutable
data class ZeroPlanWeekMeta(
    val week: Int,
    val title: String,
    val focusSummary: String,
    val reviewGoal: String
)

@Immutable
data class ZeroPlanStep(
    val id: String,
    val week: Int,
    val dayOrder: Int,
    val pillar: ZeroPillar,
    val title: String,
    val goal: String,
    val estimatedMinutes: Int,
    val moduleId: String,
    val actionItems: List<String>,
    val starterDrills: List<ZeroQuickCheck>
)

@Immutable
data class ZeroFivePillarPlanSnapshot(
    val completedStepIds: Set<String> = emptySet(),
    val passedDrillKeys: Set<String> = emptySet()
) {
    fun isStepDone(stepId: String): Boolean = stepId in completedStepIds
    fun isDrillPassed(stepId: String, drillIndex: Int): Boolean = "$stepId:$drillIndex" in passedDrillKeys

    fun weekDoneCount(week: Int): Int =
        ZeroFivePillarPlanData.stepsForWeek(week).count { it.id in completedStepIds }

    fun pillarDoneCount(pillar: ZeroPillar): Int =
        ZeroFivePillarPlanData.stepsForPillar(pillar).count { it.id in completedStepIds }

    val totalDoneCount: Int
        get() = ZeroFivePillarPlanData.allSteps.count { it.id in completedStepIds }

    val totalStepsCount: Int
        get() = ZeroFivePillarPlanData.allSteps.size

    val overallFraction: Float
        get() = if (totalStepsCount == 0) 0f else totalDoneCount.toFloat() / totalStepsCount.toFloat()
}

class ZeroFivePillarPlanStore(
    context: Context,
    accountId: String? = ActiveAccount.uid
) {
    private val appContext = context.applicationContext

    @Volatile
    var accountId: String? = accountId?.takeIf { it.isNotBlank() }
        private set

    private var prefs: SharedPreferences = AccountScopedPrefs.open(appContext, PREFS_NAME, this.accountId)
    private val _snapshot = MutableStateFlow(read())
    val snapshot: StateFlow<ZeroFivePillarPlanSnapshot> = _snapshot.asStateFlow()

    @Synchronized
    fun switchAccount(newAccountId: String?) {
        val target = newAccountId?.takeIf { it.isNotBlank() }
        if (target == accountId) return
        accountId = target
        prefs = AccountScopedPrefs.open(appContext, PREFS_NAME, target)
        _snapshot.value = read()
    }

    @Synchronized
    fun toggleStepCompleted(stepId: String): Boolean {
        val cur = _snapshot.value
        val nowDone = stepId !in cur.completedStepIds
        val next = if (nowDone) cur.completedStepIds + stepId else cur.completedStepIds - stepId
        prefs.edit().putStringSet(KEY_DONE_STEPS, HashSet(next)).apply()
        _snapshot.value = cur.copy(completedStepIds = next)
        return nowDone
    }

    @Synchronized
    fun recordDrillPassed(stepId: String, drillIndex: Int) {
        val key = "$stepId:$drillIndex"
        val cur = _snapshot.value
        if (key in cur.passedDrillKeys) return
        val next = cur.passedDrillKeys + key
        prefs.edit().putStringSet(KEY_PASSED_DRILLS, HashSet(next)).apply()
        _snapshot.value = cur.copy(passedDrillKeys = next)
    }

    private fun read(): ZeroFivePillarPlanSnapshot = ZeroFivePillarPlanSnapshot(
        completedStepIds = prefs.getStringSet(KEY_DONE_STEPS, emptySet())?.toSet().orEmpty(),
        passedDrillKeys = prefs.getStringSet(KEY_PASSED_DRILLS, emptySet())?.toSet().orEmpty()
    )

    companion object {
        const val PREFS_NAME = "zero_five_pillar_plan_v1"
        private const val KEY_DONE_STEPS = "done_steps"
        private const val KEY_PASSED_DRILLS = "passed_drills"
    }
}

@Volatile
private var planStoreInstance: ZeroFivePillarPlanStore? = null

fun zeroFivePillarPlanStoreFor(context: Context): ZeroFivePillarPlanStore =
    planStoreInstance ?: synchronized(ZeroFivePillarPlanStore::class.java) {
        planStoreInstance ?: ZeroFivePillarPlanStore(context.applicationContext).also { store ->
            planStoreInstance = store
            ActiveAccount.addListener { store.switchAccount(it) }
            store.switchAccount(ActiveAccount.uid)
        }
    }

/**
 * نقشه راه ۸ هفته‌ای از سطح کاملاً صفر تا تسلط پایه روی ۵ درس کلیدی.
 * همهٔ شناسه‌های moduleId به مباحث واقعی آکادمی منفی صفر متصل هستند.
 */
object ZeroFivePillarPlanData {

    val weeks: List<ZeroPlanWeekMeta> = listOf(
        ZeroPlanWeekMeta(
            week = 1,
            title = "هفته ۱ · شکستن ترس و اولین آجرها",
            focusSummary = "شروع کاملاً بی‌دردسر: ضرب و اولویت، قالب‌های شعر، هجا با دست زدن، تشخیص اسم و فعل و اولین جمله‌های انگلیسی.",
            reviewGoal = "پنجشنبه و جمعه: ۱۰ دقیقه مرور کارت‌های این هفته و حل دوبارهٔ تمرین‌های ساده."
        ),
        ZeroPlanWeekMeta(
            week = 2,
            title = "هفته ۲ · علامت‌ها، تشبیه، تقطیع و فعل",
            focusSummary = "ورود آرام به عددهای منفی، تشبیه و استعاره، بریدن رکن‌های شعر، ۱۴ صیغهٔ عربی و جمله‌سازی سادهٔ انگلیسی.",
            reviewGoal = "پنجشنبه و جمعه: ۵ مثال با دست‌خط خودت روی کاغذ بنویس تا در حافظه تثبیت شود."
        ),
        ZeroPlanWeekMeta(
            week = 3,
            title = "هفته ۳ · کسر، مجاز و کنایه، اختیارات و ترجمه",
            focusSummary = "یادگیری کاربردی کسر و درصد، فرق مجاز و کنایه، اختیارات وزنی، امر و نهی و زمان‌های حال انگلیسی.",
            reviewGoal = "پنجشنبه و جمعه: از هر درس فقط ۳ تمرین آسان را بدون نگاه به پاسخ حل کن."
        ),
        ZeroPlanWeekMeta(
            week = 4,
            title = "هفته ۴ · توان، بدیع لفظی، اوزان همسان و ضمیر",
            focusSummary = "توان و رادیکال، موسیقی کلمات، ۴ آهنگ اصلی عروض، ضمیر و اضافه در عربی و گذشته و آینده در انگلیسی.",
            reviewGoal = "پنجشنبه و جمعه: ایستگاه تثبیت نیمهٔ راه — مرور قوانین طلایی هفته‌های ۱ تا ۴."
        ),
        ZeroPlanWeekMeta(
            week = 5,
            title = "هفته ۵ · معادله، بدیع معنوی، اوزان دوری و نقش‌ها",
            focusSummary = "حل معادلهٔ درجه یک با ترازو، تضاد و تلمیح و ایهام، وزن رباعی و دوری، فاعل و مفعول و صفت/مقایسه در انگلیسی.",
            reviewGoal = "پنجشنبه و جمعه: حل ۲ سؤال بسیار ساده از هر مبحث در حالت بدون زمان."
        ),
        ZeroPlanWeekMeta(
            week = 6,
            title = "هفته ۶ · تابع، آرایه‌های سطح ۲، ۱۰ وزن طلایی و ابواب",
            focusSummary = "شناخت تابع و خط راست، حسن تعلیل و اسلوب معادله، بانک ۱۰ وزن پرتکرار، ابواب مزید و مجهول/شرطی انگلیسی.",
            reviewGoal = "پنجشنبه و جمعه: مرور صوتی و نوشتاری مثال‌های نشان‌شده در آکادمی منفی صفر."
        ),
        ZeroPlanWeekMeta(
            week = 7,
            title = "هفته ۷ · مجموعه و آمار، سبک‌ها، قافیه و نواسخ",
            focusSummary = "میانگین و میانه و احتمال، تشخیص ۴ سبک شعر، قاعده‌های قافیه و ردیف، مجهول و کانَ/إِنَّ و افعال ناقص انگلیسی.",
            reviewGoal = "پنجشنبه و جمعه: ساخت یک برگهٔ جمع‌بندی یک‌صفحه‌ای از کل هفته‌های ۵ تا ۷."
        ),
        ZeroPlanWeekMeta(
            week = 8,
            title = "هفته ۸ · جمع‌بندی پایه و آمادگی برای تست آموزشی",
            focusSummary = "اتحادها و دنباله‌ها، تاریخ ادبیات، تبصره‌های قافیه، استثناء و عدد و درک مطلب عربی و انگلیسی.",
            reviewGoal = "پنجشنبه و جمعه: آزمون خودسنجی آرام و شروع مطالعهٔ درس به درس کتاب درسی."
        )
    )

    val allSteps: List<ZeroPlanStep> = listOf(
        // ────────────────────── WEEK 1 ──────────────────────
        ZeroPlanStep(
            id = "p1_w1_math", week = 1, dayOrder = 1, pillar = ZeroPillar.MATH,
            title = "حسابِ پایه: ضرب، تقسیم و ترتیب درست محاسبه",
            goal = "بدون ماشین‌حساب بفهمی اول ضرب و پرانتز انجام می‌شود یا جمع و تفریق.",
            estimatedMinutes = 20, moduleId = "za_math_07_arithmetic_rules",
            actionItems = listOf("جدول ترتیب عملیات را یک بار بلند بخوان.", "دو مثال خیلی سادهٔ ضرب ذهنی در ۱۰ و ۵ را روی کاغذ حل کن.", "تمرینک دو سؤالی پایین را بدون عجله بزن."),
            starterDrills = listOf(
                ZeroQuickCheck("حاصل ۲ + ۳ × ۴ چند است؟", listOf("۲۰", "۱۴", "۱۰", "۲۴"), 1, "اول ضرب انجام می‌شود: ۳ × ۴ = ۱۲، سپس ۲ + ۱۲ = ۱۴."),
                ZeroQuickCheck("کدام عدد بر ۵ بخش‌پذیر است؟", listOf("۱۲۳", "۴۰۷", "۳۸۵", "۹۱۲"), 2, "عددی بر ۵ بخش‌پذیر است که رقم یکان آن ۰ یا ۵ باشد.")
            )
        ),
        ZeroPlanStep(
            id = "p1_w1_fonoon", week = 1, dayOrder = 2, pillar = ZeroPillar.FONOON,
            title = "آشنایی چشمی با قالب‌های شعر فارسی",
            goal = "از ظاهر قافیه‌ها و تعداد بیت‌ها بفهمی شعر مثنوی، غزل، قصیده یا قطعه است.",
            estimatedMinutes = 20, moduleId = "za_fon_07_forms_and_structure",
            actionItems = listOf("الگوی قافیهٔ AA/BB/CC و AA/BA/CA را با هم مقایسه کن.", "یک شعر ۲ بیتی را از روی شروع وزنش بررسی کن.", "تمرین تشخیص قالب پایین را حل کن."),
            starterDrills = listOf(
                ZeroQuickCheck("در کدام قالب هر بیت قافیهٔ مستقل خودش را دارد (AA / BB / CC)؟", listOf("غزل", "مثنوی", "قطعه", "رباعی"), 1, "داستان‌های بلند منظوم با مثنوی سروده می‌شوند تا هر بیت قافیهٔ تازه داشته باشد."),
                ZeroQuickCheck("در کدام قالب مصرع اول قافیه ندارد و فقط آخر مصرع‌های زوج هم‌قافیه‌اند؟", listOf("قصیده", "غزل", "قطعه", "مثنوی"), 2, "الگوی قافیه در قطعه به صورت «— A / — A» است.")
            )
        ),
        ZeroPlanStep(
            id = "p1_w1_arooz", week = 1, dayOrder = 3, pillar = ZeroPillar.AROOZ,
            title = "اولین قدم عروض: شمردن هجاها با دست زدن",
            goal = "فرق صدای کوتاه (U)، بلند (—) و کشیده (—U) را با گوش بشناسی.",
            estimatedMinutes = 20, moduleId = "za_arz_01_syllables",
            actionItems = listOf("کلمه‌های «درخت»، «مادر» و «کتاب» را آهسته بخش کن و دست بزن.", "قانون مهم «نونِ ساکن بعد از آ/او/ای در پایان» را یادداشت کن.", "هر دو تمرین پایین را بزن."),
            starterDrills = listOf(
                ZeroQuickCheck("کلمهٔ «مادَر» چند هجاست و علامتش چیست؟", listOf("U —", "— —", "U U", "— U"), 1, "ما (بلند —) + دَر (بلند —) = دو هجای بلند (— —)."),
                ZeroQuickCheck("هجای «سَـ» در آغاز کلمهٔ «سَلام» چه نوع هجایی است؟", listOf("کوتاه (U)", "بلند (—)", "کشیده (—U)", "صامت تنها"), 0, "صامت + مصوت کوتاه (فتحه، کسره، ضمه) همیشه هجای کوتاه (U) می‌سازد.")
            )
        ),
        ZeroPlanStep(
            id = "p1_w1_arabic", week = 1, dayOrder = 4, pillar = ZeroPillar.ARABIC,
            title = "اسم، فعل و حرف با نشانه‌های چشمی",
            goal = "بدون دانستن معنی، فقط از روی «الـ»، تنوین و «ة» نوع کلمه را بشناسی.",
            estimatedMinutes = 20, moduleId = "za_arb_01_word_types",
            actionItems = listOf("سه نشانهٔ قطعی اسم (الـ، تنوین، ة) را روی کاغذ بکش.", "۵ حرف جر کوتاه (فی، من، إلی، علی، عن) را یک بار مرور کن.", "دو تمرین پایین را حل کن."),
            starterDrills = listOf(
                ZeroQuickCheck("کلمهٔ «مَدرَسَةٌ» از چه نوعی است؟", listOf("فعل ماضی", "فعل مضارع", "اسم", "حرف جر"), 2, "داشتن «ة» و تنوین فقط مخصوص اسم است."),
                ZeroQuickCheck("کلمهٔ «فی» در عبارت «فی البَیْتِ» چه نقشی دارد؟", listOf("اسم", "حرف جر", "فعل امر", "جمع مؤنث"), 1, "«فی» به معنای «در» حرف جر است و اسم بعدش را کسره (مجرور) می‌کند.")
            )
        ),
        ZeroPlanStep(
            id = "p1_w1_english", week = 1, dayOrder = 5, pillar = ZeroPillar.ENGLISH,
            title = "الفبا، this/that، جمع بستن اسم و ساعت ساده",
            goal = "با ۴ کلمهٔ اشاره و قانون جمع (+s)، اولین ساختارهای انگلیسی را بسازی.",
            estimatedMinutes = 20, moduleId = "za_eng_07_alphabet_numbers_basics",
            actionItems = listOf("جدول نزدیک/دور × مفرد/جمع (this, that, these, those) را بنویس.", "۳ جمع بی‌قاعده (child→children, man→men, tooth→teeth) را مرور کن.", "دو تمرین پایین را بزن."),
            starterDrills = listOf(
                ZeroQuickCheck("برای اشاره به «یک کتاب روی میزِ کناریِ من» کدام درست است؟", listOf("This book", "These book", "Those book", "That books"), 0, "نزدیک + مفرد = this."),
                ZeroQuickCheck("شکل جمع درست واژهٔ «child» (کودک) چیست؟", listOf("childs", "childes", "children", "childrens"), 2, "child جمع بی‌قاعده است و تبدیل به children می‌شود.")
            )
        ),

        // ────────────────────── WEEK 2 ──────────────────────
        ZeroPlanStep(
            id = "p1_w2_math", week = 2, dayOrder = 1, pillar = ZeroPillar.MATH,
            title = "عددهای مثبت و منفی، قرینه و قدر مطلق",
            goal = "جمع و تفریق و ضرب عددهای علامت‌دار را با مفهوم دماسنج و بدهکاری حل کنی.",
            estimatedMinutes = 22, moduleId = "za_math_01_numbers",
            actionItems = listOf("یک محور ساده از −۵ تا +۵ روی کاغذ بکش.", "فرق قانون ضرب علامت‌ها با جمع دو بدهی را یادداشت کن.", "دو تمرین سادهٔ پایین را بزن."),
            starterDrills = listOf(
                ZeroQuickCheck("حاصل (−۴) + (−۳) کدام است؟", listOf("+۷", "−۷", "−۱", "+۱"), 1, "دو عدد هم‌علامت منفی جمع می‌شوند و علامت منفی می‌ماند: −۷."),
                ZeroQuickCheck("کدام عدد بزرگ‌تر است؟", listOf("−۱۰", "−۲", "−۵", "−۲۰"), 1, "روی محور اعداد، −۲ سمت راست‌تر از بقیه و نزدیک‌تر به صفر است.")
            )
        ),
        ZeroPlanStep(
            id = "p1_w2_fonoon", week = 2, dayOrder = 2, pillar = ZeroPillar.FONOON,
            title = "تشبیه ساده و بلیغ در برابر استعاره و تشخیص",
            goal = "بفهمی چه وقتی دو طرف مقایسه حاضرند (تشبیه) و چه وقتی یکی حذف شده (استعاره).",
            estimatedMinutes = 22, moduleId = "za_fon_01_tashbih",
            actionItems = listOf("۴ رکن تشبیه را روی یک جملهٔ روزمره پیدا کن.", "۳ ترکیب تشخیص (مانند خندهٔ گل) را از کتاب یا ذهن بنویس.", "تمرین پایین را حل کن."),
            starterDrills = listOf(
                ZeroQuickCheck("در جملهٔ «صورتش مانند ماه روشن است»، «مانند» چیست؟", listOf("مشبه", "مشبه‌به", "ادات تشبیه", "وجه‌شبه"), 2, "کلمه‌هایی چون مانند، چون و چو ادات تشبیه هستند."),
                ZeroQuickCheck("در عبارت «ابر گریست» کدام آرایه وجود دارد؟", listOf("تشخیص (جان‌بخشی)", "تشبیه کامل", "جناس تام", "سجع"), 0, "گریه کردن رفتار انسان است که به ابر نسبت داده شده.")
            )
        ),
        ZeroPlanStep(
            id = "p1_w2_arooz", week = 2, dayOrder = 3, pillar = ZeroPillar.AROOZ,
            title = "تقطیع هجایی و بریدن رکن‌های ساده",
            goal = "یک مصرع کوتاه را خط‌به‌خط به U و — تبدیل کنی و آخر مصرع را همیشه بلند بگیری.",
            estimatedMinutes = 25, moduleId = "za_arz_02_cutting",
            actionItems = listOf("مصرع «توانا بود هر که دانا بود» را با دست‌زدن تقطیع کن.", "۵ رکن اصلی (فعولن، مفاعیلن، فاعلاتن، مستفعلن، مفتعلن) را روی برگه بنویس.", "تمرین پایین را جواب بده."),
            starterDrills = listOf(
                ZeroQuickCheck("در عروض، آخرین هجای هر مصرع همیشه چگونه محسوب می‌شود؟", listOf("کوتاه (U)", "بلند (—)", "حذف می‌شود", "دو هجای کوتاه"), 1, "به دلیل مکث در پایان مصرع، هجای آخر همیشه بلند (—) حساب می‌شود."),
                ZeroQuickCheck("علامت هجایی رکنِ «فَعولُن» کدام است؟", listOf("U — —", "— U —", "— — U", "U U —"), 0, "فَ (U) + عو (—) + لُن (—) = U — —.")
            )
        ),
        ZeroPlanStep(
            id = "p1_w2_arabic", week = 2, dayOrder = 4, pillar = ZeroPillar.ARABIC,
            title = "فعل ماضی و مضارع و رمز اول و آخر ۱۴ صیغه",
            goal = "از حرف اول مضارع (یـ، تـ، أ، نـ) و پسوند ماضی، فاعل و زمان فعل را تشخیص دهی.",
            estimatedMinutes = 25, moduleId = "za_arb_02_past_present",
            actionItems = listOf("۴ حرف آغازین مضارع (یـ، تـ، أ، نـ) را با معنای هرکدام بنویس.", "فرق «کَتَبْتُ» (من) و «کَتَبْتَ» (تو) را بلند تکرار کن.", "دو تمرین پایین را بزن."),
            starterDrills = listOf(
                ZeroQuickCheck("معنای فعل «ذَهَبْنا» چیست؟", listOf("من رفتم", "تو رفتی", "ما رفتیم", "آن‌ها رفتند"), 2, "پسوند «ـنا» در پایان فعل ماضی نشانهٔ «ما» است."),
                ZeroQuickCheck("فعل «أَکْتُبُ» مربوط به چه کسی و چه زمانی است؟", listOf("او نوشت", "من می‌نویسم", "ما می‌نویسیم", "شما نوشتید"), 1, "حرف «أَ» در اول مضارع نشانهٔ متکلم وحده (من) است.")
            )
        ),
        ZeroPlanStep(
            id = "p1_w2_english", week = 2, dayOrder = 5, pillar = ZeroPillar.ENGLISH,
            title = "ترتیب جمله در انگلیسی (S + V + O) و a/an/the",
            goal = "جمله‌های کوتاه فارسی را به نظم درست انگلیسی (فاعل + فعل + مفعول) تبدیل کنی.",
            estimatedMinutes = 22, moduleId = "za_eng_01_sounds_svo",
            actionItems = listOf("جملهٔ «من هر روز چای می‌نوشم» را با نظم انگلیسی بنویس.", "قاعدهٔ صدای مصوت برای a و an را با ۲ مثال تمرین کن.", "تمرین پایین را حل کن."),
            starterDrills = listOf(
                ZeroQuickCheck("کدام جمله نظم درستی در انگلیسی دارد؟", listOf("Ali tea drinks.", "Ali drinks tea.", "Drinks Ali tea.", "Tea Ali drinks."), 1, "در انگلیسی همیشه اول فاعل (Ali)، دوم فعل (drinks)، سوم مفعول (tea)."),
                ZeroQuickCheck("قبل از واژهٔ «apple» کدام حرف تعریف می‌آید؟", listOf("a", "an", "هیچ‌کدام", "is"), 1, "چون apple با صدای مصوت شروع می‌شود، از an استفاده می‌کنیم.")
            )
        ),

        // ────────────────────── WEEK 3 ──────────────────────
        ZeroPlanStep(
            id = "p1_w3_math", week = 3, dayOrder = 1, pillar = ZeroPillar.MATH,
            title = "کسر، نسبت و درصد به زبان روزمره",
            goal = "جمع و ضرب کسرها و حساب کردن تخفیف‌های ساده (۱۰٪، ۲۵٪، ۵۰٪) را یاد بگیری.",
            estimatedMinutes = 25, moduleId = "za_math_02_fractions",
            actionItems = listOf("یک دایره بکش و ۱/۲ + ۱/۴ آن را هاشور بزن.", "۱۰٪ و ۲۵٪ از ۲۰۰ تومان را ذهنی حساب کن.", "دو تمرین پایین را بزن."),
            starterDrills = listOf(
                ZeroQuickCheck("حاصل ۱/۴ + ۲/۴ چند است؟", listOf("۳/۸", "۳/۴", "۲/۸", "۱"), 1, "وقتی مخرج‌ها یکی باشند فقط صورت‌ها را جمع می‌کنیم: ۱ + ۲ = ۳ ⟶ ۳/۴."),
                ZeroQuickCheck("۵۰٪ از ۱۲۰ هزار تومان چقدر است؟", listOf("۱۲", "۳۰", "۶۰", "۵۰"), 2, "۵۰٪ یعنی نصف کردن عدد: ۱۲۰ ÷ ۲ = ۶۰.")
            )
        ),
        ZeroPlanStep(
            id = "p1_w3_fonoon", week = 3, dayOrder = 2, pillar = ZeroPillar.FONOON,
            title = "مجاز و کنایه با مثال‌های گفتار روزمره",
            goal = "فرق جایگزینی یک واژه (مجاز) را با عبارتِ دو‌لایه و ضرب‌المثلی (کنایه) بشناسی.",
            estimatedMinutes = 22, moduleId = "za_fon_02_majaz_kenaye",
            actionItems = listOf("دو مثال مجاز («یک لیوان خوردم») و دو مثال کنایه یادداشت کن.", "تست سریع شباهت / ارتباط / ضرب‌المثل را بخوان.", "دو تمرین پایین را بزن."),
            starterDrills = listOf(
                ZeroQuickCheck("در جملهٔ «یک استکان نوشیدم»، واژهٔ استکان چه آرایه‌ای دارد؟", listOf("مجاز (به معنی چای داخل استکان)", "تضاد", "تشبیه", "واج‌آرایی"), 0, "ظرف به جای محتوای داخل آن به کار رفته است."),
                ZeroQuickCheck("عبارت «سپر انداختن» کنایه از چیست؟", listOf("سفر کردن", "تسلیم شدن", "خوابیدن", "دویدن"), 1, "معنی پنهان و رایج سپر انداختن، پذیرفتن شکست و تسلیم شدن است.")
            )
        ),
        ZeroPlanStep(
            id = "p1_w3_arooz", week = 3, dayOrder = 3, pillar = ZeroPillar.AROOZ,
            title = "اختیارات شاعری: حذف همزه، کوتاه/بلند و ابدال",
            goal = "بفهمی وقتی دو هجای کوتاه جای یک بلند می‌نشینند شعر خراب نیست بلکه اختیار است.",
            estimatedMinutes = 25, moduleId = "za_arz_03_ekhtiyarat",
            actionItems = listOf("دو عبارت «از او» و «در آسمان» را پیوسته تلفظ کن و بشنو.", "قانون تبدیل U U به — (ابدال) را در جدول بنویس.", "دو تمرین پایین را بزن."),
            starterDrills = listOf(
                ZeroQuickCheck("پیوسته خواندن «از این» به صورت «اَزین» چه اختیاری است؟", listOf("حذف همزه", "ابدال", "تشدید", "سجع"), 0, "صامت ساکن کلمهٔ قبل به مصوت آغازین کلمهٔ بعد وصل شده است."),
                ZeroQuickCheck("جایگزینی یک هجای بلند (—) با دو هجای کوتاه (U U) چه نام دارد؟", listOf("قافیه", "ردیف", "ابدال", "موازنه"), 2, "هم‌ارزی وزنی دو کوتاه با یک بلند را ابدال می‌گویند.")
            )
        ),
        ZeroPlanStep(
            id = "p1_w3_arabic", week = 3, dayOrder = 4, pillar = ZeroPillar.ARABIC,
            title = "فعل امر و نهی، ماضی منفی و ترجمهٔ ساده",
            goal = "امر را از مضارع بسازی و فرق «لا تَذهَبْ» (نهی) و «لا یَذهَبُ» (نفی) را ببینی.",
            estimatedMinutes = 25, moduleId = "za_arb_03_amr_nahy_trans",
            actionItems = listOf("از تَجلِسُ و تَکتُبُ با ۳ گام فعل امر بساز.", "معنای «لَم + مضارع» (ماضی منفی) را با یک مثال بنویس.", "دو تمرین پایین را بزن."),
            starterDrills = listOf(
                ZeroQuickCheck("معنای «لا تَکذِبْ» چیست؟", listOf("دروغ نمی‌گوید", "دروغ نگو", "دروغ نگفت", "دروغ خواهد گفت"), 1, "«لا» همراه با مخاطب مجزوم (ساکن) یعنی نهی: دروغ نگو."),
                ZeroQuickCheck("«لَم یَذهَبْ» به کدام زمان ترجمه می‌شود؟", listOf("نمی‌رود (حال)", "نرفت (گذشته منفی)", "نرو (نهی)", "نخواهد رفت (آینده)"), 1, "«لَم» ظاهر فعل را مضارع می‌خواهد اما معنای آن را به گذشتهٔ منفی می‌برد.")
            )
        ),
        ZeroPlanStep(
            id = "p1_w3_english", week = 3, dayOrder = 5, pillar = ZeroPillar.ENGLISH,
            title = "افعال بودن (am / is / are و was / were)",
            goal = "جمله‌های اسمی دربارهٔ حال، شغل و مکان را بسازی و سؤالی و منفی کنی.",
            estimatedMinutes = 22, moduleId = "za_eng_02_to_be",
            actionItems = listOf("۳ جمله با I am / She is / They are دربارهٔ خودت بنویس.", "تبدیل is→was و are→were را مرور کن.", "دو تمرین پایین را بزن."),
            starterDrills = listOf(
                ZeroQuickCheck("جای خالی: «They ____ students.»", listOf("am", "is", "are", "was"), 2, "برای فاعل جمعِ They در زمان حال از are استفاده می‌کنیم."),
                ZeroQuickCheck("شکل سؤالی درستِ «She is ready.» کدام است؟", listOf("Does she is ready?", "Is she ready?", "She is ready?", "Do she ready?"), 1, "افعال to be برای سؤالی شدن خودشان به اول جمله می‌آیند.")
            )
        ),

        // ────────────────────── WEEK 4 ──────────────────────
        ZeroPlanStep(
            id = "p1_w4_math", week = 4, dayOrder = 1, pillar = ZeroPillar.MATH,
            title = "توان و رادیکال به زبان ساده",
            goal = "توان را ضرب تکراری و رادیکال را برعکس آن بفهمی.",
            estimatedMinutes = 25, moduleId = "za_math_03_powers_roots",
            actionItems = listOf("توان‌های ۲ از ۲¹ تا ۲⁵ را روی کاغذ محاسبه کن.", "جذر مربع‌های کامل ۴، ۹، ۱۶، ۲۵، ۳۶ و ۴۹ را مرور کن.", "دو تمرین پایین را بزن."),
            starterDrills = listOf(
                ZeroQuickCheck("حاصل ۲³ چند است؟", listOf("۶", "۸", "۵", "۹"), 1, "۲³ یعنی ۲ × ۲ × ۲ = ۸، نه ۲ × ۳."),
                ZeroQuickCheck("مقدار √۳۶ برابر با چند است؟", listOf("۱۸", "۹", "۶", "۴"), 2, "زیرا ۶ × ۶ = ۳۶.")
            )
        ),
        ZeroPlanStep(
            id = "p1_w4_fonoon", week = 4, dayOrder = 2, pillar = ZeroPillar.FONOON,
            title = "بدیع لفظی: جناس، سجع و واج‌آرایی",
            goal = "موسیقی صداها و هم‌شکلی کلمه‌ها را با گوش پیدا کنی.",
            estimatedMinutes = 22, moduleId = "za_fon_03_badi_lafzi",
            actionItems = listOf("یک جفت جناس تام (شیر/شیر) و یک جفت جناس ناقص (سرد/درد) بنویس.", "دو جملهٔ مسجع کوتاه را بلند بخوان.", "دو تمرین پایین را بزن."),
            starterDrills = listOf(
                ZeroQuickCheck("جفت «سَرد» و «دَرد» چه نوع جناسی است؟", listOf("جناس تام", "جناس ناقص", "تضاد", "تلمیح"), 1, "فقط حرف اولشان با هم تفاوت دارد."),
                ZeroQuickCheck("قافیهٔ پایانی در جمله‌های نثر را چه می‌نامند؟", listOf("سجع", "تلمیح", "ایهام", "استعاره"), 0, "هم‌آوایی واژه‌های پایانی قرینه‌ها در نثر، سجع است.")
            )
        ),
        ZeroPlanStep(
            id = "p1_w4_arooz", week = 4, dayOrder = 3, pillar = ZeroPillar.AROOZ,
            title = "۴ وزن همسان پرکاربرد (شاهنامه، مثنوی، حافظ)",
            goal = "۴ بیت الگو را در ذهنت نگه داری تا وزن شعرهای معروف را از آهنگشان بشناسی.",
            estimatedMinutes = 28, moduleId = "za_arz_04_weights_part1",
            actionItems = listOf("مصرع «توانا بود هر که دانا بود» را ۳ بار با ریتم بخوان.", "مصرع «بشنو از نی چون حکایت می‌کند» را از نظر تعداد هجا با آن مقایسه کن.", "دو تمرین پایین را بزن."),
            starterDrills = listOf(
                ZeroQuickCheck("وزن شاهنامه («توانا بود هر که دانا بود») چند هجاست؟", listOf("۱۱ هجا", "۱۶ هجا", "۸ هجا", "۱۴ هجا"), 0, "فعولن فعولن فعولن فعل = ۳+۳+۳+۲ = ۱۱ هجا."),
                ZeroQuickCheck("رکنِ «— U — —» برابر کدام است؟", listOf("فعولن", "مفاعیلن", "فاعلاتن", "مستفعلن"), 2, "فا (—) عِ (U) لا (—) تُن (—).")
            )
        ),
        ZeroPlanStep(
            id = "p1_w4_arabic", week = 4, dayOrder = 4, pillar = ZeroPillar.ARABIC,
            title = "ضمیرهای جدا و چسبیده + اضافه و صفت",
            goal = "فرق «بَیْتُ الکَبیرِ» (اضافه) را با «البَیْتُ الکَبیرُ» (صفت) در یک ثانیه ببینی.",
            estimatedMinutes = 25, moduleId = "za_arb_04_pronouns_ezafe",
            actionItems = listOf("ضمیرهای ملکی (قلمی، قلمک، قلمه، قلمنا) را یک بار ترجمه کن.", "قانون «بی‌الـ بودن مضاف» را با یک مثال بنویس.", "دو تمرین پایین را بزن."),
            starterDrills = listOf(
                ZeroQuickCheck("ترجمهٔ «کِتابُنا» چیست؟", listOf("کتابِ من", "کتابِ تو", "کتابِ ما", "کتابِ او"), 2, "ضمیر متصل «نا» بعد از اسم معنی «ما / مان» می‌دهد."),
                ZeroQuickCheck("در کدام گزینه «موصوف و صفت» آمده است؟", listOf("بابُ البَیْتِ", "کِتابٌ جَدیدٌ", "قَلَمُ الطّالِبِ", "مَدرَسَتُنا"), 1, "هر دو اسم بی‌الـ و با تنوین ضمه مطابقت کامل دارند.")
            )
        ),
        ZeroPlanStep(
            id = "p1_w4_english", week = 4, dayOrder = 5, pillar = ZeroPillar.ENGLISH,
            title = "حال ساده (عادت) در برابر حال استمراری (الان)",
            goal = "بدانی کِی s سوم‌شخص بگذاری و کِی am/is/are + ing به کار ببری.",
            estimatedMinutes = 25, moduleId = "za_eng_03_present_tenses",
            actionItems = listOf("یک جملهٔ عادت (every day) و یک جملهٔ همین لحظه (now) بنویس.", "یادآوری: بعد از doesn't دیگر s به فعل نمی‌چسبد.", "دو تمرین پایین را بزن."),
            starterDrills = listOf(
                ZeroQuickCheck("جای خالی: «She ____ to school every day.»", listOf("go", "goes", "going", "is go"), 1, "فاعل سوم‌شخص مفرد (She) در حال ساده s/es می‌گیرد."),
                ZeroQuickCheck("جای خالی: «Look! Ali ____ football now.»", listOf("plays", "play", "is playing", "playing"), 2, "نشانهٔ Look! و now یعنی حال استمراری (is + V-ing).")
            )
        ),

        // ────────────────────── WEEK 5 ──────────────────────
        ZeroPlanStep(
            id = "p1_w5_math", week = 5, dayOrder = 1, pillar = ZeroPillar.MATH,
            title = "جبر ساده و حل معادله درجه یک (روش ترازو)",
            goal = "مجهول x را با جدا کردن عددها از کنارش به دست بیاوری.",
            estimatedMinutes = 28, moduleId = "za_math_04_algebra_equations",
            actionItems = listOf("معادلهٔ ۲x + ۳ = ۱۱ را مرحله‌به‌مرحله حل کن.", "در انتها جواب را جای x بگذار و تساوی دو طرف را امتحان کن.", "دو تمرین پایین را بزن."),
            starterDrills = listOf(
                ZeroQuickCheck("اگر x + ۵ = ۱۲ باشد، مقدار x چند است؟", listOf("۱۷", "۷", "۶", "۵"), 1, "عدد ۵ به سمت راست می‌رود و منفی می‌شود: ۱۲ − ۵ = ۷."),
                ZeroQuickCheck("حل معادلهٔ ۳x = ۱۵ چیست؟", listOf("x = ۵", "x = ۱۲", "x = ۴۵", "x = ۱۸"), 0, "دو طرف را بر ضریب x یعنی ۳ تقسیم می‌کنیم: ۱۵ ÷ ۳ = ۵.")
            )
        ),
        ZeroPlanStep(
            id = "p1_w5_fonoon", week = 5, dayOrder = 2, pillar = ZeroPillar.FONOON,
            title = "بدیع معنوی: مراعات نظیر، تضاد، تلمیح، اغراق و ایهام",
            goal = "آرایه‌های معنایی بیت را با ۴ سؤال کوتاه و منظم پیدا کنی.",
            estimatedMinutes = 25, moduleId = "za_fon_04_badi_manavi",
            actionItems = listOf("۳ گروه مراعات نظیر (آسمان، مدرسه، باغ) را یادداشت کن.", "تفاوت تضاد معمولی با پارادوکس (جمع دو ضد در یک ترکیب) را بنویس.", "دو تمرین پایین را بزن."),
            starterDrills = listOf(
                ZeroQuickCheck("اشاره به داستان یوسف یا عصای موسی در یک بیت چه آرایه‌ای است؟", listOf("تلمیح", "سجع", "جناس", "واج‌آرایی"), 0, "یادآوری کوتاه یک داستان قرآنی، تاریخی یا اساطیری، تلمیح نام دارد."),
                ZeroQuickCheck("در «گل، بلبل، باغ، بهار» کدام آرایه دیده می‌شود؟", listOf("اغراق", "مراعات نظیر (تناسب)", "تضاد", "پارادوکس"), 1, "کلمه‌ها همگی به یک حوزهٔ معنایی مشترک مربوط هستند.")
            )
        ),
        ZeroPlanStep(
            id = "p1_w5_arooz", week = 5, dayOrder = 3, pillar = ZeroPillar.AROOZ,
            title = "اوزان متناوب، دوری و نشانهٔ فوری رباعی",
            goal = "وزن‌های یک‌درمیان، مکث وسط مصرع و شروع همیشگی رباعی (— — U) را بشناسی.",
            estimatedMinutes = 28, moduleId = "za_arz_05_weights_part2",
            actionItems = listOf("۳ هجای اول یک رباعی معروف را تقطیع کن و — — U را ببین.", "یک مصرع دوری را با مکث میانهٔ آن بلند بخوان.", "دو تمرین پایین را بزن."),
            starterDrills = listOf(
                ZeroQuickCheck("همهٔ اوزان رباعی با کدام علامت آغاز می‌شوند؟", listOf("— — U (مفعولُ)", "U — —", "U — U —", "— U — —"), 0, "شروع با دو بلند و یک کوتاه (مفعولُ) نشانهٔ ثابت رباعی است."),
                ZeroQuickCheck("ویژگی اصلی «وزن دوری» چیست؟", listOf("بی‌قافیه بودن", "مکث طبیعی در وسط مصرع و هم‌وزنی دو نیمه", "داشتن فقط ۳ هجا", "نداشتن مصوت بلند"), 1, "مصرع دوری به دو نیمهٔ متقارن و هم‌وزن تقسیم می‌شود.")
            )
        ),
        ZeroPlanStep(
            id = "p1_w5_arabic", week = 5, dayOrder = 4, pillar = ZeroPillar.ARABIC,
            title = "جملهٔ فعلیه و اسمیه: فاعل، مفعول، مبتدا و خبر",
            goal = "نقش اصلی کلمه‌ها را از روی ضمه (ـُ) و فتحه (ـَ) بفهمی.",
            estimatedMinutes = 28, moduleId = "za_arb_06_roles_erab",
            actionItems = listOf("یک جملهٔ فعلیه (فعل + فاعل + مفعول) و یک جملهٔ اسمیه (مبتدا + خبر) بنویس.", "حرکت رفع (ـُ)، نصب (ـَ) و جر (ـِ) را کنار هر نقش یادداشت کن.", "دو تمرین پایین را بزن."),
            starterDrills = listOf(
                ZeroQuickCheck("در جملهٔ «أَکَلَ الوَلَدُ التُّفّاحَةَ»، کدام کلمه مفعول است؟", listOf("أَکَلَ", "الوَلَدُ", "التُّفّاحَةَ", "هیچ‌کدام"), 2, "التّفّاحةَ دارای حرکت نصب (ـَ) است و کار خوردن روی آن انجام شده."),
                ZeroQuickCheck("جمله‌ای که با اسم آغاز می‌شود چه نام دارد؟", listOf("جملهٔ فعلیه", "جملهٔ اسمیه", "فعل امر", "مضاف‌الیه"), 1, "جملهٔ اسمیه از مبتدا و خبر ساخته می‌شود.")
            )
        ),
        ZeroPlanStep(
            id = "p1_w5_english", week = 5, dayOrder = 5, pillar = ZeroPillar.ENGLISH,
            title = "گذشتهٔ ساده (ed و بی‌قاعده) و آینده (will / going to)",
            goal = "اتفاق دیروز و برنامهٔ فردا را با did و will بسازی.",
            estimatedMinutes = 26, moduleId = "za_eng_04_past_future",
            actionItems = listOf("۵ فعل بی‌قاعده (go→went, see→saw, eat→ate, buy→bought, come→came) را بنویس.", "قانون «did + فعل ساده» را با یک جملهٔ سؤالی تمرین کن.", "دو تمرین پایین را بزن."),
            starterDrills = listOf(
                ZeroQuickCheck("کدام جمله درست است؟", listOf("Did you went home?", "Did you go home?", "You did went?", "Do you went?"), 1, "پس از آمدن did، فعل اصلی حتماً به شکل ساده (go) می‌آید."),
                ZeroQuickCheck("کدام شکل آینده برای تصمیم لحظه‌ای به کار می‌رود؟", listOf("will + فعل ساده", "am + V-ing گذشته", "did + V", "was + going"), 0, "برای تصمیم آنی و قول لحظه‌ای از will استفاده می‌کنیم.")
            )
        ),

        // ────────────────────── WEEK 6 ──────────────────────
        ZeroPlanStep(
            id = "p1_w6_math", week = 6, dayOrder = 1, pillar = ZeroPillar.MATH,
            title = "مختصات، خط راست و مفهوم تابع",
            goal = "نقطهٔ (x, y) را بخوانی، مقدار f(عدد) را حساب کنی و شیب خط را تشخیص دهی.",
            estimatedMinutes = 28, moduleId = "za_math_05_functions_lines",
            actionItems = listOf("مقدار f(۲) را برای f(x) = ۳x + ۱ جایگذاری کن.", "در معادلهٔ y = ۲x − ۵ شیب و عرض از مبدأ را مشخص کن.", "دو تمرین پایین را بزن."),
            starterDrills = listOf(
                ZeroQuickCheck("اگر f(x) = ۲x + ۳ باشد، مقدار f(۴) چند است؟", listOf("۹", "۱۱", "۷", "۱۴"), 1, "جای x عدد ۴ می‌گذاریم: ۲(۴) + ۳ = ۱۱."),
                ZeroQuickCheck("شیب خط y = ۵x − ۲ کدام است؟", listOf("−۲", "۵", "۳", "−۵"), 1, "ضریب x در معادلهٔ y = ax + b برابر شیب خط است.")
            )
        ),
        ZeroPlanStep(
            id = "p1_w6_fonoon", week = 6, dayOrder = 2, pillar = ZeroPillar.FONOON,
            title = "آرایه‌های سطح ۲: حس‌آمیزی، حسن تعلیل، اسلوب معادله و لف و نشر",
            goal = "معنای ۵ اصطلاح پرکاربرد کنکور انسانی را با مثال‌های کوتاه درک کنی.",
            estimatedMinutes = 25, moduleId = "za_fon_08_advanced_arrays",
            actionItems = listOf("دو ترکیب حس‌آمیزی («خبر تلخ»، «نگاه گرم») را بنویس.", "تفاوت دلیل علمی و دلیل شاعرانه (حسن تعلیل) را یادداشت کن.", "دو تمرین پایین را بزن."),
            starterDrills = listOf(
                ZeroQuickCheck("عبارت «صدای شیرین» دارای چه آرایه‌ای است؟", listOf("حس‌آمیزی", "تلمیح", "مراعات نظیر", "سجع"), 0, "دو حس شنوایی (صدا) و چشایی (شیرین) ترکیب شده‌اند."),
                ZeroQuickCheck("آوردن دلیل خیالی و شاعرانه برای یک پدیدهٔ طبیعی چه نام دارد؟", listOf("تضاد", "حسن تعلیل", "واج‌آرایی", "جناس"), 1, "حسن تعلیل یعنی دلیل‌تراشی ادبی و زیبا.")
            )
        ),
        ZeroPlanStep(
            id = "p1_w6_arooz", week = 6, dayOrder = 3, pillar = ZeroPillar.AROOZ,
            title = "بانک ۱۰ وزن طلایی کنکور با کلید ۴ هجای اول",
            goal = "با ۴ هجای اول و شمارش کل هجاها سریع‌ترین مسیر تشخیص وزن را تمرین کنی.",
            estimatedMinutes = 28, moduleId = "za_arz_07_golden_meters_bank",
            actionItems = listOf("جدول ۴ گروه هجایی (۱۱، ۱۴، ۱۵ و ۱۶ هجا) را مرور کن.", "آغاز U — U — (مجتث) و — — U (مضارع/رباعی) را مقایسه کن.", "دو تمرین پایین را بزن."),
            starterDrills = listOf(
                ZeroQuickCheck("بیتی ۱۶ هجایی با الگوی (U — — —) × ۴ هم‌وزن کدام است؟", listOf("توانا بود هر که دانا بود", "الا یا ایها الساقی ادر كأساً و ناولها", "بشنو از نی چون حکایت می‌کند", "ای ساربان آهسته ران"), 1, "چهار بار تکرار مفاعیلن (U — — —) ۱۶ هجا می‌سازد."),
                ZeroQuickCheck("وزن «بشنو از نی چون حکایت می‌کند» چند هجا دارد؟", listOf("۱۱ هجا", "۱۶ هجا", "۱۳ هجا", "۱۰ هجا"), 0, "فاعلاتن (۴) + فاعلاتن (۴) + فاعلن (۳) = ۱۱ هجا.")
            )
        ),
        ZeroPlanStep(
            id = "p1_w6_arabic", week = 6, dayOrder = 4, pillar = ZeroPillar.ARABIC,
            title = "ثلاثی مجرد و ۸ باب مزید با رمز معنا و حرف اول",
            goal = "از ظاهر مصدر و ضمهٔ اول مضارع (یُـ) باب فعل را به سرعت بشناسی.",
            estimatedMinutes = 30, moduleId = "za_arb_05_mazid",
            actionItems = listOf("تفاوت معنای عَلِمَ (دانست)، عَلَّمَ (یاد داد) و تَعَلَّمَ (یاد گرفت) را بنویس.", "۳ باب با آغاز «یُـ» در مضارع (إفعال، تفعیل، مفاعلة) را یادداشت کن.", "دو تمرین پایین را بزن."),
            starterDrills = listOf(
                ZeroQuickCheck("فعل «اِنکَسَرَ» از کدام باب است؟", listOf("إفعال", "انفعال", "افتعال", "استفعال"), 1, "آغاز «اِنـ» نشانهٔ باب انفعال است (انجام شدن خودکار)."),
                ZeroQuickCheck("معنای پیشوند «اِستَـ» در فعل «اِستَغفَرَ» معمولاً چیست؟", listOf("تکرار دوطرفه", "طلب کردن و خواستن", "نفی ماضی", "مجهول"), 1, "باب استفعال غالباً معنای «طلب/درخواست» می‌دهد (آمرزش خواست).")
            )
        ),
        ZeroPlanStep(
            id = "p1_w6_english", week = 6, dayOrder = 5, pillar = ZeroPillar.ENGLISH,
            title = "ضمیر، صفت/قید، مقایسه و مثلث in / on / at",
            goal = "حرف اضافهٔ ساعت و روز و ماه و همچنین صفت تفضیلی و عالی را درست انتخاب کنی.",
            estimatedMinutes = 25, moduleId = "za_eng_05_pronouns_prep",
            actionItems = listOf("هرم at (ساعت) / on (روز) / in (ماه و سال) را روی برگه بکش.", "مقایسهٔ tall→taller و important→more important را تمرین کن.", "دو تمرین پایین را بزن."),
            starterDrills = listOf(
                ZeroQuickCheck("جای خالی: «The class starts ____ 8 o'clock.»", listOf("in", "on", "at", "of"), 2, "برای ساعت دقیق همیشه از حرف اضافهٔ at استفاده می‌کنیم."),
                ZeroQuickCheck("شکل درست «...تر از» برای واژهٔ «big» کدام است؟", listOf("more big than", "bigger than", "the biggest", "bigest than"), 1, "صفت کوتاه big با دو برابر شدن g و افزودن er تبدیل به bigger than می‌شود.")
            )
        ),

        // ────────────────────── WEEK 7 ──────────────────────
        ZeroPlanStep(
            id = "p1_w7_math", week = 7, dayOrder = 1, pillar = ZeroPillar.MATH,
            title = "مجموعه‌ها، میانگین و میانه و احتمال ساده",
            goal = "اجتماع و اشتراک، مرتب‌سازی برای میانه و نسبت حالت مطلوب به کل را حل کنی.",
            estimatedMinutes = 25, moduleId = "za_math_06_sets_stats_prob",
            actionItems = listOf("فرق ∪ (همهٔ عضوها) و ∩ (عضوهای مشترک) را بنویس.", "احتمال آمدن عدد زوج در یک تاس را محاسبه کن.", "دو تمرین پایین را بزن."),
            starterDrills = listOf(
                ZeroQuickCheck("میانهٔ داده‌های (۸، ۲، ۵) چیست؟", listOf("۲", "۵", "۸", "۱۵"), 1, "پس از مرتب کردن (۲، ۵، ۸)، عدد وسط برابر ۵ است."),
                ZeroQuickCheck("احتمال آمدن عدد ۶ در پرتاب یک تاس سالم چقدر است؟", listOf("۱/۲", "۱/۳", "۱/۶", "۱/۴"), 2, "تاس ۶ حالت دارد و فقط ۱ حالت آن عدد ۶ است.")
            )
        ),
        ZeroPlanStep(
            id = "p1_w7_fonoon", week = 7, dayOrder = 2, pillar = ZeroPillar.FONOON,
            title = "۴ سبک اصلی شعر و نثر فارسی",
            goal = "با ۳ نشانهٔ ساده، خراسانی، عراقی، هندی و معاصر (نیمایی و سپید) را تفکیک کنی.",
            estimatedMinutes = 25, moduleId = "za_fon_05_sabk_shenasi",
            actionItems = listOf("یک ویژگی کلیدی برای هر سبک (خراسانی، عراقی، هندی، مشروطه) بنویس.", "فرق شعر نیمایی (وزن‌دار) و سپید (بی‌وزن) را یادداشت کن.", "دو تمرین پایین را بزن."),
            starterDrills = listOf(
                ZeroQuickCheck("سعدی، حافظ و مولوی متعلق به کدام سبک ادبی هستند؟", listOf("خراسانی", "عراقی", "هندی", "مشروطه"), 1, "قرن‌های ۶ تا ۹ و اوج غزل عاشقانه و عارفانه متعلق به سبک عراقی است."),
                ZeroQuickCheck("مهم‌ترین تفاوت شعر نیمایی با شعر سپید چیست؟", listOf("نیمایی وزن عروضی دارد اما سپید ندارد", "سپید فقط ۲ بیتی است", "هر دو یکی هستند", "نیمایی بدون قافیه است"), 0, "نیما طول مصرع‌ها را آزاد کرد اما وزن عروضی را حفظ نمود.")
            )
        ),
        ZeroPlanStep(
            id = "p1_w7_arooz", week = 7, dayOrder = 3, pillar = ZeroPillar.AROOZ,
            title = "قافیه و ردیف از صفر مطلق (دو قاعدهٔ اصلی)",
            goal = "ردیف را جدا کنی و قافیهٔ قاعده ۱ (مصوت بلند) را از قاعده ۲ (مصوت + صامت) بشناسی.",
            estimatedMinutes = 25, moduleId = "za_arz_06_qafiye_radif",
            actionItems = listOf("۵ جفت هم‌قافیهٔ ساده مثل دانا/زیبا و باران/یاران بنویس.", "شرط هم‌معنی بودن ردیف را یادداشت کن.", "دو تمرین پایین را بزن."),
            starterDrills = listOf(
                ZeroQuickCheck("کدام جفت واژه قافیهٔ قاعده ۱ (مصوت بلند پایانی) دارد؟", listOf("سَر / دَر", "دانا / زیبا", "باد / شاد", "دَرد / سَرد"), 1, "در «دانا / زیبا» تنها مصوت بلند «آ» در انتها مشترک است."),
                ZeroQuickCheck("کلمه‌ای که عیناً با همان شکل و معنی آخر هر دو مصرع تکرار شود چیست؟", listOf("ردیف", "استعاره", "تلمیح", "تقطیع"), 0, "تکرار واژه با شکل و معنای یکسان در پایان مصرع‌ها، ردیف است.")
            )
        ),
        ZeroPlanStep(
            id = "p1_w7_arabic", week = 7, dayOrder = 4, pillar = ZeroPillar.ARABIC,
            title = "فعل مجهول و نواسخ (کانَ، لَیْسَ، إِنَّ)",
            goal = "فعل مجهول («...ه شد») و اعراب برعکس کانَ و إِنَّ را فوراً تشخیص دهی.",
            estimatedMinutes = 28, moduleId = "za_arb_07_passive_nawasikh",
            actionItems = listOf("الگوی فُعِلَ (ماضی مجهول) و یُفعَلُ (مضارع مجهول) را بنویس.", "تفاوت حرکت اسم و خبر در کانَ (ـُ ، ـَ) و إِنَّ (ـَ ، ـُ) را مرور کن.", "دو تمرین پایین را بزن."),
            starterDrills = listOf(
                ZeroQuickCheck("معنای فعل «کُتِبَ» (بر وزن فُعِلَ) چیست؟", listOf("نوشت", "نوشته شد", "می‌نویسد", "بنویس"), 1, "وزن فُعِلَ ماضی مجهول است و به صورت «...ه شد» ترجمه می‌شود."),
                ZeroQuickCheck("کدام جمله بعد از «إِنَّ» درست است؟", listOf("إِنَّ العِلْمُ نورٌ", "إِنَّ العِلْمَ نورٌ", "إِنَّ العِلْمَ نوراً", "إِنَّ العِلْمِ نورٌ"), 1, "«إِنَّ» اسم اولش را منصوب (ـَ) و خبرش را مرفوع (ـُ/ـٌ) می‌کند.")
            )
        ),
        ZeroPlanStep(
            id = "p1_w7_english", week = 7, dayOrder = 5, pillar = ZeroPillar.ENGLISH,
            title = "مجهول ساده، شرطی نوع اول و درک متن",
            goal = "ساختار be + V3 و شرطی If را بشناسی و متن کوتاه را با کلیدواژه بخوانی.",
            estimatedMinutes = 26, moduleId = "za_eng_06_passive_cond_reading",
            actionItems = listOf("فرمول حال و گذشتهٔ مجهول (is/was + V3) را بنویس.", "الگوی شرطی اول (If + حال ساده، will + ساده) را یادداشت کن.", "دو تمرین پایین را بزن."),
            starterDrills = listOf(
                ZeroQuickCheck("جای خالی: «If you study, you ____ succeed.»", listOf("succeeded", "will", "are", "was"), 1, "در شرطی نوع اول بخش نتیجه با will + فعل ساده می‌آید."),
                ZeroQuickCheck("کلمهٔ ربط مناسب برای بیان دلیل («چون») کدام است؟", listOf("so", "because", "although", "but"), 1, "because برای علت/دلیل و so برای نتیجه به کار می‌رود.")
            )
        ),

        // ────────────────────── WEEK 8 ──────────────────────
        ZeroPlanStep(
            id = "p1_w8_math", week = 8, dayOrder = 1, pillar = ZeroPillar.MATH,
            title = "اتحادهای معروف، معادله درجه ۲ و دنباله‌ها",
            goal = "با ۳ اتحاد آماده و فرمول دنباله حسابی وارد مباحث اصلی دبیرستان شوی.",
            estimatedMinutes = 30, moduleId = "za_math_08_quadratics_sequences",
            actionItems = listOf("اتحاد مربع مجموع و مزدوج را یک بار بنویس.", "جملهٔ پنجم دنبالهٔ ۳، ۶، ۹، ۱۲ را پیدا کن.", "دو تمرین پایین را بزن."),
            starterDrills = listOf(
                ZeroQuickCheck("مقدار ۴² − ۲² با اتحاد مزدوج کدام است؟", listOf("۱۲", "۸", "۲۰", "۴"), 0, "(۴ − ۲)(۴ + ۲) = ۲ × ۶ = ۱۲."),
                ZeroQuickCheck("در دنبالهٔ حسابی ۲، ۵، ۸، ۱۱، … جملهٔ پنجم چیست؟", listOf("۱۲", "۱۳", "۱۴", "۱۵"), 2, "هر مرحله ۳ تا اضافه می‌شود: ۱۱ + ۳ = ۱۴.")
            )
        ),
        ZeroPlanStep(
            id = "p1_w8_fonoon", week = 8, dayOrder = 2, pillar = ZeroPillar.FONOON,
            title = "نقشهٔ نویسندگان، شاعران و کتاب‌های مهم",
            goal = "هر شاعر مهم قرن ۴ تا ۸ را به کتاب کلیدی او وصل کنی.",
            estimatedMinutes = 25, moduleId = "za_fon_06_literary_history",
            actionItems = listOf("۴ جفت (فردوسی–شاهنامه، نظامی–خمسه، عطار–منطق‌الطیر، مولانا–مثنوی) را بنویس.", "قرن ۵ (بیهقی و ناصرخسرو) را در خط زمان قرار بده.", "دو تمرین پایین را بزن."),
            starterDrills = listOf(
                ZeroQuickCheck("کتاب «تاریخ بیهقی» متعلق به کدام قرن است؟", listOf("قرن ۵", "قرن ۸", "قرن ۱۱", "قرن ۱۳"), 0, "ابوالفضل بیهقی تاریخ‌نگار برجستهٔ قرن پنجم است."),
                ZeroQuickCheck("«خمسه» (پنج گنج) اثر کدام شاعر است؟", listOf("فردوسی", "نظامی گنجوی", "سعدی", "حافظ"), 1, "خسرو و شیرین و لیلی و مجنون از منظومه‌های خمسهٔ نظامی هستند.")
            )
        ),
        ZeroPlanStep(
            id = "p1_w8_arooz", week = 8, dayOrder = 3, pillar = ZeroPillar.AROOZ,
            title = "تبصره‌های قافیه: «های بیان حرکت» و الحاقی‌ها",
            goal = "دام خانه/نامه را بشناسی و شناسه‌های تکراری پایان شعر را درست تحلیل کنی.",
            estimatedMinutes = 25, moduleId = "za_arz_08_qafiye_traps",
            actionItems = listOf("تفاوت خانه/شانه (درست) و خانه/نامه (نادرست) را یادداشت کن.", "قاعدهٔ جدا کردن ردیف قبل از بررسی قافیه را مرور کن.", "دو تمرین پایین را بزن."),
            starterDrills = listOf(
                ZeroQuickCheck("کدام جفت از نظر قافیه درست است؟", listOf("خانه / نامه", "خانه / شانه", "خوب / دود", "بار / سال"), 1, "در هر دو «خانه / شانه» صامت ماقبل «ه» یعنی «ن» مشترک است."),
                ZeroQuickCheck("اگر واژهٔ «بسته» و «خسته» پیش از «است» بیایند، ردیف چیست؟", listOf("است", "بسته", "خسته", "ردیف ندارد"), 0, "واژهٔ تکراری هم‌معنی «است» ردیف است.")
            )
        ),
        ZeroPlanStep(
            id = "p1_w8_arabic", week = 8, dayOrder = 4, pillar = ZeroPillar.ARABIC,
            title = "استثناء (إِلّا)، شرط، عدد و درک مطلب",
            goal = "با کلیدهای پرسشی و عدد ۱۱ تا ۹۹، آخرین ستون پایهٔ عربی را تکمیل کنی.",
            estimatedMinutes = 30, moduleId = "za_arb_08_exceptions_numbers",
            actionItems = listOf("تفاوت جملهٔ مثبت + إِلّا (مگر) و منفی + إِلّا (فقط) را بنویس.", "قانون معدود مفردِ منصوب برای اعداد ۱۱ تا ۹۹ را تمرین کن.", "دو تمرین پایین را بزن."),
            starterDrills = listOf(
                ZeroQuickCheck("معدود پس از عدد ۲۰ (عِشرونَ) چگونه می‌آید؟", listOf("جمع مجرور", "مفرد منصوب (ـاً)", "مفرد مجرور", "مثنی"), 1, "معدود همهٔ اعداد ۱۱ تا ۹۹ همیشه مفرد و منصوب است (عِشرونَ کِتاباً)."),
                ZeroQuickCheck("در سؤال درک مطلب، برای یافتن مکان به دنبال پاسخ چه کلمه‌ای می‌گردیم؟", listOf("کَمْ", "أَیْنَ", "لِماذا", "مَنْ"), 1, "أَیْنَ به معنی «کجا» است و نشانهٔ مکان (بعد از فی، إلی و عَلَی) را می‌خواهد.")
            )
        ),
        ZeroPlanStep(
            id = "p1_w8_english", week = 8, dayOrder = 5, pillar = ZeroPillar.ENGLISH,
            title = "افعال ناقص (can/should/must)، حال کامل و موصولی",
            goal = "آخرین ساختارهای کلیدی گرامر نهایی و کنکور را با مثال‌های ساده ببندی.",
            estimatedMinutes = 28, moduleId = "za_eng_08_modals_perfect_relative",
            actionItems = listOf("یادآوری: بعد از can/must/should فعل همیشه ساده است.", "تفاوت since (نقطه شروع) و for (مدت زمان) و who/which را بنویس.", "دو تمرین پایین را بزن."),
            starterDrills = listOf(
                ZeroQuickCheck("کدام گزینه درست است؟ «The man ____ helped me is kind.»", listOf("which", "who", "whom", "where"), 1, "برای انسان در نقش فاعل از ضمیر موصولی who استفاده می‌کنیم."),
                ZeroQuickCheck("جای خالی: «I have lived here ____ 2020.»", listOf("for", "since", "ago", "at"), 1, "۲۰۲۰ نقطهٔ شروع زمان است، پس since به کار می‌رود.")
            )
        )
    )

    fun stepsForWeek(week: Int): List<ZeroPlanStep> = allSteps.filter { it.week == week }.sortedBy { it.dayOrder }
    fun stepsForPillar(pillar: ZeroPillar): List<ZeroPlanStep> = allSteps.filter { it.pillar == pillar }.sortedBy { it.week }
    fun stepById(id: String): ZeroPlanStep? = allSteps.firstOrNull { it.id == id }
}
