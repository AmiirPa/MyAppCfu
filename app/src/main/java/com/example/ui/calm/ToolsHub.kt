package com.example.ui.calm

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.ViewWeek
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.calm.art.GearsArt
import com.example.ui.calm.art.IconMotion as M
import com.example.ui.calm.art.PlannerCalendarArt

/*
 * مرکز ابزارها (تب «ابزارها»): همهٔ ابزارها در چهار گروه روشن با یک رنگ تأکیدی؛
 * هر ابزار حداکثر با دو لمس از نوار پایین در دسترس است.
 */

private data class HubTool(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val route: Route,
    val tag: String,
    val colors: List<androidx.compose.ui.graphics.Color> = com.example.ui.calm.art.Vivid.pick(tag),
    val motion: com.example.ui.calm.art.IconMotion = com.example.ui.calm.art.IconMotion.PULSE
)

private val V = com.example.ui.calm.art.Vivid.gradients

private data class HubGroup(val title: String, val tools: List<HubTool>)

private val hubGroups: List<HubGroup> = listOf(
    HubGroup(
        "برنامه‌ریزی و مسیر",
        listOf(
            HubTool("برنامه‌ریز هوشمند", "برنامهٔ امروز، تراز و نقشهٔ راه پیشنهادی", Icons.Filled.CalendarMonth, Route.Tool(ToolId.PLANNER), "hub_planner", V[0], M.BOUNCE),
            HubTool("برنامهٔ هفتگی", "تقسیم دروس در روزهای هفته", Icons.Filled.ViewWeek, Route.Tool(ToolId.PLANNER, "weekly"), "hub_weekly", V[7], M.PULSE),
            HubTool("کارهای روزانه", "فهرست کارها و تقویم", Icons.Filled.Today, Route.Tool(ToolId.DAILY_PLAN), "hub_daily", V[4], M.WIGGLE),
            HubTool("نقشهٔ راه کنکور ۱۴۰۶", "مرحله‌به‌مرحله تا روز کنکور", Icons.Filled.Explore, Route.Tool(ToolId.ROADMAP), "hub_roadmap", V[3], M.ROTATE),
            HubTool("مسیر ۱ تا ۱۰۰", "همهٔ قدم‌های یادگیری از پایه، یکجا", Icons.Filled.Route, Route.Tool(ToolId.PATH_100), "hub_path100", V[2], M.BOUNCE)
        )
    ),
    HubGroup(
        "سنجش و گزارش",
        listOf(
            HubTool("سنجش سطح", "تشخیص نقطهٔ شروع", Icons.Filled.TaskAlt, Route.Tool(ToolId.DIAGNOSTIC), "hub_diagnostic", V[8], M.PULSE),
            HubTool("آزمون‌های کنکور و نهایی", "بانک آزمون و لایتنر", Icons.Filled.Quiz, Route.Tool(ToolId.EXAM_ARCHIVE), "hub_exams", V[1], M.WIGGLE),
            HubTool("گزارش پیشرفت", "نمودار مطالعه و نقاط ضعف", Icons.Filled.Assessment, Route.Tool(ToolId.PROGRESS_REPORT), "hub_progress", V[9], M.BOUNCE)
        )
    ),
    HubGroup(
        "منابع و واژگان",
        listOf(
            HubTool("کتاب‌های درسی", "منابع رسمی آموزش‌وپرورش", Icons.AutoMirrored.Filled.LibraryBooks, Route.Tool(ToolId.LIBRARY), "hub_library", V[3], M.SHIMMER),
            HubTool("همهٔ درس‌ها", "جستجوی کامل در آرشیو درس‌ها", Icons.AutoMirrored.Filled.MenuBook, Route.Tool(ToolId.ALL_LESSONS), "hub_all_lessons", V[2], M.BOUNCE),
            HubTool("واژگان و شعر", "لغت، شعر و آرایه", Icons.Filled.Translate, Route.Tool(ToolId.LEXICON), "hub_lexicon", V[5], M.WIGGLE),
            HubTool("واژه‌نامهٔ ساده", "اصطلاحات دشوار به زبان ساده", Icons.Filled.Spellcheck, Route.Tool(ToolId.JARGON), "hub_jargon", V[1], M.PULSE),
            HubTool("سلسله‌های تاریخ", "دوره‌های تاریخی ایران و جهان", Icons.Filled.HistoryEdu, Route.Tool(ToolId.HISTORY_VAULT), "hub_history", V[6], M.SHIMMER)
        )
    ),
    HubGroup(
        "یادگیری و راهنما",
        listOf(
            HubTool("آزمایشگاه یادگیری", "تمرین تعاملی عروض، عربی و ریاضی", Icons.Filled.Science, Route.Tool(ToolId.LABS), "hub_labs", V[2], M.WIGGLE),
            HubTool("مشاوره و روش مطالعه", "راهنمای مطالعه و مدیریت آزمون", Icons.Filled.Psychology, Route.Tool(ToolId.COUNSELING), "hub_counseling", V[9], M.PULSE),
            HubTool("تنظیمات و شخصی‌سازی", "ظاهر، فونت، انیمیشن و پشتیبان", Icons.Filled.Settings, Route.Tool(ToolId.ADVANCED_SETTINGS), "hub_settings", V[0], M.ROTATE)
        )
    )
)

/** صفحهٔ مرکز ابزارها؛ [asTab] = نمایش به‌عنوان تب اصلی (بدون دکمهٔ بازگشت). */
@Composable
fun ToolsHubScreen(nav: CalmNavigator, asTab: Boolean) {
    val c = MaterialTheme.colorScheme
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("tools_hub_screen"),
        contentPadding = PaddingValues(bottom = 120.dp),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(14.dp)
    ) {
        item(key = "hub_header") {
            if (asTab) {
                ScreenTitle(
                    title = "ابزارها",
                    subtitle = "برنامه‌ریزی، سنجش، منابع و راهنما در یک جا",
                    art = { m -> GearsArt(m) }
                )
            } else {
                BackHeader("ابزارهای آموزشی", subtitle = "جعبه ابزار کامل کنکور انسانی و فرهنگیان", onBack = { nav.pop() })
            }
        }
        staggerItem(key = "hub_hero", index = 0) {
            HeroBanner(
                title = "برنامهٔ امروزت آماده است",
                subtitle = "برنامه‌ریز هوشمند: برنامهٔ امروز، تراز و نقشهٔ راه",
                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp),
                art = { m -> PlannerCalendarArt(m) },
                onClick = { nav.push(Route.Tool(ToolId.PLANNER)) }
            )
        }
        hubGroups.forEachIndexed { gi, group ->
            staggerItem(key = "hub_group_${gi}", index = gi + 1) {
                SectionLabel(group.title)
                CalmCard(
                    modifier = Modifier.padding(horizontal = ScreenPadding),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    group.tools.forEachIndexed { ti, t ->
                        MinimalListRow(
                            title = t.title,
                            subtitle = t.subtitle,
                            leading = {
                                com.example.ui.calm.art.AnimatedIconTile(
                                    icon = t.icon, colors = t.colors, size = 44.dp, iconSize = 22.dp,
                                    motion = t.motion, seed = t.tag.hashCode()
                                )
                            },
                            onClick = { nav.push(t.route) },
                            modifier = Modifier.testTag(t.tag)
                        )
                        if (ti < group.tools.lastIndex) MinimalDivider(Modifier.padding(start = 60.dp))
                    }
                }
            }
        }
    }
}
