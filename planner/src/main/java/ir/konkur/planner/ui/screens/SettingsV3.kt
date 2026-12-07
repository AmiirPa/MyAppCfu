package ir.konkur.planner.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import ir.konkur.planner.island.Island
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.konkur.engine.*
import ir.konkur.planner.data.*
import ir.konkur.planner.notify.AlarmScheduler
import ir.konkur.planner.notify.BlockNotifs
import ir.konkur.planner.notify.Notifications
import ir.konkur.planner.notify.Sounds
import ir.konkur.planner.ui.MainViewModel
import ir.konkur.planner.ui.components.*
import ir.konkur.planner.ui.theme.Accents
import ir.konkur.planner.ui.theme.LocalK
import ir.konkur.planner.ui.theme.subjectColor
import kotlinx.coroutines.launch

/* ======================= notifications & sounds ======================= */

@Composable
fun NotificationSettingsScreen(vm: MainViewModel, onBack: () -> Unit, go: (String) -> Unit) {
    val appS by vm.appPrefs.collectAsStateWithLifecycle()
    val a = appS ?: return
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var exact by remember { mutableStateOf(AlarmScheduler.canExact(ctx)) }
    var explain by remember { mutableStateOf(false) }
    var pickMorning by remember { mutableStateOf(false) }
    var pickNight by remember { mutableStateOf(false) }
    val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycle) {
        val obs = androidx.lifecycle.LifecycleEventObserver { _, e -> if (e == androidx.lifecycle.Lifecycle.Event.ON_RESUME) exact = AlarmScheduler.canExact(ctx) }
        lifecycle.lifecycle.addObserver(obs); onDispose { lifecycle.lifecycle.removeObserver(obs) }
    }
    SettingsPage("اعلان و زنگ", onBack) {
        SectionCard(title = "اعلان جلسه‌ها", icon = Icons.Filled.NotificationsActive) {
            SwitchRow("شروع هر جلسه", "با دکمه‌ی شروع زمان‌سنج", a.notificationsEnabled) { on -> vm.updateApp { it.copy(notificationsEnabled = on) } }
            SwitchRow("پایان جلسه و استراحت", "خواندم / ناقص / نخواندم از همان اعلان", a.notifyBreaks) { on -> vm.updateApp { it.copy(notifyBreaks = on) } }
            SwitchRow("اعلان ثابت", "جلسه‌ی فعلی و بعدی با زمان‌سنج زنده", a.ongoingNotification) { on -> vm.updateApp { it.copy(ongoingNotification = on) } }
            Stepper("یادآوری قبل از شروع", a.notifyBefore, 0..30, 5, { if (it == 0) "خاموش" else "${Fa.digits(it)} دقیقه" }) { v -> vm.updateApp { it.copy(notifyBefore = v) } }
            Text("هر جلسه را جداگانه با زنگوله‌ی روی کارتش خاموش یا روشن کن.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            TextButton({ go("style_n") }) { Icon(Icons.Filled.TextFields, null); Spacer(Modifier.width(6.dp)); AutoText("فونت، چینش و رنگ اعلان‌ها") }
        }
        Spacer(Modifier.height(12.dp))
        LiveIslandSettings()
        Spacer(Modifier.height(12.dp))
        SectionCard(title = "برنامه‌ی صبح و شب", icon = Icons.Filled.WbSunny) {
            SwitchRow("یادآوری صبح", "برنامه‌ی امروز، ${if (a.morningMinute < 0) "خودکار بعد از بیدار شدن" else "ساعت ${Fa.clock(a.morningMinute)}"}", a.morningEnabled) { on -> vm.updateApp { it.copy(morningEnabled = on) } }
            if (a.morningEnabled) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(a.morningMinute < 0, { vm.updateApp { it.copy(morningMinute = -1) } }, { AutoText("خودکار", singleLine = true) }, Modifier.weight(1f))
                FilterChip(a.morningMinute >= 0, { pickMorning = true }, { AutoText(if (a.morningMinute >= 0) Fa.clock(a.morningMinute) else "ساعت دلخواه", singleLine = true) }, Modifier.weight(1f))
            }
            SwitchRow("یادآوری شب", "برنامه‌ی فردا ساعت ${Fa.clock(a.nightMinute)}؛ تعطیلی فردا را هم خبر می‌دهد", a.nightEnabled) { on -> vm.updateApp { it.copy(nightEnabled = on) } }
            if (a.nightEnabled) TextButton({ pickNight = true }) { AutoText("تغییر ساعت یادآوری شب") }
            SwitchRow("سؤال‌های یک‌لمسی", "فقط وقتی لازم است، مثل «فردا مدرسه می‌روی؟»", a.checkins) { on -> vm.updateApp { it.copy(checkins = on) } }
            SwitchRow("یادآوری مرورها", null, a.notifyReviews) { on -> vm.updateApp { it.copy(notifyReviews = on) } }
        }
        Spacer(Modifier.height(12.dp))
        SectionCard(title = "صدا و لرزش", icon = Icons.Filled.MusicNote) {
            SwitchRow("صدای ملایم", "هر نوع اعلان صدای خودش را دارد", a.softSound) { on -> vm.updateApp { it.copy(softSound = on) } }
            if (a.softSound) {
                ToneRow("شروع جلسه", a.soundStudy, a.volStudy, { t -> vm.updateApp { it.copy(soundStudy = t) } }, { v -> vm.updateApp { it.copy(volStudy = v) } })
                ToneRow("استراحت", a.soundBreak, a.volBreak, { t -> vm.updateApp { it.copy(soundBreak = t) } }, { v -> vm.updateApp { it.copy(volBreak = v) } })
                ToneRow("پایان روز", a.soundEnd, a.volEnd, { t -> vm.updateApp { it.copy(soundEnd = t) } }, { v -> vm.updateApp { it.copy(volEnd = v) } })
                ToneRow("یادآوری‌ها", a.soundOther, a.volOther, { t -> vm.updateApp { it.copy(soundOther = t) } }, { v -> vm.updateApp { it.copy(volOther = v) } })
                SwitchRow("حتی در حالت بی‌صدا", "پخش از کانال زنگ هشدار", a.soundStream == "alarm") { on -> vm.updateApp { it.copy(soundStream = if (on) "alarm" else "notification") } }
            }
            SwitchRow("لرزش", null, a.softVibrate) { on -> vm.updateApp { it.copy(softVibrate = on) } }
            if (a.softVibrate) ChoiceChips(Sounds.VIBRATIONS.map { it.first }.filter { it != "none" }, a.vibration, { id -> Sounds.VIBRATIONS.first { it.first == id }.second }) { v ->
                vm.updateApp { it.copy(vibration = v) }; Sounds.vibrate(ctx, v)
            }
        }
        Spacer(Modifier.height(12.dp))
        SectionCard(title = "هشدار پیگیر", icon = Icons.Filled.Repeat) {
            SwitchRow("تا وقتی جواب ندادم تکرار شود", "خاموش: فقط یک بار", a.insistent) { on -> vm.updateApp { it.copy(insistent = on) } }
            if (a.insistent) {
                Stepper("فاصله‌ی تکرار", a.insistSeconds, 30..600, 30, { if (it < 60) "${Fa.digits(it)} ثانیه" else Fa.duration(it / 60) }) { v -> vm.updateApp { it.copy(insistSeconds = v) } }
                Stepper("حداکثر تکرار", a.insistMax, 1..20, 1, { "${Fa.digits(it)} بار" }) { v -> vm.updateApp { it.copy(insistMax = v) } }
            }
            SwitchRow("زنگ قوی تمام‌صفحه", "مثل ساعت زنگ‌دار", a.alarmMode == "strong") { on -> vm.updateApp { it.copy(alarmMode = if (on) "strong" else "soft") } }
        }
        Spacer(Modifier.height(12.dp))
        SectionCard(title = "آیه، حدیث و جمله‌ی انگیزشی", icon = Icons.Filled.FormatQuote) {
            SwitchRow("اعلان دوره‌ای", "هر بار یک مورد تازه، بدون تکرار", a.quoteNotify) { on -> vm.updateApp { it.copy(quoteNotify = on) } }
            AutoText("نوع", style = MaterialTheme.typography.labelLarge)
            ChoiceChips(Quotes.FILTERS.map { it.first }, a.quoteFilter, { id -> Quotes.FILTERS.first { it.first == id }.second }) { f -> vm.updateApp { it.copy(quoteFilter = f) } }
            AutoText("یا ترکیب دلخواه", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 8.dp))
            val chosen = if (a.quoteFilter.startsWith("set:")) a.quoteFilter.removePrefix("set:").split(',').toSet() else emptySet()
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Quotes.TYPES.forEach { (t, label) ->
                    FilterChip(t in chosen, {
                        val n = if (t in chosen) chosen - t else chosen + t
                        vm.updateApp { it.copy(quoteFilter = if (n.isEmpty()) "random" else "set:" + n.sorted().joinToString(",")) }
                    }, { AutoText(label, singleLine = true) }, shape = RoundedCornerShape(12.dp))
                }
            }
            if (a.quoteNotify) {
                Stepper("هر چند وقت", a.quoteEveryMinutes, 30..720, 30, { Fa.duration(it) }) { v -> vm.updateApp { it.copy(quoteEveryMinutes = v) } }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TimeField("از ساعت", a.quoteFrom, Modifier.weight(1f)) { v -> vm.updateApp { it.copy(quoteFrom = v) } }
                    TimeField("تا ساعت", a.quoteTo, Modifier.weight(1f)) { v -> vm.updateApp { it.copy(quoteTo = v) } }
                }
            }
            SwitchRow("متن عربی", "منبع همیشه نمایش داده می‌شود", a.quoteArabic) { on -> vm.updateApp { it.copy(quoteArabic = on) } }
        }
        Spacer(Modifier.height(12.dp))
        SectionCard(title = "آزمایش", icon = Icons.Filled.PlayCircle) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton({ scope.launch { vm.testNotification("start") } }, Modifier.weight(1f)) { AutoText("شروع") }
                FilledTonalButton({ scope.launch { vm.testNotification("end") } }, Modifier.weight(1f)) { AutoText("پایان") }
                FilledTonalButton({ scope.launch { vm.testNotification("quote") } }, Modifier.weight(1f)) { AutoText("جمله") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                FilledTonalButton({ scope.launch { vm.testNotification("running") } }, Modifier.weight(1f)) { AutoText("در حال مطالعه") }
                OutlinedButton({ go("permissions") }, Modifier.weight(1f)) { AutoText("بررسی اجازه‌ها") }
            }
        }
        Spacer(Modifier.height(12.dp))
        SectionCard(title = "کدام اعلان‌ها بیاید", icon = Icons.Filled.Tune) {
            ir.konkur.planner.art.Fields.notifTitles.forEach { (k, t) ->
                SwitchRow(t, null, "n:off:$k" !in a.flags) { on -> vm.updateApp { it.copy(flags = if (on) it.flags - "n:off:$k" else it.flags + "n:off:$k") } }
            }
            SwitchRow("اعلان هشدار عقب‌افتادگی", "کارت آن در خانه همیشه هست", a.backlogNotify) { on -> vm.updateApp { it.copy(backlogNotify = on) } }
            SwitchRow("گزارش روزانه", "شب، خلاصه‌ی امروز", a.dailyReport) { on -> vm.updateApp { it.copy(dailyReport = on) } }
            SwitchRow("گزارش هفتگی", "جمعه شب", a.weeklyReport) { on -> vm.updateApp { it.copy(weeklyReport = on) } }
            SwitchRow("اعلان با طرح ویژه", "خاموش: اعلان ساده‌ی خود گوشی", a.richNotifications) { on -> vm.updateApp { it.copy(richNotifications = on) } }
            OutlinedButton({ go("style_n") }, Modifier.fillMaxWidth()) { AutoText("فونت، چینش و محتوای هر اعلان") }
        }
        Spacer(Modifier.height(12.dp))
        SectionCard(title = "زنگ دقیق سر وقت", icon = Icons.Filled.Alarm) {
            Text(if (exact) "اجازه‌ی زنگ دقیق داده شده؛ اعلان‌ها سر دقیقه می‌آیند." else "اجازه‌ی «زنگ و یادآوری دقیق» را بده تا اعلان‌ها سر دقیقه برسند.",
                color = if (exact) LocalK.current.success else MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            if (!exact && Build.VERSION.SDK_INT >= 31) Button({ explain = true }) { AutoText("دادن اجازه") }
            if (Build.VERSION.SDK_INT >= 34 && !Notifications.canUseFullScreen(ctx)) TextButton({
                runCatching { ctx.startActivity(Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, Uri.parse("package:${ctx.packageName}"))) }
            }) { AutoText("اجازه‌ی نمایش تمام‌صفحه") }
            TextButton({ runCatching { ctx.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) } }) { AutoText("خارج کردن از بهینه‌سازی باتری") }
        }
    }
    if (explain) PermissionExplainDialog("زنگ دقیق",
        "برای اینکه «الان شروع …» دقیقاً سر ساعت جلسه بیاید، کلید کنار «برنامه‌ریز کنکور» را در صفحه‌ی بعد روشن کن و برگرد.",
        onConfirm = { runCatching { ctx.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${ctx.packageName}"))) } }, onDismiss = { explain = false })
    if (pickMorning) TimePickerDialog("یادآوری صبح", if (a.morningMinute >= 0) a.morningMinute else 6 * 60, { pickMorning = false }) { v -> pickMorning = false; vm.updateApp { it.copy(morningMinute = v) } }
    if (pickNight) TimePickerDialog("یادآوری شب", a.nightMinute, { pickNight = false }) { v -> pickNight = false; vm.updateApp { it.copy(nightMinute = v) } }
}

@Composable
private fun ToneRow(label: String, tone: String, vol: Int, onTone: (String) -> Unit, onVol: (Int) -> Unit) {
    val ctx = LocalContext.current
    var open by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.surfaceContainerHigh).padding(10.dp).animateContentSize()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).tap { open = !open }) {
                AutoText(label, style = MaterialTheme.typography.titleSmall)
                AutoText(Sounds.TONES.firstOrNull { it.first == tone }?.second ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton({ Sounds.play(ctx, tone, vol) }) { Icon(Icons.Filled.PlayArrow, "پخش") }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.VolumeDown, null, Modifier.size(18.dp))
            Slider(vol.toFloat(), { onVol(it.toInt()) }, Modifier.weight(1f), valueRange = 0f..100f, onValueChangeFinished = { Sounds.play(ctx, tone, vol) })
            AutoText(ir.konkur.planner.ui.components.Pct.of(vol / 100.0), Modifier.width(44.dp), style = MaterialTheme.typography.labelMedium)
        }
        if (open) ChoiceChips(Sounds.TONES.map { it.first }, tone, { id -> Sounds.TONES.first { it.first == id }.second }) { t -> onTone(t); Sounds.play(ctx, t, vol) }
    }
}

/* ======================= appearance ======================= */

@Composable
fun AppearanceScreen(vm: MainViewModel, onBack: () -> Unit) {
    val appS by vm.appPrefs.collectAsStateWithLifecycle()
    val a = appS ?: return
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { vm.importFont(it, it.lastPathSegment?.substringAfterLast('/')) }
    }
    var colorFor by remember { mutableStateOf<String?>(null) }
    SettingsPage("ظاهر برنامه", onBack) {
        SubjectColorsSection(vm, a)
        Spacer(Modifier.height(12.dp))
        KCard(Modifier.fillMaxWidth(), gradient = true) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppLogo(60.dp); Spacer(Modifier.width(14.dp))
                Column { AutoText("پیش‌نمایش", style = MaterialTheme.typography.titleLarge); AutoText("رنگ‌ها همین حالا عوض می‌شوند", style = MaterialTheme.typography.bodySmall) }
            }
        }
        Spacer(Modifier.height(12.dp))
        SectionCard(title = "رنگ‌ها از والپیپر", icon = Icons.Filled.AutoAwesome) {
            val supported = Build.VERSION.SDK_INT >= 31
            SwitchRow("رنگ‌ها از والپیپر گوشی", if (supported) "روشن: رنگ‌های سیستم؛ خاموش: رنگ اصلی دلخواه" else "نیاز به اندروید ۱۲ به بالا", a.dynamicColor && supported) { on ->
                if (supported) vm.updateApp { it.copy(dynamicColor = on) }
            }
        }
        Spacer(Modifier.height(12.dp))
        SectionCard(title = "تم", icon = Icons.Filled.DarkMode) {
            // v10: six themes as preview tiles (two colourful ones: «رنگارنگ» and «شفق»)
            ThemeTiles(a.theme, a.accent) { t -> vm.updateApp { it.copy(theme = t) } }
        }
        if (!a.dynamicColor || Build.VERSION.SDK_INT < 31) {
            Spacer(Modifier.height(12.dp))
            SectionCard(title = "رنگ اصلی", icon = Icons.Filled.ColorLens) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Accents.forEach { ac ->
                        // the whole item is clipped to a rounded shape: no square long-press highlight
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.tap(RoundedCornerShape(18.dp)) { vm.updateApp { it.copy(accent = ac.id) } }.padding(6.dp)) {
                            Box(Modifier.size(46.dp).clip(CircleShape).background(Brush.linearGradient(listOf(ac.c1, ac.c2))), contentAlignment = Alignment.Center) {
                                if (a.accent == ac.id) Icon(Icons.Filled.Check, null, tint = Color.White)
                            }
                            AutoText(ac.title, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        SectionCard(title = "رنگ وضعیت‌ها", icon = Icons.Filled.Circle) {
            listOf("done" to "کامل خواندم", "partial" to "ناقص", "missed" to "نخواندم", "running" to "در حال اجرا", "tested" to "تست زدم", "untested" to "تست نزدم").forEach { (k, t) ->
                Row(Modifier.fillMaxWidth().tap { colorFor = k }.padding(vertical = 8.dp, horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(26.dp).clip(CircleShape).background(Color(a.status(k))))
                    Spacer(Modifier.width(12.dp))
                    AutoText(t, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                    StatusPill(t, Color(a.status(k)))
                }
            }
            TextButton({ vm.updateApp { it.copy(statusColors = AppPrefs.DEFAULT_STATUS) } }) { AutoText("رنگ‌های پیش‌فرض") }
        }
        Spacer(Modifier.height(12.dp))
        SectionCard(title = "فونت", icon = Icons.Filled.FontDownload) {
            // v9: each font chip is drawn in its own font
            FontChips(if (a.customFontPath != null) null else a.appFont) { f -> vm.resetFont(); vm.updateApp { it.copy(appFont = f) } }
            Spacer(Modifier.height(10.dp))
            AutoText("اعداد", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(4.dp))
            DigitsChoice(a.englishDigits) { e -> vm.updateApp { it.copy(englishDigits = e) } }
            AutoText(DIGITS_HINT, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton({ picker.launch(arrayOf("font/ttf", "font/otf", "application/x-font-ttf", "application/octet-stream", "*/*")) }, Modifier.weight(1f)) { AutoText("فایل فونت خودم") }
                if (a.customFontPath != null) TextButton({ vm.resetFont() }) { AutoText("حذف فونت") }
            }
            a.customFontName?.let { AutoText("فعلی: $it", style = MaterialTheme.typography.bodySmall) }
            AutoText("اندازه‌ی نوشته: ${ir.konkur.planner.ui.components.Pct.of(a.fontScale.toDouble())}", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 8.dp))
            Slider(a.fontScale, { v -> vm.updateApp { it.copy(fontScale = (Math.round(v * 20) / 20f)) } }, valueRange = 0.85f..1.35f, steps = 9)
        }
        Spacer(Modifier.height(12.dp))
        SectionCard(title = "نمای برنامه و ثبت", icon = Icons.Filled.ViewQuilt) {
            // v10: dialogs / sheets that open by themselves (plan-change summary, «ثبت مشکوک», permission ask, result messages)
            SwitchRow("پنجره‌های بازشو", "پنجره‌هایی که خودشان باز می‌شوند؛ خاموش: کارت در خانه به جایش", ir.konkur.planner.data.AutoPopups.enabled(a)) { on ->
                vm.updateApp { ir.konkur.planner.data.AutoPopups.set(it, on) } }
            // v15.1: also flipped by the small icon on the «برنامه‌ی امروز» header of Today
            SwitchRow("نمای فشرده‌ی برنامه‌ی امروز", "هر جلسه یک خط؛ خاموش: ردیف‌های کامل با توضیح", a.compactToday) { on -> vm.updateApp { it.copy(compactToday = on) } }
            Spacer(Modifier.height(6.dp))
            ChoiceChips(listOf("list", "table", "vtimeline", "htimeline", "week"), a.planView,
                { when (it) { "list" -> "لیستی"; "table" -> "جدولی"; "vtimeline" -> "عمودی"; "htimeline" -> "افقی"; else -> "هفتگی" } }) { v -> vm.updateApp { it.copy(planView = v) } }
            Spacer(Modifier.height(6.dp))
            Segmented(listOf("quick", "detailed"), a.logMode, { if (it == "quick") "ثبت سریع" else "ثبت با جزئیات" }) { v -> vm.updateApp { it.copy(logMode = v) } }
            Spacer(Modifier.height(6.dp))
            Segmented(listOf("keypad", "keyboard"), a.numberInput, { if (it == "keypad") "کیبورد داخلی" else "کیبورد گوشی" }) { v -> vm.updateApp { it.copy(numberInput = v) } }
            Spacer(Modifier.height(6.dp))
            AutoText("ورق زدن بخش‌ها و روزها", style = MaterialTheme.typography.labelLarge)
            Segmented(listOf("rtl", "mirror"), if (a.swipeNatural) "rtl" else "mirror", { if (it == "rtl") "راست‌به‌چپ؛ بعدی سمت چپ" else "برعکس" }) { v -> vm.updateApp { it.copy(swipeNatural = v == "rtl") } }
        }
    }
    colorFor?.let { key ->
        AlertDialog(onDismissRequest = { colorFor = null }, title = { AutoText("رنگ «${when (key) { "done" -> "کامل"; "partial" -> "ناقص"; "missed" -> "نخواندم"; "running" -> "در حال اجرا"; "tested" -> "تست زدم"; else -> "تست نزدم" }}»") },
            text = {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    (SWATCHES + listOf(0xFF00897B, 0xFF43A047, 0xFFFFB300, 0xFFFB8C00, 0xFFD81B60, 0xFF8E24AA).map { it.toInt() }).distinct().forEach { c ->
                        Box(Modifier.size(40.dp).clip(CircleShape).background(Color(c)).border(if (a.status(key) == c) 3.dp else 1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                            .tap(CircleShape) { vm.updateApp { it.copy(statusColors = it.statusColors + (key to c)) }; colorFor = null })
                    }
                }
            }, confirmButton = { TextButton({ colorFor = null }) { AutoText("بستن") } })
    }
}

/* ======================= backup ======================= */

@Composable
fun BackupScreen(vm: MainViewModel, onBack: () -> Unit) {
    val appS by vm.appPrefs.collectAsStateWithLifecycle()
    val a = appS ?: return
    val ctx = LocalContext.current
    var confirmImport by remember { mutableStateOf<Uri?>(null) }
    var tick by remember { mutableIntStateOf(0) }
    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { it?.let(vm::exportTo) }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { confirmImport = it }
    val tree = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            runCatching { ctx.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION) }
            vm.updateApp { it.copy(backupTreeUri = uri.toString()) }
        }
    }
    var restore by remember { mutableStateOf<java.io.File?>(null) }
    val backups = remember(tick, vm.busy) { vm.repo.localBackups() }
    SettingsPage("پشتیبان", onBack) {
        KCard(Modifier.fillMaxWidth(), gradient = true) {
            AutoText(if (backups.isEmpty()) "هنوز پشتیبانی ساخته نشده" else "آخرین پشتیبان: ${Fa.dateWithWeekday(java.time.Instant.ofEpochMilli(backups.first().lastModified()).atZone(java.time.ZoneId.systemDefault()).toLocalDate().toEpochDay())}",
                style = MaterialTheme.typography.titleMedium)
            AutoText("${Fa.digits(backups.size)} نسخه‌ی خودکار داخل گوشی" + (if (a.backupTreeUri != null) " · کپی در پوشه‌ی انتخابی" else ""), style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(12.dp))
        SectionCard(title = "پشتیبان دستی", icon = Icons.Filled.ImportExport) {
            Text("همه‌ی تنظیمات، برنامه، ثبت‌ها و آمار در یک فایل.", style = MaterialTheme.typography.bodySmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button({ vm.backupNow(); tick++ }, Modifier.weight(1f)) { AutoText("همین حالا") }
                FilledTonalButton({ exporter.launch("konkur-backup-${java.time.LocalDate.now()}.json") }, Modifier.weight(1f)) { AutoText("ذخیره در فایل") }
                OutlinedButton({ importer.launch(arrayOf("application/json", "*/*")) }, Modifier.weight(1f)) { AutoText("بازیابی") }
            }
            // v6: share the newest backup (Telegram, Drive, …)
            val shareCtx = androidx.compose.ui.platform.LocalContext.current
            backups.firstOrNull()?.let { f ->
                AutoText("آخرین پشتیبان: " + (runCatching { Fa.date(java.time.LocalDate.parse(f.name.removePrefix("auto-").removeSuffix(".json")).toEpochDay()) }.getOrNull() ?: f.name), style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(top = 6.dp))
                OutlinedButton({
                    runCatching {
                        val uri = androidx.core.content.FileProvider.getUriForFile(shareCtx, ir.konkur.planner.PlannerNs.fileAuthority(shareCtx), f)
                        shareCtx.startActivity(android.content.Intent.createChooser(android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                            type = "application/json"; putExtra(android.content.Intent.EXTRA_STREAM, uri)
                            addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }, "فرستادن پشتیبان").addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
                    }
                }, Modifier.fillMaxWidth().padding(top = 4.dp)) { AutoText("فرستادن فایل پشتیبان") }
            }
        }
        Spacer(Modifier.height(12.dp))
        SectionCard(title = "پشتیبان خودکار", icon = Icons.Filled.Schedule) {
            SwitchRow("هر روز خودکار", "۷ نسخه‌ی آخر نگه داشته می‌شود", a.autoBackup) { on -> vm.updateApp { it.copy(autoBackup = on) } }
            SettingRow("کپی در پوشه", a.backupTreeUri?.let { Uri.parse(it).lastPathSegment } ?: "فقط داخل برنامه", Icons.Filled.Folder, onClick = { tree.launch(null) })
        }
        Spacer(Modifier.height(12.dp))
        SectionCard(title = "نسخه‌های موجود", icon = Icons.Filled.Restore) {
            if (backups.isEmpty()) Text("با «همین حالا» اولین پشتیبان را بساز.", style = MaterialTheme.typography.bodySmall)
            backups.forEach { f ->
                val day = java.time.Instant.ofEpochMilli(f.lastModified()).atZone(java.time.ZoneId.systemDefault())
                SettingRow(Fa.dateWithWeekday(day.toLocalDate().toEpochDay()), "ساعت ${Fa.clock(day.hour * 60 + day.minute)}، ${Fa.digits(f.length() / 1024)} کیلوبایت",
                    Icons.Filled.History, onClick = { restore = f })
            }
        }
    }
    confirmImport?.let { u -> AlertDialog({ confirmImport = null }, title = { AutoText("بازیابی") }, text = { Text("اطلاعات فعلی با این فایل جایگزین می‌شود.") },
        confirmButton = { Button({ vm.importFrom(u); confirmImport = null }) { AutoText("بازیابی") } }, dismissButton = { TextButton({ confirmImport = null }) { AutoText("انصراف") } }) }
    restore?.let { f -> AlertDialog({ restore = null }, title = { AutoText("بازیابی این نسخه") }, text = { Text("اطلاعات فعلی جایگزین می‌شود.") },
        confirmButton = { Button({ vm.restoreLocal(f); restore = null }) { AutoText("بازیابی") } }, dismissButton = { TextButton({ restore = null }) { AutoText("انصراف") } }) }
}

/* ======================= books & pages ======================= */

@Composable
fun BooksScreen(vm: MainViewModel, onBack: () -> Unit) {
    val uri = LocalUriHandler.current
    val k = LocalK.current
    val prog by vm.repo.db.progress().observeAll().collectAsStateWithLifecycle(emptyList())
    // v12: meta from the ViewModel and the page sums on Dispatchers.Default (both ran on the main thread when the screen opened)
    LaunchedEffect(vm.planVersion) { vm.loadMeta() }
    val meta by vm.meta.collectAsStateWithLifecycle()
    val done by produceState(emptyMap<String, Int>(), prog, meta) {
        val m = meta ?: return@produceState
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) { vm.pagesProgress(prog, m) }
    }      // lessonKey "bookId:n" → pages read
    var chart by remember { mutableStateOf("donut") }
    var query by remember { mutableStateOf("") }
    val books = vm.data.books.filter { b -> query.isBlank() || b.title.contains(query) }.sortedWith(compareBy({ it.subjectId }, { it.grade }))
    val totalPages = books.sumOf { b -> b.lessons.sumOf { l -> l.konkurPages.size.takeIf { it > 0 } ?: l.pages } }
    val readPages = books.sumOf { b -> b.lessons.sumOf { l -> done["${b.id}:${l.n}"] ?: 0 } }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 60.dp)) {
        item { ScreenHeader("کتاب‌ها و صفحات", "چه بخوانی، چه نخوانی، چقدر مانده", onBack) }
        item {
            KCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Segmented(listOf("donut", "bars", "subjects"), chart, { when (it) { "donut" -> "حلقه"; "bars" -> "میله‌ای"; else -> "درس‌ها" } }) { chart = it }
                Spacer(Modifier.height(12.dp))
                when (chart) {
                    "donut" -> Row(verticalAlignment = Alignment.CenterVertically) {
                        DonutChart(listOf(readPages.toFloat() to k.success, (totalPages - readPages).coerceAtLeast(0).toFloat() to MaterialTheme.colorScheme.surfaceContainerHighest), size = 140.dp) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                AutoText(ir.konkur.planner.ui.components.Pct.of(if (totalPages == 0) 0.0 else readPages.toDouble() / totalPages), style = MaterialTheme.typography.titleLarge)
                                AutoText("خوانده", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatTile("خوانده‌شده", "${Fa.digits(readPages)} صفحه", null, k.success)
                            StatTile("مانده", "${Fa.digits((totalPages - readPages).coerceAtLeast(0))} صفحه", null, k.warning)
                        }
                    }
                    "bars" -> {
                        val bySubj = books.groupBy { it.subjectId }
                        BarChart(bySubj.keys.map { vm.subjectTitle(it).take(8) }, listOf(
                            Series("خوانده", k.success, bySubj.values.map { bs -> bs.sumOf { b -> b.lessons.sumOf { l -> done["${b.id}:${l.n}"] ?: 0 } }.toFloat() }),
                            Series("مانده", MaterialTheme.colorScheme.outlineVariant, bySubj.values.map { bs -> bs.sumOf { b -> b.lessons.sumOf { l -> ((l.konkurPages.size.takeIf { it > 0 } ?: l.pages) - (done["${b.id}:${l.n}"] ?: 0)).coerceAtLeast(0) } }.toFloat() })
                        ), stacked = true)
                    }
                    else -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        books.groupBy { it.subjectId }.forEach { (sid, bs) ->
                            val t = bs.sumOf { b -> b.lessons.sumOf { l -> l.konkurPages.size.takeIf { it > 0 } ?: l.pages } }.coerceAtLeast(1)
                            val r = bs.sumOf { b -> b.lessons.sumOf { l -> done["${b.id}:${l.n}"] ?: 0 } }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AutoText(vm.subjectTitle(sid), Modifier.width(110.dp), style = MaterialTheme.typography.labelLarge)
                                SplitBar(r.toFloat() / t, subjectColor(sid), Modifier.weight(1f))
                                AutoText("${Fa.digits(r)}/${Fa.digits(t)}", Modifier.width(70.dp), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
        item {
            OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth().padding(16.dp), placeholder = { AutoText("جست‌وجوی کتاب") },
                leadingIcon = { Icon(Icons.Filled.Search, null) }, singleLine = true, shape = RoundedCornerShape(16.dp))
        }
        items(books, key = { it.id }) { b ->
            var open by remember { mutableStateOf(false) }
            val bTotal = b.lessons.sumOf { l -> l.konkurPages.size.takeIf { it > 0 } ?: l.pages }
            val bRead = b.lessons.sumOf { l -> done["${b.id}:${l.n}"] ?: 0 }
            KCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp).animateContentSize(), onClick = { open = !open }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(subjectColor(b.subjectId))); Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        AutoText(Fa.text(b.title), style = MaterialTheme.typography.titleMedium)
                        AutoText("پایه‌ی ${Fa.digits(b.grade)}، ${Fa.digits(b.lessons.size)} درس، ${Fa.digits(b.contentPages)} صفحه · برای کنکور ${Fa.digits(bTotal)} صفحه",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    AutoText(ir.konkur.planner.ui.components.Pct.of(if (bTotal == 0) 0.0 else bRead.toDouble() / bTotal), style = MaterialTheme.typography.labelLarge, color = k.success)
                }
                SplitBar(if (bTotal == 0) 0f else bRead.toFloat() / bTotal, subjectColor(b.subjectId), Modifier.padding(top = 8.dp))
                if (open) {
                    b.bookNotesKonkur.forEach { Text("نخوان (کل کتاب): ${Fa.text(it)}", style = MaterialTheme.typography.bodySmall, color = k.danger, modifier = Modifier.padding(top = 4.dp)) }
                    b.lessons.forEach { l ->
                        val lp = l.konkurPages.size.takeIf { it > 0 } ?: l.pages
                        val lr = done["${b.id}:${l.n}"] ?: 0
                        Column(Modifier.padding(top = 8.dp).fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.surfaceContainerHigh).padding(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AutoText("درس ${Fa.digits(l.n)}: ${Fa.text(l.title)}", Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                                AutoText("${Fa.digits(lr)} از ${Fa.digits(lp)} ص", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            }
                            SplitBar(if (lp == 0) 0f else lr.toFloat() / lp, subjectColor(b.subjectId), Modifier.padding(vertical = 6.dp), 6.dp)
                            AutoText("صفحه ${Fa.digits(l.startPage)} تا ${Fa.digits(l.endPage)}، ${Fa.digits(l.pages)} صفحه · سختی ${Fa.digits(l.difficulty)} از ۵",
                                style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (l.excludedWhole) Text("نخوان: کل این درس در کنکور نمی‌آید (فقط برای نهایی).", style = MaterialTheme.typography.labelMedium, color = k.danger)
                            else {
                                val must = l.sections.filter { (it.mustReadKonkur ?: it.mustRead) }
                                val skip = l.skippedSections(Scope.KONKUR)
                                if (must.isNotEmpty()) Text("بخوان: " + must.joinToString("، ") { s -> "${s.type.fa} ص ${Fa.digits(s.startPage)}" + (if (s.endPage != s.startPage) "–${Fa.digits(s.endPage)}" else "") },
                                    style = MaterialTheme.typography.labelSmall, color = k.success)
                                val skipNotes = skip.map { s -> "${s.type.fa} ص ${Fa.digits(s.startPage)}" + (if (s.endPage != s.startPage) "–${Fa.digits(s.endPage)}" else "") + (s.note?.let { " (${Fa.text(it)})" } ?: "") } +
                                    l.exclusionNotes.map { Fa.text(it) } + b.exclusions.filter { it.lessonN == l.n }.map { e -> (e.pageFrom?.let { "ص ${Fa.digits(it)}: " } ?: "") + Fa.text(e.note) }
                                if (skipNotes.isNotEmpty()) Text("نخوان: " + skipNotes.distinct().joinToString("، "), style = MaterialTheme.typography.labelSmall, color = k.danger)
                            }
                        }
                    }
                    Row {
                        b.chapUrl?.let { u -> TextButton({ runCatching { uri.openUri(u) } }) { AutoText("کتاب در chap.sch.ir") } }
                        b.pdfUrl?.let { u -> TextButton({ runCatching { uri.openUri(u) } }) { AutoText("PDF") } }
                    }
                }
            }
        }
    }
}

/* ======================= widgets help ======================= */

@Composable
fun WidgetsHelpScreen(onBack: () -> Unit, go: (String) -> Unit) {
    SettingsPage("ویجت‌ها", onBack) {
        Text("صفحه‌ی اصلی گوشی را نگه دار ← «ویجت‌ها» ← «برنامه‌ریز کنکور». بعد از افزودن، صفحه‌ی تنظیم همان ویجت باز می‌شود؛ بعداً هم با نگه داشتن ویجت ← «تنظیمات» دوباره تنظیمش کن.",
            style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(8.dp))
        FilledTonalButton({ go("style_w") }, Modifier.fillMaxWidth()) { AutoText("ظاهر همه‌ی ویجت‌ها") }
        Spacer(Modifier.height(8.dp))
        // v13: ten widgets in the picker; every v12 widget is a «نوع» of one of them (chosen in its settings screen)
        ir.konkur.planner.art.WidgetFamilies.FAMILIES.entries.forEachIndexed { i, (host, vs) ->
            val name = ir.konkur.planner.art.WidgetFamilies.FAMILY_FA[host] ?: host
            SettingRow("${Fa.digits(i + 1)}. $name", if (vs.size > 1) "نوع‌ها: " + vs.joinToString("، ") { ir.konkur.planner.art.WidgetFamilies.VARIANT_FA[it] ?: it } else null, Icons.Filled.Widgets)
        }
    }
}

/* ======================= سرباز معلم ======================= */

@Composable
fun SoldierScreen(vm: MainViewModel, onBack: () -> Unit) {
    val appS by vm.appPrefs.collectAsStateWithLifecycle()
    val a = appS ?: return
    var s by remember(a.soldier) { mutableStateOf(a.soldier) }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader("سرباز معلم", "همه‌چیز از قبل برایت پر شده؛ فقط اگر لازم شد عوض کن", onBack) {
            TextButton({ vm.saveSoldier(s); onBack() }) { AutoText("ذخیره") }
        }
        androidx.compose.foundation.lazy.LazyColumn(contentPadding = PaddingValues(16.dp, 0.dp, 16.dp, 60.dp)) {
            item {
                SectionCard(title = "چرخه‌ی هفته", icon = Icons.Filled.MilitaryTech) {
                    SwitchRow("برنامه‌ی سرباز معلم فعال باشد", null, s.enabled) { s = s.copy(enabled = it) }
                    AutoText("روزهای مدرسه", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        (1..7).forEach { i ->
                            FilterChip(i in s.schoolDays, { s = s.copy(schoolDays = if (i in s.schoolDays) s.schoolDays - i else s.schoolDays + i) },
                                { AutoText(Fa.weekday(Fa.WEEK[i - 1]), singleLine = true) }, shape = RoundedCornerShape(12.dp))
                        }
                    }
                    SwitchRow("وسط هفته در مدرسه می‌مانم", "غذا را خودم درست می‌کنم", s.staysAtSchool) { s = s.copy(staysAtSchool = it) }
                }
                Spacer(Modifier.height(10.dp))
                SectionCard(title = "کلاس", icon = Icons.Filled.School) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TimeField("شروع کلاس", s.classStart, Modifier.weight(1f)) { s = s.copy(classStart = it) }
                        TimeField("پایان کلاس", s.classEnd, Modifier.weight(1f)) { s = s.copy(classEnd = it) }
                    }
                    TimeField("پایان مدرسه در آخرین روز (چهارشنبه)", s.lastDayEnd, Modifier.fillMaxWidth().padding(top = 8.dp)) { s = s.copy(lastDayEnd = it) }
                }
                Spacer(Modifier.height(10.dp))
                SectionCard(title = "رفت‌وآمد (بدون ماشین)", icon = Icons.Filled.DirectionsBus) {
                    TimeField("حرکت از خانه (شنبه)", s.leaveHome, Modifier.fillMaxWidth()) { s = s.copy(leaveHome = it) }
                    Stepper("مدت راه", s.commuteMinutes, 15..180, 5, { Fa.duration(it) }) { s = s.copy(commuteMinutes = it) }
                    Stepper("معمولاً منتظر ماشین", s.waitMinutes, 0..180, 10, { Fa.duration(it) }) { s = s.copy(waitMinutes = it) }
                    Text("زمان انتظار برای مرور سبک و لغت با گوشی پر می‌شود، نه درس سنگین.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(10.dp))
                SectionCard(title = "غذا و استراحت", icon = Icons.Filled.Restaurant) {
                    Stepper("صبحانه", s.breakfastMinutes, 0..60, 5, { Fa.duration(it) }) { s = s.copy(breakfastMinutes = it) }
                    Stepper("پختن ناهار", s.lunchCookMinutes, 0..120, 5, { Fa.duration(it) }) { s = s.copy(lunchCookMinutes = it) }
                    Stepper("خوردن ناهار", s.lunchEatMinutes, 10..60, 5, { Fa.duration(it) }) { s = s.copy(lunchEatMinutes = it) }
                    Stepper("چرت بعد از ناهار", s.napMinutes, 0..90, 5, { if (it == 0) "ندارم" else Fa.duration(it) }) { s = s.copy(napMinutes = it) }
                    TimeField("شروع شام", s.dinnerStart, Modifier.fillMaxWidth().padding(vertical = 6.dp)) { s = s.copy(dinnerStart = it) }
                    Stepper("پختن شام", s.dinnerCookMinutes, 0..120, 5, { Fa.duration(it) }) { s = s.copy(dinnerCookMinutes = it) }
                }
                Spacer(Modifier.height(10.dp))
                SectionCard(title = "خواب", icon = Icons.Filled.Bedtime) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TimeField("بیداری در مدرسه", s.wakeSchool, Modifier.weight(1f)) { s = s.copy(wakeSchool = it) }
                        TimeField("خواب در مدرسه", s.sleepSchool, Modifier.weight(1f)) { s = s.copy(sleepSchool = it) }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TimeField("بیداری در خانه", s.wakeHome, Modifier.weight(1f)) { s = s.copy(wakeHome = it) }
                        TimeField("خواب در خانه", s.sleepHome, Modifier.weight(1f)) { s = s.copy(sleepHome = it) }
                    }
                }
                Spacer(Modifier.height(10.dp))
                SectionCard(title = "سقف مطالعه", icon = Icons.Filled.Timer) {
                    Stepper("روز مدرسه", s.schoolDayStudy, 60..8 * 60, 15, { Fa.duration(it) }) { s = s.copy(schoolDayStudy = it) }
                    Stepper("روز خانه / تعطیل", s.homeDayStudy, 2 * 60..12 * 60, 30, { Fa.duration(it) }) { s = s.copy(homeDayStudy = it) }
                    Stepper("مرور کوتاه صبح قبل از کلاس", s.morningReview, 0..45, 5, { if (it == 0) "ندارم" else Fa.duration(it) }) { s = s.copy(morningReview = it) }
                }
                Spacer(Modifier.height(10.dp))
                SectionTitle("هفته‌ی تو، همین‌طور چیده می‌شود")
            }
            items((1..7).toList()) { i ->
                val d = Soldier.day(s, i)
                KCard(Modifier.fillMaxWidth().padding(vertical = 4.dp), padding = 14.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AutoText(Fa.weekday(Fa.WEEK[i - 1]), Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                        StatusPill("مطالعه تا ${Fa.durationShort(minOf(d.studyCap, d.windows.sumOf { it.minutes }))}", MaterialTheme.colorScheme.primary)
                    }
                    AutoText(d.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    val timeline = (d.busy.map { it to "کلاس / راه" } + d.meals.map { it.second to it.first } + d.windows.map { it to "مطالعه" }).sortedBy { it.first.start }
                    timeline.forEach { (r, label) ->
                        Row(Modifier.padding(top = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(8.dp).clip(CircleShape).background(if (label == "مطالعه") LocalK.current.success else if (label == "کلاس / راه") MaterialTheme.colorScheme.outline else LocalK.current.warning))
                            Spacer(Modifier.width(8.dp))
                            AutoText(Fa.range(r.start, r.end), Modifier.width(120.dp), style = MaterialTheme.typography.labelMedium)
                            AutoText(label, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}


/** v9: font chips, each label rendered in its own family */
@Composable
fun FontChips(selected: String?, onSelect: (String) -> Unit) {
    androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("vazirmatn" to "وزیرمتن", "shabnam" to "شبنم", "sahel" to "ساحل", "samim" to "صمیم").forEach { (id, fa) ->
            FilterChip(selected = selected == id, onClick = { onSelect(id) }, shape = RoundedCornerShape(12.dp),
                label = { Text(fa, fontFamily = ir.konkur.planner.ui.theme.bundledFamily(id, ir.konkur.engine.Fa.englishDigits), maxLines = 1) },
                modifier = Modifier.testTag("font_$id"))
        }
    }
}

/** v9: «اعداد فارسی / اعداد انگلیسی» (default Persian) — applies to every screen, notification, widget and timer */
/** v9.2: the one hint line under «اعداد» (the user 2026-12-05) */
const val DIGITS_HINT = "با اعداد فارسی، شمارشگر اعلان دقیقه‌ای است؛ با انگلیسی، ثانیه‌ای."

@Composable
fun DigitsChoice(english: Boolean, onChange: (Boolean) -> Unit) {
    Segmented(listOf(false, true), english, { if (it) "اعداد انگلیسی" else "اعداد فارسی" }) { onChange(it) }
}


/** v10: theme preview tiles — a small mock card in each theme's own colours, 3 per row, ≥ 48dp touch targets */
@Composable
fun ThemeTiles(selected: String, accent: String, onPick: (String) -> Unit) {
    val ac = ir.konkur.planner.ui.theme.accentOf(accent)
    val rows = ir.konkur.planner.ui.theme.ThemeOptions.chunked(3)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { t ->
                    val (bg, card, fg) = when (t.id) {
                        "light" -> Triple(Color(0xFFF4F5FA), Color.White, Color(0xFF1A1C24))
                        "dark" -> Triple(Color(0xFF0E1018), Color(0xFF1B1E2C), Color(0xFFE6E7F0))
                        "amoled" -> Triple(Color.Black, Color(0xFF101013), Color(0xFFE6E7F0))
                        "vivid" -> Triple(androidx.compose.ui.graphics.lerp(ac.c2, Color.White, 0.8f), androidx.compose.ui.graphics.lerp(ac.c1, Color.White, 0.9f), Color(0xFF15131F))
                        "aurora" -> Triple(androidx.compose.ui.graphics.lerp(ac.c1, Color(0xFF0B0820), 0.8f), androidx.compose.ui.graphics.lerp(ac.c1, Color(0xFF1B1638), 0.76f), Color(0xFFEDEAF8))
                        else -> Triple(Color(0xFFF4F5FA), Color(0xFF1B1E2C), Color(0xFF1A1C24))
                    }
                    val sel = t.id == selected
                    Column(Modifier.weight(1f).clip(RoundedCornerShape(18.dp))
                        .border(if (sel) 3.dp else 1.dp, if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                        .tap(RoundedCornerShape(18.dp)) { onPick(t.id) }.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.fillMaxWidth().height(64.dp).clip(RoundedCornerShape(12.dp))
                            .background(if (t.id == "system") Brush.horizontalGradient(listOf(Color(0xFFF4F5FA), Color(0xFFF4F5FA), Color(0xFF0E1018), Color(0xFF0E1018))) else Brush.linearGradient(listOf(bg, bg)))
                            .padding(8.dp)) {
                            Column(Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp)).background(card).padding(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(Modifier.fillMaxWidth(0.8f).height(8.dp).clip(RoundedCornerShape(4.dp)).background(Brush.horizontalGradient(listOf(ac.c1, ac.c2))))
                                Box(Modifier.fillMaxWidth(0.55f).height(6.dp).clip(RoundedCornerShape(3.dp)).background(fg.copy(alpha = 0.5f)))
                                Box(Modifier.fillMaxWidth(0.4f).height(6.dp).clip(RoundedCornerShape(3.dp)).background(fg.copy(alpha = 0.3f)))
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (sel) { Icon(Icons.Filled.CheckCircle, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary); Spacer(Modifier.width(4.dp)) }
                            AutoText(t.title, style = MaterialTheme.typography.labelLarge, singleLine = true)
                        }
                    }
                }
            }
        }
    }
}


/* ======================= v13 Live Update + جزیره‌ی پویا ======================= */

/**
 * «اعلان زنده‌ی جلسه» (Android 16 Live Update, default on; a link to the system switch when the user turned promoted
 * notifications off) and «جزیره‌ی پویا» (default OFF): turning it on first explains the «نمایش روی برنامه‌های دیگر»
 * permission, then opens the system screen; it is switched on only when the permission really came back granted.
 */
@Composable
fun LiveIslandSettings() {
    val ctx = LocalContext.current
    val ic = ir.konkur.planner.island.IslandController
    var st by remember { mutableStateOf(ic.settings(ctx)) }
    var permitted by remember { mutableStateOf(ic.permitted(ctx)) }
    var promo by remember { mutableStateOf(ir.konkur.planner.notify.LiveStyle.canPromote(ctx)) }
    var explain by remember { mutableStateOf(false) }
    var waiting by remember { mutableStateOf(false) }
    fun save(n: ir.konkur.planner.island.Island.Settings) { st = n; ic.save(ctx, n) }
    val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycle) {
        val obs = androidx.lifecycle.LifecycleEventObserver { _, e ->
            if (e == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                permitted = ic.permitted(ctx); promo = ir.konkur.planner.notify.LiveStyle.canPromote(ctx)
                if (waiting) { waiting = false; if (permitted) save(st.copy(island = true)) }
                if (!permitted && st.island) save(st.copy(island = false))
            }
        }
        lifecycle.lifecycle.addObserver(obs); onDispose { lifecycle.lifecycle.removeObserver(obs) }
    }
    SectionCard(title = "جلسه‌ی زنده", icon = Icons.Filled.Timer) {
        SwitchRow("اعلان زنده‌ی جلسه", "زمان مانده در نوار بالا و صفحه‌ی قفل (Now Bar در One UI 8، اندروید ۱۶)؛ در اندرویدهای قدیمی‌تر اعلان ثابت با زمان‌سنج", st.live) { on -> save(st.copy(live = on)) }
        if (st.live && promo == false) TextButton({ runCatching { ctx.startActivity(ir.konkur.planner.notify.LiveStyle.settingsIntent(ctx)) } }) {
            AutoText("اعلان زنده در تنظیمات گوشی خاموش است؛ روشنش کن")
        }
        SwitchRow("جزیره‌ی پویا", if (permitted) "قرص کوچک بالای صفحه با زمان مانده؛ بزن تا باز شود" else "نیاز به اجازه‌ی «نمایش روی برنامه‌های دیگر»", st.island && permitted) { on ->
            if (!on) save(st.copy(island = false)) else if (permitted) save(st.copy(island = true)) else explain = true
        }
        if (st.island && permitted) {
            AutoText("سبک جزیره", style = MaterialTheme.typography.labelLarge)
            ChoiceChips(ir.konkur.planner.island.Island.Settings.STYLES, st.style, { when (it) { "apple" -> "اپل"; "samsung" -> "سامسونگ / Now Bar"; "ring" -> "حلقه دوربین"; "minimal" -> "مینیمال"; "chip" -> "تراشه‌ی متریال"; else -> "شیشه‌ای" } }) { save(st.copy(style = it)) }
            IslandPreview(st)
            AutoText("جای جزیره", style = MaterialTheme.typography.labelLarge)
            Segmented(ir.konkur.planner.island.Island.Settings.POSITIONS, st.pos, { when (it) { "cutout" -> "دوربین"; "left" -> "چپ"; "right" -> "راست"; else -> "پایین" } }) { save(st.copy(pos = it)) }
            AutoText("رنگ", style = MaterialTheme.typography.labelLarge)
            Segmented(ir.konkur.planner.island.Island.Settings.COLORS, st.color, { when (it) { "subject" -> "رنگ درس"; "accent" -> "رنگ برنامه"; else -> "تک‌رنگ" } }) { save(st.copy(color = it)) }
            SwitchRow("نمایش ثانیه‌ها", "خاموش: فقط دقیقه‌ها (کم‌مصرف‌تر)", st.seconds) { on -> save(st.copy(seconds = on)) }
            AutoText("اندازه", style = MaterialTheme.typography.labelLarge)
            Segmented(ir.konkur.planner.island.Island.Settings.SIZES, st.size, { if (it == "small") "کوچک" else "متوسط" }) { save(st.copy(size = it)) }
            Text("نگه دار و بکش تا جابه‌جا شود؛ به بالا بکش تا برای همین جلسه پنهان شود. روی خود برنامه و در بازی / فیلم تمام‌صفحه نشان داده نمی‌شود.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    if (explain) AlertDialog(onDismissRequest = { explain = false },
        title = { Text("اجازه‌ی نمایش روی برنامه‌های دیگر") },
        text = { Text("جزیره‌ی پویا یک قرص کوچک بالای صفحه است که وقتی جلسه در جریان است، زمان مانده را روی هر برنامه‌ای نشان می‌دهد. برای این کار اندروید اجازه‌ی «نمایش روی برنامه‌های دیگر» می‌خواهد. برنامه چیزی از صفحه نمی‌خواند و فقط همین قرص را می‌کشد. اگر اجازه ندهی، اعلان زنده‌ی جلسه همچنان کار می‌کند.") },
        confirmButton = { TextButton({ explain = false; waiting = true; runCatching { ctx.startActivity(ir.konkur.planner.island.IslandController.permissionIntent(ctx)) }.onFailure { waiting = false } }) { AutoText("رفتن به تنظیمات") } },
        dismissButton = { TextButton({ explain = false }) { AutoText("فعلاً نه") } })
}


/** v13: live preview of the chosen island style — the real [ir.konkur.planner.island.IslandView] with a sample session, per state */
@Composable
fun IslandPreview(st: ir.konkur.planner.island.Island.Settings) {
    var state by remember { mutableStateOf("run") }
    ChoiceChips(listOf("run", "pause", "break", "last", "end"), state, { when (it) { "run" -> "در حال مطالعه"; "pause" -> "مکث"; "break" -> "استراحت"; "last" -> "دقیقه‌ی آخر"; else -> "پایان" } }) { state = it }
    val dark = androidx.compose.foundation.isSystemInDarkTheme()
    val accent = MaterialTheme.colorScheme.primary.toArgb()
    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(if (dark) Color(0xFF15161A) else Color(0xFFE6E8EE)).padding(vertical = 18.dp),
        contentAlignment = Alignment.Center) {
        val wPx = with(androidx.compose.ui.platform.LocalDensity.current) { maxWidth.toPx() }.toInt()
        androidx.compose.ui.viewinterop.AndroidView(factory = { c ->
            val tf = runCatching { ir.konkur.planner.art.Fonts.get(c, "vazirmatn", 0) }.getOrDefault(android.graphics.Typeface.DEFAULT)
            val tfb = runCatching { ir.konkur.planner.art.Fonts.get(c, "vazirmatn", 2) }.getOrDefault(android.graphics.Typeface.DEFAULT_BOLD)
            val dn = c.resources.displayMetrics.density
            ir.konkur.planner.island.IslandView(c, tf, tfb, st, dark, accent,
                { Island.Screen(wPx, (200 * dn).toInt(), dn, 0, 0, wPx / 2 - (6 * dn).toInt(), (10 * dn).toInt(), wPx / 2 + (6 * dn).toInt(), (22 * dn).toInt()) },
                { _, _, _, _ -> }, {}, {}, { _, _ -> }, preview = true)
        }, update = { v ->
            v.settings = st
            val now = System.currentTimeMillis()
            val left = if (state == "last") 42_000L else 754_000L
            val ses = Island.Session(1, "فارسی ۱۲", "فارسی دوازدهم درس ۱۶ | از ۲۱:۳۵ تا ۲۱:۵۷", "ص ۱۰–۱۳ • سؤال‌های ۲ و ۳", 0xFFE0457B.toInt(), now - 600_000L, now + left)
            val m = when (state) {
                "pause" -> Island.Model(Island.State.PAUSED, ses, pausedAt = now)
                "break" -> Island.Model(Island.State.BREAK, ses, breakUntil = now + 480_000L)
                "end" -> Island.Model(Island.State.ENDED, ses, endedAt = now)
                else -> Island.Model(Island.State.RUNNING, ses)
            }
            v.setShownAt(0L)
            v.update(m, now)
        })
    }
}
