package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.Highlight
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalAppThemeController
import com.example.ui.theme.LocalResponsiveDimens
import kotlinx.coroutines.delay
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Castle
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.NotificationImportant
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Park
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Report
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Stairs
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Swipe
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Traffic
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material.icons.outlined.WorkspacePremium

/**
 * رتبه‌بندی و دسته‌بندی نکات طلایی بر پایه چراغ راهنما، ستاره و چراغ اندیشه
 */
enum class GoldenPointLevel(
    val levelNameFa: String,
    val iconVector: ImageVector,
    val primaryColor: Color,
    val darkPrimaryColor: Color,
    val lightBgColor: Color,
    val darkBgColor: Color,
    val markerHighlightColor: Color,
    val trafficEmoji: String
) {
    /**
     * 🚦 چراغ قرمز: دام‌های فوق‌العاده مرگبار، خطاهای پرتکرار داوطلبان و فریب‌های طراح
     */
    TRAFFIC_RED(
        levelNameFa = "چراغ قرمز: دام و تله مرگبار طراح",
        iconVector = Icons.Default.WarningAmber,
        primaryColor = Color(0xFFDC2626),
        darkPrimaryColor = Color(0xFFF87171),
        lightBgColor = Color(0xFFFEF2F2),
        darkBgColor = Color(0xFF2A1215),
        markerHighlightColor = Color(0xFFFECACA),
        trafficEmoji = "🔴"
    ),

    /**
     * 🟡 چراغ زرد: نکات احتیاطی، موارد چندوجهی، قیود مشکوک و تکنیک‌های سرعتی رد گزینه
     */
    TRAFFIC_YELLOW(
        levelNameFa = "چراغ زرد: نکته احتیاطی و شگرد رد گزینه",
        iconVector = Icons.Default.Bolt,
        primaryColor = Color(0xFFD97706),
        darkPrimaryColor = Color(0xFFFBBF24),
        lightBgColor = Color(0xFFFFFBEB),
        darkBgColor = Color(0xFF2B1D0E),
        markerHighlightColor = Color(0xFFFEF08A),
        trafficEmoji = "🟡"
    ),

    /**
     * 🟢 چراغ سبز: قواعد قطعی و بدون استثناء، اصول بنیادین و مسیرهای تضمین‌شده تست
     */
    TRAFFIC_GREEN(
        levelNameFa = "چراغ سبز: قاعده قطعی و تست‌ساز",
        iconVector = Icons.Default.CheckCircle,
        primaryColor = Color(0xFF059669),
        darkPrimaryColor = Color(0xFF34D399),
        lightBgColor = Color(0xFFECFDF5),
        darkBgColor = Color(0xFF0D2820),
        markerHighlightColor = Color(0xFFA7F3D0),
        trafficEmoji = "🟢"
    ),

    /**
     * ⭐ ستاره طلایی: شاه‌کلیدهای رتبه‌ساز، رمزهای ابداعی و فرمول‌های طلایی کنکور
     */
    GOLDEN_STAR(
        levelNameFa = "ستاره طلایی: شاه‌کلید رتبه‌ساز کنکور",
        iconVector = Icons.Default.Star,
        primaryColor = Color(0xFFCA8A04),
        darkPrimaryColor = Color(0xFFFACC15),
        lightBgColor = Color(0xFFFFFBEB),
        darkBgColor = Color(0xFF2B210E),
        markerHighlightColor = Color(0xFFFDE68A),
        trafficEmoji = "⭐"
    ),

    /**
     * 💡 چراغ اندیشه: نکات تحلیلی، بینش عمیق مفهومی و ارتباط بین دروس
     */
    CONCEPT_LAMP(
        levelNameFa = "چراغ اندیشه: نکته مفهومی عمیق",
        iconVector = Icons.Default.Lightbulb,
        primaryColor = Color(0xFF2563EB),
        darkPrimaryColor = Color(0xFF60A5FA),
        lightBgColor = Color(0xFFEFF6FF),
        darkBgColor = Color(0xFF112240),
        markerHighlightColor = Color(0xFFBFDBFE),
        trafficEmoji = "💡"
    );

    companion object {
        /**
         * تشخیص خودکار سطح نکته از روی کلمات کلیدی متن
         */
        fun autoDetect(text: String): GoldenPointLevel {
            val lower = text.lowercase()
            return when {
                lower.contains("دام") || lower.contains("تله") || lower.contains("اشتباه") ||
                    lower.contains("خطر") || lower.contains("حواست باشه") || lower.contains("حواست باشد") ||
                    lower.contains("فریب") || lower.contains("غلط") -> TRAFFIC_RED

                lower.contains("رد گزینه") || lower.contains("احتیاط") || lower.contains("شک") ||
                    lower.contains("قید") || lower.contains("گاهی") || lower.contains("ممکن است") ||
                    lower.contains("میانبر") || lower.contains("ترفند") -> TRAFFIC_YELLOW

                lower.contains("قطعی") || lower.contains("همیشه") || lower.contains("تضمین") ||
                    lower.contains("بدون استثناء") || lower.contains("قاعده") || lower.contains("اصل") -> TRAFFIC_GREEN

                lower.contains("شاه‌کلید") || lower.contains("ستاره") || lower.contains("رمز") ||
                    lower.contains("فرمول طلایی") || lower.contains("طلایی") || lower.contains("رتبه") -> GOLDEN_STAR

                else -> CONCEPT_LAMP
            }
        }
    }
}

/**
 * کامپوننت اختصاصی «نمایش نکات طلایی و مهم درسنامه‌ها»:
 * - آیکون‌های رنگی (چراغ راهنما: قرمز، زرد، سبز، ستاره طلایی و لامپ اندیشه)
 * - حاشیه متمایز ضخیم (Accent Border Bar) برای جداسازی چشمگیر از متن عادی
 * - قابلیت هایلایت ماژیکی و خط‌کشی تعاملی مستقل با انیمیشن ماژیک فسفری
 * - قابلیت کپی مستقیم نکته در حافظه کلیپ‌بورد برای یادداشت‌برداری
 * - پشتیبانی از باز/بسته شدن توضیحات تکمیلی
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GoldenKeyPointCalloutCard(
    keyPointText: String,
    modifier: Modifier = Modifier,
    level: GoldenPointLevel = remember(keyPointText) { GoldenPointLevel.autoDetect(keyPointText) },
    title: String? = null,
    explanation: String? = null,
    tags: List<String> = emptyList(),
    initiallyExpanded: Boolean = true,
    enableLocalHighlighterToggle: Boolean = true,
    overrideHighlight: Boolean? = null,
    overrideUnderline: Boolean? = null
) {
    if (com.example.ui.theme.isMinimalUi()) GoldenKeyPointCalloutCardMinimal(keyPointText = keyPointText, modifier = modifier, level = level, title = title, explanation = explanation, tags = tags, initiallyExpanded = initiallyExpanded, enableLocalHighlighterToggle = enableLocalHighlighterToggle, overrideHighlight = overrideHighlight, overrideUnderline = overrideUnderline) else GoldenKeyPointCalloutCardClassic(keyPointText = keyPointText, modifier = modifier, level = level, title = title, explanation = explanation, tags = tags, initiallyExpanded = initiallyExpanded, enableLocalHighlighterToggle = enableLocalHighlighterToggle, overrideHighlight = overrideHighlight, overrideUnderline = overrideUnderline)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GoldenKeyPointCalloutCardClassic(
    keyPointText: String,
    modifier: Modifier = Modifier,
    level: GoldenPointLevel = remember(keyPointText) { GoldenPointLevel.autoDetect(keyPointText) },
    title: String? = null,
    explanation: String? = null,
    tags: List<String> = emptyList(),
    initiallyExpanded: Boolean = true,
    enableLocalHighlighterToggle: Boolean = true,
    overrideHighlight: Boolean? = null,
    overrideUnderline: Boolean? = null
) {
    val themeController = LocalAppThemeController.current
    val responsive = LocalResponsiveDimens.current
    val clipboardManager = LocalClipboardManager.current

    // وضعیت محلی هایلایت و زیرخط (اگر کاربر مستقیماً روی کارت کلیک کند تغییر می‌کند)
    var localHighlightActive by remember {
        mutableStateOf(overrideHighlight ?: themeController.isHighlighterEnabled)
    }
    var localUnderlineActive by remember {
        mutableStateOf(overrideUnderline ?: themeController.isUnderlineKeyPointsEnabled)
    }
    var isExpanded by remember { mutableStateOf(initiallyExpanded) }
    var isCopied by remember { mutableStateOf(false) }

    // هماهنگی با تنظیمات کلی برنامه در صورت تغییر در نوار ابزار بالا
    LaunchedEffect(themeController.isHighlighterEnabled) {
        if (overrideHighlight == null) {
            localHighlightActive = themeController.isHighlighterEnabled
        }
    }
    LaunchedEffect(themeController.isUnderlineKeyPointsEnabled) {
        if (overrideUnderline == null) {
            localUnderlineActive = themeController.isUnderlineKeyPointsEnabled
        }
    }

    // بازنشانی وضعیت کپی پس از ۲ ثانیه
    LaunchedEffect(isCopied) {
        if (isCopied) {
            delay(2000)
            isCopied = false
        }
    }

    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val accentColor = if (isDark) level.darkPrimaryColor else level.primaryColor
    val backgroundColor = if (isDark) level.darkBgColor else level.lightBgColor
    val borderColor = accentColor.copy(alpha = if (isDark) 0.55f else 0.40f)

    // انیمیشن رنگ حاشیه هنگام فعال بودن هایلایتر
    val animatedBorderColor by animateColorAsState(
        targetValue = if (localHighlightActive) accentColor else borderColor,
        label = "goldenBorderAnim"
    )

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .testTag("golden_keypoint_card_${level.name.lowercase()}"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = backgroundColor),
            border = BorderStroke(1.5.dp, animatedBorderColor),
            elevation = CardDefaults.cardElevation(defaultElevation = if (localHighlightActive) 2.dp else 1.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                // ۱. حاشیه متمایز ضخیم عمودی (Accent Callout Bar) برای جداسازی قطعی از متن
                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    accentColor,
                                    accentColor.copy(alpha = 0.5f)
                                )
                            )
                        )
                )

                // ۲. محتوای داخلی کارت
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // سطر بالایی: آیکون تمیز، عنوان شیک و کلید کپی
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(32.dp),
                            shape = CircleShape,
                            color = accentColor.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = level.iconVector,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        val cleanTitle = (title ?: level.levelNameFa)
                            .replace("🎯", "")
                            .replace("🔴", "")
                            .replace("🟡", "")
                            .replace("🟢", "")
                            .replace("نکته‌سنجی و رمز", "نکته طلایی")
                            .trim()

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = BidiFormatter.applyPreferredDigits(cleanTitle),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = accentColor
                            )
                            Text(
                                text = "کلیدواژه حیاتی امتحان نهایی و کنکور",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                                fontSize = 10.sp
                            )
                        }

                        // ابزارهای تعاملی: کلید کپی
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    val fullTextToCopy = buildString {
                                        appendLine("【${title ?: level.levelNameFa}】")
                                        appendLine(keyPointText)
                                        if (!explanation.isNullOrBlank()) {
                                            appendLine()
                                            appendLine("توضیح: $explanation")
                                        }
                                    }
                                    // فرمول‌ها به شکل خوانای یونیکد کپی می‌شوند (نه کد خام LaTeX)
                                    clipboardManager.setText(AnnotatedString(com.example.ui.math.MathEngine.searchableText(fullTextToCopy)))
                                    isCopied = true
                                },
                                modifier = Modifier
                                    .size(28.dp)
                                    .testTag("golden_card_copy_btn")
                            ) {
                                Icon(
                                    imageVector = if (isCopied) Icons.Default.Check else Icons.Default.ContentCopy,
                                    contentDescription = if (isCopied) "کپی شد" else "کپی نکته طلایی",
                                    tint = if (isCopied) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    // ۳. متن اصلی نکته طلایی متمایز با هایلایت و خط‌کشی
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .border(
                                width = 1.dp,
                                color = if (localHighlightActive) accentColor.copy(alpha = 0.35f) else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            ),
                        color = if (localHighlightActive) {
                            level.markerHighlightColor.copy(alpha = if (isDark) 0.18f else 0.40f)
                        } else {
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
                        },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            BiDiText(
                                text = keyPointText,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    lineHeight = 24.sp
                                ),
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                isUnderlineEnabled = localUnderlineActive,
                                isHighlighterEnabled = localHighlightActive
                            )
                        }
                    }

                    // ۴. برچسب‌ها و تگ‌های تستی (در صورت وجود)
                    if (tags.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            tags.forEach { tag ->
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = accentColor.copy(alpha = 0.12f),
                                    border = BorderStroke(0.5.dp, accentColor.copy(alpha = 0.3f))
                                ) {
                                    Text(
                                        text = "#$tag",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = accentColor,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    // ۵. توضیحات تشریحی و نکته‌سنجی تکمیلی
                    if (!explanation.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                            border = BorderStroke(0.5.dp, accentColor.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                                Column(
                                    modifier = Modifier.padding(9.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    BiDiText(
                                        text = explanation,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            lineHeight = 22.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        isUnderlineEnabled = localUnderlineActive,
                                        isHighlighterEnabled = localHighlightActive
                                    )
                                }
                            }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GoldenKeyPointCalloutCardMinimal(
    keyPointText: String,
    modifier: Modifier = Modifier,
    level: GoldenPointLevel = remember(keyPointText) { GoldenPointLevel.autoDetect(keyPointText) },
    title: String? = null,
    explanation: String? = null,
    tags: List<String> = emptyList(),
    initiallyExpanded: Boolean = true,
    enableLocalHighlighterToggle: Boolean = true,
    overrideHighlight: Boolean? = null,
    overrideUnderline: Boolean? = null
) {
    val themeController = LocalAppThemeController.current
    val responsive = LocalResponsiveDimens.current
    val clipboardManager = LocalClipboardManager.current

    // وضعیت محلی هایلایت و زیرخط (اگر کاربر مستقیماً روی کارت کلیک کند تغییر می‌کند)
    var localHighlightActive by remember {
        mutableStateOf(overrideHighlight ?: themeController.isHighlighterEnabled)
    }
    var localUnderlineActive by remember {
        mutableStateOf(overrideUnderline ?: themeController.isUnderlineKeyPointsEnabled)
    }
    var isExpanded by remember { mutableStateOf(initiallyExpanded) }
    var isCopied by remember { mutableStateOf(false) }

    // هماهنگی با تنظیمات کلی برنامه در صورت تغییر در نوار ابزار بالا
    LaunchedEffect(themeController.isHighlighterEnabled) {
        if (overrideHighlight == null) {
            localHighlightActive = themeController.isHighlighterEnabled
        }
    }
    LaunchedEffect(themeController.isUnderlineKeyPointsEnabled) {
        if (overrideUnderline == null) {
            localUnderlineActive = themeController.isUnderlineKeyPointsEnabled
        }
    }

    // بازنشانی وضعیت کپی پس از ۲ ثانیه
    LaunchedEffect(isCopied) {
        if (isCopied) {
            delay(2000)
            isCopied = false
        }
    }

    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val accentColor = if (isDark) level.darkPrimaryColor else level.primaryColor
    val backgroundColor = if (isDark) level.darkBgColor else level.lightBgColor
    val borderColor = accentColor.copy(alpha = if (isDark) 0.55f else 0.40f)

    // انیمیشن رنگ حاشیه هنگام فعال بودن هایلایتر
    val animatedBorderColor by animateColorAsState(
        targetValue = if (localHighlightActive) accentColor else borderColor,
        label = "goldenBorderAnim"
    )

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .testTag("golden_keypoint_card_${level.name.lowercase()}"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = backgroundColor),
            border = BorderStroke(1.dp, animatedBorderColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                // ۱. حاشیه متمایز ضخیم عمودی (Accent Callout Bar) برای جداسازی قطعی از متن
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .background(accentColor.copy(alpha = 0.75f))
                )

                // ۲. محتوای داخلی کارت
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // سطر بالایی: آیکون تمیز، عنوان شیک و کلید کپی
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(32.dp),
                            shape = CircleShape,
                            color = accentColor.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = level.iconVector,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        val cleanTitle = (title ?: level.levelNameFa)
                            .replace("🎯", "")
                            .replace("🔴", "")
                            .replace("🟡", "")
                            .replace("🟢", "")
                            .replace("نکته‌سنجی و رمز", "نکته طلایی")
                            .trim()
                            .let { g9NoEmoji(it) }

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = BidiFormatter.applyPreferredDigits(cleanTitle),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = accentColor
                            )
                            Text(
                                text = "کلیدواژه حیاتی امتحان نهایی و کنکور",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                                fontSize = 10.sp
                            )
                        }

                        // ابزارهای تعاملی: کلید کپی
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    val fullTextToCopy = buildString {
                                        appendLine("【${title ?: level.levelNameFa}】")
                                        appendLine(keyPointText)
                                        if (!explanation.isNullOrBlank()) {
                                            appendLine()
                                            appendLine("توضیح: $explanation")
                                        }
                                    }
                                    // فرمول‌ها به شکل خوانای یونیکد کپی می‌شوند (نه کد خام LaTeX)
                                    clipboardManager.setText(AnnotatedString(com.example.ui.math.MathEngine.searchableText(fullTextToCopy)))
                                    isCopied = true
                                },
                                modifier = Modifier
                                    .size(28.dp)
                                    .testTag("golden_card_copy_btn")
                            ) {
                                Icon(
                                    imageVector = if (isCopied) Icons.Default.Check else Icons.Default.ContentCopy,
                                    contentDescription = if (isCopied) "کپی شد" else "کپی نکته طلایی",
                                    tint = if (isCopied) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    // ۳. متن اصلی نکته طلایی متمایز با هایلایت و خط‌کشی
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .border(
                                width = 1.dp,
                                color = if (localHighlightActive) accentColor.copy(alpha = 0.35f) else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            ),
                        color = if (localHighlightActive) {
                            level.markerHighlightColor.copy(alpha = if (isDark) 0.18f else 0.40f)
                        } else {
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
                        },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            BiDiText(
                                text = keyPointText,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    lineHeight = 24.sp
                                ),
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                isUnderlineEnabled = localUnderlineActive,
                                isHighlighterEnabled = localHighlightActive
                            )
                        }
                    }

                    // ۴. برچسب‌ها و تگ‌های تستی (در صورت وجود)
                    if (tags.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            tags.forEach { tag ->
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = accentColor.copy(alpha = 0.12f),
                                    border = BorderStroke(0.5.dp, accentColor.copy(alpha = 0.3f))
                                ) {
                                    Text(
                                        text = "#$tag",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = accentColor,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    // ۵. توضیحات تشریحی و نکته‌سنجی تکمیلی
                    if (!explanation.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                            border = BorderStroke(0.5.dp, accentColor.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                                Column(
                                    modifier = Modifier.padding(9.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    BiDiText(
                                        text = explanation,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            lineHeight = 22.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        isUnderlineEnabled = localUnderlineActive,
                                        isHighlighterEnabled = localHighlightActive
                                    )
                                }
                            }
                    }
                }
            }
        }
    }
}

/**
 * کامپوننت گروهی نمایش چراغ‌های راهنمای درسنامه:
 * مجموعه‌ای فشرده از ۳ چراغ راهنما (قرمز، زرد، سبز) در یک قاب جذاب
 */
@Composable
fun TrafficLightsLessonSummaryCard(
    redTrapPoint: String,
    yellowCautionPoint: String,
    greenGuaranteedPoint: String,
    modifier: Modifier = Modifier,
    cardTitle: String = "🚦 چراغ راهنمای کنکور: تله‌ها، احتیاط‌ها و قواعد قطعی"
) {
    if (com.example.ui.theme.isMinimalUi()) TrafficLightsLessonSummaryCardMinimal(redTrapPoint = redTrapPoint, yellowCautionPoint = yellowCautionPoint, greenGuaranteedPoint = greenGuaranteedPoint, modifier = modifier, cardTitle = cardTitle) else TrafficLightsLessonSummaryCardClassic(redTrapPoint = redTrapPoint, yellowCautionPoint = yellowCautionPoint, greenGuaranteedPoint = greenGuaranteedPoint, modifier = modifier, cardTitle = cardTitle)
}

@Composable
private fun TrafficLightsLessonSummaryCardClassic(
    redTrapPoint: String,
    yellowCautionPoint: String,
    greenGuaranteedPoint: String,
    modifier: Modifier = Modifier,
    cardTitle: String = "🚦 چراغ راهنمای کنکور: تله‌ها، احتیاط‌ها و قواعد قطعی"
) {
    val responsive = LocalResponsiveDimens.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(responsive.cardCornerRadius),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(responsive.cardInnerPadding),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // سربرگ چراغ راهنما
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color(0xFF1E293B),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "🚦",
                            fontSize = 15.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = cardTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // ۱. چراغ قرمز: تله خطرناک
            GoldenKeyPointCalloutCard(
                keyPointText = redTrapPoint,
                level = GoldenPointLevel.TRAFFIC_RED,
                tags = listOf("تله_طراح", "چراغ_قرمز", "کنکور")
            )

            // ۲. چراغ زرد: احتیاط و رد گزینه
            GoldenKeyPointCalloutCard(
                keyPointText = yellowCautionPoint,
                level = GoldenPointLevel.TRAFFIC_YELLOW,
                tags = listOf("شگرد_رد_گزینه", "چراغ_زرد")
            )

            // ۳. چراغ سبز: قاعده قطعی
            GoldenKeyPointCalloutCard(
                keyPointText = greenGuaranteedPoint,
                level = GoldenPointLevel.TRAFFIC_GREEN,
                tags = listOf("قاعده_قطعی", "چراغ_سبز", "۱۰۰_درصد")
            )
        }
    }
}

@Composable
private fun TrafficLightsLessonSummaryCardMinimal(
    redTrapPoint: String,
    yellowCautionPoint: String,
    greenGuaranteedPoint: String,
    modifier: Modifier = Modifier,
    cardTitle: String = "🚦 چراغ راهنمای کنکور: تله‌ها، احتیاط‌ها و قواعد قطعی"
) {
    val responsive = LocalResponsiveDimens.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(responsive.cardInnerPadding),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // سربرگ چراغ راهنما
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color(0xFF1E293B),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Traffic,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = g9NoEmoji(cardTitle),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // ۱. چراغ قرمز: تله خطرناک
            GoldenKeyPointCalloutCard(
                keyPointText = redTrapPoint,
                level = GoldenPointLevel.TRAFFIC_RED,
                tags = listOf("تله_طراح", "چراغ_قرمز", "کنکور")
            )

            // ۲. چراغ زرد: احتیاط و رد گزینه
            GoldenKeyPointCalloutCard(
                keyPointText = yellowCautionPoint,
                level = GoldenPointLevel.TRAFFIC_YELLOW,
                tags = listOf("شگرد_رد_گزینه", "چراغ_زرد")
            )

            // ۳. چراغ سبز: قاعده قطعی
            GoldenKeyPointCalloutCard(
                keyPointText = greenGuaranteedPoint,
                level = GoldenPointLevel.TRAFFIC_GREEN,
                tags = listOf("قاعده_قطعی", "چراغ_سبز", "۱۰۰_درصد")
            )
        }
    }
}

/** Minimal: کنار برچسب پوسته، آیکون برداری به‌جای ایموجی. */
@Composable
private fun G9IconLabel(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    content: @Composable () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        content()
    }
}

private val g9EmojiRegex = Regex("[\\x{1F000}-\\x{1FAFF}\\x{2600}-\\x{27BF}\\x{2B00}-\\x{2BFF}\\x{2190}-\\x{21FF}\\x{2300}-\\x{23FF}\\x{FE0F}\\x{200D}]")

/** Minimal: حذف ایموجی از برچسب‌های پوسته (عنوان کارت و …) هنگام نمایش. */
private fun g9NoEmoji(s: String): String = s.replace(g9EmojiRegex, "").replace(Regex("^ +"), "").replace(Regex(" {2,}"), " ")

/** Minimal: مانند G9IconLabel؛ وقتی آیکونی نیست فقط خود برچسب. */
@Composable
private fun G9IconLabelOpt(
    icon: androidx.compose.ui.graphics.vector.ImageVector?,
    tint: Color,
    content: @Composable () -> Unit
) {
    if (icon != null) G9IconLabel(icon = icon, tint = tint, content = content) else content()
}

/** Minimal: آیکون برداری متناظر با ایموجی ابتدای برچسب پوسته (یا null). */
private fun g9LeadIcon(s: String): androidx.compose.ui.graphics.vector.ImageVector? {
    val t = s.trimStart()
    return when {
        t.startsWith("📕") -> Icons.Outlined.AutoStories
        t.startsWith("🎨") -> Icons.Outlined.Palette
        t.startsWith("🖨") -> Icons.Outlined.Print
        t.startsWith("📑") -> Icons.Outlined.Bookmarks
        t.startsWith("👈") -> Icons.Outlined.Swipe
        t.startsWith("📐") -> Icons.Outlined.Straighten
        t.startsWith("📚") -> Icons.Outlined.LibraryBooks
        t.startsWith("🎯") -> com.example.ui.calm.CalmSvgIcons.SectionCheckTarget
        t.startsWith("💡") -> com.example.ui.calm.CalmSvgIcons.SectionExampleBulb
        t.startsWith("⚡") -> Icons.Outlined.Bolt
        t.startsWith("🔑") -> Icons.Outlined.Key
        t.startsWith("🚀") -> Icons.Outlined.RocketLaunch
        t.startsWith("🏆") -> com.example.ui.calm.CalmSvgIcons.ExamTrophy
        t.startsWith("✏") -> Icons.Outlined.Edit
        t.startsWith("✅") -> Icons.Outlined.CheckCircle
        t.startsWith("⚠") -> Icons.Outlined.WarningAmber
        t.startsWith("🌟") -> Icons.Outlined.AutoAwesome
        t.startsWith("🔍") -> Icons.Outlined.Search
        t.startsWith("🔤") -> Icons.Outlined.Translate
        t.startsWith("📜") -> Icons.Outlined.HistoryEdu
        t.startsWith("🔗") -> Icons.Outlined.Link
        t.startsWith("↔") -> Icons.Outlined.SwapHoriz
        t.startsWith("📖") -> Icons.Outlined.AutoStories
        t.startsWith("👣") -> Icons.Outlined.Stairs
        t.startsWith("🏰") -> Icons.Outlined.Castle
        t.startsWith("🏛") -> Icons.Outlined.AccountBalance
        t.startsWith("👑") -> Icons.Outlined.WorkspacePremium
        t.startsWith("🔴") -> Icons.Outlined.Report
        t.startsWith("🌅") -> Icons.Outlined.WbTwilight
        t.startsWith("🏫") -> Icons.Outlined.School
        t.startsWith("🧠") -> Icons.Outlined.Psychology
        t.startsWith("🎓") -> Icons.Outlined.School
        t.startsWith("🌳") -> Icons.Outlined.Park
        t.startsWith("🚨") -> Icons.Outlined.NotificationImportant
        t.startsWith("📅") -> Icons.Outlined.CalendarToday
        t.startsWith("☕") -> Icons.Outlined.LocalCafe
        t.startsWith("⏰") -> Icons.Outlined.Alarm
        t.startsWith("☀") -> Icons.Outlined.WbSunny
        t.startsWith("🌆") -> Icons.Outlined.WbTwilight
        t.startsWith("🌙") -> Icons.Outlined.Bedtime
        t.startsWith("🌱") -> Icons.Outlined.Spa
        t.startsWith("🔥") -> com.example.ui.calm.CalmSvgIcons.StreakFlame
        t.startsWith("⏱") -> Icons.Outlined.Timer
        t.startsWith("📌") -> Icons.Outlined.PushPin
        t.startsWith("✓") -> Icons.Outlined.Check
        t.startsWith("✗") -> Icons.Outlined.Close
        t.startsWith("🟢") -> Icons.Outlined.CheckCircle
        t.startsWith("🚦") -> Icons.Outlined.Traffic
        t.startsWith("✨") -> Icons.Outlined.AutoAwesome
        t.startsWith("⬅") -> Icons.Outlined.ArrowBack
        else -> null
    }
}
