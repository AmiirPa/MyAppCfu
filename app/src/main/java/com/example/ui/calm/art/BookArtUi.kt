package com.example.ui.calm.art

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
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
import com.example.data.curriculum.normalizedSubjectId

/*
 * اجزای نمایشی هنر کتاب/درس.
 *  • BookArt: لایهٔ رسم کش‌شده (drawWithCache + LruCache)؛ نسخهٔ متحرک فقط مقدار حلقهٔ مشترک
 *    (rememberLoop: در پس‌زمینه/تب نادیده می‌ایستد و «کاهش حرکت» را رعایت می‌کند) را در مرحلهٔ رسم می‌خواند.
 *  • تصویرک‌های فهرست هرگز متحرک نیستند تا LazyColumnهای بلند روان بمانند.
 */

@Composable
private fun isDarkTheme(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f

/** رسم هنر یک کتاب یا درس با اندازهٔ Modifier. */
@Composable
fun BookArt(spec: BookArtSpec, mode: ArtMode, modifier: Modifier = Modifier, animated: Boolean = false) {
    // «نمایش تصاویر» خاموش (دروازهٔ مرکزی برای همهٔ جلدها و تصویرک‌ها): فقط سطح تخت هم‌رنگ کتاب، بدون هیچ تصویری
    if (!illustrationsOn()) {
        val dark = isDarkTheme()
        val plain = remember(spec, dark) { minimalSurface(spec, dark) }
        Box(modifier.background(plain))
        return
    }
    // سبک «مینیمال»: سطح تخت + یک نشانهٔ ساده، کاملاً ایستا (بدون حلقهٔ انیمیشن)
    if (minimalArtOn()) {
        MinimalBookArt(spec, mode, minimalGlyphForMotif(spec.motif), modifier)
        return
    }
    val dark = isDarkTheme()
    val loop: State<Float>? = if (animated) rememberLoop(16000, still = 0.32f) else null
    val draw = remember(spec, mode, dark, loop) {
        Modifier.drawWithCache {
            val art = builtArt(spec, mode, size, layoutDirection == LayoutDirection.Rtl, dark, density)
            onDrawBehind {
                drawBookArt(art)
                // perf: مقدار انیمیشن فقط اینجا (مرحلهٔ رسم) خوانده می‌شود؛ ترکیب و چیدمان دوباره اجرا نمی‌شوند.
                if (loop != null) drawBookArtAccent(art, loop.value)
            }
        }
    }
    Box(modifier.then(draw))
}

/** جلد اختصاصی یک کتاب (درس × پایه). */
@Composable
fun BookCover(subjectId: String, grade: Grade, modifier: Modifier = Modifier, animated: Boolean = false) {
    val spec = remember(subjectId, grade) { bookArtSpec(subjectId, grade) }
    BookArt(spec, ArtMode.COVER, modifier, animated)
}

/** تصویرک ایستای یکتای یک درس برای فهرست‌ها. */
@Composable
fun LessonThumb(lesson: ZeroLesson, modifier: Modifier = Modifier) {
    if (minimalArtOn()) {
        MinimalLessonArt(lesson, ArtMode.THUMB, modifier)
        return
    }
    val spec = remember(lesson.id) { lessonArtSpec(lesson) }
    BookArt(spec, ArtMode.THUMB, modifier)
}

/**
 * پس‌زمینهٔ متحرک قاب بالای درس (خواننده و کارت «درس بعدی» امروز).
 * • «نمایش تصاویر» خاموش ← هیچ هنری رسم نمی‌شود و میزبان سطح سادهٔ خودش را نشان می‌دهد.
 * • «کاهش حرکت» (یا حذف پویانمایی سیستم) ← هنر ایستا می‌ماند، پنهان نمی‌شود (rememberLoop مقدار ثابت می‌دهد).
 */
@Composable
fun LessonHeroArt(lesson: ZeroLesson, modifier: Modifier = Modifier) {
    if (!illustrationsOn()) return
    if (minimalArtOn()) {
        MinimalLessonArt(lesson, ArtMode.LESSON_HERO, modifier)
        return
    }
    val spec = remember(lesson.id) { lessonArtSpec(lesson) }
    BookArt(spec, ArtMode.LESSON_HERO, modifier, animated = true)
}

/** هنر مینیمال یک درس: رنگ تخت کتابش (یکسان برای همهٔ درس‌های یک کتاب) + نشانهٔ خود درس. */
@Composable
private fun MinimalLessonArt(lesson: ZeroLesson, mode: ArtMode, modifier: Modifier) {
    val spec = remember(lesson.id) { bookArtSpec(lesson.normalizedSubjectId(), lesson.grade) }
    val glyph = remember(lesson.id) { minimalGlyphForLesson(lesson) }
    MinimalBookArt(spec, mode, glyph, modifier)
}

/** آیا کاربر «نمایش تصاویر» را روشن گذاشته است؟ دروازهٔ خودِ هنر (نه فقط حرکتش). */
@Composable
fun illustrationsOn(): Boolean = com.example.ui.theme.rememberUiPrefs().showIllustrations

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

/** جلد کوچک با سایهٔ نرم (برای قاب‌ها و تراشه‌ها). */
@Composable
fun BookCoverObject(subjectId: String, grade: Grade, width: Dp, modifier: Modifier = Modifier, corner: Dp = 10.dp) {
    val shape = RoundedCornerShape(corner)
    BookCover(
        subjectId, grade,
        modifier
            .width(width)
            .aspectRatio(0.74f)
            .shadow(if (width > 40.dp) 12.dp else 3.dp, shape, clip = false)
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
    val shape = RoundedCornerShape(28.dp)
    val dark = isDarkTheme()
    val spec = remember(subjectId, grade) { bookArtSpec(subjectId, grade) }
    Box(
        modifier
            .fillMaxWidth()
            .darkGlow(lerp(spec.c1, Color.White, 0.25f), dark, radius = 28.dp, spread = 12.dp)
            .shadow(if (dark) 0.dp else 14.dp, shape, clip = false, ambientColor = spec.c0, spotColor = spec.c0)
            .clip(shape)
            .heightIn(min = 208.dp)
            .testTag("book_hero_${subjectId}_${grade.name}")
    ) {
        if (illustrationsOn()) {
            BookArt(spec, ArtMode.HERO, Modifier.matchParentSize(), animated = true)
        } else {
            // «نمایش تصاویر» خاموش: سطح سادهٔ هم‌رنگ کتاب (متن سفید همچنان خوانا)
            val plain = remember(spec, dark) {
                val k = if (dark) 0.3f else 0f
                Brush.linearGradient(listOf(lerp(spec.c0, Color.Black, k), lerp(spec.c1, Color.Black, k)))
            }
            Box(Modifier.matchParentSize().background(plain))
        }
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
