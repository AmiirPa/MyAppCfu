@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.example.ui.exam

import com.example.ui.calm.atLeast14
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import com.example.ui.calm.reading.ArabicAwareText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.testTag
import androidx.compose.material.icons.rounded.PlayArrow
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
import com.example.ui.m28look.bleed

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
    onRecordSubject: (subjectId: String, title: String, correct: Int, total: Int) -> Unit,
    /** first page (screenshot harness: "intro:<id>") */
    initialScreen: String = "hub",
    /** v77: runs a past pool in the Moalem28 quiz runner (source per M28PastQuiz, count; 0 = all). */
    onRunQuiz: ((source: String, count: Int) -> Unit)? = null,
) {
    var screen by rememberSaveable { mutableStateOf(initialScreen) }
    AppDesignScope {
        val t = appTokens
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            val parts = screen.split(":", limit = 2)
            val arg = parts.getOrNull(1).orEmpty()
            when (parts[0]) {
                "intro" -> ExamCatalog1406.byId(arg)?.let { set ->
                    BackHandler { screen = "hub" }
                    if (com.example.ui.calm.m28Look() && !com.example.ui.calm.hanoferOn()) M28PastExamScreen(
                        set = set,
                        canResume = ExamSessionStore.isActive(set.id),
                        onRunQuiz = onRunQuiz,
                        onBack = { screen = "hub" },
                        onStart = { ExamSessionStore.start(set); screen = "session:${set.id}" },
                        onResume = { screen = "session:${set.id}" }
                    ) else ExamIntroScreen(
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
                else -> if (com.example.ui.calm.m28Look()) M28PastHome(
                    onRunQuiz = onRunQuiz,
                    onBack = onBack, onOpenSet = { screen = "intro:$it" }, onOpenNahaee = { screen = "nahaee" }, onOpenLegacyArchive = onOpenLegacyArchive
                ) else HubList(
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
            PaperCard(onClick = onOpenNahaee) {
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
    val wash = if (set.kind == ExamCatalog1406.Kind.KONKOOR) t.accent else t.positive
    PaperCard(Modifier.padding(bottom = 10.dp), onClick = onClick, wash = wash) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // m28: each booklet set gets the duotone exam emblem in its kind's colour
                if (!com.example.ui.calm.ds.CompactUi.on) {
                    com.example.ui.m28.ColorEmblem(com.example.ui.m28.AppIcons.Test, wash, 44.dp)
                    Spacer(Modifier.width(12.dp))
                }
                Column(Modifier.weight(1f)) {
                    Text(set.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = t.ink)
                    Text(set.subtitle, style = MaterialTheme.typography.bodySmall, color = t.inkSoft)
                }
                if (ExamSessionStore.isActive(set.id)) Pill("ادامه", t.accent)
            }
            Gap(8)
            androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Pill("${fa(set.totalQuestions)} از ${fa(set.officialQuestions)} سؤال", if (complete) t.positive else t.warning)
                set.booklets.forEach { b -> Pill("دفترچهٔ ${fa(b.booklet.number)} · ${fa(b.minutes)} دقیقه", t.inkSoft) }
            }
        }
    }
}

/**
 * سربرگ صفحه‌های آزمون به سبک «معلم ۲۸» (HeroHeader: گرادیان رنگ اصلی، ستاره‌های کم‌رنگ، خط رنگین پایین).
 * داخل LazyColumnِ با فاصلهٔ ۱۶/۸ قرار می‌گیرد و با bleed لبه‌به‌لبه کشیده می‌شود.
 */
@Composable
internal fun ExamTopBar(title: String, subtitle: String?, onBack: () -> Unit, trailing: (@Composable () -> Unit)? = null) {
    com.example.ui.m28.HeroHeader(
        title = title,
        subtitle = subtitle.orEmpty(),
        modifier = Modifier.bleed(horizontal = 16.dp, top = 8.dp),
        onBack = onBack,
        trailing = trailing,
    )
    Spacer(Modifier.height(12.dp))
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
                    Text("منبع: ${com.example.data.exam.SourceText.strip(set.sourceNote)}", style = MaterialTheme.typography.bodyMedium.atLeast14(), color = t.inkFaint)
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


/**
 * v74: literal port of Moalem28 NotesScreens.PastHomeScreen: ScreenList «اصل سؤالات ادوار» + «n دفترچه • m سؤال»,
 * AppChip group filter (همه / کنکور سراسری / فرهنگیان / امتحان نهایی), «کلیدها …» note, one FancyCard per booklet set
 * (title Black + «n سؤال • دفترچه‌ها» labelMedium, accent vividFor(group)). MyAppCfu extras in the same card style:
 * the نهایی papers and the old archive.
 */
@Composable
private fun M28PastHome(onRunQuiz: ((String, Int) -> Unit)?, onBack: () -> Unit, onOpenSet: (String) -> Unit, onOpenNahaee: () -> Unit, onOpenLegacyArchive: () -> Unit) {
    val sets = remember { ExamCatalog1406.sets }
    val groupOf: (ExamCatalog1406.ExamSet) -> String = { if (it.kind == ExamCatalog1406.Kind.KONKOOR) "کنکور سراسری" else "فرهنگیان" }
    val groups = remember(sets) { sets.map(groupOf).distinct() + "امتحان نهایی" }
    var sel by rememberSaveable { mutableStateOf("") }
    val totalQ = remember(sets) { sets.sumOf { it.totalQuestions } }
    val keyed = androidx.compose.runtime.produceState(0) { value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) { com.example.ui.calm.M28PastQuiz.keyedCount() } }.value
    // v76: keypad 240×320 → literal Moalem28 Hanofer HPastHome (band-5 HTopBar, group HChips, one HRow per booklet)
    if (com.example.ui.calm.hanoferOn()) {
        com.example.ui.calm.HLayer {
            val h = com.example.ui.calm.H.c
            com.example.ui.calm.HScreen(
                title = "اصل سؤالات ادوار", subtitle = "${fa(sets.size)} دفترچه • ${fa(totalQ)} سؤال", band = h.band(5), onBack = onBack,
                header = {
                    if (keyed > 0 && onRunQuiz != null) com.example.ui.calm.HButton("آزمون ترکیبی ۳۰ سؤالی", h.band(5), icon = androidx.compose.material.icons.Icons.Rounded.PlayArrow, modifier = Modifier.fillMaxWidth()) { onRunQuiz(com.example.ui.calm.M28PastQuiz.ALL, 30) }
                    Spacer(Modifier.height(4.dp))
                    com.example.ui.m28.WrapRow(Modifier.fillMaxWidth(), spacing = 4.dp) {
                        com.example.ui.calm.HChip("همه", sel == "", h.band(5)) { sel = "" }
                        groups.forEach { g -> com.example.ui.calm.HChip(g, sel == g, h.band(5)) { sel = g } }
                    }
                    Text("نمره با منفی (هر ۳ غلط = ۱ درست).", style = com.example.ui.calm.H.t.small, color = h.ink2)
                },
            ) {
                val list = sets.filter { sel == "" || groupOf(it) == sel }
                list.forEachIndexed { i, e ->
                    item(key = "hset_${e.id}") {
                        com.example.ui.calm.HRow("${e.title}", h.band(i), onClick = { onOpenSet(e.id) }, icon = com.example.ui.m28.AppIcons.Past,
                            sub = "${fa(e.totalQuestions)} سؤال" + e.booklets.joinToString("") { b -> " • دفترچهٔ ${fa(b.booklet.number)}: ${fa(b.minutes)} دقیقه" },
                            trailing = if (ExamSessionStore.isActive(e.id)) "ادامه" else null)
                    }
                }
                if (sel == "" || sel == "امتحان نهایی") item(key = "hnahaee") {
                    com.example.ui.calm.HRow("امتحان نهایی دوازدهم (تشریحی)", h.band(list.size), onClick = onOpenNahaee, icon = com.example.ui.m28.AppIcons.Past,
                        sub = "${fa(NahaeeBlueprint1406.subjects.size)} درس • ${fa(NahaeeRealPapers1406.papers.size)} برگهٔ واقعی")
                }
            }
        }
        return
    }
    androidx.compose.foundation.layout.Box(Modifier.fillMaxSize().testTag("exam_hub_m28")) {
        com.example.ui.m28.ScreenList(
            title = "اصل سؤالات ادوار",
            subtitle = "کنکور، فرهنگیان و نهایی • ${fa(sets.size)} دفترچه • ${fa(totalQ)} سؤال",
            onBack = onBack,
            header = {
                Spacer(Modifier.height(10.dp))
                com.example.ui.m28.WrapRow {
                    com.example.ui.m28.AppChip(selected = sel == "", onClick = { sel = "" }, label = { Text("همه") })
                    groups.forEach { g -> com.example.ui.m28.AppChip(selected = sel == g, onClick = { sel = g }, label = { Text(g) }) }
                }
                Spacer(Modifier.height(8.dp))
                // v77: Moalem28 «آزمون ترکیبی ۳۰ سؤالی از ادوار» (keyed questions of every real booklet, Moalem28 quiz runner)
                if (keyed > 0 && onRunQuiz != null) androidx.compose.material3.Button(onClick = { onRunQuiz(com.example.ui.calm.M28PastQuiz.ALL, 30) }, modifier = Modifier.testTag("past_mixed_quiz")) {
                    androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.Rounded.PlayArrow, null); Text(" آزمون ترکیبی ۳۰ سؤالی از ادوار")
                }
            },
        ) {
            item(key = "note") { Text("نمره با منفی (هر ۳ غلط = ۱ درست)؛ " + KonkoorExamBlueprint1406.SOURCE_NOTE, Modifier.padding(horizontal = 22.dp, vertical = 2.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            val list = sets.filter { sel == "" || groupOf(it) == sel }
            list.forEach { e ->
                item(key = "set_${e.id}", contentType = "set") {
                    com.example.ui.m28.FancyCard(onClick = { onOpenSet(e.id) }, accent = com.example.ui.m28.vividFor(groupOf(e))) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(e.title, fontWeight = FontWeight.Black)
                                Text(
                                    "${fa(e.totalQuestions)} سؤال از ${fa(e.officialQuestions)} • " + e.booklets.joinToString(" • ") { b -> "دفترچهٔ ${fa(b.booklet.number)}: ${fa(b.minutes)} دقیقه" },
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }
                            if (ExamSessionStore.isActive(e.id)) com.example.ui.m28.Pill("ادامه")
                        }
                    }
                }
            }
            if (sel == "" || sel == "امتحان نهایی") item(key = "nahaee") {
                com.example.ui.m28.FancyCard(onClick = onOpenNahaee, accent = com.example.ui.m28.vividFor("امتحان نهایی")) {
                    Text("امتحان نهایی دوازدهم (تشریحی)", fontWeight = FontWeight.Black)
                    Text("${fa(NahaeeBlueprint1406.subjects.size)} درس با بارم‌بندی رسمی • ${fa(NahaeeRealPapers1406.papers.size)} برگهٔ واقعی با پاسخ نمونه", style = MaterialTheme.typography.labelMedium)
                }
            }
            if (sel == "") item(key = "legacy") {
                com.example.ui.m28.FancyCard(onClick = onOpenLegacyArchive, accent = MaterialTheme.colorScheme.outline) {
                    Text("آرشیو قدیمی", fontWeight = FontWeight.Black)
                    Text("آرشیو تست‌ها و شبیه‌سازهای قبلی", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

/**
 * v77: literal Moalem28 NotesScreens.PastExamScreen: ScreenList «<عنوان>» + «n سؤال • …», header Button
 * «شبیه‌ساز کل دفترچه» (the whole set in the Moalem28 quiz runner, as Moalem28 quizRoute("past:<id>")),
 * SectionTitle «تمرین درس‌به‌درس», one FancyCard per subject section (IconBadge + title + booklet line + count Pill)
 * that opens that section in the quiz runner (Moalem28 «pastsec»). MyAppCfu extra after Moalem28's list, in the same
 * style: the timed booklet session with its answer sheet («جلسهٔ زمان‌دار با پاسخنامه», resume when one is open).
 */
@Composable
private fun M28PastExamScreen(
    set: ExamCatalog1406.ExamSet,
    canResume: Boolean,
    onRunQuiz: ((String, Int) -> Unit)?,
    onBack: () -> Unit,
    onStart: () -> Unit,
    onResume: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    androidx.compose.foundation.layout.Box(Modifier.fillMaxSize().testTag("exam_intro_m28")) {
        com.example.ui.m28.ScreenList(
            title = set.title,
            subtitle = "${fa(set.totalQuestions)} سؤال" + if (set.subtitle.isNotBlank()) " • ${set.subtitle}" else "",
            onBack = onBack,
            header = {
                Spacer(Modifier.height(10.dp))
                androidx.compose.material3.Button(
                    onClick = { if (onRunQuiz != null) onRunQuiz("past:${set.id}", set.totalQuestions) else if (canResume) onResume() else onStart() },
                    modifier = Modifier.testTag("exam_start"),
                ) { androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.Rounded.PlayArrow, null); Text(" شبیه‌ساز کل دفترچه") }
            },
        ) {
            item(key = "sec_t") { com.example.ui.m28.SectionTitle("تمرین درس‌به‌درس") }
            set.booklets.forEach { run ->
                run.booklet.sections.forEachIndexed { si, sec ->
                    val have = run.questions.count { it.section == sec }
                    if (have > 0) item(key = "sec_${run.booklet.number}_$si", contentType = "sec") {
                        val sid = sec.subjectIds.firstOrNull().orEmpty()
                        val sc = if (sid.isNotBlank()) com.example.ui.m28.subjectColor(sid) else cs.primary
                        com.example.ui.m28.FancyCard(
                            onClick = onRunQuiz?.let { f -> { f("pastsec:${set.id}|${run.booklet.number}|$si", have) } },
                            accent = sc,
                            modifier = Modifier.testTag("exam_sec_${run.booklet.number}_$si"),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                com.example.ui.m28.IconBadge(com.example.ui.m28.subjectIcon(sid), sc, 34.dp)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(sec.title, fontWeight = FontWeight.Bold)
                                    Text("${run.booklet.title} • سؤال ${fa(sec.from)} تا ${fa(sec.to)}", style = MaterialTheme.typography.labelSmall)
                                }
                                com.example.ui.m28.Pill("${fa(have)} سؤال", sc)
                            }
                        }
                    }
                }
            }
            // MyAppCfu-only: the timed booklet session (official minutes, answer sheet, «برمی‌گردم»), same card style
            item(key = "timed_t") { com.example.ui.m28.SectionTitle("جلسهٔ زمان‌دار با پاسخنامه") }
            item(key = "timed") {
                com.example.ui.m28.FancyCard(accent = cs.tertiary) {
                    Text(set.booklets.joinToString(" • ") { b -> "${b.booklet.title}: ${fa(b.minutes)} دقیقه" }, fontWeight = FontWeight.Bold)
                    listOf(
                        "دفترچه‌ها به ترتیب رسمی می‌آیند؛ با پایان وقت یا تحویل، دفترچه جمع می‌شود و به آن برنمی‌گردید.",
                        "پاسخ را روی پاسخنامه (حباب) یا با لمس گزینه بزنید؛ لمس دوباره پاک می‌کند. «برمی‌گردم» سؤال را علامت می‌زند.",
                        "نمرهٔ منفی: هر ۳ پاسخ غلط اثر ۱ پاسخ درست را از بین می‌برد. نزدن، نمرهٔ منفی ندارد.",
                    ).forEach { line -> Text("• $line", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp)) }
                    set.booklets.filter { !it.isComplete }.forEach { run ->
                        Text("${run.booklet.title}: ${fa(run.missingCount)} سؤال (شکل‌دار یا بی‌کلید معتبر) در بانک نیست" + if (run.usesOfficialTime) "؛ زمان رسمی کامل است." else "؛ زمان به نسبت کم شده است.",
                            style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp))
                    }
                    Spacer(Modifier.height(8.dp))
                    com.example.ui.m28.WrapRow {
                        if (canResume) {
                            androidx.compose.material3.Button(onClick = onResume, modifier = Modifier.testTag("exam_timed_resume")) { Text("ادامهٔ جلسهٔ نیمه‌تمام") }
                            androidx.compose.material3.OutlinedButton(onClick = onStart) { Text("شروع دوباره از اول") }
                        } else {
                            androidx.compose.material3.OutlinedButton(onClick = onStart, modifier = Modifier.testTag("exam_timed_start")) { Text("شروع جلسهٔ زمان‌دار") }
                        }
                    }
                    Text("منبع: ${com.example.data.exam.SourceText.strip(set.sourceNote)}", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }
    }
}
