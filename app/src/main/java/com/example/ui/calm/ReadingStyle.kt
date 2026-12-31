package com.example.ui.calm

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.ui.draw.clip
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.UnfoldMore
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material.icons.outlined.ViewCarousel
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.QuestionAnswer
import androidx.compose.material.icons.outlined.TipsAndUpdates
import androidx.compose.material.icons.outlined.SwipeVertical
import androidx.compose.material.icons.outlined.ImportContacts
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.outlined.Article
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.calm.reading.ArabicAwareText as Text

/*
 * «سبک خواندن» (reading_style_prefs_v1)
 * -------------------------------------
 * فقط شیوهٔ نمایش عوض می‌شود؛ هیچ بخش، متن، شکل، سؤال، امتیاز یا منطقی حذف یا عوض نمی‌شود.
 *  • اسکرول عمودی (پیش‌فرض): دقیقاً همان رفتار قبلی برنامه.
 *  • کارت‌های کشویی: کشیدن افقی راست‌به‌چپ (بخش بعدی از سمت چپ می‌آید) + نقطه‌های صفحه + شمارنده.
 *  • صفحه‌به‌صفحه: یک بخش در هر صفحه با دکمه‌های بزرگ «قبلی / بعدی» (بی‌نیاز به کشیدن).
 *  • فهرست جمع‌وجور: فهرست عنوان‌ها؛ با لمس، هر بار فقط یک بخش باز می‌شود.
 * حرکت: فقط یک جابه‌جایی کوتاه صفحه (بی‌حلقه)؛ با «کاهش حرکت» بی‌حرکت.
 */
enum class ReadingStyle(val label: String, val subtitle: String) {
    VERTICAL("اسکرول عمودی", "همان حالت همیشگی: هر بخش با پیمایش بالا و پایین"),
    SWIPE("کارت‌های کشویی", "ورق زدن افقی کارت‌ها؛ کارت بعدی از سمت چپ می‌آید"),
    PAGED("صفحه‌به‌صفحه", "یک بخش در هر صفحه با دکمه‌های بزرگ قبلی و بعدی"),
    COMPACT("فهرست جمع‌وجور", "فهرست عنوان‌ها؛ با لمس، هر بار یک بخش باز می‌شود"),
    // ── سبک‌های افزوده (۱۴۰۵/۰۹/۲۳)؛ چهار سبک بالا دست‌نخورده ──
    FOCUS("تمرکز", "هر بار یک جمله یا تکهٔ کوتاه با حروف درشت؛ با لمس یا «بعدی» تکهٔ بعد"),
    QA("پرسش و پاسخ", "عنوان هر گام مثل یک پرسش؛ توضیح تا لمس نکنی پنهان است"),
    KEYPOINTS("فقط نکته‌ها", "فقط «خیلی ساده»، نکته‌های حفظ و جمع‌بندی؛ متن کامل هر گام با یک لمس"),
    VPAGER("کشویی عمودی", "هر بخش یک صفحهٔ کامل؛ برای بخش بعدی به بالا بکش"),
    BOOK("دو ستونه / کتابی", "روی صفحهٔ پهن (تبلت): دو بخش کنار هم مثل کتاب؛ روی گوشی همان عمودی"),
    // ── سبک‌های صفحهٔ تازه (۱۴۰۵/۰۹/۲۳)؛ نُه سبک بالا دست‌نخورده. فقط شکل نمایش؛ متن درس همان است ──
    PAGE_WHITE_BOOK("کتاب سفید", "صفحهٔ روشن و آرام مثل کتاب؛ جدول‌ها ردیف‌به‌ردیف با گروه‌بندی"),
    PAGE_IDEA_CARD("کارت یک‌ایده", "هر بار یک ایده در یک کارت؛ صیغه‌ها یکی‌یکی با تکه‌های رنگی"),
    PAGE_CONJ_TABLE("جدول صرف", "فهرست صیغه‌ها به‌شکل جدول شخص و عدد و جنس؛ متن دیگر مثل کتاب سفید"),
    PAGE_DARK_FOCUS("تمرکز تیره", "زمینهٔ تیره؛ تکهٔ فعلی روشن و بقیه کم‌رنگ؛ «ادامه» تکهٔ بعد (در همهٔ بخش‌ها)"),
    PAGE_NOTEBOOK("دفتر ماژیک", "کاغذ خط‌دار با ماژیک رنگی روی پایان‌ها و یادداشت چسبان");

    val icon: ImageVector
        get() = when (this) {
            VERTICAL -> Icons.Outlined.ViewAgenda
            SWIPE -> Icons.Outlined.ViewCarousel
            PAGED -> Icons.Outlined.AutoStories
            COMPACT -> Icons.Outlined.UnfoldMore
            FOCUS -> Icons.Outlined.CenterFocusStrong
            QA -> Icons.Outlined.QuestionAnswer
            KEYPOINTS -> Icons.Outlined.TipsAndUpdates
            VPAGER -> Icons.Outlined.SwipeVertical
            BOOK -> Icons.Outlined.ImportContacts
            PAGE_WHITE_BOOK -> Icons.Outlined.Article
            PAGE_IDEA_CARD -> Icons.Outlined.Style
            PAGE_CONJ_TABLE -> Icons.Outlined.TableChart
            PAGE_DARK_FOCUS -> Icons.Outlined.DarkMode
            PAGE_NOTEBOOK -> Icons.Outlined.EditNote
        }

    /** یکی از پنج سبک صفحهٔ تازه؟ */
    val isPageStyle: Boolean get() = name.startsWith("PAGE_")

    /**
     * فلش‌کارت و آزمون کوتاه فقط چهار سبک اول را دارند؛ سبک‌های تازه به نزدیک‌ترینشان نگاشته می‌شوند
     * (تمرکز و پرسش‌وپاسخ ← یکی‌یکی، کشویی عمودی ← کشویی، نکته‌ها و کتابی ← عمودی).
     */
    fun forCards(): ReadingStyle = when (this) {
        FOCUS, QA -> PAGED
        VPAGER -> SWIPE
        KEYPOINTS, BOOK -> VERTICAL
        // سبک‌های صفحهٔ تازه فقط برای خوانندهٔ درس‌اند؛ فلش‌کارت و آزمون: «کارت یک‌ایده» ← یکی‌یکی، بقیه ← عمودی
        PAGE_IDEA_CARD -> PAGED
        PAGE_WHITE_BOOK, PAGE_CONJ_TABLE, PAGE_DARK_FOCUS, PAGE_NOTEBOOK -> VERTICAL
        else -> this
    }
}

object ReadingStyleState {
    private const val PREFS = "reading_style_prefs_v1"
    private const val KEY = "reading_style"
    @Volatile private var loaded = false

    var style by mutableStateOf(ReadingStyle.VERTICAL)
        private set

    fun init(context: Context) {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            runCatching {
                val raw = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
                style = ReadingStyle.entries.firstOrNull { it.name == raw } ?: ReadingStyle.VERTICAL
            }
            loaded = true
        }
    }

    fun update(context: Context, value: ReadingStyle) {
        style = value
        loaded = true
        runCatching {
            context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, value.name).apply()
        }
    }

    // ── «برای همهٔ درس‌ها» خاموش: سبک فقط برای همان درس (پرونده‌ای جدا و کوچک؛ سبک همگانی دست نمی‌خورد) ──
    private const val LESSON_PREFS = "reading_style_lesson_v1"
    private const val MAX_LESSON_OVERRIDES = 200
    @Volatile private var lessonLoaded = false
    private val lessonOverrides = androidx.compose.runtime.mutableStateMapOf<String, ReadingStyle>()

    private fun initLessons(context: Context) {
        if (lessonLoaded) return
        synchronized(this) {
            if (lessonLoaded) return
            runCatching {
                context.applicationContext.getSharedPreferences(LESSON_PREFS, Context.MODE_PRIVATE).all.forEach { (k, v) ->
                    val st = ReadingStyle.entries.firstOrNull { it.name == v } ?: return@forEach
                    lessonOverrides[k] = st
                }
            }
            lessonLoaded = true
        }
    }

    /** سبک ویژهٔ این درس، اگر کاربر «برای همهٔ درس‌ها» را خاموش کرده باشد. */
    fun lessonOverride(context: Context, lessonId: String): ReadingStyle? {
        initLessons(context)
        return lessonOverrides[lessonId]
    }

    fun setLessonOverride(context: Context, lessonId: String, value: ReadingStyle?) {
        initLessons(context)
        runCatching {
            val prefs = context.applicationContext.getSharedPreferences(LESSON_PREFS, Context.MODE_PRIVATE)
            if (value == null) {
                lessonOverrides.remove(lessonId)
                prefs.edit().remove(lessonId).apply()
            } else {
                if (lessonId !in lessonOverrides && lessonOverrides.size >= MAX_LESSON_OVERRIDES) {
                    lessonOverrides.keys.firstOrNull()?.let { old -> lessonOverrides.remove(old); prefs.edit().remove(old).apply() }
                }
                lessonOverrides[lessonId] = value
                prefs.edit().putString(lessonId, value.name).apply()
            }
        }
    }
}

/** سبک فعلی؛ با [lessonId] اگر آن درس سبک ویژهٔ خودش را دارد، همان. */
@Composable
fun rememberReadingStyle(lessonId: String? = null): ReadingStyle {
    val ctx = LocalContext.current
    ReadingStyleState.init(ctx)
    val global = ReadingStyleState.style
    return if (lessonId == null) global else ReadingStyleState.lessonOverride(ctx, lessonId) ?: global
}

/** هیچ متنی در این بخش زیر ۱۴sp نیست. */
internal fun TextStyle.atLeast14(): TextStyle =
    if (fontSize.isSp && fontSize.value < 14f) copy(fontSize = 14.sp) else this

/* ───────────── تنظیمات ───────────── */

/** تنظیمات › «سبک خواندن»: درس، فلش‌کارت و آزمون کوتاه. */
@Composable
fun ReadingStyleSettingsCard(modifier: Modifier = Modifier, showTextScaleControls: Boolean = false) {
    val ctx = LocalContext.current
    val current = rememberReadingStyle()
    val c = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = c.surfaceContainerLow,
        modifier = modifier.fillMaxWidth().padding(horizontal = ScreenPadding, vertical = 8.dp).testTag("settings_reading_style")
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("سبک خواندن", style = MaterialTheme.typography.titleMedium.atLeast14(), fontWeight = FontWeight.Bold, color = c.onSurface)
            Text(
                "برای درس‌ها (همهٔ بخش‌ها، «با شکل ببین» و «حفظ کن»)، فلش‌کارت‌ها و آزمون کوتاه. چیزی حذف نمی‌شود؛ فقط شیوهٔ نمایش عوض می‌شود.",
                style = MaterialTheme.typography.bodyMedium.atLeast14(),
                color = c.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
            )
            ReadingStyle.entries.forEach { s ->
                val selected = s == current
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clip16()
                        .clickable(role = Role.RadioButton) { ReadingStyleState.update(ctx, s) }
                        .background(if (selected) c.primary.copy(alpha = 0.10f) else androidx.compose.ui.graphics.Color.Transparent)
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                        .testTag("reading_style_${s.name.lowercase()}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = selected, onClick = { ReadingStyleState.update(ctx, s) })
                    Icon(s.icon, contentDescription = null, tint = if (selected) c.primary else c.onSurfaceVariant, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            s.label + if (s == ReadingStyle.VERTICAL) " (پیش‌فرض)" else "",
                            style = MaterialTheme.typography.titleSmall.atLeast14(),
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (selected) c.primary else c.onSurface
                        )
                        Text(s.subtitle, style = MaterialTheme.typography.bodyMedium.atLeast14(), color = c.onSurfaceVariant)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            ReadingModeControls(showTextScaleControls = showTextScaleControls)
        }
    }
}

private fun Modifier.clip16(): Modifier = this.clip(RoundedCornerShape(12.dp))

/**
 * کلید تغییر سریع سبک خواندن در سربرگ درس: برگهٔ پایین «سبک خواندن» با پیش‌نمایش واقعی پنج سبک تازه
 * (همان گام درس باز)، نُه سبک قبلی، «برای همهٔ درس‌ها» و «حالت خواندن».
 */
@Composable
fun ReadingStyleQuickSwitch(
    modifier: Modifier = Modifier,
    lessonId: String? = null,
    preview: com.example.ui.calm.pagestyles.StylePreviewSource? = null,
    /** v72: the m28 lesson header shows Moalem28's «Tт» (تنظیم متن) icon in the subject colour instead. */
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    tint: androidx.compose.ui.graphics.Color? = null,
) {
    val ctx = LocalContext.current
    val current = rememberReadingStyle(lessonId)
    var open by androidx.compose.runtime.remember { mutableStateOf(false) }
    Box(modifier) {
        IconButton(onClick = { open = true }, modifier = Modifier.testTag("reading_style_switch")) {
            Icon(icon ?: current.icon, contentDescription = if (icon != null) "تنظیم متن" else "سبک خواندن: ${current.label}", tint = tint ?: MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (open) {
            val perLesson = lessonId != null && ReadingStyleState.lessonOverride(ctx, lessonId) != null
            com.example.ui.calm.pagestyles.ReadingStyleChooserSheet(
                current = current,
                onPick = { s ->
                    if (lessonId != null && perLesson) ReadingStyleState.setLessonOverride(ctx, lessonId, s)
                    else ReadingStyleState.update(ctx, s)
                    open = false
                },
                onDismiss = { open = false },
                preview = preview,
                forAllLessons = if (lessonId != null) !perLesson else null,
                onForAllLessons = { all ->
                    if (lessonId != null) {
                        if (all) {
                            ReadingStyleState.setLessonOverride(ctx, lessonId, null)
                            ReadingStyleState.update(ctx, current)
                        } else {
                            ReadingStyleState.setLessonOverride(ctx, lessonId, current)
                        }
                    }
                }
            )
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun ReadingStyleSheet(current: ReadingStyle, onPick: (ReadingStyle) -> Unit, onDismiss: () -> Unit) {
    val c = MaterialTheme.colorScheme
    com.example.ui.keypad.BlockKeypadShortcuts() // «حالت هانوفر»: میان‌برهای سراسری تا پنجره / برگه باز است کار نمی‌کنند
    androidx.compose.material3.ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = c.surfaceContainerLow,
        scrimColor = androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.55f),
        modifier = Modifier.testTag("reading_style_sheet")
    ) {
        Column(Modifier.fillMaxWidth().verticalScroll(androidx.compose.foundation.rememberScrollState()).padding(bottom = 16.dp)) {
            Text(
                "سبک خواندن",
                style = MaterialTheme.typography.titleMedium.atLeast14(),
                fontWeight = FontWeight.Bold,
                color = c.onSurface,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )
            ReadingStyle.entries.forEach { s ->
                val selected = s == current
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clickable(role = Role.RadioButton) { onPick(s) }
                        .background(if (selected) c.primary.copy(alpha = 0.10f) else androidx.compose.ui.graphics.Color.Transparent)
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                        .testTag("reading_style_menu_${s.name.lowercase()}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(s.icon, null, tint = if (selected) c.primary else c.onSurfaceVariant, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(14.dp))
                    Text(
                        s.label,
                        style = MaterialTheme.typography.bodyLarge.atLeast14(),
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        color = if (selected) c.primary else c.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    if (selected) Icon(Icons.Filled.Check, contentDescription = "انتخاب‌شده", tint = c.primary, modifier = Modifier.size(22.dp))
                }
            }
        }
    }
}

/* ───────────── اجزای مشترک ───────────── */

/** نقطه‌های صفحه (تا ۱۵ نقطه) + شمارندهٔ «۳ از ۹». ترتیب نقطه‌ها راست‌به‌چپ مثل خود کارت‌ها. */
@Composable
fun PageDotsAndCounter(count: Int, current: Int, accent: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    Row(
        modifier.fillMaxWidth().padding(vertical = 6.dp).testTag("reading_page_indicator")
            .semantics { contentDescription = "${faDigits(current + 1)} از ${faDigits(count)}" },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (count in 2..15) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                repeat(count) { i ->
                    val on = i == current
                    Box(
                        Modifier
                            .size(if (on) 12.dp else 8.dp)
                            .background(if (on) accent else c.outline.copy(alpha = 0.55f), CircleShape)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
        } else if (count > 15) {
            // بیش از ۱۵ کارت: نوار ثابت (بی‌حرکت) از راست به چپ به‌جای نقطه‌ها
            Box(Modifier.width(140.dp).heightIn(min = 8.dp).background(c.outline.copy(alpha = 0.30f), RoundedCornerShape(4.dp))) {
                Box(
                    Modifier
                        .fillMaxWidth(((current + 1).toFloat() / count).coerceIn(0f, 1f))
                        .heightIn(min = 8.dp)
                        .background(accent, RoundedCornerShape(4.dp))
                )
            }
            Spacer(Modifier.width(12.dp))
        }
        Text(
            "${faDigits(current + 1)} از ${faDigits(count)}",
            style = MaterialTheme.typography.labelLarge.atLeast14(),
            fontWeight = FontWeight.Bold,
            color = accent
        )
    }
}

/** دکمه‌های بزرگ «قبلی / بعدی» (حالت صفحه‌به‌صفحه)، با شمارنده در وسط. */
@Composable
fun BigPrevNextBar(
    count: Int,
    current: Int,
    accent: androidx.compose.ui.graphics.Color,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    nextEnabled: Boolean = current < count - 1,
    prevEnabled: Boolean = current > 0
) {
    Row(
        modifier.fillMaxWidth().testTag("reading_paged_bar"),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BigNavButton("قبلی", Icons.AutoMirrored.Filled.KeyboardArrowRight, iconFirst = true, enabled = prevEnabled, accent = accent,
            modifier = Modifier.weight(1f).testTag("reading_prev"), onClick = onPrev)
        Text(
            "${faDigits(current + 1)} از ${faDigits(count)}",
            style = MaterialTheme.typography.titleSmall.atLeast14(),
            fontWeight = FontWeight.Bold,
            color = accent
        )
        BigNavButton("بعدی", Icons.AutoMirrored.Filled.KeyboardArrowLeft, iconFirst = false, enabled = nextEnabled, accent = accent,
            modifier = Modifier.weight(1f).testTag("reading_next"), onClick = onNext)
    }
}

@Composable
private fun BigNavButton(
    text: String,
    icon: ImageVector,
    iconFirst: Boolean,
    enabled: Boolean,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val c = MaterialTheme.colorScheme
    val fg = if (enabled) accent else c.onSurfaceVariant.copy(alpha = 0.6f)
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        color = if (enabled) accent.copy(alpha = 0.10f) else c.surfaceContainerLow,
        border = BorderStroke(2.dp, if (enabled) accent else c.outlineVariant),
        modifier = modifier.heightIn(min = 60.dp)
    ) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (iconFirst) Icon(icon, null, tint = fg, modifier = Modifier.size(28.dp))
            Text(text, style = MaterialTheme.typography.titleMedium.atLeast14(), fontWeight = FontWeight.Bold, color = fg)
            if (!iconFirst) Icon(icon, null, tint = fg, modifier = Modifier.size(28.dp))
        }
    }
}

/** سرِ هر ردیف در «فهرست جمع‌وجور» (لمس = باز/بسته). */
@Composable
fun CompactRowHeader(
    title: String,
    subtitle: String?,
    expanded: Boolean,
    accent: androidx.compose.ui.graphics.Color,
    leading: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val c = MaterialTheme.colorScheme
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(role = Role.Button, onClickLabel = if (expanded) "بستن" else "باز کردن") { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        leading()
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall.atLeast14(),
                fontWeight = FontWeight.Bold,
                color = if (expanded) accent else c.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium.atLeast14(),
                    color = c.onSurfaceVariant,
                    maxLines = if (expanded) 3 else 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Icon(
            if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
            contentDescription = null,
            tint = if (expanded) accent else c.onSurfaceVariant,
            modifier = Modifier.size(28.dp)
        )
    }
}

/** قاب هر ردیف «فهرست جمع‌وجور». */
@Composable
fun CompactRowFrame(expanded: Boolean, accent: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val c = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (expanded) c.surface else c.surfaceContainerLow,
        border = BorderStroke(if (expanded) 2.dp else 1.dp, if (expanded) accent else c.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) { Column { content() } }
}

/**
 * کارت‌های کشویی: HorizontalPager همگام با [index]. در چیدمان راست‌به‌چپ کارت بعدی از سمت چپ می‌آید.
 * جابه‌جایی با دکمه/کلید: یک حرکت کوتاه؛ با «کاهش حرکت» بی‌حرکت.
 */
@Composable
fun SyncedSwipePager(
    count: Int,
    index: Int,
    onIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    key: ((Int) -> Any)? = null,
    page: @Composable (Int) -> Unit
) {
    val reduceMotion = com.example.ui.calm.art.reduceMotion()
    val pagerState: PagerState = rememberPagerState(initialPage = index.coerceIn(0, (count - 1).coerceAtLeast(0))) { count }
    val onChange by rememberUpdatedState(onIndexChange)
    val currentIndex by rememberUpdatedState(index)
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { p -> if (p != currentIndex) onChange(p) }
    }
    LaunchedEffect(index, count) {
        val target = index.coerceIn(0, (count - 1).coerceAtLeast(0))
        if (pagerState.currentPage != target || pagerState.currentPageOffsetFraction != 0f) {
            if (reduceMotion) pagerState.scrollToPage(target)
            else pagerState.animateScrollToPage(target, animationSpec = androidx.compose.animation.core.tween(260))
        }
    }
    HorizontalPager(
        state = pagerState,
        modifier = modifier.testTag("reading_swipe_pager"),
        contentPadding = PaddingValues(horizontal = 0.dp),
        pageSpacing = 12.dp,
        key = key
    ) { p -> Box(Modifier.fillMaxSize()) { page(p) } }
}

/**
 * «کشویی عمودی»: هر بخش یک صفحهٔ کامل؛ کشیدن به بالا = بخش بعدی. همگام با [index]؛
 * جابه‌جایی با دکمه/کلید: یک حرکت کوتاه یک‌باره؛ با «کاهش حرکت» بی‌حرکت.
 */
@Composable
fun SyncedVerticalPager(
    count: Int,
    index: Int,
    onIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    key: ((Int) -> Any)? = null,
    page: @Composable (Int) -> Unit
) {
    val reduceMotion = com.example.ui.calm.art.reduceMotion()
    val pagerState: PagerState = rememberPagerState(initialPage = index.coerceIn(0, (count - 1).coerceAtLeast(0))) { count }
    val onChange by rememberUpdatedState(onIndexChange)
    val currentIndex by rememberUpdatedState(index)
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { p -> if (p != currentIndex) onChange(p) }
    }
    LaunchedEffect(index, count) {
        val target = index.coerceIn(0, (count - 1).coerceAtLeast(0))
        if (pagerState.currentPage != target || pagerState.currentPageOffsetFraction != 0f) {
            if (reduceMotion) pagerState.scrollToPage(target)
            else pagerState.animateScrollToPage(target, animationSpec = androidx.compose.animation.core.tween(260))
        }
    }
    VerticalPager(
        state = pagerState,
        modifier = modifier.testTag("reading_vertical_pager"),
        pageSpacing = 12.dp,
        key = key
    ) { p -> Box(Modifier.fillMaxSize()) { page(p) } }
}

/** کلیدهای هانوفر برای فلش‌کارت و آزمون در حالت‌های کشویی/صفحه‌ای/فهرست (حالت عمودی: مثل قبل، ثبت نمی‌شود). */
@Composable
fun RegisterCardKeys(
    enabled: Boolean,
    scroll: () -> ScrollableState?,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onConfirm: () -> Unit
) {
    if (!enabled) return
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    com.example.ui.keypad.RegisterReaderKeys { k ->
        when (k) {
            com.example.ui.keypad.ReaderKey.PREV -> { onPrev(); true }
            com.example.ui.keypad.ReaderKey.NEXT -> { onNext(); true }
            com.example.ui.keypad.ReaderKey.CONFIRM -> { onConfirm(); true }
            com.example.ui.keypad.ReaderKey.SCROLL_UP, com.example.ui.keypad.ReaderKey.SCROLL_DOWN -> {
                val sc = scroll()
                if (sc != null) {
                    val dy = if (k == com.example.ui.keypad.ReaderKey.SCROLL_UP) -260f else 260f
                    scope.launch { sc.animateScrollBy(dy) }
                }
                true
            }
        }
    }
}

/** برچسب کوچک «کارت ۱ از ۲۰» / «سؤال» در سبک‌های تازه، با حروف دست‌کم ۱۴sp. */
@Composable
fun ReadingPill(text: String, color: androidx.compose.ui.graphics.Color) {
    Surface(shape = RoundedCornerShape(999.dp), color = color.copy(alpha = 0.11f)) {
        Text(
            text,
            style = MaterialTheme.typography.labelLarge.atLeast14(),
            fontWeight = FontWeight.Bold,
            color = color,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
        )
    }
}
