package com.example.ui.calm

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.ui.calm.ds.CalmPalette
import com.example.ui.calm.ds.Minimal
import com.example.ui.calm.ds.Radius
import com.example.ui.calm.ds.Space
import com.example.ui.calm.ds.contrastOn
import com.example.ui.calm.ds.hairline
import com.example.ui.calm.reading.ArabicAwareText as Text
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.BuiltInFontPreset
import com.example.ui.theme.LocalAppThemeController
import com.example.ui.theme.rememberUiPrefs
import kotlin.math.roundToInt

/**
 * صفحهٔ تنظیمات یکپارچه و مینیمال.
 */
@Composable
fun CalmSettingsScreen(nav: CalmNavigator) {
    val controller = LocalAppThemeController.current
    val ui = rememberUiPrefs()
    val prefs = LocalCalmPrefs.current
    val dynamicSupported = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S

    var openAppearance by rememberSaveable { mutableStateOf(false) }
    var openReading by rememberSaveable { mutableStateOf(false) }
    var openStudy by rememberSaveable { mutableStateOf(false) }
    var openAccount by rememberSaveable { mutableStateOf(false) }

    val themeModeText = when {
        controller.themeMode == AppThemeMode.DARK && ui.amoledBlack -> "مشکی"
        controller.themeMode == AppThemeMode.DARK -> "تیره"
        controller.themeMode == AppThemeMode.LIGHT -> "روشن"
        else -> "خودکار"
    }
    val readingSteps = listOf(0.9f, 1f, 1.12f, 1.25f)
    val readingLabels = listOf("کوچک", "معمولی", "بزرگ", "خیلی بزرگ")
    val rIdx = readingSteps.indices.minByOrNull { kotlin.math.abs(readingSteps[it] - prefs.readingScale) } ?: 1
    val fontSummary = controller.customFontName ?: controller.selectedFontPreset.persianTitle

    val m28Order = m28Look()
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("calm_settings_screen"),
        contentPadding = PaddingValues(bottom = Space.xxxl)
    ) {
        item(key = "hdr") {
            // v74: Moalem28 SettingsScreen header; every group is an always-open SectionTitle + FancyCard (no fold)
            if (m28Look()) BackHeader(title = "ظاهر و تنظیمات", subtitle = "حالت شب، رنگ‌ها، فونت و متن", onBack = { nav.pop() })
            else {
                BackHeader(
                    title = "تنظیمات",
                    subtitle = "همه‌چیز در ۴ گروه آرام و یکپارچه",
                    onBack = { nav.pop() }
                )
                QuietNote("هیچ تنظیمی حذف نشده؛ روی هر گروه بزن تا باز شود.")
            }
        }

        // «حالت هانوفر / گوشی دکمه‌ای» بالای تنظیمات: روی صفحهٔ ۲۴۰×۳۲۰ با یکی دو فشار کلید (۸ ← ↓ ← OK) پیدا می‌شود
        // v77: Moalem28 puts its «صفحه کوچک» card first under that SectionTitle; MyAppCfu's keypad-mode card is the counterpart
        if (m28Order) item(key = "m28_small_t") { com.example.ui.m28.SectionTitle("صفحه کوچک") }
        item(key = "keypad_mode") { com.example.ui.keypad.KeypadSettingsCard() }
        if (m28Order) {
            // v76: Moalem28 SettingsScreen order and section titles: صفحه کوچک (above) · حالت نمایش · انیمیشن و حرکت ·
            // پالت رنگی · اعداد و چینش متن · نوشتار درسنامه · فونت · اطلاعات من; MyAppCfu-only controls after them
            item(key = "m28_mode") {
                M28SetSection("حالت نمایش", "settings_group_appearance") {
                    val modeIndex = when {
                        controller.themeMode == AppThemeMode.DARK && ui.amoledBlack -> 3
                        controller.themeMode == AppThemeMode.DARK -> 2
                        controller.themeMode == AppThemeMode.LIGHT -> 1
                        else -> 0
                    }
                    Segmented(listOf("خودکار", "روشن", "تیره", "مشکی"), modeIndex, "theme_mode") { i ->
                        when (i) {
                            0 -> { controller.updateThemeMode(AppThemeMode.SYSTEM); ui.updateAmoled(false) }
                            1 -> { controller.updateThemeMode(AppThemeMode.LIGHT); ui.updateAmoled(false) }
                            2 -> { controller.updateThemeMode(AppThemeMode.DARK); ui.updateAmoled(false) }
                            else -> { controller.updateThemeMode(AppThemeMode.DARK); ui.updateAmoled(true) }
                        }
                    }
                    if (dynamicSupported) SwitchRow("رنگ پویا (Material You)", "رنگ‌ها از تصویر زمینهٔ گوشی", controller.useDynamicColor, "switch_dynamic_color") { controller.updateDynamicColor(it) }
                }
            }
            item(key = "m28_motion") {
                M28SetSection("انیمیشن و حرکت") {
                    SwitchRow("کاهش حرکت", "گذارهای صفحه ساده و بی‌حرکت می‌شوند", controller.reduceMotionEnabled, "switch_reduce_motion") { controller.updateReduceMotion(it) }
                    SwitchRow("لرزش لمسی", "بازخورد سبک هنگام لمس", ui.hapticsEnabled, "switch_haptics") { ui.updateHaptics(it) }
                }
            }
            item(key = "m28_palette") {
                M28SetSection("پالت رنگی") {
                    val dynamicOn = controller.useDynamicColor && dynamicSupported
                    ColorGrid(
                        selected = prefs.palette, paletteEnabled = !dynamicOn, nightSelected = controller.themeMode == AppThemeMode.DARK,
                        onSelect = { p -> if (controller.useDynamicColor) controller.updateDynamicColor(false); prefs.updatePalette(p) },
                        onNight = { controller.updateThemeMode(AppThemeMode.DARK); ui.updateAmoled(false) }
                    )
                }
            }
            item(key = "m28_digits") {
                M28SetSection("اعداد و چینش متن") {
                    SwitchRow("اعداد فارسی", "۱۲۳ به‌جای 123 در متن‌ها", controller.usePersianDigits, "switch_persian_digits") { controller.updatePersianDigits(it) }
                    SliderRow(
                        title = "فاصلهٔ خطوط", valueText = "${faDigits((controller.lineSpacingScale * 100).roundToInt())}٪",
                        value = controller.lineSpacingScale, range = 0.9f..1.4f, steps = 4
                    ) { controller.updateLineSpacingScale(it) }
                }
            }
            item(key = "m28_reading") {
                M28SetSection("نوشتار درسنامه", "settings_group_reading") {
                    SettingLabel("اندازهٔ متن درس")
                    Segmented(readingLabels, rIdx, "reading_size") { prefs.updateReadingScale(readingSteps[it]) }
                    SwitchRow("خط زیر نکته‌های مهم", "یک خط صاف و تمیز زیر مطالب خیلی مهم (بدون کادر رنگی پشتش)", controller.isUnderlineKeyPointsEnabled, "switch_underline") { controller.updateUnderlineKeyPoints(it) }
                    SwitchRow("«اول این‌ها رو بلد باش» بالای درس", "پیش‌نیازها و اصطلاح‌های لازم پیش از شروع", controller.showPrerequisitesBeforeLesson, "switch_prereq") { controller.updateShowPrerequisitesBeforeLesson(it) }
                    SwitchRow("رمزهای حفظ", "قلاب‌های حافظه داخل متن درس", controller.showMnemonicsAndMemoryTricks, "switch_mnemonics") { controller.updateShowMnemonicsAndMemoryTricks(it) }
                    SettingDivider()
                    ReadingStyleSettingsCard()
                    com.example.ui.calm.reading.ArabicFontSettingsCard()
                    com.example.ui.calm.reading.FigureFontSettingsCard()
                }
            }
            // v76: Moalem28 «رنگ هایلایت» (HighlightPicker) — the m28 reader's highlights and «نکته تستی» boxes use it
            item(key = "m28_hl") {
                androidx.compose.foundation.layout.Column {
                    com.example.ui.m28.SectionTitle("رنگ هایلایت")
                    M28HighlightPicker()
                }
            }
            item(key = "m28_font") {
                M28SetSection("فونت") {
                    PersianFontRow()
                    SettingDivider()
                    SettingLabel("ضخامت متن")
                    Segmented(listOf("عادی", "نیمه‌پررنگ", "پررنگ"), controller.fontWeightLevel.coerceIn(0, 2), "font_weight") { controller.updateFontWeightLevel(it) }
                    SliderRow(
                        title = "اندازهٔ متن برنامه", valueText = "${faDigits((controller.fontScale * 100).roundToInt())}٪",
                        value = controller.fontScale, range = 0.85f..1.15f, steps = 5
                    ) { controller.updateFontScale(it) }
                }
            }
            item(key = "m28_me") {
                M28SetSection("اطلاعات من", "settings_group_study") {
                    M28NameAndTargetFields()
                    SettingDivider()
                    SettingLabel("نقطهٔ شروع")
                    Segmented(listOf("از صفر", "پایه‌ها را بلدم"), if (prefs.fromZero) 0 else 1, "start_level") { prefs.updateStartLevel(if (it == 0) StartLevel.FROM_ZERO else StartLevel.KNOWS_BASICS) }
                    SettingHint(if (prefs.fromZero) StartLevel.FROM_ZERO.subtitle else StartLevel.KNOWS_BASICS.subtitle)
                    SliderRow(
                        title = "هدف مطالعهٔ روزانه", valueText = "${faDigits(controller.dailyStudyGoalMinutes)} دقیقه",
                        value = controller.dailyStudyGoalMinutes.toFloat(), range = 30f..300f, steps = 17
                    ) { controller.updateDailyStudyGoalMinutes((it / 15f).roundToInt() * 15) }
                }
            }
            item(key = "m28_looks") {
                M28SetSection("مدل ظاهر و چیدمان") { M28LookRows() }
            }
        }

                // ───────── گروه ۱: ظاهر، رنگ و حرکت ─────────
        if (!m28Order) item(key = "group_appearance") {
            ExpandableSettingsGroup(
                title = "ظاهر، رنگ و حرکت",
                summary = "${prefs.palette.title} · $themeModeText · کاهش حرکت ${if (controller.reduceMotionEnabled) "روشن" else "خاموش"}",
                icon = Icons.Outlined.Palette,
                tint = Tone.primary,
                expanded = openAppearance,
                tag = "settings_group_appearance",
                onToggle = { openAppearance = !openAppearance }
            ) {
                LookAndLayoutChooser(dynamicSupported = dynamicSupported)
                SettingDivider()
                SettingLabel("حرکت و لمس")
                SwitchRow("کاهش حرکت", "گذارهای صفحه ساده و بی‌حرکت می‌شوند", controller.reduceMotionEnabled, "switch_reduce_motion") { controller.updateReduceMotion(it) }
                SwitchRow("لرزش لمسی", "بازخورد سبک هنگام لمس", ui.hapticsEnabled, "switch_haptics") { ui.updateHaptics(it) }
            }
        }

        // ───────── گروه ۲: متن، فونت و سبک خواندن ─────────
        if (!m28Order) item(key = "group_reading") {
            ExpandableSettingsGroup(
                title = "متن، فونت و سبک خواندن",
                summary = "$fontSummary · اندازه ${readingLabels[rIdx]} · عربی و شکل‌ها",
                icon = Icons.Outlined.MenuBook,
                tint = Tone.secondary,
                expanded = openReading,
                tag = "settings_group_reading",
                onToggle = { openReading = !openReading }
            ) {
                PersianFontRow()
                SettingDivider()
                SettingLabel("اندازهٔ متن درس")
                Segmented(readingLabels, rIdx, "reading_size") { prefs.updateReadingScale(readingSteps[it]) }
                SettingDivider()
                SettingLabel("ضخامت متن")
                Segmented(listOf("عادی", "نیمه‌پررنگ", "پررنگ"), controller.fontWeightLevel.coerceIn(0, 2), "font_weight") {
                    controller.updateFontWeightLevel(it)
                }
                SettingDivider()
                SliderRow(
                    title = "اندازهٔ متن برنامه",
                    valueText = "${faDigits((controller.fontScale * 100).roundToInt())}٪",
                    value = controller.fontScale,
                    range = 0.85f..1.15f,
                    steps = 5
                ) { controller.updateFontScale(it) }
                SliderRow(
                    title = "فاصلهٔ خطوط",
                    valueText = "${faDigits((controller.lineSpacingScale * 100).roundToInt())}٪",
                    value = controller.lineSpacingScale,
                    range = 0.9f..1.4f,
                    steps = 4
                ) { controller.updateLineSpacingScale(it) }
                SwitchRow(
                    title = "اعداد فارسی",
                    subtitle = "۱۲۳ به‌جای 123 در متن‌ها",
                    checked = controller.usePersianDigits,
                    tag = "switch_persian_digits"
                ) { controller.updatePersianDigits(it) }
                SettingDivider()
                ReadingStyleSettingsCard()
                com.example.ui.calm.reading.ArabicFontSettingsCard()
                com.example.ui.calm.reading.FigureFontSettingsCard()
            }
        }

        // ───────── گروه ۳: درس، مطالعه و صفحه‌کلید ─────────
        if (!m28Order) item(key = "group_study") {
            ExpandableSettingsGroup(
                title = "درس، مطالعه و صفحه‌کلید",
                summary = "${if (prefs.fromZero) "از صفر" else "پایه‌ها را بلدم"} · هدف ${faDigits(controller.dailyStudyGoalMinutes)} دقیقه",
                icon = Icons.Outlined.School,
                tint = Tone.tertiary,
                expanded = openStudy,
                tag = "settings_group_study",
                onToggle = { openStudy = !openStudy }
            ) {
                SettingLabel("نقطهٔ شروع")
                Segmented(
                    listOf("از صفر", "پایه‌ها را بلدم"),
                    if (prefs.fromZero) 0 else 1,
                    "start_level"
                ) { prefs.updateStartLevel(if (it == 0) StartLevel.FROM_ZERO else StartLevel.KNOWS_BASICS) }
                SettingHint(if (prefs.fromZero) StartLevel.FROM_ZERO.subtitle else StartLevel.KNOWS_BASICS.subtitle)
                SettingDivider()
                SliderRow(
                    title = "هدف مطالعهٔ روزانه",
                    valueText = "${faDigits(controller.dailyStudyGoalMinutes)} دقیقه",
                    value = controller.dailyStudyGoalMinutes.toFloat(),
                    range = 30f..300f,
                    steps = 17
                ) { controller.updateDailyStudyGoalMinutes((it / 15f).roundToInt() * 15) }
                SwitchRow("خط زیر نکته‌های مهم", "یک خط صاف و تمیز زیر مطالب خیلی مهم (بدون کادر رنگی پشتش)", controller.isUnderlineKeyPointsEnabled, "switch_underline") { controller.updateUnderlineKeyPoints(it) }
                SwitchRow("«اول این‌ها رو بلد باش» بالای درس", "پیش‌نیازها و اصطلاح‌های لازم پیش از شروع", controller.showPrerequisitesBeforeLesson, "switch_prereq") { controller.updateShowPrerequisitesBeforeLesson(it) }
                SwitchRow("رمزهای حفظ", "قلاب‌های حافظه داخل متن درس", controller.showMnemonicsAndMemoryTricks, "switch_mnemonics") { controller.updateShowMnemonicsAndMemoryTricks(it) }
                SettingHint("نکته‌های من: روی هر خط درس انگشت را نگه دار تا علامت بخورد و ذخیره شود.")
                // «حالت هانوفر / گوشی دکمه‌ای» بالای تنظیمات است (کارت keypad_mode)
            }
        }

        // ───────── گروه ۴: حساب، پشتیبان و گزارش ─────────
        item(key = "group_account") {
            ExpandableSettingsGroup(
                title = "حساب، داده و گزارش",
                summary = "ورود اختیاری · پشتیبان‌گیری · گزارش خطا",
                icon = Icons.Outlined.Storage,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                expanded = openAccount,
                tag = "settings_group_account",
                onToggle = { openAccount = !openAccount }
            ) {
                GroupRow(
                    title = "حساب و همگام‌سازی",
                    subtitle = "ورود اختیاری با گوگل؛ بدون ورود همه‌چیز روی دستگاه ذخیره می‌شود",
                    icon = Icons.Outlined.AccountCircle,
                    onClick = { nav.push(Route.Tool(ToolId.ADVANCED_SETTINGS, "legacy:ACCOUNT")) },
                    modifier = Modifier.testTag("settings_account")
                )
                SettingDivider()
                GroupRow(
                    title = "داده، پشتیبان و عیب‌یابی",
                    subtitle = "حافظهٔ موقت، فایل نصبی، گزارش خطا و بازنشانی",
                    icon = Icons.Outlined.Storage,
                    onClick = { nav.push(Route.Tool(ToolId.ADVANCED_SETTINGS, "legacy:DATA")) },
                    modifier = Modifier.testTag("settings_data")
                )
                CrashReportSection(includeHeader = false)
            }
        }

        item(key = "ver") {
            Text(
                "صفر تا فرهنگیان • نسخهٔ ${faDigits(BuildConfig.VERSION_NAME)}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = Space.xl)
            )
        }
    }
}

@Composable
private fun ExpandableSettingsGroup(
    title: String,
    summary: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    expanded: Boolean,
    tag: String,
    onToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    val c = MaterialTheme.colorScheme
    if (m28Look()) {
        com.example.ui.m28.SectionTitle(title)
        com.example.ui.m28.FancyCard(modifier = Modifier.testTag(tag), accent = tint) { content() }
        return
    }
    CalmCard(
        modifier = Modifier
            .padding(horizontal = Space.screen, vertical = 6.dp)
            .testTag(tag),
        contentPadding = PaddingValues(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 68.dp)
                .clickable(onClick = onToggle)
                .padding(horizontal = Space.l, vertical = Space.m),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(21.dp))
            }
            Spacer(Modifier.width(Space.m))
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = c.onSurface
                )
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(Space.s))
            Icon(
                imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                contentDescription = if (expanded) "بستن بخش" else "باز کردن بخش",
                tint = c.onSurfaceVariant
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = Space.l, end = Space.l, bottom = Space.l)
            ) {
                SettingDivider()
                content()
            }
        }
    }
}

@Composable
private fun PersianFontRow() {
    val controller = LocalAppThemeController.current
    var message by rememberSaveable { mutableStateOf<String?>(null) }
    val picker = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            message = controller.importCustomFontFromUri(uri).fold(
                onSuccess = { "قلم «$it» روی برنامه اعمال شد" },
                onFailure = { it.message ?: "فایل فونت خوانده نشد" }
            )
        }
    }
    SettingLabel("قلم فارسی برنامه")
    // «حالت هانوفر»: فقط قلم گوشی بار می‌شود (پیش‌نمایش‌ها هم)؛ انتخاب اینجا بعد از خاموش کردن آن حالت اعمال می‌شود
    val keypadFonts = com.example.ui.keypad.LocalKeypadActive.current
    SettingHint(if (keypadFonts) "در «حالت هانوفر» فقط فونت گوشی به کار می‌رود (سبک‌تر)؛ انتخابت بعد از خاموش کردن آن حالت اعمال می‌شود" else "روی همهٔ صفحه‌ها، از جمله «امروز»، اثر می‌گذارد")
    BuiltInFontPreset.entries.forEach { preset ->
        val selected = controller.customFontName == null && controller.selectedFontPreset == preset
        Row(
            Modifier.fillMaxWidth().heightIn(min = 56.dp)
                .clickable(role = Role.RadioButton) { message = null; controller.selectBuiltInFontPreset(preset) }
                .padding(vertical = Space.xs)
                .testTag("persian_font_${preset.name.lowercase()}"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(preset.persianTitle, style = MaterialTheme.typography.titleSmall.copy(fontFamily = if (keypadFonts) androidx.compose.ui.text.font.FontFamily.Default else preset.toFontFamily()), color = MaterialTheme.colorScheme.onSurface)
                Text("${preset.persianSubtitle} · امروز ۴۵ دقیقه خواندم", style = MaterialTheme.typography.bodySmall.copy(fontFamily = if (keypadFonts) androidx.compose.ui.text.font.FontFamily.Default else preset.toFontFamily()), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            RadioButton(selected = selected, onClick = null)
        }
    }
    controller.customFontName?.let {
        Text("فونت واردشده: $it", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(top = Space.s).testTag("persian_font_current"))
    }
    Row(Modifier.fillMaxWidth().padding(top = Space.s), horizontalArrangement = Arrangement.spacedBy(Space.s)) {
        OutlinedButton(
            onClick = { message = null; picker.launch(arrayOf("font/ttf", "font/otf", "application/x-font-ttf", "application/x-font-otf", "application/octet-stream")) },
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("persian_font_import")
        ) { Text("فونت از گوشی") }
        if (controller.customFontName != null) {
            OutlinedButton(
                onClick = { controller.resetToDefaultFont(); message = "برگشت به فونت گوشی" },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("persian_font_reset")
            ) { Text("برگشت به فونت گوشی") }
        }
    }
    message?.let { SettingHint(it) }
}

@Composable
private fun SettingsGroup(title: String, content: @Composable () -> Unit) {
    SectionHeader(title)
    CalmCard(modifier = Modifier.padding(horizontal = Space.screen), contentPadding = PaddingValues(horizontal = Space.l, vertical = Space.m)) {
        content()
    }
}

@Composable
private fun SettingLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(top = Space.xs, bottom = Space.s)
    )
}

@Composable
private fun SettingHint(text: String) {
    Text(
        text,
        // «ظاهر و چیدمان»: هیچ متنی زیر ۱۴sp
        style = MaterialTheme.typography.bodySmall.atLeast14(),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = Space.s, bottom = Space.xs)
    )
}

@Composable
private fun SettingDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = Space.m),
        thickness = hairline(),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
    )
}

@Composable
fun Segmented(options: List<String>, selected: Int, tagPrefix: String, onSelect: (Int) -> Unit) {
    val c = MaterialTheme.colorScheme
    val fontScale = LocalDensity.current.fontScale
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val perOption = maxWidth / options.size.coerceAtLeast(1)
        val twoRows = (options.size >= 4 && (fontScale >= 1.3f || perOption < 76.dp)) || (options.size == 3 && perOption < 64.dp)
        val rows = if (twoRows) options.indices.chunked((options.size + 1) / 2) else listOf(options.indices.toList())
        Column(
            Modifier
                .fillMaxWidth()
                .clip(Minimal.pill)
                .background(c.surfaceContainerHigh)
                .padding(Space.xs),
            verticalArrangement = Arrangement.spacedBy(Space.xs)
        ) {
            rows.forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.xs)) {
                    row.forEach { i ->
                        val label = options[i]
                        val sel = i == selected
                        val shape = Minimal.pill
                        Box(
                            Modifier
                                .weight(1f)
                                .heightIn(min = 40.dp)
                                .clip(shape)
                                .background(if (sel) c.secondaryContainer else Color.Transparent)
                                .clickable(role = Role.RadioButton) { onSelect(i) }
                                .semantics { contentDescription = label + if (sel) "، انتخاب‌شده" else "" }
                                .testTag("${tagPrefix}_$i"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                label,
                                style = MaterialTheme.typography.labelLarge.atLeast14(),
                                fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                color = if (sel) c.onSecondaryContainer else c.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = Space.xs)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SwitchRow(title: String, subtitle: String?, checked: Boolean, tag: String, onChange: (Boolean) -> Unit) {
    val c = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(role = Role.Switch) { onChange(!checked) }
            .padding(vertical = Space.xs)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = c.onSurface)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
            }
        }
        Spacer(Modifier.width(Space.m))
        Switch(checked = checked, onCheckedChange = null)
    }
}

@Composable
private fun SliderRow(
    title: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int,
    onChange: (Float) -> Unit
) {
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().padding(vertical = Space.xs)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = c.onSurface, modifier = Modifier.weight(1f))
            Text(valueText, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = c.primary)
        }
        Slider(value = value.coerceIn(range), onValueChange = onChange, valueRange = range, steps = steps)
    }
}

/**
 * «ظاهر و چیدمان»: هر انتخاب بی‌درنگ روی کل برنامه (و همین صفحه) اعمال و ذخیره می‌شود؛ پیش‌نمایش بالا همان را نشان
 * می‌دهد. پیش‌فرض‌ها: «آرام»، رنگ مریمی، «خودکار»، «تب‌های پایین» = همان ظاهر قبلی. هیچ گزینه‌ای چیزی را حذف یا پنهان نمی‌کند.
 */
@Composable
private fun LookAndLayoutChooser(dynamicSupported: Boolean) {
    val controller = LocalAppThemeController.current
    val ui = rememberUiPrefs()
    val prefs = LocalCalmPrefs.current
    val ctx = androidx.compose.ui.platform.LocalContext.current
    AppLookState.init(ctx)
    var previewLesson by rememberSaveable { mutableStateOf(false) }

    Segmented(listOf("امروز", "صفحهٔ درس"), if (previewLesson) 1 else 0, "look_preview_tab") { previewLesson = it == 1 }
    Spacer(Modifier.height(Space.s))
    LookPreview(showLesson = previewLesson)
    SettingHint("هر انتخاب همین حالا روی همهٔ صفحه‌ها اعمال می‌شود و پس از بستن برنامه هم می‌ماند. چیزی حذف یا پنهان نمی‌شود.")

    SettingDivider()
    SettingLabel("مدل ظاهر")
    // clean-ui: شش مدل اصلی (و مدل فعلی کاربر اگر جزو آن‌ها نیست) پیدا؛ بقیهٔ مدل‌ها پشت «بیشتر» (هیچ مدلی حذف نشده).
    // مدل فعلی همان لحظهٔ باز شدن صفحه حساب می‌شود تا با انتخاب از «بیشتر» فهرست زیر انگشت جابه‌جا نشود.
    val pinnedLook = remember { AppLookState.look }
    val shownLooks = remember(pinnedLook) { AppLook.entries.filter { it in MAIN_LOOKS || it == pinnedLook } }
    val lookRow: @Composable (AppLook) -> Unit = { look ->
        ChoiceRow(
            title = look.title + if (look == AppLook.CALM) " (پیش‌فرض)" else "",
            subtitle = look.subtitle,
            selected = AppLookState.look == look,
            tag = "look_${look.name.lowercase()}"
        ) { AppLookState.updateLook(ctx, look) }
    }
    shownLooks.forEach { lookRow(it) }
    // (داخل کارت تنظیمات: بی حاشیهٔ کناری اضافه)
    MoreFold("look_more_fold", inset = 0.dp) {
        AppLook.entries.filter { it !in shownLooks }.forEach { lookRow(it) }
    }

    SettingDivider()
    SettingLabel("رنگ")
    val dynamicOn = controller.useDynamicColor && dynamicSupported
    val nightOn = controller.themeMode == AppThemeMode.DARK
    ColorGrid(
        selected = prefs.palette,
        paletteEnabled = !dynamicOn,
        nightSelected = nightOn,
        onSelect = { p ->
            if (controller.useDynamicColor) controller.updateDynamicColor(false)
            prefs.updatePalette(p)
        },
        onNight = {
            controller.updateThemeMode(AppThemeMode.DARK)
            ui.updateAmoled(false)
        }
    )
    SettingHint("«شب» زمینهٔ تیره است با همان رنگ انتخاب‌شده؛ برای برگشت، «روشن» یا «خودکار» را در «حالت نمایش» بزن.")
    Spacer(Modifier.height(Space.s))
    SettingLabel("حالت نمایش")
    val modeIndex = when {
        controller.themeMode == AppThemeMode.DARK && ui.amoledBlack -> 3
        controller.themeMode == AppThemeMode.DARK -> 2
        controller.themeMode == AppThemeMode.LIGHT -> 1
        else -> 0
    }
    Segmented(
        options = listOf("خودکار", "روشن", "تیره", "مشکی"),
        selected = modeIndex,
        tagPrefix = "theme_mode"
    ) { i ->
        when (i) {
            0 -> { controller.updateThemeMode(AppThemeMode.SYSTEM); ui.updateAmoled(false) }
            1 -> { controller.updateThemeMode(AppThemeMode.LIGHT); ui.updateAmoled(false) }
            2 -> { controller.updateThemeMode(AppThemeMode.DARK); ui.updateAmoled(false) }
            else -> { controller.updateThemeMode(AppThemeMode.DARK); ui.updateAmoled(true) }
        }
    }
    SettingHint("«مشکی» برای صفحه‌های OLED و صرفه‌جویی باتری است.")
    if (dynamicSupported) {
        SwitchRow(
            title = "رنگ پویا (Material You)",
            subtitle = "رنگ‌ها از تصویر زمینهٔ گوشی",
            checked = controller.useDynamicColor,
            tag = "switch_dynamic_color"
        ) { controller.updateDynamicColor(it) }
    }

    SettingDivider()
    SettingLabel("چیدمان")
    AppNavMode.entries.forEach { m ->
        ChoiceRow(
            title = m.title + if (m == AppNavMode.TABS) " (پیش‌فرض)" else "",
            subtitle = m.subtitle,
            selected = AppLookState.navMode == m,
            tag = "nav_mode_${m.name.lowercase()}"
        ) { AppLookState.updateNavMode(ctx, m) }
    }
}

/** clean-ui: مدل‌های ظاهر که در «ظاهر و چیدمان» همیشه پیدا هستند (به همین ترتیب فهرست اصلی). */
internal val MAIN_LOOKS = setOf(AppLook.CALM, AppLook.PRINT, AppLook.SEPIA, AppLook.NIGHT_DIM, AppLook.LARGE_READ, AppLook.HIGH_CONTRAST)

@Composable
private fun ChoiceRow(title: String, subtitle: String, selected: Boolean, tag: String, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(Radius.s))
            .clickable(role = Role.RadioButton) { onClick() }
            .background(if (selected) c.primary.copy(alpha = 0.10f) else Color.Transparent)
            .semantics { contentDescription = title + "، " + subtitle + if (selected) "، انتخاب‌شده" else "" }
            .padding(horizontal = Space.xs, vertical = Space.xs)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(Modifier.width(Space.s))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium.atLeast14(),
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (selected) c.primary else c.onSurface
            )
            Text(subtitle, style = MaterialTheme.typography.bodyMedium.atLeast14(), color = c.onSurfaceVariant)
        }
    }
}

/** رنگ‌ها: همان CalmPalette (پنج رنگ قبلی + کاغذی کرم، سفید، سبز ملایم، آبی ملایم) و «شب»؛ سه‌تایی در هر ردیف تا روی ۳۲۰dp جا شود. */
@Composable
private fun ColorGrid(
    selected: CalmPalette,
    paletteEnabled: Boolean,
    nightSelected: Boolean,
    onSelect: (CalmPalette) -> Unit,
    onNight: () -> Unit
) {
    val c = MaterialTheme.colorScheme
    data class Opt(val key: String, val title: String, val swatch: Color, val ring: Color, val sel: Boolean, val enabled: Boolean, val onClick: () -> Unit)
    val opts = CalmPalette.entries.map { p ->
        Opt(
            key = p.name.lowercase(),
            title = p.title + if (p == CalmPalette.SAGE) " (پیش‌فرض)" else "",
            swatch = p.swatch,
            ring = p.scheme(false).background,
            sel = paletteEnabled && p == selected,
            enabled = paletteEnabled,
            onClick = { onSelect(p) }
        )
    } + Opt("night", "شب", Color(0xFF15181B), Color(0xFF2B2F33), nightSelected, true, onNight)
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Space.xs)) {
        opts.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.xs)) {
                row.forEach { o ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 72.dp)
                            .clip(RoundedCornerShape(Radius.s))
                            .clickable(role = Role.RadioButton) { o.onClick() }
                            .background(if (o.sel) c.primary.copy(alpha = 0.10f) else Color.Transparent)
                            .semantics { contentDescription = o.title + if (o.sel) "، انتخاب‌شده" else "" }
                            .padding(vertical = Space.s, horizontal = Space.xxs)
                            .testTag("palette_${o.key}")
                    ) {
                        Box(
                            Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(o.ring)
                                .border(BorderStroke(1.dp, c.outline.copy(alpha = 0.7f)), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                Modifier.size(22.dp).clip(CircleShape).background(o.swatch.copy(alpha = if (o.enabled) 1f else 0.45f)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (o.sel) Icon(Icons.Filled.Check, null, tint = contrastOn(o.swatch), modifier = Modifier.size(16.dp))
                            }
                        }
                        Spacer(Modifier.height(Space.xs))
                        Text(
                            o.title,
                            style = MaterialTheme.typography.bodyMedium.atLeast14(),
                            fontWeight = if (o.sel) FontWeight.Bold else FontWeight.Normal,
                            color = if (o.sel) c.onSurface else c.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 2
                        )
                    }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** «سبک صفحهٔ درس»: همان سبک خواندن موجود (همان برگهٔ انتخاب)؛ این‌جا فقط یک در به آن است. */
@Composable
private fun LessonStyleRow() {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val current = rememberReadingStyle()
    var open by rememberSaveable { mutableStateOf(false) }
    ChoiceRowLink(
        title = "سبک صفحهٔ درس",
        value = current.label,
        tag = "look_reading_style"
    ) { open = true }
    if (open) {
        com.example.ui.calm.pagestyles.ReadingStyleChooserSheet(
            current = current,
            onPick = { s -> ReadingStyleState.update(ctx, s); open = false },
            onDismiss = { open = false },
            preview = null,
            forAllLessons = null,
            onForAllLessons = {}
        )
    }
}

@Composable
private fun ChoiceRowLink(title: String, value: String, tag: String, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(Radius.s))
            .clickable(role = Role.Button) { onClick() }
            .padding(horizontal = Space.xs, vertical = Space.xs)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium.atLeast14(), fontWeight = FontWeight.SemiBold, color = c.onSurface)
            Text(value, style = MaterialTheme.typography.bodyMedium.atLeast14(), color = c.primary)
        }
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = null,
            tint = c.onSurfaceVariant,
            modifier = Modifier.size(22.dp)
        )
    }
}



/** v76: one Moalem28 settings section: SectionTitle + FancyCard */
@Composable
private fun M28SetSection(title: String, tag: String? = null, content: @Composable () -> Unit) {
    androidx.compose.foundation.layout.Column {
        com.example.ui.m28.SectionTitle(title)
        com.example.ui.m28.FancyCard(modifier = if (tag != null) Modifier.testTag(tag) else Modifier) { content() }
    }
}

/** v76: MyAppCfu-only look models + navigation layout (the rest of LookAndLayoutChooser lives in the Moalem28 sections) */
@Composable
private fun M28LookRows() {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    AppLookState.init(ctx)
    val pinnedLook = remember { AppLookState.look }
    val shownLooks = remember(pinnedLook) { AppLook.entries.filter { it in MAIN_LOOKS || it == pinnedLook } }
    val lookRow: @Composable (AppLook) -> Unit = { look ->
        ChoiceRow(
            title = look.title + if (look == AppLook.CALM) " (پیش‌فرض)" else "",
            subtitle = look.subtitle, selected = AppLookState.look == look, tag = "look_${look.name.lowercase()}"
        ) { AppLookState.updateLook(ctx, look) }
    }
    shownLooks.forEach { lookRow(it) }
    MoreFold("look_more_fold", inset = 0.dp) { AppLook.entries.filter { it !in shownLooks }.forEach { lookRow(it) } }
    SettingDivider()
    SettingLabel("چیدمان")
    AppNavMode.entries.forEach { m ->
        ChoiceRow(
            title = m.title + if (m == AppNavMode.TABS) " (پیش‌فرض)" else "",
            subtitle = m.subtitle, selected = AppLookState.navMode == m, tag = "nav_mode_${m.name.lowercase()}"
        ) { AppLookState.updateNavMode(ctx, m) }
    }
}
