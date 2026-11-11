package com.example.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EmojiObjects
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Translate
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Natural, AMOLED-Calibrated Subject Design Tokens.
 * Uses soft, desaturated mineral tones and subtle dark graphite containers so subject folders
 * look refined, organic, and comfortable on Wide-Gamut OLED / AMOLED displays.
 */
@Immutable
data class SubjectDesignToken(
    val id: String,
    val icon: ImageVector,
    val accentColor: Color,
    val containerColor: Color,
    val onContainerColor: Color,
    val gradientBrush: Brush,
    val shortBadge: String
)

object SubjectDesignSystem {

    private fun buildToken(
        id: String,
        icon: ImageVector,
        isDark: Boolean,
        lightAccent: Color,
        lightContainer: Color,
        lightOnContainer: Color,
        darkAccent: Color,
        darkContainer: Color,
        darkOnContainer: Color,
        shortBadge: String
    ): SubjectDesignToken {
        val accent = if (isDark) darkAccent else lightAccent
        val container = if (isDark) darkContainer else lightContainer
        val onContainer = if (isDark) darkOnContainer else lightOnContainer
        val gradient = if (isDark) {
            Brush.linearGradient(
                listOf(
                    darkContainer,
                    Color(0xFF0B0E14)
                )
            )
        } else {
            Brush.linearGradient(
                listOf(
                    lightContainer.copy(alpha = 0.65f),
                    lightContainer
                )
            )
        }
        return SubjectDesignToken(
            id = id,
            icon = icon,
            accentColor = accent,
            containerColor = container,
            onContainerColor = onContainer,
            gradientBrush = gradient,
            shortBadge = shortBadge
        )
    }

    fun getToken(subjectId: String, isDark: Boolean = false): SubjectDesignToken {
        val cleanId = subjectId.lowercase().trim()
        return when {
            cleanId.contains("math") -> buildToken(
                id = "math",
                icon = Icons.Default.Calculate,
                isDark = isDark,
                lightAccent = Color(0xFF345680),
                lightContainer = Color(0xFFE3EAF3),
                lightOnContainer = Color(0xFF162840),
                darkAccent = Color(0xFF8AAED9),
                darkContainer = Color(0xFF141E2E),
                darkOnContainer = Color(0xFFD8E5F5),
                shortBadge = "ریاضی و آمار"
            )

            cleanId.contains("fonoon") || cleanId.contains("adabi") || cleanId.contains("arooz") -> buildToken(
                id = "fonoon",
                icon = Icons.Default.AutoStories,
                isDark = isDark,
                lightAccent = Color(0xFF85354B),
                lightContainer = Color(0xFFF3E2E7),
                lightOnContainer = Color(0xFF38101B),
                darkAccent = Color(0xFFD490A2),
                darkContainer = Color(0xFF24141A),
                darkOnContainer = Color(0xFFF2DCE2),
                shortBadge = "فنون و عروض"
            )

            cleanId.contains("arabic") -> buildToken(
                id = "arabic",
                icon = Icons.Default.Translate,
                isDark = isDark,
                lightAccent = Color(0xFF21635E),
                lightContainer = Color(0xFFDCECEB),
                lightOnContainer = Color(0xFF0A2926),
                darkAccent = Color(0xFF76B8B0),
                darkContainer = Color(0xFF112422),
                darkOnContainer = Color(0xFFD4ECE9),
                shortBadge = "عربی تخصصی و عمومی"
            )

            cleanId.contains("philosophy") || cleanId.contains("logic") -> buildToken(
                id = "philosophy",
                icon = Icons.Default.Psychology,
                isDark = isDark,
                lightAccent = Color(0xFF855826),
                lightContainer = Color(0xFFF3E8D8),
                lightOnContainer = Color(0xFF301D08),
                darkAccent = Color(0xFFD4AE7A),
                darkContainer = Color(0xFF241C12),
                darkOnContainer = Color(0xFFF2E4CE),
                shortBadge = "فلسفه و منطق"
            )

            cleanId.contains("psychology") -> buildToken(
                id = "psychology",
                icon = Icons.Default.EmojiObjects,
                isDark = isDark,
                lightAccent = Color(0xFF5D4687),
                lightContainer = Color(0xFFE8E2F3),
                lightOnContainer = Color(0xFF23163B),
                darkAccent = Color(0xFFB09CD6),
                darkContainer = Color(0xFF1D162B),
                darkOnContainer = Color(0xFFE6E0F5),
                shortBadge = "روان‌شناسی"
            )

            cleanId.contains("economics") -> buildToken(
                id = "economics",
                icon = Icons.Default.AccountBalance,
                isDark = isDark,
                lightAccent = Color(0xFF245D7A),
                lightContainer = Color(0xFFDCEAF2),
                lightOnContainer = Color(0xFF0B2533),
                darkAccent = Color(0xFF7CB2CF),
                darkContainer = Color(0xFF12202B),
                darkOnContainer = Color(0xFFD6E9F5),
                shortBadge = "اقتصاد"
            )

            cleanId.contains("farhangian") || cleanId.contains("study") -> buildToken(
                id = "farhangian",
                icon = Icons.Default.School,
                isDark = isDark,
                lightAccent = Color(0xFF24634D),
                lightContainer = Color(0xFFDCECE6),
                lightOnContainer = Color(0xFF0A291E),
                darkAccent = Color(0xFF76BA9E),
                darkContainer = Color(0xFF12241D),
                darkOnContainer = Color(0xFFD4EFE4),
                shortBadge = "منابع فرهنگیان"
            )

            cleanId.contains("dini") -> buildToken(
                id = "dini",
                icon = Icons.Default.Spa,
                isDark = isDark,
                lightAccent = Color(0xFF2C6644),
                lightContainer = Color(0xFFDDECE2),
                lightOnContainer = Color(0xFF0D2918),
                darkAccent = Color(0xFF7EB894),
                darkContainer = Color(0xFF132419),
                darkOnContainer = Color(0xFFD6EFE0),
                shortBadge = "دین و زندگی"
            )

            cleanId.contains("sociology") -> buildToken(
                id = "sociology",
                icon = Icons.Default.Groups,
                isDark = isDark,
                lightAccent = Color(0xFF266369),
                lightContainer = Color(0xFFDCECED),
                lightOnContainer = Color(0xFF0A2629),
                darkAccent = Color(0xFF78B5BA),
                darkContainer = Color(0xFF122224),
                darkOnContainer = Color(0xFFD6ECED),
                shortBadge = "جامعه‌شناسی"
            )

            cleanId.contains("history") -> buildToken(
                id = "history",
                icon = Icons.Default.HistoryEdu,
                isDark = isDark,
                lightAccent = Color(0xFF8C4A27),
                lightContainer = Color(0xFFF3E3DA),
                lightOnContainer = Color(0xFF33180A),
                darkAccent = Color(0xFFD69B7A),
                darkContainer = Color(0xFF261812),
                darkOnContainer = Color(0xFFF2DFD4),
                shortBadge = "تاریخ"
            )

            cleanId.contains("geography") -> buildToken(
                id = "geography",
                icon = Icons.Default.Public,
                isDark = isDark,
                lightAccent = Color(0xFF7A5429),
                lightContainer = Color(0xFFF2E6D8),
                lightOnContainer = Color(0xFF2E1C09),
                darkAccent = Color(0xFFD1A678),
                darkContainer = Color(0xFF241B12),
                darkOnContainer = Color(0xFFF0E2D2),
                shortBadge = "جغرافیا"
            )

            cleanId.contains("farsi") || cleanId.contains("negaresh") -> buildToken(
                id = "farsi",
                icon = Icons.Default.MenuBook,
                isDark = isDark,
                lightAccent = Color(0xFF7D3250),
                lightContainer = Color(0xFFF2E1E8),
                lightOnContainer = Color(0xFF330E1D),
                darkAccent = Color(0xFFD18FA8),
                darkContainer = Color(0xFF24141B),
                darkOnContainer = Color(0xFFF2DCE5),
                shortBadge = "فارسی و نگارش"
            )

            cleanId.contains("english") -> buildToken(
                id = "english",
                icon = Icons.Default.Language,
                isDark = isDark,
                lightAccent = Color(0xFF2E5485),
                lightContainer = Color(0xFFDDE6F2),
                lightOnContainer = Color(0xFF102238),
                darkAccent = Color(0xFF88ACD6),
                darkContainer = Color(0xFF141D2B),
                darkOnContainer = Color(0xFFD8E5F5),
                shortBadge = "زبان انگلیسی"
            )

            cleanId.contains("identity") || cleanId.contains("social") || cleanId.contains("health") || cleanId.contains("general") || cleanId.contains("media") -> buildToken(
                id = "general_humanities",
                icon = Icons.Default.Favorite,
                isDark = isDark,
                lightAccent = Color(0xFF385E78),
                lightContainer = Color(0xFFDFE9F0),
                lightOnContainer = Color(0xFF122533),
                darkAccent = Color(0xFF86B0CC),
                darkContainer = Color(0xFF141F29),
                darkOnContainer = Color(0xFFD8E8F2),
                shortBadge = "سلامت و دروس عمومی"
            )

            else -> buildToken(
                id = "default",
                icon = Icons.Default.MenuBook,
                isDark = isDark,
                lightAccent = Color(0xFF245E56),
                lightContainer = Color(0xFFDCECE9),
                lightOnContainer = Color(0xFF0A2924),
                darkAccent = Color(0xFF74B5AA),
                darkContainer = Color(0xFF122420),
                darkOnContainer = Color(0xFFD4ECE8),
                shortBadge = "درس کنکور"
            )
        }
    }
}
