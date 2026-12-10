package ir.konkur.planner.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import ir.konkur.planner.ui.MainViewModel
import ir.konkur.planner.ui.components.SectionCard
import kotlinx.coroutines.launch

/** v7: «روش خوندن» — the study cycle in very simple words. Every step is one line; «این یعنی چی؟» opens a short explanation. */
object MethodGuide {
    class Step(val line: String, val meaning: String)

    val chapterStart = listOf(
        Step("نگاه سریع به کل فصل", "۵ دقیقه فقط تیترها و شکل‌ها را ورق بزن. لازم نیست چیزی یاد بگیری؛ فقط بدان فصل درباره‌ی چیه."))

    val perPart = listOf(
        Step("کتاب درسی همان قسمت", "چند صفحه‌ی کوچک کتاب درسی را با دقت بخوان. تمرین‌های داخل متن را هم انجام بده."),
        Step("درسنامه‌ی همان قسمت در کمک‌درسی", "در کتاب کمک‌درسی فقط درسنامه‌ی همین قسمت را بخوان، نه کل فصل."),
        Step("چند تست آموزشی آسان، بدون زمان", "۵ تا ۱۰ تست آسان همین قسمت را بدون ساعت بزن. بعد جواب تشریحی هر تست را بخوان."),
        Step("حاشیه‌نویسی", "نکته‌ای که از تست یا درسنامه یاد گرفتی را کوتاه کنار همان صفحه‌ی کتاب درسی بنویس."))

    val chapterEnd = listOf(
        Step("مرور فصل با حاشیه‌ها", "کتاب درسی را تند ورق بزن و فقط حاشیه‌ها و زیرخط‌ها را بخوان."),
        Step("تست جامع، حداقل یک روز بعد", "فردا یا بعدتر، تست‌های جامع فصل را با زمان بزن. فاصله‌ی یک‌روزه کمک می‌کند بهتر یادت بماند."),
        Step("خلاصه‌ی کوتاه", "مهم‌ترین نکته‌های فصل را در یک صفحه بنویس؛ برای مرورهای بعدی."))

    const val example = "۲۰ دقیقه کتاب درسی صفحه ۱۲ و ۱۳، بعد ۱۵ دقیقه همین قسمت تو کمک‌درسی، بعد ۱۰ دقیقه ۵ تا تست آسون"
    const val calm = "غلط زدن تست اولش کاملاً عادیه"
    const val general = "فارسی، دین، زبان و سلامت: کتاب درسی، بعد سؤال شبیه امتحان نهایی؛ تست کنکور لازم نیست"

    /** meaning of an engine sub-step line («کتاب درسی · ص ۱۲ تا ۱۳ · ۲۰ دقیقه») for the «این یعنی چی؟» tap */
    fun meaningOf(line: String): String = when {
        line.contains("درسنامه") -> perPart[1].meaning
        line.contains("تست") && line.contains("جامع") -> chapterEnd[1].meaning
        line.contains("تست") -> perPart[2].meaning
        line.contains("حاشیه") -> perPart[3].meaning
        line.contains("خلاصه") -> chapterEnd[2].meaning
        line.contains("نهایی") || line.contains("تشریحی") -> "سؤال‌هایی شبیه امتحان نهایی را روی کاغذ جواب بده، بعد با پاسخ‌نامه مقایسه کن."
        line.contains("نگاه") || line.contains("ورق") -> chapterStart[0].meaning
        else -> perPart[0].meaning
    }

    const val FLAG_SEEN = "guide:walkthrough_seen"

    val cards = listOf(
        "هر فصل را قسمت‌قسمت می‌خوانی: اول کتاب درسی، بعد درسنامه، بعد چند تست آسان" to "قدم به قدم",
        "روی هر جلسه دقیقاً نوشته چه کتابی، چه صفحه‌ای و چند دقیقه" to "همه‌چیز مشخصه",
        calm + "؛ تست اول برای یاد گرفتنه، نه برای نمره" to "آرام جلو برو")
}

@Composable
fun StepRow(s: MethodGuide.Step, n: Int) {
    var open by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        // v12 (the user 2026-12-06: titles cut with «…» beside the link): the title wraps to the full width; «این یعنی چی؟»
        // is a small text button UNDER it; the explanation expands / collapses with an animation
        Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth()) {
            Text(ir.konkur.engine.Fa.digits(n) + ".", style = MaterialTheme.typography.titleSmall, modifier = Modifier.width(24.dp))
            Text(s.line, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        }
        TextButton(onClick = { open = !open }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp), modifier = Modifier.padding(start = 16.dp).heightIn(min = 36.dp)) {
            Text(if (open) "بستن توضیح" else "این یعنی چی؟", style = MaterialTheme.typography.labelMedium)
        }
        AnimatedVisibility(open) { Text(s.meaning, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 24.dp)) }
    }
}

@Composable
fun MethodGuideScreen(vm: MainViewModel, onBack: () -> Unit) {
    SettingsPage("روش خوندن", onBack, subtitle = "هر فصل، قدم به قدم") {
        SectionCard(title = "اول فصل") { MethodGuide.chapterStart.forEachIndexed { i, s -> StepRow(s, i + 1) } }
        Spacer(Modifier.height(10.dp))
        SectionCard(title = "هر قسمت کوچک") { MethodGuide.perPart.forEachIndexed { i, s -> StepRow(s, i + 1) } }
        Spacer(Modifier.height(10.dp))
        SectionCard(title = "آخر فصل") { MethodGuide.chapterEnd.forEachIndexed { i, s -> StepRow(s, i + 1) } }
        Spacer(Modifier.height(10.dp))
        SectionCard(title = "یک نمونه") {
            Text(MethodGuide.example, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(6.dp))
            Text(MethodGuide.calm, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(10.dp))
        SectionCard(title = "درس‌های فقط نهایی") { Text(MethodGuide.general, style = MaterialTheme.typography.bodyMedium) }
    }
}

/** skippable 3-card first-run walkthrough; shown once, then the flag is set */
@Composable
fun MethodWalkthrough(vm: MainViewModel) {
    val a by vm.appPrefs.collectAsState()
    val app = a ?: return
    if (MethodGuide.FLAG_SEEN in app.flags) return
    val done: () -> Unit = { vm.updateApp { it.copy(flags = it.flags + MethodGuide.FLAG_SEEN) }; Unit }
    val pager = rememberPagerState { MethodGuide.cards.size }
    val scope = rememberCoroutineScope()
    Dialog(onDismissRequest = done) {
        Surface(Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh) {
            Column(Modifier.padding(20.dp)) {
                HorizontalPager(pager, Modifier.height(150.dp)) { p ->
                    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
                        Text(MethodGuide.cards[p].second, style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(8.dp))
                        Text(MethodGuide.cards[p].first, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = done) { Text("رد کردن") }
                    Button(onClick = { if (pager.currentPage == MethodGuide.cards.size - 1) done() else scope.launch { pager.animateScrollToPage(pager.currentPage + 1) } }) {
                        Text(if (pager.currentPage == MethodGuide.cards.size - 1) "شروع" else "بعدی")
                    }
                }
            }
        }
    }
}
