package ir.konkur.planner.ui.screens

import android.widget.FrameLayout
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import ir.konkur.planner.ui.components.PlannerText as Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.konkur.engine.Fa
import ir.konkur.engine.GuardRules
import ir.konkur.engine.ReviewLevels
import ir.konkur.engine.ToneMode
import ir.konkur.planner.data.AppPrefs
import ir.konkur.planner.focus.GuardStore
import ir.konkur.planner.notify.*
import ir.konkur.planner.ui.MainViewModel
import ir.konkur.planner.ui.components.AutoText
import ir.konkur.planner.ui.components.SectionCard
import ir.konkur.planner.ui.components.SwitchRow

/**
 * v7 settings in one place: notification look (alignment + 28 styles with a live preview of the real notification
 * views), message tone, how many reviews, and the distraction blocker / «قفل سخت».
 */
@Composable
fun V7SettingsScreen(vm: MainViewModel, onBack: () -> Unit, go: (String) -> Unit) {
    val app0 by vm.appPrefs.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val app = app0 ?: return
    SettingsPage("اعلان، لحن، مرور و قفل", onBack, subtitle = "تنظیم‌های نسخه‌ی ۷") {
        V7SettingsContent(app, settings.reviewLevel,
            onApp = { f -> vm.updateApp(f) },
            onReviewLevel = { lv -> vm.saveSettings(settings.copy(reviewLevel = lv)) },
            go = go)
    }
}

/** for the screenshot test: the content with a sample «قفل سخت» state */
@Composable
fun V7SettingsContent0(scope: ColumnScope, app: AppPrefs, now: Long) = with(scope) {
    V7SettingsContent(app, "high", {}, {}, {}, guardState = GuardRules.State(hard = true), now = now)
}

/** the content without the view model (also rendered by the screenshot test) */
@Composable
fun ColumnScope.V7SettingsContent(app: AppPrefs, reviewLevel: String, onApp: ((AppPrefs) -> AppPrefs) -> Unit, onReviewLevel: (String) -> Unit,
                                  go: (String) -> Unit, guardState: GuardRules.State? = null, now: Long = System.currentTimeMillis()) {
    val ctx = LocalContext.current
    val v7 = app.v7
    fun v7(f: (ir.konkur.planner.data.V7Prefs) -> ir.konkur.planner.data.V7Prefs) = onApp { it.copy(v7 = f(it.v7)) }
    val dim = MaterialTheme.colorScheme.onSurfaceVariant

    /* ---------- notification look ---------- */
    SectionCard(title = "ظاهر اعلان‌ها", icon = Icons.Filled.Notifications) {
        Text("چینش متن", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextAlign.entries.forEach { a -> FilterChip(TextAlign.of(v7.textAlign) == a, { v7 { it.copy(textAlign = a.id) } }, { AutoText(a.fa, singleLine = true) }) }
        }
        Spacer(Modifier.height(10.dp))
        val st = NotifStyles.of(v7.notifStyle)
        Text("سبک · ${st.fa}", style = MaterialTheme.typography.titleSmall)
        Text("پیش‌نمایش همون اعلانیه که روی گوشی میاد", style = MaterialTheme.typography.bodySmall, color = dim)
        NotifPreview(st.id, TextAlign.of(v7.textAlign), now)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            NotifStyles.ALL.forEach { s -> FilterChip(s.id == st.id, { v7 { it.copy(notifStyle = s.id) } }, { AutoText(s.fa, singleLine = true) }) }
        }
    }
    Spacer(Modifier.height(10.dp))

    /* ---------- tone ---------- */
    SectionCard(title = "لحن پیام‌ها", icon = Icons.Filled.RecordVoiceOver) {
        Text("بعد از «نخواندم» یا وقتی وسط درس سراغ برنامه‌ی بسته می‌ری", style = MaterialTheme.typography.bodySmall, color = dim)
        val mode = runCatching { ToneMode.valueOf(v7.tone) }.getOrDefault(ToneMode.CALM)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ToneMode.entries.forEach { m -> FilterChip(mode == m, { v7 { it.copy(tone = m.name) } }, { AutoText(m.fa, singleLine = true) }) }
        }
        Text(when (mode) {
            ToneMode.CALM -> "مهربون و آروم؛ پیش‌فرض"
            ToneMode.SERIOUS -> "کوتاه و جدی، بدون تعارف"
            ToneMode.HARSH -> "رک و بی‌تعارف: روزهای مونده تا کنکور، دقیقه‌هایی که امروز و این هفته رفت، و حرف خودت. هیچ‌وقت توهین نمی‌کنه؛ اگه دو روز پشت هم سخت گذشت، یه بار آروم حالت رو می‌پرسه."
        }, style = MaterialTheme.typography.bodySmall)
        if (mode == ToneMode.HARSH) {
            Text("چرا می‌خوای قبول بشی؟", style = MaterialTheme.typography.labelLarge)
            OutlinedTextField(v7.myWhy, { t -> v7 { it.copy(myWhy = t.take(80)) } }, Modifier.fillMaxWidth(), singleLine = true)
            Text("برای کی؟", style = MaterialTheme.typography.labelLarge)
            OutlinedTextField(v7.myWho, { t -> v7 { it.copy(myWho = t.take(40)) } }, Modifier.fillMaxWidth(), singleLine = true)
        }
    }
    Spacer(Modifier.height(10.dp))

    /* ---------- reviews ---------- */
    SectionCard(title = "تعداد مرور", icon = Icons.Filled.Replay) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ReviewLevels.LEVELS.forEach { (id, fa) -> FilterChip(reviewLevel == id, { onReviewLevel(id) }, { AutoText(fa, singleLine = true) }) }
        }
        val days = ReviewLevels.offsets(reviewLevel, 120).filter { it > 0 }.joinToString("، ") { Fa.digits(it) }
        Text("روزهای مرور بعد از خوندن: $days" + if (reviewLevel == "normal") "" else " و بعد هر ${Fa.digits(if (reviewLevel == "very_high") 30 else 45)} روز تا کنکور",
            style = MaterialTheme.typography.bodySmall)
        Text("مرورها کوتاهن: اول ۳ نکته از حفظ بنویس، بعد چک کن؛ مرورهای بعدی با ۱۰ تست", style = MaterialTheme.typography.bodySmall, color = dim)
    }
    Spacer(Modifier.height(10.dp))

    /* ---------- blocker ---------- */
    var gs by remember { mutableStateOf(guardState ?: GuardStore.state(ctx)) }
    fun save(n: GuardRules.State) { gs = n; if (guardState == null) GuardStore.save(ctx, n) }
    SectionCard(title = "قفل تمرکز", icon = Icons.Filled.Shield) {
        SwitchRow("بستن برنامه‌های حواس‌پرت وسط جلسه", if (gs.hard && gs.pending.any { it.kind == "off" }) "خاموش شدن ۲۴ ساعت بعد، بیرون از جلسه" else "استراحت‌ها آزاده؛ تماس، پیامک و ساعت همیشه باز", gs.enabled) {
            save(GuardRules.setEnabled(gs, it, System.currentTimeMillis()))
        }
        SwitchRow("قفل سخت", if (gs.hard && gs.pending.any { it.kind == "hard_off" }) "خاموش شدن ۲۴ ساعت بعد، بیرون از جلسه"
            else "وسط جلسه راه خروج نداره؛ سایت‌ها و تنظیمات مربوط هم بسته می‌شن", gs.hard) {
            save(GuardRules.setHard(gs, it, System.currentTimeMillis()))
        }
        Text(if (gs.hard) "خاموش کردن یا کم کردن فهرست فقط ۲۴ ساعت بعد اعمال می‌شه، و هیچ‌وقت وسط جلسه"
             else "۵ دقیقه آزاد: روزی ${Fa.digits(gs.freePassPerDay)} بار · خروج با ۳۰ ثانیه نگه داشتن", style = MaterialTheme.typography.bodySmall, color = dim)
        val stat = GuardStore.stat(ctx, GuardStore.today())
        Text(GuardRules.reportLine(stat), style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(6.dp))
        Text("برنامه‌های بسته", style = MaterialTheme.typography.titleSmall)
        gs.apps.take(if (guardState != null) 6 else gs.apps.size).forEach { pkg ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(appLabel(ctx, pkg), style = MaterialTheme.typography.bodyMedium)
                    // several packages share a name (X, Telegram variants): the id tells them apart
                    CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr) {
                        Text(pkg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.End)
                    }
                }
                IconButton({ save(GuardRules.editList(gs, gs.apps - pkg, gs.domains, System.currentTimeMillis())) }) { Icon(Icons.Filled.Close, "برداشتن") }
            }
        }
        var add by remember { mutableStateOf("") }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(add, { add = it.trim() }, Modifier.weight(1f), placeholder = { Text("بسته‌ی برنامه یا سایت") }, singleLine = true,
                keyboardOptions = KeyboardOptions(autoCorrect = false))
            IconButton({
                if (add.isNotBlank()) {
                    save(if (add.contains('.') && !add.contains("..") && add.count { it == '.' } <= 2 && !add.startsWith("com.") && !add.startsWith("org."))
                        GuardRules.editList(gs, gs.apps, gs.domains + add.lowercase(), System.currentTimeMillis())
                    else GuardRules.editList(gs, gs.apps + add, gs.domains, System.currentTimeMillis())); add = ""
                }
            }) { Icon(Icons.Filled.Add, "افزودن") }
        }
        Text("سایت‌ها: " + gs.domains.take(6).joinToString("، ") + if (gs.domains.size > 6) " و ${Fa.digits(gs.domains.size - 6)} سایت دیگه" else "",
            style = MaterialTheme.typography.bodySmall, color = dim)
        TextButton({ go("permissions") }) { Text("اجازه‌ی دسترس‌پذیری و راهنمای سامسونگ") }
    }
    Spacer(Modifier.height(10.dp))
    SectionCard(title = "بیداری و خواب", icon = Icons.Filled.Alarm) {
        TextButton({ go("wake_bed") }) { Text("زنگ بیداری و اعلان خواب · آرام یا شدید") }
    }
}

private fun appLabel(ctx: android.content.Context, pkg: String): String = runCatching {
    ctx.packageManager.getApplicationLabel(ctx.packageManager.getApplicationInfo(pkg, 0)).toString()
}.getOrNull() ?: when {
    pkg.contains("instagram") -> "اینستاگرام"; pkg.contains("twitter") -> "ایکس"; pkg.contains("telegram") || pkg.contains("gram") -> "تلگرام"
    pkg.contains("openai") -> "چت‌جی‌پی‌تی"; pkg.contains("bard") || pkg.contains("gemini") -> "جمینای"; else -> pkg
}

/** the real notification views (RemoteViews of the chosen style) as a live preview */
@Composable
fun NotifPreview(styleId: String, align: TextAlign, now: Long) {
    val ctx = LocalContext.current
    val card = remember(now) { NotifTexts.running("خواندن عربی یازدهم درس ۳", "درسنامه · صفحه ۲۸ تا ۳۰", "بعدی · تاریخ دهم درس ۴ · ۱۷:۲۵", "arabic", 0.42f, now + 26 * 60_000) }
    AndroidView(factory = { PhoneWidthFrame(it) }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), update = { frame ->
        frame.removeAllViews()
        runCatching {
            val s = NotifRender.spec(card, styleId, align, ir.konkur.planner.ui.theme.subjectArgb(card.subject), 0xFF5B6CF0.toInt())
            val rv = NotifRender.fill(ctx, NotifRender.big(s.style.family, align), s, true, { null }, now)
            frame.addView(rv.apply(ctx, frame))
        }
    })
}

/** v7 «همه‌ی درس‌ها»: each lesson, read or not, and its next review day; «مرورهای امروز» on top */
@Composable
fun AllLessonsScreen(onBack: () -> Unit, rows0: List<ir.konkur.planner.data.LessonIndex.Row>? = null, today0: Long? = null,
                     subjectName: ((String) -> String)? = null) {
    val repo = remember { runCatching { ir.konkur.planner.KonkurApp.repo }.getOrNull() }
    val today = today0 ?: repo?.today() ?: java.time.LocalDate.now().toEpochDay()
    var rows by remember { mutableStateOf(rows0) }
    var todayList by remember { mutableStateOf<List<String>?>(null) }
    LaunchedEffect(Unit) {
        if (rows == null && repo != null) kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            val bs = repo.db.blocks().range(today - 400, today + 400).map { ir.konkur.planner.data.LessonIndex.B(it.epochDay, it.status, repo.portions(it)) }
            rows = ir.konkur.planner.data.LessonIndex.build(bs, today)
            todayList = ir.konkur.planner.data.LessonIndex.todayReviews(bs, today)
        }
    }
    val dim = MaterialTheme.colorScheme.onSurfaceVariant
    fun subj(id: String) = ir.konkur.planner.data.SubjectFa.name(id, subjectName?.invoke(id) ?: runCatching { repo?.subjectTitle(id) }.getOrNull())
    SettingsPage("همه‌ی درس‌ها", onBack, subtitle = "خوندن و مرور بعدی هر درس") {
        val r = rows
        if (r == null) { Text("در حال آماده‌سازی…", color = dim); return@SettingsPage }
        // v12: the review blocks of TODAY's plan (same source as the today screen), not a separate formula
        val td = todayList ?: ir.konkur.planner.data.LessonIndex.today(r, today).map { "مرور ${it.title}" }
        SectionCard(title = "مرورهای امروز", icon = Icons.Filled.Replay) {
            if (td.isEmpty()) Text("امروز مروری نداری", color = dim)
            td.forEach { Text(ir.konkur.planner.data.Titles.unparen(it), style = MaterialTheme.typography.bodyMedium) }
        }
        Spacer(Modifier.height(10.dp))
        r.groupBy { it.subjectId }.forEach { (sid, list) ->
            SectionCard(title = subj(sid)) {
                list.forEach { l ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (l.read) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked, null,
                            tint = if (l.read) MaterialTheme.colorScheme.primary else dim, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text(l.title, style = MaterialTheme.typography.bodyMedium)
                            fun day(d: Long) = if (d == today) "امروز" else Fa.date(d, withYear = false)
                            Text(when (l.state) {
                                ir.konkur.planner.data.LessonIndex.State.READ -> l.nextReview?.let { "مرور بعدی (R${Fa.digits(l.stage)}): " + day(it) } ?: "همه‌ی مرورها انجام شد"
                                ir.konkur.planner.data.LessonIndex.State.PARTIAL -> l.nextRead?.let { "ادامه: " + day(it) } ?: "نیمه‌خونده؛ ادامه هنوز برنامه‌ریزی نشده"
                                else -> l.nextRead?.let { "خواندن: " + day(it) } ?: "هنوز برنامه‌ریزی نشده"
                            }, style = MaterialTheme.typography.labelMedium, color = dim)
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

/**
 * The preview lays the notification out at a phone shade's width (380dp) and scales it down to the settings card,
 * so line 1 is cut exactly where it would be cut in the shade, not earlier because the settings card is narrower.
 */
class PhoneWidthFrame(ctx: android.content.Context) : FrameLayout(ctx) {
    private val shadeW = (380 * ctx.resources.displayMetrics.density).toInt()
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec)
        val c = if (childCount > 0) getChildAt(0) else null
        if (c == null || w <= 0) { super.onMeasure(widthMeasureSpec, heightMeasureSpec); return }
        c.measure(MeasureSpec.makeMeasureSpec(shadeW, MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED))
        val k = minOf(1f, w.toFloat() / shadeW)
        c.pivotX = 0f; c.pivotY = 0f; c.scaleX = k; c.scaleY = k
        setMeasuredDimension(w, (c.measuredHeight * k).toInt())
    }
    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        val c = if (childCount > 0) getChildAt(0) else return
        val k = c.scaleX
        val left = ((r - l) - shadeW * k).toInt().coerceAtLeast(0) / 2
        c.layout(left, 0, left + shadeW, c.measuredHeight)
    }
}
