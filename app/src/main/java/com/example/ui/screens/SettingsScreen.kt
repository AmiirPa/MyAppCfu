@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.BuildConfig
import com.example.data.firebase.onGoogleSignInClicked
import com.example.data.firebase.signOut
import com.example.ui.calm.BackHeader
import com.example.ui.calm.CalmCard
import com.example.ui.calm.GroupCard
import com.example.ui.calm.GroupDivider
import com.example.ui.calm.GroupRow
import com.example.ui.calm.LocalCalmPrefs
import com.example.ui.calm.PathStage
import com.example.ui.calm.Tone
import com.example.ui.calm.MinimalDivider
import com.example.ui.calm.MinimalListRow
import com.example.ui.calm.ScreenPadding
import com.example.ui.calm.SectionLabel
import com.example.ui.components.BidiFormatter
import com.example.ui.theme.AppColorPalette
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.BuiltInFontPreset
import com.example.ui.theme.DiacriticsColorPalette
import com.example.ui.theme.HighlighterColorPalette
import com.example.ui.theme.LocalAppThemeController
import com.example.ui.theme.TextAlignmentPreset
import com.example.ui.theme.UnderlineColorPalette
import java.io.File
import java.io.FileInputStream

/*
 * تنظیمات نسخهٔ ۶
 * --------------
 * یک صفحهٔ اصلی کوتاه با هفت دستهٔ روشن؛ هر دسته زیرصفحهٔ خودش را دارد.
 * گزینه‌های تکراری ادغام شده‌اند (اندازهٔ متن، پالت، مشکی خالص، کاهش حرکت/سطح انیمیشن)
 * و هیچ گزینه‌ای حذف نشده است. فهرست کامل جابه‌جایی‌ها در redesign-notes.md آمده است.
 */
private enum class SettingsPage(val title: String) {
    MAIN("تنظیمات"),
    APPEARANCE("ظاهر و نمایش"),
    READING("متن و خواندن"),
    STUDY("درس و مطالعه"),
    HOME_NAV("صفحهٔ امروز و نوار پایین"),
    MOTION("حرکت و لمس"),
    ACCOUNT("حساب و همگام‌سازی"),
    DATA("داده، پشتیبان و عیب‌یابی"),
    PALETTE("همهٔ پالت‌های رنگی"),
    FONT("انتخاب فونت"),
    DIAGNOSTICS("ثبت خطا و عیب‌یاب")
}

private fun SettingsPage.parent(): SettingsPage = when (this) {
    SettingsPage.MAIN -> SettingsPage.MAIN
    SettingsPage.PALETTE -> SettingsPage.APPEARANCE
    SettingsPage.FONT -> SettingsPage.READING
    SettingsPage.DIAGNOSTICS -> SettingsPage.DATA
    else -> SettingsPage.MAIN
}

@Composable
fun SettingsScreen(
    currentUserId: String? = null,
    userDisplayName: String? = null,
    onBack: () -> Unit = {},
    onShowMessage: (String) -> Unit,
    initialPage: String? = null
) {
    val context = LocalContext.current
    val themeController = LocalAppThemeController.current

    var showResetDialog by remember { mutableStateOf(false) }
    val startPage = remember(initialPage) {
        when (initialPage) {
            "home" -> SettingsPage.HOME_NAV
            null -> SettingsPage.MAIN
            else -> SettingsPage.entries.firstOrNull { it.name.equals(initialPage, ignoreCase = true) } ?: SettingsPage.MAIN
        }
    }
    var currentPageName by rememberSaveable { mutableStateOf(startPage.name) }
    val currentPage = SettingsPage.valueOf(currentPageName)
    // اگر صفحه مستقیماً روی یک دسته باز شده باشد، «بازگشت» از همان دسته خارج می‌شود.
    val openedDirectly = startPage != SettingsPage.MAIN

    val navigateBack: () -> Unit = {
        when {
            currentPage == SettingsPage.MAIN -> onBack()
            openedDirectly && currentPage == startPage -> onBack()
            else -> currentPageName = currentPage.parent().name
        }
    }
    BackHandler(enabled = currentPage != SettingsPage.MAIN && !(openedDirectly && currentPage == startPage)) {
        navigateBack()
    }

    val fontPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            themeController.importCustomFontFromUri(uri)
                .onSuccess { fileName ->
                    currentPageName = SettingsPage.READING.name
                    onShowMessage("فونت «$fileName» فعال شد.")
                }
                .onFailure {
                    onShowMessage("فایل فونت معتبر (.ttf یا .otf) انتخاب کنید.")
                }
        }
    }

    val apkFileName = "Sefr_Ta_Farhangian_v${BuildConfig.VERSION_NAME}.apk"
    val apkExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.android.package-archive")
    ) { targetUri ->
        if (targetUri != null) {
            runCatching {
                val sourceApk = File(context.applicationInfo.sourceDir)
                FileInputStream(sourceApk).use { input ->
                    context.contentResolver.openOutputStream(targetUri)?.use { output ->
                        input.copyTo(output)
                    }
                }
            }.onSuccess {
                onShowMessage("فایل نصبی ذخیره شد.")
            }.onFailure {
                onShowMessage("خطا در ذخیرهٔ فایل نصبی.")
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("بازنشانی تنظیمات", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) },
            text = {
                Text(
                    "همهٔ تنظیمات ظاهر، فونت و مطالعه به حالت پیش‌فرض برگردند؟",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showResetDialog = false
                    themeController.resetAllAppearanceToStandard()
                    onShowMessage("تنظیمات به حالت پیش‌فرض برگشت.")
                }) { Text("بازنشانی", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { showResetDialog = false }) { Text("انصراف") } }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        BackHeader(title = currentPage.title, onBack = navigateBack)
        Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            androidx.compose.animation.AnimatedContent(
                targetState = currentPage,
                transitionSpec = {
                    val forward = targetState.ordinal > initialState.ordinal && targetState != SettingsPage.MAIN
                    val d = if (forward) -1 else 1
                    (androidx.compose.animation.slideInHorizontally(tween(280)) { d * it / 8 } + androidx.compose.animation.fadeIn(tween(280))) togetherWith
                        androidx.compose.animation.fadeOut(tween(160))
                },
                label = "settingsPages"
            ) { page ->
                when (page) {
                    SettingsPage.MAIN -> SettingsMainPage(
                        currentUserId = currentUserId,
                        onOpen = { currentPageName = it.name }
                    )
                    SettingsPage.APPEARANCE -> AppearancePage(onOpenPalette = { currentPageName = SettingsPage.PALETTE.name })
                    SettingsPage.READING -> ReadingPage(onOpenFont = { currentPageName = SettingsPage.FONT.name })
                    SettingsPage.STUDY -> StudyPage()
                    SettingsPage.HOME_NAV -> HomeAndNavPage(onShowMessage = onShowMessage)
                    SettingsPage.MOTION -> MotionPage()
                    SettingsPage.ACCOUNT -> AccountPage(currentUserId, userDisplayName, onShowMessage)
                    SettingsPage.DATA -> DataPage(
                        onExportApk = { apkExportLauncher.launch(apkFileName) },
                        onOpenDiagnostics = { currentPageName = SettingsPage.DIAGNOSTICS.name },
                        onResetAll = { showResetDialog = true },
                        onShowMessage = onShowMessage
                    )
                    SettingsPage.PALETTE -> PalettePickerPage(
                        selectedPalette = themeController.selectedColorPalette,
                        useDynamicColor = themeController.useDynamicColor,
                        onSelect = { palette ->
                            themeController.selectColorPalette(palette)
                            currentPageName = SettingsPage.APPEARANCE.name
                        }
                    )
                    SettingsPage.FONT -> FontPickerPage(
                        selectedPreset = themeController.selectedFontPreset,
                        customFontName = themeController.customFontName,
                        forceBold = themeController.isBoldTextEnabled,
                        onSelectPreset = { preset ->
                            themeController.selectBuiltInFontPreset(preset)
                            currentPageName = SettingsPage.READING.name
                            onShowMessage("فونت «${preset.persianTitle}» فعال شد.")
                        },
                        onImportCustomFont = {
                            fontPickerLauncher.launch(arrayOf("font/*", "application/x-font-ttf", "application/x-font-otf", "*/*"))
                        },
                        onResetCustomFont = {
                            themeController.resetToDefaultFont()
                            currentPageName = SettingsPage.READING.name
                            onShowMessage("فونت پیش‌فرض فعال شد.")
                        }
                    )
                    SettingsPage.DIAGNOSTICS -> DiagnosticsPage(onShowMessage = onShowMessage)
                }
            }
        }
    }
}

/* ───────── قطعات مشترک ───────── */

/** کارت گروه تنظیمات: پس‌زمینهٔ سطح با کادر ظریف؛ ردیف‌ها بدون جداکنندهٔ اضافه کنار هم. */
@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    CalmCard(
        modifier = Modifier.padding(horizontal = ScreenPadding),
        contentPadding = PaddingValues(vertical = 4.dp),
        content = content
    )
}

@Composable
private fun SettingsPageColumn(tag: String, content: LazyListScope.() -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 640.dp)
            .testTag(tag),
        contentPadding = PaddingValues(top = 0.dp, bottom = 48.dp),
        content = content
    )
}

@Composable
private fun InCardDivider() {
    androidx.compose.material3.HorizontalDivider(
        modifier = Modifier.padding(horizontal = ScreenPadding),
        thickness = 0.5.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
    )
}

/* ───────── صفحهٔ اصلی ───────── */

@Composable
private fun SettingsMainPage(currentUserId: String?, onOpen: (SettingsPage) -> Unit) {
    val themeController = LocalAppThemeController.current
    val ui = com.example.ui.theme.rememberUiPrefs()
    val prefs = LocalCalmPrefs.current
    val modeLabel = if (themeController.themeMode == AppThemeMode.DARK && ui.amoledBlack) "مشکی خالص" else themeController.themeMode.shortTitle
    val paletteLabel = if (themeController.useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) "رنگ پویا" else themeController.selectedColorPalette.persianTitle
    SettingsPageColumn("settings_screen") {
        item { SectionLabel("شخصی‌سازی") }
        item {
            GroupCard {
                GroupRow(
                    title = SettingsPage.APPEARANCE.title,
                    subtitle = "$modeLabel • $paletteLabel",
                    icon = Icons.Filled.Palette,
                    tint = Tone.secondary,
                    onClick = { onOpen(SettingsPage.APPEARANCE) },
                    modifier = Modifier.testTag("settings_group_appearance")
                )
                GroupDivider()
                GroupRow(
                    title = SettingsPage.READING.title,
                    subtitle = "${themeController.customFontName ?: themeController.selectedFontPreset.persianTitle} • ${BidiFormatter.applyPreferredDigits("${(themeController.fontScale * 100).toInt()}٪")}",
                    icon = Icons.Filled.TextFields,
                    tint = Tone.primary,
                    onClick = { onOpen(SettingsPage.READING) },
                    modifier = Modifier.testTag("settings_group_reading")
                )
                GroupDivider()
                GroupRow(
                    title = SettingsPage.STUDY.title,
                    subtitle = "شروع ${prefs.startStage.label.removePrefix("از ")} • هدف ${BidiFormatter.applyPreferredDigits(themeController.dailyStudyGoalMinutes.toString())} دقیقه",
                    icon = Icons.Filled.School,
                    tint = Tone.secondary,
                    onClick = { onOpen(SettingsPage.STUDY) },
                    modifier = Modifier.testTag("settings_group_study")
                )
                GroupDivider()
                GroupRow(
                    title = SettingsPage.HOME_NAV.title,
                    subtitle = "چیدمان بخش‌ها، برچسب و شکل نوار",
                    icon = Icons.Filled.Dashboard,
                    tint = Tone.primary,
                    onClick = { onOpen(SettingsPage.HOME_NAV) },
                    modifier = Modifier.testTag("settings_group_home")
                )
                GroupDivider()
                GroupRow(
                    title = SettingsPage.MOTION.title,
                    subtitle = "انیمیشن: ${ui.animationLevel.label} • لرزش ${if (ui.hapticsEnabled) "روشن" else "خاموش"}",
                    icon = Icons.Filled.Animation,
                    tint = Tone.tertiary,
                    onClick = { onOpen(SettingsPage.MOTION) },
                    modifier = Modifier.testTag("settings_group_motion")
                )
            }
        }
        item { SectionLabel("حساب و سیستم") }
        item {
            GroupCard {
                GroupRow(
                    title = SettingsPage.ACCOUNT.title,
                    subtitle = if (currentUserId != null) "متصل و همگام" else "ذخیره روی دستگاه • اتصال اختیاری به گوگل",
                    icon = Icons.Filled.CloudSync,
                    tint = Tone.tertiary,
                    onClick = { onOpen(SettingsPage.ACCOUNT) },
                    modifier = Modifier.testTag("settings_group_account")
                )
                GroupDivider()
                GroupRow(
                    title = SettingsPage.DATA.title,
                    subtitle = "حافظهٔ موقت، فایل نصبی، گزارش خطا و بازنشانی",
                    icon = Icons.Filled.Storage,
                    tint = Tone.neutral,
                    onClick = { onOpen(SettingsPage.DATA) },
                    modifier = Modifier.testTag("settings_group_data")
                )
            }
        }
        item {
            Text(
                text = BidiFormatter.formatMixedPersianText("صفر تا فرهنگیان • نسخهٔ ${BuildConfig.VERSION_NAME}"),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth().padding(top = 28.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

/* ───────── ظاهر و نمایش ───────── */

@Composable
private fun AppearancePage(onOpenPalette: () -> Unit) {
    val themeController = LocalAppThemeController.current
    val ui = com.example.ui.theme.rememberUiPrefs()
    val colors = MaterialTheme.colorScheme
    SettingsPageColumn("settings_appearance") {
        item { SectionLabel("حالت نمایش") }
        item {
            SettingsCard {
                // خودکار / روز / شب / مشکی خالص (AMOLED) — جایگزین کلید جداگانهٔ «مشکی خالص»
                val modes = AppThemeMode.entries
                val selected = if (themeController.themeMode == AppThemeMode.DARK && ui.amoledBlack) modes.size
                else modes.indexOf(themeController.themeMode).coerceAtLeast(0)
                Spacer(Modifier.height(10.dp))
                SettingsSegmentedControl(
                    options = modes.map { it.shortTitle } + "مشکی",
                    tags = modes.map { "theme_mode_${it.name.lowercase()}" } + "theme_mode_amoled",
                    selectedIndex = selected,
                    onSelect = { i ->
                        if (i == modes.size) {
                            themeController.updateThemeMode(AppThemeMode.DARK)
                            ui.updateAmoled(true)
                        } else {
                            themeController.updateThemeMode(modes[i])
                            ui.updateAmoled(false)
                        }
                    }
                )
                Text(
                    "«مشکی» برای صفحه‌های OLED و صرفه‌جویی باتری است.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 10.dp)
                )
            }
        }
        item { SectionLabel("رنگ") }
        item {
            SettingsCard {
                // همهٔ رنگ‌ها با حاشیهٔ یکدست و بدون بریدگی لبهٔ کارت، در چند ردیف (به‌جای نوار افقیِ بریده).
                androidx.compose.foundation.layout.FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    AppColorPalette.entries.forEach { palette ->
                        val sel = !themeController.useDynamicColor && themeController.selectedColorPalette == palette
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(palette.previewPrimary)
                                .then(if (sel) Modifier.border(3.dp, colors.onBackground.copy(alpha = 0.75f), CircleShape) else Modifier)
                                .clickable { themeController.selectColorPalette(palette) }
                                .testTag("accent_${palette.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (sel) Icon(Icons.Filled.Check, contentDescription = palette.persianTitle, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                InCardDivider()
                SettingsPaletteRow(
                    title = "همهٔ پالت‌ها با توضیح",
                    value = if (themeController.useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) "پویا" else themeController.selectedColorPalette.persianTitle,
                    swatch = if (themeController.useDynamicColor) colors.primary else themeController.selectedColorPalette.previewPrimary,
                    onClick = onOpenPalette
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    InCardDivider()
                    SettingsSwitchRow(
                        title = "رنگ پویا",
                        subtitle = "هماهنگ با تصویر زمینهٔ گوشی",
                        checked = themeController.useDynamicColor,
                        onCheckedChange = { themeController.updateDynamicColor(it) },
                        switchTag = "dynamic_color_switch"
                    )
                }
                InCardDivider()
                SettingsSwitchRow(
                    title = "گرادیان‌های ملایم",
                    subtitle = "در دکمهٔ اصلی و نوارهای پیشرفت",
                    checked = ui.gradientAccents,
                    onCheckedChange = { ui.updateGradientAccents(it) },
                    switchTag = "gradient_switch"
                )
            }
        }
        item { SectionLabel("شکل و چیدمان") }
        item {
            SettingsCard {
                val styles = com.example.ui.theme.CardCornerStyle.entries
                SettingsInlineSegmentRow(
                    title = "گوشهٔ کارت‌ها",
                    options = styles.map { it.label },
                    tags = styles.map { "corner_${it.name.lowercase()}" },
                    selectedIndex = styles.indexOf(ui.cornerStyle),
                    onSelect = { ui.updateCornerStyle(styles[it]) }
                )
                InCardDivider()
                val ds = com.example.ui.theme.UiDensity.entries
                SettingsInlineSegmentRow(
                    title = "تراکم فهرست‌ها",
                    options = ds.map { it.label },
                    tags = ds.map { "density_${it.name.lowercase()}" },
                    selectedIndex = ds.indexOf(ui.density),
                    onSelect = { ui.updateDensity(ds[it]) }
                )
            }
        }
        item { SectionLabel("تصاویر و پس‌زمینه") }
        item {
            SettingsCard {
                SettingsSwitchRow(
                    title = "تصاویر برداری",
                    subtitle = "تصویر متحرک هر درس",
                    checked = ui.showIllustrations,
                    onCheckedChange = { ui.updateShowIllustrations(it) },
                    switchTag = "illustrations_switch"
                )
                InCardDivider()
                Text(
                    text = "پس‌زمینه",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = colors.onSurface,
                    modifier = Modifier.padding(start = ScreenPadding, end = ScreenPadding, top = 14.dp)
                )
                androidx.compose.foundation.layout.FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    com.example.ui.theme.BackgroundStyle.entries.forEach { bg ->
                        androidx.compose.material3.FilterChip(
                            selected = ui.backgroundStyle == bg,
                            onClick = { ui.updateBackgroundStyle(bg) },
                            label = { Text(bg.label) },
                            modifier = Modifier.testTag("bg_${bg.name.lowercase()}")
                        )
                    }
                }
            }
        }
    }
}

/* ───────── متن و خواندن ───────── */

@Composable
private fun ReadingPage(onOpenFont: () -> Unit) {
    val themeController = LocalAppThemeController.current
    val prefs = LocalCalmPrefs.current
    SettingsPageColumn("settings_reading") {
        item { SectionLabel("فونت و اندازه") }
        item {
            SettingsCard {
                MinimalListRow(
                    title = "فونت",
                    trailingText = themeController.customFontName ?: themeController.selectedFontPreset.persianTitle,
                    onClick = onOpenFont,
                    modifier = Modifier.testTag("open_font_popup_btn")
                )
                InCardDivider()
                SettingsSliderRow(
                    title = "اندازهٔ متن برنامه",
                    valueText = BidiFormatter.applyPreferredDigits("${(themeController.fontScale * 100).toInt()}٪"),
                    value = themeController.fontScale,
                    valueRange = 0.80f..1.35f,
                    onValueChange = { themeController.updateFontScale(it) },
                    sliderTag = "font_scale_slider"
                )
                InCardDivider()
                val scales = listOf(0.9f, 1f, 1.15f)
                SettingsInlineSegmentRow(
                    title = "اندازهٔ متن درس",
                    options = listOf("کوچک", "معمولی", "بزرگ"),
                    tags = listOf("reading_scale_small", "reading_scale_normal", "reading_scale_large"),
                    selectedIndex = scales.indexOfFirst { kotlin.math.abs(it - prefs.readingScale) < 0.01f }.let { if (it < 0) 1 else it },
                    onSelect = { prefs.updateReadingScale(scales[it]) }
                )
                InCardDivider()
                SettingsInlineSegmentRow(
                    title = "ضخامت نوشته",
                    options = listOf("معمولی", "متوسط", "پررنگ"),
                    tags = listOf("font_weight_regular", "font_weight_medium", "font_weight_bold"),
                    selectedIndex = themeController.fontWeightLevel.coerceIn(0, 2),
                    onSelect = { themeController.updateFontWeightLevel(it) }
                )
                InCardDivider()
                SettingsSwitchRow(
                    title = "پررنگ کردن کل متون",
                    checked = themeController.isBoldTextEnabled,
                    onCheckedChange = { themeController.updateBoldText(it) },
                    switchTag = "bold_text_switch"
                )
            }
        }
        item { SectionLabel("فاصله و تراز") }
        item {
            SettingsCard {
                SettingsSliderRow(
                    title = "فاصلهٔ بین خطوط",
                    valueText = BidiFormatter.applyPreferredDigits("${(themeController.lineSpacingScale * 100).toInt()}٪"),
                    value = themeController.lineSpacingScale,
                    valueRange = 0.85f..1.50f,
                    onValueChange = { themeController.updateLineSpacingScale(it) },
                    sliderTag = "line_spacing_slider"
                )
                InCardDivider()
                SettingsSliderRow(
                    title = "فاصلهٔ پاراگراف‌ها",
                    valueText = BidiFormatter.applyPreferredDigits("${themeController.textVerticalSpacingDp.toInt()}"),
                    value = themeController.textVerticalSpacingDp,
                    valueRange = 0f..14f,
                    onValueChange = { themeController.updateTextVerticalSpacing(it) },
                    sliderTag = "vertical_spacing_slider"
                )
                InCardDivider()
                val alignments = TextAlignmentPreset.entries
                SettingsInlineSegmentRow(
                    title = "تراز متن",
                    options = alignments.map { it.title },
                    tags = alignments.map { "text_align_${it.id}" },
                    selectedIndex = alignments.indexOf(themeController.textAlignmentPreset).coerceAtLeast(0),
                    onSelect = { themeController.selectTextAlignmentPreset(alignments[it]) }
                )
                InCardDivider()
                val tableModes = listOf("AUTO", "TABLE_SCROLL", "CARDS")
                SettingsInlineSegmentRow(
                    title = "نمایش جدول‌ها",
                    options = listOf("خودکار", "جدول", "کارت"),
                    tags = listOf("table_mode_auto", "table_mode_scroll", "table_mode_cards"),
                    selectedIndex = tableModes.indexOf(themeController.tableDisplayPreference).coerceAtLeast(0),
                    onSelect = { themeController.updateTableDisplayPreference(tableModes[it]) }
                )
            }
        }
        item { SectionLabel("زبان و اعداد") }
        item {
            SettingsCard {
                SettingsInlineSegmentRow(
                    title = themeController.tr("زبان", "Language"),
                    options = listOf("فارسی", "English"),
                    tags = listOf("lang_mode_fa", "lang_mode_en"),
                    selectedIndex = if (themeController.appLanguage == "en") 1 else 0,
                    onSelect = { idx -> themeController.updateAppLanguage(if (idx == 1) "en" else "fa") }
                )
                InCardDivider()
                SettingsInlineSegmentRow(
                    title = "اعداد",
                    options = listOf("فارسی ۱۲۳", "انگلیسی 123"),
                    tags = listOf("digits_mode_persian", "digits_mode_english"),
                    selectedIndex = if (themeController.usePersianDigits) 0 else 1,
                    onSelect = { themeController.updatePersianDigits(it == 0) }
                )
            }
        }
    }
}

/* ───────── درس و مطالعه ───────── */

@Composable
private fun StudyPage() {
    val themeController = LocalAppThemeController.current
    val prefs = LocalCalmPrefs.current
    SettingsPageColumn("settings_study") {
        item { SectionLabel("مسیر و هدف") }
        item {
            SettingsCard {
                SettingsInlineSegmentRow(
                    title = "نقطهٔ شروع مسیر یادگیری",
                    options = listOf("دبستان", "متوسطه ۱", "متوسطه ۲"),
                    tags = listOf("start_stage_elementary", "start_stage_middle", "start_stage_high"),
                    selectedIndex = when (prefs.startStage) {
                        PathStage.ELEMENTARY -> 0
                        PathStage.MIDDLE -> 1
                        PathStage.HIGH -> 2
                    },
                    onSelect = {
                        prefs.updateStartStage(
                            when (it) {
                                0 -> PathStage.ELEMENTARY
                                1 -> PathStage.MIDDLE
                                else -> PathStage.HIGH
                            }
                        )
                    }
                )
                InCardDivider()
                SettingsSliderRow(
                    title = "هدف مطالعهٔ روزانه",
                    valueText = BidiFormatter.applyPreferredDigits("${themeController.dailyStudyGoalMinutes} دقیقه"),
                    value = themeController.dailyStudyGoalMinutes.toFloat(),
                    valueRange = 15f..480f,
                    onValueChange = { v -> themeController.updateDailyStudyGoalMinutes(((v / 15f).toInt() * 15).coerceIn(15, 480)) },
                    sliderTag = "daily_goal_slider"
                )
            }
        }
        item { SectionLabel("داخل درس") }
        item {
            SettingsCard {
                SettingsSwitchRow(
                    title = "نمایش پیش‌نیازهای درس",
                    checked = themeController.showPrerequisitesBeforeLesson,
                    onCheckedChange = { themeController.updateShowPrerequisitesBeforeLesson(it) },
                    switchTag = "show_prerequisites_switch"
                )
                InCardDivider()
                SettingsSwitchRow(
                    title = "نکات حفظی و رمزگذاری",
                    subtitle = "رمزهای حفظ داخل متن درس",
                    checked = themeController.showMnemonicsAndMemoryTricks,
                    onCheckedChange = { themeController.updateShowMnemonicsAndMemoryTricks(it) },
                    switchTag = "show_mnemonics_switch"
                )
            }
        }
        item { SectionLabel("نشانه‌گذاری متن") }
        item {
            SettingsCard {
                val currentHlLevel = if (themeController.isHighlighterEnabled) themeController.highlightIntensity.coerceIn(0, 2) else 0
                SettingsInlineSegmentRow(
                    title = "هایلایت نکات",
                    options = listOf("خاموش", "ملایم", "متوسط"),
                    tags = listOf("highlight_intensity_0", "highlight_intensity_1", "highlight_intensity_2"),
                    selectedIndex = currentHlLevel,
                    onSelect = { themeController.updateHighlightIntensity(it) }
                )
                if (currentHlLevel > 0) {
                    SwatchStrip(
                        items = HighlighterColorPalette.entries.map {
                            SwatchOption(
                                id = "highlighter_color_${it.id}",
                                label = it.title,
                                color = it.previewSwatch,
                                selected = themeController.selectedHighlighterPalette == it,
                                onClick = { themeController.selectHighlighterPalette(it) }
                            )
                        }
                    )
                }
                InCardDivider()
                SettingsSwitchRow(
                    title = "خط زیر نکات مهم",
                    checked = themeController.isUnderlineKeyPointsEnabled,
                    onCheckedChange = { themeController.updateUnderlineKeyPoints(it) },
                    switchTag = "underline_keypoints_switch"
                )
                if (themeController.isUnderlineKeyPointsEnabled) {
                    SwatchStrip(
                        items = UnderlineColorPalette.entries.map {
                            SwatchOption(
                                id = "underline_color_${it.id}",
                                label = it.title,
                                color = it.lightColor,
                                selected = themeController.selectedUnderlinePalette == it,
                                onClick = { themeController.selectUnderlinePalette(it) }
                            )
                        }
                    )
                }
                InCardDivider()
                SettingsSwitchRow(
                    title = "اعراب رنگی عربی",
                    subtitle = "تفکیک فتحه، کسره و ضمه",
                    checked = themeController.isColoredDiacriticsEnabled,
                    onCheckedChange = { themeController.updateColoredDiacritics(it) },
                    switchTag = "colored_diacritics_switch"
                )
                if (themeController.isColoredDiacriticsEnabled) {
                    SwatchStrip(
                        items = DiacriticsColorPalette.entries.map {
                            SwatchOption(
                                id = "diacritic_palette_${it.id}",
                                label = it.title,
                                color = it.previewColor,
                                selected = themeController.selectedDiacriticsPalette == it,
                                onClick = { themeController.selectDiacriticsPalette(it) }
                            )
                        }
                    )
                }
            }
        }
    }
}

/* ───────── صفحهٔ امروز و نوار پایین ───────── */

@Composable
private fun HomeAndNavPage(onShowMessage: (String) -> Unit) {
    val ui = com.example.ui.theme.rememberUiPrefs()
    val colors = MaterialTheme.colorScheme
    SettingsPageColumn("settings_home_nav") {
        item { SectionLabel("بخش‌های صفحهٔ امروز") }
        item {
            SettingsCard {
                ui.homeOrder.forEachIndexed { idx, section ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .padding(start = ScreenPadding, end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = section.label,
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (section in ui.hiddenSections) colors.onSurfaceVariant else colors.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        androidx.compose.material3.IconButton(onClick = { ui.moveSection(section, -1) }, enabled = idx > 0) {
                            Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "بالاتر")
                        }
                        androidx.compose.material3.IconButton(onClick = { ui.moveSection(section, 1) }, enabled = idx < ui.homeOrder.lastIndex) {
                            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "پایین‌تر")
                        }
                        Switch(
                            checked = section !in ui.hiddenSections,
                            onCheckedChange = { ui.setSectionVisible(section, it) },
                            modifier = Modifier.testTag("home_section_${section.name.lowercase()}")
                        )
                    }
                    if (idx < ui.homeOrder.lastIndex) InCardDivider()
                }
            }
        }
        item {
            TextButton(
                onClick = { ui.resetHomeLayout(); onShowMessage("چیدمان صفحهٔ امروز بازنشانی شد.") },
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            ) { Text("بازنشانی چیدمان امروز") }
        }
        item { SectionLabel("نوار پایین") }
        item {
            SettingsCard {
                val modes = com.example.ui.theme.NavLabelMode.entries
                SettingsInlineSegmentRow(
                    title = "برچسب تب‌ها",
                    options = modes.map { it.label },
                    tags = modes.map { "nav_label_${it.name.lowercase()}" },
                    selectedIndex = modes.indexOf(ui.navLabelMode),
                    onSelect = { ui.updateNavLabelMode(modes[it]) }
                )
                InCardDivider()
                SettingsSwitchRow(
                    title = "نوار پایین شناور",
                    subtitle = "کپسول گرد جدا از لبهٔ صفحه",
                    checked = ui.floatingNavBar,
                    onCheckedChange = { ui.updateFloatingNavBar(it) },
                    switchTag = "floating_nav_switch"
                )
            }
        }
    }
}

/* ───────── حرکت و لمس ───────── */

@Composable
private fun MotionPage() {
    val themeController = LocalAppThemeController.current
    val ui = com.example.ui.theme.rememberUiPrefs()
    SettingsPageColumn("settings_motion") {
        item { SectionLabel("انیمیشن") }
        item {
            SettingsCard {
                // «کاهش حرکت» و «سطح انیمیشن» یکی شده‌اند: «خاموش» = کاهش حرکت.
                val levels = com.example.ui.theme.AnimationLevel.entries
                val current = if (themeController.reduceMotionEnabled) com.example.ui.theme.AnimationLevel.OFF else ui.animationLevel
                SettingsInlineSegmentRow(
                    title = "سطح انیمیشن",
                    options = levels.map { it.label },
                    tags = levels.map { "anim_${it.name.lowercase()}" },
                    selectedIndex = levels.indexOf(current),
                    onSelect = { i ->
                        ui.updateAnimationLevel(levels[i])
                        themeController.updateReduceMotion(levels[i] == com.example.ui.theme.AnimationLevel.OFF)
                    }
                )
                Text(
                    "«خاموش» همان کاهش حرکت است: جابه‌جایی صفحه‌ها بی‌درنگ انجام می‌شود.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = ScreenPadding, end = ScreenPadding, bottom = 12.dp)
                )
            }
        }
        item { SectionLabel("لمس") }
        item {
            SettingsCard {
                SettingsSwitchRow(
                    title = "لرزش لمسی",
                    subtitle = "بازخورد کوتاه هنگام لمس دکمه‌ها و تب‌ها",
                    checked = ui.hapticsEnabled,
                    onCheckedChange = { ui.updateHaptics(it) },
                    switchTag = "haptics_switch"
                )
            }
        }
    }
}

/* ───────── حساب ───────── */

@Composable
private fun AccountPage(currentUserId: String?, userDisplayName: String?, onShowMessage: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isSigningIn by remember { mutableStateOf(false) }
    SettingsPageColumn("settings_account") {
        item { SectionLabel("حساب گوگل") }
        item {
            SettingsCard {
                if (currentUserId == null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .clickable(enabled = !isSigningIn) {
                                isSigningIn = true
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = {
                                        isSigningIn = false
                                        onShowMessage("حساب گوگل متصل شد.")
                                    },
                                    onAuthError = { errMsg ->
                                        isSigningIn = false
                                        onShowMessage(errMsg)
                                    },
                                    scope = scope,
                                    onAuthCancelled = { isSigningIn = false }
                                )
                            }
                            .padding(horizontal = ScreenPadding, vertical = 14.dp)
                            .testTag("optional_google_sign_in_button"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("اتصال به حساب گوگل", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.primary)
                            Text("پشتیبان‌گیری ابری پیشرفت (اختیاری)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (isSigningIn) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .padding(horizontal = ScreenPadding, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(userDisplayName ?: "حساب گوگل", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("متصل و همگام", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        TextButton(
                            onClick = {
                                signOut(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onSignOutComplete = { onShowMessage("از حساب خارج شدید.") },
                                    scope = scope
                                )
                            },
                            modifier = Modifier.testTag("optional_sign_out_button")
                        ) { Text("خروج") }
                    }
                }
            }
        }
        item {
            Text(
                "بدون اتصال هم همهٔ پیشرفت‌ها امن روی همین دستگاه ذخیره می‌شوند.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = ScreenPadding + 4.dp, vertical = 12.dp)
            )
        }
    }
}

/* ───────── داده و عیب‌یابی ───────── */

@Composable
private fun DataPage(
    onExportApk: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    onResetAll: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val themeController = LocalAppThemeController.current
    val ui = com.example.ui.theme.rememberUiPrefs()
    SettingsPageColumn("settings_data") {
        item { SectionLabel("نگهداری") }
        item {
            SettingsCard {
                MinimalListRow(
                    title = "پاک‌سازی حافظهٔ موقت",
                    onClick = { onShowMessage(themeController.clearTemporaryCache()) },
                    modifier = Modifier.testTag("clear_cache_btn")
                )
                InCardDivider()
                MinimalListRow(
                    title = "ذخیرهٔ فایل نصبی (APK)",
                    subtitle = "برای نصب روی گوشی دیگر",
                    onClick = onExportApk,
                    modifier = Modifier.testTag("export_clean_apk_btn")
                )
                InCardDivider()
                MinimalListRow(
                    title = "ثبت خطا و عیب‌یاب",
                    trailingText = if (themeController.bugLogs.isNotEmpty()) BidiFormatter.applyPreferredDigits(themeController.bugLogs.size.toString()) else null,
                    onClick = onOpenDiagnostics,
                    modifier = Modifier.testTag("compact_bug_logger_card")
                )
            }
        }
        item { SectionLabel("بازنشانی") }
        item {
            SettingsCard {
                MinimalListRow(
                    title = "بازنشانی شخصی‌سازی ظاهر",
                    subtitle = "انیمیشن، گوشه‌ها، تراکم، پس‌زمینه، نوار پایین و چیدمان امروز",
                    showChevron = false,
                    onClick = {
                        ui.resetAll()
                        themeController.updateReduceMotion(false)
                        onShowMessage("شخصی‌سازی ظاهر به حالت پیش‌فرض برگشت.")
                    }
                )
                InCardDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clickable { onResetAll() }
                        .padding(horizontal = ScreenPadding, vertical = 16.dp)
                        .testTag("reset_all_settings_top_btn"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "بازنشانی همهٔ تنظیمات به پیش‌فرض",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun PalettePickerPage(
    selectedPalette: AppColorPalette,
    useDynamicColor: Boolean,
    onSelect: (AppColorPalette) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 640.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        items(AppColorPalette.entries.toList()) { palette ->
            val isSelected = !useDynamicColor && selectedPalette == palette
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .clickable { onSelect(palette) }
                    .testTag("color_palette_${palette.name.lowercase()}")
                    .padding(horizontal = ScreenPadding, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(palette.previewPrimary)
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = palette.persianTitle,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = palette.persianSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "انتخاب‌شده",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            MinimalDivider()
        }
    }
}

@Composable
private fun FontPickerPage(
    selectedPreset: BuiltInFontPreset,
    customFontName: String?,
    forceBold: Boolean,
    onSelectPreset: (BuiltInFontPreset) -> Unit,
    onImportCustomFont: () -> Unit,
    onResetCustomFont: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 640.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            MinimalListRow(
                title = "بارگذاری فونت دلخواه (.ttf / .otf)",
                onClick = onImportCustomFont,
                modifier = Modifier.testTag("import_custom_font_button")
            )
            MinimalDivider()
        }
        if (customFontName != null) {
            item {
                MinimalListRow(
                    title = "بازگشت به فونت پیش‌فرض",
                    trailingText = customFontName,
                    onClick = onResetCustomFont,
                    modifier = Modifier.testTag("reset_font_button")
                )
                MinimalDivider()
            }
        }
        items(BuiltInFontPreset.entries.toList()) { preset ->
            val isSelected = customFontName == null && selectedPreset == preset
            val presetFontFamily = remember(preset, forceBold) {
                preset.toFontFamily(forceBold = forceBold)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .clickable { onSelectPreset(preset) }
                    .padding(horizontal = ScreenPadding, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = preset.persianTitle,
                        style = MaterialTheme.typography.bodyLarge.copy(fontFamily = presetFontFamily),
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = preset.persianSubtitle,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = presetFontFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "انتخاب‌شده",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            MinimalDivider()
        }
    }
}

@Composable
private fun DiagnosticsPage(
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val themeController = LocalAppThemeController.current
    val categories = listOf("فونت", "نمایش", "محتوا", "برنامه", "سایر")
    var selectedCategory by remember { mutableStateOf(categories.first()) }
    var bugText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 640.dp),
        contentPadding = PaddingValues(horizontal = ScreenPadding, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    val selected = selectedCategory == cat
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(
                                if (selected) MaterialTheme.colorScheme.surfaceVariant
                                else Color.Transparent
                            )
                            .border(
                                width = 0.5.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(9.dp)
                            )
                            .clickable { selectedCategory = cat }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = cat,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = bugText,
                onValueChange = { bugText = it },
                placeholder = { Text("توضیح کوتاه خطا…", style = MaterialTheme.typography.bodyMedium) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bug_logger_input")
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        if (bugText.isNotBlank()) {
                            themeController.addBugLog(selectedCategory, bugText)
                            bugText = ""
                            onShowMessage("خطا ثبت شد.")
                        } else {
                            onShowMessage("توضیح کوتاهی بنویسید.")
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("submit_bug_log_btn")
                ) {
                    Text("ثبت خطا")
                }

                TextButton(
                    onClick = {
                        val report = themeController.buildDeviceDiagnosticsSummary()
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        clipboard?.setPrimaryClip(ClipData.newPlainText("BugReport", report))
                        onShowMessage("گزارش فنی کپی شد.")
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("copy_bug_diagnostics_btn")
                ) {
                    Text("کپی گزارش")
                }
            }
        }

        item {
            Text(
                text = BidiFormatter.formatMixedPersianText(
                    "${Build.MANUFACTURER} ${Build.MODEL} · Android ${Build.VERSION.RELEASE}"
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (themeController.bugLogs.isNotEmpty()) {
            item { MinimalDivider(modifier = Modifier.padding(horizontal = 0.dp)) }
            items(themeController.bugLogs.take(10)) { entry ->
                Text(
                    text = BidiFormatter.formatMixedPersianText(
                        "${entry.category}: ${entry.description}"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            item {
                TextButton(
                    onClick = {
                        themeController.clearBugLogs()
                        onShowMessage("گزارش‌ها پاک شد.")
                    }
                ) {
                    Text("پاک کردن گزارش‌ها", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

// ── قطعات مینیمال اختصاصی تنظیمات ──

@Composable
private fun SettingsSegmentedControl(
    options: List<String>,
    tags: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val isDark = colors.background.red < 0.5f
    val reduceMotion = LocalAppThemeController.current.reduceMotionEnabled
    val containerColor = if (isDark) colors.surface else colors.surfaceVariant.copy(alpha = 0.75f)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding)
            .clip(RoundedCornerShape(14.dp))
            .background(containerColor)
            .border(1.dp, colors.outlineVariant.copy(alpha = 0.9f), RoundedCornerShape(14.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            val bg by animateColorAsState(
                targetValue = if (selected) colors.primary else Color.Transparent,
                animationSpec = if (reduceMotion) tween(0) else tween(180),
                label = "segBg"
            )
            val contentColor by animateColorAsState(
                targetValue = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                animationSpec = if (reduceMotion) tween(0) else tween(180),
                label = "segFg"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bg)
                    .clickable { onSelect(index) }
                    .testTag(tags.getOrElse(index) { "seg_$index" })
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = contentColor,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SettingsInlineSegmentRow(
    title: String,
    options: List<String>,
    tags: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = ScreenPadding)
        )
        SettingsSegmentedControl(
            options = options,
            tags = tags,
            selectedIndex = selectedIndex,
            onSelect = onSelect
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    switchTag: String,
    subtitle: String? = null
) {
    val colors = MaterialTheme.colorScheme
    val isDark = colors.background.red < 0.5f
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = ScreenPadding, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            thumbContent = if (checked) {
                {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(SwitchDefaults.IconSize)
                    )
                }
            } else {
                null
            },
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.onPrimary,
                checkedTrackColor = colors.primary,
                checkedBorderColor = colors.primary,
                checkedIconColor = colors.primary,
                uncheckedThumbColor = colors.outline,
                uncheckedTrackColor = colors.surfaceContainerHighest,
                uncheckedBorderColor = colors.outline
            ),
            modifier = Modifier.testTag(switchTag)
        )
    }
}

@Composable
private fun SettingsSliderRow(
    title: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    sliderTag: String
) {
    val colors = MaterialTheme.colorScheme
    val isDark = colors.background.red < 0.5f
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = colors.onSurface
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = colors.primary
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = colors.primary,
                activeTrackColor = colors.primary,
                inactiveTrackColor = colors.surfaceContainerHighest,
                activeTickColor = Color.Transparent,
                inactiveTickColor = Color.Transparent
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(sliderTag)
        )
    }
}

@Composable
private fun SettingsPaletteRow(
    title: String,
    value: String,
    swatch: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = ScreenPadding, vertical = 16.dp)
            .testTag("open_palette_sheet_btn"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(CircleShape)
                .background(swatch)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
        Spacer(Modifier.width(6.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.size(18.dp)
        )
    }
}

private data class SwatchOption(
    val id: String,
    val label: String,
    val color: Color,
    val selected: Boolean,
    val onClick: () -> Unit
)

@Composable
private fun SwatchStrip(items: List<SwatchOption>) {
    val colors = MaterialTheme.colorScheme
    // چیپ‌های رنگ در چند ردیف می‌شکنند تا هیچ‌کدام از لبهٔ کارت بیرون نزند یا بریده نشود.
    androidx.compose.foundation.layout.FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { item ->
            Row(
                modifier = Modifier
                    .heightIn(min = 38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (item.selected) colors.surfaceVariant.copy(alpha = 0.9f)
                        else Color.Transparent
                    )
                    .then(
                        if (item.selected) {
                            Modifier.border(1.dp, colors.primary.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                        } else {
                            Modifier.border(0.5.dp, colors.outlineVariant, RoundedCornerShape(10.dp))
                        }
                    )
                    .clickable(onClick = item.onClick)
                    .testTag(item.id)
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(item.color)
                )
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (item.selected) FontWeight.SemiBold else FontWeight.Normal,
                    color = colors.onSurface,
                    maxLines = 1
                )
            }
        }
    }
}
