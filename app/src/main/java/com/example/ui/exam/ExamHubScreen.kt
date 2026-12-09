@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.example.ui.exam

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import com.example.ui.svgtext.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.exam.ExamCatalog1406
import com.example.data.exam.ExamScoring1406
import com.example.data.exam.KonkoorExamBlueprint1406
import com.example.data.exam.NahaeeBlueprint1406
import com.example.data.exam.NahaeeRealPapers1406
import com.example.ui.design.AppDesignScope
import com.example.ui.design.appTokens

/**
 * ورودی «آزمون‌ها»: جلسهٔ کنکور با دفترچه‌ها و پاسخنامهٔ واقعی، آزمون فرهنگیان، و امتحان نهایی تشریحی.
 * ناوبری داخلی با یک رشتهٔ ساده (screen) انجام می‌شود تا به ناوبری اصلی اپ دست نخورد.
 *
 * screen: "hub" | "intro:<id>" | "session:<id>" | "result:<id>" | "review:<id>" | "nahaee" | "npaper:<id>"
 */
@Composable
fun ExamHubScreen(
    onBack: () -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpenLegacyArchive: () -> Unit,
    onRecordSubject: (subjectId: String, title: String, correct: Int, total: Int) -> Unit
) {
    var screen by rememberSaveable { mutableStateOf("hub") }
    AppDesignScope {
        val t = appTokens
        Box(Modifier.fillMaxSize().background(t.surfaceAlt)) {
            val parts = screen.split(":", limit = 2)
            val arg = parts.getOrNull(1).orEmpty()
            when (parts[0]) {
                "intro" -> ExamCatalog1406.byId(arg)?.let { set ->
                    BackHandler { screen = "hub" }
                    ExamIntroScreen(
                        set = set,
                        canResume = ExamSessionStore.isActive(set.id),
                        onBack = { screen = "hub" },
                        onStart = { ExamSessionStore.start(set); screen = "session:${set.id}" },
                        onResume = { screen = "session:${set.id}" }
                    )
                } ?: run { screen = "hub" }
                "session" -> ExamCatalog1406.byId(arg)?.let { set ->
                    ExamSessionScreen(
                        set = set,
                        onExit = { screen = "intro:${set.id}" },
                        onFinished = {
                            val scores = ExamScoring1406.score(set, ExamSessionStore.answers.toMap())
                            scores.forEach { s ->
                                if (set.kind == ExamCatalog1406.Kind.KONKOOR) onRecordSubject(s.key, "${set.title} — ${s.title}", s.correct, s.total)
                            }
                            screen = "result:${set.id}"
                        }
                    )
                } ?: run { screen = "hub" }
                "result" -> ExamCatalog1406.byId(arg)?.let { set ->
                    BackHandler { screen = "hub" }
                    ExamResultScreen(
                        set = set,
                        answers = ExamSessionStore.answers.toMap(),
                        onBack = { screen = "hub" },
                        onReview = { screen = "review:${set.id}" },
                        onOpenLesson = onOpenLesson
                    )
                } ?: run { screen = "hub" }
                "review" -> ExamCatalog1406.byId(arg)?.let { set ->
                    BackHandler { screen = "result:${set.id}" }
                    ExamReviewScreen(
                        set = set,
                        answers = ExamSessionStore.answers.toMap(),
                        marked = ExamSessionStore.marked.keys.toSet(),
                        onBack = { screen = "result:${set.id}" },
                        onOpenLesson = onOpenLesson
                    )
                } ?: run { screen = "hub" }
                "nahaee" -> {
                    BackHandler { screen = "hub" }
                    NahaeeHubScreen(onBack = { screen = "hub" }, onOpenPaper = { screen = "npaper:$it" })
                }
                "npaper" -> NahaeeRealPapers1406.papers.firstOrNull { it.id == arg }?.let { paper ->
                    BackHandler { screen = "nahaee" }
                    NahaeePaperScreen(paper = paper, onBack = { screen = "nahaee" }, onOpenLesson = onOpenLesson)
                } ?: run { screen = "nahaee" }
                else -> HubList(
                    onBack = onBack,
                    onOpenSet = { screen = "intro:$it" },
                    onOpenNahaee = { screen = "nahaee" },
                    onOpenLegacyArchive = onOpenLegacyArchive
                )
            }
        }
    }
}

@Composable
private fun HubList(
    onBack: () -> Unit,
    onOpenSet: (String) -> Unit,
    onOpenNahaee: () -> Unit,
    onOpenLegacyArchive: () -> Unit
) {
    val t = appTokens
    val konkoor = remember { ExamCatalog1406.sets.filter { it.kind == ExamCatalog1406.Kind.KONKOOR } }
    val farh = remember { ExamCatalog1406.sets.filter { it.kind == ExamCatalog1406.Kind.FARHANGIAN } }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 40.dp)) {
        item {
            ExamTopBar(title = "سالن آزمون", subtitle = "کنکور سراسری، فرهنگیان و امتحان نهایی", onBack = onBack)
            PaperCard(wash = t.accent, strip = true) {
                Column {
                    Text("مثل روز کنکور", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = t.ink)
                    Gap(6)
                    Text(
                        "دو دفترچهٔ اختصاصی پشت سر هم: دفترچهٔ ۱ (۸۰ سؤال، ${fa(KonkoorExamBlueprint1406.BOOKLET_1.minutes)} دقیقه) و " +
                            "دفترچهٔ ۲ (۸۰ سؤال، ${fa(KonkoorExamBlueprint1406.BOOKLET_2.minutes)} دقیقه). پاسخنامهٔ حبابی، علامت «برمی‌گردم»، " +
                            "نمرهٔ منفی (هر ۳ غلط = ۱ درست)، درصد هر درس و تراز و رتبهٔ تخمینی. دروس عمومی از کنکور ۱۴۰۲ به بعد در دفترچه نیستند.",
                        style = MaterialTheme.typography.bodyMedium, color = t.inkSoft
                    )
                    Gap(6)
                    Text(KonkoorExamBlueprint1406.SOURCE_NOTE, style = MaterialTheme.typography.labelSmall, color = t.inkFaint)
                }
            }
            SectionTitle("کنکور سراسری انسانی — دفترچه‌های واقعی", "${fa(konkoor.size)} جلسه")
        }
        items(konkoor, key = { it.id }) { set -> SetRow(set) { onOpenSet(set.id) } }
        item { SectionTitle("آزمون اختصاصی فرهنگیان", "${fa(farh.size)} جلسه") }
        items(farh, key = { it.id }) { set -> SetRow(set) { onOpenSet(set.id) } }
        item {
            SectionTitle("امتحان نهایی دوازدهم (تشریحی)")
            PaperCard(Modifier.clickable(onClick = onOpenNahaee)) {
                Column {
                    Text("بارم‌بندی رسمی و برگهٔ نهایی", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = t.ink)
                    Gap(4)
                    Text(
                        "${fa(NahaeeBlueprint1406.subjects.size)} درس با بارم‌بندی دفتر تألیف ۱۴۰۵-۱۴۰۴ · " +
                            "${fa(NahaeeRealPapers1406.papers.size)} برگهٔ واقعی با پاسخ نمونه و خودارزیابی",
                        style = MaterialTheme.typography.bodyMedium, color = t.inkSoft
                    )
                }
            }
            SectionTitle("آرشیو قدیمی")
            SoftButton("آرشیو تست‌ها و شبیه‌سازهای قبلی", Modifier.fillMaxWidth(), onClick = onOpenLegacyArchive)
        }
    }
}

@Composable
private fun SetRow(set: ExamCatalog1406.ExamSet, onClick: () -> Unit) {
    val t = appTokens
    val complete = set.totalQuestions == set.officialQuestions
    PaperCard(Modifier.padding(bottom = 10.dp).clickable(onClick = onClick), wash = if (set.kind == ExamCatalog1406.Kind.KONKOOR) t.accent else t.positive) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(set.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = t.ink)
                    Text(set.subtitle, style = MaterialTheme.typography.bodySmall, color = t.inkSoft)
                }
                if (ExamSessionStore.isActive(set.id)) Pill("ادامه", t.accent)
            }
            Gap(8)
            androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Pill("${fa(set.totalQuestions)} از ${fa(set.officialQuestions)} سؤال", if (complete) t.positive else t.warning)
                set.booklets.forEach { b -> Pill("دفترچهٔ ${fa(b.booklet.number)} · ${fa(b.minutes)}′", t.inkSoft) }
            }
        }
    }
}

@Composable
internal fun ExamTopBar(title: String, subtitle: String?, onBack: () -> Unit, trailing: (@Composable () -> Unit)? = null) {
    if (com.example.ui.theme.isMinimalUi()) ExamTopBarMinimal(title = title, subtitle = subtitle, onBack = onBack, trailing = trailing) else ExamTopBarClassic(title = title, subtitle = subtitle, onBack = onBack, trailing = trailing)
}

@Composable
private fun ExamTopBarClassic(title: String, subtitle: String?, onBack: () -> Unit, trailing: (@Composable () -> Unit)? = null) {
    val t = appTokens
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.clip(RoundedCornerShape(12.dp)).background(t.surface).clickable(onClick = onBack).padding(horizontal = 12.dp, vertical = 8.dp)
        ) { Text("بازگشت", style = MaterialTheme.typography.labelLarge, color = t.inkSoft) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = t.ink)
            if (!subtitle.isNullOrBlank()) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = t.inkSoft)
        }
        trailing?.invoke()
    }
    Spacer(Modifier.height(4.dp))
}

/** مینیمال: سرصفحهٔ متنی؛ «بازگشت» به‌صورت پیوند متنی تخت بدون کپسول. */
@Composable
private fun ExamTopBarMinimal(title: String, subtitle: String?, onBack: () -> Unit, trailing: (@Composable () -> Unit)? = null) {
    // ui-clarity: همان نوار بالای یکسان همهٔ صفحه‌های داخلی مینیمال (فلش بازگشت + عنوان + زیرعنوان).
    val t = appTokens
    Row(Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        androidx.compose.material3.IconButton(onClick = onBack, modifier = Modifier.offset(x = (-8).dp)) {
            androidx.compose.material3.Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "بازگشت",
                tint = t.ink,
                modifier = Modifier.size(22.dp)
            )
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = t.ink, maxLines = 3)
            if (!subtitle.isNullOrBlank()) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = t.inkSoft, maxLines = 3)
        }
        trailing?.invoke()
    }
}

@Composable
private fun ExamIntroScreen(
    set: ExamCatalog1406.ExamSet,
    canResume: Boolean,
    onBack: () -> Unit,
    onStart: () -> Unit,
    onResume: () -> Unit
) {
    val t = appTokens
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 40.dp)) {
        item {
            ExamTopBar(set.title, set.subtitle, onBack)
            set.booklets.forEach { run ->
                PaperCard(Modifier.padding(bottom = 12.dp)) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "${run.booklet.title} (${faText(run.booklet.code)})",
                                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = t.ink,
                                modifier = Modifier.weight(1f)
                            )
                            Pill("${fa(run.minutes)} دقیقه", t.accent)
                        }
                        Gap(8)
                        TableRow(listOf("ماده امتحانی", "از", "تا", "موجود"), header = true, weights = listOf(2.2f, 0.7f, 0.7f, 1f))
                        run.booklet.sections.forEach { sec ->
                            val have = run.questions.count { it.section == sec }
                            TableRow(
                                listOf(sec.title, fa(sec.from), fa(sec.to), "${fa(have)}/${fa(sec.count)}"),
                                weights = listOf(2.2f, 0.7f, 0.7f, 1f),
                                colors = listOf(null, null, null, if (have == sec.count) t.positive else t.warning)
                            )
                        }
                        if (!run.isComplete) {
                            Gap(6)
                            Text(
                                "${fa(run.missingCount)} سؤال این دفترچه (شکل‌دار یا بی‌کلید معتبر) در بانک نیست" +
                                    if (run.usesOfficialTime) "؛ زمان رسمی کامل حفظ شده است." else "؛ زمان به نسبت سؤال‌های موجود کم شده است (رسمی: ${fa(run.booklet.minutes)} دقیقه).",
                                style = MaterialTheme.typography.bodySmall, color = t.warning
                            )
                        }
                    }
                }
            }
            PaperCard {
                Column {
                    Text("قوانین جلسه", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = t.ink)
                    Gap(6)
                    listOf(
                        "دفترچه‌ها به ترتیب رسمی می‌آیند؛ با پایان وقت یا تحویل، دفترچه جمع می‌شود و به آن برنمی‌گردید.",
                        "پاسخ را روی پاسخنامه (حباب) یا با لمس گزینه بزنید؛ لمس دوباره پاک می‌کند.",
                        "«برمی‌گردم» سؤال را علامت می‌زند تا در پاسخنامه پیدایش کنید.",
                        "نمرهٔ منفی: هر ۳ پاسخ غلط اثر ۱ پاسخ درست را از بین می‌برد. نزدن، نمرهٔ منفی ندارد.",
                        "ماشین‌حساب در کنکور ممنوع است؛ اینجا هم کاغذ و مداد کنارتان باشد."
                    ).forEach { line ->
                        Text("• $line", style = MaterialTheme.typography.bodyMedium, color = t.inkSoft, modifier = Modifier.padding(vertical = 2.dp))
                    }
                    Gap(6)
                    Text("منبع: ${com.example.data.exam.SourceText.strip(set.sourceNote)}", style = MaterialTheme.typography.labelSmall, color = t.inkFaint)
                }
            }
            Gap(16)
            if (canResume) {
                SoftButton("ادامهٔ جلسهٔ نیمه‌تمام", Modifier.fillMaxWidth(), primary = true, onClick = onResume)
                Gap(8)
                SoftButton("شروع دوباره از اول", Modifier.fillMaxWidth(), onClick = onStart)
            } else {
                SoftButton("شروع جلسه", Modifier.fillMaxWidth(), primary = true, onClick = onStart)
            }
        }
    }
}
