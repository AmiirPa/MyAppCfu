package com.example.ui.calm

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.SubjectCatalog
import com.example.ui.KonkoorViewModel

/*
 * تب «ابزارها» نسخهٔ ۶
 * -------------------
 * - «تمرین و آزمون» (تب سابق) اینجا آمده و صفحهٔ کاملش با Route.Practice باز می‌شود.
 * - ابزارهای درسی (کتاب‌ها، آزمایشگاه‌ها، واژگان، تاریخ، واژه‌نامه) زیر «دروس» رفته‌اند
 *   (Route.Resources برای همه و Route.SubjectTools برای هر درس) و از اینجا هم یک میان‌بر دارند.
 * - تنظیمات زیر «من» است. هیچ ابزاری حذف نشده است.
 */

private data class HubEntry(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val tint: Color,
    val route: Route,
    val tag: String
)

private val ToolBlue: Color @Composable get() = Tone.primary
private val ToolViolet: Color @Composable get() = Tone.secondary
private val ToolAmber: Color @Composable get() = Tone.tertiary
private val ToolGreen: Color @Composable get() = Tone.secondary
private val ToolTeal: Color @Composable get() = Tone.primary
private val ToolRose: Color @Composable get() = Tone.error
private val ToolSky: Color @Composable get() = Tone.tertiary

@Composable
fun ToolsHubScreen(viewModel: KonkoorViewModel, nav: CalmNavigator, asTab: Boolean) {
    val reviewQueue by viewModel.adaptiveReviewQueue.collectAsStateWithLifecycle()
    val practice = listOf(
        HubEntry("مرور هوشمند امروز", if (reviewQueue.isEmpty()) "به‌روز هستی" else "${faDigits(reviewQueue.size)} مورد آمادهٔ مرور", Icons.Filled.Autorenew, ToolTeal, Route.Review, "hub_review"),
        HubEntry("آزمون کوتاه", "۱۰ تست با پاسخ تشریحی", Icons.Filled.Quiz, ToolBlue, Route.PickSubject(forQuiz = true), "hub_quiz"),
        HubEntry("فلش‌کارت", "مرور سریع نکته‌ها و رمزها", Icons.Filled.Style, ToolViolet, Route.PickSubject(forQuiz = false), "hub_flash"),
        HubEntry("کنکور و امتحان نهایی", "آرشیو آزمون‌ها و جعبهٔ لایتنر", Icons.AutoMirrored.Filled.Assignment, ToolAmber, Route.Tool(ToolId.EXAM_ARCHIVE), "hub_exams"),
        HubEntry("سنجش سطح", "پیدا کردن نقطهٔ شروع", Icons.Filled.TaskAlt, ToolGreen, Route.Tool(ToolId.DIAGNOSTIC), "hub_diagnostic")
    )
    val planning = listOf(
        HubEntry("برنامه‌ریز هوشمند", "برنامهٔ امروز، هفتگی، تراز و نقشهٔ راه هوشمند", Icons.Filled.CalendarMonth, ToolBlue, Route.Tool(ToolId.PLANNER), "hub_planner"),
        HubEntry("کارهای روزانه و تقویم", "فهرست کارها و تقویم شمسی", Icons.Filled.Today, ToolTeal, Route.Tool(ToolId.DAILY_PLAN), "hub_daily"),
        HubEntry("نقشهٔ راه ۱۴۰۶", "مرحله‌به‌مرحله تا کنکور", Icons.Filled.Explore, ToolGreen, Route.Tool(ToolId.ROADMAP), "hub_roadmap"),
        HubEntry("مسیر ۱ تا ۱۰۰", "همهٔ قدم‌های یادگیری یکجا", Icons.Filled.Route, ToolViolet, Route.Tool(ToolId.PATH_100), "hub_path100")
    )
    val guides = listOf(
        HubEntry("قسمت‌های حفظی", "چیزهایی که قبل از هر درس باید حفظ باشی", Icons.Filled.Lightbulb, ToolAmber, Route.Memorize(null), "hub_memorize"),
        HubEntry("منابع و ابزارهای درسی", "کتاب‌ها، آزمایشگاه‌ها، واژگان و تاریخ", Icons.AutoMirrored.Filled.LibraryBooks, ToolSky, Route.Resources, "hub_resources"),
        HubEntry("مشاوره و روش مطالعه", "راهنمای مطالعه و مدیریت آزمون", Icons.Filled.Psychology, ToolRose, Route.Tool(ToolId.COUNSELING), "hub_counseling")
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("tools_hub_screen"),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item(key = "hub_header") {
            if (asTab) {
                ScreenTitle(title = "ابزارها", subtitle = "تمرین، برنامه‌ریزی و راهنمای مطالعه")
            } else {
                BackHeader("ابزارها", subtitle = "تمرین، برنامه‌ریزی و راهنما", onBack = { nav.pop() })
            }
        }
        item(key = "hub_practice_hero") {
            PracticeHeroCard(
                reviewCount = reviewQueue.size,
                onOpen = { nav.push(Route.Practice) },
                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp)
            )
        }
        hubSection("practice", "تمرین سریع", practice, nav)
        hubSection("planning", "برنامه‌ریزی و مسیر", planning, nav)
        hubSection("guides", "حفظ، منابع و راهنما", guides, nav)
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.hubSection(
    key: String,
    title: String,
    entries: List<HubEntry>,
    nav: CalmNavigator
) {
    item(key = "hub_h_$key") { SectionHeader(title) }
    item(key = "hub_g_$key") {
        GroupCard {
            entries.forEachIndexed { i, e ->
                GroupRow(
                    title = e.title,
                    subtitle = e.subtitle,
                    icon = e.icon,
                    tint = e.tint,
                    onClick = { nav.push(e.route) },
                    modifier = Modifier.testTag(e.tag)
                )
                if (i < entries.lastIndex) GroupDivider()
            }
        }
    }
}

/** کارت ورود به صفحهٔ کامل «تمرین و آزمون». */
@Composable
private fun PracticeHeroCard(reviewCount: Int, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    CalmCard(modifier = modifier.testTag("hub_practice_page"), onClick = onOpen, tonal = true, contentPadding = PaddingValues(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = RoundedCornerShape(14.dp), color = c.primary, modifier = Modifier.size(46.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.EditNote, contentDescription = null, tint = c.onPrimary, modifier = Modifier.size(24.dp))
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text("تمرین و آزمون", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = c.onSurface)
                Spacer(Modifier.height(2.dp))
                Text(
                    if (reviewCount > 0) "${faDigits(reviewCount)} مورد برای مرور امروز • تست و فلش‌کارت"
                    else "مرور هوشمند، تست، فلش‌کارت و آزمون‌های واقعی",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant,
                    maxLines = 2
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = c.primary, modifier = Modifier.size(22.dp))
        }
    }
}

/* ───────────── منابع و ابزارهای درسی (زیر «دروس») ───────────── */

@Composable
fun StudyResourcesScreen(nav: CalmNavigator) {
    val memo = listOf(
        HubEntry("قسمت‌های حفظی", "فهرست حفظی هر درس، پیش از مطالعه", Icons.Filled.Lightbulb, ToolAmber, Route.Memorize(null), "res_memorize"),
        HubEntry("جمع‌بندی نکات حفظی و رمزها", "رمزگردانی و کلمات کلیدی پرتکرار", Icons.Filled.School, ToolTeal, Route.Tool(ToolId.LABS, "0"), "res_mnemonic_lab"),
        HubEntry("واژه‌نامهٔ ساده", "اصطلاحات دشوار همهٔ دروس به زبان ساده", Icons.Filled.Spellcheck, ToolViolet, Route.Tool(ToolId.JARGON, "all"), "res_jargon")
    )
    val books = listOf(
        HubEntry("کتاب‌های درسی (PDF)", "منابع رسمی آموزش‌وپرورش", Icons.AutoMirrored.Filled.LibraryBooks, ToolGreen, Route.Tool(ToolId.LIBRARY), "res_library"),
        HubEntry("آرشیو همهٔ درس‌ها", "جستجوی کامل در همهٔ درس‌ها", Icons.AutoMirrored.Filled.MenuBook, ToolTeal, Route.Tool(ToolId.ALL_LESSONS), "res_all_lessons"),
        HubEntry("کتابخانهٔ تکمیلی", "نگارش، هنر، کار و فناوری، رسانه و خانواده، روش مطالعه و نسخه‌های قبلی", Icons.AutoMirrored.Filled.LibraryBooks, ToolAmber, Route.Shelf(null), "res_supplementary")
    )
    val labs = listOf(
        HubEntry("آزمایشگاه یادگیری", "۸ کارگاه تعاملی، نمودارها و نکات رتبه‌ها", Icons.Filled.Science, ToolSky, Route.Tool(ToolId.LABS), "res_labs"),
        HubEntry("واژگان و شعر", "بانک لغت، شعر و آرایه (فارسی و فنون)", Icons.Filled.Translate, ToolViolet, Route.Tool(ToolId.LEXICON), "res_lexicon"),
        HubEntry("سلسله‌های تاریخ", "دوره‌های تاریخی ایران و جهان", Icons.Filled.HistoryEdu, ToolAmber, Route.Tool(ToolId.HISTORY_VAULT), "res_history")
    )
    LazyColumn(modifier = Modifier.fillMaxSize().testTag("study_resources_screen"), contentPadding = PaddingValues(bottom = 32.dp)) {
        item { BackHeader("منابع و ابزارهای درسی", subtitle = "مشترک بین همهٔ دروس", onBack = { nav.pop() }) }
        item {
            QuietNote("هر درس هم ابزارهای مخصوص خودش را دارد: در صفحهٔ هر درس «ابزارها و منابع این درس» را بزن.")
        }
        hubSection("memo", "حفظ و مرور", memo, nav)
        hubSection("books", "کتاب و آرشیو", books, nav)
        hubSection("labs", "آزمایشگاه‌ها و بانک‌ها", labs, nav)
    }
}

/** کلیدواژهٔ جستجوی کتاب درسی هر درس در کتابخانهٔ PDF. */
internal fun libraryKeyword(subjectId: String): String? = when (subjectId) {
    "fonoon" -> "فنون"
    "math" -> "ریاضی"
    "arabic" -> "عربی"
    "philosophy" -> "فلسفه"
    "sociology" -> "جامعه‌شناسی"
    "history" -> "تاریخ"
    "geography" -> "جغرافیا"
    "psychology" -> "روان‌شناسی"
    "economics" -> "اقتصاد"
    "farsi" -> "فارسی"
    "dini" -> "دین و زندگی"
    "english" -> "انگلیسی"
    "social_identity" -> "هویت اجتماعی"
    "farhangian" -> "فرهنگیان"
    else -> null
}

/** ابزارهای اختصاصی هر درس که از «ابزارها» به داخل «دروس» منتقل شده‌اند. */
@Composable
private fun subjectSpecificTools(subjectId: String): List<HubEntry> = buildList {
    when (subjectId) {
        "fonoon" -> {
            add(HubEntry("کارگاه عروض و قافیه", "تقطیع هجایی، وزن سماعی و قافیه", Icons.Filled.MusicNote, ToolViolet, Route.Tool(ToolId.LABS, "1"), "st_arooz"))
            add(HubEntry("واژگان، شعر و آرایه", "بانک لغت و شعر", Icons.Filled.Translate, ToolTeal, Route.Tool(ToolId.LEXICON), "st_lexicon"))
        }
        "farsi" -> add(HubEntry("واژگان، شعر و آرایه", "بانک لغت، املا و شعر", Icons.Filled.Translate, ToolTeal, Route.Tool(ToolId.LEXICON), "st_lexicon"))
        "arabic" -> add(HubEntry("کارگاه صرف و راهنمای عربی از صفر", "۱۴ صیغه، اوزان ثلاثی مزید و راهنمای تصویری", Icons.Filled.Translate, ToolBlue, Route.Tool(ToolId.LABS, "3"), "st_arabic_lab"))
        "english" -> add(HubEntry("گرامر و راهنمای انگلیسی از صفر", "زمان‌ها، مجهول، شرطی و ضمایر موصولی", Icons.Filled.Translate, ToolBlue, Route.Tool(ToolId.LABS, "4"), "st_english_lab"))
        "math" -> add(HubEntry("کارگاه معادله و علامت‌ها", "حل گام‌به‌گام معادله و کسرها", Icons.Filled.Calculate, ToolBlue, Route.Tool(ToolId.LABS, "2"), "st_math_lab"))
        "philosophy" -> add(HubEntry("مربع تقابل و قضایای منطق", "تناقض، تضاد، تداخل و قیاس", Icons.Filled.GraphicEq, ToolViolet, Route.Tool(ToolId.LABS, "5"), "st_logic_lab"))
        "economics", "sociology", "psychology", "geography" ->
            add(HubEntry("فرمول‌ها و نکات علوم انسانی", "اقتصاد، جامعه‌شناسی و مسائل محاسباتی", Icons.Filled.Calculate, ToolGreen, Route.Tool(ToolId.LABS, "6"), "st_humanities_lab"))
        "history" -> add(HubEntry("سلسله‌های تاریخ", "خط زمانی سلسله‌ها و رویدادها", Icons.Filled.HistoryEdu, ToolAmber, Route.Tool(ToolId.HISTORY_VAULT), "st_history"))
        "farhangian" -> add(HubEntry("تخمین تراز فرهنگیان ۱۴۰۶", "تراز کل و سوابق تحصیلی", Icons.Filled.School, ToolGreen, Route.Tool(ToolId.LABS, "7"), "st_taraz"))
    }
}

@Composable
fun SubjectToolsScreen(subjectId: String, nav: CalmNavigator) {
    val meta = remember(subjectId) { SubjectCatalog.getSubjectById(subjectId) }
    val hasFlash = remember(subjectId) { FlashcardAndQuizBank.flashcardsBySubject[subjectId].orEmpty().isNotEmpty() }
    val hasQuiz = remember(subjectId) { FlashcardAndQuizBank.quizQuestionsBySubject[subjectId].orEmpty().isNotEmpty() }
    val memo = buildList {
        add(HubEntry("قسمت‌های حفظی این درس", "فرمول، تعریف، فهرست و رمزها", Icons.Filled.Lightbulb, ToolAmber, Route.Memorize(subjectId), "st_memorize"))
        if (hasFlash) add(HubEntry("فلش‌کارت ${meta.shortTitle}", "مرور سریع با کارت", Icons.Filled.Style, ToolViolet, Route.Flashcards(subjectId), "st_flash"))
        if (hasQuiz) add(HubEntry("آزمون کوتاه ${meta.shortTitle}", "۱۰ تست با پاسخ تشریحی", Icons.Filled.Quiz, ToolBlue, Route.Quiz(subjectId), "st_quiz"))
        add(HubEntry("واژه‌نامهٔ ساده", "اصطلاح‌های کلیدی این درس به زبان ساده", Icons.Filled.Spellcheck, ToolTeal, Route.Tool(ToolId.JARGON, subjectId), "st_jargon"))
    }
    val resources = buildList {
        libraryKeyword(subjectId)?.let { kw ->
            add(HubEntry("کتاب درسی (PDF)", "کتاب‌های رسمی $kw", Icons.AutoMirrored.Filled.LibraryBooks, ToolGreen, Route.Tool(ToolId.LIBRARY, kw), "st_library"))
        }
        addAll(subjectSpecificTools(subjectId))
    }
    LazyColumn(modifier = Modifier.fillMaxSize().testTag("subject_tools_$subjectId"), contentPadding = PaddingValues(bottom = 32.dp)) {
        item {
            BackHeader(
                title = "ابزارهای ${meta.shortTitle}",
                subtitle = "حفظ، مرور و منابع این درس",
                onBack = { nav.pop() },
                trailing = { SubjectSvgBadge(subjectId = subjectId, size = 36.dp, iconSize = 19.dp, modifier = Modifier.padding(end = 4.dp)) }
            )
        }
        hubSection("memo", "حفظ و مرور", memo, nav)
        if (resources.isNotEmpty()) hubSection("res", "منابع و کارگاه‌ها", resources, nav)
        item {
            Spacer(Modifier.height(Gap.l))
            Text(
                text = "همهٔ منابع مشترک (آرشیو درس‌ها، آزمایشگاه کامل و…) در «دروس ← منابع» است.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = ScreenPadding + 4.dp)
            )
        }
    }
}
