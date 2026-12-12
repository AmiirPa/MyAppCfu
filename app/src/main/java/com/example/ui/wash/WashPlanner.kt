package com.example.ui.wash

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.adaptive.PlanItemKind
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.SubjectCatalog
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.calm.CalmNavigator
import com.example.ui.calm.Route
import com.example.ui.calm.ToolId
import com.example.ui.calm.displayLessonTitle
import com.example.ui.calm.faDigits
import com.example.ui.svgtext.Text

/*
 * برنامه‌ریز در «موج رنگ»: بالای همان برنامه‌ریز کامل (امروز/۵ فاز/هفتگی/تراز — همه دست‌نخورده)
 * یک نوار «امروز» با بلوک‌های رنگی هر درس (رنگ و تصویر همان درس، نوع کار و دقیقه) و تراشه‌های بخش‌ها.
 * در «حالت هانوفر» بلوک‌ها فشرده و یک‌خطی‌اند (han4). لمس بلوک ← خود درس.
 */
@Composable
fun WashPlannerFrame(viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator, content: @Composable () -> Unit) {
    val plan by viewModel.adaptiveDailyPlan.collectAsStateWithLifecycle()
    val items = remember(plan) { plan?.items.orEmpty() }
    val lessonById = remember(uiState.allLessons) {
        if (FlashcardAndQuizBank.isGlobalCatalog(uiState.allLessons)) FlashcardAndQuizBank.lessonsById else uiState.allLessons.associateBy { it.id }
    }
    val compact = isSmallScreen()
    var open by rememberSaveable { mutableStateOf(true) }
    val dark = LocalWashDark.current
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            WashChip("امروز", selected = open, onClick = { open = !open })
            WashChip("هفتگی", selected = false, onClick = { nav.push(Route.Tool(ToolId.PLANNER, "weekly")) })
            WashChip("۵ فاز", selected = false, onClick = { nav.push(Route.Tool(ToolId.PLANNER, "roadmap")) })
            WashChip("کارهای روزانه", selected = false, onClick = { nav.push(Route.Tool(ToolId.DAILY_PLAN)) })
        }
        if (open && items.isNotEmpty()) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp).testTag("wash_planner_blocks"),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items.take(if (compact) 3 else 5).forEach { item ->
                    val wc = remember(item.subjectId, dark) { WashPalette.colors(item.subjectId, dark) }
                    val lesson = lessonById[item.lessonId]
                    val done = uiState.lessonProgressMap[item.lessonId]?.isCompleted == true && item.kind == PlanItemKind.LEARN
                    val kind = when (item.kind) {
                        PlanItemKind.LEARN -> "یادگیری"
                        PlanItemKind.REVIEW -> "مرور"
                        PlanItemKind.TEST -> "تست"
                    }
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = if (compact) 48.dp else 64.dp)
                            .clip(WashShapes.m)
                            .background(wc.bgDeep)
                            .border(2.dp, wc.line.copy(alpha = 0.5f), WashShapes.m)
                            .clickable(role = Role.Button) { nav.openLesson(item.lessonId) }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (done) {
                            Icon(Icons.Filled.Check, contentDescription = "انجام شد", tint = wc.ink, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(6.dp))
                        }
                        Column(Modifier.weight(1f)) {
                            Text(
                                SubjectCatalog.getSubjectById(item.subjectId).shortTitle + " · " + kind + " · " + faDigits(item.minutes) + " دقیقه",
                                style = MaterialTheme.typography.titleSmall,
                                color = wc.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!compact && lesson != null) {
                                Text(displayLessonTitle(lesson), style = MaterialTheme.typography.bodySmall, color = wc.inkSoft, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        if (!compact) WashIllustration(item.subjectId, wc, Modifier.size(44.dp), idle = false)
                    }
                }
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth().padding(top = 4.dp)) { content() }
    }
}
