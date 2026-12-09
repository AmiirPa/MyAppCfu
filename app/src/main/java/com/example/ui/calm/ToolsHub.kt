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
import com.example.ui.svgtext.Text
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
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Spellcheck
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.text.style.TextOverflow

/*
 * تب «ابزارها» نسخهٔ ۶
 * -------------------
 * - «تمرین و آزمون» (تب سابق) اینجا آمده و صفحهٔ کاملش با Route.Practice باز می‌شود.
 * - v7: هر بخش فقط یک ورودی دارد. «قسمت‌های حفظی» فقط از همین تب (و دکمهٔ حفظی داخل درس)،
 *   تمرین‌ها فقط از صفحهٔ «تمرین و آزمون»، منابع مشترک فقط از «منابع و ابزارهای درسی».
 * - تنظیمات زیر «من» است.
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
private val ToolRose: Color @Composable get() = Tone.tertiary
private val ToolSky: Color @Composable get() = Tone.tertiary

@Composable
fun ToolsHubScreen(viewModel: KonkoorViewModel, nav: CalmNavigator, asTab: Boolean) {
    if (com.example.ui.theme.isMinimalUi()) ToolsHubScreenMinimal(viewModel = viewModel, nav = nav, asTab = asTab) else ToolsHubScreenClassic(viewModel = viewModel, nav = nav, asTab = asTab)
}

@Composable
private fun ToolsHubScreenClassic(viewModel: KonkoorViewModel, nav: CalmNavigator, asTab: Boolean) {
    val reviewQueue by viewModel.adaptiveReviewQueue.collectAsStateWithLifecycle()
    val planning = listOf(
        HubEntry("برنامه‌ریز هوشمند", "برنامهٔ امروز، هفتگی، تراز و نقشهٔ راه هوشمند", Icons.Filled.CalendarMonth, ToolBlue, Route.Tool(ToolId.PLANNER), "hub_planner"),
        HubEntry("کارهای روزانه و تقویم", "فهرست کارها و تقویم شمسی", Icons.Filled.Today, ToolTeal, Route.Tool(ToolId.DAILY_PLAN), "hub_daily"),
        HubEntry("نقشهٔ راه ۱۴۰۶", "مرحله‌به‌مرحله تا کنکور", Icons.Filled.Explore, ToolGreen, Route.Tool(ToolId.ROADMAP), "hub_roadmap"),
        HubEntry("مسیر ۱ تا ۱۰۰", "همهٔ قدم‌های یادگیری یکجا", Icons.Filled.Route, ToolViolet, Route.Tool(ToolId.PATH_100), "hub_path100")
    )
    val guides = listOf(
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
        item(key = "hub_featured") {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = ScreenPadding, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                com.example.ui.calm.art.ArtTile(
                    title = "تمرین و آزمون",
                    subtitle = "مرور هوشمند، تست، فلش‌کارت و آزمون‌های واقعی",
                    accent = MaterialTheme.colorScheme.primary,
                    badge = if (reviewQueue.isNotEmpty()) "${faDigits(reviewQueue.size)} مرور" else null,
                    onClick = { nav.push(Route.Practice) },
                    tag = "hub_practice_page",
                    modifier = Modifier.weight(1f),
                    art = { m -> com.example.ui.calm.art.PracticeTargetArt(m) }
                )
                com.example.ui.calm.art.ArtTile(
                    title = "حفظ‌کردنی‌ها",
                    subtitle = "همهٔ فرمول‌ها، آیه‌ها، واژه‌ها، تاریخ‌ها و قواعد هر درس",
                    accent = MaterialTheme.colorScheme.tertiary,
                    onClick = { nav.push(Route.Memorize(null)) },
                    tag = "hub_memorize",
                    modifier = Modifier.weight(1f),
                    art = { m -> com.example.ui.calm.art.PageFlipBookArt(m, accent = MaterialTheme.colorScheme.tertiary) }
                )
            }
        }
        hubSection("planning", "برنامه‌ریزی و مسیر", planning, nav)
        hubSection("guides", "منابع و راهنما", guides, nav)
    }
}

@Composable
private fun ToolsHubScreenMinimal(viewModel: KonkoorViewModel, nav: CalmNavigator, asTab: Boolean) {
    // ui-declutter: دیوار کاشی‌ها به فهرست گروهی تبدیل شد (آیکون + عنوان + فلش) زیر سه سرتیتر یکسان.
    // همهٔ ده ورودی سر جای خود هستند؛ فقط کاشی‌های بزرگ «تمرین و آزمون» و «حفظ‌کردنی‌ها» ردیف شدند.
    val reviewQueue by viewModel.adaptiveReviewQueue.collectAsStateWithLifecycle()
    val practice = listOf(
        HubEntry("تمرین و آزمون", "مرور هوشمند، تست، فلش‌کارت و آزمون‌های واقعی", Icons.Outlined.Quiz, ToolBlue, Route.Practice, "hub_practice_page"),
        HubEntry(MinimalNames.MEMO, "همهٔ فرمول‌ها، آیه‌ها، واژه‌ها، تاریخ‌ها و قواعد هر درس", Icons.Outlined.EditNote, ToolAmber, Route.Memorize(null), "hub_memorize")
    )
    val planning = listOf(
        HubEntry(MinimalNames.PLANNER, "زمان‌بندی امروز، هفته، ۵ فاز و تراز", Icons.Outlined.CalendarMonth, ToolViolet, Route.Tool(ToolId.PLANNER), "hub_planner"),
        HubEntry(MinimalNames.TASKS, "فهرست کارها و تقویم شمسی", Icons.Outlined.Today, ToolViolet, Route.Tool(ToolId.DAILY_PLAN), "hub_daily"),
        HubEntry(MinimalNames.ROADMAP, "۲۰ گام زنجیره‌ای تا کنکور، درختواره و عیب‌یاب", Icons.Outlined.Explore, ToolViolet, Route.Tool(ToolId.ROADMAP), "hub_roadmap"),
        HubEntry(MinimalNames.PATH_100, "همهٔ درس‌ها به ترتیب، از درس ۱", Icons.Outlined.Route, ToolViolet, Route.Tool(ToolId.PATH_100), "hub_path100")
    )
    val guides = listOf(
        HubEntry("منابع و ابزارهای درسی", "کتاب‌ها، آزمایشگاه‌ها، واژگان و تاریخ", Icons.AutoMirrored.Outlined.LibraryBooks, ToolTeal, Route.Resources, "hub_resources"),
        HubEntry("مشاوره و روش مطالعه", "راهنمای مطالعه و مدیریت آزمون", Icons.Outlined.Psychology, ToolTeal, Route.Tool(ToolId.COUNSELING), "hub_counseling")
    )
    val reviewBadge = if (reviewQueue.isNotEmpty()) "${faDigits(reviewQueue.size)} مرور" else null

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
        hubSectionMinimal("practice", "تمرین و حفظ", practice, nav, trailing = mapOf("hub_practice_page" to reviewBadge))
        hubSectionMinimal("planning", "برنامه‌ریزی و مسیر", planning, nav)
        hubSectionMinimal("guides", "منابع و راهنما", guides, nav)
    }
}

/** ui-declutter: گروه ردیف‌های «ابزارها» در سبک مینیمال (سرتیتر یکسان، یک کارت، جداکنندهٔ ظریف). */
private fun androidx.compose.foundation.lazy.LazyListScope.hubSectionMinimal(
    key: String,
    title: String,
    entries: List<HubEntry>,
    nav: CalmNavigator,
    trailing: Map<String, String?> = emptyMap()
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
                    trailingText = trailing[e.tag],
                    onClick = { nav.push(e.route) },
                    modifier = Modifier.testTag(e.tag)
                )
                if (i < entries.lastIndex) GroupDivider()
            }
        }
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

/** minimal-ui: کاشی تخت ورودی‌های اصلی «ابزارها» (خط مویی، آیکون خطی خنثی، نشان متنی با رنگ تأکیدی). */
@Composable
private fun HubTileMinimal(
    title: String,
    subtitle: String,
    icon: ImageVector,
    badge: String?,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val c = MaterialTheme.colorScheme
    CalmCard(modifier = modifier.testTag(tag), onClick = onClick, contentPadding = PaddingValues(16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = c.onSurfaceVariant, modifier = Modifier.size(24.dp))
            Spacer(Modifier.weight(1f))
            if (badge != null) {
                Text(badge, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = c.primary, maxLines = 1)
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = c.onSurface,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(
            subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = c.onSurfaceVariant,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/* ───────────── منابع و ابزارهای درسی (زیر «دروس») ───────────── */

@Composable
fun StudyResourcesScreen(nav: CalmNavigator) {
    if (com.example.ui.theme.isMinimalUi()) StudyResourcesScreenMinimal(nav = nav) else StudyResourcesScreenClassic(nav = nav)
}

@Composable
private fun StudyResourcesScreenClassic(nav: CalmNavigator) {
    val memo = listOf(
        HubEntry("جمع‌بندی نکات حفظی و رمزها", "رمزگردانی و کلمات کلیدی پرتکرار", Icons.Filled.School, ToolTeal, Route.Tool(ToolId.LABS, "0"), "res_mnemonic_lab"),
        HubEntry("واژه‌نامهٔ ساده", "اصطلاحات دشوار همهٔ دروس به زبان ساده", Icons.Filled.Spellcheck, ToolViolet, Route.Tool(ToolId.JARGON, "all"), "res_jargon")
    )
    val books = listOf(
        HubEntry("کتاب‌های درسی (PDF)", "منابع رسمی آموزش‌وپرورش", Icons.AutoMirrored.Filled.LibraryBooks, ToolGreen, Route.Tool(ToolId.LIBRARY), "res_library"),
        HubEntry("آرشیو همهٔ درس‌ها", "جستجوی کامل در همهٔ درس‌ها", Icons.AutoMirrored.Filled.MenuBook, ToolTeal, Route.Tool(ToolId.ALL_LESSONS), "res_all_lessons"),
        HubEntry("مسیر مرحله‌ای کنکور ۱۴۰۶", "ایستگاه‌به‌ایستگاه: ادبیات، عربی، دین، روان‌شناسی، جامعه‌شناسی", Icons.Filled.School, ToolAmber, Route.Tool(ToolId.STAGED_PATH), "res_staged_path")
    )
    val labs = listOf(
        HubEntry("آزمایشگاه یادگیری", "۸ کارگاه تعاملی، نمودارها و نکات رتبه‌ها", Icons.Filled.Science, ToolSky, Route.Tool(ToolId.LABS), "res_labs"),
        HubEntry("واژگان و شعر", "بانک لغت، شعر و آرایه (فارسی و فنون)", Icons.Filled.Translate, ToolViolet, Route.Tool(ToolId.LEXICON), "res_lexicon"),
        HubEntry("سلسله‌های تاریخ", "دوره‌های تاریخی ایران و جهان", Icons.Filled.HistoryEdu, ToolAmber, Route.Tool(ToolId.HISTORY_VAULT), "res_history")
    )
    LazyColumn(modifier = Modifier.fillMaxSize().testTag("study_resources_screen"), contentPadding = PaddingValues(bottom = 32.dp)) {
        item {
            com.example.ui.calm.art.IllustratedHero(
                title = "منابع و ابزارهای درسی",
                subtitle = "کتاب‌ها، آزمایشگاه‌ها، واژه‌نامه و تاریخ؛ مشترک بین همهٔ دروس",
                accent = MaterialTheme.colorScheme.secondary,
                onBack = { nav.pop() },
                titleLarge = false,
                tag = "resources_hero",
                modifier = Modifier.padding(start = ScreenPadding, end = ScreenPadding, top = 12.dp, bottom = 4.dp),
                art = { m -> com.example.ui.calm.art.GearsArt(m) }
            )
        }
        hubSection("memo", "رمزها و واژه‌نامه", memo, nav)
        hubSection("books", "کتاب و آرشیو", books, nav)
        hubSection("labs", "آزمایشگاه‌ها و بانک‌ها", labs, nav)
    }
}

@Composable
private fun StudyResourcesScreenMinimal(nav: CalmNavigator) {
    // minimal-ui: سرصفحهٔ متنی (بدون هنر) و ردیف‌های گروهی با آیکون‌های خطی.
    val n = MaterialTheme.colorScheme.onSurfaceVariant
    val memo = listOf(
        HubEntry(MinimalNames.MNEMONICS, "جمع‌بندی نکات حفظی: رمزگردانی و کلمات کلیدی پرتکرار", Icons.Outlined.School, n, Route.Tool(ToolId.LABS, "0"), "res_mnemonic_lab"),
        HubEntry("واژه‌نامهٔ ساده", "اصطلاحات دشوار همهٔ دروس به زبان ساده", Icons.Outlined.Spellcheck, n, Route.Tool(ToolId.JARGON, "all"), "res_jargon")
    )
    val books = listOf(
        HubEntry(MinimalNames.TEXTBOOKS, "منابع رسمی آموزش‌وپرورش", Icons.AutoMirrored.Outlined.LibraryBooks, n, Route.Tool(ToolId.LIBRARY), "res_library"),
        HubEntry(MinimalNames.ALL_LESSONS, "آرشیو و جستجوی کامل در همهٔ درس‌ها", Icons.AutoMirrored.Outlined.MenuBook, n, Route.Tool(ToolId.ALL_LESSONS), "res_all_lessons"),
        HubEntry(MinimalNames.STAGED_PATH, "مسیر مرحله‌ای کنکور ۱۴۰۶، ایستگاه‌به‌ایستگاه: ادبیات، عربی، دین، روان‌شناسی، جامعه‌شناسی", Icons.Outlined.Route, n, Route.Tool(ToolId.STAGED_PATH), "res_staged_path")
    )
    val labs = listOf(
        HubEntry("آزمایشگاه یادگیری", "۸ کارگاه تعاملی، نمودارها و نکات رتبه‌ها", Icons.Outlined.Science, n, Route.Tool(ToolId.LABS), "res_labs"),
        HubEntry("واژگان و شعر", "بانک لغت، شعر و آرایه (فارسی و فنون)", Icons.Outlined.Translate, n, Route.Tool(ToolId.LEXICON), "res_lexicon"),
        HubEntry("سلسله‌های تاریخ", "دوره‌های تاریخی ایران و جهان", Icons.Outlined.HistoryEdu, n, Route.Tool(ToolId.HISTORY_VAULT), "res_history")
    )
    LazyColumn(modifier = Modifier.fillMaxSize().testTag("study_resources_screen"), contentPadding = PaddingValues(bottom = 32.dp)) {
        item {
            Box(Modifier.testTag("resources_hero")) {
                BackHeader(
                    "منابع و ابزارهای درسی",
                    subtitle = "کتاب‌ها، آزمایشگاه‌ها، واژه‌نامه و تاریخ؛ مشترک بین همهٔ دروس",
                    onBack = { nav.pop() }
                )
            }
        }
        hubSection("memo", "${MinimalNames.MNEMONICS} و واژه‌نامه", memo, nav)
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
