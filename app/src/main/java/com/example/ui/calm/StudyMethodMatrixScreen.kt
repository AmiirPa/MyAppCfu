package com.example.ui.calm

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkAdded
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Timer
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
import com.example.ui.calm.art.SteppingPathArt
import com.example.ui.calm.art.Vivid
import com.example.ui.calm.ds.contrastOn
import com.example.ui.calm.ds.hairline
import com.example.ui.calm.reading.ArabicAwareText as Text

internal enum class StudyMatrixFilter(val label: String) {
    ALL("همه"),
    RULE("قانون طلایی"),
    ARABIC("عربی"),
    FONOON_AROOZ("آرایه و عروض"),
    ENGLISH("انگلیسی نهایی"),
    LOGIC_PHIL("منطق و فلسفه"),
    TABLE("جدول کل دروس"),
    PLAN("شروع ۲۰ دقیقه‌ای")
}

private data class SubjectMethodRow(
    val subject: String,
    val memorize: String,
    val understand: String,
    val tint: Color
)

/**
 * صفحهٔ مستقل «حفظی یا فهمیدنی؟» — به‌صورت مستقیم از همان راهنمای یکپارچهٔ آرام باز می‌شود.
 */
@Composable
fun StudyMethodMatrixScreen(nav: CalmNavigator) {
    AppZeroGuideScreen(nav = nav, initialTab = 0)
}

internal fun androidx.compose.foundation.lazy.LazyListScope.studyMethodMatrixItems(
    nav: CalmNavigator,
    primaryColor: Color,
    onPrimaryColor: Color,
    secondaryColor: Color,
    tertiaryColor: Color,
    successColor: Color,
    filter: StudyMatrixFilter,
    onFilterChange: (StudyMatrixFilter) -> Unit
) {
    val remainingSubjects = listOf(
        SubjectMethodRow(
            subject = "ریاضی",
            memorize = "فقط جدول ضرب و ۲–۳ فرمول اصلی هر فصل",
            understand = "منطق راه‌حل و جایگذاری (۹۰٪ فهمیدنی و تمرینی با دست خودت)",
            tint = primaryColor
        ),
        SubjectMethodRow(
            subject = "اقتصاد",
            memorize = "تعریف‌های کوتاه و اسم شاخص‌ها",
            understand = "رابطهٔ علت‌ومعلولی (مثلاً تورم↑ ← قدرت خرید↓) + حل مسئلهٔ ساده با تمرین",
            tint = successColor
        ),
        SubjectMethodRow(
            subject = "جامعه‌شناسی و تاریخ",
            memorize = "نام، سال و کلیدواژهٔ اصلی (با رمز و کدینگ)",
            understand = "قصهٔ اتفاق یا ربطِ جامعه به زندگی روزمرهٔ خودت",
            tint = secondaryColor
        ),
        SubjectMethodRow(
            subject = "جغرافیا و روان‌شناسی",
            memorize = "لیست‌های دسته‌بندی‌شده و اسم نظریه‌پردازها",
            understand = "تفاوت دو مفهوم شبیه هم با مثال از خانواده و مدرسه",
            tint = tertiaryColor
        ),
        SubjectMethodRow(
            subject = "دینی",
            memorize = "معنی دقیق آیه‌های کلیدی + کلیدواژهٔ پیام‌ها",
            understand = "ربطِ مفهوم آیه به متن درس و پیام واقعیِ آن",
            tint = primaryColor
        ),
        SubjectMethodRow(
            subject = "فارسی",
            memorize = "لغات سخت، املا و تاریخ ادبیاتِ کوتاه",
            understand = "مفهوم بیت با برگرداندنِ آرام شعر به زبان روزمره",
            tint = secondaryColor
        )
    )

        item(key = "smm_comfort") {
            ComfortBannerCard(
                title = "یک نفس عمیق بکش — اشکال از تو نیست!",
                body = "اگر تا امروز حس می‌کردی هیچی توی ذهنت نمی‌ماند، معمولاً به‌خاطر این است که یا سعی می‌کردی درسِ فهمیدنی را حفظ کنی، یا کل یک صفحه را یک‌جا می‌خواندی. از امروز فقط به این ۳ برچسب نگاه کن.",
                tint = Tone.primary
            )
        }

        item(key = "smm_filters") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = ScreenPadding, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StudyMatrixFilter.entries.forEach { entry ->
                    val selected = filter == entry
                    FilterChip(
                        selected = selected,
                        onClick = { onFilterChange(entry) },
                        shape = RoundedCornerShape(14.dp),
                        label = { Text(entry.label, maxLines = 1, softWrap = false) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = primaryColor,
                            selectedLabelColor = onPrimaryColor
                        ),
                        modifier = Modifier.testTag("smm_filter_${entry.name.lowercase()}")
                    )
                }
            }
        }

        if (filter == StudyMatrixFilter.ALL || filter == StudyMatrixFilter.RULE) {
            item(key = "smm_rule_hdr") {
                SectionHeader("قانون طلایی: کل درس‌ها فقط ۳ نوع کار دارند")
                QuietNote("قبل از اینکه کتاب را باز کنی، از خودت بپرس این قسمت از کدام دسته است:")
            }
            item(key = "smm_rule_cards") {
                GoldenThreeRuleSection(
                    memorizeTint = Tone.tertiary,
                    understandTint = Tone.primary,
                    practiceTint = successColor
                )
            }
        }

        if (filter == StudyMatrixFilter.ALL || filter == StudyMatrixFilter.ARABIC) {
            item(key = "smm_arabic_hdr") {
                SectionHeader("عربی از منفی صفر")
                QuietNote("نصف ترس از عربی از بین می‌رود وقتی بدانی دقیقاً فقط همین ۵ چیز را باید حفظ کنی.")
            }
            item(key = "smm_arabic_card") {
                ArabicMethodCard(
                    onOpenTrack = { nav.push(Route.ZeroAcademy("arabic")) }
                )
            }
        }

        if (filter == StudyMatrixFilter.ALL || filter == StudyMatrixFilter.FONOON_AROOZ) {
            item(key = "smm_fonoon_hdr") {
                SectionHeader("آرایه‌های ادبی و عروض (وزن شعر)")
                QuietNote("آرایه را یکی‌یکی و با حرف روزمره یاد بگیر؛ عروض هم اصلاً حفظی نیست!")
            }
            item(key = "smm_array_card") {
                LiteraryArraysCard(
                    onOpenTrack = { nav.push(Route.ZeroAcademy("fonoon")) }
                )
            }
            item(key = "smm_arooz_card") {
                AroozMethodCard(
                    onOpenTrack = { nav.push(Route.ZeroAcademy("arooz")) }
                )
            }
        }

        if (filter == StudyMatrixFilter.ALL || filter == StudyMatrixFilter.ENGLISH) {
            item(key = "smm_eng_hdr") {
                SectionHeader("انگلیسی برای امتحان نهایی")
                QuietNote("برای نمرهٔ خوب در امتحان نهایی، اصلاً لازم نیست کل زبان انگلیسی را از اول تا آخر بلد باشی.")
            }
            item(key = "smm_eng_card") {
                EnglishFinalMethodCard(
                    onOpenTrack = { nav.push(Route.ZeroAcademy("english")) }
                )
            }
        }

        if (filter == StudyMatrixFilter.ALL || filter == StudyMatrixFilter.LOGIC_PHIL) {
            item(key = "smm_lp_hdr") {
                SectionHeader("منطق و فلسفه (بدون حفظِ طوطی‌وار)")
                QuietNote("وقتی این دو درس توی مغزت فرو نمی‌رود، یعنی داری مثل متنِ تاریخی حفظشان می‌کنی!")
            }
            item(key = "smm_logic_card") {
                LogicMethodCard(
                    onOpenTrack = { nav.push(Route.ZeroAcademy("philosophy")) }
                )
            }
            item(key = "smm_phil_card") {
                PhilosophyMethodCard(
                    onOpenTrack = { nav.push(Route.ZeroAcademy("philosophy")) },
                    onOpenMindMap = { nav.push(Route.MindMapStudio) }
                )
            }
        }

        if (filter == StudyMatrixFilter.ALL || filter == StudyMatrixFilter.TABLE) {
            item(key = "smm_table_hdr") {
                SectionHeader("جدول خلاصهٔ بقیهٔ درس‌های انسانی")
                QuietNote("روی هر ردیف بزن تا برگهٔ کدینگ و مایند مپ را باز کنی.")
            }
            item(key = "smm_table_card") {
                AllSubjectsMatrixTable(
                    rows = remainingSubjects,
                    onRowClick = { nav.push(Route.MindMapStudio) }
                )
            }
        }

        if (filter == StudyMatrixFilter.ALL || filter == StudyMatrixFilter.PLAN) {
            item(key = "smm_plan_hdr") {
                SectionHeader("همین امروز فقط ۲۰ دقیقه (شروع آرام)")
                QuietNote("لازم نیست امروز کل کتاب‌ها را تمام کنی؛ همین ۲۰ دقیقه برای یک شروع واقعی کافی است.")
            }
            item(key = "smm_plan_card") {
                TwentyMinuteStarterCard(
                    onOpenAcademy = { nav.push(Route.ZeroAcademy(null)) },
                    onOpenMindMap = { nav.push(Route.MindMapStudio) },
                    onOpenFoundations = { nav.push(Route.Foundations) }
                )
            }
        }
}

@Composable
private fun ComfortBannerCard(
    title: String,
    body: String,
    tint: Color
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = tint.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.28f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = 6.dp)
            .testTag("smm_comfort_banner")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.FavoriteBorder,
                    contentDescription = "پیام آرامش‌بخش",
                    tint = tint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun GoldenThreeRuleSection(
    memorizeTint: Color,
    understandTint: Color,
    practiceTint: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        GoldenRuleTile(
            tag = "rule_memorize",
            badge = "۱. حفظی",
            title = "چیزهای ثابت که قانون ندارند",
            how = "با تکرار کوتاه، فلش‌کارت و کدینگ رمزدار (روزی ۵–۱۰ دقیقه، نه یک ساعتِ خشک!).",
            examples = "مثال: لغت، سال، نام فیلسوف، حروف جر عربی",
            icon = Icons.Outlined.BookmarkAdded,
            tint = memorizeTint
        )
        GoldenRuleTile(
            tag = "rule_understand",
            badge = "۲. فهمیدنی",
            title = "چیزهایی که «چرا» و «رابطه» دارند",
            how = "اصلاً طوطی‌وار حفظ نکن! با یک مثال روزمره یا داستان خودمونی به خودت توضیح بده.",
            examples = "مثال: علت‌های اقتصاد، منطق، تفاوت صفت و مضاف‌الیه",
            icon = Icons.Outlined.Lightbulb,
            tint = understandTint
        )
        GoldenRuleTile(
            tag = "rule_practice",
            badge = "۳. تمرینی",
            title = "مهارت‌هایی که با نگاه‌کردن یاد نمی‌گیری",
            how = "باید با دست خودت ۳ تا ۵ مثال ساده حل کنی؛ اشتباه کردن اولش کاملاً طبیعی است.",
            examples = "مثال: ریاضی، وزن عروضی، ترجمه و تست آرایه",
            icon = Icons.Outlined.EditNote,
            tint = practiceTint
        )
    }
}

@Composable
private fun GoldenRuleTile(
    tag: String,
    badge: String,
    title: String,
    how: String,
    examples: String,
    icon: ImageVector,
    tint: Color
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.32f)),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(
                        Brush.verticalGradient(listOf(tint, Vivid.hueShift(tint, 20f)))
                    )
            )
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(14.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(tint.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = badge,
                        tint = tint,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = tint.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = badge,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = tint,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text(
                        text = how,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurface
                    )
                    Text(
                        text = examples,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun AllSubjectsMatrixTable(
    rows: List<SubjectMethodRow>,
    onRowClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val grid = colors.primary.copy(alpha = 0.22f)
    val headerEnd = Vivid.hueShift(colors.primary, 26f)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.34f)),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = 4.dp)
            .testTag("smm_all_subjects_table")
    ) {
        Column(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(colors.primary, headerEnd)))
                    .padding(horizontal = 10.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "درس",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = contrastOn(colors.primary),
                    modifier = Modifier.weight(0.24f)
                )
                Text(
                    text = "چی حفظ کنی؟",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = contrastOn(colors.primary),
                    modifier = Modifier.weight(0.36f)
                )
                Text(
                    text = "چی بفهمی؟",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = contrastOn(colors.primary),
                    modifier = Modifier.weight(0.40f)
                )
            }
            rows.forEachIndexed { idx, row ->
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(grid)
                )
                val bg = if (idx % 2 == 1) row.tint.copy(alpha = 0.055f) else colors.surface
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .heightIn(min = 48.dp)
                        .background(bg)
                        .clickable(onClick = onRowClick)
                        .testTag("smm_table_row_$idx"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(0.24f)
                            .fillMaxHeight()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            Modifier
                                .size(8.dp)
                                .background(row.tint, CircleShape)
                        )
                        Text(
                            text = row.subject,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Box(
                        Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(grid)
                    )
                    Box(
                        modifier = Modifier
                            .weight(0.36f)
                            .fillMaxHeight()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = row.memorize,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                    Box(
                        Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(grid)
                    )
                    Box(
                        modifier = Modifier
                            .weight(0.40f)
                            .fillMaxHeight()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = row.understand,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TwentyMinuteStarterCard(
    onOpenAcademy: () -> Unit,
    onOpenMindMap: () -> Unit,
    onOpenFoundations: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val successColor = CalmSuccess
    val accent = successColor
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.surfaceContainerLowest,
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.36f)),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = 6.dp)
            .testTag("smm_20min_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Timer,
                        contentDescription = "برنامهٔ ۲۰ دقیقه‌ای امروز",
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "برنامهٔ آرامِ امروز: فقط ۲۰ دقیقه",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.onSurface
                    )
                    Text(
                        text = "حتی با همین مقدارِ کم، مغزت کم‌کم راه می‌افتد.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }

            SteppingPathArt(
                done = 1,
                total = 3,
                accent = accent,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PlanMinuteChip(
                    minutes = "۵ دقیقه",
                    label = "فقط یک نکته را بفهم",
                    tint = Tone.primary,
                    modifier = Modifier.weight(1f)
                )
                PlanMinuteChip(
                    minutes = "۱۰ دقیقه",
                    label = "روی کاغذ با دست بنویس",
                    tint = Tone.tertiary,
                    modifier = Modifier.weight(1f)
                )
                PlanMinuteChip(
                    minutes = "۵ دقیقه",
                    label = "یک مثال واقعی ببین",
                    tint = accent,
                    modifier = Modifier.weight(1f)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MatrixActionButton(
                    label = "ورود به آکادمی منفی صفر (حالت یکی‌یکی و آروم)",
                    icon = Icons.Outlined.AutoAwesome,
                    tint = Tone.primary,
                    tag = "smm_cta_academy",
                    onClick = onOpenAcademy
                )
                MatrixActionButton(
                    label = "باز کردن مایند مپ و کدهای حفظی",
                    icon = Icons.Outlined.Map,
                    tint = Tone.secondary,
                    tag = "smm_cta_mindmap",
                    onClick = onOpenMindMap
                )
                MatrixActionButton(
                    label = "شروع از صفر (همهٔ پایه‌ها)",
                    icon = Icons.Outlined.School,
                    tint = Tone.tertiary,
                    tag = "smm_cta_foundations",
                    onClick = onOpenFoundations
                )
            }
        }
    }
}

@Composable
private fun PlanMinuteChip(
    minutes: String,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = tint.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = minutes,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = tint
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurface,
                maxLines = 2
            )
        }
    }
}

/** دکمهٔ بزرگ با حداقل ارتفاع ۴۸dp برای دسترسی سریع به بخش مرتبط. */
@Composable
internal fun MatrixActionButton(
    label: String,
    icon: ImageVector,
    tint: Color,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(13.dp),
        color = tint.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.26f)),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = tint,
                maxLines = 1
            )
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/** ردیف آماده برای ورود سریع به راهنمای «حفظی یا فهمیدنی؟» از من، امروز و شروع از صفر. */
@Composable
fun StudyMethodMatrixGroupRow(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GroupRow(
        title = "چی حفظی است؟ چی فهمیدنی؟",
        subtitle = "نقشهٔ سادهٔ کل دروس از منفی صفر + برنامهٔ ۲۰ دقیقه‌ای امروز",
        icon = Icons.Outlined.Psychology,
        tint = Tone.tertiary,
        onClick = onClick,
        modifier = modifier.testTag("open_study_method_matrix_row")
    )
}
