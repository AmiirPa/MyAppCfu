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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.ui.calm.reading.ArabicAwareText as Text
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

    // «معلم ۲۸» lesson callout: tinted header band (gradient emblem + heading in the callout colour + small tag),
    // then a lightly tinted body with a solid start stripe. Level colours follow Moalem28's callout hues.
    val m28Base = level.m28Base()
    val m28Tones = com.example.ui.m28.tonesOf(m28Base)
    val calloutColor = m28Tones.text
    val cleanTitle = (title ?: level.levelNameFa)
        .replace("🎯", "")
        .replace("🔴", "")
        .replace("🟡", "")
        .replace("🟢", "")
        .replace("نکته‌سنجی و رمز", "نکته طلایی")
        .trim()

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        com.example.ui.components.m28ext.M28Callout(
            title = BidiFormatter.applyPreferredDigits(cleanTitle),
            icon = level.m28Icon(),
            base = m28Base,
            tag = "کلیدواژه حیاتی امتحان نهایی و کنکور",
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .testTag("golden_keypoint_card_${level.name.lowercase()}"),
            trailing = {
                // ابزارهای تعاملی: کلید کپی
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
                        .size(32.dp)
                        .testTag("golden_card_copy_btn")
                ) {
                    Icon(
                        imageVector = if (isCopied) Icons.Default.Check else Icons.Default.ContentCopy,
                        contentDescription = if (isCopied) "کپی شد" else "کپی نکته طلایی",
                        tint = if (isCopied) calloutColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // ۳. متن اصلی نکته طلایی متمایز با هایلایت و خط‌کشی
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(
                            width = 1.dp,
                            color = if (localHighlightActive) animatedBorderColor.copy(alpha = 0.40f) else calloutColor.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(12.dp)
                        ),
                    color = if (localHighlightActive) {
                        level.markerHighlightColor.copy(alpha = if (isDark) 0.18f else 0.40f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    shape = RoundedCornerShape(12.dp)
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

                // ۴. برچسب‌ها و تگ‌های تستی (در صورت وجود) — قرص‌های «معلم ۲۸»
                if (tags.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        tags.forEach { tag ->
                            Surface(
                                shape = CircleShape,
                                color = com.example.ui.m28.containerOf(calloutColor),
                                border = BorderStroke(1.dp, calloutColor.copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = "#$tag",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = com.example.ui.m28.onContainerOf(calloutColor),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                // ۵. توضیحات تشریحی و نکته‌سنجی تکمیلی
                if (!explanation.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, calloutColor.copy(alpha = 0.22f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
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

/** «معلم ۲۸» callout hue of a level (red trap / amber caution / green rule / gold star / blue concept). */
private fun GoldenPointLevel.m28Base(): Color = when (this) {
    GoldenPointLevel.TRAFFIC_RED -> com.example.ui.components.m28ext.M28Hues.Red
    GoldenPointLevel.TRAFFIC_YELLOW -> com.example.ui.components.m28ext.M28Hues.Amber
    GoldenPointLevel.TRAFFIC_GREEN -> com.example.ui.components.m28ext.M28Hues.Green
    GoldenPointLevel.GOLDEN_STAR -> com.example.ui.components.m28ext.M28Hues.Gold
    GoldenPointLevel.CONCEPT_LAMP -> com.example.ui.components.m28ext.M28Hues.Blue
}

/** «معلم ۲۸» icon of a level (rounded / duotone set). */
private fun GoldenPointLevel.m28Icon(): ImageVector = when (this) {
    GoldenPointLevel.TRAFFIC_RED -> androidx.compose.material.icons.Icons.Rounded.ReportProblem
    GoldenPointLevel.TRAFFIC_YELLOW -> androidx.compose.material.icons.Icons.Rounded.Bolt
    GoldenPointLevel.TRAFFIC_GREEN -> androidx.compose.material.icons.Icons.Rounded.CheckCircle
    GoldenPointLevel.GOLDEN_STAR -> androidx.compose.material.icons.Icons.Rounded.Star
    GoldenPointLevel.CONCEPT_LAMP -> com.example.ui.m28.AppIcons.TabTips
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
