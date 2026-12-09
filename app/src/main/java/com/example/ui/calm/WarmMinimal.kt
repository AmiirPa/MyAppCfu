package com.example.ui.calm

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.Grade
import com.example.ui.calm.ds.MinimalTokens

/*
 * «مینیمال گرم» (ui-warm): اجزای کوچک مشترک فقط برای مسیرهای *Minimal.
 * هیچ‌کدام در سبک کلاسیک صدا زده نمی‌شوند؛ هنرها همان کامپوزبل‌های موجود ui/calm/art هستند (چیزی حذف نشده).
 */

/** آیا هنرهای کوچک در سبک مینیمال نشان داده شوند؟ (همان کلید «نمایش تصاویر» کاربر؛ پیش‌فرض روشن). */
@Composable
fun warmArtOn(): Boolean = com.example.ui.theme.rememberUiPrefs().showIllustrationsStored

/** آیا زمینهٔ فعلی تیره است؟ */
@Composable
fun warmIsDark(): Boolean = MaterialTheme.colorScheme.background.red < 0.5f

/** رنگ ملایم یک درس/تأکید برای مسیر مینیمال: کمی کم‌اشباع در روشن، کمی روشن‌تر در تیره. */
@Composable
fun warmAccent(color: Color): Color =
    if (warmIsDark()) lerp(color, Color.White, 0.40f) else lerp(color, Color(0xFF4A544F), 0.18f)

/** زمینهٔ کم‌رنگ (تینت) یک رنگ برای کاشی‌ها، تراشه‌ها و ظرف‌ها. */
@Composable
fun warmTint(color: Color, strength: Float = 1f): Color =
    color.copy(alpha = (if (warmIsDark()) MinimalTokens.tintAlphaDark else MinimalTokens.tintAlpha) * strength)

/**
 * کاشی گرد نرم با زمینهٔ رنگی کم‌رنگ و یک تصویر کوچک داخلش (جای مدال شیشه‌ای/قاب گرادیانی کلاسیک).
 */
@Composable
fun WarmArtTile(
    size: Dp,
    accent: Color,
    modifier: Modifier = Modifier,
    corner: Dp = 16.dp,
    artScale: Float = 0.78f,
    art: @Composable (Modifier) -> Unit
) {
    Box(
        modifier
            .size(size)
            .clip(RoundedCornerShape(corner))
            .background(warmTint(accent)),
        contentAlignment = Alignment.Center
    ) {
        art(Modifier.size(size * artScale))
    }
}

/** جلد کوچک کتاب (بندانگشتی) با سایهٔ بسیار نرم، برای ردیف‌های درس در مینیمال. */
@Composable
fun WarmBookThumb(subjectId: String, grade: Grade, width: Dp, modifier: Modifier = Modifier, corner: Dp = 6.dp) {
    val shape = RoundedCornerShape(corner)
    com.example.ui.calm.art.BookCover(
        subjectId, grade,
        modifier
            .width(width)
            .aspectRatio(0.74f)
            .shadow(1.5.dp, shape, clip = false)
            .clip(shape)
    )
}

/** جلد نمایندهٔ یک درس (موضوع) برای فهرست‌ها در مینیمال. */
@Composable
fun WarmSubjectThumb(subjectId: String, width: Dp, modifier: Modifier = Modifier) {
    WarmBookThumb(subjectId, com.example.ui.calm.art.subjectCoverGrade(subjectId), width, modifier)
}
