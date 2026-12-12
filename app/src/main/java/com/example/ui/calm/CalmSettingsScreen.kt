package com.example.ui.calm

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import com.example.ui.svgtext.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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
import com.example.ui.calm.ds.Radius
import com.example.ui.calm.ds.Space
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.BackgroundStyle
import com.example.ui.theme.LocalAppThemeController
import com.example.ui.theme.rememberUiPrefs
import kotlin.math.roundToInt

/*
 * تنظیمات v7 — یک صفحهٔ گروه‌بندی‌شده و تمیز
 * ------------------------------------------
 * هر تنظیم فقط یک بار و همان‌جا قابل تغییر است (بدون زیرصفحه‌های تودرتو و کنترل‌های تکراری):
 *   ظاهر · متن و خواندن · درس و مطالعه · حرکت و لمس · حساب و داده
 * «حساب» و «داده و عیب‌یابی» صفحه‌های کامل قدیمی را باز می‌کنند (ورود گوگل، پشتیبان، APK، گزارش خطا).
 */
@Composable
fun CalmSettingsScreen(nav: CalmNavigator) {
    if (com.example.ui.theme.isMinimalUi()) CalmSettingsScreenMinimal(nav) else CalmSettingsScreenClassic(nav)
}

@Composable
private fun CalmSettingsScreenClassic(nav: CalmNavigator) {
    val controller = LocalAppThemeController.current
    val ui = rememberUiPrefs()
    val prefs = LocalCalmPrefs.current
    val dynamicSupported = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("calm_settings_screen"),
        contentPadding = PaddingValues(bottom = Space.xxxl)
    ) {
        item(key = "hdr") { BackHeader("تنظیمات", onBack = { nav.pop() }) }

        // ───────── سبک رابط کاربری (مینیمال / کلاسیک) ─────────
        item(key = "ui_style") {
            val context = androidx.compose.ui.platform.LocalContext.current
            val style = com.example.ui.theme.rememberUiStyle()
            val styles = com.example.ui.theme.UiStyle.entries
            SettingsGroup("سبک رابط کاربری") {
                Segmented(
                    options = listOf("مینیمال", "کلاسیک"),
                    selected = styles.indexOf(style),
                    tagPrefix = "ui_style"
                ) { i -> com.example.ui.theme.UiStyleState.update(context, styles[i]) }
                SettingHint(
                    if (style == com.example.ui.theme.UiStyle.MINIMAL)
                        "ساده و گرم: رنگ‌های نرم هر درس، تصویرهای کوچک، بدون شلوغی و پس‌زمینهٔ تزئینی. شکل‌ها و نمودارهای آموزشی درس‌ها همیشه نمایش داده می‌شوند."
                    else "رابط کاربری کامل با همهٔ تصاویر، رنگ‌ها، کارت‌ها، انیمیشن‌ها و پس‌زمینه‌ها."
                )
                // رنگ‌بندی متن‌ها: رنگ‌های معنایی متن درس (قاعده، حفظی، دام، مثال، هایلایت، سرتیتر، پیوند)
                SettingDivider()
                SettingLabel("رنگ‌بندی متن‌ها")
                val textColors = com.example.ui.theme.rememberTextColorStyle()
                val textOptions = com.example.ui.theme.TextColorStyle.entries
                Segmented(
                    options = textOptions.map { it.label },
                    selected = textOptions.indexOf(textColors),
                    tagPrefix = "text_colors"
                ) { i -> com.example.ui.theme.TextColorState.update(context, textOptions[i]) }
                SettingHint(
                    if (textColors == com.example.ui.theme.TextColorStyle.WARM)
                        "رنگ‌های متن درس (فرمول، حفظی، دام، مثال، هایلایت‌ها و سرتیترها) با پالت نرم همین سبک هماهنگ می‌شوند."
                    else "رنگ‌های اصلی متن درس، دقیقاً مثل نسخهٔ کلاسیک."
                )
            }
        }

        // ───────── ظاهر ─────────
        item(key = "appearance") {
            SettingsGroup("ظاهر") {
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
                SettingDivider()
                SettingLabel("رنگ‌ها")
                PaletteRow(
                    selected = prefs.palette,
                    enabled = !(controller.useDynamicColor && dynamicSupported),
                    onSelect = { p ->
                        if (controller.useDynamicColor) controller.updateDynamicColor(false)
                        prefs.updatePalette(p)
                    }
                )
                if (dynamicSupported) {
                    SwitchRow(
                        title = "رنگ پویا (Material You)",
                        subtitle = "رنگ‌ها از تصویر زمینهٔ گوشی",
                        checked = controller.useDynamicColor,
                        tag = "switch_dynamic_color"
                    ) { controller.updateDynamicColor(it) }
                }
                SettingDivider()
                SettingLabel("پس‌زمینه")
                com.example.ui.calm.art.backgrounds.AppBackgroundPicker()
                SettingHint("حرکت پس‌زمینه‌ها بسیار آرام است و با «کاهش حرکت» ثابت می‌شود.")
            }
        }

        // ───────── متن و خواندن ─────────
        item(key = "reading") {
            SettingsGroup("متن و خواندن") {
                SettingLabel("اندازهٔ متن درس")
                val readingSteps = listOf(0.9f, 1f, 1.12f, 1.25f)
                val rIdx = readingSteps.indices.minByOrNull { kotlin.math.abs(readingSteps[it] - prefs.readingScale) } ?: 1
                Segmented(listOf("کوچک", "معمولی", "بزرگ", "خیلی بزرگ"), rIdx, "reading_size") { prefs.updateReadingScale(readingSteps[it]) }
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
            }
        }

        // ───────── درس و مطالعه ─────────
        item(key = "study") {
            SettingsGroup("درس و مطالعه") {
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
                SwitchRow("اعراب رنگی", "فتحه، کسره، ضمه و … هر کدام یک رنگ (عربی و قرآن)", controller.isColoredDiacriticsEnabled, "switch_colored_harakat") { controller.updateColoredDiacritics(it) }
                SwitchRow("هایلایت نکته‌های مهم", "پس‌زمینهٔ ملایم برای خط‌های «نکته»", controller.isHighlighterEnabled, "switch_highlighter") { controller.updateHighlighter(it) }
                SwitchRow("خط زیر نکته‌های مهم", "یک خط صاف و تمیز زیر مطالب خیلی مهم (بدون کادر رنگی پشتش)", controller.isUnderlineKeyPointsEnabled, "switch_underline") { controller.updateUnderlineKeyPoints(it) }
                SwitchRow("«اول این‌ها رو بلد باش» بالای درس", "پیش‌نیازها و اصطلاح‌های لازم پیش از شروع", controller.showPrerequisitesBeforeLesson, "switch_prereq") { controller.updateShowPrerequisitesBeforeLesson(it) }
                SwitchRow("رمزهای حفظ", "قلاب‌های حافظه داخل متن درس", controller.showMnemonicsAndMemoryTricks, "switch_mnemonics") { controller.updateShowMnemonicsAndMemoryTricks(it) }
                SettingHint("نکته‌های من: روی هر خط درس انگشت را نگه دار تا علامت بخورد و ذخیره شود.")
            }
        }

        // ───────── فونت عربی (فقط متن عربی؛ reading/ArabicFontSettings.kt) ─────────
        item(key = "arabic_font") { com.example.ui.calm.reading.ArabicFontSettingsCard() }

        // ───────── حرکت و لمس ─────────
        item(key = "motion") {
            SettingsGroup("حرکت و لمس") {
                SwitchRow("کاهش حرکت", "گذارها و پس‌زمینه‌ها بی‌حرکت می‌شوند", controller.reduceMotionEnabled, "switch_reduce_motion") { controller.updateReduceMotion(it) }
                SwitchRow("لرزش لمسی", "بازخورد سبک هنگام لمس", ui.hapticsEnabled, "switch_haptics") { ui.updateHaptics(it) }
            }
        }

        // ───────── حساب و داده ─────────
        item(key = "account") {
            SectionHeader("حساب و داده")
            GroupCard {
                GroupRow(
                    title = "حساب و همگام‌سازی",
                    subtitle = "ورود اختیاری با گوگل؛ بدون ورود همه‌چیز روی دستگاه ذخیره می‌شود",
                    icon = Icons.Outlined.AccountCircle,
                    onClick = { nav.push(Route.Tool(ToolId.ADVANCED_SETTINGS, "legacy:ACCOUNT")) },
                    modifier = Modifier.testTag("settings_account")
                )
                GroupDivider()
                GroupRow(
                    title = "داده، پشتیبان و عیب‌یابی",
                    subtitle = "حافظهٔ موقت، فایل نصبی، گزارش خطا و بازنشانی",
                    icon = Icons.Outlined.Storage,
                    onClick = { nav.push(Route.Tool(ToolId.ADVANCED_SETTINGS, "legacy:DATA")) },
                    modifier = Modifier.testTag("settings_data")
                )
            }
        }
        // عیب‌یابی بدون adb: متن آخرین خرابی/هنگ ذخیره‌شده روی دستگاه، با دکمهٔ کپی.
        item(key = "crash_report") {
            CrashReportSection()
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

/* ───────────── اجزای تنظیمات ───────────── */

@Composable
private fun SettingsGroup(title: String, content: @Composable () -> Unit) {
    SectionHeader(title)
    CalmCard(modifier = Modifier.padding(horizontal = Space.screen), contentPadding = PaddingValues(horizontal = Space.l, vertical = Space.m)) {
        content()
    }
}

@Composable
private fun SettingLabel(text: String) {
    if (com.example.ui.theme.isMinimalUi()) SettingLabelMinimal(text = text) else SettingLabelClassic(text = text)
}

@Composable
private fun SettingLabelClassic(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(top = Space.xs, bottom = Space.s)
    )
}

@Composable
private fun SettingLabelMinimal(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(top = Space.xs, bottom = Space.s)
    )
}

@Composable
private fun SettingHint(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = Space.s, bottom = Space.xs)
    )
}

@Composable
private fun SettingDivider() {
    androidx.compose.material3.HorizontalDivider(
        modifier = Modifier.padding(vertical = Space.m),
        thickness = 0.5.dp,
        color = MaterialTheme.colorScheme.outlineVariant
    )
}

/**
 * کنترل چندگزینه‌ای (همهٔ گزینه‌ها هم‌عرض).
 * Graphics Pro (2): گزینهٔ انتخاب‌شده سایهٔ نرم و رنگ تأکیدی کم‌رنگ دارد؛ در فونت خیلی درشت (≥۱٫۳)
 * یا عرض خیلی کم، گزینه‌های ۴تایی دوردیفه چیده می‌شوند تا هیچ برچسبی بریده نشود.
 */
@Composable
fun Segmented(options: List<String>, selected: Int, tagPrefix: String, onSelect: (Int) -> Unit) {
    if (com.example.ui.theme.isMinimalUi()) SegmentedMinimal(options = options, selected = selected, tagPrefix = tagPrefix, onSelect = onSelect) else SegmentedClassic(options = options, selected = selected, tagPrefix = tagPrefix, onSelect = onSelect)
}

@Composable
private fun SegmentedClassic(options: List<String>, selected: Int, tagPrefix: String, onSelect: (Int) -> Unit) {
    val c = MaterialTheme.colorScheme
    val fontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale
    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
        val perOption = maxWidth / options.size.coerceAtLeast(1)
        val twoRows = options.size >= 4 && (fontScale >= 1.3f || perOption < 76.dp)
        val rows = if (twoRows) options.indices.chunked((options.size + 1) / 2) else listOf(options.indices.toList())
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Radius.m))
                .background(c.surfaceContainerHighest)
                .padding(Space.xs),
            verticalArrangement = Arrangement.spacedBy(Space.xs)
        ) {
            rows.forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.xs)) {
                    row.forEach { i ->
                        val label = options[i]
                        val sel = i == selected
                        val shape = RoundedCornerShape(Radius.s)
                        Box(
                            Modifier
                                .weight(1f)
                                .heightIn(min = 40.dp)
                                .then(if (sel) Modifier.shadow(1.5.dp, shape, clip = false) else Modifier)
                                .clip(shape)
                                .background(
                                    if (sel) androidx.compose.ui.graphics.lerp(c.surface, c.primary, 0.08f)
                                    else androidx.compose.ui.graphics.Color.Transparent
                                )
                                .clickable(role = Role.RadioButton) { onSelect(i) }
                                .semantics { contentDescription = label + if (sel) "، انتخاب‌شده" else "" }
                                .testTag("${tagPrefix}_$i"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                color = if (sel) c.primary else c.onSurfaceVariant,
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
private fun SegmentedMinimal(options: List<String>, selected: Int, tagPrefix: String, onSelect: (Int) -> Unit) {
    // minimal-ui: کنترل تخت با خط مویی؛ گزینهٔ انتخاب‌شده فقط با رنگ تأکیدی کم‌رنگ (بدون سایه).
    val c = MaterialTheme.colorScheme
    val fontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale
    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
        val perOption = maxWidth / options.size.coerceAtLeast(1)
        val twoRows = options.size >= 4 && (fontScale >= 1.3f || perOption < 76.dp)
        val rows = if (twoRows) options.indices.chunked((options.size + 1) / 2) else listOf(options.indices.toList())
        val outer = RoundedCornerShape(Radius.m)
        Column(
            Modifier
                .fillMaxWidth()
                .clip(outer)
                .border(BorderStroke(1.dp, c.outlineVariant), outer)
                .padding(Space.xs),
            verticalArrangement = Arrangement.spacedBy(Space.xs)
        ) {
            rows.forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.xs)) {
                    row.forEach { i ->
                        val label = options[i]
                        val sel = i == selected
                        val shape = RoundedCornerShape(Radius.s)
                        Box(
                            Modifier
                                .weight(1f)
                                .heightIn(min = 40.dp)
                                .clip(shape)
                                .background(
                                    if (sel) c.primary.copy(alpha = 0.10f)
                                    else androidx.compose.ui.graphics.Color.Transparent
                                )
                                .clickable(role = Role.RadioButton) { onSelect(i) }
                                .semantics { contentDescription = label + if (sel) "، انتخاب‌شده" else "" }
                                .testTag("${tagPrefix}_$i"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (sel) c.primary else c.onSurfaceVariant,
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
    if (com.example.ui.theme.isMinimalUi()) SwitchRowMinimal(title = title, subtitle = subtitle, checked = checked, tag = tag, onChange = onChange) else SwitchRowClassic(title = title, subtitle = subtitle, checked = checked, tag = tag, onChange = onChange)
}

@Composable
private fun SwitchRowClassic(title: String, subtitle: String?, checked: Boolean, tag: String, onChange: (Boolean) -> Unit) {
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
private fun SwitchRowMinimal(title: String, subtitle: String?, checked: Boolean, tag: String, onChange: (Boolean) -> Unit) {
    // minimal-ui: ردیف ساده با حداقل ارتفاع ۶۰dp.
    val c = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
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
    if (com.example.ui.theme.isMinimalUi()) SliderRowMinimal(title = title, valueText = valueText, value = value, range = range, steps = steps, onChange = onChange) else SliderRowClassic(title = title, valueText = valueText, value = value, range = range, steps = steps, onChange = onChange)
}

@Composable
private fun SliderRowClassic(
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

@Composable
private fun SliderRowMinimal(
    title: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int,
    onChange: (Float) -> Unit
) {
    // minimal-ui: مقدار با وزن متوسط و رنگ خنثی؛ رنگ تأکیدی فقط روی خود اسلایدر.
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().padding(vertical = Space.xs)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = c.onSurface, modifier = Modifier.weight(1f))
            Text(valueText, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = c.onSurfaceVariant)
        }
        Slider(value = value.coerceIn(range), onValueChange = onChange, valueRange = range, steps = steps)
    }
}

@Composable
private fun PaletteRow(selected: CalmPalette, enabled: Boolean, onSelect: (CalmPalette) -> Unit) {
    val c = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        CalmPalette.entries.forEach { p ->
            val sel = enabled && p == selected
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(Radius.s))
                    .clickable(role = Role.RadioButton) { onSelect(p) }
                    .padding(vertical = Space.s)
                    .testTag("palette_${p.name.lowercase()}")
            ) {
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(p.swatch.copy(alpha = if (enabled) 1f else 0.45f))
                        .then(if (sel) Modifier.border(BorderStroke(3.dp, c.surface), CircleShape) else Modifier),
                    contentAlignment = Alignment.Center
                ) {
                    if (sel) androidx.compose.material3.Icon(Icons.Filled.Check, null, tint = androidx.compose.ui.graphics.Color.White, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.height(Space.xs))
                Text(
                    p.title,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (sel) c.onSurface else c.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun BackgroundPicker(selected: BackgroundStyle, onSelect: (BackgroundStyle) -> Unit) {
    val c = MaterialTheme.colorScheme
    LazyRow(horizontalArrangement = Arrangement.spacedBy(Space.s), contentPadding = PaddingValues(vertical = Space.xs)) {
        items(BackgroundStyle.entries, key = { it.name }) { style ->
            val sel = style == selected
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(Radius.m))
                    .clickable(role = Role.RadioButton) { onSelect(style) }
                    .testTag("bg_${style.name.lowercase()}")
            ) {
                Surface(
                    shape = RoundedCornerShape(Radius.m),
                    color = c.background,
                    border = BorderStroke(if (sel) 2.dp else 0.8.dp, if (sel) c.primary else c.outlineVariant),
                    modifier = Modifier.size(width = 72.dp, height = 96.dp)
                ) {
                    // پیش‌نمایش زنده همان پس‌زمینه (فقط وقتی این ردیف دیده می‌شود ترکیب می‌شود)
                    com.example.ui.calm.art.AppBackdrop(style, Modifier.fillMaxSize())
                }
                Spacer(Modifier.height(Space.xs))
                Text(
                    style.label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                    color = if (sel) c.primary else c.onSurfaceVariant
                )
            }
        }
    }
}

/* ───────────── تنظیمات مینیمال: ۵ گروه فشرده ─────────────
 * فقط مسیر مینیمال. هیچ گزینه‌ای حذف نشده؛ هر بخش قدیمی به یکی از این گروه‌ها منتقل شده است:
 *   ظاهر           ← سبک رابط کاربری + رنگ‌بندی متن‌ها + ظاهر (حالت، رنگ‌ها، رنگ پویا، پس‌زمینه) + حرکت و لمس
 *   متن و خواندن   ← متن و خواندن + فونت عبارات عربی (زیرصفحه) + اعراب رنگی/هایلایت/خط زیر از «درس و مطالعه»
 *   مطالعه و هدف   ← نقطهٔ شروع، هدف روزانه، پیش‌نیازها، رمزهای حفظ، راهنمای «نکته‌های من»
 *   حساب و داده    ← حساب و همگام‌سازی + داده، پشتیبان و عیب‌یابی (همان صفحه‌های قبلی)
 *   درباره         ← نسخهٔ برنامه + گزارش آخرین خطا (زیرصفحه)
 * گزینه‌های کم‌کاربردتر داخل «بیشتر» (بسته به‌طور پیش‌فرض) هستند. کلیدهای ذخیره‌سازی تغییری نکرده‌اند.
 */
private enum class MinimalSettingsSub { ARABIC_FONT, CRASH_REPORT }

@Composable
private fun CalmSettingsScreenMinimal(nav: CalmNavigator) {
    var sub by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf<String?>(null) }
    androidx.activity.compose.BackHandler(enabled = sub != null) { sub = null }
    when (sub) {
        MinimalSettingsSub.ARABIC_FONT.name -> MinimalSettingsSubPage("فونت عبارات عربی", "settings_sub_arabic_font", onBack = { sub = null }) {
            com.example.ui.calm.reading.ArabicFontSettingsCard()
        }
        MinimalSettingsSub.CRASH_REPORT.name -> MinimalSettingsSubPage("عیب‌یابی", "settings_sub_crash_report", onBack = { sub = null }) {
            CrashReportSection()
        }
        else -> MinimalSettingsMain(nav, onOpenSub = { sub = it.name })
    }
}

@Composable
private fun MinimalSettingsSubPage(title: String, tag: String, onBack: () -> Unit, content: @Composable () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag(tag),
        contentPadding = PaddingValues(bottom = Space.xxxl)
    ) {
        item(key = "sub_hdr") { BackHeader(title, onBack = onBack) }
        item(key = "sub_body") { content() }
    }
}

@Composable
private fun MinimalSettingsMain(nav: CalmNavigator, onOpenSub: (MinimalSettingsSub) -> Unit) {
    val controller = LocalAppThemeController.current
    val ui = rememberUiPrefs()
    val prefs = LocalCalmPrefs.current
    val dynamicSupported = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S
    val c = MaterialTheme.colorScheme

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("calm_settings_screen"),
        contentPadding = PaddingValues(bottom = Space.xxxl)
    ) {
        item(key = "hdr") { BackHeader("تنظیمات", onBack = { nav.pop() }) }

        // ───────── ۱. ظاهر ─────────
        item(key = "g_appearance") {
            val context = androidx.compose.ui.platform.LocalContext.current
            val style = com.example.ui.theme.rememberUiStyle()
            val styles = com.example.ui.theme.UiStyle.entries
            MinimalSettingsCard("ظاهر", CalmSvgIcons.ThemeSunMoon, c.primary, "settings_group_appearance") {
                SettingLabel("سبک رابط کاربری")
                // redesign-wash: سه سبک — «موج رنگ» (پیش‌فرض تازه)، مینیمال و کلاسیک؛ هر سه همیشه قابل انتخاب‌اند.
                val styleOrder = listOf(com.example.ui.theme.UiStyle.WASH, com.example.ui.theme.UiStyle.MINIMAL, com.example.ui.theme.UiStyle.CLASSIC)
                Segmented(
                    options = styleOrder.map { it.label },
                    selected = styleOrder.indexOf(style),
                    tagPrefix = "ui_style"
                ) { i -> com.example.ui.theme.UiStyleState.update(context, styleOrder[i]) }
                if (style == com.example.ui.theme.UiStyle.WASH) SettingHint(
                    "هر درس رنگ پررنگ و تصویر خودش را دارد؛ برنامه مستقیم با درس بعدی باز می‌شود و بقیهٔ بخش‌ها در منوی کوچک‌اند."
                ) else SettingHint(
                    if (style == com.example.ui.theme.UiStyle.MINIMAL)
                        "ساده و گرم: رنگ‌های نرم هر درس، تصویرهای کوچک، بدون شلوغی و پس‌زمینهٔ تزئینی. شکل‌ها و نمودارهای آموزشی درس‌ها همیشه نمایش داده می‌شوند."
                    else "رابط کاربری کامل با همهٔ تصاویر، رنگ‌ها، کارت‌ها، انیمیشن‌ها و پس‌زمینه‌ها."
                )
                SettingDivider()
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
                SettingDivider()
                SettingLabel("رنگ‌ها")
                PaletteRow(
                    selected = prefs.palette,
                    enabled = true,
                    onSelect = { p -> prefs.updatePalette(p) }
                )
                MinimalMore("settings_more_appearance") {
                    // رنگ‌بندی متن‌ها (پیش‌تر داخل کارت «سبک رابط کاربری»)
                    SettingLabel("رنگ‌بندی متن‌ها")
                    val textColors = com.example.ui.theme.rememberTextColorStyle()
                    val textOptions = com.example.ui.theme.TextColorStyle.entries
                    Segmented(
                        options = textOptions.map { it.label },
                        selected = textOptions.indexOf(textColors),
                        tagPrefix = "text_colors"
                    ) { i -> com.example.ui.theme.TextColorState.update(context, textOptions[i]) }
                    SettingHint(
                        if (textColors == com.example.ui.theme.TextColorStyle.WARM)
                            "رنگ‌های متن درس (فرمول، حفظی، دام، مثال، هایلایت‌ها و سرتیترها) با پالت نرم همین سبک هماهنگ می‌شوند."
                        else "رنگ‌های اصلی متن درس، دقیقاً مثل نسخهٔ کلاسیک."
                    )
                    SettingDivider()
                    // حرکت و لمس (پیش‌تر یک کارت جدا)
                    SettingLabel("حرکت و لمس")
                    SwitchRow("کاهش حرکت", "گذارها و پس‌زمینه‌ها بی‌حرکت می‌شوند", controller.reduceMotionEnabled, "switch_reduce_motion") { controller.updateReduceMotion(it) }
                    SwitchRow("لرزش لمسی", "بازخورد سبک هنگام لمس", ui.hapticsEnabled, "switch_haptics") { ui.updateHaptics(it) }
                    SettingDivider()
                    // رنگ پویا و پس‌زمینه فقط در سبک کلاسیک اعمال می‌شوند؛ این‌جا هم قابل تنظیم‌اند تا چیزی گم نشود.
                    SettingLabel("مخصوص سبک کلاسیک")
                    SettingHint("این گزینه‌ها در سبک کلاسیک دیده می‌شوند؛ انتخابت همین حالا ذخیره می‌شود.")
                    if (dynamicSupported) {
                        SwitchRow(
                            title = "رنگ پویا (Material You)",
                            subtitle = "رنگ‌ها از تصویر زمینهٔ گوشی",
                            checked = controller.useDynamicColor,
                            tag = "switch_dynamic_color"
                        ) { controller.updateDynamicColor(it) }
                    }
                    SettingLabel("پس‌زمینه")
                    com.example.ui.calm.art.backgrounds.AppBackgroundPicker()
                    SettingHint("حرکت پس‌زمینه‌ها بسیار آرام است و با «کاهش حرکت» ثابت می‌شود.")
                }
            }
        }

        // ───────── redesign-wash: حالت خواندن و «حالت هانوفر» (فقط در سبک «موج رنگ») ─────────
        item(key = "g_wash_reading") {
            if (com.example.ui.theme.isWashUi()) {
                MinimalSettingsCard("حالت خواندن", CalmSvgIcons.TypographyScale, c.primary, "settings_group_reading_mode") {
                    val readingMode = com.example.ui.wash.rememberReadingMode()
                    val ctx = androidx.compose.ui.platform.LocalContext.current
                    com.example.ui.wash.ReadingModeOptions(readingMode) { m -> com.example.ui.wash.ReadingModeState.update(ctx, m) }
                    SettingHint("از داخل هر درس هم با دکمهٔ کتاب بالای صفحه عوض می‌شود. واژه‌نامه و همهٔ کادرها در هر حالت هستند.")
                }
            }
        }
        item(key = "g_wash_fonts") {
            if (com.example.ui.theme.isWashUi()) {
                MinimalSettingsCard("فونت", CalmSvgIcons.TypographyScale, c.tertiary, "settings_group_wash_fonts") {
                    com.example.ui.wash.WashFontSettings(onOpenArabicFont = { onOpenSub(MinimalSettingsSub.ARABIC_FONT) })
                }
            }
        }
        item(key = "g_wash_keypad") {
            if (com.example.ui.theme.isWashUi()) {
                MinimalSettingsCard("حالت هانوفر / گوشی دکمه‌ای", CalmSvgIcons.PathCompass, c.secondary, "settings_group_keypad") {
                    val ctx = androidx.compose.ui.platform.LocalContext.current
                    val km = com.example.ui.wash.rememberKeypadMode()
                    val kOptions = com.example.ui.wash.KeypadMode.entries
                    Segmented(kOptions.map { it.label }, kOptions.indexOf(km), "keypad_mode") { i ->
                        com.example.ui.wash.KeypadModeState.update(ctx, kOptions[i])
                    }
                    SettingHint(
                        "برای صفحه‌های کوچک (مثل هانوفر ۵۳۰۰) و گوشی‌های دکمه‌ای: حروف درشت، رنگ پرکنتراست، حلقهٔ فوکوس روی همه‌چیز، " +
                            "منوی فهرستی، برنامه‌ریز فشرده و حرکت ساده. «خودکار» وقتی عرض صفحه کمتر از ۳۶۰dp باشد یا صفحه‌کلید/D-pad داشته باشد روشن می‌شود."
                    )
                    SettingDivider()
                    SettingLabel("میان‌برهای کلیدها")
                    com.example.ui.wash.keypadShortcutHelp.forEach { (k, v) ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(k, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = c.onSurface, modifier = Modifier.widthIn(min = 64.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(v, style = MaterialTheme.typography.bodySmall, color = c.onSurface)
                        }
                    }
                }
            }
        }

        // ───────── ۲. متن و خواندن (+ فونت عربی) ─────────
        item(key = "g_reading") {
            MinimalSettingsCard("متن و خواندن", CalmSvgIcons.TypographyScale, c.tertiary, "settings_group_reading") {
                SettingLabel("اندازهٔ متن درس")
                val readingSteps = listOf(0.9f, 1f, 1.12f, 1.25f)
                val rIdx = readingSteps.indices.minByOrNull { kotlin.math.abs(readingSteps[it] - prefs.readingScale) } ?: 1
                Segmented(listOf("کوچک", "معمولی", "بزرگ", "خیلی بزرگ"), rIdx, "reading_size") { prefs.updateReadingScale(readingSteps[it]) }
                SettingDivider()
                MinimalNavRow(
                    title = "فونت عبارات عربی",
                    subtitle = "پیش‌نمایش، فونت‌های برنامه و دلخواه، اندازهٔ متن عربی و قلم قرآنی آیه‌ها",
                    tag = "settings_arabic_font_entry"
                ) { onOpenSub(MinimalSettingsSub.ARABIC_FONT) }
                MinimalMore("settings_more_reading") {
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
                    SettingLabel("نشانه‌گذاری متن درس")
                    SwitchRow("اعراب رنگی", "فتحه، کسره، ضمه و … هر کدام یک رنگ (عربی و قرآن)", controller.isColoredDiacriticsEnabled, "switch_colored_harakat") { controller.updateColoredDiacritics(it) }
                    SwitchRow("هایلایت نکته‌های مهم", "پس‌زمینهٔ ملایم برای خط‌های «نکته»", controller.isHighlighterEnabled, "switch_highlighter") { controller.updateHighlighter(it) }
                    SwitchRow("خط زیر نکته‌های مهم", "یک خط صاف و تمیز زیر مطالب خیلی مهم (بدون کادر رنگی پشتش)", controller.isUnderlineKeyPointsEnabled, "switch_underline") { controller.updateUnderlineKeyPoints(it) }
                }
            }
        }

        // ───────── ۳. مطالعه و هدف ─────────
        item(key = "g_study") {
            MinimalSettingsCard("مطالعه و هدف", CalmSvgIcons.PathCompass, c.secondary, "settings_group_study") {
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
                MinimalMore("settings_more_study") {
                    SwitchRow("«اول این‌ها رو بلد باش» بالای درس", "پیش‌نیازها و اصطلاح‌های لازم پیش از شروع", controller.showPrerequisitesBeforeLesson, "switch_prereq") { controller.updateShowPrerequisitesBeforeLesson(it) }
                    SwitchRow("رمزهای حفظ", "قلاب‌های حافظه داخل متن درس", controller.showMnemonicsAndMemoryTricks, "switch_mnemonics") { controller.updateShowMnemonicsAndMemoryTricks(it) }
                    SettingHint("نکته‌های من: روی هر خط درس انگشت را نگه دار تا علامت بخورد و ذخیره شود.")
                }
            }
        }

        // ───────── ۴. حساب و داده ─────────
        item(key = "g_account") {
            MinimalSettingsCard("حساب و داده", Icons.Outlined.Storage, c.primary, "settings_group_account") {
                MinimalNavRow(
                    title = "حساب و همگام‌سازی",
                    subtitle = "ورود اختیاری با گوگل؛ بدون ورود همه‌چیز روی دستگاه ذخیره می‌شود",
                    tag = "settings_account"
                ) { nav.push(Route.Tool(ToolId.ADVANCED_SETTINGS, "legacy:ACCOUNT")) }
                MinimalHairline()
                MinimalNavRow(
                    title = "داده، پشتیبان و عیب‌یابی",
                    subtitle = "حافظهٔ موقت، فایل نصبی، گزارش خطا و بازنشانی",
                    tag = "settings_data"
                ) { nav.push(Route.Tool(ToolId.ADVANCED_SETTINGS, "legacy:DATA")) }
            }
        }

        // ───────── ۵. درباره ─────────
        item(key = "g_about") {
            MinimalSettingsCard("درباره", Icons.Outlined.Info, c.tertiary, "settings_group_about") {
                Text(
                    "صفر تا فرهنگیان • نسخهٔ ${faDigits(BuildConfig.VERSION_NAME)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = Space.xs)
                )
                MinimalHairline()
                MinimalNavRow(
                    title = "گزارش آخرین خطا",
                    subtitle = "متن آخرین خرابی یا هنگ برنامه، با دکمهٔ کپی (بدون ارسال به اینترنت)",
                    tag = "settings_crash_report_entry"
                ) { onOpenSub(MinimalSettingsSub.CRASH_REPORT) }
            }
        }
    }
}

/** کارت گروه مینیمال: سرتیتر با آیکون SVG در کاشی رنگی نرم، گوشهٔ ۱۶dp، خط مویی، بدون سایه. */
@Composable
private fun MinimalSettingsCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: androidx.compose.ui.graphics.Color,
    tag: String,
    content: @Composable () -> Unit
) {
    val c = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    Surface(
        shape = shape,
        color = c.surface,
        border = BorderStroke(1.dp, c.outlineVariant),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Space.screen)
            .padding(top = Space.m)
            .testTag(tag)
    ) {
        Column(Modifier.padding(horizontal = Space.l, vertical = Space.m)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(bottom = Space.s).semantics { contentDescription = title }
            ) {
                Box(
                    Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)).background(warmTint(tint)),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.material3.Icon(icon, contentDescription = null, tint = warmAccent(tint), modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(Space.m))
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = c.onSurface
                )
            }
            MinimalHairline()
            Spacer(Modifier.height(Space.s))
            content()
        }
    }
}

@Composable
private fun MinimalHairline() {
    androidx.compose.material3.HorizontalDivider(
        thickness = 0.5.dp,
        color = MaterialTheme.colorScheme.outlineVariant
    )
}

/** بازشوی «بیشتر»: گزینه‌های کم‌کاربردتر هر گروه؛ بسته به‌طور پیش‌فرض، حالتش با چرخش صفحه می‌ماند. */
@Composable
private fun MinimalMore(tag: String, content: @Composable () -> Unit) {
    var open by androidx.compose.runtime.saveable.rememberSaveable(tag) { androidx.compose.runtime.mutableStateOf(false) }
    val c = MaterialTheme.colorScheme
    Spacer(Modifier.height(Space.s))
    MinimalHairline()
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(role = Role.Button) { open = !open }
            .semantics { contentDescription = if (open) "بستن گزینه‌های بیشتر" else "گزینه‌های بیشتر" }
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            if (open) "کمتر" else "بیشتر",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = c.primary,
            modifier = Modifier.weight(1f)
        )
        androidx.compose.material3.Icon(
            if (open) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
            contentDescription = null,
            tint = c.primary,
            modifier = Modifier.size(20.dp)
        )
    }
    if (open) {
        Column(Modifier.fillMaxWidth().padding(bottom = Space.xs)) { content() }
    }
}

/** ردیف ورود به زیرصفحه داخل کارت گروه (عنوان، توضیح، فلش). */
@Composable
private fun MinimalNavRow(title: String, subtitle: String?, tag: String, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = Space.s)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = c.onSurface)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
            }
        }
        Spacer(Modifier.width(Space.s))
        androidx.compose.material3.Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = null,
            tint = c.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.size(20.dp)
        )
    }
}
