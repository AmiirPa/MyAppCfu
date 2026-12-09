package com.example.ui.calm.art

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import com.example.data.curriculum.SubjectCatalog
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/*
 * کتابخانهٔ تصاویر برداری هر درس (Canvas خالص، بدون تصویر رستری).
 * هر درس حرکت مخصوص خودش را دارد تا تکراری نباشد:
 * ادبیات = نوشتن قلم (ترسیم مسیر)، عربی = خوشنویسی تدریجی، ریاضی = چرخش پرگار،
 * تاریخ = طلوع خورشید پشت ستون‌ها، جغرافیا = چرخش کره، جامعه‌شناسی = تپش زنجیره‌ای،
 * فلسفه = ادغام دایره‌های منطق، روان‌شناسی = جرقهٔ نورون‌ها، اقتصاد = رشد نمودار،
 * دینی = چرخش گره و چشمک ستاره، فنون = موج وزن عروضی، زبان = حباب‌های گفتگو.
 */

@Immutable
data class ArtPalette(
    val accent: Color,
    val accent2: Color,
    val ink: Color,
    val paper: Color,
    val glow: Color
)

@Composable
fun rememberArtPalette(accent: Color = MaterialTheme.colorScheme.primary): ArtPalette {
    val c = MaterialTheme.colorScheme
    return remember(accent, c.tertiary, c.onSurface, c.surface) {
        ArtPalette(
            accent = accent,
            accent2 = c.tertiary,
            ink = c.onSurface,
            paper = c.surface,
            glow = accent.copy(alpha = 0.18f)
        )
    }
}

/** نوع تصویر هر درس. */
enum class SubjectArtKind { LITERATURE, ARABIC, MATH, HISTORY, GEOGRAPHY, SOCIOLOGY, PHILOSOPHY, PSYCHOLOGY, ECONOMICS, RELIGION, FONOON, LANGUAGE, GENERAL }

fun subjectArtKind(subjectId: String): SubjectArtKind = when (subjectId) {
    "farsi", "negaresh", "honar" -> SubjectArtKind.LITERATURE
    "arabic" -> SubjectArtKind.ARABIC
    "math", "science" -> SubjectArtKind.MATH
    "history", "history_geo", "social_identity", "defa" -> SubjectArtKind.HISTORY
    "geography", "social_studies", "media_environment", "karfan" -> SubjectArtKind.GEOGRAPHY
    "sociology", "social_psych_econ", "general_humanities" -> SubjectArtKind.SOCIOLOGY
    "philosophy", "logic" -> SubjectArtKind.PHILOSOPHY
    "psychology", "tafakkor", "study_methods" -> SubjectArtKind.PSYCHOLOGY
    "economics" -> SubjectArtKind.ECONOMICS
    "dini", "quran", "payam", "hedyeh" -> SubjectArtKind.RELIGION
    "fonoon", "arooz" -> SubjectArtKind.FONOON
    "english" -> SubjectArtKind.LANGUAGE
    else -> SubjectArtKind.GENERAL
}

/** تصویر متحرک هر درس با رنگ اختصاصی همان درس. */
@Composable
fun SubjectIllustration(subjectId: String, modifier: Modifier = Modifier, accent: Color? = null) {
    val color = accent ?: remember(subjectId) { SubjectCatalog.getSubjectById(subjectId).color }
    SubjectKindIllustration(subjectArtKind(subjectId), modifier, color)
}

@Composable
fun SubjectKindIllustration(kind: SubjectArtKind, modifier: Modifier = Modifier, accent: Color = MaterialTheme.colorScheme.primary) {
    val p = rememberArtPalette(accent)
    when (kind) {
        SubjectArtKind.LITERATURE -> LiteratureArt(modifier, p)
        SubjectArtKind.ARABIC -> ArabicArt(modifier, p)
        SubjectArtKind.MATH -> MathArt(modifier, p)
        SubjectArtKind.HISTORY -> HistoryArt(modifier, p)
        SubjectArtKind.GEOGRAPHY -> GeographyArt(modifier, p)
        SubjectArtKind.SOCIOLOGY -> SociologyArt(modifier, p)
        SubjectArtKind.PHILOSOPHY -> PhilosophyArt(modifier, p)
        SubjectArtKind.PSYCHOLOGY -> PsychologyArt(modifier, p)
        SubjectArtKind.ECONOMICS -> EconomicsArt(modifier, p)
        SubjectArtKind.RELIGION -> ReligionArt(modifier, p)
        SubjectArtKind.FONOON -> FonoonArt(modifier, p)
        SubjectArtKind.LANGUAGE -> LanguageArt(modifier, p)
        SubjectArtKind.GENERAL -> GraduationArt(modifier, p)
    }
}

// ───────────────────────── ابزارهای مشترک رسم ─────────────────────────

internal fun DrawScope.glowDisc(p: ArtPalette, scaleK: Float = 1f) {
    val r = size.minDimension * 0.48f * scaleK
    drawCircle(
        brush = Brush.radialGradient(listOf(p.accent.copy(alpha = 0.22f), p.accent.copy(alpha = 0.04f), Color.Transparent), center, r),
        radius = r,
        center = center
    )
}

/** ترسیم بخشی از مسیر (افکت نوشتن). */
internal fun DrawScope.drawTrimmed(path: Path, fraction: Float, color: Color, width: Float) {
    val pm = PathMeasure()
    pm.setPath(path, false)
    val out = Path()
    pm.getSegment(0f, pm.length * fraction.coerceIn(0f, 1f), out, true)
    drawPath(out, color, style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

// ───────────────────────── ادبیات فارسی: کتاب باز و قلم ─────────────────────────

@Composable
private fun LiteratureArt(modifier: Modifier, p: ArtPalette) {
    val write = rememberLoop(3600, easing = FastOutSlowInEasing, still = 1f)
    val bob = rememberBreath(1800)
    Canvas(modifier.graphicsLayer()) {
        val u = size.minDimension
        glowDisc(p)
        val cx = center.x
        val top = size.height * 0.36f
        val bottom = size.height * 0.78f
        // دو صفحهٔ کتاب
        val left = Path().apply {
            moveTo(cx, top + u * 0.04f)
            quadraticTo(cx - u * 0.18f, top - u * 0.04f, cx - u * 0.38f, top)
            lineTo(cx - u * 0.38f, bottom)
            quadraticTo(cx - u * 0.18f, bottom - u * 0.05f, cx, bottom + u * 0.03f)
            close()
        }
        val right = Path().apply {
            moveTo(cx, top + u * 0.04f)
            quadraticTo(cx + u * 0.18f, top - u * 0.04f, cx + u * 0.38f, top)
            lineTo(cx + u * 0.38f, bottom)
            quadraticTo(cx + u * 0.18f, bottom - u * 0.05f, cx, bottom + u * 0.03f)
            close()
        }
        drawPath(left, p.paper)
        drawPath(right, p.paper)
        drawPath(left, p.accent, style = Stroke(u * 0.018f, join = StrokeJoin.Round))
        drawPath(right, p.accent, style = Stroke(u * 0.018f, join = StrokeJoin.Round))
        // سطرهای نوشته که به‌تدریج نوشته می‌شوند
        for (i in 0 until 4) {
            val y = top + u * (0.08f + i * 0.075f)
            val line = Path().apply {
                moveTo(cx - u * 0.06f, y)
                cubicTo(cx - u * 0.12f, y - u * 0.02f, cx - u * 0.2f, y + u * 0.02f, cx - u * 0.31f, y)
            }
            val f = ((write.value * 4f) - i).coerceIn(0f, 1f)
            drawTrimmed(line, f, p.ink.copy(alpha = 0.55f), u * 0.012f)
            val line2 = Path().apply {
                moveTo(cx + u * 0.31f, y)
                lineTo(cx + u * 0.06f, y)
            }
            drawPath(line2, p.accent.copy(alpha = 0.25f), style = Stroke(u * 0.012f, cap = StrokeCap.Round))
        }
        // قلم پر
        val qy = -u * 0.03f * bob.value
        translate(left = u * 0.12f, top = qy) {
            rotate(-35f, Offset(cx + u * 0.12f, top - u * 0.02f)) {
                val feather = Path().apply {
                    moveTo(cx + u * 0.12f, top + u * 0.10f)
                    cubicTo(cx + u * 0.02f, top - u * 0.05f, cx + u * 0.08f, top - u * 0.22f, cx + u * 0.14f, top - u * 0.30f)
                    cubicTo(cx + u * 0.20f, top - u * 0.18f, cx + u * 0.20f, top - u * 0.02f, cx + u * 0.12f, top + u * 0.10f)
                    close()
                }
                drawPath(feather, Brush.verticalGradient(listOf(p.accent2, p.accent), top - u * 0.3f, top + u * 0.1f))
                drawLine(p.ink.copy(alpha = 0.6f), Offset(cx + u * 0.12f, top + u * 0.13f), Offset(cx + u * 0.14f, top - u * 0.26f), u * 0.008f)
            }
        }
    }
}

// ───────────────────────── عربی: خوشنویسی تدریجی ─────────────────────────

@Composable
private fun ArabicArt(modifier: Modifier, p: ArtPalette) {
    val draw = rememberLoop(4200, easing = FastOutSlowInEasing, still = 1f)
    Canvas(modifier.graphicsLayer()) {
        val u = size.minDimension
        glowDisc(p)
        // قاب محراب‌گونه
        val arch = Path().apply {
            moveTo(center.x - u * 0.34f, size.height * 0.86f)
            lineTo(center.x - u * 0.34f, size.height * 0.42f)
            quadraticTo(center.x - u * 0.34f, size.height * 0.14f, center.x, size.height * 0.10f)
            quadraticTo(center.x + u * 0.34f, size.height * 0.14f, center.x + u * 0.34f, size.height * 0.42f)
            lineTo(center.x + u * 0.34f, size.height * 0.86f)
        }
        drawPath(arch, p.accent.copy(alpha = 0.35f), style = Stroke(u * 0.014f, cap = StrokeCap.Round))
        // حرکت خوشنویسی (شبیه «ن» و کشیدهٔ بلند)
        val stroke = Path().apply {
            moveTo(center.x + u * 0.24f, center.y - u * 0.02f)
            cubicTo(center.x + u * 0.26f, center.y + u * 0.22f, center.x - u * 0.06f, center.y + u * 0.26f, center.x - u * 0.12f, center.y + u * 0.06f)
            cubicTo(center.x - u * 0.16f, center.y - u * 0.06f, center.x - u * 0.02f, center.y - u * 0.10f, center.x + u * 0.04f, center.y - u * 0.02f)
            moveTo(center.x - u * 0.26f, center.y + u * 0.18f)
            cubicTo(center.x - u * 0.18f, center.y + u * 0.26f, center.x + u * 0.06f, center.y + u * 0.30f, center.x + u * 0.22f, center.y + u * 0.24f)
        }
        drawTrimmed(stroke, draw.value, p.accent, u * 0.045f)
        // نقطه‌های الماسی
        val dotK = ((draw.value - 0.8f) * 5f).coerceIn(0f, 1f)
        if (dotK > 0f) {
            val d = u * 0.035f * dotK
            val c0 = Offset(center.x + u * 0.02f, center.y - u * 0.2f)
            val diamond = Path().apply {
                moveTo(c0.x, c0.y - d); lineTo(c0.x + d, c0.y); lineTo(c0.x, c0.y + d); lineTo(c0.x - d, c0.y); close()
            }
            drawPath(diamond, p.accent2)
        }
    }
}

// ───────────────────────── ریاضی: پرگار چرخان و هندسه ─────────────────────────

@Composable
private fun MathArt(modifier: Modifier, p: ArtPalette) {
    val spin = rememberLoop(7000, still = 0.15f)
    val pulse = rememberBreath(2200)
    Canvas(modifier.graphicsLayer()) {
        val u = size.minDimension
        glowDisc(p, 0.9f + 0.1f * pulse.value)
        // دایرهٔ در حال ترسیم با پرگار
        val r = u * 0.28f
        drawCircle(p.accent.copy(alpha = 0.18f), r, center, style = Stroke(u * 0.012f))
        drawArc(
            p.accent, -90f, 360f * spin.value, false,
            topLeft = Offset(center.x - r, center.y - r), size = Size(r * 2, r * 2),
            style = Stroke(u * 0.022f, cap = StrokeCap.Round)
        )
        // مثلث قائم‌الزاویه
        val tri = Path().apply {
            moveTo(center.x - u * 0.16f, center.y + u * 0.14f)
            lineTo(center.x + u * 0.16f, center.y + u * 0.14f)
            lineTo(center.x - u * 0.16f, center.y - u * 0.14f)
            close()
        }
        drawPath(tri, p.accent2.copy(alpha = 0.22f))
        drawPath(tri, p.accent2, style = Stroke(u * 0.014f, join = StrokeJoin.Round))
        drawRect(p.accent2, Offset(center.x - u * 0.16f, center.y + u * 0.09f), Size(u * 0.05f, u * 0.05f), style = Stroke(u * 0.008f))
        // بازوی پرگار
        rotate(360f * spin.value - 90f, center) {
            drawLine(p.ink.copy(alpha = 0.7f), center, Offset(center.x + r, center.y), u * 0.014f, StrokeCap.Round)
            drawCircle(p.accent, u * 0.025f, Offset(center.x + r, center.y))
        }
        drawCircle(p.ink, u * 0.022f, center)
    }
}

// ───────────────────────── تاریخ: ستون‌ها و طلوع خورشید ─────────────────────────

@Composable
private fun HistoryArt(modifier: Modifier, p: ArtPalette) {
    val rise = rememberBreath(4200)
    Canvas(modifier.graphicsLayer()) {
        val u = size.minDimension
        val base = size.height * 0.80f
        // خورشید در حال طلوع (اختلاف منظر)
        val sunY = base - u * (0.30f + 0.10f * rise.value)
        drawCircle(
            Brush.radialGradient(listOf(p.accent2.copy(alpha = 0.9f), p.accent2.copy(alpha = 0f)), Offset(center.x, sunY), u * 0.32f),
            u * 0.32f, Offset(center.x, sunY)
        )
        drawCircle(p.accent2, u * 0.12f, Offset(center.x, sunY))
        // پرتوها
        for (k in 0 until 8) {
            val a = k * TAU / 8 + rise.value * 0.5f
            val r1 = u * 0.16f
            val r2 = u * 0.21f
            drawLine(p.accent2.copy(alpha = 0.6f), Offset(center.x + r1 * cos(a), sunY + r1 * sin(a)), Offset(center.x + r2 * cos(a), sunY + r2 * sin(a)), u * 0.012f, StrokeCap.Round)
        }
        // سرستون و ستون‌ها (تخت‌جمشیدی)
        val roofTop = base - u * 0.46f
        drawRoundRect(p.accent, Offset(center.x - u * 0.40f, roofTop), Size(u * 0.80f, u * 0.07f), CornerRadius(u * 0.02f))
        for (i in 0 until 4) {
            val x = center.x - u * 0.33f + i * u * 0.22f
            drawRoundRect(p.paper, Offset(x, roofTop + u * 0.07f), Size(u * 0.08f, u * 0.36f))
            drawRoundRect(p.accent.copy(alpha = 0.9f), Offset(x, roofTop + u * 0.07f), Size(u * 0.08f, u * 0.36f), style = Stroke(u * 0.012f))
            for (f in 1..2) drawLine(p.accent.copy(alpha = 0.35f), Offset(x + f * u * 0.027f, roofTop + u * 0.10f), Offset(x + f * u * 0.027f, base - u * 0.04f), u * 0.006f)
        }
        drawRoundRect(p.accent, Offset(center.x - u * 0.44f, base - u * 0.03f), Size(u * 0.88f, u * 0.06f), CornerRadius(u * 0.02f))
    }
}

// ───────────────────────── جغرافیا: کرهٔ چرخان ─────────────────────────

@Composable
private fun GeographyArt(modifier: Modifier, p: ArtPalette) {
    val spin = rememberLoop(9000, still = 0.2f)
    val orbit = rememberLoop(5000, still = 0.6f)
    Canvas(modifier.graphicsLayer()) {
        val u = size.minDimension
        glowDisc(p)
        val r = u * 0.30f
        drawCircle(Brush.linearGradient(listOf(p.accent.copy(alpha = 0.30f), p.accent.copy(alpha = 0.10f)), Offset(center.x - r, center.y - r), Offset(center.x + r, center.y + r)), r, center)
        drawCircle(p.accent, r, center, style = Stroke(u * 0.016f))
        // نصف‌النهارهای در حال چرخش
        for (k in 0 until 4) {
            val phase = (spin.value + k / 4f) % 1f
            val w = r * abs(cos(phase * Math.PI.toFloat()))
            drawOval(p.accent.copy(alpha = 0.55f), Offset(center.x - w, center.y - r), Size(w * 2, r * 2), style = Stroke(u * 0.008f))
        }
        for (k in -1..1) {
            val y = center.y + k * r * 0.5f
            val hw = r * kotlin.math.sqrt(1f - (k * 0.5f) * (k * 0.5f))
            drawLine(p.accent.copy(alpha = 0.45f), Offset(center.x - hw, y), Offset(center.x + hw, y), u * 0.008f)
        }
        // ماهوارهٔ مداری با بیضی کج
        rotate(-20f, center) {
            drawOval(p.accent2.copy(alpha = 0.5f), Offset(center.x - r * 1.35f, center.y - r * 0.4f), Size(r * 2.7f, r * 0.8f), style = Stroke(u * 0.008f))
            val a = orbit.value * TAU
            drawCircle(p.accent2, u * 0.03f, Offset(center.x + r * 1.35f * cos(a), center.y + r * 0.4f * sin(a)))
        }
        // نشانگر مکان
        val pin = Offset(center.x + r * 0.25f, center.y - r * 0.2f)
        drawCircle(p.accent2, u * 0.035f, pin)
        drawCircle(p.paper, u * 0.014f, pin)
    }
}

// ───────────────────────── جامعه‌شناسی: شبکهٔ آدم‌ها ─────────────────────────

@Composable
private fun SociologyArt(modifier: Modifier, p: ArtPalette) {
    val t = rememberLoop(2400, still = 0.2f)
    Canvas(modifier.graphicsLayer()) {
        val u = size.minDimension
        glowDisc(p)
        val pts = listOf(
            Offset(center.x, center.y - u * 0.18f),
            Offset(center.x - u * 0.24f, center.y + u * 0.14f),
            Offset(center.x + u * 0.24f, center.y + u * 0.14f)
        )
        // رشته‌های ارتباط با نقطهٔ نورانی در حال انتقال
        for (i in pts.indices) {
            val a = pts[i]
            val b = pts[(i + 1) % pts.size]
            drawLine(p.accent.copy(alpha = 0.35f), a, b, u * 0.012f, StrokeCap.Round)
            val k = (t.value + i / 3f) % 1f
            drawCircle(p.accent2, u * 0.018f, Offset(a.x + (b.x - a.x) * k, a.y + (b.y - a.y) * k))
        }
        // آدمک‌ها با تپش زنجیره‌ای
        pts.forEachIndexed { i, c ->
            val k = 1f + 0.12f * kotlin.math.max(0f, sin((t.value - i / 3f) * TAU))
            scale(k, c) {
                drawCircle(if (i == 0) p.accent else p.accent.mix(p.accent2, 0.4f * i), u * 0.075f, Offset(c.x, c.y - u * 0.05f))
                drawArc(
                    p.accent.copy(alpha = 0.85f), 180f, 180f, true,
                    topLeft = Offset(c.x - u * 0.10f, c.y + u * 0.03f), size = Size(u * 0.20f, u * 0.16f)
                )
            }
        }
    }
}

// ───────────────────────── فلسفه و منطق: دایره‌های ون در حال ادغام ─────────────────────────

@Composable
private fun PhilosophyArt(modifier: Modifier, p: ArtPalette) {
    val m = rememberBreath(3000)
    Canvas(modifier.graphicsLayer()) {
        val u = size.minDimension
        glowDisc(p)
        val r = u * 0.2f
        val off = u * (0.16f - 0.08f * m.value)
        val a = Offset(center.x - off, center.y + u * 0.02f)
        val b = Offset(center.x + off, center.y + u * 0.02f)
        drawCircle(p.accent.copy(alpha = 0.25f), r, a)
        drawCircle(p.accent2.copy(alpha = 0.25f), r, b)
        drawCircle(p.accent, r, a, style = Stroke(u * 0.014f))
        drawCircle(p.accent2, r, b, style = Stroke(u * 0.014f))
        // نماد «پس» (∴) بالای دایره‌ها
        val dotR = u * 0.022f
        val ty = center.y - u * 0.30f
        drawCircle(p.ink.copy(alpha = 0.75f), dotR, Offset(center.x, ty - u * 0.03f))
        drawCircle(p.ink.copy(alpha = 0.75f), dotR, Offset(center.x - u * 0.04f, ty + u * 0.035f))
        drawCircle(p.ink.copy(alpha = 0.75f), dotR, Offset(center.x + u * 0.04f, ty + u * 0.035f))
        // لامپ اندیشه در اشتراک
        val glow = 0.4f + 0.6f * m.value
        drawCircle(p.accent2.copy(alpha = 0.5f * glow), u * 0.05f, Offset(center.x, center.y + u * 0.02f))
    }
}

// ───────────────────────── روان‌شناسی: مغز و نورون‌های چشمک‌زن ─────────────────────────

@Composable
private fun PsychologyArt(modifier: Modifier, p: ArtPalette) {
    val t = rememberLoop(2600)
    Canvas(modifier.graphicsLayer()) {
        val u = size.minDimension
        glowDisc(p)
        val brain = Path().apply {
            val cx = center.x; val cy = center.y
            moveTo(cx, cy - u * 0.26f)
            cubicTo(cx - u * 0.12f, cy - u * 0.32f, cx - u * 0.30f, cy - u * 0.24f, cx - u * 0.30f, cy - u * 0.08f)
            cubicTo(cx - u * 0.38f, cy + u * 0.02f, cx - u * 0.30f, cy + u * 0.22f, cx - u * 0.14f, cy + u * 0.22f)
            cubicTo(cx - u * 0.08f, cy + u * 0.30f, cx + u * 0.08f, cy + u * 0.30f, cx + u * 0.14f, cy + u * 0.22f)
            cubicTo(cx + u * 0.30f, cy + u * 0.22f, cx + u * 0.38f, cy + u * 0.02f, cx + u * 0.30f, cy - u * 0.08f)
            cubicTo(cx + u * 0.30f, cy - u * 0.24f, cx + u * 0.12f, cy - u * 0.32f, cx, cy - u * 0.26f)
            close()
        }
        drawPath(brain, p.accent.copy(alpha = 0.18f))
        drawPath(brain, p.accent, style = Stroke(u * 0.016f, join = StrokeJoin.Round))
        // شیار میانی و چین‌ها
        drawLine(p.accent.copy(alpha = 0.7f), Offset(center.x, center.y - u * 0.24f), Offset(center.x, center.y + u * 0.26f), u * 0.012f, StrokeCap.Round)
        val folds = listOf(-0.18f to -0.08f, -0.16f to 0.10f, 0.18f to -0.06f, 0.16f to 0.12f)
        folds.forEach { (fx, fy) ->
            val s = Offset(center.x + u * fx, center.y + u * fy)
            drawArc(p.accent.copy(alpha = 0.6f), 200f, 140f, false, Offset(s.x - u * 0.07f, s.y - u * 0.04f), Size(u * 0.14f, u * 0.08f), style = Stroke(u * 0.01f, cap = StrokeCap.Round))
        }
        // جرقه‌های نورونی با فاز متفاوت
        val sparks = listOf(Offset(-0.2f, -0.18f), Offset(0.22f, -0.2f), Offset(-0.25f, 0.06f), Offset(0.26f, 0.08f), Offset(0f, 0.2f))
        sparks.forEachIndexed { i, o ->
            val k = (0.5f + 0.5f * sin((t.value + i * 0.21f) * TAU)).let { it * it }
            drawCircle(p.accent2.copy(alpha = k), u * (0.02f + 0.015f * k), Offset(center.x + u * o.x, center.y + u * o.y))
        }
    }
}

// ───────────────────────── اقتصاد: نمودار رو به رشد ─────────────────────────

@Composable
private fun EconomicsArt(modifier: Modifier, p: ArtPalette) {
    val grow = rememberLoop(3800, easing = FastOutSlowInEasing, still = 1f)
    Canvas(modifier.graphicsLayer()) {
        val u = size.minDimension
        glowDisc(p)
        val base = center.y + u * 0.26f
        val heights = floatArrayOf(0.16f, 0.26f, 0.22f, 0.38f)
        heights.forEachIndexed { i, h ->
            val k = ((grow.value * 1.6f) - i * 0.15f).coerceIn(0f, 1f)
            val x = center.x - u * 0.30f + i * u * 0.16f
            val hh = u * h * k
            drawRoundRect(
                Brush.verticalGradient(listOf(p.accent, p.accent.copy(alpha = 0.45f)), base - hh, base),
                Offset(x, base - hh), Size(u * 0.11f, hh), CornerRadius(u * 0.025f)
            )
        }
        drawLine(p.ink.copy(alpha = 0.4f), Offset(center.x - u * 0.36f, base), Offset(center.x + u * 0.36f, base), u * 0.01f, StrokeCap.Round)
        val trend = Path().apply {
            moveTo(center.x - u * 0.30f, base - u * 0.22f)
            lineTo(center.x - u * 0.12f, base - u * 0.30f)
            lineTo(center.x + u * 0.02f, base - u * 0.26f)
            lineTo(center.x + u * 0.28f, base - u * 0.48f)
        }
        drawTrimmed(trend, grow.value, p.accent2, u * 0.02f)
        if (grow.value > 0.95f) {
            val tip = Offset(center.x + u * 0.28f, base - u * 0.48f)
            drawCircle(p.accent2, u * 0.03f, tip)
        }
        // سکهٔ ریال
        drawCircle(p.accent2.copy(alpha = 0.9f), u * 0.06f, Offset(center.x + u * 0.30f, center.y - u * 0.30f))
        drawCircle(p.paper.copy(alpha = 0.6f), u * 0.035f, Offset(center.x + u * 0.30f, center.y - u * 0.30f), style = Stroke(u * 0.008f))
    }
}

// ───────────────────────── دینی و قرآن: گنبد و گره هشت‌پر ─────────────────────────

@Composable
private fun ReligionArt(modifier: Modifier, p: ArtPalette) {
    val rot = rememberLoop(20000, still = 0f)
    val tw = rememberLoop(2800)
    Canvas(modifier.graphicsLayer()) {
        val u = size.minDimension
        // شمسهٔ هشت‌پر چرخان در پشت
        rotate(rot.value * 360f, center) {
            val star = Path()
            for (k in 0 until 16) {
                val r = if (k % 2 == 0) u * 0.46f else u * 0.34f
                val a = k * TAU / 16
                if (k == 0) star.moveTo(center.x + r * cos(a), center.y + r * sin(a)) else star.lineTo(center.x + r * cos(a), center.y + r * sin(a))
            }
            star.close()
            drawPath(star, p.accent.copy(alpha = 0.10f))
            drawPath(star, p.accent.copy(alpha = 0.35f), style = Stroke(u * 0.008f))
        }
        // گنبد
        val base = center.y + u * 0.28f
        val dome = Path().apply {
            moveTo(center.x - u * 0.22f, base - u * 0.18f)
            cubicTo(center.x - u * 0.24f, base - u * 0.44f, center.x - u * 0.02f, base - u * 0.46f, center.x, base - u * 0.56f)
            cubicTo(center.x + u * 0.02f, base - u * 0.46f, center.x + u * 0.24f, base - u * 0.44f, center.x + u * 0.22f, base - u * 0.18f)
            close()
        }
        drawPath(dome, Brush.verticalGradient(listOf(p.accent, p.accent.copy(alpha = 0.7f)), base - u * 0.56f, base - u * 0.18f))
        drawRoundRect(p.accent.copy(alpha = 0.85f), Offset(center.x - u * 0.26f, base - u * 0.19f), Size(u * 0.52f, u * 0.19f), CornerRadius(u * 0.02f))
        // در ورودی
        val door = Path().apply {
            moveTo(center.x - u * 0.06f, base)
            lineTo(center.x - u * 0.06f, base - u * 0.08f)
            quadraticTo(center.x, base - u * 0.15f, center.x + u * 0.06f, base - u * 0.08f)
            lineTo(center.x + u * 0.06f, base)
            close()
        }
        drawPath(door, p.paper.copy(alpha = 0.85f))
        // هلال
        val moon = Offset(center.x, base - u * 0.62f)
        drawCircle(p.accent2, u * 0.035f, moon)
        drawCircle(p.paper, u * 0.03f, Offset(moon.x + u * 0.015f, moon.y - u * 0.008f))
        // ستاره‌های چشمک‌زن
        listOf(Offset(-0.32f, -0.30f), Offset(0.34f, -0.22f), Offset(0.26f, -0.38f)).forEachIndexed { i, o ->
            val k = 0.5f + 0.5f * sin((tw.value + i * 0.33f) * TAU)
            drawCircle(p.accent2.copy(alpha = 0.3f + 0.7f * k), u * (0.012f + 0.01f * k), Offset(center.x + u * o.x, center.y + u * o.y))
        }
    }
}

// ───────────────────────── فنون ادبی و عروض: موج وزن ─────────────────────────

@Composable
private fun FonoonArt(modifier: Modifier, p: ArtPalette) {
    val t = rememberLoop(2000)
    Canvas(modifier.graphicsLayer()) {
        val u = size.minDimension
        glowDisc(p)
        // میله‌های هجایی (کوتاه ∪ و بلند −) که موزون بالا و پایین می‌روند
        val pattern = intArrayOf(1, 0, 1, 1, 0, 1, 1, 0, 1)
        val n = pattern.size
        val gap = u * 0.075f
        val startX = center.x - gap * (n - 1) / 2f
        for (i in 0 until n) {
            val long = pattern[i] == 1
            val amp = 0.6f + 0.4f * sin((t.value - i / n.toFloat()) * TAU)
            val h = u * (if (long) 0.34f else 0.18f) * amp
            val x = startX + i * gap
            drawLine(
                if (long) p.accent else p.accent2, Offset(x, center.y - h / 2), Offset(x, center.y + h / 2),
                u * 0.04f, StrokeCap.Round
            )
        }
        // منحنی موج زیر میله‌ها
        val wavePath = Path()
        var x = center.x - u * 0.38f
        wavePath.moveTo(x, center.y + u * 0.30f)
        while (x <= center.x + u * 0.38f) {
            val y = center.y + u * 0.30f + u * 0.03f * sin(((x - center.x) / u * 3f + t.value) * TAU)
            wavePath.lineTo(x, y)
            x += u * 0.02f
        }
        drawPath(wavePath, p.accent.copy(alpha = 0.45f), style = Stroke(u * 0.012f, cap = StrokeCap.Round))
    }
}

// ───────────────────────── زبان انگلیسی: حباب‌های گفتگو ─────────────────────────

@Composable
private fun LanguageArt(modifier: Modifier, p: ArtPalette) {
    val b = rememberBreath(1600)
    Canvas(modifier.graphicsLayer()) {
        val u = size.minDimension
        glowDisc(p)
        val y1 = -u * 0.03f * b.value
        translate(top = y1) {
            drawRoundRect(p.accent, Offset(center.x - u * 0.36f, center.y - u * 0.30f), Size(u * 0.42f, u * 0.26f), CornerRadius(u * 0.08f))
            val tail = Path().apply {
                moveTo(center.x - u * 0.26f, center.y - u * 0.05f); lineTo(center.x - u * 0.30f, center.y + u * 0.04f); lineTo(center.x - u * 0.18f, center.y - u * 0.05f); close()
            }
            drawPath(tail, p.accent)
            for (i in 0 until 3) drawCircle(p.paper, u * 0.022f, Offset(center.x - u * 0.24f + i * u * 0.09f, center.y - u * 0.17f))
        }
        translate(top = u * 0.03f * b.value) {
            drawRoundRect(p.accent2, Offset(center.x - u * 0.02f, center.y + u * 0.0f), Size(u * 0.38f, u * 0.24f), CornerRadius(u * 0.08f))
            val tail2 = Path().apply {
                moveTo(center.x + u * 0.24f, center.y + u * 0.23f); lineTo(center.x + u * 0.30f, center.y + u * 0.32f); lineTo(center.x + u * 0.14f, center.y + u * 0.23f); close()
            }
            drawPath(tail2, p.accent2)
            drawLine(p.paper, Offset(center.x + u * 0.06f, center.y + u * 0.09f), Offset(center.x + u * 0.28f, center.y + u * 0.09f), u * 0.02f, StrokeCap.Round)
            drawLine(p.paper.copy(alpha = 0.8f), Offset(center.x + u * 0.06f, center.y + u * 0.15f), Offset(center.x + u * 0.20f, center.y + u * 0.15f), u * 0.02f, StrokeCap.Round)
        }
    }
}

// ───────────────────────── عمومی: کلاه فارغ‌التحصیلی با منگولهٔ تاب‌خور ─────────────────────────

@Composable
private fun GraduationArt(modifier: Modifier, p: ArtPalette) {
    val swing = rememberBreath(1400)
    val floatY = rememberBreath(3000)
    Canvas(modifier.graphicsLayer()) {
        val u = size.minDimension
        glowDisc(p)
        translate(top = -u * 0.03f * floatY.value) {
            val cy = center.y - u * 0.04f
            val board = Path().apply {
                moveTo(center.x, cy - u * 0.16f)
                lineTo(center.x + u * 0.38f, cy)
                lineTo(center.x, cy + u * 0.16f)
                lineTo(center.x - u * 0.38f, cy)
                close()
            }
            drawPath(board, Brush.horizontalGradient(listOf(p.accent, p.accent.mix(p.ink, 0.25f))))
            val cap = Path().apply {
                moveTo(center.x - u * 0.22f, cy + u * 0.07f)
                lineTo(center.x - u * 0.22f, cy + u * 0.22f)
                quadraticTo(center.x, cy + u * 0.32f, center.x + u * 0.22f, cy + u * 0.22f)
                lineTo(center.x + u * 0.22f, cy + u * 0.07f)
                lineTo(center.x, cy + u * 0.16f)
                close()
            }
            drawPath(cap, p.accent.mix(p.ink, 0.35f))
            // منگوله
            val angle = -20f + 40f * swing.value
            rotate(angle, Offset(center.x + u * 0.30f, cy + u * 0.02f)) {
                drawLine(p.accent2, Offset(center.x + u * 0.30f, cy + u * 0.02f), Offset(center.x + u * 0.30f, cy + u * 0.26f), u * 0.014f, StrokeCap.Round)
                drawRoundRect(p.accent2, Offset(center.x + u * 0.28f, cy + u * 0.24f), Size(u * 0.04f, u * 0.08f), CornerRadius(u * 0.015f))
            }
            drawCircle(p.accent2, u * 0.025f, Offset(center.x, cy))
        }
    }
}
