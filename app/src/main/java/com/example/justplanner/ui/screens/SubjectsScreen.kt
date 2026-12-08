package com.example.justplanner.ui.screens

import com.example.justplanner.ui.components.*

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.justplanner.data.AppPreferencesStore
import com.example.justplanner.data.BookLocation
import com.example.justplanner.data.CurriculumCatalog
import com.example.justplanner.data.CurriculumSequenceEngine
import com.example.justplanner.data.PlannerEngine
import com.example.justplanner.data.StrategyRoadmapCatalog
import com.example.justplanner.model.NahayiExamSpec
import com.example.justplanner.model.Subject
import com.example.justplanner.model.TopicProgress
import com.example.justplanner.ui.components.ExpressiveConnectedToggleGroup
import com.example.justplanner.util.PersianUtils
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SubjectsScreen(
    initialSubTab: Int,
    topicProgressMap: Map<String, TopicProgress>,
    prefsStore: AppPreferencesStore,
    metaVersion: Int,
    onToggleTopicRound: (String, String, Int) -> Unit,
    onSetBookLocation: (String, BookLocation) -> Unit,
    onSetNahayiDate: (String, String) -> Unit,
    onSetNahayiRounds: (String, Int) -> Unit,
    onUpdatePagesRead: (String, Int) -> Unit,
    onAskTutorAboutSubject: (String) -> Unit
) {
    val context = LocalContext.current
    var activeTab by remember(initialSubTab) { mutableIntStateOf(initialSubTab.coerceIn(0, 4)) }
    var editingExam by remember { mutableStateOf<NahayiExamSpec?>(null) }
    var editingPagesSubject by remember { mutableStateOf<Subject?>(null) }
    val isDark = com.example.justplanner.ui.theme.LocalIsDark.current

    val subTabs = remember {
        listOf(
            "دروس و ۵ دور",
            "حذفیات دقیق",
            "نهایی نظام قدیم (۲۰)",
            "کیف کتاب و نمودار",
            "استراتژی و نقشه راه"
        )
    }

    val openUrl: (String) -> Unit = { url ->
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("subjects_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "subtabs_row") {
            ExpressiveConnectedToggleGroup(
                items = subTabs.indices.toList(),
                selectedIndex = activeTab,
                onSelect = { idx, _ -> activeTab = idx },
                labelProvider = { subTabs[it] },
                minItemWidth = 108.dp
            )
        }

        when (activeTab) {
            // TAB 0: All Subjects with Verified chap.sch.ir links, Pages Progress, 5-Round Checklist & Zero-Level Lessons
            0 -> {
                items(CurriculumCatalog.subjects, key = { it.id }) { subject ->
                    val pagesRead = remember(metaVersion, subject.id) { prefsStore.getPagesRead(subject.id) }
                    val pct = ((pagesRead * 100f) / subject.totalPages.coerceAtLeast(1)).toInt().coerceIn(0, 100)
                    SubjectMasterCard(
                        subject = subject,
                        pagesRead = pagesRead,
                        percentDone = pct,
                        topicProgressMap = topicProgressMap,
                        onOpenChap = { openUrl(subject.chapUrl) },
                        onEditPages = { editingPagesSubject = subject },
                        onToggleRound = { topicId, round -> onToggleTopicRound(topicId, subject.id, round) },
                        onAskTutor = {
                            onAskTutorAboutSubject("لطفاً درس «${subject.title}» را از سطح زیر صفر با روش مطالعه دقیق و مثال ساده توضیح بده.")
                        }
                    )
                }
            }

            // TAB 1: Complete Verified Official Konkoor Omissions (حذفیات دقیق و غیرخالی!)
            1 -> {
                item(key = "omissions_banner") {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDark) Color(0xFF78350F).copy(alpha = 0.35f) else Color(0xFFFFFBEB)
                        ),
                        border = BorderStroke(1.dp, if (isDark) Color(0xFFF59E0B).copy(alpha = 0.5f) else Color(0xFFF59E0B))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Filled.Warning, null, tint = if (isDark) Color(0xFFFDE68A) else Color(0xFFD97706))
                                Text(
                                    text = "نکته طلایی و رسمی سازمان سنجش درباره حذفیات",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) Color(0xFFFEF3C7) else Color(0xFF92400E)
                                )
                            }
                            Text(
                                text = "۱. حذفیات سازمان سنجش فقط برای آزمون تستی کنکور است و شامل امتحانات نهایی خرداد ۱۴۰۶ نمی‌شود!\n۲. دروس عمومی (فارسی، دین و زندگی، زبان انگلیسی، سلامت و هویت) از کنکور تستی حذف شده‌اند و فقط در امتحان نهایی می‌آیند (بجز منبع محدود تعلیم و تربیت اسلامی فرهنگیان).",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isDark) MaterialTheme.colorScheme.onSurfaceVariant else Color(0xFF78350F)
                            )
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { openUrl("https://www.sanjesh.org/") },
                                    shape = JpTokens.ButtonShape,
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Filled.OpenInBrowser, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("سایت سنجش", maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = { openUrl("https://chap.sch.ir/") },
                                    shape = JpTokens.ButtonShape,
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Filled.OpenInBrowser, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("کتاب‌های درسی", maxLines = 1)
                                }
                            }
                        }
                    }
                }
                items(CurriculumCatalog.subjects, key = { "omit_${it.id}" }) { subject ->
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(Color(subject.accentColorHex))
                                )
                                Text(
                                    text = "${subject.title} (${subject.gradesCovered})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = subject.omissionsKonkoor,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "امتحان نهایی: ${subject.nahayiExamNote}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                    }
                }
            }

            // TAB 2: Khordad 1406 Nahayi Record Creation for Old-System (نظام قدیم / پیش‌دانشگاهی) with 5 Rounds & Editable Dates!
            2 -> {
                item(key = "nahayi_header") {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "نقشه ۲۰ گرفتن نهایی‌ها — ویژه نظام قدیم (سالی-واحدی / پیش‌دانشگاهی)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = StrategyRoadmapCatalog.OLD_SYSTEM_OFFICIAL_ALERT,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilledTonalButton(
                                    onClick = { activeTab = 4 },
                                    shape = JpTokens.ButtonShape,
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minWidth = 132.dp, minHeight = 48.dp)
                                ) {
                                    Text("اولویت ۲۰ و نقشه راه", maxLines = 2, textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall)
                                }
                                OutlinedButton(
                                    onClick = { openUrl("https://my.medu.ir/") },
                                    shape = JpTokens.ButtonShape,
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minWidth = 132.dp, minHeight = 48.dp)
                                ) {
                                    Icon(Icons.Filled.OpenInBrowser, null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("سامانه my.medu.ir", maxLines = 2, textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
                items(CurriculumCatalog.nahayiExams1406, key = { it.id }) { exam ->
                    val savedDate = remember(metaVersion, exam.id) { prefsStore.getNahayiExamDate(exam.id, exam.defaultJalaliDate) }
                    val roundsDone = remember(metaVersion, exam.id) { prefsStore.getNahayiRoundsDone(exam.id) }
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = exam.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${exam.gradeLabel} • ${exam.coefficientHint} • ${PersianUtils.toPersianDigits(exam.pageCount)} صفحه",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                FilledTonalButton(
                                    onClick = { editingExam = exam },
                                    shape = JpTokens.ButtonShape,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Filled.Edit, null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(PersianUtils.toPersianDigits(savedDate), maxLines = 1, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            if (exam.isGeneralNotInKonkoorTest) {
                                Text(
                                    text = "فقط امتحان نهایی تشریحی (در دفترچه تستی کنکور نیست)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFDB2777),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            // 5 Descriptive Rounds Expressive Connected Toggle Bar
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(JpTokens.SegmentGap),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                (1..5).forEach { round ->
                                    val checked = roundsDone >= round
                                    val position = JpSegmentPosition.of(round - 1, 5)
                                    JpToggleChip(
                                        checked = checked,
                                        onCheckedChange = {
                                            val next = if (roundsDone == round) round - 1 else round
                                            onSetNahayiRounds(exam.id, next)
                                        },
                                        position = position,
                                        colors = JpToggleDefaults.colors(
                                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            checkedContainerColor = Color(0xFF059669),
                                            checkedContentColor = Color.White
                                        ),
                                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .widthIn(min = 52.dp)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Text(
                                            text = "دور ${PersianUtils.toPersianDigits(round)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // TAB 3: Soldier-Teacher Book Bag Manager + Visual Progress Charts
            3 -> {
                item(key = "analytics_donut") {
                    val coverage = remember(metaVersion) { PlannerEngine.computeCoverageReport(prefsStore) }
                    Card(
                        shape = MaterialTheme.shapes.extraLarge,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("نمودار پیشرفت کل دروس و صفحات خوانده‌شده", style = MaterialTheme.typography.titleSmallEmphasized)
                            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                val stackVertically = maxWidth < 340.dp
                                val donutBox: @Composable () -> Unit = {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(124.dp)) {
                                        JpProgressRing(
                                            progress = { (coverage.overallPercent / 100f).coerceIn(0f, 1f) },
                                            color = MaterialTheme.colorScheme.primary,
                                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Text(
                                            text = "${PersianUtils.toPersianDigits(coverage.overallPercent)}٪",
                                            style = MaterialTheme.typography.titleLargeEmphasized,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                if (stackVertically) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        donutBox()
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text("صفحات خوانده‌شده: ${PersianUtils.toPersianDigits(coverage.totalPagesRead)}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                            Text("صفحات باقی‌مانده: ${PersianUtils.toPersianDigits(coverage.pagesRemaining)}", style = MaterialTheme.typography.bodySmall)
                                            Text(if (coverage.requiredPagesPerDayRound1 > 0) "برای تمام شدن دور اول تا کنکور: روزی ${PersianUtils.toPersianDigits(coverage.requiredPagesPerDayRound1)} صفحه" else "دور اول کامل ثبت شده", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
                                        }
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        donutBox()
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                                            Text("صفحات خوانده‌شده: ${PersianUtils.toPersianDigits(coverage.totalPagesRead)}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                            Text("صفحات باقی‌مانده: ${PersianUtils.toPersianDigits(coverage.pagesRemaining)}", style = MaterialTheme.typography.bodySmall)
                                            Text(if (coverage.requiredPagesPerDayRound1 > 0) "برای تمام شدن دور اول تا کنکور: روزی ${PersianUtils.toPersianDigits(coverage.requiredPagesPerDayRound1)} صفحه" else "دور اول کامل ثبت شده", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
                                        }
                                    }
                                }
                            }
                            // Per-subject horizontal wavy visual progress bars
                            CurriculumCatalog.subjects.forEach { subj ->
                                val read = remember(metaVersion, subj.id) { prefsStore.getPagesRead(subj.id) }
                                val frac = (read.toFloat() / subj.totalPages.coerceAtLeast(1)).coerceIn(0f, 1f)
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = subj.shortTitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            "${PersianUtils.toPersianDigits(read)} / ${PersianUtils.toPersianDigits(subj.totalPages)} صفحه (${PersianUtils.toPersianDigits((frac * 100).toInt())}٪)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    JpProgressBar(
                                        progress = { frac.coerceIn(0.02f, 1f) },
                                        color = Color(subj.accentColorHex),
                                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "book_bag_header") {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "جای کتاب‌ها (مدرسه / خانه / کوله)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                "جای هر کتاب را اینجا مشخص کن تا مجبور نشوی همه‌ی کتاب‌ها را در رفت‌وآمد حمل کنی! برنامه هوشمندانه بر اساس اینکه امروز در مدرسه هستی یا خانه، کتاب‌های همان مکان را در اولویت می‌گذارد.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }

                items(CurriculumCatalog.subjects, key = { "bag_${it.id}" }) { subject ->
                    val currentLoc = remember(metaVersion, subject.id) {
                        prefsStore.getBookLocation(subject.id, subject.defaultBookLocation)
                    }
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(subject.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            ExpressiveConnectedToggleGroup(
                                items = BookLocation.entries,
                                selectedIndex = BookLocation.entries.indexOf(currentLoc).coerceAtLeast(0),
                                onSelect = { _, loc -> onSetBookLocation(subject.id, loc) },
                                labelProvider = { it.label },
                                minItemWidth = 90.dp
                            )
                        }
                    }
                }
            }

            // TAB 4: Complete Master Strategy, Monthly Roadmap, Last Month Plan, Nightly Routine, Review Cadence & Old-System 20-Score Guide
            4 -> {
                item(key = "strategy_core_card") {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "استراتژی کلان و هدف‌گذاری قطعی قبولی فرهنگیان ۱۴۰۶",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = StrategyRoadmapCatalog.CORE_STRATEGY_SUMMARY,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                // 4 Educational Psychology Rules for Anxiety & Learned Helplessness
                item(key = "anti_anxiety_rules_title") {
                    Text(
                        text = "۴ اصل علمی روان‌شناسی برای غلبه بر اضطراب و درماندگی آموخته شده",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF059669)
                    )
                }
                items(StrategyRoadmapCatalog.antiAnxietyScienceRules, key = { it.title }) { rule ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDark) Color(0xFF064E3B).copy(alpha = 0.35f) else Color(0xFFECFDF5)
                        ),
                        border = BorderStroke(1.dp, if (isDark) Color(0xFF10B981).copy(alpha = 0.4f) else Color(0xFF10B981).copy(alpha = 0.25f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(rule.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = if (isDark) Color(0xFF6EE7B7) else Color(0xFF065F46))
                            Text(rule.scienceSource, style = MaterialTheme.typography.labelSmall, color = if (isDark) Color(0xFFA7F3D0) else Color(0xFF047857), fontWeight = FontWeight.Medium)
                            Text(rule.practicalAction, style = MaterialTheme.typography.bodySmall, color = if (isDark) MaterialTheme.colorScheme.onSurface else Color(0xFF064E3B))
                        }
                    }
                }

                // 5-Subject Prerequisite Ladder (7th-9th grade -> Unified Konkoor + Nahayi)
                item(key = "prereq_ladder_title") {
                    Text(
                        text = "نقشه پیش‌نیاز ۵ درس مشکل‌دار (ادغام کنکور و نهایی بدون قاطی کردن)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                items(StrategyRoadmapCatalog.prerequisiteLadder, key = { it.subjectName }) { item ->
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(item.subjectName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text(item.step0Prerequisite, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                            Text(item.step1UnifiedPath, style = MaterialTheme.typography.bodySmall)
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "ضد گیج‌شدن: ${item.antiConfusionRule}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                    }
                }

                // Dual-Track Hierarchical Lock vs Parallel Day-1 Progression Overview
                item(key = "seq_hierarchy_title") {
                    Text(
                        text = "سیستم دوگانه پایه‌ها: 🔒 ترتیبی (دروس وابسته به دهم) + ⚡ موازی از روز اول (یازدهم و دوازدهم مستقل)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                items(CurriculumSequenceEngine.chains, key = { "chain_${it.subjectId}" }) { chain ->
                    val pagesNow = remember(metaVersion, chain.subjectId) { prefsStore.getPagesRead(chain.subjectId) }
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(chain.subjectTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = chain.chainBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (chain.isStrictlySequential) Color(0xFFB45309) else Color(0xFF059669),
                                fontWeight = FontWeight.Bold
                            )
                            Text(chain.explanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                chain.stages.forEach { st ->
                                    val isParallelTrack = !chain.isStrictlySequential && !st.shortGradeLabel.contains("زبان")
                                    val isCompleted = pagesNow >= st.endCumulativePage
                                    val isCurrent = !isCompleted && (isParallelTrack || pagesNow >= st.startCumulativePage)
                                    val bg = when {
                                        isCompleted -> Color(0xFF059669)
                                        isParallelTrack -> Color(0xFF0D9488)
                                        isCurrent -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                    val fg = when {
                                        isCompleted || isCurrent || isParallelTrack -> Color.White
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                    val prefix = when {
                                        isCompleted -> "✓ "
                                        isParallelTrack -> "⚡ "
                                        isCurrent -> "▶ "
                                        else -> "🔒 "
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = bg,
                                        modifier = Modifier
                                            .weight(1f)
                                            .widthIn(min = 84.dp)
                                    ) {
                                        Text(
                                            text = "$prefix${st.shortGradeLabel}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = fg,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Old-System Priority Tiers for Scoring 20 starting TODAY
                item(key = "old_system_section_title") {
                    Text(
                        text = "ویژه نظام قدیم (آخرین دوره پیش‌دانشگاهی) — اولویت ۲۰ گرفتن نهایی‌ها",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                items(StrategyRoadmapCatalog.oldSystemNahayiTiers, key = { it.tierTitle }) { tier ->
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(tier.badgeColorHex).copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = tier.tierTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(tier.badgeColorHex),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            Text(
                                text = tier.startNowReason,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            tier.exams.forEach { examLine ->
                                Text(
                                    text = "• $examLine",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                // Month-by-Month 5-Phase Roadmap (including Last Month & Final Days)
                item(key = "roadmap_phases_title") {
                    Text(
                        text = "فازبندی دقیق ماه‌به‌ماه (از امروز تا ماه آخر و روزهای پایانی)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                items(StrategyRoadmapCatalog.phases, key = { it.id }) { phase ->
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.align(Alignment.CenterVertically)
                                ) {
                                    Text(
                                        text = phase.phaseBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = phase.dateRange,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.align(Alignment.CenterVertically)
                                )
                            }
                            Text(phase.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = "هدف تست روزانه: ${phase.dailyTestTarget}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF059669),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "تکلیف دورها: ${phase.roundGoal}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                            phase.coverageTargets.forEach { target ->
                                Text("• $target", style = MaterialTheme.typography.bodySmall)
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = phase.keyMilestone,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                    }
                }

                // Book Completion & Review Rounds Count
                item(key = "book_rounds_title") {
                    Text(
                        text = "هر کتاب چند بار کامل تمام و دوره می‌شود؟",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                items(StrategyRoadmapCatalog.bookReviewTargets, key = { it.groupTitle }) { item ->
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.groupTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isDark) Color(0xFF064E3B).copy(alpha = 0.35f) else Color(0xFFECFDF5)
                                ) {
                                    Text(
                                        text = item.totalRounds,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) Color(0xFF6EE7B7) else Color(0xFF047857),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Text(item.booksSummary, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text(item.strategyNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                // Review Cadence Rules (Nightly + 48h Every-Other-Day + Weekly + Monthly)
                item(key = "review_cadence_title") {
                    Text(
                        text = "قانون مرورهای دقیق (شبانه • یک‌روزدرمیان • پایان هفته • پایان ماه)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                items(StrategyRoadmapCatalog.reviewCadenceRules, key = { it.title }) { rule ->
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(rule.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("زمان اجرا: ${rule.timing}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text(rule.exactAction, style = MaterialTheme.typography.bodySmall)
                            Text("تست هدف: ${rule.testTarget}", style = MaterialTheme.typography.labelSmall, color = Color(0xFF059669), fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Fixed Nightly Routine (30 Minutes)
                item(key = "nightly_routine_card") {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "روتین ثابت ۳۰ دقیقه‌ای هر شب (تثبیت طلایی قبل از خواب)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            StrategyRoadmapCatalog.nightlyRoutineSteps.forEach { step ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(step.stepTitle, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                            Spacer(Modifier.width(8.dp))
                                            Text(step.durationLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                        }
                                        Text(step.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "subj_bottom_spacer") { Spacer(Modifier.height(84.dp)) }
    }

    // Edit Nahayi Exact Exam Date Dialog
    editingExam?.let { exam ->
        var dateText by remember(exam.id) { mutableStateOf(prefsStore.getNahayiExamDate(exam.id, exam.defaultJalaliDate)) }
        AlertDialog(
            onDismissRequest = { editingExam = null },
            title = { Text("تاریخ دقیق امتحان ${exam.title}") },
            text = {
                OutlinedTextField(
                    value = dateText,
                    onValueChange = { dateText = it },
                    label = { Text("تاریخ شمسی (مثلاً ۱۴۰۶/۰۳/۰۸)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onSetNahayiDate(exam.id, dateText)
                    editingExam = null
                }) { Text("ذخیره تاریخ") }
            },
            dismissButton = { TextButton(onClick = { editingExam = null }) { Text("انصراف") } }
        )
    }

    // Edit Subject Pages Read Dialog
    editingPagesSubject?.let { subj ->
        var pagesText by remember(subj.id) { mutableStateOf(prefsStore.getPagesRead(subj.id).toString()) }
        AlertDialog(
            onDismissRequest = { editingPagesSubject = null },
            title = { Text("ثبت صفحات خوانده‌شده — ${subj.shortTitle}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("کل صفحات این درس: ${PersianUtils.toPersianDigits(subj.totalPages)} صفحه", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = pagesText,
                        onValueChange = { pagesText = it.filter(Char::isDigit).take(4) },
                        label = { Text("تعداد صفحات خوانده‌شده تا الان") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val p = (pagesText.toIntOrNull() ?: 0).coerceIn(0, subj.totalPages)
                    onUpdatePagesRead(subj.id, p)
                    editingPagesSubject = null
                }) { Text("ثبت صفحات") }
            },
            dismissButton = { TextButton(onClick = { editingPagesSubject = null }) { Text("انصراف") } }
        )
    }
}
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SubjectMasterCard(
    subject: Subject,
    pagesRead: Int,
    percentDone: Int,
    topicProgressMap: Map<String, TopicProgress>,
    onOpenChap: () -> Unit,
    onEditPages: () -> Unit,
    onToggleRound: (String, Int) -> Unit,
    onAskTutor: () -> Unit
) {
    var expanded by remember(subject.id) { mutableStateOf(false) }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(Color(subject.accentColorHex))
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(subject.title, style = MaterialTheme.typography.titleSmallEmphasized)
                    Text(
                        "${subject.gradesCovered} • ${subject.konkoorCoefficient}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(subject.priority.badgeColorHex),
                        fontWeight = FontWeight.Medium
                    )
                }
                Text(
                    "${PersianUtils.toPersianDigits(percentDone)}٪",
                    style = MaterialTheme.typography.titleSmallEmphasized,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            JpProgressBar(
                progress = { (percentDone / 100f).coerceIn(0.02f, 1f) },
                color = Color(subject.accentColorHex),
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                modifier = Modifier.fillMaxWidth()
            )

            // Live Hierarchical Stage Unlock Strip (shows which grade is unlocked vs locked!)
            CurriculumSequenceEngine.chainFor(subject.id)?.let { chain ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = chain.chainBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (chain.isStrictlySequential) Color(0xFFB45309) else Color(0xFF059669),
                        fontWeight = FontWeight.Medium
                    )
                    if (chain.stages.size > 1) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            chain.stages.forEach { st ->
                                val isParallelTrack = !chain.isStrictlySequential && !st.shortGradeLabel.contains("زبان")
                                val done = pagesRead >= st.endCumulativePage
                                val current = !done && (isParallelTrack || pagesRead >= st.startCumulativePage)
                                val bg = when {
                                    done -> Color(0xFF059669)
                                    isParallelTrack -> Color(0xFF0D9488)
                                    current -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.surfaceContainerHigh
                                }
                                val fg = if (done || current || isParallelTrack) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                val icon = when {
                                    done -> "✓"
                                    isParallelTrack -> "⚡"
                                    current -> "▶"
                                    else -> "🔒"
                                }
                                Surface(
                                    shape = RoundedCornerShape(7.dp),
                                    color = bg,
                                    modifier = Modifier
                                        .weight(1f)
                                        .widthIn(min = 80.dp)
                                ) {
                                    Text(
                                        text = "$icon ${st.shortGradeLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = fg,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 5.dp, horizontal = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilledTonalButton(
                    onClick = onEditPages,
                    shape = JpTokens.ButtonShape,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minWidth = 112.dp, minHeight = 48.dp)
                ) {
                    Text(
                        text = "صفحات: ${PersianUtils.toPersianDigits(pagesRead)}/${PersianUtils.toPersianDigits(subject.totalPages)}",
                        maxLines = 2,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                OutlinedButton(
                    onClick = onOpenChap,
                    shape = JpTokens.ButtonShape,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(0.9f)
                        .defaultMinSize(minWidth = 96.dp, minHeight = 48.dp)
                ) {
                    Icon(Icons.Filled.OpenInBrowser, null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("PDF درسی", maxLines = 1, style = MaterialTheme.typography.labelSmall)
                }
                TextButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(if (expanded) "بستن" else "۵ دور مرور", maxLines = 1, style = MaterialTheme.typography.labelSmall)
                }
            }

            if (expanded) {
                Text(
                    text = "توصیه مشاور: ${subject.mentorNote}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                subject.topics.forEach { topic ->
                    val mastery = topicProgressMap[topic.id]?.masteryLevel?.toInt() ?: 0
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(topic.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Text(topic.zeroLevelIntro, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            // Expressive Connected 5-round review ToggleButtons!
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(JpTokens.SegmentGap),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                (1..5).forEach { r ->
                                    val done = mastery >= r
                                    val position = JpSegmentPosition.of(r - 1, 5)
                                    JpToggleChip(
                                        checked = done,
                                        onCheckedChange = { onToggleRound(topic.id, r) },
                                        position = position,
                                        colors = JpToggleDefaults.colors(
                                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                            contentColor = MaterialTheme.colorScheme.onSurface,
                                            checkedContainerColor = Color(0xFF059669),
                                            checkedContentColor = Color.White
                                        ),
                                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .widthIn(min = 52.dp)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Text(
                                            text = "دور ${PersianUtils.toPersianDigits(r)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                OutlinedButton(
                    onClick = onAskTutor,
                    shape = JpTokens.ButtonShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text("آموزش گام‌به‌گام این درس با معلم هوشمند", textAlign = TextAlign.Center)
                }
            }
        }
    }
}
