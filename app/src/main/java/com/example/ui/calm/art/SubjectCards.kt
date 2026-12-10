package com.example.ui.calm.art

import ir.konkur.planner.ui.theme.pxHue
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
import com.example.ui.calm.reading.ArabicAwareText as Text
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
fun Modifier.darkGlow(color: Color, enabled: Boolean, radius: Dp = 24.dp, spread: Dp = 10.dp): Modifier =
    if (!enabled) this else this.drawBehind {
        val steps = 5
        val sp = spread.toPx()
        for (i in steps downTo 1) {
            val e = sp * i / steps
            drawRoundRect(
                color = color.copy(alpha = 0.055f * (steps - i + 1) / steps),
                topLeft = Offset(-e, -e),
                size = Size(size.width + e * 2, size.height + e * 2),
                cornerRadius = CornerRadius(radius.toPx() + e)
            )
        }
    }

/**
 * کارت مصوّر یک درس در فهرست «دروس».
 * متن روی سطح عادی (onSurface) است، نه روی رنگ؛ پس در هر پالت و حالت تیره خوانا می‌ماند.
 */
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
    val c = MaterialTheme.colorScheme
    val dark = c.background.red < 0.5f
    val showArt = illustrationsOn()
    // perf: کارت‌های فهرست هیچ حلقهٔ انیمیشنی ندارند (LazyColumn بلند، اسکرول روان).
    val tint = remember(accent, dark) { if (dark) lerp(accent, Color.White, 0.35f) else lerp(accent, pxHue(0xFF3A4140), 0.15f) }
    // مینیمال مدرن: کارت تخت با خط مویی خنثی؛ بدون موج رنگی، هاله و سایه. جلد کتاب تنها رنگِ محتواست.
    val minimal = com.example.ui.calm.ds.minimalModern()
    val shape = RoundedCornerShape(if (minimal) com.example.ui.calm.ds.Minimal.card else 26.dp)
    Surface(
        onClick = onClick,
        shape = shape,
        color = if (minimal) (if (dark) c.surfaceContainerHigh else c.surfaceContainer) else if (dark) c.surfaceContainer else c.surfaceContainerLowest,
        border = if (minimal) null else BorderStroke(0.8.dp, tint.copy(alpha = if (dark) 0.40f else 0.22f)),
        shadowElevation = 0.dp,
        modifier = if (minimal) modifier else modifier.darkGlow(tint, dark, radius = 26.dp, spread = 8.dp)
    ) {
        Box(Modifier.fillMaxWidth().heightIn(min = 104.dp)) {
            if (!minimal) {
            // موج رنگی درس در سمت شروع (راست در RTL) + دایره‌های عمق
            // perf: گرادیان‌ها یک بار برای هر اندازه/جهت ساخته می‌شوند (drawWithCache)؛ هر رسم بدون تخصیص.
            Box(
                Modifier.matchParentSize().drawWithCache {
                    val rtl = layoutDirection == LayoutDirection.Rtl
                    val sx = if (rtl) size.width else 0f
                    val ex = if (rtl) size.width * 0.35f else size.width * 0.65f
                    val band = Brush.horizontalGradient(listOf(tint.copy(alpha = if (dark) 0.26f else 0.16f), Color.Transparent), startX = sx, endX = ex)
                    val bc = Offset(if (rtl) size.width - size.height * 0.55f else size.height * 0.55f, size.height * 0.48f)
                    val br = size.height * 0.9f
                    val blob = Brush.radialGradient(listOf(tint.copy(alpha = if (dark) 0.34f else 0.20f), Color.Transparent), bc, br)
                    val ox = if (rtl) size.width * 0.06f else size.width * 0.94f
                    val d1 = tint.copy(alpha = 0.06f); val d2 = tint.copy(alpha = 0.05f)
                    onDrawBehind {
                        drawRect(band)
                        drawCircle(blob, br, bc)
                        drawCircle(d1, size.height * 0.5f, Offset(ox, size.height * 1.05f))
                        drawCircle(d2, size.height * 0.28f, Offset(ox, -size.height * 0.05f))
                    }
                }
            )
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // v8: جلد اختصاصی همان درس (نقش‌مایهٔ BookArt، ایستا و کش‌شده) به‌جای تصویر قدیمی
                Box(
                    Modifier.size(width = 64.dp, height = 82.dp).sharedArt(subjectArtKey(subjectId)),
                    contentAlignment = Alignment.Center
                ) {
                    if (showArt) {
                        SubjectCoverObject(subjectId, width = 58.dp, corner = 8.dp, modifier = Modifier.testTag("subject_cover_$subjectId"))
                    } else {
                        Box(
                            Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(if (minimal) c.surfaceContainerHighest else tint.copy(alpha = if (dark) 0.22f else 0.12f))
                                .border(1.dp, if (minimal) Color.Transparent else tint.copy(alpha = 0.35f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) { com.example.ui.calm.SubjectSvgBadge(subjectId = subjectId, size = 46.dp, iconSize = 23.dp) }
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (minimal) FontWeight.SemiBold else FontWeight.ExtraBold,
                        color = c.onSurface,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        caption,
                        style = MaterialTheme.typography.bodySmall,
                        color = c.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (badge != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            badge,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (minimal) FontWeight.Medium else FontWeight.Bold,
                            color = if (minimal) c.onSecondaryContainer else tint,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (minimal) c.secondaryContainer else tint.copy(alpha = if (dark) 0.18f else 0.10f))
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                MiniProgressRing(fraction, if (minimal) c.primary else tint, Modifier.size(44.dp))
            }
        }
    }
}

/** حلقهٔ کوچک پیشرفت با درصد. */
@Composable
fun MiniProgressRing(fraction: Float, color: Color, modifier: Modifier = Modifier) {
    val track = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    val f = fraction.coerceIn(0f, 1f)
    val minimal = com.example.ui.calm.ds.minimalModern()
    val colors = remember(color, minimal) { if (minimal) listOf(color, color) else listOf(color, Vivid.hueShift(color, 40f)) }
    Box(modifier, contentAlignment = Alignment.Center) {
        GradientProgressRing(fraction = f, colors = colors, track = track, stroke = 4.dp, modifier = Modifier.fillMaxSize())
        Text(
            "${com.example.ui.calm.faDigits((f * 100).toInt())}٪",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
