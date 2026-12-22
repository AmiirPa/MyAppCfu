package com.example.data.zeroacademy

import androidx.compose.ui.graphics.Color
import com.example.data.curriculum.SubjectCatalog
import com.example.ui.theme.SubjectArabicColor
import com.example.ui.theme.SubjectAroozColor
import com.example.ui.theme.SubjectEnglishColor
import com.example.ui.theme.SubjectFarhangianColor
import com.example.ui.theme.SubjectFonoonColor
import com.example.ui.theme.SubjectMathColor
import com.example.ui.theme.SubjectPhilosophyColor

/**
 * دسته‌بندی مسیرهای آموزش پایه‌ای از صفر منفی صفر (−۰)
 * تا کاربر حتی بدون هیچ پیش‌نیاز قبلی بتواند هر درس را مرحله‌به‌مرحله یاد بگیرد.
 */
enum class ZeroTrackGroup(val label: String, val shortLabel: String) {
    CORE_FIVE("۵ درس اصلی و چالشی", "۵ درس اصلی"),
    HUMANITIES("تخصصی‌های انسانی", "تخصصی انسانی"),
    GENERAL_AND_FINAL("عمومی، نهایی و فرهنگیان", "عمومی و فرهنگیان")
}

/**
 * ۱۶ مسیر آموزش پایه‌ای از صفر منفی صفر (−۰):
 * پوشش کامل همهٔ دروس کنکور انسانی، امتحانات نهایی و دفترچه اختصاصی فرهنگیان.
 */
enum class ZeroTrack(
    val id: String,
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val zeroPromise: String,
    val mappedSubjectId: String,
    val group: ZeroTrackGroup
) {
    MATH(
        id = "math",
        title = "ریاضی از منفی صفر",
        shortTitle = "ریاضی",
        subtitle = "از جمع و ضرب و جدول ضرب تا کسر، جبر، معادله، تابع، آمار و اتحادها",
        zeroPromise = "بدون ترس از عدد و علامت؛ انگار اولین بار در زندگی داری عدد را می‌بینی!",
        mappedSubjectId = "math",
        group = ZeroTrackGroup.CORE_FIVE
    ),
    FONOON(
        id = "fonoon",
        title = "علوم و فنون از منفی صفر",
        shortTitle = "علوم و فنون",
        subtitle = "از ساختار کلمه و قالب‌های شعر تا تشبیه، آرایه‌ها، سبک‌ها و تاریخ ادبیات",
        zeroPromise = "هر آرایه و سبک را اول از حرف زدن توی خانه و کوچه یاد می‌گیری، بعد از شعر.",
        mappedSubjectId = "fonoon",
        group = ZeroTrackGroup.CORE_FIVE
    ),
    AROOZ(
        id = "arooz",
        title = "عروض و قافیه از منفی صفر",
        shortTitle = "عروض و قافیه",
        subtitle = "از باز کردن دهان و دست‌زدن تا هجا، تقطیع، اختیارات، اوزان و تبصره‌های قافیه",
        zeroPromise = "اول گوش و ضرب‌گرفتن، بعد خط و دایره؛ هیچ حفظیات خشکی در کار نیست!",
        mappedSubjectId = "fonoon",
        group = ZeroTrackGroup.CORE_FIVE
    ),
    ARABIC(
        id = "arabic",
        title = "عربی از منفی صفر",
        shortTitle = "عربی",
        subtitle = "از اسم و فعل با سرنخ چشمی تا ۱۴ صیغه، ترجمه، نواسخ، ابواب، شرط و عدد",
        zeroPromise = "حتی اگر معنی نصف کلمه‌ها را بلد نباشی، با سرنخ‌های چشمی درست می‌زنی!",
        mappedSubjectId = "arabic",
        group = ZeroTrackGroup.CORE_FIVE
    ),
    ENGLISH(
        id = "english",
        title = "زبان انگلیسی از منفی صفر",
        shortTitle = "زبان انگلیسی",
        subtitle = "از الفبا، تلفظ و عدد/ساعت تا همهٔ زمان‌ها، افعال ناقص، مجهول و درک متن",
        zeroPromise = "مثل چیدن لگو از اولین حرف و اولین جمله با مقایسهٔ مستقیم با فارسی.",
        mappedSubjectId = "english",
        group = ZeroTrackGroup.CORE_FIVE
    ),
    PHILOSOPHY(
        id = "philosophy",
        title = "فلسفه و منطق از منفی صفر",
        shortTitle = "فلسفه و منطق",
        subtitle = "منطق دهم (مفهوم، نسبت‌ها، قضایا، قیاس، مغالطه) + فلسفه ۱۱ و ۱۲ (هستی و شناخت)",
        zeroPromise = "فلسفه حرفِ سخت نیست؛ همه‌اش سؤال‌های سادهٔ بچگی دربارهٔ «چرا» و «واقعیت» است!",
        mappedSubjectId = "philosophy",
        group = ZeroTrackGroup.HUMANITIES
    ),
    SOCIOLOGY(
        id = "sociology",
        title = "جامعه‌شناسی از منفی صفر",
        shortTitle = "جامعه‌شناسی",
        subtitle = "از کنش و پیامد تا فرهنگ، هویت، تغییرات جهان اجتماعی، مدرنیته و بیداری اسلامی",
        zeroPromise = "هر اصطلاح کتاب را با اتفاقات واقعی خانه، مدرسه، اینستاگرام و خیابان می‌فهمی.",
        mappedSubjectId = "sociology",
        group = ZeroTrackGroup.HUMANITIES
    ),
    HISTORY(
        id = "history",
        title = "تاریخ از منفی صفر",
        shortTitle = "تاریخ",
        subtitle = "از خط زمان و ایران باستان تا اسلام، صفویه، قاجار، مشروطه، پهلوی و انقلاب",
        zeroPromise = "تاریخ یعنی داستانِ پشت سر هم؛ وقتی قصه‌اش را بشنوی دیگر سال‌ها قاطی نمی‌شوند.",
        mappedSubjectId = "history",
        group = ZeroTrackGroup.HUMANITIES
    ),
    GEOGRAPHY(
        id = "geography",
        title = "جغرافیا از منفی صفر",
        shortTitle = "جغرافیا",
        subtitle = "از نقشه و مقیاس و ساعت تا اقلیم، کوه و رود، جمعیت، انرژی و موقعیت ایران",
        zeroPromise = "همهٔ مسائل مقیاس و ساعت و نقشه‌ها با دو خط ساده مثل جدول ضرب حل می‌شوند!",
        mappedSubjectId = "geography",
        group = ZeroTrackGroup.HUMANITIES
    ),
    PSYCHOLOGY(
        id = "psychology",
        title = "روان‌شناسی از منفی صفر",
        shortTitle = "روان‌شناسی",
        subtitle = "رشد، احساس و ادراک، حافظه، یادگیری، هوش، انگیزش، هیجان و سلامت روان",
        zeroPromise = "شیرین‌ترین درس دنیا دربارهٔ مغز و رفتار خودت با مثال‌های واقعی زندگی!",
        mappedSubjectId = "psychology",
        group = ZeroTrackGroup.HUMANITIES
    ),
    ECONOMICS(
        id = "economics",
        title = "اقتصاد از منفی صفر",
        shortTitle = "اقتصاد",
        subtitle = "نیاز و انتخاب، عرضه و تقاضا، پول و تورم، مالیات، دهک‌ها و حل عددی اقتصاد",
        zeroPromise = "اقتصاد یعنی پول توجیبی، قیمت ساندویچ، اجاره‌خانه و تخفیف — بدون فرمول‌ترس!",
        mappedSubjectId = "economics",
        group = ZeroTrackGroup.HUMANITIES
    ),
    FARSI(
        id = "farsi",
        title = "فارسی و نگارش از منفی صفر",
        shortTitle = "فارسی",
        subtitle = "دستور و نقش‌های جمله، ساختمان واژه، املا و هم‌آواها، قرابت معنایی و انشا",
        zeroPromise = "دستور زبان فارسی را طوری می‌بینی که حتی بدون حفظ اصطلاح جای هر کلمه را بفهمی.",
        mappedSubjectId = "farsi",
        group = ZeroTrackGroup.GENERAL_AND_FINAL
    ),
    DINI(
        id = "dini",
        title = "دین و زندگی از منفی صفر",
        shortTitle = "دینی",
        subtitle = "هدف زندگی، اصول دین (توحید تا معاد)، سبک زندگی و اتصال آیات به مفهوم",
        zeroPromise = "هر درس را با یک تصویر ساده و هر آیه را با یک کلیدواژهٔ فارسیِ ماندگار قفل کن!",
        mappedSubjectId = "dini",
        group = ZeroTrackGroup.GENERAL_AND_FINAL
    ),
    FARHANGIAN(
        id = "farhangian",
        title = "منابع فرهنگیان از منفی صفر",
        shortTitle = "فرهنگیان",
        subtitle = "مهارت‌های معلمی (قرائتی)، هوش و استعداد معلمی، سند تحول و سناریوهای مصاحبه",
        zeroPromise = "از الفبای معلمی و حل پازل‌های هوش تا طرز درست جواب دادن در کانون ارزیابی!",
        mappedSubjectId = "farhangian",
        group = ZeroTrackGroup.GENERAL_AND_FINAL
    ),
    SOCIAL_IDENTITY(
        id = "social_identity",
        title = "هویت اجتماعی ۱۲ از منفی صفر",
        shortTitle = "هویت اجتماعی",
        subtitle = "کنش، هویت فردی و جمعی، تحولات هویتی، هویت ایرانی-اسلامی و جهانی‌شدن",
        zeroPromise = "کل کتاب امتحان نهایی دوازدهم در ۴ گام خیلی کوتاه، تصویری و نمره‌آور.",
        mappedSubjectId = "social_identity",
        group = ZeroTrackGroup.GENERAL_AND_FINAL
    ),
    HEALTH(
        id = "general_humanities",
        title = "سلامت و بهداشت ۱۲ از منفی صفر",
        shortTitle = "سلامت و بهداشت",
        subtitle = "ابعاد سلامت، تغذیه و فرمول BMI، بیماری‌ها، بهداشت روان و کمک‌های اولیه",
        zeroPromise = "ساده‌ترین ۲۰ امتحان نهایی دوازدهم با مثال‌های بدن و تغذیه روزمره.",
        mappedSubjectId = "general_humanities",
        group = ZeroTrackGroup.GENERAL_AND_FINAL
    );

    val accentColor: Color
        get() = when (this) {
            MATH -> SubjectMathColor
            FONOON -> SubjectFonoonColor
            AROOZ -> SubjectAroozColor
            ARABIC -> SubjectArabicColor
            ENGLISH -> SubjectEnglishColor
            PHILOSOPHY -> SubjectPhilosophyColor
            FARHANGIAN -> SubjectFarhangianColor
            else -> SubjectCatalog.getSubjectById(mappedSubjectId).color
        }

    companion object {
        fun fromId(id: String?): ZeroTrack =
            entries.firstOrNull { it.id.equals(id?.trim(), ignoreCase = true) } ?: MATH
    }
}

data class ZeroConceptStep(
    val number: Int,
    val title: String,
    val explanation: String,
    val visualPattern: String = ""
)

data class ZeroWorkedExample(
    val id: String,
    val levelTag: String,
    val prompt: String,
    val steps: List<String>,
    val takeaway: String
)

data class ZeroQuickCheck(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class ZeroAcademyModule(
    val id: String,
    val track: ZeroTrack,
    val order: Int,
    val badge: String,
    val title: String,
    val oneLinePromise: String,
    val everydayAnalogy: String,
    val goldenRule: String,
    val conceptSteps: List<ZeroConceptStep>,
    val examples: List<ZeroWorkedExample>,
    val commonMistake: String,
    val checks: List<ZeroQuickCheck>,
    val relatedSubjectId: String = track.mappedSubjectId,
    /** توضیح فوق‌سادهٔ منفی صفر (−۰) که قبل از هر چیز دیگر خوانده می‌شود. */
    val minusZeroStart: String = "",
    /** تقلب‌نامهٔ سریع «اگه اینو دیدی ⟶ این کارو بکن» برای مرور فوری. */
    val cheatSheet: List<Pair<String, String>> = emptyList(),
    /** زمان تقریبی مطالعه به دقیقه. */
    val estimatedMinutes: Int = 8
)

object ZeroAcademyCatalog {
    val tracks: List<ZeroTrack> = ZeroTrack.entries

    val modules: List<ZeroAcademyModule> by lazy {
        ZeroAcademyMathData.modules +
            ZeroAcademyMathExtraData.modules +
            ZeroAcademyFonoonData.modules +
            ZeroAcademyFonoonExtraData.modules +
            ZeroAcademyAroozData.modules +
            ZeroAcademyAroozExtraData.modules +
            ZeroAcademyArabicData.modules +
            ZeroAcademyArabicExtraData.modules +
            ZeroAcademyEnglishData.modules +
            ZeroAcademyEnglishExtraData.modules +
            ZeroAcademyPhilosophyData.modules +
            ZeroAcademySociologyData.modules +
            ZeroAcademyHistoryData.modules +
            ZeroAcademyGeographyData.modules +
            ZeroAcademyPsychologyData.modules +
            ZeroAcademyEconomicsData.modules +
            ZeroAcademyFarsiData.modules +
            ZeroAcademyDiniData.modules +
            ZeroAcademyFarhangianData.modules +
            ZeroAcademyFinalExamsData.modules +
            ZeroAcademyMinusZeroCoreExtraData.modules +
            ZeroAcademyHumanitiesExtraData.modules +
            ZeroAcademyGeneralExtraData.modules
    }

    private val byId: Map<String, ZeroAcademyModule> by lazy {
        modules.associateBy { it.id }
    }

    private val byTrack: Map<ZeroTrack, List<ZeroAcademyModule>> by lazy {
        ZeroTrack.entries.associateWith { t ->
            modules.filter { it.track == t }.sortedBy { it.order }
        }
    }

    val totalExamplesCount: Int by lazy { modules.sumOf { it.examples.size } }

    val totalChecksCount: Int by lazy { modules.sumOf { it.checks.size } }

    fun tracksIn(group: ZeroTrackGroup): List<ZeroTrack> =
        tracks.filter { it.group == group }

    fun modulesFor(track: ZeroTrack): List<ZeroAcademyModule> = byTrack[track].orEmpty()

    fun moduleById(id: String?): ZeroAcademyModule? = id?.let { byId[it] }

    fun nextModuleAfter(moduleId: String): ZeroAcademyModule? {
        val current = byId[moduleId] ?: return null
        val list = modulesFor(current.track)
        val idx = list.indexOfFirst { it.id == moduleId }
        return if (idx >= 0 && idx + 1 < list.size) list[idx + 1] else null
    }
}
