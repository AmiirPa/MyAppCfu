package com.example.justplanner.ui.screens

import com.example.justplanner.ui.components.*

import android.Manifest
import android.app.NotificationManager
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.justplanner.data.AppPreferencesState
import com.example.justplanner.data.AppPreferencesStore
import com.example.justplanner.data.ColorPalettePreset
import com.example.justplanner.data.HomeLayoutMode
import com.example.justplanner.data.MotivationDisplayStyle
import com.example.justplanner.data.StudentLevel
import com.example.justplanner.data.TextAlignPref
import com.example.justplanner.data.ThemeMode
import com.example.justplanner.data.WidgetPresetsCatalog
import com.example.justplanner.model.DailyStudyTask
import com.example.justplanner.notifications.CustomFontBitmapRenderer
import com.example.justplanner.notifications.StudyAudioEngine
import com.example.justplanner.notifications.StudyNotificationManager
import com.example.justplanner.ui.components.ExpressiveConnectedToggleGroup
import com.example.justplanner.util.AppFontChoice
import com.example.justplanner.util.FontRegistry
import com.example.justplanner.util.PdfAndBackupExporter
import com.example.justplanner.util.PersianUtils
import com.example.justplanner.widget.KonkoorCountdownWidgetProvider
import com.example.justplanner.widget.MotivationWidgetProvider
import com.example.justplanner.widget.ProgressStatsWidgetProvider
import com.example.justplanner.widget.TodayScheduleWidgetProvider
import com.example.justplanner.widget.WidgetProviders
import kotlinx.coroutines.launch
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsAndStudioScreen(
    prefs: AppPreferencesState,
    prefsStore: AppPreferencesStore,
    allTasks: List<DailyStudyTask>,
    onUpdatePrefs: ((AppPreferencesState) -> AppPreferencesState) -> Unit,
    onSelectStudentLevel: (StudentLevel) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var activeSection by remember { mutableIntStateOf(0) }
    var previewWidgetKind by remember { mutableIntStateOf(0) }

    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onShowMessage("مجوز اعلان فعال شد! حالا اعلان آزمایشی را امتحان کن.")
            StudyNotificationManager.showStudyAlertNotification(
                context = context,
                title = "اعلان آزمایشی یار فرهنگیان ۱۴۰۶",
                subtitle = "فونت فارسی و دکمه‌های سریع (کامل / ادامه +۱۵د / توقف) کاملاً فعال شدند!",
                statusLabel = "آزمایش موفق ✓",
                bypassQuietHours = true
            )
        } else {
            onShowMessage("برای نمایش اعلان، لطفاً از تنظیمات گوشی اجازه Notifications را فعال کن.")
        }
    }

    val fontPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val savedPath = FontRegistry.copyPickedFontToInternal(context, uri)
            if (savedPath != null) {
                onUpdatePrefs {
                    it.copy(
                        customFontPath = savedPath,
                        appFont = AppFontChoice.CUSTOM_FILE,
                        widgetFont = AppFontChoice.CUSTOM_FILE
                    )
                }
                onShowMessage("فونت دلخواه شما روی کل برنامه، اعلان‌ها و ویجت‌ها اعمال شد!")
            } else {
                onShowMessage("فایل انتخاب‌شده یک فونت معتبر (.ttf یا .otf) نبود.")
            }
        }
    }

    val backupRestoreLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                PdfAndBackupExporter.restoreFromJsonUri(context, uri, prefsStore)
                    .onSuccess { msg ->
                        WidgetProviders.refreshAllWidgets(context)
                        onShowMessage(msg)
                    }
                    .onFailure { err ->
                        onShowMessage("خطا در بازیابی بکاپ: ${err.localizedMessage}")
                    }
            }
        }
    }

    val sections = remember {
        listOf(
            "استودیو ویجت (۳۰ طرح)",
            "اعلان، صدا و مجوزها",
            "پالت، فونت و آیه",
            "سرباز معلم و بکاپ"
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("studio_settings_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "studio_tabs") {
            ExpressiveConnectedToggleGroup(
                items = sections.indices.toList(),
                selectedIndex = activeSection,
                onSelect = { idx, _ -> activeSection = idx },
                labelProvider = { sections[it] },
                minItemWidth = 112.dp
            )
        }

        when (activeSection) {
            // SECTION 0: LIVE ONE UI 9 WIDGET STUDIO (30 Styles + Real Custom Font Preview + Pin to Home!)
            0 -> {
                item(key = "widget_live_preview") {
                    val previewBmp = remember(
                        previewWidgetKind,
                        prefs.widgetPresetId,
                        prefs.widgetFont,
                        prefs.customFontPath,
                        prefs.widgetFontScale,
                        prefs.widgetAlignment,
                        prefs.widgetShowProgressBar,
                        prefs.widgetShowTests,
                        prefs.motivationFont,
                        prefs.motivationIndex
                    ) {
                        when (previewWidgetKind) {
                            0 -> CustomFontBitmapRenderer.renderTodayScheduleWidget(context, prefs, 330, 170)
                            1 -> CustomFontBitmapRenderer.renderCountdownWidget(context, prefs, 280, 145)
                            2 -> CustomFontBitmapRenderer.renderStatsWidget(context, prefs, 330, 165)
                            else -> CustomFontBitmapRenderer.renderMotivationWidget(context, prefs, 330, 160)
                        }
                    }

                    Card(
                        shape = MaterialTheme.shapes.extraLarge,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "پیش‌نمایش زنده ویجت (با فونت واقعی اعمال‌شده روی One UI 9)",
                                style = MaterialTheme.typography.titleSmallEmphasized
                            )
                            val widgetNames = remember { listOf("برنامه امروز", "شمارش معکوس", "آمار پیشرفت", "آیه و شعر") }
                            ExpressiveConnectedToggleGroup(
                                items = widgetNames.indices.toList(),
                                selectedIndex = previewWidgetKind,
                                onSelect = { idx, _ -> previewWidgetKind = idx },
                                labelProvider = { widgetNames[it] },
                                minItemWidth = 78.dp
                            )
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    bitmap = previewBmp.asImageBitmap(),
                                    contentDescription = "پیش‌نمایش زنده ویجت",
                                    contentScale = ContentScale.FillWidth,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .widthIn(max = 420.dp)
                                        .clip(MaterialTheme.shapes.extraLarge)
                                )
                            }
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        WidgetProviders.refreshAllWidgets(context)
                                        onShowMessage("تمامی ویجت‌های صفحه اصلی با فونت و طرح جدید بروزرسانی شدند!")
                                    },
                                    shape = JpTokens.ButtonShape,
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minWidth = 140.dp, minHeight = 48.dp)
                                ) {
                                    Icon(Icons.Filled.Refresh, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("اعمال روی ویجت‌ها", maxLines = 2, textAlign = TextAlign.Center)
                                }
                                FilledTonalButton(
                                    onClick = {
                                        val mgr = AppWidgetManager.getInstance(context)
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && mgr.isRequestPinAppWidgetSupported) {
                                            val cls = when (previewWidgetKind) {
                                                0 -> TodayScheduleWidgetProvider::class.java
                                                1 -> KonkoorCountdownWidgetProvider::class.java
                                                2 -> ProgressStatsWidgetProvider::class.java
                                                else -> MotivationWidgetProvider::class.java
                                            }
                                            val previewBundle = WidgetProviders.buildLivePinPreviewBundle(context, previewWidgetKind)
                                            mgr.requestPinAppWidget(ComponentName(context, cls), previewBundle, null)
                                        } else {
                                            onShowMessage("روی صفحه اصلی گوشی دستت را نگه دار -> Widgets -> یار فرهنگیان")
                                        }
                                    },
                                    shape = JpTokens.ButtonShape,
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minWidth = 140.dp, minHeight = 48.dp)
                                ) {
                                    Icon(Icons.Filled.Widgets, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("افزودن به صفحه اصلی", maxLines = 2, textAlign = TextAlign.Center)
                                }
                            }
                        }
                    }
                }

                item(key = "widget_30_presets") {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("۳۰ مدل و استایل آماده ویجت (One UI 9 و اندروید ۱۷):", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(WidgetPresetsCatalog.presets, key = { it.id }) { preset ->
                                    val selected = prefs.widgetPresetId == preset.id
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.width(68.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .background(Color(preset.bgEndHex))
                                                .border(
                                                    width = if (selected) 3.dp else 1.dp,
                                                    color = if (selected) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.3f),
                                                    shape = CircleShape
                                                )
                                                .clickable {
                                                    onUpdatePrefs { it.copy(widgetPresetId = preset.id) }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (selected) {
                                                Icon(Icons.Filled.Check, null, tint = Color(preset.textColorHex), modifier = Modifier.size(20.dp))
                                            }
                                        }
                                        Text(
                                            text = preset.name,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            Text("فونت اختصاصی ویجت‌ها:", style = MaterialTheme.typography.labelLarge)
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(AppFontChoice.entries, key = { it.key }) { fc ->
                                    FilterChip(
                                        selected = prefs.widgetFont == fc,
                                        onClick = { onUpdatePrefs { it.copy(widgetFont = fc) } },
                                        label = { Text(fc.persianTitle, maxLines = 1, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }

                            Text("چینش متن ویجت:", style = MaterialTheme.typography.labelLarge)
                            ExpressiveConnectedToggleGroup(
                                items = TextAlignPref.entries,
                                selectedIndex = TextAlignPref.entries.indexOf(prefs.widgetAlignment).coerceAtLeast(0),
                                onSelect = { _, al -> onUpdatePrefs { it.copy(widgetAlignment = al) } },
                                labelProvider = { it.label },
                                minItemWidth = 84.dp
                            )

                            Text("مدیریت اندازه و بزرگی نوشته‌های ویجت: ${PersianUtils.toPersianDigits((prefs.widgetFontScale * 100).toInt())}٪", style = MaterialTheme.typography.titleSmallEmphasized)
                            Slider(
                                value = prefs.widgetFontScale,
                                onValueChange = { v -> onUpdatePrefs { it.copy(widgetFontScale = v) } },
                                valueRange = 0.75f..1.6f
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(0.85f to "کوچک", 1.0f to "معمولی", 1.3f to "بزرگ", 1.55f to "خیلی بزرگ").forEach { (sc, lbl) ->
                                    FilterChip(
                                        selected = kotlin.math.abs(prefs.widgetFontScale - sc) < 0.08f,
                                        onClick = { onUpdatePrefs { it.copy(widgetFontScale = sc) } },
                                        label = { Text(lbl, style = MaterialTheme.typography.labelSmall) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            SettingSwitchRow("نمایش نوار پیشرفت روی ویجت", prefs.widgetShowProgressBar) { v ->
                                onUpdatePrefs { it.copy(widgetShowProgressBar = v) }
                            }
                            SettingSwitchRow("نمایش تعداد تست و تحلیل روی ویجت", prefs.widgetShowTests) { v ->
                                onUpdatePrefs { it.copy(widgetShowTests = v) }
                            }
                            SettingSwitchRow("نمایش دکمه‌های ثبت سریع (+۳۰د / کامل / توقف)", prefs.widgetShowActionButtons) { v ->
                                onUpdatePrefs { it.copy(widgetShowActionButtons = v) }
                            }
                        }
                    }
                }
            }

            // SECTION 1: NOTIFICATIONS, SOOTHING CHIMES & ADVANCED PERMISSIONS HUB
            1 -> {
                item(key = "notif_test_and_permissions") {
                    var permRefreshTick by remember { mutableIntStateOf(0) }
                    val hasNotifPerm = remember(permRefreshTick) { StudyNotificationManager.hasNotificationPermission(context) }
                    val hasExactPerm = remember(permRefreshTick) { StudyNotificationManager.canScheduleExactAlarms(context) }
                    val pm = remember { context.getSystemService(Context.POWER_SERVICE) as PowerManager }
                    val ignoringBattery = remember(permRefreshTick) { pm.isIgnoringBatteryOptimizations(context.packageName) }
                    val nm = remember { context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager }
                    val hasDndPolicy = remember(permRefreshTick) { nm.isNotificationPolicyAccessGranted }
                    val canPinWidget = remember(permRefreshTick) {
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && AppWidgetManager.getInstance(context).isRequestPinAppWidgetSupported
                    }

                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "مرکز پیشرفته مجوزها و سلامت اعلان‌ها",
                                    style = MaterialTheme.typography.titleSmallEmphasized,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                OutlinedButton(
                                    onClick = {
                                        permRefreshTick++
                                        onShowMessage("وضعیت همه مجوزها بررسی مجدد شد.")
                                    },
                                    shape = JpTokens.ButtonShape,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text("بررسی مجدد", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                }
                            }

                            PermissionStatusRow(
                                title = "۱. مجوز نمایش اعلان‌های مطالعه",
                                subtitle = "برای نمایش اعلان با فونت فارسی و دکمه‌های سریع",
                                granted = hasNotifPerm,
                                actionLabel = if (hasNotifPerm) "کانال‌ها" else "فعال کن",
                                onAction = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPerm) {
                                        notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        runCatching {
                                            val i = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            }
                                            context.startActivity(i)
                                        }
                                    }
                                }
                            )

                            PermissionStatusRow(
                                title = "۲. مجوز آلارم دقیق سر ثانیه",
                                subtitle = "برای زنگ زدن دقیق شروع درس و استراحت حتی در خواب صفحه",
                                granted = hasExactPerm,
                                actionLabel = if (hasExactPerm) "تنظیمات" else "اجازه بده",
                                onAction = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                        runCatching {
                                            context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                        }
                                    }
                                }
                            )

                            PermissionStatusRow(
                                title = "۳. آزادسازی باتری سامسونگ (Unrestricted)",
                                subtitle = "جلوگیری از بسته شدن ویجت و زنگ مطالعه توسط One UI",
                                granted = ignoringBattery,
                                actionLabel = if (ignoringBattery) "تأیید ✓" else "آزاد کن",
                                onAction = {
                                    runCatching {
                                        context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                    }
                                }
                            )

                            PermissionStatusRow(
                                title = "۴. دسترسی مزاحم نشوید (DND) هنگام مطالعه",
                                subtitle = "برای سکوت اعلان‌های مزاحم گوشی در زمان تایمر تمرکز",
                                granted = hasDndPolicy,
                                actionLabel = if (hasDndPolicy) "تنظیمات" else "باز کن",
                                onAction = {
                                    runCatching {
                                        context.startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                    }.onFailure {
                                        runCatching {
                                            context.startActivity(Intent("android.settings.ZEN_MODE_SETTINGS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                        }
                                    }
                                }
                            )

                            PermissionStatusRow(
                                title = "۵. پشتیبانی ویجت صفحه اصلی لانچر",
                                subtitle = "امکان افزودن مستقیم ۴ ویجت اختصاصی از داخل برنامه",
                                granted = canPinWidget,
                                actionLabel = "تأیید",
                                onAction = {
                                    onShowMessage(if (canPinWidget) "لانچر گوشی شما از افزودن مستقیم ویجت پشتیبانی می‌کند." else "از صفحه اصلی گوشی Widgets را باز کن.")
                                }
                            )

                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        val i = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                            data = Uri.fromParts("package", context.packageName, null)
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        }
                                        context.startActivity(i)
                                    }
                                },
                                shape = JpTokens.ButtonShape,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                            ) {
                                Text(
                                    text = "باز کردن صفحه کامل مجوزها و اطلاعات برنامه در اندروید",
                                    textAlign = TextAlign.Center
                                )
                            }

                            Button(
                                onClick = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPerm) {
                                        notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        StudyNotificationManager.showStudyAlertNotification(
                                            context = context,
                                            title = "ریاضی و آمار دهم • فصل ۱ • صفحه ۲ تا ۸",
                                            subtitle = "از ۱۷:۰۰ تا ۱۷:۴۵ • ۶ تست آموزشی + ۱۵د تحلیل + ۱۵د استراحت",
                                            statusLabel = "اعلان فعال ✓",
                                            bypassQuietHours = true
                                        )
                                        onShowMessage("اعلان آزمایشی با فونت اختصاصی (حتی روی دکمه‌ها!) و صدای دلنواز ارسال شد.")
                                    }
                                },
                                shape = JpTokens.ButtonShape,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("test_notification_btn")
                            ) {
                                Icon(Icons.Filled.NotificationsActive, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("پخش اعلان آزمایشی", maxLines = 1)
                            }

                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilledTonalButton(
                                    onClick = { StudyAudioEngine.playChime(isBreakSound = false, volumeLevel = prefs.notifVolumeLevel) },
                                    shape = JpTokens.ButtonShape,
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minWidth = 136.dp, minHeight = 48.dp)
                                ) {
                                    Icon(Icons.Filled.VolumeUp, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("تست صدای درس", maxLines = 2, textAlign = TextAlign.Center)
                                }
                                FilledTonalButton(
                                    onClick = { StudyAudioEngine.playChime(isBreakSound = true, volumeLevel = prefs.notifVolumeLevel) },
                                    shape = JpTokens.ButtonShape,
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minWidth = 136.dp, minHeight = 48.dp)
                                ) {
                                    Icon(Icons.Filled.VolumeUp, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("تست صدای استراحت", maxLines = 2, textAlign = TextAlign.Center)
                                }
                            }

                            Text("سطح ولوم صدای اعلان: ${PersianUtils.toPersianDigits(prefs.notifVolumeLevel)} از ۱۰", style = MaterialTheme.typography.labelMedium)
                            Slider(
                                value = prefs.notifVolumeLevel.toFloat(),
                                onValueChange = { v -> onUpdatePrefs { it.copy(notifVolumeLevel = v.toInt().coerceIn(1, 10)) } },
                                valueRange = 1f..10f,
                                steps = 8
                            )

                            Text("جهت متن در اعلان‌ها (راست / وسط / چپ):", style = MaterialTheme.typography.labelMedium)
                            ExpressiveConnectedToggleGroup(
                                items = TextAlignPref.entries,
                                selectedIndex = TextAlignPref.entries.indexOf(prefs.notifAlignment).coerceAtLeast(0),
                                onSelect = { _, al -> onUpdatePrefs { it.copy(notifAlignment = al) } },
                                labelProvider = { it.label },
                                minItemWidth = 84.dp
                            )

                            SettingSwitchRow("اعلان ثابت دائمی در نوار بالا", prefs.notifOngoingPinned) { v ->
                                onUpdatePrefs { it.copy(notifOngoingPinned = v) }
                            }
                            SettingSwitchRow("هشدار پیگیر (دست‌بردار نباشد تا ثبت کنی)", prefs.notifPersistentNag) { v ->
                                onUpdatePrefs { it.copy(notifPersistentNag = v) }
                            }
                            SettingSwitchRow("نمایش جزئیات تست و تحلیل داخل اعلان", prefs.notifShowTestsAndAnalysis) { v ->
                                onUpdatePrefs { it.copy(notifShowTestsAndAnalysis = v) }
                            }
                            SettingSwitchRow("ارسال اعلان انگیزشی آیه، حدیث و شعر", prefs.notifMotivationEnabled) { v ->
                                onUpdatePrefs { it.copy(notifMotivationEnabled = v) }
                            }
                        }
                    }
                }
            }

            // SECTION 2: 12 CIRCULAR PALETTES, DYNAMIC COLOR, FONTS, STATUS COLORS & AYAH CUSTOMIZATION
            2 -> {
                item(key = "theme_palette_card") {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("پالت رنگی، Dynamic Color و تم برنامه", style = MaterialTheme.typography.titleSmallEmphasized)
                            SettingSwitchRow("رنگ پویای اندروید (Dynamic Color / One UI)", prefs.dynamicColorEnabled) { v ->
                                onUpdatePrefs { it.copy(dynamicColorEnabled = v) }
                            }
                            ExpressiveConnectedToggleGroup(
                                items = ThemeMode.entries,
                                selectedIndex = ThemeMode.entries.indexOf(prefs.themeMode).coerceAtLeast(0),
                                onSelect = { _, tm -> onUpdatePrefs { it.copy(themeMode = tm) } },
                                labelProvider = { it.label },
                                minItemWidth = 84.dp
                            )

                            Text("۱۲ پالت رنگی شاداب و طبیعی (با انتخاب، Dynamic Color خاموش می‌شود):", style = MaterialTheme.typography.labelMedium)
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(ColorPalettePreset.entries, key = { it.key }) { pal ->
                                    val selected = !prefs.dynamicColorEnabled && prefs.palette == pal
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .background(Color(pal.primaryHex))
                                                .border(
                                                    width = if (selected) 3.dp else 0.dp,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    shape = CircleShape
                                                )
                                                .clickable {
                                                    onUpdatePrefs { it.copy(palette = pal, dynamicColorEnabled = false) }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (selected) Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                        }
                                        Text(pal.label.substringBefore(" "), style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                    }
                                }
                            }

                            Text("فونت اصلی برنامه و اعلان‌ها:", style = MaterialTheme.typography.labelLarge)
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(AppFontChoice.entries, key = { it.key }) { fc ->
                                    FilterChip(
                                        selected = prefs.appFont == fc,
                                        onClick = { onUpdatePrefs { it.copy(appFont = fc) } },
                                        label = { Text(fc.persianTitle, maxLines = 1, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = { fontPickerLauncher.launch(arrayOf("font/ttf", "font/otf", "application/octet-stream", "*/*")) },
                                shape = JpTokens.ButtonShape,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Filled.FontDownload, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("انتخاب فایل فونت دلخواه (.ttf / .otf) از حافظه گوشی", textAlign = TextAlign.Center)
                            }
                        }
                    }
                }

                item(key = "status_and_ayah_colors") {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("مدیریت رنگ عبارت‌های «نخواندم | ناقص | کامل»", style = MaterialTheme.typography.titleSmallEmphasized)
                            ColorSwatchRow("رنگ «نخواندم»", prefs.notReadColorHex, listOf(0xFFDC2626, 0xFFE11D48, 0xFF991B1B, 0xFFEA580C, 0xFF64748B)) { c ->
                                onUpdatePrefs { it.copy(notReadColorHex = c) }
                            }
                            ColorSwatchRow("رنگ «ناقص»", prefs.partialColorHex, listOf(0xFFD97706, 0xFFF59E0B, 0xFF2563EB, 0xFF7C3AED, 0xFF0891B2)) { c ->
                                onUpdatePrefs { it.copy(partialColorHex = c) }
                            }
                            ColorSwatchRow("رنگ «کامل خواندم»", prefs.doneColorHex, listOf(0xFF059669, 0xFF16A34A, 0xFF0B8A78, 0xFF0284C7, 0xFF4F46E5)) { c ->
                                onUpdatePrefs { it.copy(doneColorHex = c) }
                            }

                            Text("شخصی‌سازی آیات، احادیث و اشعار انگیزشی:", style = MaterialTheme.typography.titleSmallEmphasized)
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(AppFontChoice.entries, key = { "m_${it.key}" }) { fc ->
                                    FilterChip(
                                        selected = prefs.motivationFont == fc,
                                        onClick = { onUpdatePrefs { it.copy(motivationFont = fc) } },
                                        label = { Text(fc.persianTitle, maxLines = 1, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }
                            Text("فونت متون عربی و آیات قرآن (مستقل از متن فارسی):", style = MaterialTheme.typography.labelLarge)
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(AppFontChoice.entries, key = { "arb_${it.key}" }) { fc ->
                                    FilterChip(
                                        selected = prefs.arabicFont == fc,
                                        onClick = { onUpdatePrefs { it.copy(arabicFont = fc) } },
                                        label = { Text(fc.persianTitle, maxLines = 1, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }
                            ColorSwatchRow("رنگ متن آیه و شعر", prefs.motivationTextColorHex, listOf(0xFF0F172A, 0xFF064E3B, 0xFF1E3A8A, 0xFF7C2D12, 0xFF581C87)) { c ->
                                onUpdatePrefs { it.copy(motivationTextColorHex = c) }
                            }
                            ColorSwatchRow("رنگ پس‌زمینه کارت آیه", prefs.motivationCardBgHex, listOf(0xFFFFFBEB, 0xFFECFDF5, 0xFFF0F9FF, 0xFFF5F3FF, 0xFFFFF1F2)) { c ->
                                onUpdatePrefs { it.copy(motivationCardBgHex = c) }
                            }
                            ExpressiveConnectedToggleGroup(
                                items = TextAlignPref.entries,
                                selectedIndex = TextAlignPref.entries.indexOf(prefs.motivationAlignment).coerceAtLeast(0),
                                onSelect = { _, al -> onUpdatePrefs { it.copy(motivationAlignment = al) } },
                                labelProvider = { it.label },
                                minItemWidth = 84.dp
                            )
                            Text("مدل نمایش آیه و انگیزه در بالای صفحه اصلی:", style = MaterialTheme.typography.labelLarge)
                            ExpressiveConnectedToggleGroup(
                                items = MotivationDisplayStyle.entries,
                                selectedIndex = MotivationDisplayStyle.entries.indexOf(prefs.motivationDisplayStyle).coerceAtLeast(0),
                                onSelect = { _, st -> onUpdatePrefs { it.copy(motivationDisplayStyle = st) } },
                                labelProvider = { it.label },
                                minItemWidth = 104.dp
                            )
                            Text("چینش صفحه اصلی (برای جلوگیری از استرس زیاد بودن دروس):", style = MaterialTheme.typography.labelLarge)
                            ExpressiveConnectedToggleGroup(
                                items = HomeLayoutMode.entries,
                                selectedIndex = HomeLayoutMode.entries.indexOf(prefs.homeLayoutMode).coerceAtLeast(0),
                                onSelect = { _, hm -> onUpdatePrefs { it.copy(homeLayoutMode = hm) } },
                                labelProvider = { it.label },
                                minItemWidth = 104.dp
                            )
                        }
                    }
                }
            }

            // SECTION 3: SOLDIER-TEACHER CALIBRATION, RAMP-UP LEVEL & FULL BACKUP/RESTORE
            3 -> {
                item(key = "soldier_level_card") {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("سطح علمی و شروع پله‌پله (ضد دلزدگی!)", style = MaterialTheme.typography.titleSmallEmphasized)
                            StudentLevel.entries.forEach { lvl ->
                                val selected = prefs.studentLevel == lvl
                                Surface(
                                    shape = MaterialTheme.shapes.medium,
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(MaterialTheme.shapes.medium)
                                        .clickable { onSelectStudentLevel(lvl) }
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(lvl.label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                        Text(lvl.rampNote, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }

                            SettingSwitchRow("آشپزی خودم وقتی در مدرسه می‌مانم", prefs.needsCookingAtSchool) { v ->
                                onUpdatePrefs { it.copy(needsCookingAtSchool = v) }
                            }

                            Text("سقف مطالعه روزهای تعطیل و عید: ${PersianUtils.toPersianDigits(prefs.holidayMaxHours)} ساعت", style = MaterialTheme.typography.labelMedium)
                            Slider(
                                value = prefs.holidayMaxHours.toFloat(),
                                onValueChange = { v -> onUpdatePrefs { it.copy(holidayMaxHours = v.toInt().coerceIn(3, 12)) } },
                                valueRange = 3f..12f,
                                steps = 8
                            )

                            Text("ساعت بیداری و شروع مجاز اعلان‌ها: ${PersianUtils.formatHourMinute(prefs.wakeHour, 0)}", style = MaterialTheme.typography.labelMedium)
                            Slider(
                                value = prefs.wakeHour.toFloat(),
                                onValueChange = { v -> onUpdatePrefs { it.copy(wakeHour = v.toInt().coerceIn(4, 10)) } },
                                valueRange = 4f..10f,
                                steps = 5
                            )

                            val sleepLabelClock = if (prefs.sleepHour >= 24) "۰۰:۳۰" else PersianUtils.formatHourMinute(prefs.sleepHour, 30)
                            Text("ساعت خواب و سکوت کامل اعلان‌ها (عدم مزاحمت شبانه تا بیداری): $sleepLabelClock", style = MaterialTheme.typography.labelMedium)
                            Slider(
                                value = prefs.sleepHour.toFloat(),
                                onValueChange = { v -> onUpdatePrefs { it.copy(sleepHour = v.toInt().coerceIn(21, 24)) } },
                                valueRange = 21f..24f,
                                steps = 2
                            )
                            Text(
                                text = "در بازه سکوت شبانه (از $sleepLabelClock تا ${PersianUtils.formatHourMinute(prefs.wakeHour, 0)}) هیچ اعلان یا زنگی پخش نخواهد شد.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                item(key = "video_per_subject_card") {
                    var videoRefresh by remember { mutableIntStateOf(0) }
                    val videoSubjects = remember {
                        listOf(
                            "math_zero" to "ریاضی و آمار دهم تا دوازدهم",
                            "arabic_zero" to "عربی اختصاصی و ۱۴ صیغه",
                            "fonoon_zero" to "علوم و فنون (عروض و آرایه)",
                            "nahayi_general" to "زبان انگلیسی و فارسی نهایی"
                        )
                    }
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("فیلم آموزشی برای کدام درس‌ها می‌بینی؟", style = MaterialTheme.typography.titleSmallEmphasized)
                            Text(
                                "هر درسی را روشن کنی، برنامه زمان فیلم + ۱۰ دقیقه استراحت چشم می‌گذارد؛ هر درسی خاموش باشد فقط کتاب درسی و درسنامه می‌چیند.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            videoSubjects.forEach { (sid, label) ->
                                val enabled = remember(videoRefresh, sid) { prefsStore.usesVideoForSubject(sid) }
                                SettingSwitchRow(label, enabled) { v ->
                                    prefsStore.setUsesVideoForSubject(sid, v)
                                    videoRefresh++
                                    onShowMessage(if (v) "زمان فیلم آموزشی برای $label فعال شد." else "$label بدون فیلم برنامه‌ریزی می‌شود.")
                                }
                            }
                        }
                    }
                }

                item(key = "backup_restore_card") {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("پشتیبان‌گیری ابری و بکاپ فایل کامل (JSON)", style = MaterialTheme.typography.titleSmallEmphasized)
                            Text(
                                "تمام پیشرفت‌هایت همزمان در فضای ابری Firebase ذخیره می‌شوند و علاوه بر آن هر لحظه می‌توانی فایل بکاپ کامل روی گوشی بگیری یا بازیابی کنی.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        scope.launch {
                                            PdfAndBackupExporter.exportFullJsonBackupAndShare(context, prefsStore, allTasks)
                                                .onSuccess { onShowMessage("فایل بکاپ کامل آماده ذخیره و ارسال شد!") }
                                                .onFailure { onShowMessage("خطا در ساخت بکاپ: ${it.localizedMessage}") }
                                        }
                                    },
                                    shape = JpTokens.ButtonShape,
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minWidth = 136.dp, minHeight = 48.dp)
                                ) {
                                    Icon(Icons.Filled.Backup, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("بکاپ کامل", maxLines = 2, textAlign = TextAlign.Center)
                                }
                                FilledTonalButton(
                                    onClick = { backupRestoreLauncher.launch(arrayOf("application/json", "*/*")) },
                                    shape = JpTokens.ButtonShape,
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minWidth = 136.dp, minHeight = 48.dp)
                                ) {
                                    Icon(Icons.Filled.Restore, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("بازیابی بکاپ", maxLines = 2, textAlign = TextAlign.Center)
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "studio_bottom") { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun SettingSwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ColorSwatchRow(
    title: String,
    selectedHex: Long,
    options: List<Long>,
    onPick: (Long) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.labelMedium)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEach { hex ->
                val isSel = selectedHex == hex
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { onPick(hex) },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(hex))
                            .border(
                                width = if (isSel) 2.5.dp else 1.dp,
                                color = if (isSel) MaterialTheme.colorScheme.onSurface else Color.Gray.copy(alpha = 0.35f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSel) {
                            Icon(
                                Icons.Filled.Check,
                                null,
                                tint = if (hex == 0xFFFFFBEB || hex == 0xFFECFDF5 || hex == 0xFFF0F9FF || hex == 0xFFF5F3FF || hex == 0xFFFFF1F2) Color.Black else Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionStatusRow(
    title: String,
    subtitle: String,
    granted: Boolean,
    actionLabel: String,
    onAction: () -> Unit
) {
    val isDark = com.example.justplanner.ui.theme.LocalIsDark.current
    val surfaceColor = if (isDark) {
        if (granted) Color(0xFF064E3B).copy(alpha = 0.35f) else Color(0xFF7F1D1D).copy(alpha = 0.35f)
    } else {
        if (granted) Color(0xFFECFDF5) else Color(0xFFFEF2F2)
    }
    val titleTextColor = if (isDark) {
        if (granted) Color(0xFF6EE7B7) else Color(0xFFFCA5A5)
    } else {
        if (granted) Color(0xFF065F46) else Color(0xFF991B1B)
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = surfaceColor,
        border = BorderStroke(1.dp, if (granted) Color(0xFF10B981).copy(alpha = 0.35f) else Color(0xFFEF4444).copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "$title  ${if (granted) "✓" else "⚠️"}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = titleTextColor
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            FilledTonalButton(
                onClick = onAction,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(actionLabel, style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
        }
    }
}
