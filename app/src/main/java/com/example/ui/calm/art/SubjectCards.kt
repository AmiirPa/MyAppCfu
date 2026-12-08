package com.example.ui.calm.art

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalAppThemeController
import com.example.ui.theme.rememberUiPrefs

/*
 * ─────────────────────────────────────────────────────────────────────────────
 *  کارت‌های مصوّر درس + گذار «عنصر مشترک» (v7 «فوق‌گرافیکی» ۲)
 * ─────────────────────────────────────────────────────────────────────────────
 *  • IllustratedSubjectCard: کارت هر درس با موج رنگی همان درس، مدال تصویر متحرک و حلقهٔ پیشرفت
 *  • Modifier.sharedArt(key): مدال تصویر درس از کارت فهرست تا قاب قهرمانی صفحهٔ درس «پرواز» می‌کند
 *    (SharedTransitionLayout در CalmApp). با «کاهش حرکت» یا بیرون از لایهٔ گذار بی‌اثر است.
 *  • Modifier.darkGlow: هالهٔ رنگی دور کارت‌ها در حالت تیره/AMOLED (جای سایه که در تاریکی دیده نمی‌شود).
 */

@OptIn(ExperimentalSharedTransitionApi::class)
val LocalSharedTransitionScope: ProvidableCompositionLocal<SharedTransitionScope?> = staticCompositionLocalOf { null }
val LocalNavAnimatedScope: ProvidableCompositionLocal<AnimatedVisibilityScope?> = staticCompositionLocalOf { null }

/** کلید مشترک مدال تصویر هر درس. */
fun subjectArtKey(subjectId: String): String = "subject_art_$subjectId"

/** کلید مشترک تصویر یک درس مشخص (کارت «درس بعدی» امروز ← قاب درس در خواننده). */
fun lessonArtKey(lessonId: String): String = "lesson_art_$lessonId"

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.sharedArt(key: String): Modifier {
    val shared = LocalSharedTransitionScope.current ?: return this
    val anim = LocalNavAnimatedScope.current ?: return this
    if (com.example.ui.calm.art.reduceMotion()) return this
    val base = this
    return with(shared) {
        base.sharedElement(
            state = rememberSharedContentState(key = key),
            animatedVisibilityScope = anim
        )
    }
}

/** هالهٔ رنگی دور یک سطح گرد در حالت تیره (در حالت روشن کاری نمی‌کند). */
// minimal-ui: بدون هالهٔ رنگی (سطح‌ها تخت‌اند).
@Suppress("UNUSED_PARAMETER")
fun Modifier.darkGlow(color: Color, enabled: Boolean, radius: Dp = 24.dp, spread: Dp = 10.dp): Modifier = this

/**
 * کارت مصوّر یک درس در فهرست «دروس».
 * متن روی سطح عادی (onSurface) است، نه روی رنگ؛ پس در هر پالت و حالت تیره خوانا می‌ماند.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun IllustratedSubjectCard(
    subjectId: String,
    title: String,
    caption: String,
    fraction: Float,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: String? = null
) {
    // minimal-ui: ردیف تخت با خط مویی؛ بدون جلد، موج رنگی، هاله یا سایه.
    val c = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = c.surface,
        border = BorderStroke(1.dp, c.outlineVariant),
        shadowElevation = 0.dp,
        modifier = modifier
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = c.onSurface,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    caption,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                if (badge != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = c.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(10.dp))
                com.example.ui.calm.ThinProgress(fraction, height = 3.dp)
            }
            Spacer(Modifier.width(12.dp))
            Text(
                "${com.example.ui.calm.faDigits((fraction.coerceIn(0f, 1f) * 100).toInt())}٪",
                style = MaterialTheme.typography.labelMedium,
                color = c.onSurfaceVariant
            )
        }
    }
}

/** حلقهٔ کوچک پیشرفت با درصد. */
@Composable
fun MiniProgressRing(fraction: Float, color: Color, modifier: Modifier = Modifier) {
    val track = MaterialTheme.colorScheme.outlineVariant
    val f = fraction.coerceIn(0f, 1f)
    val colors = listOf(MaterialTheme.colorScheme.primary)
    Box(modifier, contentAlignment = Alignment.Center) {
        GradientProgressRing(fraction = f, colors = colors, track = track, stroke = 3.dp, modifier = Modifier.fillMaxSize())
        Text(
            "${com.example.ui.calm.faDigits((f * 100).toInt())}٪",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
