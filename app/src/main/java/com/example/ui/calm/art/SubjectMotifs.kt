package com.example.ui.calm.art

import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.cos
import kotlin.math.sin

/*
 * ─────────────────────────────────────────────────────────────────────────────
 *  نقش‌مایه‌های هر درس روی قاب‌های قهرمانی (v7 «فوق‌گرافیکی» — هنر غنی‌تر هر درس)
 * ─────────────────────────────────────────────────────────────────────────────
 *  هر درس یک لایهٔ پس‌زمینهٔ شناور مخصوص خودش دارد که پشت مدال و متن، سفید و بسیار
 *  کم‌رنگ رسم می‌شود (کنتراست متن سفید روی گرادیان دست نمی‌خورد):
 *   ادبیات = قطره‌های مرکب و خط‌های قلم، عربی = حرکت‌های شناور (فتحه/کسره/ضمه/تشدید)،
 *   ریاضی = علامت‌ها و شبکه، تاریخ = ستون‌ها و طومار، جغرافیا = خطوط تراز و نصف‌النهار،
 *   جامعه‌شناسی = شبکهٔ گره‌ها، فلسفه = صورت فلکی، روان‌شناسی = جرقهٔ نورون، اقتصاد = ستون‌ها و سکه،
 *   دینی = ستاره‌های هشت‌پر و هلال، فنون = هجاهای عروضی (∪ و —)، زبان = حباب گفتگو.
 *  همه با DrawScope خالص (تابع‌های غیرترکیبی کوچک تا کامپایلر سبک بماند).
 *  با «کاهش حرکت» یک حالت ایستا می‌ماند (rememberLoop).
 */

/** لایهٔ نقش‌مایهٔ درس؛ مقدار حلقه فقط در مرحلهٔ رسم خوانده می‌شود. */
@Composable
fun SubjectMotifLayer(subjectId: String, modifier: Modifier = Modifier, tint: Color = Color.White) {
    val kind = remember(subjectId) { subjectArtKind(subjectId) }
    val t = rememberLoop(18000, still = 0.3f)
    Canvas(modifier.graphicsLayer()) {
        drawSubjectMotif(kind, t.value, tint)
    }
}

/** نسخهٔ DrawScope تا در هر Canvas دیگری هم بشود استفاده کرد. */
fun DrawScope.drawSubjectMotif(kind: SubjectArtKind, t: Float, tint: Color) {
    val ink = tint.copy(alpha = 0.16f)
    val soft = tint.copy(alpha = 0.09f)
    when (kind) {
        SubjectArtKind.LITERATURE -> motifLiterature(t, ink, soft)
        SubjectArtKind.ARABIC -> motifArabic(t, ink, soft)
        SubjectArtKind.MATH -> motifMath(t, ink, soft)
        SubjectArtKind.HISTORY -> motifHistory(t, ink, soft)
        SubjectArtKind.GEOGRAPHY -> motifGeography(t, ink, soft)
        SubjectArtKind.SOCIOLOGY -> motifNetwork(t, ink, soft)
        SubjectArtKind.PHILOSOPHY -> motifConstellation(t, ink, soft)
        SubjectArtKind.PSYCHOLOGY -> motifNeurons(t, ink, soft)
        SubjectArtKind.ECONOMICS -> motifEconomics(t, ink, soft)
        SubjectArtKind.RELIGION -> motifReligion(t, ink, soft)
        SubjectArtKind.FONOON -> motifMeter(t, ink, soft)
        SubjectArtKind.LANGUAGE -> motifBubbles(t, ink, soft)
        SubjectArtKind.GENERAL -> motifConstellation(t, ink, soft)
    }
}

// ── ابزار: موقعیت‌های ثابت شبه‌تصادفی (بدون تخصیص در هر فریم زیاد) ──
private val SEEDS: List<FloatArray> = run {
    val rnd = java.util.Random(1406)
    List(14) { floatArrayOf(rnd.nextFloat(), rnd.nextFloat(), 0.5f + rnd.nextFloat() * 0.5f, rnd.nextFloat()) }
}

private inline fun DrawScope.eachSeed(t: Float, drift: Float, block: (Offset, Float, Int) -> Unit) {
    SEEDS.forEachIndexed { i, s ->
        val x = size.width * s[0]
        val y = size.height * ((s[1] - t * drift * s[2] + 1f) % 1f)
        block(Offset(x, y), s[2], i)
    }
}

private fun DrawScope.u(): Float = size.minDimension

private fun DrawScope.motifLiterature(t: Float, ink: Color, soft: Color) {
    val w = 1.6f * density
    eachSeed(t, 0.25f) { p, k, i ->
        if (i % 2 == 0) {
            drawCircle(ink, 3f * density * k, p)
            drawCircle(soft, 7f * density * k, p)
        } else {
            val path = Path().apply {
                moveTo(p.x - 14f * density, p.y)
                quadraticTo(p.x, p.y - 8f * density * k, p.x + 14f * density, p.y)
            }
            drawPath(path, ink, style = Stroke(w, cap = StrokeCap.Round))
        }
    }
}

private fun DrawScope.motifArabic(t: Float, ink: Color, soft: Color) {
    val w = 2f * density
    eachSeed(t, 0.2f) { p, k, i ->
        val l = 9f * density * k
        when (i % 4) {
            0 -> drawLine(ink, Offset(p.x - l, p.y + l * 0.35f), Offset(p.x + l, p.y - l * 0.35f), w, StrokeCap.Round) // فتحه/کسره
            1 -> drawCircle(ink, l * 0.45f, p, style = Stroke(w)) // سکون
            2 -> { // ضمه (واو کوچک)
                drawCircle(ink, l * 0.35f, Offset(p.x, p.y - l * 0.2f), style = Stroke(w))
                drawLine(ink, Offset(p.x + l * 0.3f, p.y), Offset(p.x - l * 0.3f, p.y + l * 0.8f), w, StrokeCap.Round)
            }
            else -> { // تشدید
                val path = Path().apply {
                    moveTo(p.x - l, p.y - l * 0.3f)
                    quadraticTo(p.x - l * 0.5f, p.y + l * 0.5f, p.x, p.y - l * 0.3f)
                    quadraticTo(p.x + l * 0.5f, p.y + l * 0.5f, p.x + l, p.y - l * 0.3f)
                }
                drawPath(path, ink, style = Stroke(w, cap = StrokeCap.Round))
            }
        }
        drawCircle(soft, l * 1.4f, p)
    }
}

private fun DrawScope.motifMath(t: Float, ink: Color, soft: Color) {
    val cell = 22f * density
    var x = 0f
    while (x < size.width) { drawLine(soft, Offset(x, 0f), Offset(x, size.height), 0.7f * density); x += cell }
    var y = 0f
    while (y < size.height) { drawLine(soft, Offset(0f, y), Offset(size.width, y), 0.7f * density); y += cell }
    val w = 2f * density
    eachSeed(t, 0.18f) { p, k, i ->
        val l = 7f * density * k
        rotate(t * 90f * (if (i % 2 == 0) 1f else -1f), p) {
            when (i % 4) {
                0 -> { drawLine(ink, Offset(p.x - l, p.y), Offset(p.x + l, p.y), w, StrokeCap.Round); drawLine(ink, Offset(p.x, p.y - l), Offset(p.x, p.y + l), w, StrokeCap.Round) }
                1 -> { drawLine(ink, Offset(p.x - l, p.y - l), Offset(p.x + l, p.y + l), w, StrokeCap.Round); drawLine(ink, Offset(p.x + l, p.y - l), Offset(p.x - l, p.y + l), w, StrokeCap.Round) }
                2 -> { drawLine(ink, Offset(p.x - l, p.y), Offset(p.x + l, p.y), w, StrokeCap.Round); drawCircle(ink, w * 0.7f, Offset(p.x, p.y - l * 0.7f)); drawCircle(ink, w * 0.7f, Offset(p.x, p.y + l * 0.7f)) }
                else -> drawCircle(ink, l, p, style = Stroke(w))
            }
        }
    }
}

private fun DrawScope.motifHistory(t: Float, ink: Color, soft: Color) {
    val base = size.height * 0.96f
    val colW = u() * 0.035f
    var x = size.width * 0.04f
    var i = 0
    while (x < size.width) {
        val h = size.height * (0.18f + 0.10f * ((i * 37) % 5) / 4f)
        drawRect(soft, Offset(x, base - h), Size(colW, h))
        drawRect(ink, Offset(x - colW * 0.3f, base - h - colW * 0.4f), Size(colW * 1.6f, colW * 0.4f))
        x += colW * 4.2f; i++
    }
    eachSeed(t, 0.12f) { p, k, idx ->
        if (idx % 3 == 0) {
            val l = 10f * density * k
            drawRoundRect(ink, Offset(p.x - l, p.y - l * 0.35f), Size(l * 2f, l * 0.7f), CornerRadius(l * 0.35f), style = Stroke(1.6f * density))
        }
    }
}

private fun DrawScope.motifGeography(t: Float, ink: Color, soft: Color) {
    val c = Offset(size.width * 0.18f, size.height * 0.62f)
    for (k in 1..6) {
        val r = u() * 0.09f * k * (1f + 0.04f * sin((t + k * 0.1f) * TAU))
        drawOval(if (k % 2 == 0) ink else soft, Offset(c.x - r * 1.3f, c.y - r * 0.8f), Size(r * 2.6f, r * 1.6f), style = Stroke(1.2f * density))
    }
    for (k in 0 until 5) {
        val x = size.width * (0.55f + k * 0.11f + 0.02f * sin((t + k * 0.2f) * TAU))
        drawLine(soft, Offset(x, 0f), Offset(x - size.width * 0.04f, size.height), 1f * density)
    }
}

private fun DrawScope.motifNetwork(t: Float, ink: Color, soft: Color) {
    val pts = SEEDS.mapIndexed { i, s ->
        Offset(size.width * (s[0] + 0.02f * sin((t + s[3]) * TAU)), size.height * (s[1] + 0.03f * cos((t + s[3]) * TAU)))
    }
    for (i in pts.indices) for (j in i + 1 until pts.size) {
        val d = (pts[i] - pts[j]).getDistance()
        if (d < u() * 0.45f) drawLine(soft, pts[i], pts[j], 1.2f * density)
    }
    pts.forEachIndexed { i, p -> drawCircle(ink, (2.5f + (i % 3)) * density, p) }
}

private fun DrawScope.motifConstellation(t: Float, ink: Color, soft: Color) {
    var prev: Offset? = null
    SEEDS.forEachIndexed { i, s ->
        val p = Offset(size.width * s[0], size.height * s[1])
        val tw = 0.5f + 0.5f * sin((t * 3f + s[3]) * TAU)
        if (prev != null && i % 3 != 0) drawLine(soft, prev!!, p, 1f * density)
        drawCircle(ink.copy(alpha = ink.alpha * (0.5f + tw)), (1.6f + 1.6f * s[2]) * density, p)
        prev = p
    }
}

private fun DrawScope.motifNeurons(t: Float, ink: Color, soft: Color) {
    eachSeed(t, 0.08f) { p, k, i ->
        val r = 10f * density * k
        for (a in 0 until 5) {
            val ang = a * TAU / 5f + i
            drawLine(soft, p, Offset(p.x + r * 1.8f * cos(ang), p.y + r * 1.8f * sin(ang)), 1.2f * density, StrokeCap.Round)
        }
        val spark = 0.5f + 0.5f * sin((t * 4f + i * 0.17f) * TAU)
        drawCircle(ink.copy(alpha = ink.alpha * (0.6f + spark)), r * 0.35f, p)
    }
}

private fun DrawScope.motifEconomics(t: Float, ink: Color, soft: Color) {
    val n = 9
    val bw = size.width / (n * 2f)
    for (i in 0 until n) {
        val grow = 0.35f + 0.5f * (i + 1) / n + 0.05f * sin((t + i * 0.1f) * TAU)
        val h = size.height * 0.45f * grow
        drawRoundRect(soft, Offset(bw * (0.5f + i * 2f), size.height - h), Size(bw, h), CornerRadius(bw * 0.3f))
    }
    eachSeed(t, 0.2f) { p, k, i ->
        if (i % 2 == 0) {
            drawCircle(ink, 6f * density * k, p, style = Stroke(1.6f * density))
            drawLine(ink, Offset(p.x, p.y - 3f * density * k), Offset(p.x, p.y + 3f * density * k), 1.4f * density)
        }
    }
}

private fun DrawScope.motifReligion(t: Float, ink: Color, soft: Color) {
    eachSeed(t, 0.06f) { p, k, i ->
        val r = 9f * density * k
        if (i % 5 == 0) {
            drawCircle(ink, r, p)
            drawArc(soft, -60f, 300f, false, Offset(p.x - r, p.y - r), Size(r * 2, r * 2), style = Stroke(1.4f * density))
        } else {
            rotate(t * 45f + i * 11f, p) {
                drawRect(ink, Offset(p.x - r * 0.6f, p.y - r * 0.6f), Size(r * 1.2f, r * 1.2f), style = Stroke(1.3f * density))
                rotate(45f, p) {
                    drawRect(soft, Offset(p.x - r * 0.6f, p.y - r * 0.6f), Size(r * 1.2f, r * 1.2f), style = Stroke(1.3f * density))
                }
            }
        }
    }
}

private fun DrawScope.motifMeter(t: Float, ink: Color, soft: Color) {
    val rows = 3
    for (row in 0 until rows) {
        val y = size.height * (0.25f + row * 0.28f)
        var x = size.width * 0.04f + ((t * 40f * density + row * 13f) % (28f * density))
        var k = row
        while (x < size.width) {
            val l = 7f * density
            if (k % 3 == 1) {
                drawArc(ink, 0f, 180f, false, Offset(x - l, y - l), Size(l * 2, l * 2), style = Stroke(1.8f * density, cap = StrokeCap.Round))
            } else {
                drawLine(soft, Offset(x - l, y + l * 0.4f), Offset(x + l, y + l * 0.4f), 2f * density, StrokeCap.Round)
            }
            x += 28f * density; k++
        }
    }
}

private fun DrawScope.motifBubbles(t: Float, ink: Color, soft: Color) {
    eachSeed(t, 0.15f) { p, k, i ->
        if (i % 2 == 1) return@eachSeed
        val w = 26f * density * k
        val h = 15f * density * k
        drawRoundRect(soft, Offset(p.x - w / 2, p.y - h / 2), Size(w, h), CornerRadius(h / 2))
        drawRoundRect(ink, Offset(p.x - w / 2, p.y - h / 2), Size(w, h), CornerRadius(h / 2), style = Stroke(1.3f * density))
        for (d in -1..1) drawCircle(ink, 1.4f * density, Offset(p.x + d * w * 0.22f, p.y))
    }
}

/**
 * نوار تزئینی پایان هر بخش خواننده: نقش‌مایهٔ همان درس با رنگ اصلی، محو در دو لبه،
 * و یک ستارهٔ هشت‌پر در میانه. کاملاً تزئینی (بدون معنا برای صفحه‌خوان).
 */
@Composable
fun SectionOrnament(subjectId: String, color: Color, modifier: Modifier = Modifier) {
    val kind = remember(subjectId) { subjectArtKind(subjectId) }
    val t = rememberLoop(20000, still = 0.3f)
    Canvas(modifier.graphicsLayer()) {
        val fade = androidx.compose.ui.graphics.Brush.horizontalGradient(
            0f to Color.Transparent, 0.3f to color.copy(alpha = 0.35f), 0.5f to color.copy(alpha = 0.6f),
            0.7f to color.copy(alpha = 0.35f), 1f to Color.Transparent
        )
        val y = size.height / 2f
        drawLine(fade, Offset(0f, y), Offset(size.width, y), 1.2f * density)
        clipRect {
            drawSubjectMotif(kind, t.value, color.copy(alpha = 0.9f))
        }
        val r = size.height * 0.30f
        rotate(t.value * 90f, center) {
            drawRect(color, Offset(center.x - r * 0.7f, center.y - r * 0.7f), Size(r * 1.4f, r * 1.4f))
            rotate(45f, center) { drawRect(color.copy(alpha = 0.7f), Offset(center.x - r * 0.7f, center.y - r * 0.7f), Size(r * 1.4f, r * 1.4f)) }
        }
    }
}
