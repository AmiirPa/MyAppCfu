package com.aistudio.konkoorensani.fhkzqp.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * سیستم طراحی اختصاصی و هویت بصری منحصربه‌فرد برای هر ۱۴ درس و هر کتاب درسی کنکور انسانی.
 * هر درس دارای پالت رنگی جواهراتی، آیکن اختصاصی بدون تکرار، نقوش هندسی پس‌زمینه (Canvas Pattern)
 * و طرح جلد کتاب سه‌بعدی ویژه خود است.
 */
@Immutable
data class SubjectDesignToken(
    val id: String,
    val icon: ImageVector,
    val accentColor: Color,
    val secondaryAccentColor: Color,
    val containerColor: Color,
    val onContainerColor: Color,
    val gradientBrush: Brush,
    val shortBadge: String,
    val visualThemeTitle: String,
    val emblemSymbol: String
)

object SubjectDesignSystem {

    private fun buildToken(
        id: String,
        icon: ImageVector,
        isDark: Boolean,
        lightAccent: Color,
        lightSecondary: Color,
        lightContainer: Color,
        lightOnContainer: Color,
        darkAccent: Color,
        darkSecondary: Color,
        darkContainer: Color,
        darkOnContainer: Color,
        shortBadge: String,
        visualThemeTitle: String,
        emblemSymbol: String
    ): SubjectDesignToken {
        val accent = if (isDark) darkAccent else lightAccent
        val secondary = if (isDark) darkSecondary else lightSecondary
        val container = if (isDark) darkContainer else lightContainer
        val onContainer = if (isDark) darkOnContainer else lightOnContainer
        val gradient = if (isDark) {
            Brush.linearGradient(
                colors = listOf(
                    darkContainer,
                    darkAccent.copy(alpha = 0.22f),
                    Color(0xFF0A0E17)
                )
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    lightContainer,
                    lightSecondary.copy(alpha = 0.24f),
                    Color(0xFFFFFFFF)
                )
            )
        }
        return SubjectDesignToken(
            id = id,
            icon = icon,
            accentColor = accent,
            secondaryAccentColor = secondary,
            containerColor = container,
            onContainerColor = onContainer,
            gradientBrush = gradient,
            shortBadge = shortBadge,
            visualThemeTitle = visualThemeTitle,
            emblemSymbol = emblemSymbol
        )
    }

    fun getToken(subjectId: String, isDark: Boolean = false): SubjectDesignToken {
        val cleanId = subjectId.lowercase().trim()
        return when {
            cleanId.contains("math") -> buildToken(
                id = "math",
                icon = Icons.Default.Calculate,
                isDark = isDark,
                lightAccent = Color(0xFF1D4ED8),
                lightSecondary = Color(0xFF38BDF8),
                lightContainer = Color(0xFFE0ECFF),
                lightOnContainer = Color(0xFF0F296B),
                darkAccent = Color(0xFF60A5FA),
                darkSecondary = Color(0xFF38BDF8),
                darkContainer = Color(0xFF101F3C),
                darkOnContainer = Color(0xFFDBEAFE),
                shortBadge = "ریاضی و آمار",
                visualThemeTitle = "طرح هندسه تحلیلی و سهمی کبود",
                emblemSymbol = "∑"
            )

            cleanId.contains("fonoon") || cleanId.contains("adabi") || cleanId.contains("arooz") -> buildToken(
                id = "fonoon",
                icon = Icons.Default.AutoStories,
                isDark = isDark,
                lightAccent = Color(0xFFBE185D),
                lightSecondary = Color(0xFFF43F5E),
                lightContainer = Color(0xFFFCE7F3),
                lightOnContainer = Color(0xFF500724),
                darkAccent = Color(0xFFF472B6),
                darkSecondary = Color(0xFFFB7185),
                darkContainer = Color(0xFF2D1222),
                darkOnContainer = Color(0xFFFCE7F3),
                shortBadge = "علوم و فنون ادبی",
                visualThemeTitle = "طرح شمسه ارغوانی و نیِ عروضی",
                emblemSymbol = "U—"
            )

            cleanId.contains("arabic") || cleanId.contains("arab") -> buildToken(
                id = "arabic",
                icon = Icons.Default.Translate,
                isDark = isDark,
                lightAccent = Color(0xFF047857),
                lightSecondary = Color(0xFF10B981),
                lightContainer = Color(0xFFD1FAE5),
                lightOnContainer = Color(0xFF064E3B),
                darkAccent = Color(0xFF34D399),
                darkSecondary = Color(0xFF2DD4BF),
                darkContainer = Color(0xFF0D2922),
                darkOnContainer = Color(0xFFD1FAE5),
                shortBadge = "عربی، زبان قرآن",
                visualThemeTitle = "طرح گره‌چینی زمردین و ستاره هشت‌پر",
                emblemSymbol = "ض"
            )

            cleanId.contains("philosophy") || cleanId.contains("logic") || cleanId.contains("phil") -> buildToken(
                id = "philosophy",
                icon = Icons.Default.Balance,
                isDark = isDark,
                lightAccent = Color(0xFFB45309),
                lightSecondary = Color(0xFFF59E0B),
                lightContainer = Color(0xFFFEF3C7),
                lightOnContainer = Color(0xFF451A03),
                darkAccent = Color(0xFFFBBF24),
                darkSecondary = Color(0xFFF59E0B),
                darkContainer = Color(0xFF2B1D0E),
                darkOnContainer = Color(0xFFFEF3C7),
                shortBadge = "فلسفه و منطق",
                visualThemeTitle = "طرح مربع تقابل منطقی و میزان حکمت طلایی",
                emblemSymbol = "∴"
            )

            cleanId.contains("psychology") || cleanId.contains("psych") -> buildToken(
                id = "psychology",
                icon = Icons.Default.Psychology,
                isDark = isDark,
                lightAccent = Color(0xFF6D28D9),
                lightSecondary = Color(0xFFA855F7),
                lightContainer = Color(0xFFEDE9FE),
                lightOnContainer = Color(0xFF2E1065),
                darkAccent = Color(0xFFC084FC),
                darkSecondary = Color(0xFFA855F7),
                darkContainer = Color(0xFF21153B),
                darkOnContainer = Color(0xFFEDE9FE),
                shortBadge = "روان‌شناسی",
                visualThemeTitle = "طرح شبکه سیناپس عصبی و یاقوت بنفش",
                emblemSymbol = "Ψ"
            )

            cleanId.contains("economics") || cleanId.contains("econ") -> buildToken(
                id = "economics",
                icon = Icons.Default.AccountBalance,
                isDark = isDark,
                lightAccent = Color(0xFF0E7490),
                lightSecondary = Color(0xFF06B6D4),
                lightContainer = Color(0xFFCFFAFE),
                lightOnContainer = Color(0xFF083344),
                darkAccent = Color(0xFF22D3EE),
                darkSecondary = Color(0xFF38BDF8),
                darkContainer = Color(0xFF0E2530),
                darkOnContainer = Color(0xFFCFFAFE),
                shortBadge = "اقتصاد",
                visualThemeTitle = "طرح تعادل عرضه و تقاضا و فیروزه تجارت",
                emblemSymbol = "⚖"
            )

            cleanId.contains("farhangian") || cleanId.contains("study") -> buildToken(
                id = "farhangian",
                icon = Icons.Default.School,
                isDark = isDark,
                lightAccent = Color(0xFF0F766E),
                lightSecondary = Color(0xFF14B8A6),
                lightContainer = Color(0xFFCCFBF1),
                lightOnContainer = Color(0xFF042F2E),
                darkAccent = Color(0xFF2DD4BF),
                darkSecondary = Color(0xFF5EEAD4),
                darkContainer = Color(0xFF0F2926),
                darkOnContainer = Color(0xFFCCFBF1),
                shortBadge = "منابع فرهنگیان",
                visualThemeTitle = "طرح تاج زیتون معلمی و مشعل تعلیم و تربیت",
                emblemSymbol = "🎓"
            )

            cleanId.contains("dini") -> buildToken(
                id = "dini",
                icon = Icons.Default.Spa,
                isDark = isDark,
                lightAccent = Color(0xFF15803D),
                lightSecondary = Color(0xFF22C55E),
                lightContainer = Color(0xFFDCFCE7),
                lightOnContainer = Color(0xFF052E16),
                darkAccent = Color(0xFF4ADE80),
                darkSecondary = Color(0xFF86EFAC),
                darkContainer = Color(0xFF11281B),
                darkOnContainer = Color(0xFFDCFCE7),
                shortBadge = "دین و زندگی",
                visualThemeTitle = "طرح محراب تذهیب و گنبد فیروزه‌فام",
                emblemSymbol = "۞"
            )

            cleanId.contains("sociology") || cleanId.contains("soc") -> buildToken(
                id = "sociology",
                icon = Icons.Default.Groups,
                isDark = isDark,
                lightAccent = Color(0xFF0369A1),
                lightSecondary = Color(0xFF0EA5E9),
                lightContainer = Color(0xFFE0F2FE),
                lightOnContainer = Color(0xFF082F49),
                darkAccent = Color(0xFF38BDF8),
                darkSecondary = Color(0xFF7DD3FC),
                darkContainer = Color(0xFF0F2336),
                darkOnContainer = Color(0xFFE0F2FE),
                shortBadge = "جامعه‌شناسی",
                visualThemeTitle = "طرح حلقه‌های هم‌افزایی فرهنگ و کنش اجتماعی",
                emblemSymbol = "◎"
            )

            cleanId.contains("history") || cleanId.contains("hist") -> buildToken(
                id = "history",
                icon = Icons.Default.HistoryEdu,
                isDark = isDark,
                lightAccent = Color(0xFFC2410C),
                lightSecondary = Color(0xFFF97316),
                lightContainer = Color(0xFFFFEDD5),
                lightOnContainer = Color(0xFF431407),
                darkAccent = Color(0xFFFB923C),
                darkSecondary = Color(0xFFFDBA74),
                darkContainer = Color(0xFF2B1810),
                darkOnContainer = Color(0xFFFFEDD5),
                shortBadge = "تاریخ",
                visualThemeTitle = "طرح کتیبه باستانی و سرستون پارسه",
                emblemSymbol = "⏳"
            )

            cleanId.contains("geography") || cleanId.contains("geo") -> buildToken(
                id = "geography",
                icon = Icons.Default.Explore,
                isDark = isDark,
                lightAccent = Color(0xFF9A3412),
                lightSecondary = Color(0xFFD97706),
                lightContainer = Color(0xFFFEF3C7),
                lightOnContainer = Color(0xFF422006),
                darkAccent = Color(0xFFFBBF24),
                darkSecondary = Color(0xFFF59E0B),
                darkContainer = Color(0xFF281D11),
                darkOnContainer = Color(0xFFFEF3C7),
                shortBadge = "جغرافیا",
                visualThemeTitle = "طرح قطب‌نمای اطلس و مدارهای جغرافیایی",
                emblemSymbol = "🧭"
            )

            cleanId.contains("farsi") || cleanId.contains("negaresh") -> buildToken(
                id = "farsi",
                icon = Icons.Default.Draw,
                isDark = isDark,
                lightAccent = Color(0xFF9D174D),
                lightSecondary = Color(0xFFEC4899),
                lightContainer = Color(0xFFFCE7F3),
                lightOnContainer = Color(0xFF4C0519),
                darkAccent = Color(0xFFF472B6),
                darkSecondary = Color(0xFFF9A8D4),
                darkContainer = Color(0xFF2B1220),
                darkOnContainer = Color(0xFFFCE7F3),
                shortBadge = "فارسی و نگارش",
                visualThemeTitle = "طرح دوات و کلک خوشنویسی گلبهی",
                emblemSymbol = "ق"
            )

            cleanId.contains("english") || cleanId.contains("eng") -> buildToken(
                id = "english",
                icon = Icons.Default.Language,
                isDark = isDark,
                lightAccent = Color(0xFF4338CA),
                lightSecondary = Color(0xFF6366F1),
                lightContainer = Color(0xFFE0E7FF),
                lightOnContainer = Color(0xFF1E1B4B),
                darkAccent = Color(0xFF818CF8),
                darkSecondary = Color(0xFFA5B4FC),
                darkContainer = Color(0xFF191B38),
                darkOnContainer = Color(0xFFE0E7FF),
                shortBadge = "زبان انگلیسی",
                visualThemeTitle = "طرح اطلس ارتباط جهانی لاجوردی (Vision)",
                emblemSymbol = "Az"
            )

            cleanId.contains("identity") || cleanId.contains("social") || cleanId.contains("health") ||
                cleanId.contains("general") || cleanId.contains("media") || cleanId.contains("hoviyat") ||
                cleanId.contains("salamat") -> buildToken(
                id = "general_humanities",
                icon = Icons.Default.Favorite,
                isDark = isDark,
                lightAccent = Color(0xFFBE123C),
                lightSecondary = Color(0xFFF43F5E),
                lightContainer = Color(0xFFFFE4E6),
                lightOnContainer = Color(0xFF4C0519),
                darkAccent = Color(0xFFFB7185),
                darkSecondary = Color(0xFFFDA4AF),
                darkContainer = Color(0xFF2B131C),
                darkOnContainer = Color(0xFFFFE4E6),
                shortBadge = "سلامت، هویت و عمومی",
                visualThemeTitle = "طرح سپر سلامت، هویت و سبک زندگی",
                emblemSymbol = "✦"
            )

            else -> buildToken(
                id = "default",
                icon = Icons.Default.MenuBook,
                isDark = isDark,
                lightAccent = Color(0xFF0F766E),
                lightSecondary = Color(0xFF14B8A6),
                lightContainer = Color(0xFFCCFBF1),
                lightOnContainer = Color(0xFF042F2E),
                darkAccent = Color(0xFF2DD4BF),
                darkSecondary = Color(0xFF5EEAD4),
                darkContainer = Color(0xFF0F2926),
                darkOnContainer = Color(0xFFCCFBF1),
                shortBadge = "درس کنکور",
                visualThemeTitle = "طرح کلاسیک آکادمیک",
                emblemSymbol = "★"
            )
        }
    }

    /**
     * پالت رنگی اختصاصی برای هر پایه تحصیلی/کتاب تا هر کتاب (پیش‌نیاز، دهم، یازدهم، دوازدهم)
     * زیبایی و رنگ‌بندی جلد متمایز خودش را داشته باشد.
     */
    fun getBookGradePalette(
        subjectId: String,
        gradeLevel: Int,
        isDark: Boolean,
        bookTitleHint: String = ""
    ): Triple<Color, Color, String> {
        val token = getToken(subjectId, isDark)
        return when {
            bookTitleHint.contains("نکات ریز") || bookTitleHint.contains("💎") || gradeLevel == 5 -> Triple(
                if (isDark) Color(0xFFC084FC) else Color(0xFF7C3AED),
                if (isDark) Color(0xFF23153C) else Color(0xFFEDE9FE),
                "گنجینه نکات ریز و کنکوری"
            )
            gradeLevel == 1 -> Triple(
                if (isDark) Color(0xFFF59E0B) else Color(0xFFD97706),
                if (isDark) Color(0xFF2A1E0D) else Color(0xFFFEF3C7),
                "جلد طلایی پیش‌نیاز"
            )
            bookTitleHint.contains("نگارش") -> Triple(
                if (isDark) Color(0xFFFB7185) else Color(0xFFE11D48),
                if (isDark) Color(0xFF2B131C) else Color(0xFFFFE4E6),
                "کتاب نگارش و انشا"
            )
            bookTitleHint.contains("منطق") -> Triple(
                if (isDark) Color(0xFFA78BFA) else Color(0xFF6D28D9),
                if (isDark) Color(0xFF1F1638) else Color(0xFFEDE9FE),
                "کتاب منطق پایه دهم"
            )
            bookTitleHint.contains("هویت اجتماعی") -> Triple(
                if (isDark) Color(0xFF38BDF8) else Color(0xFF0284C7),
                if (isDark) Color(0xFF0F2438) else Color(0xFFE0F2FE),
                "کتاب هویت اجتماعی ۱۲"
            )
            bookTitleHint.contains("مدیریت خانواده") -> Triple(
                if (isDark) Color(0xFFF472B6) else Color(0xFFDB2777),
                if (isDark) Color(0xFF2B1220) else Color(0xFFFCE7F3),
                "کتاب مدیریت خانواده ۱۲"
            )
            bookTitleHint.contains("محیط زیست") -> Triple(
                if (isDark) Color(0xFF34D399) else Color(0xFF059669),
                if (isDark) Color(0xFF0F291E) else Color(0xFFD1FAE5),
                "کتاب انسان و محیط زیست ۱۱"
            )
            bookTitleHint.contains("سواد رسانه‌ای") -> Triple(
                if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5),
                if (isDark) Color(0xFF191B38) else Color(0xFFE0E7FF),
                "کتاب تفکر و سواد رسانه‌ای ۱۰"
            )
            bookTitleHint.contains("هوش و استعداد") -> Triple(
                if (isDark) Color(0xFF2DD4BF) else Color(0xFF0D9488),
                if (isDark) Color(0xFF0F2926) else Color(0xFFCCFBF1),
                "دفترچه هوش و استعداد معلمی"
            )
            else -> getBookGradePalette(token, gradeLevel, isDark)
        }
    }

    fun getBookGradePalette(
        subjectToken: SubjectDesignToken,
        gradeNum: Int,
        isDark: Boolean
    ): Triple<Color, Color, String> {
        return when (gradeNum) {
            1 -> Triple(
                if (isDark) Color(0xFFF59E0B) else Color(0xFFD97706),
                if (isDark) Color(0xFF2A1E0D) else Color(0xFFFEF3C7),
                "پیش‌نیاز پایه"
            )
            2 -> Triple(
                subjectToken.accentColor,
                subjectToken.containerColor,
                "پایه دهم"
            )
            3 -> Triple(
                subjectToken.secondaryAccentColor,
                if (isDark) subjectToken.containerColor.copy(alpha = 0.85f) else subjectToken.secondaryAccentColor.copy(alpha = 0.14f),
                "پایه یازدهم"
            )
            4 -> Triple(
                if (isDark) Color(0xFF38BDF8) else Color(0xFF0284C7),
                if (isDark) Color(0xFF0F2438) else Color(0xFFE0F2FE),
                "پایه دوازدهم"
            )
            else -> Triple(
                if (isDark) Color(0xFFC084FC) else Color(0xFF7C3AED),
                if (isDark) Color(0xFF23153C) else Color(0xFFEDE9FE),
                "نکات کنکوری"
            )
        }
    }

    fun paletteFor(subjectId: String, isDark: Boolean = false): SubjectPalettePair {
        val token = getToken(subjectId, isDark)
        return SubjectPalettePair(
            primary = token.accentColor,
            secondary = token.secondaryAccentColor
        )
    }
}

/**
 * نشان و آیکن اختصاصی چندلایه برای هر درس (Bespoke Subject Emblem Icon).
 * ترکیبی از قاب هندسی اختصاصی (شمسه، هشت‌ضلعی، سپر، دایره مداردار) + آیکن منحصربه‌فرد + پلاک نماد درس.
 */
@Composable
fun BespokeSubjectEmblemIcon(
    subjectId: String,
    modifier: Modifier = Modifier,
    isDark: Boolean = false
) {
    val token = SubjectDesignSystem.getToken(subjectId, isDark = isDark)
    Box(
        modifier = modifier.size(56.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (size.minDimension <= 2f) return@Canvas
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension / 2f

            // هاله ملایم بیرونی
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        token.accentColor.copy(alpha = 0.32f),
                        token.secondaryAccentColor.copy(alpha = 0.10f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )

            // قاب هندسی اختصاصی متناسب با موضوع هر درس
            when (token.id) {
                "fonoon", "arabic", "dini", "farsi" -> {
                    // شمسه ۸ پر ایرانی-اسلامی
                    for (angle in listOf(0f, 45f)) {
                        rotate(degrees = angle, pivot = center) {
                            val boxSize = radius * 1.32f
                            drawRoundRect(
                                color = token.accentColor.copy(alpha = 0.20f),
                                topLeft = Offset(center.x - boxSize / 2f, center.y - boxSize / 2f),
                                size = Size(boxSize, boxSize),
                                cornerRadius = CornerRadius(8f, 8f)
                            )
                            drawRoundRect(
                                color = token.accentColor.copy(alpha = 0.65f),
                                topLeft = Offset(center.x - boxSize / 2f, center.y - boxSize / 2f),
                                size = Size(boxSize, boxSize),
                                cornerRadius = CornerRadius(8f, 8f),
                                style = Stroke(width = 2.2f)
                            )
                        }
                    }
                }

                "math", "economics", "philosophy" -> {
                    // شش‌ضلعی / الماس هندسی دقیق
                    val hexPath = Path()
                    val r = radius * 0.88f
                    for (i in 0 until 6) {
                        val rad = (60.0 * i - 30.0) * PI / 180.0
                        val x = center.x + (r * cos(rad)).toFloat()
                        val y = center.y + (r * sin(rad)).toFloat()
                        if (i == 0) hexPath.moveTo(x, y) else hexPath.lineTo(x, y)
                    }
                    hexPath.close()
                    drawPath(
                        path = hexPath,
                        brush = Brush.linearGradient(
                            listOf(
                                token.accentColor.copy(alpha = 0.24f),
                                token.secondaryAccentColor.copy(alpha = 0.12f)
                            )
                        )
                    )
                    drawPath(
                        path = hexPath,
                        color = token.accentColor.copy(alpha = 0.75f),
                        style = Stroke(width = 2.4f)
                    )
                }

                else -> {
                    // حلقه دوگانه قطب‌نما / مدار علمی
                    drawCircle(
                        brush = Brush.linearGradient(
                            listOf(
                                token.accentColor.copy(alpha = 0.25f),
                                token.secondaryAccentColor.copy(alpha = 0.12f)
                            )
                        ),
                        radius = radius * 0.84f,
                        center = center
                    )
                    drawCircle(
                        color = token.accentColor.copy(alpha = 0.75f),
                        radius = radius * 0.84f,
                        center = center,
                        style = Stroke(width = 2.4f)
                    )
                    drawCircle(
                        color = token.secondaryAccentColor.copy(alpha = 0.45f),
                        radius = radius * 0.68f,
                        center = center,
                        style = Stroke(width = 1.2f)
                    )
                }
            }
        }

        // آیکن مرکزی اختصاصی درس
        Icon(
            imageVector = token.icon,
            contentDescription = token.shortBadge,
            tint = token.accentColor,
            modifier = Modifier.size(25.dp)
        )

        // پلاک نماد اختصاصی در گوشه پایین-چپ
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .clip(RoundedCornerShape(6.dp))
                .background(token.accentColor)
                .border(1.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                .padding(horizontal = 4.dp, vertical = 1.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = token.emblemSymbol,
                color = Color.White,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

/**
 * نقوش هنری پس‌زمینه اختصاصی برای هر درس (Subject Bespoke Canvas Pattern).
 * روی کارت هر درس در صفحه اصلی و هدر درس‌ها ترسیم می‌شود تا هر درس هویت بصری منحصربه‌فرد داشته باشد.
 */
@Composable
fun SubjectBespokeCanvasPattern(
    subjectId: String,
    accentColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier
) {
    val cleanId = subjectId.lowercase().trim()
    Canvas(modifier = modifier) {
        when {
            cleanId.contains("math") -> drawMathParabolaPattern(accentColor, secondaryColor)
            cleanId.contains("fonoon") || cleanId.contains("arooz") -> drawFonoonShamsehPattern(accentColor, secondaryColor)
            cleanId.contains("arabic") || cleanId.contains("arab") -> drawArabicGeometricStarPattern(accentColor, secondaryColor)
            cleanId.contains("philosophy") || cleanId.contains("logic") -> drawPhilosophyLogicalSquarePattern(accentColor, secondaryColor)
            cleanId.contains("psychology") -> drawPsychologySynapsePattern(accentColor, secondaryColor)
            cleanId.contains("sociology") -> drawSociologyNetworkPattern(accentColor, secondaryColor)
            cleanId.contains("economics") -> drawEconomicsEquilibriumPattern(accentColor, secondaryColor)
            cleanId.contains("history") -> drawHistoryColumnTimelinePattern(accentColor, secondaryColor)
            cleanId.contains("geography") -> drawGeographyCompassMeridianPattern(accentColor, secondaryColor)
            cleanId.contains("dini") -> drawDiniMihrabArchPattern(accentColor, secondaryColor)
            cleanId.contains("farsi") || cleanId.contains("negaresh") -> drawFarsiCalligraphyWavePattern(accentColor, secondaryColor)
            cleanId.contains("english") -> drawEnglishGlobalGridPattern(accentColor, secondaryColor)
            cleanId.contains("farhangian") || cleanId.contains("study") -> drawFarhangianSunburstLaurelPattern(accentColor, secondaryColor)
            else -> drawGeneralShieldPulsePattern(accentColor, secondaryColor)
        }
    }
}

private fun DrawScope.drawMathParabolaPattern(accent: Color, secondary: Color) {
    val w = size.width
    val h = size.height
    val step = h / 4f
    for (i in 1..3) {
        drawLine(
            color = accent.copy(alpha = 0.08f),
            start = Offset(0f, i * step),
            end = Offset(w * 0.45f, i * step),
            strokeWidth = 1.2f
        )
    }
    // منحنی سهمی y = a(x-h)^2 + k در سمت چپ کارت
    val parabola = Path().apply {
        moveTo(w * 0.04f, h * 0.85f)
        quadraticBezierTo(w * 0.18f, h * 0.05f, w * 0.34f, h * 0.85f)
    }
    drawPath(parabola, color = accent.copy(alpha = 0.22f), style = Stroke(width = 3f, cap = StrokeCap.Round))
    drawCircle(color = secondary.copy(alpha = 0.30f), radius = 5f, center = Offset(w * 0.19f, h * 0.45f))
}

private fun DrawScope.drawFonoonShamsehPattern(accent: Color, secondary: Color) {
    val center = Offset(size.width * 0.15f, size.height * 0.5f)
    val baseR = size.height * 0.42f
    for (deg in 0 until 360 step 30) {
        rotate(degrees = deg.toFloat(), pivot = center) {
            drawRoundRect(
                color = accent.copy(alpha = 0.12f),
                topLeft = Offset(center.x - baseR * 0.6f, center.y - baseR * 0.6f),
                size = Size(baseR * 1.2f, baseR * 1.2f),
                cornerRadius = CornerRadius(10f, 10f),
                style = Stroke(width = 1.6f)
            )
        }
    }
    drawCircle(color = secondary.copy(alpha = 0.18f), radius = baseR * 0.35f, center = center)
}

private fun DrawScope.drawArabicGeometricStarPattern(accent: Color, secondary: Color) {
    val center = Offset(size.width * 0.16f, size.height * 0.5f)
    val r = size.height * 0.40f
    for (deg in listOf(0f, 45f)) {
        rotate(deg, center) {
            drawRect(
                color = accent.copy(alpha = 0.16f),
                topLeft = Offset(center.x - r, center.y - r),
                size = Size(r * 2f, r * 2f),
                style = Stroke(width = 2.2f)
            )
        }
    }
    drawCircle(color = secondary.copy(alpha = 0.18f), radius = r * 0.5f, center = center, style = Stroke(width = 2f))
}

private fun DrawScope.drawPhilosophyLogicalSquarePattern(accent: Color, secondary: Color) {
    val cx = size.width * 0.16f
    val cy = size.height * 0.5f
    val half = size.height * 0.32f
    val tl = Offset(cx - half, cy - half)
    val tr = Offset(cx + half, cy - half)
    val bl = Offset(cx - half, cy + half)
    val br = Offset(cx + half, cy + half)
    // مربع تقابل ارسطویی به همراه قطرهای تناقض
    drawRect(
        color = accent.copy(alpha = 0.20f),
        topLeft = tl,
        size = Size(half * 2f, half * 2f),
        style = Stroke(width = 2.2f)
    )
    drawLine(color = secondary.copy(alpha = 0.22f), start = tl, end = br, strokeWidth = 1.8f)
    drawLine(color = secondary.copy(alpha = 0.22f), start = tr, end = bl, strokeWidth = 1.8f)
    listOf(tl, tr, bl, br).forEach { pt ->
        drawCircle(color = accent.copy(alpha = 0.35f), radius = 4.5f, center = pt)
    }
}

private fun DrawScope.drawPsychologySynapsePattern(accent: Color, secondary: Color) {
    val nodes = listOf(
        Offset(size.width * 0.08f, size.height * 0.28f),
        Offset(size.width * 0.18f, size.height * 0.68f),
        Offset(size.width * 0.26f, size.height * 0.32f),
        Offset(size.width * 0.34f, size.height * 0.72f)
    )
    for (i in 0 until nodes.size - 1) {
        drawLine(
            color = accent.copy(alpha = 0.20f),
            start = nodes[i],
            end = nodes[i + 1],
            strokeWidth = 2.2f
        )
    }
    nodes.forEach { pt ->
        drawCircle(color = secondary.copy(alpha = 0.25f), radius = 9f, center = pt)
        drawCircle(color = accent.copy(alpha = 0.45f), radius = 4f, center = pt)
    }
}

private fun DrawScope.drawSociologyNetworkPattern(accent: Color, secondary: Color) {
    val c1 = Offset(size.width * 0.13f, size.height * 0.48f)
    val c2 = Offset(size.width * 0.21f, size.height * 0.48f)
    val c3 = Offset(size.width * 0.17f, size.height * 0.64f)
    val r = size.height * 0.26f
    drawCircle(color = accent.copy(alpha = 0.18f), radius = r, center = c1, style = Stroke(width = 2.2f))
    drawCircle(color = secondary.copy(alpha = 0.18f), radius = r, center = c2, style = Stroke(width = 2.2f))
    drawCircle(color = accent.copy(alpha = 0.15f), radius = r, center = c3, style = Stroke(width = 2.2f))
}

private fun DrawScope.drawEconomicsEquilibriumPattern(accent: Color, secondary: Color) {
    val w = size.width
    val h = size.height
    // منحنی تقاضا (نزولی) و عرضه (صعودی)
    drawLine(
        color = accent.copy(alpha = 0.24f),
        start = Offset(w * 0.06f, h * 0.78f),
        end = Offset(w * 0.30f, h * 0.22f),
        strokeWidth = 2.8f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = secondary.copy(alpha = 0.24f),
        start = Offset(w * 0.06f, h * 0.22f),
        end = Offset(w * 0.30f, h * 0.78f),
        strokeWidth = 2.8f,
        cap = StrokeCap.Round
    )
    // نقطه تعادل بازار
    drawCircle(color = accent.copy(alpha = 0.45f), radius = 6f, center = Offset(w * 0.18f, h * 0.50f))
}

private fun DrawScope.drawHistoryColumnTimelinePattern(accent: Color, secondary: Color) {
    val w = size.width
    val h = size.height
    drawLine(
        color = accent.copy(alpha = 0.22f),
        start = Offset(w * 0.05f, h * 0.5f),
        end = Offset(w * 0.34f, h * 0.5f),
        strokeWidth = 2.2f
    )
    for (i in 1..4) {
        val x = w * (0.06f * i)
        drawCircle(color = secondary.copy(alpha = 0.32f), radius = 5f, center = Offset(x, h * 0.5f))
        drawLine(
            color = accent.copy(alpha = 0.16f),
            start = Offset(x, h * 0.25f),
            end = Offset(x, h * 0.75f),
            strokeWidth = 2f
        )
    }
}

private fun DrawScope.drawGeographyCompassMeridianPattern(accent: Color, secondary: Color) {
    val center = Offset(size.width * 0.16f, size.height * 0.5f)
    val r = size.height * 0.38f
    drawCircle(color = accent.copy(alpha = 0.18f), radius = r, center = center, style = Stroke(width = 2f))
    drawOval(
        color = secondary.copy(alpha = 0.16f),
        topLeft = Offset(center.x - r * 0.55f, center.y - r),
        size = Size(r * 1.1f, r * 2f),
        style = Stroke(width = 1.6f)
    )
    drawLine(color = accent.copy(alpha = 0.22f), start = Offset(center.x - r, center.y), end = Offset(center.x + r, center.y), strokeWidth = 1.6f)
    drawLine(color = accent.copy(alpha = 0.22f), start = Offset(center.x, center.y - r), end = Offset(center.x, center.y + r), strokeWidth = 1.6f)
}

private fun DrawScope.drawDiniMihrabArchPattern(accent: Color, secondary: Color) {
    val cx = size.width * 0.16f
    val h = size.height
    val archW = h * 0.55f
    val path = Path().apply {
        moveTo(cx - archW / 2f, h * 0.88f)
        lineTo(cx - archW / 2f, h * 0.42f)
        quadraticBezierTo(cx, h * 0.10f, cx + archW / 2f, h * 0.42f)
        lineTo(cx + archW / 2f, h * 0.88f)
    }
    drawPath(path, color = accent.copy(alpha = 0.22f), style = Stroke(width = 2.5f))
    drawCircle(color = secondary.copy(alpha = 0.25f), radius = 6f, center = Offset(cx, h * 0.36f))
}

private fun DrawScope.drawFarsiCalligraphyWavePattern(accent: Color, secondary: Color) {
    val w = size.width
    val h = size.height
    val wave = Path().apply {
        moveTo(w * 0.03f, h * 0.65f)
        cubicTo(w * 0.12f, h * 0.15f, w * 0.22f, h * 0.85f, w * 0.34f, h * 0.30f)
    }
    drawPath(wave, color = accent.copy(alpha = 0.22f), style = Stroke(width = 3.2f, cap = StrokeCap.Round))
    drawCircle(color = secondary.copy(alpha = 0.28f), radius = 4.5f, center = Offset(w * 0.18f, h * 0.32f))
}

private fun DrawScope.drawEnglishGlobalGridPattern(accent: Color, secondary: Color) {
    val center = Offset(size.width * 0.16f, size.height * 0.5f)
    val r = size.height * 0.36f
    for (i in 1..3) {
        drawCircle(
            color = if (i % 2 == 0) secondary.copy(alpha = 0.16f) else accent.copy(alpha = 0.16f),
            radius = r * (i / 3f),
            center = center,
            style = Stroke(width = 1.8f)
        )
    }
}

private fun DrawScope.drawFarhangianSunburstLaurelPattern(accent: Color, secondary: Color) {
    val center = Offset(size.width * 0.16f, size.height * 0.5f)
    val r = size.height * 0.40f
    for (deg in 0 until 360 step 24) {
        val rad = deg * PI / 180.0
        val start = Offset(center.x + (r * 0.45f * cos(rad)).toFloat(), center.y + (r * 0.45f * sin(rad)).toFloat())
        val end = Offset(center.x + (r * cos(rad)).toFloat(), center.y + (r * sin(rad)).toFloat())
        drawLine(color = accent.copy(alpha = 0.18f), start = start, end = end, strokeWidth = 2f, cap = StrokeCap.Round)
    }
    drawCircle(color = secondary.copy(alpha = 0.22f), radius = r * 0.42f, center = center, style = Stroke(width = 2f))
}

private fun DrawScope.drawGeneralShieldPulsePattern(accent: Color, secondary: Color) {
    val w = size.width
    val h = size.height
    val pulse = Path().apply {
        moveTo(w * 0.04f, h * 0.55f)
        lineTo(w * 0.12f, h * 0.55f)
        lineTo(w * 0.16f, h * 0.24f)
        lineTo(w * 0.20f, h * 0.78f)
        lineTo(w * 0.24f, h * 0.42f)
        lineTo(w * 0.32f, h * 0.55f)
    }
    drawPath(pulse, color = accent.copy(alpha = 0.24f), style = Stroke(width = 2.6f, cap = StrokeCap.Round))
    drawCircle(color = secondary.copy(alpha = 0.25f), radius = 5f, center = Offset(w * 0.16f, h * 0.24f))
}

/**
 * جلد سه‌بعدی مینیاتوری اختصاصی برای هر کتاب درسی (Bespoke Textbook Cover Badge).
 * دارای شیرازه کتاب، لبه‌های ورق، پالت رنگی مخصوص پایه تحصیلی (دهم، یازدهم، دوازدهم، پیش‌نیاز)
 * و نشان اختصاصی درس تا هر کتاب زیبایی و هویت مستقل خودش را داشته باشد.
 */
@Composable
fun BespokeTextbookCoverBadge(
    subjectId: String,
    gradeLevel: Int,
    badgeText: String,
    modifier: Modifier = Modifier,
    isDark: Boolean = false,
    bookTitleHint: String = ""
) {
    val token = SubjectDesignSystem.getToken(subjectId, isDark = isDark)
    val (palettePrimary, _, _) = SubjectDesignSystem.getBookGradePalette(
        subjectId = subjectId,
        gradeLevel = gradeLevel,
        isDark = isDark,
        bookTitleHint = bookTitleHint
    )
    val coverPrimary = palettePrimary
    val coverSecondary = when (gradeLevel) {
        1, 0 -> Color(0xFFB45309)
        5 -> Color(0xFF4C1D95)
        2, 10 -> token.secondaryAccentColor
        3, 11 -> token.accentColor
        4, 12 -> token.accentColor
        else -> token.secondaryAccentColor
    }

    Box(
        modifier = modifier
            .size(width = 48.dp, height = 62.dp)
            .shadow(elevation = 4.dp, shape = RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 10.dp, bottomEnd = 10.dp))
            .clip(RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 10.dp, bottomEnd = 10.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        coverPrimary,
                        coverSecondary.copy(alpha = 0.90f),
                        Color(0xFF0F172A)
                    )
                )
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.35f),
                shape = RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 10.dp, bottomEnd = 10.dp)
            )
    ) {
        // ترسیم شیرازه کتاب و کادر طلاکوب روی جلد
        Canvas(modifier = Modifier.fillMaxSize()) {
            // شیرازه سمت راست (در چیدمان کتاب فارسی)
            drawRect(
                color = Color.Black.copy(alpha = 0.28f),
                topLeft = Offset(size.width * 0.84f, 0f),
                size = Size(size.width * 0.16f, size.height)
            )
            drawLine(
                color = Color.White.copy(alpha = 0.45f),
                start = Offset(size.width * 0.84f, 0f),
                end = Offset(size.width * 0.84f, size.height),
                strokeWidth = 1.5f
            )
            // لبه‌های ورق در پایین کتاب
            drawRect(
                color = Color(0xFFF8FAFC).copy(alpha = 0.85f),
                topLeft = Offset(3f, size.height - 5f),
                size = Size(size.width * 0.80f, 3.5f)
            )
            // دایره تذهیب مرکزی جلد کتاب
            drawCircle(
                color = Color.White.copy(alpha = 0.16f),
                radius = size.minDimension * 0.32f,
                center = Offset(size.width * 0.42f, size.height * 0.44f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.40f),
                radius = size.minDimension * 0.32f,
                center = Offset(size.width * 0.42f, size.height * 0.44f),
                style = Stroke(width = 1.2f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(end = 6.dp, start = 3.dp, top = 5.dp, bottom = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.20f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = token.icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = badgeText,
                color = Color.White,
                fontSize = 8.5.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                lineHeight = 10.sp
            )
            Text(
                text = token.emblemSymbol,
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Immutable
data class SubjectPalettePair(
    val primary: Color,
    val secondary: Color
)

fun SubjectDesignSystem.paletteFor(subjectId: String, isDark: Boolean = false): SubjectPalettePair {
    val token = getToken(subjectId, isDark)
    return SubjectPalettePair(
        primary = token.accentColor,
        secondary = token.secondaryAccentColor
    )
}

@Composable
fun BespokeSubjectEmblemIcon(
    subjectId: String,
    primaryColor: Color,
    secondaryColor: Color,
    iconSize: androidx.compose.ui.unit.Dp = 42.dp,
    modifier: Modifier = Modifier
) {
    BespokeSubjectEmblemIcon(
        subjectId = subjectId,
        modifier = modifier.size(iconSize)
    )
}

@Composable
fun SubjectBespokeCanvasPattern(
    subjectId: String,
    primaryColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier,
    unusedFlag: Boolean = true
) {
    SubjectBespokeCanvasPattern(
        subjectId = subjectId,
        accentColor = primaryColor,
        secondaryColor = secondaryColor,
        modifier = modifier
    )
}

@Composable
fun BespokeTextbookCoverBadge(
    subjectId: String,
    gradeLabel: String,
    primaryColor: Color,
    secondaryColor: Color,
    width: androidx.compose.ui.unit.Dp = 44.dp,
    height: androidx.compose.ui.unit.Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val gradeNum = when {
        gradeLabel.contains("دهم") -> 10
        gradeLabel.contains("یازدهم") -> 11
        gradeLabel.contains("دوازدهم") -> 12
        else -> 13
    }
    BespokeTextbookCoverBadge(
        subjectId = subjectId,
        gradeLevel = gradeNum,
        badgeText = gradeLabel,
        modifier = modifier.size(width = width, height = height)
    )
}

/**
 * 1. گرافیک برداری SVG اختصاصی برای بخش برنامه‌ریز هوشمند و تقویم (Bespoke AI Neural & Calendar SVG)
 */
@Composable
fun BespokeAiNeuralPlannerSvg(
    modifier: Modifier = Modifier,
    primaryColor: Color = Color(0xFF38BDF8),
    secondaryColor: Color = Color(0xFF10B981),
    goldColor: Color = Color(0xFFFBBF24)
) {
    Canvas(modifier = modifier.size(64.dp)) {
        if (size.minDimension <= 2f) return@Canvas
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension / 2f

        // هاله کیهانی پس‌زمینه
        drawCircle(
            brush = Brush.radialGradient(
                listOf(primaryColor.copy(alpha = 0.35f), secondaryColor.copy(alpha = 0.12f), Color.Transparent)
            ),
            radius = r
        )

        // مدارهای عصبی و تقویمی
        drawCircle(
            color = primaryColor.copy(alpha = 0.65f),
            radius = r * 0.82f,
            style = Stroke(width = 2.2f)
        )
        drawArc(
            color = goldColor,
            startAngle = -60f,
            sweepAngle = 210f,
            useCenter = false,
            topLeft = Offset(cx - r * 0.82f, cy - r * 0.82f),
            size = Size(r * 1.64f, r * 1.64f),
            style = Stroke(width = 3.5f, cap = StrokeCap.Round)
        )

        // کتاب باز سه‌بعدی در پایین
        val bookPath = Path().apply {
            moveTo(cx, cy + r * 0.45f)
            quadraticBezierTo(cx - r * 0.35f, cy + r * 0.32f, cx - r * 0.55f, cy + r * 0.42f)
            lineTo(cx - r * 0.55f, cy + r * 0.08f)
            quadraticBezierTo(cx - r * 0.30f, cy - r * 0.02f, cx, cy + r * 0.12f)
            quadraticBezierTo(cx + r * 0.30f, cy - r * 0.02f, cx + r * 0.55f, cy + r * 0.08f)
            lineTo(cx + r * 0.55f, cy + r * 0.42f)
            quadraticBezierTo(cx + r * 0.35f, cy + r * 0.32f, cx, cy + r * 0.45f)
            close()
        }
        drawPath(
            path = bookPath,
            brush = Brush.linearGradient(listOf(primaryColor.copy(alpha = 0.85f), secondaryColor.copy(alpha = 0.85f)))
        )
        drawPath(
            path = bookPath,
            color = Color.White.copy(alpha = 0.85f),
            style = Stroke(width = 1.6f)
        )

        // گره‌های شبکه عصبی هوش مصنوعی در بالای کتاب
        val nodes = listOf(
            Offset(cx, cy - r * 0.46f),
            Offset(cx - r * 0.36f, cy - r * 0.22f),
            Offset(cx + r * 0.36f, cy - r * 0.22f),
            Offset(cx, cy - r * 0.14f)
        )
        drawLine(color = goldColor.copy(alpha = 0.8f), start = nodes[0], end = nodes[1], strokeWidth = 2f)
        drawLine(color = goldColor.copy(alpha = 0.8f), start = nodes[0], end = nodes[2], strokeWidth = 2f)
        drawLine(color = primaryColor, start = nodes[1], end = nodes[3], strokeWidth = 2f)
        drawLine(color = primaryColor, start = nodes[2], end = nodes[3], strokeWidth = 2f)
        nodes.forEachIndexed { idx, pt ->
            drawCircle(
                color = if (idx == 0) goldColor else Color.White,
                radius = if (idx == 0) 5f else 3.8f,
                center = pt
            )
        }
    }
}

/**
 * 2. گرافیک برداری SVG اختصاصی برای بخش آزمون‌ها و لایتنر (Bespoke Exam Trophy & Stopwatch SVG)
 */
@Composable
fun BespokeExamTrophySvg(
    modifier: Modifier = Modifier,
    goldColor: Color = Color(0xFFFBBF24),
    accentColor: Color = Color(0xFF38BDF8)
) {
    Canvas(modifier = modifier.size(60.dp)) {
        if (size.minDimension <= 2f) return@Canvas
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension / 2f

        drawCircle(
            brush = Brush.radialGradient(
                listOf(goldColor.copy(alpha = 0.32f), accentColor.copy(alpha = 0.10f), Color.Transparent)
            ),
            radius = r
        )
        drawCircle(
            color = goldColor.copy(alpha = 0.55f),
            radius = r * 0.84f,
            style = Stroke(width = 2f)
        )

        // جام قهرمانی کنکور
        val cupPath = Path().apply {
            moveTo(cx - r * 0.36f, cy - r * 0.38f)
            lineTo(cx + r * 0.36f, cy - r * 0.38f)
            quadraticBezierTo(cx + r * 0.34f, cy + r * 0.12f, cx, cy + r * 0.18f)
            quadraticBezierTo(cx - r * 0.34f, cy + r * 0.12f, cx - r * 0.36f, cy - r * 0.38f)
            close()
        }
        drawPath(
            path = cupPath,
            brush = Brush.verticalGradient(listOf(Color(0xFFFDE047), goldColor, Color(0xFFD97706)))
        )
        drawPath(
            path = cupPath,
            color = Color.White.copy(alpha = 0.8f),
            style = Stroke(width = 1.6f)
        )
        // پایه جام
        drawLine(
            color = goldColor,
            start = Offset(cx, cy + r * 0.18f),
            end = Offset(cx, cy + r * 0.42f),
            strokeWidth = 4f
        )
        drawRoundRect(
            color = goldColor,
            topLeft = Offset(cx - r * 0.28f, cy + r * 0.40f),
            size = Size(r * 0.56f, r * 0.14f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        // ستاره درخشان وسط جام
        drawCircle(color = Color.White, radius = 4.2f, center = Offset(cx, cy - r * 0.14f))
    }
}

/**
 * 3. گرافیک برداری SVG اختصاصی برای بخش بیشتر و قفسه کتاب‌ها (Bespoke Bookshelf & Compass SVG)
 */
@Composable
fun BespokeMoreBookshelfSvg(
    modifier: Modifier = Modifier,
    primaryColor: Color = Color(0xFF38BDF8),
    emeraldColor: Color = Color(0xFF34D399),
    amberColor: Color = Color(0xFFFBBF24)
) {
    Canvas(modifier = modifier.size(60.dp)) {
        if (size.minDimension <= 2f) return@Canvas
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension / 2f

        drawCircle(
            brush = Brush.radialGradient(
                listOf(primaryColor.copy(alpha = 0.32f), emeraldColor.copy(alpha = 0.12f), Color.Transparent)
            ),
            radius = r
        )

        // شمسه ۸ پر خلفی
        for (deg in listOf(0f, 45f)) {
            rotate(deg, Offset(cx, cy)) {
                drawRoundRect(
                    color = primaryColor.copy(alpha = 0.45f),
                    topLeft = Offset(cx - r * 0.62f, cy - r * 0.62f),
                    size = Size(r * 1.24f, r * 1.24f),
                    cornerRadius = CornerRadius(8f, 8f),
                    style = Stroke(width = 1.8f)
                )
            }
        }

        // سه جلد کتاب ایستاده گرافیکی در قفسه
        val bookW = r * 0.26f
        val bookH = r * 0.72f
        val baseY = cy - bookH / 2f
        drawRoundRect(
            color = primaryColor,
            topLeft = Offset(cx - r * 0.44f, baseY + 4f),
            size = Size(bookW, bookH - 4f),
            cornerRadius = CornerRadius(3f, 3f)
        )
        drawRoundRect(
            color = emeraldColor,
            topLeft = Offset(cx - bookW / 2f, baseY),
            size = Size(bookW, bookH),
            cornerRadius = CornerRadius(3f, 3f)
        )
        drawRoundRect(
            color = amberColor,
            topLeft = Offset(cx + r * 0.18f, baseY + 6f),
            size = Size(bookW, bookH - 6f),
            cornerRadius = CornerRadius(3f, 3f)
        )
        // طبقه زیرین قفسه کتاب
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(cx - r * 0.54f, baseY + bookH + 2f),
            size = Size(r * 1.08f, 4f),
            cornerRadius = CornerRadius(2f, 2f)
        )
    }
}

/**
 * 4. گرافیک برداری SVG اختصاصی برای استودیو تنظیمات و تایپوگرافی (Bespoke Settings Studio SVG)
 */
@Composable
fun BespokeSettingsStudioSvg(
    modifier: Modifier = Modifier,
    primaryColor: Color = Color(0xFF38BDF8),
    secondaryColor: Color = Color(0xFFF472B6),
    goldColor: Color = Color(0xFFFBBF24)
) {
    Canvas(modifier = modifier.size(60.dp)) {
        if (size.minDimension <= 2f) return@Canvas
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension / 2f

        drawCircle(
            brush = Brush.radialGradient(
                listOf(primaryColor.copy(alpha = 0.32f), secondaryColor.copy(alpha = 0.14f), Color.Transparent)
            ),
            radius = r
        )
        drawCircle(
            color = primaryColor.copy(alpha = 0.55f),
            radius = r * 0.84f,
            style = Stroke(width = 2f)
        )

        // سه حلقه رنگی منشور RGB/CMYK
        drawCircle(color = primaryColor.copy(alpha = 0.75f), radius = r * 0.32f, center = Offset(cx - r * 0.18f, cy - r * 0.12f))
        drawCircle(color = secondaryColor.copy(alpha = 0.75f), radius = r * 0.32f, center = Offset(cx + r * 0.18f, cy - r * 0.12f))
        drawCircle(color = goldColor.copy(alpha = 0.75f), radius = r * 0.32f, center = Offset(cx, cy + r * 0.18f))

        // سرقلم خوشنویسی در مرکز
        val nibPath = Path().apply {
            moveTo(cx, cy - r * 0.42f)
            lineTo(cx + r * 0.20f, cy + r * 0.05f)
            lineTo(cx, cy + r * 0.38f)
            lineTo(cx - r * 0.20f, cy + r * 0.05f)
            close()
        }
        drawPath(nibPath, color = Color.White.copy(alpha = 0.92f))
        drawCircle(color = Color(0xFF0F172A), radius = 3f, center = Offset(cx, cy - r * 0.04f))
    }
}

