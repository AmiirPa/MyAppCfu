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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
    val controller = LocalAppThemeController.current
    val ui = rememberUiPrefs()
    val prefs = LocalCalmPrefs.current
    val dynamicSupported = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("calm_settings_screen"),
        contentPadding = PaddingValues(bottom = Space.xxxl)
    ) {
        item(key = "hdr") { BackHeader("تنظیمات", onBack = { nav.pop() }) }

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
                SettingDivider()
                SettingLabel("سبک گرافیکی")
                ArtStylePicker(
                    selected = ui.artStyle,
                    enabled = ui.showIllustrations,
                    onSelect = { ui.updateArtStyle(it) }
                )
                SettingHint(
                    if (!ui.showIllustrations) "تصاویر خاموش است؛ برای دیدن سبک گرافیکی «نمایش تصاویر» را روشن کن."
                    else if (ui.artStyle == com.example.ui.theme.ArtStyle.MINIMAL) "مینیمال: سطح ساده و یک نشانهٔ کوچک برای هر درس؛ بی‌حرکت و سبک‌ترین حالت."
                    else "با جزییات: جلد و تصویر اختصاصی هر کتاب و درس."
                )
                SwitchRow(
                    title = "نمایش تصاویر",
                    subtitle = "خاموش: هیچ تصویری رسم نمی‌شود؛ جلدها و قاب‌ها سطح سادهٔ هم‌رنگ می‌شوند",
                    checked = ui.showIllustrations,
                    tag = "switch_illustrations"
                ) { ui.updateShowIllustrations(it) }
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
                SwitchRow("زیرخط نکتهٔ مهم", "خط ملایم زیر نکته‌های کلیدی", controller.isUnderlineKeyPointsEnabled, "switch_underline") { controller.updateUnderlineKeyPoints(it) }
                SwitchRow("«اول این‌ها رو بلد باش» بالای درس", "پیش‌نیازها و اصطلاح‌های لازم پیش از شروع", controller.showPrerequisitesBeforeLesson, "switch_prereq") { controller.updateShowPrerequisitesBeforeLesson(it) }
                SwitchRow("رمزهای حفظ", "قلاب‌های حافظه داخل متن درس", controller.showMnemonicsAndMemoryTricks, "switch_mnemonics") { controller.updateShowMnemonicsAndMemoryTricks(it) }
                SettingHint("نکته‌های من: روی هر خط درس انگشت را نگه دار تا علامت بخورد و ذخیره شود.")
            }
        }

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

/** کنترل چندگزینه‌ای یک‌خطی (همهٔ گزینه‌ها هم‌عرض، بدون شکستن متن). */
@Composable
fun Segmented(options: List<String>, selected: Int, tagPrefix: String, onSelect: (Int) -> Unit) {
    val c = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.m))
            .background(c.surfaceContainerHighest)
            .padding(Space.xs),
        horizontalArrangement = Arrangement.spacedBy(Space.xs)
    ) {
        options.forEachIndexed { i, label ->
            val sel = i == selected
            Box(
                Modifier
                    .weight(1f)
                    .heightIn(min = 40.dp)
                    .clip(RoundedCornerShape(Radius.s))
                    .background(if (sel) c.surface else androidx.compose.ui.graphics.Color.Transparent)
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

/**
 * انتخاب سبک گرافیکی با پیش‌نمایش زندهٔ کوچک (سه جلد ایستا در همان سبک).
 * پیش‌نمایش‌ها با LocalArtStyleOverride رسم می‌شوند و به تنظیم فعلی کاربر وابسته نیستند.
 */
@Composable
private fun ArtStylePicker(
    selected: com.example.ui.theme.ArtStyle,
    enabled: Boolean,
    onSelect: (com.example.ui.theme.ArtStyle) -> Unit
) {
    val c = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.s)) {
        com.example.ui.theme.ArtStyle.entries.forEach { style ->
            val sel = style == selected
            Column(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(Radius.m))
                    .background(if (sel) c.primaryContainer.copy(alpha = 0.45f) else c.surfaceContainerHighest)
                    .border(
                        BorderStroke(if (sel) 2.dp else 0.5.dp, if (sel) c.primary else c.outlineVariant),
                        RoundedCornerShape(Radius.m)
                    )
                    .clickable(enabled = enabled, role = Role.RadioButton) { onSelect(style) }
                    .semantics { contentDescription = style.label + if (sel) "، انتخاب‌شده" else "" }
                    .padding(Space.s)
                    .testTag("art_style_${style.name}"),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                androidx.compose.runtime.CompositionLocalProvider(
                    com.example.ui.calm.art.LocalArtStyleOverride provides style
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(Space.xs)) {
                        listOf("farsi", "math", "history").forEach { id ->
                            com.example.ui.calm.art.BookCoverObject(
                                id,
                                com.example.data.curriculum.Grade.G10,
                                width = 30.dp,
                                corner = 5.dp
                            )
                        }
                    }
                }
                Spacer(Modifier.height(Space.s))
                Text(
                    style.label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                    color = if (!enabled) c.onSurfaceVariant.copy(alpha = 0.6f) else if (sel) c.primary else c.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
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
