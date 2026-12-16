package com.example.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.calm.CalmTheme
import com.example.ui.components.BidiFormatter
import com.example.ui.theme.AppThemeController
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.rememberUiPrefs
import kotlin.math.roundToInt

/**
 * صفحهٔ تنظیمات ویجت (بازشدنی با نگه داشتن روی ویجت در One UI / لانچر یا زدن آیکون چرخ‌دنده).
 */
class StudyWidgetConfigureActivity : ComponentActivity() {

    private var appWidgetId: Int = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        val cancelResult = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        setResult(Activity.RESULT_CANCELED, cancelResult)

        setContent {
            val context = LocalContext.current
            val themeController = remember { AppThemeController(context) }
            val systemDark = isSystemInDarkTheme()
            val isDark = themeController.resolveIsDarkTheme(systemDark)

            DisposableEffect(isDark) {
                val barStyle = if (isDark) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    window.isNavigationBarContrastEnforced = false
                }
                onDispose {}
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyApplicationTheme(themeController = themeController) {
                    CalmTheme {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            color = MaterialTheme.colorScheme.background
                        ) {
                            StudyWidgetConfigureScreen(
                                initialConfig = remember(appWidgetId) {
                                    if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                                        WidgetPrefs.load(context, appWidgetId)
                                    } else {
                                        StudyWidgetConfig()
                                    }
                                },
                                isHostDarkMode = systemDark || isDark,
                                onCancel = { finish() },
                                onSave = { updatedConfig ->
                                    if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                                        WidgetPrefs.save(context, appWidgetId, updatedConfig)
                                        val manager = AppWidgetManager.getInstance(context)
                                        StudyWidgetProvider.updateWidget(context, manager, appWidgetId)
                                        val okResult = Intent().putExtra(
                                            AppWidgetManager.EXTRA_APPWIDGET_ID,
                                            appWidgetId
                                        )
                                        setResult(Activity.RESULT_OK, okResult)
                                    } else {
                                        StudyWidgetProvider.updateAllWidgets(context)
                                    }
                                    finish()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StudyWidgetConfigureScreen(
    initialConfig: StudyWidgetConfig,
    isHostDarkMode: Boolean,
    onCancel: () -> Unit,
    onSave: (StudyWidgetConfig) -> Unit
) {
    val context = LocalContext.current
    val uiPrefs = rememberUiPrefs()
    var config by remember { mutableStateOf(initialConfig) }
    val snapshot = remember(config.displayMode, config.dailyGoalMinutes, config.syncGoalFromPlanner, config.customNote) {
        StudyWidgetProvider.buildSnapshot(context, config)
    }

    BackHandler(onBack = onCancel)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                ),
                title = {
                    Column {
                        Text(
                            text = "تنظیمات ویجت مطالعه",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "فونت استاندارد، خوانایی در حالت مشکی و چیدمان بدون کشیدگی",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onCancel,
                        modifier = Modifier.testTag("widget_config_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "بازگشت"
                        )
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("widget_config_cancel_btn"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("انصراف")
                    }
                    Button(
                        onClick = { onSave(config) },
                        modifier = Modifier
                            .weight(2f)
                            .height(48.dp)
                            .testTag("widget_config_save_btn"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("ذخیره و اعمال روی ویجت", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                WidgetLivePreviewCard(
                    config = config,
                    snapshot = snapshot,
                    isHostDarkMode = isHostDarkMode,
                    preferAmoled = uiPrefs.amoledBlack || isHostDarkMode
                )

                SectionContainer(
                    title = "فونت فارسی ویجت",
                    icon = Icons.Filled.TextFields
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        WidgetFontChoice.entries.forEach { fontChoice ->
                            val selected = config.font == fontChoice
                            val fontCtx = androidx.compose.ui.platform.LocalContext.current
                            val previewFamily = remember(fontChoice) { widgetPreviewFontFamily(fontCtx, fontChoice) }
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { config = config.copy(font = fontChoice) }
                                    .testTag("widget_font_${fontChoice.name.lowercase()}"),
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                },
                                border = if (selected) {
                                    BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                                } else {
                                    null
                                }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = fontChoice.persianTitle,
                                            fontFamily = previewFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                        Text(
                                            text = "نمونه: روان‌شناسی یازدهم • ۱۵ دقیقه تمرکز پیوسته",
                                            fontFamily = previewFamily,
                                            fontWeight = FontWeight.Normal,
                                            fontSize = 12.sp,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                    }
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = "انتخاب‌شده",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                SectionContainer(
                    title = "ظاهر، حالت مشکی و شفافیت ویجت",
                    icon = Icons.Filled.Palette
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WidgetThemeStyle.entries.forEach { themeStyle ->
                            val selected = config.theme == themeStyle
                            val resolvedPreview = themeStyle.resolve(
                                isDarkMode = isHostDarkMode,
                                preferAmoled = uiPrefs.amoledBlack || isHostDarkMode
                            )
                            FilterChip(
                                selected = selected,
                                onClick = { config = config.copy(theme = themeStyle) },
                                modifier = Modifier.testTag("widget_theme_${themeStyle.name.lowercase()}"),
                                label = { Text(themeStyle.persianTitle) },
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(Color(resolvedPreview.bgStartColor))
                                            .border(
                                                width = 1.dp,
                                                color = Color(resolvedPreview.cardBorderColor),
                                                shape = CircleShape
                                            )
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors()
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "شفافیت پس‌زمینه: ${BidiFormatter.toPersianDigits(config.backgroundOpacityPercent.toString())}٪",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Slider(
                        value = config.backgroundOpacityPercent.toFloat(),
                        onValueChange = { v ->
                            config = config.copy(backgroundOpacityPercent = v.roundToInt().coerceIn(60, 100))
                        },
                        valueRange = 60f..100f,
                        steps = 7,
                        modifier = Modifier.testTag("widget_opacity_slider")
                    )
                }

                SectionContainer(
                    title = "چیدمان و محتوای ویجت",
                    icon = Icons.Filled.Tune
                ) {
                    Text(
                        text = "اندازهٔ نوشته‌ها",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WidgetTextScale.entries.forEach { ts ->
                            FilterChip(
                                selected = config.textScale == ts,
                                onClick = { config = config.copy(textScale = ts) },
                                modifier = Modifier.testTag("widget_scale_${ts.name.lowercase()}"),
                                label = { Text(ts.persianTitle) }
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "حالت نمایش کارت",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        WidgetDisplayMode.entries.forEach { mode ->
                            val selected = config.displayMode == mode
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { config = config.copy(displayMode = mode) }
                                    .testTag("widget_mode_${mode.name.lowercase()}"),
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.secondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = mode.persianTitle,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.onSecondaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                        Text(
                                            text = mode.subtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                    }
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (config.displayMode == WidgetDisplayMode.CUSTOM_MOTIVATION) {
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = config.customNote,
                            onValueChange = { config = config.copy(customNote = it) },
                            label = { Text("متن دلخواه روی ویجت") },
                            placeholder = { Text("مثال: روزی ۴۰ تست عربی و فنون تا عید") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("widget_custom_note_input")
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "نمایش دکمه‌های سریع پایین ویجت",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "شروع مطالعه و ثبت تکمیل گام فعال",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = config.showActionButtons,
                            onCheckedChange = { config = config.copy(showActionButtons = it) },
                            modifier = Modifier.testTag("widget_actions_switch")
                        )
                    }
                }

                SectionContainer(
                    title = "هدف مطالعه روزانه در ویجت",
                    icon = Icons.Filled.Settings
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "همگام‌سازی خودکار با برنامه‌ریز",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "استفاده از ساعت مطالعهٔ ثبت‌شده در برنامه‌ریز هوشمند",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = config.syncGoalFromPlanner,
                            onCheckedChange = { config = config.copy(syncGoalFromPlanner = it) },
                            modifier = Modifier.testTag("widget_sync_goal_switch")
                        )
                    }

                    if (!config.syncGoalFromPlanner) {
                        Spacer(Modifier.height(10.dp))
                        val presets = listOf(60, 90, 120, 180, 240, 300)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            presets.forEach { mins ->
                                FilterChip(
                                    selected = config.dailyGoalMinutes == mins,
                                    onClick = { config = config.copy(dailyGoalMinutes = mins) },
                                    modifier = Modifier.testTag("widget_goal_$mins"),
                                    label = {
                                        Text("${BidiFormatter.toPersianDigits(mins.toString())} دقیقه")
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun SectionContainer(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(19.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun WidgetLivePreviewCard(
    config: StudyWidgetConfig,
    snapshot: StudyWidgetProvider.Companion.WidgetSnapshot,
    isHostDarkMode: Boolean,
    preferAmoled: Boolean
) {
    val previewContext = androidx.compose.ui.platform.LocalContext.current
    // «پیکسل» همان رنگ‌های واقعی ابزارک (رنگ پویای گوشی) را در پیش‌نمایش نشان می‌دهد.
    val theme = if (config.theme == WidgetThemeStyle.AUTO_SYSTEM) pixelTheme(previewContext, isHostDarkMode)
    else config.theme.resolve(isDarkMode = isHostDarkMode, preferAmoled = preferAmoled)
    val alphaFactor = config.backgroundOpacityPercent / 100f
    val previewFamily = remember(config.font) { widgetPreviewFontFamily(previewContext, config.font) }
    val scale = config.textScale.multiplier

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(theme.bgStartColor).copy(alpha = alphaFactor),
                        Color(theme.bgEndColor).copy(alpha = alphaFactor)
                    )
                )
            )
            .border(
                width = 1.2.dp,
                color = Color(theme.cardBorderColor),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(14.dp)
            .testTag("widget_live_preview")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = snapshot.headerLine,
                    fontFamily = previewFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = (11.2f * scale).sp,
                    color = Color(theme.accentColor),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color(theme.secondaryBtnBgColor))
                            .border(1.dp, Color(theme.cardBorderColor).copy(alpha = 0.6f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = null,
                            tint = Color(theme.primaryTextColor),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color(theme.secondaryBtnBgColor))
                            .border(1.dp, Color(theme.cardBorderColor).copy(alpha = 0.6f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = null,
                            tint = Color(theme.primaryTextColor),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(theme.innerSurfaceColor))
                    .border(
                        width = 1.dp,
                        color = Color(theme.cardBorderColor).copy(alpha = 0.55f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = snapshot.titleLine,
                    fontFamily = previewFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (14.5f * scale).sp,
                    color = Color(theme.primaryTextColor),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = snapshot.subtitleLine,
                    fontFamily = previewFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = (11.6f * scale).sp,
                    color = Color(theme.secondaryTextColor),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            LinearProgressIndicator(
                progress = { snapshot.progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(CircleShape),
                color = Color(theme.accentColor),
                trackColor = Color(theme.progressTrackColor)
            )
            Text(
                text = snapshot.progressLine,
                fontFamily = previewFamily,
                fontWeight = FontWeight.Medium,
                fontSize = (11.0f * scale).sp,
                color = Color(theme.secondaryTextColor)
            )

            if (config.showActionButtons) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(35.dp)
                            .clip(CircleShape)
                            .background(Color(theme.accentColor)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "شروع مطالعه",
                            fontFamily = previewFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = (11.6f * scale).sp,
                            color = Color(theme.accentTextColor)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(35.dp)
                            .clip(CircleShape)
                            .background(Color(theme.secondaryBtnBgColor))
                            .border(
                                1.dp,
                                Color(theme.cardBorderColor).copy(alpha = 0.6f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (snapshot.hasPendingTask) "تکمیل گام فعلی ✓" else "مشاهدهٔ برنامه",
                            fontFamily = previewFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = (11.4f * scale).sp,
                            color = Color(theme.secondaryBtnTextColor)
                        )
                    }
                }
            }
        }
    }
}

/** پیش‌نمایش قلم ویجت: قلم داخلی، فونت گوشی، یا «همان فونت برنامه» (قلم انتخابی برنامه؛ پیش‌فرض فونت گوشی). */
internal fun widgetPreviewFontFamily(context: android.content.Context, choice: WidgetFontChoice): FontFamily = when {
    choice.isBundled -> FontFamily(
        Font(choice.regularRes, FontWeight.Normal),
        Font(choice.mediumRes, FontWeight.Medium),
        Font(choice.boldRes, FontWeight.Bold)
    )
    choice == WidgetFontChoice.SYSTEM -> FontFamily.Default
    else -> {
        val (preset, customPath) = com.example.ui.theme.AppThemeController.readFontSelection(context)
        customPath?.let { p ->
            runCatching { FontFamily(androidx.compose.ui.text.font.Typeface(android.graphics.Typeface.createFromFile(p))) }.getOrNull()
        } ?: preset.toFontFamily()
    }
}
