package com.example.ui.calm

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.LocalLibrary
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.KonkoorUiState
import com.example.ui.m28.FancyCard
import com.example.ui.m28.Harmony
import com.example.ui.m28.IconBadge
import com.example.ui.m28.Pill
import com.example.ui.m28.ScreenList
import com.example.ui.m28.cardGrid
import com.example.ui.m28.fa
import com.example.ui.m28.gridColumns

/*
 * v74 «بیشتر» = literal port of Moalem28 ui/screens/InfoScreens.MoreScreen: ScreenList(title «بیشتر», no subtitle),
 * one FancyCard per door in a cardGrid (Harmony colour by position) with IconBadge + bold title + bodySmall line.
 * Moalem28's own doors come first in its order with its texts; the ones MyAppCfu does not have (قبول شو apps, رشته‌ها,
 * مصاحبه) are left out, and MyAppCfu's extra doors (مرور، فلش‌کارت، حفظی‌ها، سنجش سطح، مسیر، نشان‌شده، پیشرفت، گزارش،
 * راهنما) follow in the same card style. Test tags of the old «من» list are kept on the same doors.
 */
private data class MoreDoor(val title: String, val icon: ImageVector, val tag: String, val desc: String, val badge: Int = 0, val go: () -> Unit)

@Composable
internal fun M28MoreScreen(uiState: KonkoorUiState, nav: CalmNavigator) {
    val cols = gridColumns()
    val doors = listOf(
        MoreDoor("پلنر مطالعه", Icons.Rounded.CalendarMonth, "more_planner", "برنامه روزانه بعد از مدرسه") { nav.openPlan() },
        MoreDoor("تایمر پومودورو", Icons.Rounded.Timer, "more_timer", "تمرکز و ثبت دقیقه‌های مطالعه") { nav.push(Route.Tool(ToolId.FOCUS_TIMER)) },
        MoreDoor("حیطه‌ها و سرفصل‌ها", Icons.Rounded.CollectionsBookmark, "profile_all_progress_tile", "تیک زدن سرفصل‌های خوانده‌شده") { nav.push(Route.Progress) },
        MoreDoor("منابع و کتاب‌ها", Icons.AutoMirrored.Rounded.MenuBook, "more_books", "نام کتاب، نویسنده و محدوده") { nav.push(Route.Resources) },
        MoreDoor("تاریخچه و وضعیت آزمون", Icons.Rounded.History, "more_exams", "سؤالات کنکور و نهایی سال‌های قبل") { nav.push(Route.Tool(ToolId.EXAM_ARCHIVE)) },
        MoreDoor("مشاوره", Icons.Rounded.Psychology, "profile_counseling_tile", "روش مطالعه، مدیریت آزمون و برنامه‌ریزی") { nav.push(Route.Tool(ToolId.COUNSELING)) },
        MoreDoor("تنظیمات", Icons.Rounded.Palette, "profile_settings_tile", "حالت شب، فونت و اندازه متن") { nav.push(Route.Tool(ToolId.ADVANCED_SETTINGS)) },
        MoreDoor("مرور هوشمند", Icons.Rounded.Replay, "practice_review_row", "مرورهای سررسیدهٔ امروز (جعبهٔ لایتنر)") { nav.push(Route.Review) },
        MoreDoor("فلش‌کارت", Icons.Rounded.Style, "practice_flash", "مرور سریع نکات و رمزها") { nav.push(Route.PickSubject(forQuiz = false)) },
        MoreDoor("حفظ‌کردنی‌ها", Icons.Rounded.Lightbulb, "practice_memo_row", "نکات قطعی کتاب‌ها به تفکیک هر درس") { nav.push(Route.Memorize(null)) },
        MoreDoor("سنجش سطح", Icons.Rounded.Speed, "practice_diag", "تشخیص نقطهٔ شروع دقیق") { nav.push(Route.Tool(ToolId.DIAGNOSTIC)) },
        MoreDoor("مسیر و نقشهٔ راه", Icons.Rounded.AccountTree, "today_paths_link", "مسیر ۱۰۰ درصد و نقشهٔ راه ۱۴۰۶") { nav.push(Route.Paths) },
        MoreDoor("نشان‌شده‌ها", Icons.Rounded.Bookmark, "profile_saved_tile", "درس‌هایی که ذخیره کرده‌ای", uiState.bookmarkedLessonsCount) { nav.push(Route.Saved) },
        MoreDoor("گزارش پیشرفت", Icons.Rounded.Insights, "profile_progress_tile", "نمودار مطالعه و نقاط ضعف") { nav.push(Route.Tool(ToolId.PROGRESS_REPORT)) },
        MoreDoor("راهنمای اپ", Icons.Rounded.HelpOutline, "profile_app_guide_tile", "هر بخش اپ کجاست و چه کار می‌کند") { nav.push(Route.AppGuide) },
        // v77: MyAppCfu's library tools (the old «کتابخانه و کارگاه‌ها» hub is not shown in the Moalem28 look, where
        // «منابع» = Moalem28 BooksScreen) stay reachable as doors in the same style — nothing removed
        MoreDoor("کتابخانهٔ کتاب‌های درسی", Icons.Rounded.LocalLibrary, "res_library", "خواندن PDF کتاب‌های رسمی داخل برنامه") { nav.push(Route.Tool(ToolId.LIBRARY)) },
        MoreDoor("کارگاه‌های تعاملی", Icons.Rounded.Science, "res_labs", "۸ کارگاه، رمزهای حفظی و نکات مهم") { nav.push(Route.Tool(ToolId.LABS)) },
        MoreDoor("واژه‌نامهٔ ساده", Icons.Rounded.Spellcheck, "res_jargon", "معنی سادهٔ اصطلاح‌های دشوار") { nav.push(Route.Tool(ToolId.JARGON, "all")) },
        MoreDoor("واژگان و شعر", Icons.Rounded.Translate, "res_lexicon", "لغت، شعر و آرایه‌های فارسی و فنون") { nav.push(Route.Tool(ToolId.LEXICON)) },
        MoreDoor("سلسله‌های تاریخ", Icons.Rounded.HistoryEdu, "res_history", "خط زمانی دوره‌های ایران و جهان") { nav.push(Route.Tool(ToolId.HISTORY_VAULT)) },
    )
    androidx.compose.foundation.layout.Box(Modifier.fillMaxSize().testTag("calm_profile_screen")) {
        ScreenList(title = "بیشتر", subtitle = "") {
            cardGrid(doors.withIndex().toList(), cols, key = { it.value.tag }) { (i, d) ->
                val colors = Harmony.colors
                val col = colors[i % colors.size]
                FancyCard(modifier = Modifier.testTag(d.tag), onClick = d.go, accent = col) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(d.icon, col)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(d.title.fa(), fontWeight = FontWeight.Bold)
                            Text(d.desc.fa(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (d.badge > 0) Pill(d.badge.fa(), col)
                    }
                }
            }
        }
    }
}

