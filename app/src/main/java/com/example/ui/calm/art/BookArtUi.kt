package com.example.ui.calm.art

import ir.konkur.planner.ui.theme.pxHue
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import com.example.data.curriculum.normalizedSubjectId
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import com.example.ui.calm.reading.ArabicAwareText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.Grade
import com.example.data.curriculum.ZeroLesson

/*
 * اجزای نمایشی هنر کتاب/درس.
 *  • BookArt: تصویر کش‌شده که در پس‌زمینه ساخته می‌شود (ArtRasters)؛ نسخهٔ متحرک فقط مقدار حلقهٔ مشترک
 *    (rememberLoop: در پس‌زمینه/تب نادیده می‌ایستد و «کاهش حرکت» را رعایت می‌کند) را در مرحلهٔ رسم می‌خواند.
 *  • تصویرک‌های فهرست هرگز متحرک نیستند تا LazyColumnهای بلند روان بمانند.
 */

@Composable
private fun isDarkTheme(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f

/**
 * رسم هنر یک کتاب یا درس با اندازهٔ Modifier.
 * crash-jank-fix: هنر ایستا یک بار در پس‌زمینه به تصویر تبدیل می‌شود (ArtRasters) و تا آماده شدنش
 * گرادیان سادهٔ همان رنگ‌ها رسم می‌شود؛ پس ترد UI در اولین فریم گذار هیچ مسیری نمی‌سازد. نسخهٔ متحرک
 * لایهٔ خودش را دارد (graphicsLayer) تا حرکت هر فریم فقط همین قاب را دوباره رسم کند، نه کل صفحه را.
 */
@Composable
fun BookArt(spec: BookArtSpec, mode: ArtMode, modifier: Modifier = Modifier, animated: Boolean = false) {
    val dark = isDarkTheme()
    val loop: State<Float>? = if (animated) rememberLoop(16000, still = 0.32f) else null
    val rtl = androidx.compose.ui.platform.LocalLayoutDirection.current == LayoutDirection.Rtl
    val density = androidx.compose.ui.platform.LocalDensity.current.density
    var px by remember(spec, mode, rtl, dark) {
        androidx.compose.runtime.mutableStateOf(ArtRasters.lastKnownSize(spec, mode, rtl, dark))
    }
    val raster = androidx.compose.runtime.produceState(ArtRasters.peek(spec, mode, px, rtl, dark), spec, mode, px, rtl, dark, density) {
        val ready = ArtRasters.peek(spec, mode, px, rtl, dark)
        value = ready ?: kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            runCatching { ArtRasters.getOrBuild(spec, mode, px, rtl, dark, density) }.getOrNull()
        } ?: value
    }
    val placeholder = remember(spec, dark) {
        val deep = pxHue(0xFF070A12)
        if (dark) Brush.linearGradient(listOf(lerp(spec.c0, deep, 0.28f), lerp(spec.c1, deep, 0.2f), lerp(spec.c2, deep, 0.12f)))
        else Brush.linearGradient(listOf(spec.c0, spec.c1, spec.c2))
    }
    Box(
        modifier
            .onSizeChanged { if (it.width > 0 && it.height > 0) px = it }
            .then(if (loop != null) Modifier.graphicsLayer() else Modifier)
            .drawBehind {
                val r = raster.value
                if (r == null) {
                    drawRect(placeholder)
                } else {
                    val img = r.image
                    val sameSize = img.width == size.width.toInt() && img.height == size.height.toInt()
                    drawImage(img, dstSize = androidx.compose.ui.unit.IntSize(size.width.toInt().coerceAtLeast(1), size.height.toInt().coerceAtLeast(1)))
                    // perf: مقدار انیمیشن فقط اینجا (مرحلهٔ رسم) خوانده می‌شود؛ ترکیب و چیدمان دوباره اجرا نمی‌شوند.
                    if (loop != null) {
                        if (sameSize) drawBookArtAccent(r.art, loop.value)
                        else scale(size.width / img.width, size.height / img.height, pivot = androidx.compose.ui.geometry.Offset.Zero) {
                            drawBookArtAccent(r.art, loop.value)
                        }
                    }
                }
            }
    )
}

/**
 * جلد کتاب (Expressive): کاشی تُنال ظرف رنگ دوم با آیکون همان درس؛ بدون تصویر، گرادیان و حرکت.
 * ([animated] برای سازگاری؛ دیگر کاری نمی‌کند.)
 */
@Composable
fun BookCover(subjectId: String, grade: Grade, modifier: Modifier = Modifier, animated: Boolean = false) {
    val c = MaterialTheme.colorScheme
    Box(modifier.background(c.secondaryContainer), contentAlignment = Alignment.Center) {
        androidx.compose.material3.Icon(
            com.example.ui.calm.CalmSvgIcons.forSubject(subjectId), contentDescription = null,
            tint = c.onSecondaryContainer, modifier = Modifier.fillMaxSize(0.42f)
        )
    }
    @Suppress("UNUSED_VARIABLE") val unused = grade to animated
}

/** تصویرک درس (Expressive): کاشی تُنال با آیکون درس. */
@Composable
fun LessonThumb(lesson: ZeroLesson, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val sid = remember(lesson.id) { lesson.normalizedSubjectIdSafe() }
    Box(modifier.background(c.secondaryContainer), contentAlignment = Alignment.Center) {
        androidx.compose.material3.Icon(
            com.example.ui.calm.CalmSvgIcons.forSubject(sid), contentDescription = null,
            tint = c.onSecondaryContainer, modifier = Modifier.fillMaxSize(0.5f)
        )
    }
}

private fun ZeroLesson.normalizedSubjectIdSafe(): String = runCatching { normalizedSubjectId() }.getOrDefault(subjectId)

/**
 * پس‌زمینهٔ متحرک قاب بالای درس (خواننده و کارت «درس بعدی» امروز).
 * • «نمایش تصاویر» خاموش ← هیچ هنری رسم نمی‌شود و میزبان سطح سادهٔ خودش را نشان می‌دهد.
 * • «کاهش حرکت» (یا حذف پویانمایی سیستم) ← هنر ایستا می‌ماند، پنهان نمی‌شود (rememberLoop مقدار ثابت می‌دهد).
 */
@Composable
fun LessonHeroArt(lesson: ZeroLesson, modifier: Modifier = Modifier) {
    if (!illustrationsOn()) return
    val spec = remember(lesson.id) { lessonArtSpec(lesson) }
    BookArt(spec, ArtMode.LESSON_HERO, modifier, animated = true)
}

/**
 * فاصلهٔ لازم متن از لبهٔ پایان در قاب‌هایی که هنر پهن درس/کتاب دارند:
 * نشان هنر فقط در همین نوار رسم می‌شود (نگاه کنید به heroArtZoneWidthPx)، پس متن هرگز روی آن نمی‌افتد.
 */
val HeroArtZone: Dp = HERO_ART_ZONE_DP.dp

/** آیا کاربر «نمایش تصاویر» را روشن گذاشته است؟ دروازهٔ خودِ هنر (نه فقط حرکتش). */
@Composable
fun illustrationsOn(): Boolean =
    // مینیمال مدرن: هیچ تصویر/صحنهٔ تزئینی؛ فقط متن و آیکون‌های خطی کوچک.
    com.example.ui.theme.rememberUiPrefs().showIllustrations && !com.example.ui.calm.ds.minimalModern()

/**
 * پایهٔ نمایندهٔ یک درس برای جلد سطح‌درس (فهرست دروس، پیشرفت امروز):
 * پایهٔ دهم پالت پایهٔ بی‌جابه‌جایی را دارد؛ فلسفه از یازدهم تا نقش‌مایهٔ «کیهان» خودش را بگیرد
 * (فلسفهٔ دهم «منطق» است و با درس منطق یکی می‌شد).
 */
fun subjectCoverGrade(subjectId: String): Grade = if (subjectId == "philosophy") Grade.G11 else Grade.G10

/** جلد ایستای نمایندهٔ یک درس (موضوع) برای فهرست‌ها؛ هرگز متحرک نیست. */
@Composable
fun SubjectCoverObject(subjectId: String, width: Dp, modifier: Modifier = Modifier, corner: Dp = 8.dp) {
    BookCoverObject(subjectId, subjectCoverGrade(subjectId), width, modifier, corner)
}

/** جلد کوچک (Expressive): کاشی تُنال گوشه‌گرد، بدون سایه. */
@Composable
fun BookCoverObject(subjectId: String, grade: Grade, width: Dp, modifier: Modifier = Modifier, corner: Dp = 10.dp) {
    val shape = RoundedCornerShape(corner.coerceAtLeast(12.dp))
    BookCover(
        subjectId, grade,
        modifier
            .width(width)
            .aspectRatio(0.74f)
            .clip(shape)
    )
}

/**
 * قاب بالای صفحهٔ کتاب: هنر پهن متحرک همان کتاب + جلد سه‌بعدی‌نما در سمت پایان،
 * عنوان، چاپ، پیشرفت. متن سفید روی پرده‌ی تیرهٔ سمت شروع (RTL) همیشه خوانا می‌ماند.
 */
@Composable
fun BookHero(
    subjectId: String,
    grade: Grade,
    eyebrow: String,
    title: String,
    subtitle: String?,
    fraction: Float,
    progressLabel: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    footer: (@Composable () -> Unit)? = null
) {
    if (com.example.ui.calm.ds.minimalModern()) {
        // مینیمال مدرن: سطح زغالی تخت، بدون هنر متحرک و سایه؛ جلد کوچک کتاب تنها رنگِ محتواست.
        MinimalHeroSurface(modifier = modifier, tag = "book_hero_${subjectId}_${grade.name}") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    GlassIconButton(onClick = onBack, description = "بازگشت")
                    Spacer(Modifier.height(12.dp))
                    MinimalEyebrow(eyebrow, bookArtSpec(subjectId, grade).c1)
                    Spacer(Modifier.height(6.dp))
                    Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = com.example.ui.calm.ds.heroInk(), maxLines = 3, overflow = TextOverflow.Ellipsis)
                    if (!subtitle.isNullOrBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = com.example.ui.calm.ds.heroInk().copy(alpha = 0.78f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
                Spacer(Modifier.width(16.dp))
                val coverShape = RoundedCornerShape(8.dp)
                BookCover(subjectId, grade, Modifier.width(64.dp).aspectRatio(0.74f).clip(RoundedCornerShape(16.dp)))
            }
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                HeroBar(fraction, Modifier.weight(1f))
                Spacer(Modifier.width(10.dp))
                Text(progressLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = com.example.ui.calm.ds.heroInk())
            }
            if (footer != null) {
                Spacer(Modifier.height(10.dp))
                footer()
            }
        }
        return
    }
    val shape = RoundedCornerShape(28.dp)
    val dark = isDarkTheme()
    val spec = remember(subjectId, grade) { bookArtSpec(subjectId, grade) }
    Box(
        modifier
            .fillMaxWidth()
            .darkGlow(lerp(spec.c1, Color.White, 0.25f), dark, radius = 28.dp, spread = 12.dp)
            
            .clip(shape)
            .heightIn(min = 208.dp)
            .testTag("book_hero_${subjectId}_${grade.name}")
    ) {
        if (illustrationsOn()) {
            BookArt(spec, ArtMode.HERO, Modifier.matchParentSize(), animated = true)
        } else {
            // «نمایش تصاویر» خاموش: سطح سادهٔ هم‌رنگ کتاب، با همان پردهٔ خوانایی تا متن سفید خوانا بماند
            val plain = remember(spec, dark) {
                val k = if (dark) 0.3f else 0f
                val c0 = lerp(spec.c0, Color.Black, k)
                val c1 = lerp(spec.c1, Color.Black, k)
                val scrim = heroScrimColor(c0, c1, c1)
                val a = heroScrimAlpha(c0, c1, c1)
                Brush.linearGradient(listOf(lerp(c0, scrim, a), lerp(c1, scrim, a)))
            }
            Box(Modifier.matchParentSize().background(plain))
        }
        // ستون متن weight(1) است و جلد + فاصله (۹۲+۱۶+۲۰ = ۱۲۸dp ≥ ناحیهٔ هنر) در سمت پایان؛ پس متن هرگز روی نشان نمی‌افتد.
        Row(Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                GlassIconButton(onClick = onBack, description = "بازگشت")
                Spacer(Modifier.height(12.dp))
                Text(eyebrow, style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.84f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
                Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = Color.White, maxLines = 3, overflow = TextOverflow.Ellipsis)
                if (!subtitle.isNullOrBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.88f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    HeroBar(fraction, Modifier.weight(1f))
                    Spacer(Modifier.width(10.dp))
                    Text(progressLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.White)
                }
                if (footer != null) {
                    Spacer(Modifier.height(10.dp))
                    footer()
                }
            }
            Spacer(Modifier.width(16.dp))
            BookCoverObject(subjectId, grade, width = 92.dp)
        }
    }
}
