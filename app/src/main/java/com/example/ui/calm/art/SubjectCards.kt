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
import androidx.compose.ui.draw.shadow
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
fun Modifier.darkGlow(color: Color, enabled: Boolean, radius: Dp = 24.dp, spread: Dp = 10.dp): Modifier = if (com.example.ui.theme.UiStyleState.minimal) this.darkGlowMinimal(color = color, enabled = enabled, radius = radius, spread = spread) else this.darkGlowClassic(color = color, enabled = enabled, radius = radius, spread = spread)

private fun Modifier.darkGlowClassic(color: Color, enabled: Boolean, radius: Dp = 24.dp, spread: Dp = 10.dp): Modifier =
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

@Suppress("UNUSED_PARAMETER")
private fun Modifier.darkGlowMinimal(color: Color, enabled: Boolean, radius: Dp = 24.dp, spread: Dp = 10.dp): Modifier = this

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
    if (com.example.ui.theme.isMinimalUi()) IllustratedSubjectCardMinimal(subjectId = subjectId, title = title, caption = caption, fraction = fraction, accent = accent, onClick = onClick, modifier = modifier, badge = badge) else IllustratedSubjectCardClassic(subjectId = subjectId, title = title, caption = caption, fraction = fraction, accent = accent, onClick = onClick, modifier = modifier, badge = badge)
}

@Composable
private fun IllustratedSubjectCardClassic(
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
    val showArt = rememberUiPrefs().showIllustrations
    // perf: کارت‌های فهرست هیچ حلقهٔ انیمیشنی ندارند (LazyColumn بلند، اسکرول روان).
    val tint = remember(accent, dark) { if (dark) lerp(accent, Color.White, 0.35f) else lerp(accent, Color(0xFF3A4140), 0.15f) }
    val shape = RoundedCornerShape(26.dp)
    Surface(
        onClick = onClick,
        shape = shape,
        color = if (dark) c.surfaceContainer else c.surfaceContainerLowest,
        border = BorderStroke(0.8.dp, tint.copy(alpha = if (dark) 0.40f else 0.22f)),
        shadowElevation = if (dark) 0.dp else 4.dp,
        modifier = modifier.darkGlow(tint, dark, radius = 26.dp, spread = 8.dp)
    ) {
        Box(Modifier.fillMaxWidth().heightIn(min = 104.dp)) {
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
                                .background(tint.copy(alpha = if (dark) 0.22f else 0.12f))
                                .border(1.dp, tint.copy(alpha = 0.35f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) { com.example.ui.calm.SubjectSvgBadge(subjectId = subjectId, size = 46.dp, iconSize = 23.dp) }
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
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
                            fontWeight = FontWeight.Bold,
                            color = tint,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(tint.copy(alpha = if (dark) 0.18f else 0.10f))
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                MiniProgressRing(fraction, tint, Modifier.size(44.dp))
            }
        }
    }
}

@Composable
private fun IllustratedSubjectCardMinimal(
    subjectId: String,
    title: String,
    caption: String,
    fraction: Float,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: String? = null
) {
    // مینیمال گرم: کارت سفید با خط مویی گرم و سایهٔ بسیار نرم؛ جلد کوچک کتاب داخل کاشی رنگی ملایم،
    // نوار و درصد پیشرفت به رنگ نرم همان درس (بدون موج رنگی، هاله یا سایهٔ بزرگ).
    val c = MaterialTheme.colorScheme
    val dark = c.background.red < 0.5f
    val tint = com.example.ui.calm.warmAccent(accent)
    val showArt = com.example.ui.calm.warmArtOn()
    val shape = MaterialTheme.shapes.large
    Surface(
        onClick = onClick,
        shape = shape,
        color = c.surface,
        border = BorderStroke(1.dp, c.outlineVariant),
        shadowElevation = 0.dp,
        modifier = modifier.then(
            if (!dark) Modifier.shadow(1.dp, shape, clip = false, ambientColor = tint.copy(alpha = 0.25f), spotColor = tint.copy(alpha = 0.25f)) else Modifier
        )
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(width = 56.dp, height = 64.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(com.example.ui.calm.warmTint(tint)),
                contentAlignment = Alignment.Center
            ) {
                if (showArt) {
                    com.example.ui.calm.WarmSubjectThumb(subjectId, width = 36.dp, modifier = Modifier.testTag("subject_cover_$subjectId"))
                } else {
                    androidx.compose.material3.Icon(
                        imageVector = com.example.ui.calm.CalmSvgIcons.forSubject(subjectId),
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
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
                    Spacer(Modifier.height(6.dp))
                    Text(
                        badge,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = tint,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(com.example.ui.calm.warmTint(tint, 0.8f))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                com.example.ui.calm.ThinProgress(fraction, height = 5.dp, barColor = tint)
            }
            Spacer(Modifier.width(12.dp))
            Text(
                "${com.example.ui.calm.faDigits((fraction.coerceIn(0f, 1f) * 100).toInt())}٪",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = tint
            )
        }
    }
}

/** حلقهٔ کوچک پیشرفت با درصد. */
@Composable
fun MiniProgressRing(fraction: Float, color: Color, modifier: Modifier = Modifier) {
    if (com.example.ui.theme.isMinimalUi()) MiniProgressRingMinimal(fraction = fraction, color = color, modifier = modifier) else MiniProgressRingClassic(fraction = fraction, color = color, modifier = modifier)
}

@Composable
private fun MiniProgressRingClassic(fraction: Float, color: Color, modifier: Modifier = Modifier) {
    val track = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    val f = fraction.coerceIn(0f, 1f)
    val colors = remember(color) { listOf(color, Vivid.hueShift(color, 40f)) }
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

@Composable
private fun MiniProgressRingMinimal(fraction: Float, color: Color, modifier: Modifier = Modifier) {
    val tint = com.example.ui.calm.warmAccent(color)
    val track = tint.copy(alpha = 0.16f)
    val f = fraction.coerceIn(0f, 1f)
    val colors = listOf(tint)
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
