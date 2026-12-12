package com.example.ui.wash

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/*
 * پس‌زمینهٔ «موج رنگ»: گرادیان عمودی رنگ درس (bg → bgDeep) + نقش تزئینی برداری کم‌رنگ (کاغذرنگی، نقطه،
 * موج، گره‌چینی هشت‌پر، حلقه، برگ). نقش‌ها فقط در لبه‌ها و نیمهٔ بالایی‌اند تا زیر متن شلوغ نشود؛
 * با drawWithCache یک بار برای هر اندازه ساخته می‌شوند (بدون انیمیشن، هزینهٔ رسم ناچیز).
 */
fun Modifier.washBackground(
    c: WashColors,
    pattern: WashPattern = WashPalette.patternFor(c.key),
    decorate: Boolean = true,
    gradient: Boolean = true
): Modifier =
    this.drawWithCache {
        val brush = Brush.verticalGradient(listOf(c.bg, c.bgDeep))
        val ink = if (c.dark) c.mid.copy(alpha = 0.22f) else c.mid.copy(alpha = 0.20f)
        val soft = if (c.dark) c.mid.copy(alpha = 0.14f) else c.mid.copy(alpha = 0.12f)
        val accent = c.accent.copy(alpha = if (c.dark) 0.30f else 0.34f)
        val w = size.width
        val h = size.height
        val u = (if (w < h) w else h) / 100f // واحد نسبی
        val paths = ArrayList<Triple<Path, Color, Boolean>>() // مسیر، رنگ، پر؟
        fun circle(x: Float, y: Float, r: Float, col: Color, fill: Boolean = true) {
            val p = Path(); p.addOval(androidx.compose.ui.geometry.Rect(Offset(x, y), r)); paths.add(Triple(p, col, fill))
        }
        fun tri(x: Float, y: Float, r: Float, rot: Float, col: Color) {
            val p = Path()
            for (i in 0 until 3) {
                val a = (rot + 120f * i) * PI.toFloat() / 180f
                val px = x + r * cos(a); val py = y + r * sin(a)
                if (i == 0) p.moveTo(px, py) else p.lineTo(px, py)
            }
            p.close(); paths.add(Triple(p, col, true))
        }
        fun star8(x: Float, y: Float, r: Float, col: Color) {
            val p = Path()
            for (i in 0 until 16) {
                val rr = if (i % 2 == 0) r else r * 0.62f
                val a = (i * 22.5f - 90f) * PI.toFloat() / 180f
                val px = x + rr * cos(a); val py = y + rr * sin(a)
                if (i == 0) p.moveTo(px, py) else p.lineTo(px, py)
            }
            p.close(); paths.add(Triple(p, col, false))
        }
        fun leaf(x: Float, y: Float, len: Float, angDeg: Float, col: Color) {
            val a = angDeg * PI.toFloat() / 180f
            val dx = cos(a); val dy = sin(a); val nx = -dy; val ny = dx
            val tx = x + dx * len; val ty = y + dy * len
            val mx = x + dx * len * 0.5f; val my = y + dy * len * 0.5f
            val p = Path()
            p.moveTo(x, y)
            p.quadraticBezierTo(mx + nx * len * 0.38f, my + ny * len * 0.38f, tx, ty)
            p.quadraticBezierTo(mx - nx * len * 0.38f, my - ny * len * 0.38f, x, y)
            p.close(); paths.add(Triple(p, col, true))
        }
        if (decorate) when (pattern) {
            WashPattern.CONFETTI -> {
                circle(w * 0.10f, h * 0.08f, 3.2f * u, ink)
                tri(w * 0.86f, h * 0.06f, 4f * u, -90f, accent)
                circle(w * 0.92f, h * 0.30f, 2.2f * u, ink)
                tri(w * 0.06f, h * 0.36f, 3.4f * u, 30f, soft)
                circle(w * 0.08f, h * 0.70f, 2.6f * u, accent)
                tri(w * 0.92f, h * 0.78f, 3.6f * u, 90f, ink)
                circle(w * 0.85f, h * 0.94f, 3f * u, soft)
            }
            WashPattern.DOTS -> {
                val step = 9f * u
                var yy = step
                while (yy < h * 0.30f) {
                    var xx = step
                    while (xx < w) {
                        val edge = xx < w * 0.22f || xx > w * 0.78f
                        if (edge) circle(xx, yy, 1.1f * u, ink)
                        xx += step
                    }
                    yy += step
                }
                circle(w * 0.9f, h * 0.88f, 6f * u, soft)
            }
            WashPattern.WAVES -> {
                for (k in 0 until 3) {
                    val p = Path()
                    val base = h * (0.06f + 0.05f * k)
                    p.moveTo(0f, base)
                    var xx = 0f
                    while (xx <= w) {
                        p.lineTo(xx, base + sin(xx / (14f * u)) * 2.4f * u)
                        xx += 3f * u
                    }
                    paths.add(Triple(p, if (k == 1) accent else ink, false))
                }
                circle(w * 0.1f, h * 0.9f, 5f * u, soft)
            }
            WashPattern.GIRIH -> {
                star8(w * 0.12f, h * 0.08f, 7f * u, ink)
                star8(w * 0.90f, h * 0.16f, 5f * u, accent)
                star8(w * 0.88f, h * 0.86f, 8f * u, soft)
                star8(w * 0.06f, h * 0.62f, 4f * u, soft)
                circle(w * 0.24f, h * 0.20f, 1.6f * u, ink)
            }
            WashPattern.RINGS -> {
                for (k in 1..4) circle(w * 0.98f, h * 0.02f, k * 9f * u, if (k == 2) accent else ink, fill = false)
                circle(w * 0.06f, h * 0.84f, 3f * u, soft)
            }
            WashPattern.LEAVES -> {
                leaf(w * 0.02f, h * 0.18f, 16f * u, -40f, soft)
                leaf(w * 0.04f, h * 0.20f, 12f * u, 10f, ink)
                leaf(w * 0.98f, h * 0.10f, 14f * u, 200f, soft)
                circle(w * 0.84f, h * 0.05f, 2.4f * u, accent)
                leaf(w * 0.96f, h * 0.92f, 14f * u, 230f, soft)
            }
        }
        val stroke = Stroke(width = 1.6f * u.coerceAtMost(3f), cap = StrokeCap.Round)
        onDrawBehind {
            if (gradient) drawRect(brush = brush, size = Size(w, h))
            for ((p, col, fill) in paths) {
                if (fill) drawPath(p, col) else drawPath(p, col, style = stroke)
            }
        }
    }
