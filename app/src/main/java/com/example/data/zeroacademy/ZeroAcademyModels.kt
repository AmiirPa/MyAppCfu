package com.example.data.zeroacademy

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.SubjectArabicColor
import com.example.ui.theme.SubjectAroozColor
import com.example.ui.theme.SubjectEnglishColor
import com.example.ui.theme.SubjectFonoonColor
import com.example.ui.theme.SubjectMathColor

/**
 * پنج مسیر آموزش پایه‌ای از صفرِ مطلق با توضیح خودمانی و مثال‌های فراوان:
 * ریاضی، علوم و فنون ادبی، عروض و قافیه، عربی و زبان انگلیسی.
 */
enum class ZeroTrack(
    val id: String,
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val zeroPromise: String,
    val accentColor: Color,
    val mappedSubjectId: String
) {
    MATH(
        id = "math",
        title = "ریاضی از صفرِ مطلق",
        shortTitle = "ریاضی",
        subtitle = "از محور اعداد و کسر تا جبر، معادله، تابع و آمار",
        zeroPromise = "بدون نیاز به حفظ فرمول؛ هر مفهوم با پول، ترازو، دما و مثال واقعی",
        accentColor = SubjectMathColor,
        mappedSubjectId = "math"
    ),
    FONOON(
        id = "fonoon",
        title = "علوم و فنون از صفرِ مطلق",
        shortTitle = "علوم و فنون",
        subtitle = "از تشبیه روزمره و آرایه‌ها تا سبک‌شناسی و تاریخ ادبیات",
        zeroPromise = "هر آرایه و سبک اول در حرف زدن عادی، بعد با نمونه‌های شعر و نثر",
        accentColor = SubjectFonoonColor,
        mappedSubjectId = "fonoon"
    ),
    AROOZ(
        id = "arooz",
        title = "عروض و قافیه از صفرِ مطلق",
        shortTitle = "عروض و قافیه",
        subtitle = "از دست‌زدن و هجا تا تقطیع، اختیارات، اوزان و قافیه",
        zeroPromise = "اول گوش و دست‌زدن، بعد نشانهٔ کوتاه و بلند؛ فرار از حفظ خشک نام بحرها",
        accentColor = SubjectAroozColor,
        mappedSubjectId = "fonoon"
    ),
    ARABIC(
        id = "arabic",
        title = "عربی از صفرِ مطلق",
        shortTitle = "عربی",
        subtitle = "از شناخت اسم و فعل تا ۱۴ صیغه، ضمیر، ترجمه، ابواب و نقش‌ها",
        zeroPromise = "تشخیص معنی و نقش جمله با سرنخ‌های چشمی، بدون سردرگمی",
        accentColor = SubjectArabicColor,
        mappedSubjectId = "arabic"
    ),
    ENGLISH(
        id = "english",
        title = "زبان انگلیسی از صفرِ مطلق",
        shortTitle = "زبان انگلیسی",
        subtitle = "از آوا و ترتیب S+V+O تا زمان‌ها، ضمایر، حروف اضافه و درک متن",
        zeroPromise = "ساختن جمله از آجر اول با مقایسه مستقیم با فارسی و مکالمه‌های روزمره",
        accentColor = SubjectEnglishColor,
        mappedSubjectId = "english"
    );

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
    val relatedSubjectId: String = track.mappedSubjectId
)

object ZeroAcademyCatalog {
    val tracks: List<ZeroTrack> = ZeroTrack.entries

    val modules: List<ZeroAcademyModule> by lazy {
        ZeroAcademyMathData.modules +
            ZeroAcademyFonoonData.modules +
            ZeroAcademyAroozData.modules +
            ZeroAcademyArabicData.modules +
            ZeroAcademyEnglishData.modules
    }

    private val byId: Map<String, ZeroAcademyModule> by lazy {
        modules.associateBy { it.id }
    }

    private val byTrack: Map<ZeroTrack, List<ZeroAcademyModule>> by lazy {
        ZeroTrack.entries.associateWith { t ->
            modules.filter { it.track == t }.sortedBy { it.order }
        }
    }

    fun modulesFor(track: ZeroTrack): List<ZeroAcademyModule> = byTrack[track].orEmpty()

    fun moduleById(id: String?): ZeroAcademyModule? = id?.let { byId[it] }

    fun nextModuleAfter(moduleId: String): ZeroAcademyModule? {
        val current = byId[moduleId] ?: return null
        val list = modulesFor(current.track)
        val idx = list.indexOfFirst { it.id == moduleId }
        return if (idx >= 0 && idx + 1 < list.size) list[idx + 1] else null
    }
}
