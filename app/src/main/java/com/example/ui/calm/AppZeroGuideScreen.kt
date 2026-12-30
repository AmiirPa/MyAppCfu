package com.example.ui.calm

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.calm.art.HeroStats
import com.example.ui.calm.art.IllustratedHero
import com.example.ui.calm.art.Vivid
import com.example.ui.calm.ds.Minimal
import com.example.ui.calm.ds.hairline
import com.example.ui.calm.reading.ArabicAwareText as Text

private enum class GuideSectionFilter(val label: String) {
    ALL("همه"),
    START_NOW("شروع ۴ قدمی"),
    TABS("۴ تب پایین"),
    FOUNDATIONS("۳ مرحله از صفر"),
    CHEAT_SHEET("فرق ۶ بخش")
}

private data class GuideStep(
    val number: String,
    val title: String,
    val body: String,
    val actionLabel: String,
    val tag: String,
    val tint: Color,
    val onClick: () -> Unit
)

private data class GuideDetailCardData(
    val title: String,
    val badge: String,
    val description: String,
    val bullets: List<String>,
    val icon: ImageVector,
    val tint: Color,
    val actionLabel: String,
    val tag: String,
    val onClick: () -> Unit
)

private data class OneLineDiff(
    val name: String,
    val summary: String,
    val icon: ImageVector,
    val tint: Color
)

/**
 * راهنمای کامل و سادهٔ برنامه («از زیرِ زیرِ صفر»).
 * بدون حذف هیچ محتوایی، تمام بخش‌های برنامه، ۴ تب اصلی و ۳ مرحلهٔ «شروع از صفر و پایه‌ها»
 * را با زبان خیلی ساده توضیح می‌دهد و دکمهٔ رفتن مستقیم به هر بخش را دارد.
 */
@Composable
fun AppZeroGuideScreen(nav: CalmNavigator, initialTab: Int = 0) {
    BackHandler { nav.pop() }
    val colors = MaterialTheme.colorScheme
    val secondaryColor = Tone.secondary
    val tertiaryColor = Tone.tertiary
    val successColor = CalmSuccess
    var guideTab by rememberSaveable(initialTab) { mutableStateOf(initialTab) }
    var filter by rememberSaveable { mutableStateOf(GuideSectionFilter.ALL) }
    var matrixFilter by rememberSaveable { mutableStateOf(StudyMatrixFilter.ALL) }

    val startSteps = listOf(
        GuideStep(
            number = "۱",
            title = "اول سطحت رو پیدا کن",
            body = "اگه نمی‌دونی چقدر بلدی، یه تست کوتاه و ساده بزن تا نقطهٔ شروعت مشخص بشه.",
            actionLabel = "رفتن به سنجش سطح",
            tag = "guide_step_diagnostic",
            tint = Tone.primary,
            onClick = { nav.push(Route.Tool(ToolId.DIAGNOSTIC)) }
        ),
        GuideStep(
            number = "۲",
            title = "از پایهٔ خودت شروع کن",
            body = "اگه حتی دبستان یادت رفته برو مرحلهٔ ۲ (مدرسهٔ ریشه‌ای). اگه پایه‌ت اوکیه برو مرحلهٔ ۱ (آکادمی منفی صفر).",
            actionLabel = "باز کردن شروع از صفر",
            tag = "guide_step_foundations",
            tint = Tone.tertiary,
            onClick = { nav.push(Route.Foundations) }
        ),
        GuideStep(
            number = "۳",
            title = "هر روز فقط تسک اصلی رو بخون",
            body = "برای اینکه سردرگم نشی، تب «امروز» رو باز کن و همون یک درس اصلی رو با تایمر سریع جلو ببر.",
            actionLabel = "رفتن به تب امروز",
            tag = "guide_step_today",
            tint = Tone.secondary,
            onClick = {
                nav.clear()
                nav.selectTab(CalmTab.TODAY)
            }
        ),
        GuideStep(
            number = "۴",
            title = "بعد از درس، تثبیت و مرور کن",
            body = "با آزمون کوتاه، فلش‌کارت و مایند مپ نکته‌ها رو تو ذهنت قفل کن تا فراموش نشن.",
            actionLabel = "رفتن به تب تمرین",
            tag = "guide_step_practice",
            tint = CalmSuccess,
            onClick = {
                nav.clear()
                nav.selectTab(CalmTab.PRACTICE)
            }
        )
    )

    val tabCards = listOf(
        GuideDetailCardData(
            title = "تب ۱: امروز (کار روزانه)",
            badge = "۲ بخش دارد",
            description = "صفحهٔ اصلی برای اینکه بدانی همین الان دقیقاً چه کار کنی.",
            bullets = listOf(
                "«امروز من»: تسک اصلی امروز + تایمر سریع مطالعه",
                "۳ میانبر سریع: شروع از صفر · مایند مپ · آزمون‌ها",
                "نوار هفته: تعداد روزهای مطالعه و ورود به گزارش پیشرفت",
                "«برنامه»: برنامه‌ریز روزانه و هفتگی کنکور"
            ),
            icon = Icons.Outlined.WbSunny,
            tint = Tone.primary,
            actionLabel = "باز کردن امروز",
            tag = "guide_tab_today",
            onClick = {
                nav.clear()
                nav.selectTab(CalmTab.TODAY)
            }
        ),
        GuideDetailCardData(
            title = "تب ۲: درس‌ها (کل کتابخانه)",
            badge = "همهٔ درس‌ها",
            description = "جای اصلی تمام درسنامه‌ها، کتاب‌ها و ابزارهای یادگیری.",
            bullets = listOf(
                "جستجو و مرتب‌سازی بالای صفحه",
                "شروع از صفر (هر درس و کتاب سر جای خودش)",
                "مایند مپ: نقشه‌های ذهنی و کدهای حفظی",
                "کتابخانه و منابع + دروس دانشگاه فرهنگیان ۱۴۰۶",
                "کل کتاب‌های انسانی: ریاضی، فنون، عربی، زبان، فلسفه، جامعه‌شناسی، تاریخ، جغرافیا، روان‌شناسی، اقتصاد، فارسی و دینی"
            ),
            icon = Icons.AutoMirrored.Outlined.MenuBook,
            tint = Tone.secondary,
            actionLabel = "باز کردن درس‌ها",
            tag = "guide_tab_subjects",
            onClick = {
                nav.clear()
                nav.selectTab(CalmTab.SUBJECTS)
            }
        ),
        GuideDetailCardData(
            title = "تب ۳: تمرین (آزمون و مرور)",
            badge = "تثبیت یادگیری",
            description = "وقتی یه درس رو خوندی، میای اینجا تا مطمئن شی یادت می‌مونه.",
            bullets = listOf(
                "مرور امروز: درس‌هایی که وقت مرورشونه",
                "آزمون کوتاه: تست‌های ۱۰ سؤالی با پاسخ تشریحی",
                "فلش‌کارت: کارت‌های نکته و رمز برای مرور سریع",
                "کنکور و نهایی: آرشیو دفترچه و سؤال‌های سال‌های قبل",
                "سنجش سطح: پیدا کردن دقیق نقطهٔ شروع"
            ),
            icon = Icons.Outlined.Quiz,
            tint = CalmSuccess,
            actionLabel = "باز کردن تمرین",
            tag = "guide_tab_practice",
            onClick = {
                nav.clear()
                nav.selectTab(CalmTab.PRACTICE)
            }
        ),
        GuideDetailCardData(
            title = "تب ۴: من (گزارش و تنظیمات)",
            badge = "حساب تو",
            description = "همهٔ ذخیره‌ها، گزارش پیشرفت و تنظیمات ظاهری برنامه اینجاست.",
            bullets = listOf(
                "نشان‌شده‌ها: درس‌هایی که علامت زدی بعداً بخونی",
                "پیشرفت درس‌ها و گزارش پیشرفت: نمودار و نقاط ضعف",
                "مشاوره و روش مطالعه + همین راهنمای از زیر صفر",
                "تنظیمات: ظاهر، اندازه و فونت متن، سطح شروع و مطالعه"
            ),
            icon = Icons.Outlined.Person,
            tint = Tone.tertiary,
            actionLabel = "باز کردن من",
            tag = "guide_tab_me",
            onClick = {
                nav.clear()
                nav.selectTab(CalmTab.ME)
            }
        )
    )

    val stageCards = listOf(
        GuideDetailCardData(
            title = "مرحله ۱: از صفر تا دهم",
            badge = "بدون پیش‌نیاز",
            description = "برای وقتی که هیچ پیش‌زمینه‌ای نداری و می‌خواهی آرام تا دهم جلو بروی.",
            bullets = listOf(
                "آکادمی منفی صفر: درسنامهٔ کامل هر درس با مثال ساده + تقلب‌نامه",
                "درسنامه‌های مفهومی و ساده (۳ درس): آموزش تصویری ریاضی، عروض و قافیه و عربی",
                "درس‌های «پایه از صفر» هر کتاب انسانی"
            ),
            icon = Icons.Outlined.AutoAwesome,
            tint = Tone.primary,
            actionLabel = "ورود به آکادمی منفی صفر",
            tag = "guide_stage_1",
            onClick = { nav.push(Route.ZeroAcademy(null)) }
        ),
        GuideDetailCardData(
            title = "مرحله ۲: پایهٔ مدرسه (دبستان تا نهم)",
            badge = "زیرِ صفر",
            description = "برای وقتی که حتی مطالب دبستان و راهنمایی یادت رفته.",
            bullets = listOf(
                "ریاضی دبستان: ارزش مکانی، جدول ضرب، کسر، اعداد منفی و معادله",
                "فارسی و املا: حروف هم‌صدا، ویرگول، نهاد و مفعول و فهم متن",
                "عربی از الفبا: فتحه و کسره و تنوین، اسم و فعل و حرف و ۵۰ کلمهٔ حیاتی",
                "انگلیسی از A-Z: ۲۶ حرف، ترکیب‌های sh/ch/th، am/is/are و لغات پایه",
                "روش درس و پایه: شروع با روزی ۵ دقیقه، نقشه، نمودار و روش یادگیری",
                "فهرست کامل درس‌های پایهٔ ۱ تا ۹"
            ),
            icon = Icons.Outlined.School,
            tint = Tone.secondary,
            actionLabel = "باز کردن پایهٔ مدرسه",
            tag = "guide_stage_2",
            onClick = { nav.push(Route.Foundations) }
        ),
        GuideDetailCardData(
            title = "مرحله ۳: پیش‌نیاز و ابزار تمرین",
            badge = "آمادهٔ کنکور",
            description = "وقتی پایه‌ت کمی راه افتاد، برای برنامهٔ منظم، قلق‌ها و تمرین سریع‌تر.",
            bullets = listOf(
                "پیش‌نیازهای شروع از دهم انسانی: نقشهٔ ترتیبی دبستان تا راهنمایی + برنامهٔ ۱۴روزه استارت",
                "نقشه راه ۸ هفته‌ای (۵ درس از صفر): ۴۰ گام کوتاه روزانه برای ریاضی، فنون، عروض، عربی و انگلیسی",
                "آزمایشگاه شگردها و انیمیشن‌ها: صیغه و قواعد عربی، گرامر زبان، عروض، سماعی، اقتصاد سریع و فلسفه",
                "پیش‌نیازهای دهم برای یازدهم و دوازدهم"
            ),
            icon = Icons.Outlined.Science,
            tint = Tone.tertiary,
            actionLabel = "رفتن به ابزار تمرین",
            tag = "guide_stage_3",
            onClick = { nav.push(Route.Foundations) }
        )
    )

    val oneLineDiffs = listOf(
        OneLineDiff("مدرسهٔ ریشه‌ای", "اگه حتی جدول ضرب، الفبای عربی یا A-Z یادت نیست.", Icons.Outlined.School, Tone.secondary),
        OneLineDiff("آکادمی منفی صفر", "درسنامهٔ کامل و پله‌پلهٔ هر درس با مثال و تقلب‌نامه.", Icons.Outlined.AutoAwesome, Tone.primary),
        OneLineDiff("درسنامه‌های مفهومی (۳ درس)", "آموزش ساده و تصویری فقط برای ریاضی، عروض و عربی.", Icons.AutoMirrored.Outlined.MenuBook, Tone.tertiary),
        OneLineDiff("پیش‌نیازهای دهم انسانی", "نقشهٔ اینکه چی به چی وصله + برنامهٔ ۱۴ روزهٔ شروع.", Icons.Outlined.Route, Tone.primary),
        OneLineDiff("نقشه راه ۸ هفته‌ای", "برنامهٔ ۴۰ قدمی آماده برای ۵ درس سخت از صفر.", Icons.Outlined.CalendarMonth, CalmSuccess),
        OneLineDiff("آزمایشگاه شگردها", "قلق‌ها و تمرین‌های تعاملی برای یادگیری سریع‌تر قواعد.", Icons.Outlined.Science, Tone.tertiary)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("app_zero_guide_screen"),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        item(key = "hdr") {
            CalmIllustratedHero(
                title = if (guideTab == 0) "چی حفظی است؟ چی فهمیدنی؟" else "راهنمای سادهٔ برنامه",
                eyebrow = "راهنمای آرام از زیر صفر",
                subtitle = if (guideTab == 0)
                    "نترس و آروم جلو برو؛ دقیق مشخص شده توی هر درس چه چیزی حفظی، فهمیدنی یا تمرینی است."
                else
                    "هر دو راهنما اینجا یک‌جا جمع شده‌اند تا سردرگم نشوی.",
                accent = if (guideTab == 0) colors.tertiary else colors.primary,
                onBack = { nav.pop() },
                tag = "app_zero_guide_hero",
                backdrop = { mod ->
                    AsyncBannerImage(
                        resId = R.drawable.img_zero_guide_hero,
                        contentDescription = "مسیر پله‌پلهٔ شروع از صفر",
                        modifier = mod
                    )
                },
                modifier = Modifier.padding(start = ScreenPadding, end = ScreenPadding, top = 12.dp, bottom = 4.dp),
                footer = {
                    HeroStats(
                        listOf(
                            "${faDigits(3)} نوع" to "روش خواندن",
                            "${faDigits(4)} تب" to "اصلی برنامه",
                            "${faDigits(20)} دقیقه" to "شروع آرام"
                        )
                    )
                }
            )
            Box(Modifier.padding(horizontal = ScreenPadding, vertical = 10.dp)) {
                Segmented(
                    options = listOf("حفظی یا فهمیدنی؟", "نقشهٔ برنامه"),
                    selected = guideTab,
                    tagPrefix = "guide_hub_tab"
                ) { guideTab = it }
            }
        }

        if (guideTab == 0) {
            studyMethodMatrixItems(
                nav = nav,
                primaryColor = colors.primary,
                onPrimaryColor = colors.onPrimary,
                secondaryColor = secondaryColor,
                tertiaryColor = tertiaryColor,
                successColor = successColor,
                filter = matrixFilter,
                onFilterChange = { matrixFilter = it }
            )
        } else {

        item(key = "filters") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = ScreenPadding, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GuideSectionFilter.entries.forEach { entry ->
                    val selected = filter == entry
                    FilterChip(
                        selected = selected,
                        onClick = { filter = entry },
                        shape = RoundedCornerShape(14.dp),
                        label = { Text(entry.label, maxLines = 1, softWrap = false) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.primary,
                            selectedLabelColor = colors.onPrimary
                        ),
                        modifier = Modifier.testTag("guide_filter_${entry.name.lowercase()}")
                    )
                }
            }
        }

        if (filter == GuideSectionFilter.ALL || filter == GuideSectionFilter.START_NOW) {
            item(key = "start_hdr") {
                SectionHeader("الان دقیقاً از کجا شروع کنم؟ (۴ قدم ساده)")
                QuietNote("اگه هیچی بلد نیستی، به ترتیب این ۴ دکمه رو بزن و جلو برو:")
            }
            item(key = "start_card") {
                GroupCard {
                    startSteps.forEachIndexed { idx, step ->
                        if (idx > 0) GroupDivider()
                        GuideStepRow(step)
                    }
                }
            }
        }

        if (filter == GuideSectionFilter.ALL || filter == GuideSectionFilter.TABS) {
            item(key = "tabs_hdr") {
                SectionHeader("۴ تب اصلی پایین صفحه")
                QuietNote("کل برنامه فقط داخل همین ۴ تب جا گرفته:")
            }
            tabCards.forEachIndexed { idx, card ->
                item(key = "tab_card_$idx") {
                    GuideDetailCard(card)
                }
            }
        }

        if (filter == GuideSectionFilter.ALL || filter == GuideSectionFilter.FOUNDATIONS) {
            item(key = "found_hdr") {
                SectionHeader("۳ مرحلهٔ بخش «شروع از صفر»")
                QuietNote("هیچ محتوایی حذف نشده؛ همهٔ بخش‌های شروع از صفر در ۳ مرحلهٔ منظم چیده شده‌اند.")
            }
            stageCards.forEachIndexed { idx, card ->
                item(key = "stage_card_$idx") {
                    GuideDetailCard(card)
                }
            }
        }

        if (filter == GuideSectionFilter.ALL || filter == GuideSectionFilter.CHEAT_SHEET) {
            item(key = "diff_hdr") {
                SectionHeader("فرق ۶ بخش در یک جمله (که دیگه قاطی نکنی)")
            }
            item(key = "diff_card") {
                val shape = RoundedCornerShape(16.dp)
                val grid = colors.primary.copy(alpha = 0.22f)
                val headerEnd = Vivid.hueShift(colors.primary, 24f)
                Surface(
                    shape = shape,
                    color = colors.surfaceContainerLowest,
                    border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.34f)),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ScreenPadding, vertical = 4.dp)
                ) {
                    Column(Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.horizontalGradient(listOf(colors.primary, headerEnd)))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "نام بخش",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.onPrimary,
                                modifier = Modifier.weight(0.38f)
                            )
                            Text(
                                text = "یک‌جمله: دقیقاً به چه دردت می‌خوره؟",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.onPrimary,
                                modifier = Modifier.weight(0.62f)
                            )
                        }
                        oneLineDiffs.forEachIndexed { idx, diff ->
                            Box(Modifier.fillMaxWidth().height(1.dp).background(grid))
                            val rowBg = if (idx % 2 == 1) diff.tint.copy(alpha = 0.055f) else colors.surface
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min)
                                    .background(rowBg)
                                    .clickable { nav.push(Route.Foundations) }
                                    .testTag("guide_diff_$idx"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier
                                        .weight(0.38f)
                                        .fillMaxHeight()
                                        .padding(horizontal = 10.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(diff.tint.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = diff.icon,
                                            contentDescription = diff.name,
                                            tint = diff.tint,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Text(
                                        text = diff.name,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Box(Modifier.width(1.dp).fillMaxHeight().background(grid))
                                Box(
                                    modifier = Modifier
                                        .weight(0.62f)
                                        .fillMaxHeight()
                                        .padding(horizontal = 10.dp, vertical = 11.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Text(
                                        text = diff.summary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun GuideStepRow(step: GuideStep) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = step.onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag(step.tag),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            shape = CircleShape,
            color = step.tint.copy(alpha = 0.14f),
            modifier = Modifier.size(34.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = step.number,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = step.tint
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = step.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = step.body,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = step.actionLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = step.tint
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = step.actionLabel,
            tint = colors.onSurfaceVariant,
            modifier = Modifier
                .padding(top = 6.dp)
                .size(20.dp)
        )
    }
}

@Composable
private fun GuideDetailCard(data: GuideDetailCardData) {
    val colors = MaterialTheme.colorScheme
    val isDark = colors.background.red + colors.background.green + colors.background.blue < 1.5f
    Surface(
        shape = RoundedCornerShape(Minimal.card),
        color = if (isDark) colors.surfaceContainerLow else colors.surfaceContainerLowest,
        border = BorderStroke(hairline(), colors.outlineVariant.copy(alpha = if (isDark) 0.7f else 0.8f)),
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = 5.dp)
            .testTag(data.tag)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = data.tint.copy(alpha = 0.14f),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = data.icon,
                            contentDescription = data.title,
                            tint = data.tint,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = data.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = data.tint.copy(alpha = 0.12f),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Text(
                            text = data.badge,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = data.tint,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = data.description,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                data.bullets.forEach { bullet ->
                    Row(verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier
                                .padding(top = 7.dp, end = 8.dp)
                                .size(6.dp)
                                .background(data.tint.copy(alpha = 0.75f), CircleShape)
                        )
                        Text(
                            text = bullet,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Surface(
                onClick = data.onClick,
                shape = RoundedCornerShape(12.dp),
                color = data.tint.copy(alpha = 0.12f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = data.actionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = data.tint
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = null,
                        tint = data.tint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

/** ردیف یکپارچه برای ورود به راهنمای آرام (حفظی/فهمیدنی + نقشهٔ برنامه). */
@Composable
fun AppZeroGuideGroupRow(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GroupRow(
        title = "راهنمای شروع و روش مطالعه",
        subtitle = "حفظی یا فهمیدنی؟ · نقشهٔ ۴ تب و ۳ مرحله از صفر",
        icon = Icons.AutoMirrored.Outlined.HelpOutline,
        tint = Tone.primary,
        onClick = onClick,
        modifier = modifier.testTag("open_app_zero_guide_row")
    )
}
