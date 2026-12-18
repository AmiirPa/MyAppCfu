package ir.konkur.planner.ui.screens

import android.app.role.RoleManager
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.konkur.engine.*
import ir.konkur.planner.data.AppPrefs
import ir.konkur.planner.data.Usage
import ir.konkur.planner.focus.FocusController
import ir.konkur.planner.notify.AlarmScheduler
import ir.konkur.planner.notify.Notifications
import ir.konkur.planner.ui.MainViewModel
import ir.konkur.planner.ui.components.*
import ir.konkur.planner.ui.theme.Accents
import ir.konkur.planner.ui.theme.LocalK
import ir.konkur.planner.ui.theme.subjectColor

data class MoreItem(val route: String, val title: String, val sub: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)
data class MoreSection(val id: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val items: List<MoreItem>)

/**
 * v10 (the user 2026-12-04 «گیج می‌شم، هیچ چیزی حذف نکن»): the 33 items of «بیشتر» (v9: 8 tiles + 25 behind «تنظیمات بیشتر»)
 * grouped into 7 sections; a section opens with one tap, the first one is open. Every v9 route is in exactly one section
 * (V10ReachabilityTest).
 */
object MoreMenu {
    fun sections(unseen: Int): List<MoreSection> = listOf(
        MoreSection("study", "درس و برنامه", Icons.Filled.AutoStories, listOf(
            MoreItem("my_profile", "پروفایل من", "اسم، هدف، کلاس‌های شاد، شهر", Icons.Filled.Person),
            MoreItem("all_lessons", "همه‌ی درس‌ها", "چی خوندم، مرور بعدی کِیه", Icons.Filled.ListAlt),
            MoreItem("schedule", "ساعت‌های درس", "هر روز از چه ساعتی تا چه ساعتی", Icons.Filled.Schedule),
            MoreItem("school", "خواندن داخل مدرسه", "زنگ‌های خالی و کلاس‌ها", Icons.Filled.School),
            MoreItem("pause", "یه مدت دست نگه دار", "برنامه رو چند ساعت نگه دار", Icons.Filled.PauseCircle),
            MoreItem("plan_settings", "تاریخ کنکور و جابه‌جایی", "اگه عقب افتادم چی کار کنه", Icons.Filled.EventNote),
            MoreItem("study_style", "طول جلسه و استراحت", "چند دقیقه بخونم، چقدر استراحت", Icons.Filled.Tune),
            MoreItem("books", "کتاب‌ها و صفحه‌ها", "کدوم کتاب‌ها رو بخونم", Icons.AutoMirrored.Filled.MenuBook),
            MoreItem("method_guide", "روش خوندن", "هر فصل قدم به قدم", Icons.Filled.School),
            MoreItem("exclusions", "بخش‌های حذفی", "بخش‌هایی که تو کنکور نمیاد", Icons.Filled.ContentCut),
            MoreItem("mastery", "چقدر بلدم", "چند سؤال کوتاه برای هر درس", Icons.Filled.Psychology),
            MoreItem("soldier", "سرباز معلم", "رفت‌وآمد، آشپزی، خواب، کلاس", Icons.Filled.MilitaryTech))),
        MoreSection("reports", "گزارش و محاسبه", Icons.Filled.Insights, listOf(
            MoreItem("report_day", "گزارش امروز", "امروز چقدر خوندم", Icons.Filled.Assessment),
            MoreItem("report_week", "گزارش هفته", "روز به روز این هفته", Icons.Filled.CalendarViewWeek),
            MoreItem("usage", "استفاده از گوشی", "وسط درس چقدر با گوشی بودم", Icons.Filled.PhoneAndroid))),
        // v15.1 (E): time in one section, as in the Settings hub
        MoreSection("time", "وقت تا کنکور", Icons.Filled.Schedule, listOf(
            MoreItem("feasibility", "وقتم کافیه؟", "وقت تا کنکور در برابر درس‌ها", Icons.Filled.HourglassBottom),
            MoreItem("calc", "محاسبات", "چند دور جا می‌شه", Icons.Filled.Calculate),
            MoreItem("minutes", "چند دقیقه وقت دارم", "یک کار کوتاه برای ۵ تا ۲۰ دقیقه", Icons.Filled.Bolt),
            MoreItem("capacity", "وقت کم و دورها", "دورها، تست‌ها، تاریخ کنکور و نهایی", Icons.Filled.Layers))),
        MoreSection("exams", "امتحان نهایی", Icons.Filled.EditCalendar, listOf(
            MoreItem("nahaei", "امتحان نهایی", "تشریحی، روزشمار، وزن درس‌ها", Icons.Filled.School),
            MoreItem("exam_dates", "تاریخ امتحان‌های نهایی", "روز و ساعت هر درس", Icons.Filled.EditCalendar))),
        MoreSection("alerts", "خواب، اعلان و تمرکز", Icons.Filled.NotificationsActive, listOf(
            MoreItem("wake_bed", "ساعت خواب و بیداری", "زنگ صبح و یادآوری خواب", Icons.Filled.Alarm),
            MoreItem("notifications", "اعلان‌ها", "صدا، لرزش، اعلان ثابت", Icons.Filled.NotificationsActive),
            MoreItem("v7settings", "اعلان، مرور و قفل گوشی", "شکل اعلان، چند بار مرور، قفل", Icons.Filled.Tune),
            MoreItem("blocked", "اعلان‌های وقت درس", if (unseen > 0) "${Fa.digits(unseen)} اعلان تازه" else "اعلان‌هایی که وسط درس نگه داشته شد", Icons.Filled.NotificationsPaused),
            MoreItem("focus_settings", "تمرکز", "بی‌صدا کردن اعلان‌ها، قفل صفحه", Icons.Filled.CenterFocusStrong),
            MoreItem("v6tools", "خواب و کیف کتاب", "ساعت خواب، کجا هستی، کیف کتاب", Icons.Filled.Insights),
            MoreItem("permissions", "اجازه‌ها", "اعلان، زنگ دقیق، باتری", Icons.Filled.VerifiedUser))),
        MoreSection("look", "ظاهر", Icons.Filled.Palette, listOf(
            MoreItem("appearance", "شکل برنامه", "تم رنگارنگ، روشن و تیره، فونت", Icons.Filled.Palette),
            MoreItem("style_n", "شکل اعلان‌ها", "فونت، چینش، رنگ", Icons.Filled.TextFields),
            MoreItem("style_w", "شکل ویجت‌ها", "فونت، شفافیت، رنگ", Icons.Filled.Widgets),
            MoreItem("widgets", "راهنمای ویجت‌ها", "ویجت‌های صفحه‌ی اصلی", Icons.Filled.Dashboard))),
        MoreSection("cheer", "انگیزه و مشاور", Icons.Filled.Lightbulb, listOf(
            MoreItem("quotes", "آیه، حدیث و انگیزه", "جست‌وجو و علاقه‌مندی", Icons.Filled.FormatQuote),
            MoreItem("advisor_hub", "مشاور", "پیشنهاد و نکته", Icons.Filled.Lightbulb))),
        MoreSection("system", "پشتیبان و درباره", Icons.Filled.Backup, listOf(
            MoreItem("backup", "پشتیبان", "نگه‌داشتن اطلاعات", Icons.Filled.Backup),
            MoreItem("about", "درباره", "نسخه و منابع", Icons.Filled.Info))))
}

@Composable
fun MoreScreen(vm: MainViewModel, go: (String) -> Unit) {
    val unseen by vm.unseen.collectAsStateWithLifecycle()
    val hosted = androidx.compose.ui.platform.LocalContext.current.let { c -> remember { ir.konkur.planner.bridge.PlannerSync.hosted(c) } }
    // inside the app its «ظاهر» owns theme and fonts: the planner's own «شکل برنامه» is not offered there
    MoreContent(MoreMenu.sections(unseen).map { sec -> if (hosted) sec.copy(items = sec.items.filter { it.route != "appearance" }) else sec }, go)
}

/** stateless (screenshots): sections as cards, one tap opens a section */
@Composable
fun MoreContent(sections: List<MoreSection>, go: (String) -> Unit, openAll: Boolean = false) {
    var open by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(if (openAll) sections.joinToString(",") { it.id } else sections.first().id) }
    val ids = open.split(',').toSet()
    Column(Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        Row(Modifier.padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            AppLogo(44.dp); Spacer(Modifier.width(12.dp)); AutoText("بیشتر", style = MaterialTheme.typography.headlineMedium, singleLine = true)
        }
        sections.forEach { sec ->
            val isOpen = sec.id in ids
            DepthCard(Modifier.fillMaxWidth().animateContentSize(), padding = 0.dp) {
                Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).clickable {
                    open = (if (isOpen) ids - sec.id else ids + sec.id).filter { it.isNotBlank() }.joinToString(",")
                }.padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(sec.icon, size = 38.dp)
                    Spacer(Modifier.width(12.dp))
                    Text(sec.title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                    AutoText(Fa.digits(sec.items.size), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, singleLine = true)
                    Spacer(Modifier.width(6.dp))
                    Icon(if (isOpen) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, if (isOpen) "بستن" else "باز کردن", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (isOpen) Column(Modifier.padding(bottom = 6.dp)) {
                    sec.items.forEach { it2 ->
                        HorizontalDivider(Modifier.padding(horizontal = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                        Row(Modifier.fillMaxWidth().heightIn(min = 60.dp).clickable { go(it2.route) }.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Icon(it2.icon, null, Modifier.size(22.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(it2.title, style = MaterialTheme.typography.titleSmall)
                                AutoText(it2.sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, singleLine = true, minScale = 0.75f)
                            }
                            Icon(Icons.Filled.ChevronLeft, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.outline)
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(90.dp))
    }
}

@Composable
fun SettingsPage(title: String, onBack: () -> Unit, subtitle: String? = null, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(title, subtitle, onBack)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).widthIn(max = 900.dp)) {
            content(); Spacer(Modifier.height(60.dp))
        }
    }
}

/** v12: [SettingsPage] for long lists — a LazyColumn (rows composed only when on screen; give items stable keys) */
@Composable
fun LazySettingsPage(title: String, onBack: () -> Unit, subtitle: String? = null, content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit) {
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(title, subtitle, onBack)
        androidx.compose.foundation.lazy.LazyColumn(Modifier.fillMaxSize().widthIn(max = 900.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 60.dp)) { content() }
    }
}

@Composable
fun PlanSettingsScreen(vm: MainViewModel, onBack: () -> Unit) {
    val st by vm.settings.collectAsStateWithLifecycle()
    val app by vm.appPrefs.collectAsStateWithLifecycle()
    var confirm by remember { mutableStateOf(false) }
    var dateDlg by remember { mutableStateOf(false) }
    SettingsPage("تنظیمات برنامه", onBack) {
        SectionCard(title = "تاریخ کنکور", icon = Icons.Filled.Event) {
            Text("فعلی: ${Fa.date(vm.konkurDay())}", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(st.konkurDateOverrideJalali == null || st.konkurDateOverrideJalali == "1406/04/11", { vm.saveSettings(st.copy(konkurDateOverrideJalali = null)) }, { AutoText("۱۱ تیر ۱۴۰۶ (غیررسمی)", singleLine = true) }, Modifier.weight(1f))
                FilterChip(st.konkurDateOverrideJalali == "1406/05/30", { vm.saveSettings(st.copy(konkurDateOverrideJalali = "1406/05/30")) }, { AutoText("۳۰ مرداد ۱۴۰۶", singleLine = true) }, Modifier.weight(1f))
                AssistChip({ dateDlg = true }, { AutoText("تاریخ دیگر", singleLine = true) }, Modifier.weight(1f), leadingIcon = { Icon(Icons.Filled.EditCalendar, null) })
            }
        }
        Spacer(Modifier.height(12.dp))
        SectionCard(title = "اگه عقب افتادم", icon = Icons.Filled.Autorenew) {
            SwitchRow("اگه عقب افتادم، بقیه‌ی روز رو خودش جابه‌جا کن", "دیر شروع کنی، زودتر تموم کنی یا یه جلسه رو کامل نخونی، بقیه‌ی برنامه خودش جابه‌جا می‌شه", app?.autoRebalance != false) { on -> vm.updateApp { it.copy(autoRebalance = on) } }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton({ vm.rebalanceNow() }, Modifier.weight(1f)) { AutoText("همین الان جابه‌جا کن") }
                OutlinedButton({ confirm = true }, Modifier.weight(1f)) { AutoText("از نو بچین") }
            }
        }
        Spacer(Modifier.height(12.dp))
        StudyStyleEditor(vm.profile.collectAsStateWithLifecycle().value ?: UserProfile(), st, { vm.saveProfile(it) }) { vm.saveSettings(it) }
    }
    if (confirm) AlertDialog({ confirm = false }, title = { AutoText("چیدن دوباره") },
        text = { Text("کارهای انجام‌شده و ثبت‌ها حفظ می‌شوند؛ فقط برنامه‌ی آینده از نو چیده می‌شود.") },
        confirmButton = { Button({ vm.regenerate(); confirm = false }) { AutoText("بچین") } }, dismissButton = { TextButton({ confirm = false }) { AutoText("انصراف") } })
    if (dateDlg) JalaliDatePickerDialog(vm.konkurDay(), vm.today() + 30, null, vm.holidays(), onDismiss = { dateDlg = false }) {
        dateDlg = false; vm.saveSettings(st.copy(konkurDateOverrideJalali = JalaliDate.ofEpochDay(it).toIso()))
    }
}

@Composable
fun FocusSettingsScreen(vm: MainViewModel, onLog: () -> Unit, onBack: () -> Unit) {
    val appS by vm.appPrefs.collectAsStateWithLifecycle()
    val a = appS ?: return
    val ctx = LocalContext.current
    var tick by remember { mutableIntStateOf(0) }
    val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycle) {
        val obs = androidx.lifecycle.LifecycleEventObserver { _, e -> if (e == androidx.lifecycle.Lifecycle.Event.ON_RESUME) tick++ }
        lifecycle.lifecycle.addObserver(obs); onDispose { lifecycle.lifecycle.removeObserver(obs) }
    }
    val listener = remember(tick) { FocusController.hasListener(ctx) }
    val dnd = remember(tick) { FocusController.hasDndAccess(ctx) }
    val overlay = remember(tick) { FocusController.hasOverlay(ctx) }
    val screening = remember(tick) { Build.VERSION.SDK_INT >= 29 && ctx.getSystemService(RoleManager::class.java)?.isRoleHeld(RoleManager.ROLE_CALL_SCREENING) == true }
    val roleLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { tick++ }
    var picker by remember { mutableStateOf(false) }
    var explain by remember { mutableStateOf<String?>(null) }
    var number by remember { mutableStateOf("") }
    SettingsPage("تمرکز و کنترل اعلان‌ها", onBack) {
        SectionCard(title = "حالت تمرکز", icon = Icons.Filled.CenterFocusStrong) {
            SwitchRow("شروع خودکار تمرکز سر هر جلسه", "زمان‌سنج در نوار اعلان و هشدار برنامه‌های سرگرمی", a.focusEnabled) { on -> vm.updateApp { it.copy(focusEnabled = on) } }
            SwitchRow("حالت «مزاحم نشوید» هنگام جلسه", if (dnd) "زنگ و تماس مخاطبین ستاره‌دار و تماس‌های تکراری عبور می‌کنند" else "نیاز به اجازه", a.focusDnd && dnd) { on ->
                if (!dnd) explain = "dnd" else vm.updateApp { it.copy(focusDnd = on) } }
            SwitchRow("هشدار وقتی برنامه‌ی سرگرمی باز شود", if (Usage.hasAccess(ctx)) null else "نیاز به دسترسی آمار استفاده", a.focusUsageNudge) { on ->
                if (!Usage.hasAccess(ctx)) Usage.openSettings(ctx) else vm.updateApp { it.copy(focusUsageNudge = on) } }
            if (a.focusUsageNudge && !overlay) TextButton({ runCatching { ctx.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${ctx.packageName}"))) } }) { AutoText("اجازه‌ی نمایش هشدار روی برنامه‌ها") }
            SwitchRow("قفل صفحه در صفحه‌ی تمرکز", "دکمه‌ی «قفل صفحه» در صفحه‌ی تمرکز؛ خروج با نگه داشتن دکمه‌های برگشت و اخیر", a.pinDuringFocus) { on -> vm.updateApp { it.copy(pinDuringFocus = on) } }
        }
        Spacer(Modifier.height(12.dp))
        SectionCard(title = "فیلتر اعلان‌ها", icon = Icons.Filled.FilterAlt) {
            Text("اعلان‌های غیرمهم پنهان و در «اعلان‌های نگه‌داشته» ذخیره می‌شوند تا بعداً ببینی؛ فقط برنامه‌های مجاز (مثلاً پیامک و تماس) نمایش داده می‌شوند.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (!listener) {
                Spacer(Modifier.height(6.dp))
                Button({ explain = "listener" }) { AutoText("دادن اجازه‌ی دسترسی به اعلان‌ها") }
            }
            Spacer(Modifier.height(8.dp))
            Segmented(listOf("off", "blocks", "always"), a.notifFilterMode, { when (it) { "off" -> "خاموش"; "blocks" -> "فقط هنگام جلسه"; else -> "همیشه" } }) { m ->
                if (!listener && m != "off") explain = "listener" else vm.updateApp { it.copy(notifFilterMode = m) }
            }
            Spacer(Modifier.height(6.dp))
            SwitchRow("پیامک همیشه نمایش داده شود", "برنامه‌ی پیش‌فرض پیامک گوشی", a.allowSmsApp) { on -> vm.updateApp { it.copy(allowSmsApp = on) } }
            SwitchRow("تماس‌ها همیشه نمایش داده شوند", "برنامه‌ی تلفن", a.allowDialer) { on -> vm.updateApp { it.copy(allowDialer = on) } }
            SettingRow("برنامه‌های مجاز دیگر", if (a.allowedApps.isEmpty()) "هیچ" else a.allowedApps.joinToString("، ") { Usage.appLabel(ctx, it) }, Icons.Filled.Apps, onClick = { picker = true })
            SettingRow("دیدن اعلان‌های نگه‌داشته", null, Icons.Filled.Inbox, onClick = onLog)
            if (a.notifFilterMode == "off") SwitchRow("در حالت تمرکز هم اعلان‌ها پنهان شوند", null, a.focusHideNotifications) { on -> vm.updateApp { it.copy(focusHideNotifications = on) } }
        }
        Spacer(Modifier.height(12.dp))
        SectionCard(title = "تماس‌ها هنگام جلسه", icon = Icons.Filled.PhoneDisabled) {
            if (Build.VERSION.SDK_INT >= 29 && !screening) Button({
                ctx.getSystemService(RoleManager::class.java)?.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING)?.let { roleLauncher.launch(it) }
            }) { AutoText("اجازه‌ی مدیریت تماس") }
            SwitchRow("رد کردن تماس‌ها هنگام جلسه", "به جز شماره‌های اضطراری زیر", a.focusBlockCalls && screening) { on -> vm.updateApp { it.copy(focusBlockCalls = on) } }
            Text("فهرست اضطراری (همیشه وصل می‌شوند)", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 8.dp))
            a.allowedNumbers.forEach { n ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(Fa.digits(n), Modifier.weight(1f)); IconButton({ vm.updateApp { it.copy(allowedNumbers = it.allowedNumbers - n) } }) { Icon(Icons.Outlined.Delete, "حذف") }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(number, { number = Fa.toLatinDigits(it).filter { c -> c.isDigit() || c == '+' } }, Modifier.weight(1f), label = { AutoText("شماره") }, singleLine = true,
                    visualTransformation = PersianDigitsTransformation, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone))
                IconButton({ if (number.length >= 4) { vm.updateApp { it.copy(allowedNumbers = (it.allowedNumbers + number).distinct()) }; number = "" } }) { Icon(Icons.Filled.Add, "افزودن") }
            }
        }
    }
    if (picker) AppPickerDialog(a.allowedApps.toSet(), { picker = false }) { set -> vm.updateApp { it.copy(allowedApps = set.toList()) }; picker = false }
    when (explain) {
        "listener" -> PermissionExplainDialog("دسترسی به اعلان‌ها", "برای اینکه در زمان مطالعه فقط اعلان‌های مهم (مثل پیامک) نمایش داده شوند و بقیه برای بعد نگه داشته شوند، برنامه باید اعلان‌ها را ببیند. هیچ اعلانی از گوشی خارج نمی‌شود. در صفحه‌ی بعد «برنامه‌ریز کنکور» را روشن کن.",
            onConfirm = { runCatching { ctx.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) } }, onDismiss = { explain = null })
        "dnd" -> PermissionExplainDialog("دسترسی «مزاحم نشوید»", "برای روشن کردن خودکار «مزاحم نشوید» در زمان جلسه و برگرداندنش بعد از جلسه، این اجازه لازم است.",
            onConfirm = { runCatching { ctx.startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)) } }, onDismiss = { explain = null })
    }
}

@Composable
private fun AppPickerDialog(selected: Set<String>, onDismiss: () -> Unit, onSave: (Set<String>) -> Unit) {
    val ctx = LocalContext.current
    val apps = remember {
        val pm = ctx.packageManager
        pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
            .map { it.activityInfo.packageName to it.loadLabel(pm).toString() }.distinctBy { it.first }
            .filter { it.first != ctx.packageName }.sortedBy { it.second }
    }
    var sel by remember { mutableStateOf(selected) }
    var q by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest = onDismiss, title = { AutoText("برنامه‌های مجاز") }, text = {
        Column {
            OutlinedTextField(q, { q = it }, Modifier.fillMaxWidth(), label = { AutoText("جست‌وجو") }, singleLine = true)
            LazyColumn(Modifier.heightIn(max = 400.dp)) {
                items(apps.filter { q.isBlank() || it.second.contains(q, true) }) { (pkg, label) ->
                    Row(Modifier.fillMaxWidth().clickable { sel = if (pkg in sel) sel - pkg else sel + pkg }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(pkg in sel, { sel = if (pkg in sel) sel - pkg else sel + pkg }); Text(label)
                    }
                }
            }
        }
    }, confirmButton = { Button({ onSave(sel) }) { AutoText("ذخیره") } }, dismissButton = { TextButton(onDismiss) { AutoText("انصراف") } })
}

@Composable
fun LlmSettingsScreen(vm: MainViewModel, onBack: () -> Unit) {
    val appS by vm.appPrefs.collectAsStateWithLifecycle()
    val a = appS ?: return
    var ep by remember { mutableStateOf(a.llmEndpoint) }
    var model by remember { mutableStateOf(a.llmModel) }
    val kctx = androidx.compose.ui.platform.LocalContext.current
    var key by remember { mutableStateOf(ir.konkur.planner.advisor.SecureStore.keyFor(kctx, a.llmProvider)) }
    SettingsPage("مشاور آنلاین (اختیاری)", onBack) {
        SectionCard(title = "اتصال", icon = Icons.Filled.Cloud) {
            Text("مشاور داخلی بدون اینترنت کار می‌کند. اگر کلید یک سرویس سازگار با OpenAI داری، می‌توانی پیشنهادهای متنی بیشتری بگیری. فقط خلاصه‌ی عملکرد (بدون نام و اعلان‌ها) فرستاده می‌شود.", style = MaterialTheme.typography.bodySmall)
            SwitchRow("فعال", null, a.llmEnabled) { on -> vm.updateApp { it.copy(llmEnabled = on) } }
            OutlinedTextField(ep, { ep = it }, Modifier.fillMaxWidth(), label = { AutoText("آدرس") }, singleLine = true)
            OutlinedTextField(model, { model = it }, Modifier.fillMaxWidth(), label = { AutoText("مدل") }, singleLine = true)
            OutlinedTextField(key, { key = it }, Modifier.fillMaxWidth(), label = { AutoText("کلید") }, singleLine = true,
                visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation())
            var saveErr by remember { mutableStateOf<String?>(null) }
            // v9 (audit): the old screen stored the key in plain DataStore; now the same SecureStore path as «مشاور آنلاین»
            Button({
                val ok = ir.konkur.planner.advisor.SecureStore.setKeyFor(kctx, ir.konkur.planner.advisor.Providers.of(a.llmProvider).id, key)
                vm.updateApp { it.copy(llmEndpoint = ep, llmModel = model, llmKey = "") }
                if (ok) onBack() else saveErr = "ذخیره‌ی کلید نشد؛ دوباره امتحان کن"
            }) { AutoText("ذخیره") }
            saveErr?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        }
    }
}

@Composable
fun AdvisorScreen(vm: MainViewModel, onBack: () -> Unit) {
    LaunchedEffect(Unit) { vm.loadAdvice() }
    val k = LocalK.current
    SettingsPage("مشاور", onBack, when (vm.adviceSource) { "llm" -> "پیشنهادهای مشاور آنلاین"; "loading" -> "در حال گرفتن پیشنهاد آنلاین…"; else -> "بر اساس عملکرد و برنامه‌ات" }) {
        if (vm.advice.isEmpty()) EmptyState(Icons.Filled.Lightbulb, "هنوز پیشنهادی نیست", "چند روز ثبت کن تا مشاور عملکردت را تحلیل کند.")
        vm.advice.forEach { a ->
            val (icon, color) = when (a.kind) {
                AdviceKind.WARNING -> Icons.Filled.WarningAmber to k.danger
                AdviceKind.PREREQUISITE -> Icons.Filled.Foundation to k.warning
                AdviceKind.TEST_ADJUST -> Icons.Filled.Quiz to k.grad2
                AdviceKind.MOTIVATION -> Icons.Filled.Favorite to k.success
                AdviceKind.PLAN -> Icons.Filled.EventNote to k.grad1
                else -> Icons.Filled.Lightbulb to k.grad1
            }
            KCard(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                Row(verticalAlignment = Alignment.Top) {
                    IconBadge(icon, color); Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(Fa.text(a.title), style = MaterialTheme.typography.titleSmall)
                        a.subjectId?.let { StatusPill(vm.subjectTitle(it), subjectColor(it), Modifier.padding(vertical = 4.dp)) }
                        Text(Fa.text(a.text), style = MaterialTheme.typography.bodyMedium)
                        if (a.action != null) TextButton({ vm.applyAdvice(a.action!!) }) { Text(a.actionLabel?.let { Fa.text(it) } ?: "اعمال") }
                    }
                }
            }
        }
    }
}

@Composable
fun AboutScreen(vm: MainViewModel, onBack: () -> Unit) {
    SettingsPage("درباره", onBack) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            AppLogo(96.dp); Spacer(Modifier.height(10.dp))
            Text("برنامه‌ریز کنکور انسانی و فرهنگیان", style = MaterialTheme.typography.titleLarge)
            Text("نسخه‌ی ${Fa.digits(ir.konkur.planner.PlannerNs.versionName(LocalContext.current))}", style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.height(12.dp))
        SectionCard(title = "داده‌ها", icon = Icons.Filled.Dataset) {
            Text("${Fa.digits(vm.data.books.size)} کتاب، ${Fa.digits(vm.data.subjects.size)} درس، ${Fa.digits(vm.data.holidays.size)} تعطیل رسمی، ${Fa.digits(vm.repo.assessment.subjects.sumOf { it.questions.size })} سؤال تشخیصی",
                style = MaterialTheme.typography.bodyMedium)
            Text("کتاب‌ها: chap.sch.ir — حذفیات: جدول رسمی حذفیات ۱۴۰۵ (حذفیات ۱۴۰۶ تا این تاریخ منتشر نشده).", style = MaterialTheme.typography.bodySmall)
            if (vm.data.problems.isNotEmpty()) {
                Text("هشدارهای داده:", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 8.dp))
                vm.data.problems.take(20).forEach { Text("· ${Fa.text(it)}", style = MaterialTheme.typography.bodySmall) }
            }
        }
        // v12: the plan meta comes from the ViewModel (decoded off the main thread, once per plan version)
        val metaS by vm.meta.collectAsStateWithLifecycle()
        LaunchedEffect(vm.planVersion) { vm.loadMeta() }
        metaS?.warnings?.takeIf { it.isNotEmpty() }?.let { ws ->
            Spacer(Modifier.height(12.dp))
            SectionCard(title = "یادداشت‌های برنامه‌ریز", icon = Icons.Filled.Info) { ws.forEach { Text("· ${Fa.text(it)}", style = MaterialTheme.typography.bodySmall) } }
        }
    }
}
