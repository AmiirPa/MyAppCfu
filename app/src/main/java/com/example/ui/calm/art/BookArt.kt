package com.example.ui.calm.art

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.example.data.curriculum.Grade
import com.example.data.curriculum.ZeroLesson
import com.example.data.curriculum.normalizedSubjectId
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/*
 * ─────────────────────────────────────────────────────────────────────────────
 *  هنر جلد کتاب‌ها و درس‌ها (v8 «هویت بصری هر کتاب»)
 * ─────────────────────────────────────────────────────────────────────────────
 *  • هر کتاب (درس × پایه) یک «نقش‌مایه»ی دست‌ساز و معنادار دارد: گره‌چینی و خوشنویسی برای فارسی،
 *    اسلیمی برای عربی، محراب برای دینی، شمسه برای قرآن، نمودار برای ریاضی، وِن و قیاس برای منطق،
 *    کره و خطوط تراز برای جغرافیا، خط زمان و ستون برای تاریخ، عرضه و تقاضا برای اقتصاد و …
 *  • هر پایه (دهم/یازدهم/دوازدهم) ترکیب و رنگ خودش را دارد (مثلاً ریاضی: سهمی ← دنباله ← منحنی نرمال).
 *  • هر درس از نقش‌مایهٔ کتابش و «هش» شناسه/عنوانش یک تصویر یکتا و قطعی می‌گیرد
 *    (ترکیب‌بندی، چرخش، جابه‌جایی رنگ و بذر الگو).
 *  کارایی: همهٔ مسیرها یک بار برای هر اندازه ساخته و در LruCache نگه داشته می‌شوند؛
 *  در هر فریم فقط مسیرهای آماده رسم می‌شوند و هیچ شیئی ساخته نمی‌شود.
 *  مختصات نقش‌مایه‌ها در مربع واحد [۰،۱] است و «قاب» آن‌ها را جابه‌جا/بزرگ/چرخانده/آینه می‌کند (RTL).
 */

/** نقش‌مایهٔ اختصاصی کتاب. */
enum class BookMotif {
    GIRIH, QALAM, AROOZ, ARABESQUE, MIHRAB, ROSETTE, DIALOG, GRAPH, ATOM, LOGIC, COSMOS,
    NEURON, NETWORK, MARKET, TIMELINE, GLOBE, FINGERPRINT, HEALTH, LAMP, BULB, ECO, GEARS,
    SHIELD, PALETTE, HOURGLASS, STARS
}

/** شیوهٔ نمایش هنر: جلد کتاب، قاب پهن کتاب، قاب پهن درس، تصویرک فهرست. */
enum class ArtMode { COVER, HERO, LESSON_HERO, THUMB }

/** مشخصات ثابت و قطعی هنر یک کتاب یا درس (بدون هیچ وابستگی به زمان). */
@Immutable
data class BookArtSpec(
    val motif: BookMotif,
    val c0: Color,
    val c1: Color,
    val c2: Color,
    val ink: Color,
    val variant: Int,
    val seed: Int,
    val composition: Int,
    val rotation: Float
)

// ───────────────────────── پالت و نقش‌مایهٔ هر کتاب ─────────────────────────

private class BasePalette(val c0: Long, val c1: Long, val c2: Long, val ink: Long)

private fun basePalette(subjectId: String, motif: BookMotif): BasePalette = when (subjectId) {
    "farsi" -> BasePalette(0xFF4A0D27, 0xFFBE185D, 0xFFF59EC8, 0xFFFDE68A)
    "negaresh" -> BasePalette(0xFF1E1B4B, 0xFF4338CA, 0xFF9AA5FF, 0xFFFDE68A)
    "fonoon", "arooz" -> BasePalette(0xFF2E1065, 0xFF7C3AED, 0xFFC9B8FF, 0xFFFCD34D)
    "arabic" -> BasePalette(0xFF053F31, 0xFF047857, 0xFF4ADEA5, 0xFFFDE68A)
    "dini" -> BasePalette(0xFF0B1D48, 0xFF1D4ED8, 0xFF38D3EE, 0xFFFDE68A)
    "quran" -> BasePalette(0xFF052E16, 0xFF15803D, 0xFF8EF0AE, 0xFFFACC15)
    "hedyeh" -> BasePalette(0xFF083344, 0xFF0E7490, 0xFF7DEBFA, 0xFFFEF3C7)
    "payam" -> BasePalette(0xFF042F2E, 0xFF0F766E, 0xFF6EEBD8, 0xFFFDE68A)
    "english" -> BasePalette(0xFF172554, 0xFF2563EB, 0xFFFB923C, 0xFFFFEDD5)
    "math" -> BasePalette(0xFF0B1B3F, 0xFF1E40AF, 0xFF38BDF8, 0xFFFDE047)
    "science" -> BasePalette(0xFF14290A, 0xFF4D7C0F, 0xFFB5EE4A, 0xFFF7FEE7)
    "philosophy", "logic" -> if (motif == BookMotif.LOGIC) BasePalette(0xFF111827, 0xFF3730A3, 0xFF60A5FA, 0xFFFBBF24)
        else BasePalette(0xFF120A33, 0xFF4C1D95, 0xFFB39BFF, 0xFFFDE68A)
    "sociology", "social_psych_econ" -> BasePalette(0xFF042F2E, 0xFF0D9488, 0xFF6EEBD8, 0xFFFEF08A)
    "history", "history_geo" -> BasePalette(0xFF3B1D06, 0xFFB45309, 0xFFFBBF24, 0xFFFFF7ED)
    "geography" -> BasePalette(0xFF0C3B5E, 0xFF0E7C86, 0xFFF4A340, 0xFFFFFBEB)
    "psychology" -> BasePalette(0xFF0B2545, 0xFF0891B2, 0xFFE879F9, 0xFFFDF4FF)
    "economics" -> BasePalette(0xFF022C22, 0xFF059669, 0xFFFACC15, 0xFFFEF9C3)
    "social_identity" -> BasePalette(0xFF3F0D12, 0xFFB91C1C, 0xFF818CF8, 0xFFFDE68A)
    "general_humanities" -> BasePalette(0xFF0F3D3E, 0xFF14B8A6, 0xFFFB7185, 0xFFFFE4E6)
    "farhangian" -> BasePalette(0xFF101935, 0xFF1E3A8A, 0xFFD4A017, 0xFFFEF3C7)
    "social_studies" -> BasePalette(0xFF1C3D5A, 0xFF2E7D6B, 0xFFA8DDA0, 0xFFFFF8E1)
    "tafakkor" -> BasePalette(0xFF2A1458, 0xFFDB2777, 0xFFFBBF24, 0xFFFFFBEB)
    "media_environment" -> BasePalette(0xFF052E2B, 0xFF16A34A, 0xFF22D3EE, 0xFFF0FDF4)
    "karfan" -> BasePalette(0xFF1F2937, 0xFF475569, 0xFFF59E0B, 0xFFFDE68A)
    "defa" -> BasePalette(0xFF1A2E05, 0xFF3F6212, 0xFFCA8A04, 0xFFFEF9C3)
    "honar" -> BasePalette(0xFF4A044E, 0xFFC026D3, 0xFFFB923C, 0xFFFFF7ED)
    "study_methods" -> BasePalette(0xFF0F172A, 0xFF0369A1, 0xFF7DD3FC, 0xFFFDE68A)
    else -> BasePalette(0xFF111827, 0xFF4F46E5, 0xFF22D3EE, 0xFFFDE68A)
}

/** نقش‌مایهٔ هر کتاب؛ فلسفهٔ دهم (منطق) با فلسفهٔ ۱ و ۲ فرق دارد. */
fun bookMotifFor(subjectId: String, grade: Grade): BookMotif = when (subjectId) {
    "farsi" -> BookMotif.GIRIH
    "negaresh" -> BookMotif.QALAM
    "fonoon", "arooz" -> BookMotif.AROOZ
    "arabic" -> BookMotif.ARABESQUE
    "dini", "hedyeh", "payam" -> BookMotif.MIHRAB
    "quran" -> BookMotif.ROSETTE
    "english" -> BookMotif.DIALOG
    "math" -> BookMotif.GRAPH
    "science" -> BookMotif.ATOM
    "logic" -> BookMotif.LOGIC
    "philosophy" -> if (grade == Grade.G10) BookMotif.LOGIC else BookMotif.COSMOS
    "sociology", "social_psych_econ" -> BookMotif.NETWORK
    "history", "history_geo" -> BookMotif.TIMELINE
    "geography", "social_studies" -> BookMotif.GLOBE
    "psychology" -> BookMotif.NEURON
    "economics" -> BookMotif.MARKET
    "social_identity" -> BookMotif.FINGERPRINT
    "general_humanities" -> BookMotif.HEALTH
    "farhangian" -> BookMotif.LAMP
    "tafakkor" -> BookMotif.BULB
    "media_environment" -> BookMotif.ECO
    "karfan" -> BookMotif.GEARS
    "defa" -> BookMotif.SHIELD
    "honar" -> BookMotif.PALETTE
    "study_methods" -> BookMotif.HOURGLASS
    else -> BookMotif.STARS
}

/** شمارهٔ ترکیب‌بندی هر پایه: دهم ۰، یازدهم ۱، دوازدهم ۲؛ پایه‌های پایین‌تر چرخشی. */
private fun gradeVariant(grade: Grade): Int = when (grade) {
    Grade.G10 -> 0
    Grade.G11 -> 1
    Grade.G12 -> 2
    else -> grade.ordinal % 3
}

/** جابه‌جایی رنگ (درجهٔ فام، اشباع، روشنی) برای هر پایه تا جلدها خانوادگی ولی متمایز باشند. */
private fun gradeShift(grade: Grade): FloatArray = when (grade) {
    Grade.G10 -> floatArrayOf(0f, 1f, 1f)
    Grade.G11 -> floatArrayOf(16f, 1.04f, 0.96f)
    Grade.G12 -> floatArrayOf(-18f, 1.10f, 0.92f)
    Grade.SUB_ZERO -> floatArrayOf(8f, 0.80f, 1.06f)
    else -> floatArrayOf(22f + grade.ordinal * 3f, 0.86f, 1.06f) // دبستان و متوسطهٔ اول: روشن‌تر و شاداب‌تر
}

private val bookSpecCache = ConcurrentHashMap<String, BookArtSpec>()
private val lessonSpecCache = ConcurrentHashMap<String, BookArtSpec>()

/** هنر اختصاصی یک کتاب (درس × پایه). */
fun bookArtSpec(subjectId: String, grade: Grade): BookArtSpec = bookSpecCache.getOrPut("$subjectId#${grade.name}") {
    val motif = bookMotifFor(subjectId, grade)
    val p = basePalette(subjectId, motif)
    val sh = gradeShift(grade)
    BookArtSpec(
        motif = motif,
        c0 = Color(p.c0).shift(sh[0], sh[1], sh[2]),
        c1 = Color(p.c1).shift(sh[0], sh[1], sh[2]),
        c2 = Color(p.c2).shift(sh[0] * 0.7f, sh[1], 1f),
        ink = Color(p.ink),
        variant = gradeVariant(grade),
        seed = (subjectId.hashCode() * 31 + grade.ordinal * 7919),
        composition = 0,
        rotation = 0f
    )
}

/** هنر یکتای یک درس: نقش‌مایهٔ کتابش + هش شناسه/عنوان/ترتیب. همیشه برای یک درس یکسان است. */
fun lessonArtSpec(lesson: ZeroLesson): BookArtSpec = lessonSpecCache.getOrPut(lesson.id) {
    val subjectId = lesson.normalizedSubjectId()
    val book = bookArtSpec(subjectId, lesson.grade)
    val h = mix32(lesson.id.hashCode() * 31 + lesson.title.hashCode() + lesson.orderIndex * 104729)
    val hue = ((h ushr 3) % 25) - 12f
    val rot = ((h ushr 9) % 41) - 20f
    book.copy(
        c0 = book.c0.shift(hue * 0.6f, 1f, 1f),
        c1 = book.c1.shift(hue, 1f, 1f),
        c2 = book.c2.shift(-hue, 1f, 1f),
        seed = h,
        composition = (h ushr 17) % 4,
        rotation = rot
    )
}

private fun mix32(x0: Int): Int {
    var x = x0
    x = x xor (x ushr 16); x *= 0x7feb352d
    x = x xor (x ushr 15); x *= -0x7b9b4a5d
    x = x xor (x ushr 16)
    return x and 0x7fffffff
}

/** جابه‌جایی HSV خالص کاتلین (بدون وابستگی به android.graphics). */
internal fun Color.shift(hueDeg: Float, satMul: Float, valMul: Float): Color {
    val r = red; val g = green; val b = blue
    val mx = max(r, max(g, b)); val mn = min(r, min(g, b))
    val d = mx - mn
    var h = when {
        d == 0f -> 0f
        mx == r -> 60f * (((g - b) / d) % 6f)
        mx == g -> 60f * (((b - r) / d) + 2f)
        else -> 60f * (((r - g) / d) + 4f)
    }
    if (h < 0f) h += 360f
    val s = if (mx == 0f) 0f else d / mx
    val hh = ((h + hueDeg) % 360f + 360f) % 360f
    return Color.hsv(hh, (s * satMul).coerceIn(0f, 1f), (mx * valMul).coerceIn(0f, 1f), alpha)
}

// ───────────────────────── قلم و قاب (فقط هنگام ساخت مسیر) ─────────────────────────

internal class Rnd(seed: Int) {
    private var s: Long = seed.toLong() * -7046029254386353131L + 0x2545F4914F6CDD1DL
    fun f(): Float {
        s = s * 6364136223846793005L + 1442695040888963407L
        return ((s ushr 40).toInt() and 0xFFFFFF) / 16777216f
    }
    fun r(a: Float, b: Float): Float = a + (b - a) * f()
}

internal class Frame(private val cx: Float, private val cy: Float, val s: Float, rotDeg: Float, private val flip: Boolean) {
    private val c = cos(rotDeg * PI / 180.0).toFloat()
    private val sn = sin(rotDeg * PI / 180.0).toFloat()
    fun x(u: Float, v: Float): Float {
        val dx = (u - 0.5f) * s; val dy = (v - 0.5f) * s
        val rx = dx * c - dy * sn
        return if (flip) cx - rx else cx + rx
    }
    fun y(u: Float, v: Float): Float {
        val dx = (u - 0.5f) * s; val dy = (v - 0.5f) * s
        return cy + dx * sn + dy * c
    }
}

internal class Pen(val p: Path, var f: Frame) {
    fun m(u: Float, v: Float) = p.moveTo(f.x(u, v), f.y(u, v))
    fun l(u: Float, v: Float) = p.lineTo(f.x(u, v), f.y(u, v))
    fun q(u1: Float, v1: Float, u2: Float, v2: Float) = p.quadraticTo(f.x(u1, v1), f.y(u1, v1), f.x(u2, v2), f.y(u2, v2))
    fun c(u1: Float, v1: Float, u2: Float, v2: Float, u3: Float, v3: Float) =
        p.cubicTo(f.x(u1, v1), f.y(u1, v1), f.x(u2, v2), f.y(u2, v2), f.x(u3, v3), f.y(u3, v3))
    fun z() = p.close()
    fun line(u1: Float, v1: Float, u2: Float, v2: Float) { m(u1, v1); l(u2, v2) }
    fun circle(u: Float, v: Float, r: Float) {
        val cx = f.x(u, v); val cy = f.y(u, v); val rr = r * f.s
        p.addOval(Rect(cx - rr, cy - rr, cx + rr, cy + rr))
    }
    /** کمان دایره (زاویه‌ها به درجه؛ ۰ = راست، ۹۰ = پایین). */
    fun arc(u: Float, v: Float, r: Float, startDeg: Float, sweepDeg: Float, seg: Int = 24, move: Boolean = true) =
        ellipseArc(u, v, r, r, 0f, startDeg, sweepDeg, seg, move)
    fun ellipseArc(u: Float, v: Float, rx: Float, ry: Float, rotDeg: Float, startDeg: Float, sweepDeg: Float, seg: Int = 28, move: Boolean = true) {
        val rc = cos(rotDeg * PI / 180.0).toFloat(); val rs = sin(rotDeg * PI / 180.0).toFloat()
        for (i in 0..seg) {
            val a = ((startDeg + sweepDeg * i / seg) * PI / 180.0)
            val ex = rx * cos(a).toFloat(); val ey = ry * sin(a).toFloat()
            val pu = u + ex * rc - ey * rs; val pv = v + ex * rs + ey * rc
            if (i == 0 && move) m(pu, pv) else l(pu, pv)
        }
    }
    fun ellipse(u: Float, v: Float, rx: Float, ry: Float, rotDeg: Float) { ellipseArc(u, v, rx, ry, rotDeg, 0f, 360f, 40); z() }
    fun poly(n: Int, u: Float, v: Float, r: Float, rotDeg: Float) {
        for (i in 0 until n) {
            val a = (rotDeg + 360f * i / n - 90f) * PI / 180.0
            val pu = u + r * cos(a).toFloat(); val pv = v + r * sin(a).toFloat()
            if (i == 0) m(pu, pv) else l(pu, pv)
        }
        z()
    }
    fun star(n: Int, u: Float, v: Float, ro: Float, ri: Float, rotDeg: Float) {
        for (i in 0 until n * 2) {
            val a = (rotDeg + 180f * i / n - 90f) * PI / 180.0
            val r = if (i % 2 == 0) ro else ri
            val pu = u + r * cos(a).toFloat(); val pv = v + r * sin(a).toFloat()
            if (i == 0) m(pu, pv) else l(pu, pv)
        }
        z()
    }
    fun roundRect(u0: Float, v0: Float, u1: Float, v1: Float, r: Float) {
        m(u0 + r, v0); l(u1 - r, v0); q(u1, v0, u1, v0 + r); l(u1, v1 - r); q(u1, v1, u1 - r, v1)
        l(u0 + r, v1); q(u0, v1, u0, v1 - r); l(u0, v0 + r); q(u0, v0, u0 + r, v0); z()
    }
    fun rect(u0: Float, v0: Float, u1: Float, v1: Float) { m(u0, v0); l(u1, v0); l(u1, v1); l(u0, v1); z() }
    /** برگ/گلبرگ از نقطهٔ (u,v) به طول len در جهت angle. */
    fun leaf(u: Float, v: Float, len: Float, width: Float, angleDeg: Float) {
        val a = angleDeg * PI / 180.0
        val dx = cos(a).toFloat(); val dy = sin(a).toFloat()
        val tu = u + dx * len; val tv = v + dy * len
        val mu = u + dx * len * 0.5f; val mv = v + dy * len * 0.5f
        val nx = -dy * width; val ny = dx * width
        m(u, v); q(mu + nx, mv + ny, tu, tv); q(mu - nx, mv - ny, u, v); z()
    }
    fun spiral(u: Float, v: Float, r0: Float, r1: Float, turns: Float, startDeg: Float, seg: Int = 60) {
        for (i in 0..seg) {
            val k = i.toFloat() / seg
            val a = (startDeg + 360f * turns * k) * PI / 180.0
            val r = r0 + (r1 - r0) * k
            val pu = u + r * cos(a).toFloat(); val pv = v + r * sin(a).toFloat()
            if (i == 0) m(pu, pv) else l(pu, pv)
        }
    }
}

/** پنج قلم هم‌قاب: نرم، اصلی، توپُر، تأکید (رنگ طلایی) و «ردّ» حرکت ستارهٔ دنباله‌دار. */
internal class MotifCtx(
    val field: Pen, val fieldFill: Pen,
    val soft: Pen, val main: Pen, val fill: Pen, val acc: Pen, val trail: Pen,
    val rnd: Rnd, val v: Int, val seed: Int
)

private inline fun both(a: Pen, b: Pen, block: (Pen) -> Unit) { block(a); block(b) }

// ───────────────────────── نقش‌مایه‌ها: زمینه (الگوی تکرارشونده) ─────────────────────────

internal fun drawField(motif: BookMotif, f: Pen, ff: Pen, rnd: Rnd, v: Int) {
    when (motif) {
        BookMotif.GIRIH, BookMotif.STARS -> {
            for (gx in 0..4) for (gy in 0..4) {
                f.star(8, gx * 0.25f, gy * 0.25f, 0.06f, 0.03f, 22.5f)
                ff.circle(gx * 0.25f + 0.125f, gy * 0.25f + 0.125f, 0.007f)
            }
        }
        BookMotif.QALAM -> {
            var y = 0.08f
            while (y < 1f) { f.line(0.04f, y, 0.96f, y); y += 0.075f }
            f.line(0.88f, 0f, 0.88f, 1f)
        }
        BookMotif.AROOZ -> {
            var y = 0.1f
            while (y < 1f) {
                var x = 0.08f
                while (x < 0.95f) {
                    if (rnd.f() < 0.5f) f.arc(x, y - 0.012f, 0.024f, 10f, 160f, 10) else f.line(x - 0.024f, y, x + 0.024f, y)
                    x += 0.085f
                }
                y += 0.11f
            }
        }
        BookMotif.ARABESQUE -> repeat(5) {
            val u = rnd.r(0.1f, 0.9f); val vv = rnd.r(0.1f, 0.9f)
            f.spiral(u, vv, 0.008f, 0.07f, 1.6f, rnd.r(0f, 360f), 30)
            ff.leaf(u, vv, 0.05f, 0.015f, rnd.r(0f, 360f))
        }
        BookMotif.MIHRAB, BookMotif.ROSETTE -> {
            for (gx in 0..5) for (gy in 0..5) {
                val off = if (gy % 2 == 0) 0f else 0.1f
                f.star(if (motif == BookMotif.ROSETTE) 6 else 8, gx * 0.2f + off, gy * 0.2f, 0.035f, 0.016f, 22.5f)
            }
        }
        BookMotif.DIALOG -> {
            var y = 0.08f
            while (y < 1f) {
                val len = rnd.r(0.3f, 0.85f)
                f.line(0.06f, y, 0.06f + len, y)
                y += 0.09f
            }
        }
        BookMotif.GRAPH, BookMotif.MARKET -> {
            var t = 0f
            while (t <= 1.0001f) { f.line(t, 0f, t, 1f); f.line(0f, t, 1f, t); t += 0.1f }
        }
        BookMotif.ATOM -> {
            for (gx in 0..4) for (gy in 0..4) {
                val off = if (gy % 2 == 0) 0f else 0.11f
                f.poly(6, gx * 0.22f + off, gy * 0.19f, 0.06f, 0f)
            }
        }
        BookMotif.LOGIC -> {
            for (gx in 0..4) for (gy in 0..4) {
                val u = gx * 0.25f + 0.05f; val vv = gy * 0.25f + 0.05f
                f.rect(u, vv, u + 0.08f, vv + 0.08f)
                f.line(u, vv, u + 0.08f, vv + 0.08f); f.line(u + 0.08f, vv, u, vv + 0.08f)
            }
        }
        BookMotif.COSMOS, BookMotif.NEURON, BookMotif.NETWORK -> {
            var pu = rnd.f(); var pv = rnd.f()
            repeat(12) { i ->
                val nu = rnd.f(); val nv = rnd.f()
                ff.circle(nu, nv, if (i % 3 == 0) 0.012f else 0.007f)
                if (i % 2 == 0 || motif != BookMotif.COSMOS) f.line(pu, pv, nu, nv)
                pu = nu; pv = nv
            }
        }
        BookMotif.TIMELINE -> {
            var x = 0.06f
            while (x < 1f) {
                f.line(x, 0f, x, 1f)
                ff.poly(4, x, 0.92f, 0.012f, 0f)
                x += 0.12f
            }
        }
        BookMotif.GLOBE -> {
            val cu = rnd.r(0.3f, 0.7f); val cv = rnd.r(0.3f, 0.7f); val ph = rnd.r(0f, 6.28f)
            for (k in 1..5) {
                val base = 0.08f * k
                for (i in 0..48) {
                    val a = i / 48.0 * 2 * PI
                    val r = base * (1f + 0.18f * sin(3 * a + ph + k).toFloat())
                    val pu = cu + r * cos(a).toFloat(); val pv = cv + r * sin(a).toFloat()
                    if (i == 0) f.m(pu, pv) else f.l(pu, pv)
                }
                f.z()
            }
        }
        BookMotif.FINGERPRINT -> {
            for (gx in 0..6) for (gy in 0..6) ff.circle(gx / 6f, gy / 6f, if ((gx + gy) % 3 == 0) 0.01f else 0.005f)
        }
        BookMotif.HEALTH -> {
            for (gx in 0..3) for (gy in 0..3) {
                val u = gx * 0.28f + 0.1f; val vv = gy * 0.28f + 0.1f
                f.line(u - 0.025f, vv, u + 0.025f, vv); f.line(u, vv - 0.025f, u, vv + 0.025f)
            }
        }
        BookMotif.LAMP, BookMotif.HOURGLASS -> {
            var y = 0.1f
            while (y < 1f) {
                f.rect(0.08f, y - 0.02f, 0.12f, y + 0.02f)
                f.line(0.16f, y, 0.16f + rnd.r(0.25f, 0.6f), y)
                y += 0.12f
            }
            if (motif == BookMotif.LAMP) repeat(8) { ff.star(4, rnd.r(0.3f, 0.95f), rnd.f(), 0.02f, 0.006f, 0f) }
        }
        BookMotif.BULB -> {
            for (gx in 0..9) for (gy in 0..9) {
                val u = gx * 0.11f; val vv = gy * 0.11f
                if (rnd.f() < 0.5f) f.line(u, vv, u + 0.11f, vv) else f.line(u, vv, u, vv + 0.11f)
            }
        }
        BookMotif.ECO -> {
            var y = 0.1f
            while (y < 1f) {
                for (i in 0..30) {
                    val u = i / 30f
                    val pv = y + 0.02f * sin(u * 12f + y * 9f)
                    if (i == 0) f.m(u, pv) else f.l(u, pv)
                }
                y += 0.13f
            }
        }
        BookMotif.GEARS -> repeat(9) {
            val u = rnd.r(0.05f, 0.9f); val vv = rnd.r(0.05f, 0.9f); val len = rnd.r(0.08f, 0.2f)
            f.m(u, vv); f.l(u + len, vv); f.l(u + len, vv + len * 0.6f)
            ff.circle(u, vv, 0.01f); ff.circle(u + len, vv + len * 0.6f, 0.01f)
        }
        BookMotif.SHIELD -> {
            var y = 0.06f
            while (y < 1f) {
                var x = 0.06f
                while (x < 1f) { f.m(x - 0.04f, y + 0.02f); f.l(x, y - 0.02f); f.l(x + 0.04f, y + 0.02f); x += 0.16f }
                y += 0.14f
            }
        }
        BookMotif.PALETTE -> repeat(6) {
            val u = rnd.r(0.05f, 0.85f); val vv = rnd.r(0.1f, 0.9f)
            f.m(u, vv); f.c(u + 0.05f, vv - 0.08f, u + 0.12f, vv + 0.06f, u + 0.18f, vv - 0.02f)
            ff.circle(rnd.f(), rnd.f(), rnd.r(0.006f, 0.016f))
        }
    }
}

// ───────────────────────── نقش‌مایه‌ها: نشان مرکزی ─────────────────────────

internal fun drawEmblem(motif: BookMotif, m: MotifCtx) {
    val v = m.v
    when (motif) {
        BookMotif.GIRIH -> { // شمسهٔ گره‌چینی + خط قلم نستعلیق
            val n = intArrayOf(8, 10, 12)[v]
            m.main.poly(n / 2, 0.5f, 0.46f, 0.29f, 0f)
            m.main.poly(n / 2, 0.5f, 0.46f, 0.29f, 180f / (n / 2))
            m.main.circle(0.5f, 0.46f, 0.12f)
            m.fill.star(n, 0.5f, 0.46f, 0.1f, 0.05f, 0f)
            both(m.soft, m.trail) { it.circle(0.5f, 0.46f, 0.35f) }
            for (i in 0 until n) {
                val a = (i * 360f / n) * PI / 180.0
                m.fill.circle(0.5f + 0.33f * cos(a).toFloat(), 0.46f + 0.33f * sin(a).toFloat(), 0.012f)
            }
            m.acc.m(0.2f, 0.86f); m.acc.c(0.38f, 0.74f, 0.56f, 0.98f, 0.82f, 0.82f)
            m.fill.poly(4, 0.66f, 0.76f, 0.02f, 0f)
        }
        BookMotif.QALAM -> { // قلم نی و پیچش مرکب
            m.main.m(0.32f, 0.72f); m.main.l(0.66f, 0.24f); m.main.l(0.74f, 0.30f); m.main.l(0.40f, 0.78f); m.main.z()
            m.fill.m(0.32f, 0.72f); m.fill.l(0.27f, 0.83f); m.fill.l(0.40f, 0.78f); m.fill.z()
            m.main.line(0.29f, 0.78f, 0.35f, 0.76f)
            both(m.acc, m.trail) { it.m(0.16f, 0.6f); it.c(0.3f, 0.36f, 0.52f, 0.98f, 0.86f, 0.56f) }
            m.fill.circle(0.22f, 0.88f, 0.022f); m.fill.circle(0.3f, 0.91f, 0.012f)
            if (v >= 1) { m.soft.m(0.14f, 0.4f); m.soft.c(0.3f, 0.24f, 0.46f, 0.5f, 0.6f, 0.34f) }
            if (v == 2) repeat(5) { m.fill.circle(0.6f + it * 0.05f, 0.88f - it * 0.02f, 0.008f) }
        }
        BookMotif.AROOZ -> { // دو مصراع، نشانه‌های هجا و موج وزن
            m.main.line(0.16f, 0.34f, 0.44f, 0.34f); m.main.line(0.56f, 0.34f, 0.84f, 0.34f)
            m.main.line(0.16f, 0.6f, 0.44f, 0.6f); m.main.line(0.56f, 0.6f, 0.84f, 0.6f)
            var x = 0.2f
            var i = 0
            while (x < 0.84f) {
                if (x in 0.44f..0.56f) { x += 0.06f; continue }
                if ((i + v) % 3 == 0) m.acc.arc(x, 0.25f, 0.022f, 10f, 160f, 10) else m.acc.line(x - 0.022f, 0.27f, x + 0.022f, 0.27f)
                x += 0.07f; i++
            }
            val k = intArrayOf(6, 8, 10)[v]
            for (j in 0 until k) m.fill.leaf(0.5f, 0.47f, 0.1f, 0.03f, j * 360f / k)
            m.main.circle(0.5f, 0.47f, 0.025f)
            val freq = 3f + v
            both(m.acc, m.trail) { p ->
                for (j in 0..40) {
                    val u = 0.14f + 0.72f * j / 40f
                    val pv = 0.8f + 0.05f * sin(j / 40f * freq * 2f * PI.toFloat())
                    if (j == 0) p.m(u, pv) else p.l(u, pv)
                }
            }
        }
        BookMotif.ARABESQUE -> { // اسلیمی پیچان با برگ‌ها و حرکت‌های عربی
            val turns = 2f + v * 0.35f
            both(m.main, m.trail) { it.spiral(0.5f, 0.5f, 0.02f, 0.32f, turns, 30f * v, 90) }
            for (j in 0..90 step 12) {
                val k = j / 90f
                val a = (30f * v + 360f * turns * k)
                val r = 0.02f + 0.30f * k
                val rad = a * PI / 180.0
                m.fill.leaf(0.5f + r * cos(rad).toFloat(), 0.5f + r * sin(rad).toFloat(), 0.04f + 0.03f * k, 0.014f, a + 60f)
            }
            m.soft.spiral(0.5f, 0.5f, 0.05f, 0.4f, 1.2f, 200f, 50)
            m.acc.line(0.66f, 0.18f, 0.8f, 0.13f)
            m.acc.circle(0.2f, 0.2f, 0.022f)
            m.acc.m(0.7f, 0.84f); m.acc.q(0.74f, 0.9f, 0.78f, 0.84f); m.acc.q(0.82f, 0.9f, 0.86f, 0.84f)
        }
        BookMotif.MIHRAB -> { // محراب تیزه‌دار، مقرنس و قندیل
            both(m.main, m.trail) { p ->
                p.m(0.24f, 0.88f); p.l(0.24f, 0.46f); p.q(0.24f, 0.22f, 0.5f, 0.12f); p.q(0.76f, 0.22f, 0.76f, 0.46f); p.l(0.76f, 0.88f)
            }
            m.main.m(0.32f, 0.88f); m.main.l(0.32f, 0.5f); m.main.q(0.32f, 0.32f, 0.5f, 0.22f); m.main.q(0.68f, 0.32f, 0.68f, 0.5f); m.main.l(0.68f, 0.88f)
            m.main.line(0.16f, 0.88f, 0.84f, 0.88f)
            var x = 0.36f
            while (x < 0.66f) { m.soft.arc(x + 0.03f, 0.55f, 0.03f, 180f, 180f, 10); x += 0.06f }
            m.main.line(0.5f, 0.22f, 0.5f, 0.38f)
            m.fill.circle(0.5f, 0.44f, 0.05f)
            m.acc.star(8, 0.5f, 0.44f, 0.035f, 0.018f, 22.5f)
            when (v) {
                1 -> m.acc.arc(0.5f, 0.06f, 0.035f, 120f, 280f, 16)
                2 -> { m.acc.line(0.5f, 0.12f, 0.5f, 0.03f); m.fill.circle(0.5f, 0.05f, 0.016f); m.soft.poly(8, 0.5f, 0.72f, 0.1f, 22.5f) }
                else -> m.soft.star(8, 0.5f, 0.72f, 0.09f, 0.05f, 22.5f)
            }
        }
        BookMotif.ROSETTE -> { // شمسهٔ تذهیب
            val n = intArrayOf(12, 16, 20)[v]
            both(m.soft, m.trail) { it.circle(0.5f, 0.5f, 0.38f) }
            m.soft.circle(0.5f, 0.5f, 0.34f)
            for (j in 0 until n) m.main.leaf(0.5f, 0.5f, 0.32f, 0.045f, j * 360f / n)
            m.fill.star(12, 0.5f, 0.5f, 0.16f, 0.09f, 0f)
            m.acc.circle(0.5f, 0.5f, 0.2f)
            m.fill.circle(0.5f, 0.5f, 0.06f)
            for (j in 0 until n) {
                val a = (j + 0.5f) * 360f / n * PI / 180.0
                m.fill.circle(0.5f + 0.36f * cos(a).toFloat(), 0.5f + 0.36f * sin(a).toFloat(), 0.01f)
            }
        }
        BookMotif.DIALOG -> { // دو حباب گفتگو و امواج صدا
            both(m.main, m.trail) { p -> p.roundRect(0.16f, 0.2f, 0.62f, 0.5f, 0.07f) }
            m.main.m(0.28f, 0.5f); m.main.l(0.24f, 0.62f); m.main.l(0.38f, 0.5f)
            m.soft.line(0.24f, 0.3f, 0.54f, 0.3f); m.soft.line(0.24f, 0.36f, 0.48f, 0.36f); m.soft.line(0.24f, 0.42f, 0.52f, 0.42f)
            m.fill.roundRect(0.40f, 0.52f, 0.84f, 0.78f, 0.07f)
            m.main.roundRect(0.40f, 0.52f, 0.84f, 0.78f, 0.07f)
            m.main.m(0.72f, 0.78f); m.main.l(0.80f, 0.88f); m.main.l(0.64f, 0.78f)
            repeat(3) { m.fill.circle(0.53f + it * 0.09f, 0.65f, 0.02f) }
            for (k in 1..(2 + v)) m.acc.arc(0.84f, 0.28f, 0.03f * k + 0.01f, -60f, 120f, 10)
        }
        BookMotif.GRAPH -> { // محورها + سهمی / دنباله / منحنی نرمال
            m.main.line(0.16f, 0.84f, 0.88f, 0.84f); m.main.line(0.16f, 0.84f, 0.16f, 0.12f)
            m.main.m(0.85f, 0.82f); m.main.l(0.89f, 0.84f); m.main.l(0.85f, 0.86f)
            m.main.m(0.14f, 0.15f); m.main.l(0.16f, 0.11f); m.main.l(0.18f, 0.15f)
            when (v) {
                0 -> {
                    both(m.acc, m.trail) { p ->
                        for (j in 0..40) { val x = j / 40f; val u = 0.2f + 0.64f * x; val pv = 0.8f - 0.6f * (1f - (2f * x - 1f) * (2f * x - 1f)); if (j == 0) p.m(u, pv) else p.l(u, pv) }
                    }
                    m.soft.line(0.18f, 0.78f, 0.86f, 0.3f)
                    m.fill.circle(0.52f, 0.2f, 0.018f)
                }
                1 -> {
                    both(m.acc, m.trail) { p ->
                        for (j in 0..40) { val x = j / 40f; val u = 0.2f + 0.64f * x; val pv = 0.8f - 0.62f * (x * x * x); if (j == 0) p.m(u, pv) else p.l(u, pv) }
                    }
                    for (j in 0..7) { val x = j / 7f; m.fill.circle(0.2f + 0.64f * x, 0.8f - 0.62f * (x * x * x), 0.016f) }
                }
                else -> {
                    for (j in 0..6) {
                        val x = (j - 3) / 3f
                        val h = 0.55f * kotlin.math.exp(-x * x * 1.6f)
                        val u = 0.22f + j * 0.088f
                        m.fill.rect(u, 0.82f - h, u + 0.07f, 0.82f)
                    }
                    both(m.acc, m.trail) { p ->
                        for (j in 0..40) { val x = (j / 40f) * 2f - 1f; val u = 0.2f + 0.64f * (j / 40f); val pv = 0.82f - 0.6f * kotlin.math.exp(-x * x * 4.2f); if (j == 0) p.m(u, pv) else p.l(u, pv) }
                    }
                }
            }
        }
        BookMotif.ATOM -> {
            for (k in 0..2) m.main.ellipse(0.5f, 0.5f, 0.36f, 0.12f, k * 60f + v * 15f)
            m.trail.ellipse(0.5f, 0.5f, 0.36f, 0.12f, v * 15f)
            m.fill.circle(0.5f, 0.5f, 0.06f); m.acc.circle(0.5f, 0.5f, 0.09f)
            for (k in 0..2) {
                val a = (k * 60f + v * 15f) * PI / 180.0
                m.fill.circle(0.5f + 0.36f * cos(a).toFloat(), 0.5f + 0.36f * sin(a).toFloat(), 0.02f)
            }
        }
        BookMotif.LOGIC -> { // سه دایرهٔ وِن، مثلث قیاس و نشان «پس»
            m.main.circle(0.4f, 0.42f, 0.19f); m.main.circle(0.6f, 0.42f, 0.19f); m.main.circle(0.5f, 0.6f, 0.19f)
            m.trail.circle(0.5f, 0.6f, 0.19f)
            m.acc.m(0.4f, 0.42f); m.acc.l(0.6f, 0.42f); m.acc.l(0.5f, 0.6f); m.acc.z()
            m.fill.circle(0.4f, 0.42f, 0.016f); m.fill.circle(0.6f, 0.42f, 0.016f); m.fill.circle(0.5f, 0.6f, 0.016f)
            m.fill.circle(0.5f, 0.49f, 0.03f)
            m.fill.circle(0.47f, 0.9f, 0.013f); m.fill.circle(0.53f, 0.9f, 0.013f); m.fill.circle(0.5f, 0.85f, 0.013f)
        }
        BookMotif.COSMOS -> { // مدارها و خورشید حقیقت (هستی‌شناسی)
            val rings = if (v == 2) floatArrayOf(0.14f, 0.22f, 0.3f, 0.38f) else floatArrayOf(0.16f, 0.26f, 0.36f)
            rings.forEach { m.main.circle(0.5f, 0.5f, it) }
            m.trail.circle(0.5f, 0.5f, rings[1])
            m.fill.circle(0.5f, 0.5f, 0.07f)
            val rays = if (v == 2) 16 else 12
            for (j in 0 until rays) {
                val a = j * 360f / rays * PI / 180.0
                m.acc.line(0.5f + 0.09f * cos(a).toFloat(), 0.5f + 0.09f * sin(a).toFloat(), 0.5f + 0.12f * cos(a).toFloat(), 0.5f + 0.12f * sin(a).toFloat())
            }
            rings.forEachIndexed { i, r ->
                val a = (m.rnd.r(0f, 360f) + i * 70f) * PI / 180.0
                m.fill.circle(0.5f + r * cos(a).toFloat(), 0.5f + r * sin(a).toFloat(), 0.018f + i * 0.004f)
            }
        }
        BookMotif.NEURON -> { // نورون با دندریت‌ها و آکسون
            m.fill.circle(0.4f, 0.42f, 0.07f); m.main.circle(0.4f, 0.42f, 0.095f)
            for (j in 0 until 6) {
                val a = (j * 60f + 20f * v + 200f) * PI / 180.0
                val ex = 0.4f + 0.22f * cos(a).toFloat(); val ey = 0.42f + 0.22f * sin(a).toFloat()
                m.main.line(0.4f + 0.095f * cos(a).toFloat(), 0.42f + 0.095f * sin(a).toFloat(), ex, ey)
                for (s in -1..1 step 2) {
                    val b = a + s * 0.5
                    m.soft.line(ex, ey, ex + 0.07f * cos(b).toFloat(), ey + 0.07f * sin(b).toFloat())
                }
                m.fill.circle(ex, ey, 0.01f)
            }
            both(m.acc, m.trail) { it.m(0.47f, 0.49f); it.c(0.7f, 0.45f, 0.58f, 0.86f, 0.86f, 0.84f) }
            for (s in 0..2) m.acc.line(0.86f, 0.84f, 0.86f + 0.05f * cos(s - 1.0).toFloat(), 0.84f + 0.05f * sin(s - 1.0).toFloat())
        }
        BookMotif.NETWORK -> { // حلقهٔ انسان‌ها و پیوندهای اجتماعی
            val n = 5 + v
            both(m.soft, m.trail) { it.circle(0.5f, 0.5f, 0.3f) }
            m.fill.circle(0.5f, 0.5f, 0.055f); m.acc.circle(0.5f, 0.5f, 0.08f)
            for (j in 0 until n) {
                val a = (j * 360f / n - 90f) * PI / 180.0
                val pu = 0.5f + 0.3f * cos(a).toFloat(); val pv = 0.5f + 0.3f * sin(a).toFloat()
                m.main.circle(pu, pv - 0.03f, 0.035f)
                m.main.arc(pu, pv + 0.05f, 0.05f, 200f, 140f, 12)
                m.soft.line(0.5f, 0.5f, pu, pv)
                val b = ((j + 2) * 360f / n - 90f) * PI / 180.0
                m.soft.line(pu, pv, 0.5f + 0.3f * cos(b).toFloat(), 0.5f + 0.3f * sin(b).toFloat())
            }
        }
        BookMotif.MARKET -> { // عرضه و تقاضا، نقطهٔ تعادل، سکه‌ها
            for (j in 0..3) { val u = 0.24f + j * 0.15f; val h = 0.12f + j * 0.08f; m.fill.rect(u, 0.84f - h, u + 0.09f, 0.84f) }
            m.main.line(0.16f, 0.86f, 0.88f, 0.86f); m.main.line(0.16f, 0.86f, 0.16f, 0.14f)
            both(m.acc, m.trail) { it.line(0.22f, 0.22f, 0.84f, 0.78f) }
            m.main.line(0.22f, 0.78f, 0.84f, 0.22f)
            m.soft.line(0.53f, 0.5f, 0.53f, 0.86f); m.soft.line(0.16f, 0.5f, 0.53f, 0.5f)
            m.fill.circle(0.53f, 0.5f, 0.025f)
            when (v) {
                1 -> for (k in 0..3) m.acc.ellipse(0.78f, 0.8f - k * 0.035f, 0.06f, 0.02f, 0f)
                2 -> { m.acc.m(0.62f, 0.3f); m.acc.l(0.8f, 0.14f); m.acc.m(0.72f, 0.14f); m.acc.l(0.8f, 0.14f); m.acc.l(0.8f, 0.22f) }
                else -> { m.acc.circle(0.8f, 0.78f, 0.05f); m.acc.circle(0.8f, 0.78f, 0.03f) }
            }
        }
        BookMotif.TIMELINE -> { // خط زمان + بنای هر دوره
            both(m.main, m.trail) { it.line(0.1f, 0.82f, 0.9f, 0.82f) }
            for (j in 0..3) m.fill.circle(0.2f + j * 0.2f, 0.82f, 0.018f)
            m.acc.circle(0.2f + v * 0.2f + 0.2f, 0.82f, 0.034f)
            when (v) {
                0 -> { // ستون‌های تخت جمشید
                    m.main.line(0.26f, 0.7f, 0.74f, 0.7f)
                    m.main.rect(0.26f, 0.28f, 0.74f, 0.34f)
                    for (j in 0..3) {
                        val x = 0.33f + j * 0.113f
                        m.main.line(x, 0.7f, x, 0.36f)
                        m.fill.circle(x - 0.025f, 0.36f, 0.012f); m.fill.circle(x + 0.025f, 0.36f, 0.012f)
                    }
                    m.soft.line(0.22f, 0.74f, 0.78f, 0.74f)
                }
                1 -> { // گنبد و طاق‌های دورهٔ اسلامی
                    m.main.m(0.3f, 0.48f); m.main.q(0.3f, 0.22f, 0.5f, 0.18f); m.main.q(0.7f, 0.22f, 0.7f, 0.48f)
                    m.main.rect(0.28f, 0.48f, 0.72f, 0.72f)
                    for (j in 0..2) m.soft.arc(0.36f + j * 0.14f, 0.62f, 0.05f, 180f, 180f, 10)
                    m.main.line(0.2f, 0.72f, 0.2f, 0.3f); m.main.line(0.8f, 0.72f, 0.8f, 0.3f)
                    m.acc.line(0.5f, 0.18f, 0.5f, 0.1f); m.fill.circle(0.5f, 0.1f, 0.014f)
                }
                else -> { // برج ساعت دوران معاصر
                    m.main.rect(0.44f, 0.24f, 0.56f, 0.72f)
                    m.main.circle(0.5f, 0.33f, 0.04f)
                    m.acc.line(0.5f, 0.33f, 0.5f, 0.3f); m.acc.line(0.5f, 0.33f, 0.525f, 0.34f)
                    m.main.rect(0.26f, 0.5f, 0.4f, 0.72f); m.main.rect(0.6f, 0.44f, 0.76f, 0.72f)
                    m.main.line(0.5f, 0.24f, 0.5f, 0.14f); m.fill.m(0.5f, 0.14f); m.fill.l(0.58f, 0.165f); m.fill.l(0.5f, 0.19f); m.fill.z()
                }
            }
        }
        BookMotif.GLOBE -> { // کره، نصف‌النهارها، قاره و مسیر پرواز
            m.main.circle(0.5f, 0.5f, 0.3f)
            m.main.ellipse(0.5f, 0.5f, 0.11f, 0.3f, 0f); m.main.ellipse(0.5f, 0.5f, 0.21f, 0.3f, 0f)
            for (k in -2..2) {
                val d = k * 0.1f
                val half = sqrt((0.09f - d * d).coerceAtLeast(0f))
                m.soft.line(0.5f - half, 0.5f + d, 0.5f + half, 0.5f + d)
            }
            val ph = m.rnd.r(0f, 6.28f)
            for (i in 0..36) {
                val a = i / 36.0 * 2 * PI
                val r = 0.1f * (1f + 0.3f * sin(3 * a + ph).toFloat())
                val pu = 0.45f + r * cos(a).toFloat(); val pv = 0.45f + r * sin(a).toFloat()
                if (i == 0) m.fill.m(pu, pv) else m.fill.l(pu, pv)
            }
            m.fill.z()
            both(m.acc, m.trail) { it.m(0.14f, 0.7f); it.q(0.48f, 0.02f, 0.86f, 0.38f) }
            if (v == 2) { m.acc.star(4, 0.84f, 0.84f, 0.07f, 0.02f, 0f); m.soft.circle(0.84f, 0.84f, 0.05f) }
            if (v == 1) m.soft.ellipse(0.5f, 0.5f, 0.42f, 0.1f, -20f)
        }
        BookMotif.FINGERPRINT -> { // اثر انگشت = هویت
            for (k in 1..7) m.main.ellipseArc(0.5f, 0.52f, 0.035f * k, 0.045f * k, 0f, 180f + k * 4f, 200f - k * 6f, 24)
            both(m.acc, m.trail) { it.ellipseArc(0.5f, 0.52f, 0.3f, 0.37f, 0f, 160f, 220f, 32) }
            m.fill.circle(0.5f, 0.52f, 0.02f)
            if (v >= 1) m.soft.ellipseArc(0.5f, 0.52f, 0.34f, 0.42f, 0f, 30f, 120f, 20)
        }
        BookMotif.HEALTH -> { // قلب و نوار قلب
            val heart: (Pen) -> Unit = { p ->
                p.m(0.5f, 0.78f); p.c(0.14f, 0.56f, 0.22f, 0.18f, 0.5f, 0.34f); p.c(0.78f, 0.18f, 0.86f, 0.56f, 0.5f, 0.78f); p.z()
            }
            heart(m.main); heart(m.fill)
            both(m.acc, m.trail) { p ->
                p.m(0.1f, 0.52f); p.l(0.34f, 0.52f); p.l(0.4f, 0.4f); p.l(0.46f, 0.66f); p.l(0.52f, 0.28f); p.l(0.58f, 0.56f); p.l(0.62f, 0.52f); p.l(0.9f, 0.52f)
            }
            if (v >= 1) m.fill.leaf(0.74f, 0.2f, 0.12f, 0.035f, -45f)
        }
        BookMotif.LAMP -> { // کتاب گشوده و چراغ دانش
            m.main.m(0.2f, 0.74f); m.main.q(0.35f, 0.66f, 0.5f, 0.74f); m.main.q(0.65f, 0.66f, 0.8f, 0.74f)
            m.main.l(0.8f, 0.84f); m.main.q(0.65f, 0.76f, 0.5f, 0.84f); m.main.q(0.35f, 0.76f, 0.2f, 0.84f); m.main.z()
            m.main.line(0.5f, 0.74f, 0.5f, 0.84f)
            m.main.m(0.36f, 0.62f); m.main.q(0.5f, 0.7f, 0.64f, 0.62f); m.main.q(0.6f, 0.54f, 0.5f, 0.54f); m.main.q(0.4f, 0.54f, 0.36f, 0.62f)
            m.main.line(0.64f, 0.6f, 0.72f, 0.56f)
            m.fill.m(0.5f, 0.52f); m.fill.q(0.44f, 0.44f, 0.5f, 0.3f); m.fill.q(0.56f, 0.44f, 0.5f, 0.52f); m.fill.z()
            for (j in 0..8) {
                val a = (-160f + j * 17.5f) * PI / 180.0
                m.acc.line(0.5f + 0.17f * cos(a).toFloat(), 0.42f + 0.17f * sin(a).toFloat(), 0.5f + 0.24f * cos(a).toFloat(), 0.42f + 0.24f * sin(a).toFloat())
            }
            m.trail.arc(0.5f, 0.42f, 0.28f, -170f, 160f, 24)
        }
        BookMotif.BULB -> { // لامپ ایده
            both(m.main, m.trail) { p ->
                p.arc(0.5f, 0.42f, 0.2f, 130f, 280f, 32)
                p.l(0.58f, 0.7f); p.l(0.42f, 0.7f); p.z()
            }
            m.main.line(0.42f, 0.74f, 0.58f, 0.74f); m.main.line(0.44f, 0.78f, 0.56f, 0.78f)
            m.fill.circle(0.5f, 0.42f, 0.12f)
            m.acc.m(0.44f, 0.58f); m.acc.l(0.47f, 0.46f); m.acc.l(0.5f, 0.56f); m.acc.l(0.53f, 0.46f); m.acc.l(0.56f, 0.58f)
            for (j in 0..6) {
                val a = (-180f + j * 30f) * PI / 180.0
                m.acc.line(0.5f + 0.25f * cos(a).toFloat(), 0.42f + 0.25f * sin(a).toFloat(), 0.5f + 0.31f * cos(a).toFloat(), 0.42f + 0.31f * sin(a).toFloat())
            }
        }
        BookMotif.ECO -> { // برگ، موج و امواج رسانه
            both(m.main, m.trail) { p -> p.m(0.28f, 0.76f); p.q(0.22f, 0.28f, 0.74f, 0.22f); p.q(0.8f, 0.68f, 0.28f, 0.76f) }
            m.fill.m(0.28f, 0.76f); m.fill.q(0.22f, 0.28f, 0.74f, 0.22f); m.fill.q(0.8f, 0.68f, 0.28f, 0.76f); m.fill.z()
            m.main.line(0.28f, 0.76f, 0.66f, 0.32f)
            for (j in 1..3) { val t = j / 4f; val u = 0.28f + 0.38f * t; val pv = 0.76f - 0.44f * t; m.soft.line(u, pv, u - 0.08f, pv - 0.1f); m.soft.line(u, pv, u + 0.1f, pv + 0.06f) }
            for (k in 1..(2 + v)) m.acc.arc(0.78f, 0.74f, 0.035f * k, -150f, 120f, 10)
            m.fill.circle(0.78f, 0.74f, 0.015f)
        }
        BookMotif.GEARS -> { // چرخ‌دنده‌های کار و فناوری
            gear(m.main, 0.42f, 0.46f, 0.2f, 0.16f, 10 + v * 2)
            m.main.circle(0.42f, 0.46f, 0.06f); m.fill.circle(0.42f, 0.46f, 0.04f)
            gear(m.acc, 0.7f, 0.7f, 0.12f, 0.095f, 8)
            m.fill.circle(0.7f, 0.7f, 0.03f)
            m.trail.circle(0.42f, 0.46f, 0.24f)
        }
        BookMotif.SHIELD -> { // سپر، ستاره و شاخهٔ زیتون
            val shield: (Pen) -> Unit = { p ->
                p.m(0.5f, 0.18f); p.q(0.66f, 0.26f, 0.76f, 0.24f); p.l(0.76f, 0.48f); p.q(0.74f, 0.72f, 0.5f, 0.84f)
                p.q(0.26f, 0.72f, 0.24f, 0.48f); p.l(0.24f, 0.24f); p.q(0.34f, 0.26f, 0.5f, 0.18f); p.z()
            }
            shield(m.main); shield(m.fill); shield(m.trail)
            m.acc.star(5, 0.5f, 0.48f, 0.09f, 0.038f, 0f)
            for (j in 0..5) {
                val a1 = (110f + j * 16f) * PI / 180.0
                val a2 = (70f - j * 16f) * PI / 180.0
                m.fill.leaf(0.5f + 0.38f * cos(a1).toFloat(), 0.5f + 0.38f * sin(a1).toFloat(), 0.06f, 0.018f, 110f + j * 16f - 100f)
                m.fill.leaf(0.5f + 0.38f * cos(a2).toFloat(), 0.5f + 0.38f * sin(a2).toFloat(), 0.06f, 0.018f, 70f - j * 16f + 100f)
            }
        }
        BookMotif.PALETTE -> { // پالت نقاشی و ردّ قلم‌مو
            m.main.m(0.22f, 0.5f); m.main.c(0.22f, 0.24f, 0.7f, 0.16f, 0.8f, 0.4f); m.main.c(0.86f, 0.56f, 0.66f, 0.56f, 0.66f, 0.66f)
            m.main.c(0.66f, 0.8f, 0.4f, 0.84f, 0.3f, 0.74f); m.main.c(0.22f, 0.66f, 0.22f, 0.58f, 0.22f, 0.5f); m.main.z()
            m.main.circle(0.58f, 0.62f, 0.04f)
            m.fill.circle(0.36f, 0.4f, 0.035f); m.fill.circle(0.48f, 0.32f, 0.035f); m.fill.circle(0.62f, 0.32f, 0.035f); m.fill.circle(0.34f, 0.58f, 0.035f)
            m.acc.circle(0.48f, 0.32f, 0.05f)
            both(m.acc, m.trail) { it.m(0.12f, 0.88f); it.c(0.4f, 0.72f, 0.6f, 0.98f, 0.9f, 0.82f) }
        }
        BookMotif.HOURGLASS -> { // ساعت شنی و حلقهٔ زمان
            m.main.m(0.38f, 0.24f); m.main.l(0.62f, 0.24f); m.main.l(0.52f, 0.5f); m.main.l(0.62f, 0.76f); m.main.l(0.38f, 0.76f); m.main.l(0.48f, 0.5f); m.main.z()
            m.main.line(0.34f, 0.22f, 0.66f, 0.22f); m.main.line(0.34f, 0.78f, 0.66f, 0.78f)
            m.fill.m(0.41f, 0.74f); m.fill.l(0.59f, 0.74f); m.fill.l(0.5f, 0.62f); m.fill.z()
            m.fill.m(0.42f, 0.3f); m.fill.l(0.58f, 0.3f); m.fill.l(0.5f, 0.44f); m.fill.z()
            both(m.acc, m.trail) { it.arc(0.5f, 0.5f, 0.38f, -90f, 300f, 40) }
            for (j in 0 until 12) {
                val a = j * 30f * PI / 180.0
                m.soft.line(0.5f + 0.42f * cos(a).toFloat(), 0.5f + 0.42f * sin(a).toFloat(), 0.5f + 0.45f * cos(a).toFloat(), 0.5f + 0.45f * sin(a).toFloat())
            }
        }
        BookMotif.STARS -> {
            m.main.star(8, 0.5f, 0.5f, 0.3f, 0.14f, 0f)
            both(m.soft, m.trail) { it.circle(0.5f, 0.5f, 0.36f) }
            m.fill.circle(0.5f, 0.5f, 0.06f)
            m.acc.star(4, 0.78f, 0.22f, 0.05f, 0.015f, 0f)
        }
    }
}

private fun gear(p: Pen, u: Float, v: Float, ro: Float, ri: Float, teeth: Int) {
    val n = teeth * 4
    for (i in 0 until n) {
        val a = (i * 360f / n) * PI / 180.0
        val r = if (i % 4 < 2) ro else ri
        val pu = u + r * cos(a).toFloat(); val pv = v + r * sin(a).toFloat()
        if (i == 0) p.m(pu, pv) else p.l(pu, pv)
    }
    p.z()
}

// ───────────────────────── ساخت و کش هنر برای یک اندازه ─────────────────────────

/** همهٔ چیزهایی که برای رسم لازم است؛ یک بار برای هر (مشخصات، حالت، اندازه، جهت، تم) ساخته می‌شود. */
internal class BuiltArt(
    val size: Size,
    val bg: Brush,
    val glow: Brush,
    val vignette: Brush,
    val scrim: Brush?,
    /** ناحیهٔ اختصاصی نشان در قاب‌های پهن (سمت پایان)؛ نشان، هاله و حرکت بیرون از آن رسم نمی‌شوند. */
    val artZone: Rect?,
    val fieldSoft: Path,
    val fieldFill: Path,
    val soft: Path,
    val main: Path,
    val fill: Path,
    val acc: Path,
    val softStroke: Stroke,
    val mainStroke: Stroke,
    val accStroke: Stroke,
    val softColor: Color,
    val mainColor: Color,
    val fillColor: Color,
    val accColor: Color,
    val glowColor: Color,
    val emblemCenter: Offset,
    val emblemR: Float,
    val trail: PathMeasure,
    val trailLen: Float,
    val sheen: Brush,
    val sheenW: Float,
    val cover: Boolean,
    val spineX0: Float,
    val spineX1: Float,
    val spineBrush: Brush?,
    val frameInset: Float,
    val ribbonX: Float,
    val dotR: Float
)

private val builtCache = android.util.LruCache<String, BuiltArt>(64)

/** حافظهٔ کم (onTrimMemory): مسیرهای هنر کتاب دوباره ساخته می‌شوند. */
internal fun trimBuiltArtCache() = builtCache.evictAll()

internal fun builtArt(spec: BookArtSpec, mode: ArtMode, size: Size, rtl: Boolean, dark: Boolean, density: Float): BuiltArt {
    val key = "${spec.hashCode()}|${spec.motif}|${mode.ordinal}|${size.width.toInt()}x${size.height.toInt()}|$rtl|$dark"
    builtCache.get(key)?.let { return it }
    val made = buildArt(spec, mode, size, rtl, dark, density)
    builtCache.put(key, made)
    return made
}

private fun buildArt(spec: BookArtSpec, mode: ArtMode, size: Size, rtl: Boolean, dark: Boolean, density: Float): BuiltArt {
    val w = size.width.coerceAtLeast(1f); val h = size.height.coerceAtLeast(1f)
    val u = min(w, h)
    val deep = Color(0xFF070A12)
    val c0 = if (dark) lerp(spec.c0, deep, 0.28f) else spec.c0
    val c1 = if (dark) lerp(spec.c1, deep, 0.2f) else spec.c1
    val c2 = if (dark) lerp(spec.c2, deep, 0.12f) else spec.c2
    val endX = if (rtl) 0f else w
    val startX = w - endX

    // قاب نشان مرکزی بر اساس حالت و ترکیب‌بندی
    val comp = spec.composition
    val isCover = mode == ArtMode.COVER
    val spineW = if (isCover) w * 0.085f else 0f
    // کتاب فارسی از راست باز می‌شود: عطف در سمت شروع (راست در RTL)
    val spineX0 = if (isCover) (if (rtl) w - spineW else 0f) else 0f
    val spineX1 = spineX0 + spineW
    val bodyCx = if (isCover) (if (rtl) (w - spineW) / 2f else spineW + (w - spineW) / 2f) else w / 2f
    val endSide = { k: Float -> if (rtl) w * (1f - k) else w * k }
    // خوانایی: در قاب‌های پهن (کتاب/درس) نشان فقط در یک نوار باریک سمت پایان زندگی می‌کند تا هرگز زیر متن نیفتد.
    val hero = mode == ArtMode.HERO || mode == ArtMode.LESSON_HERO
    val zoneW = heroArtZoneWidthPx(w, density)
    val artZone = if (hero) (if (rtl) Rect(0f, 0f, zoneW, h) else Rect(w - zoneW, 0f, w, h)) else null
    val zoneCx = if (rtl) zoneW / 2f else w - zoneW / 2f
    val ecx: Float; val ecy: Float; val es: Float; var erot = spec.rotation
    when (mode) {
        ArtMode.COVER -> { ecx = bodyCx; ecy = h * 0.43f; es = min(w - spineW, h) * 0.92f; erot = 0f }
        ArtMode.HERO -> { ecx = zoneCx; ecy = h * 0.5f; es = zoneW * 1.1f; erot = 0f }
        ArtMode.LESSON_HERO -> when (comp) {
            0 -> { ecx = zoneCx; ecy = h * 0.5f; es = zoneW * 1.05f }
            1 -> { ecx = zoneCx; ecy = h * 0.68f; es = zoneW * 1.3f }
            2 -> { ecx = zoneCx; ecy = h * 0.34f; es = zoneW * 0.95f; erot -= 12f }
            else -> { ecx = zoneCx; ecy = h * 0.55f; es = zoneW * 1.2f; erot += 14f }
        }
        ArtMode.THUMB -> when (comp) {
            0 -> { ecx = w * 0.5f; ecy = h * 0.5f; es = u * 1.02f }
            1 -> { ecx = endSide(0.7f); ecy = h * 0.7f; es = u * 1.5f }
            2 -> { ecx = endSide(0.46f); ecy = h * 0.46f; es = u * 1.12f; erot -= 15f }
            else -> { ecx = w * 0.5f; ecy = h * 0.5f; es = u * 1.28f; erot += 20f }
        }
    }
    val soft = Path(); val main = Path(); val fill = Path(); val acc = Path(); val trailPath = Path()
    val fieldSoft = Path(); val fieldFillPath = Path()
    // نمودار، بازار و زبان انگلیسی چپ‌به‌راست‌اند و آینه نمی‌شوند؛ بقیه با جهت RTL قرینه می‌شوند.
    val mirror = rtl && spec.motif != BookMotif.GRAPH && spec.motif != BookMotif.MARKET && spec.motif != BookMotif.DIALOG
    val ef = Frame(ecx, ecy, es, erot, mirror)

    // زمینه: کاشی‌های تکراری تا کل قاب را بپوشاند
    val tile = when (mode) {
        ArtMode.COVER -> u * 0.95f
        ArtMode.HERO -> h * 0.95f
        ArtMode.LESSON_HERO -> h * (0.75f + 0.25f * ((spec.seed ushr 5) % 100) / 100f)
        ArtMode.THUMB -> u * 1.7f
    }.coerceAtLeast(8f)
    val fieldRot = if (mode == ArtMode.COVER || mode == ArtMode.HERO) 0f else ((spec.seed ushr 11) % 31) - 15f
    val nx = min(8, ceil(w / tile).toInt() + 1); val ny = min(6, ceil(h / tile).toInt() + 1)
    val fieldPen = Pen(fieldSoft, ef); val fieldFill = Pen(fieldFillPath, ef)
    for (ix in 0 until nx) for (iy in 0 until ny) {
        val tf = Frame(ix * tile + tile / 2f - (nx * tile - w) / 2f, iy * tile + tile / 2f - (ny * tile - h) / 2f, tile, fieldRot, mirror)
        fieldPen.f = tf; fieldFill.f = tf
        drawField(spec.motif, fieldPen, fieldFill, Rnd(spec.seed + 17), spec.variant)
    }
    val ctx = MotifCtx(
        field = fieldPen, fieldFill = fieldFill,
        soft = Pen(soft, ef), main = Pen(main, ef), fill = Pen(fill, ef), acc = Pen(acc, ef), trail = Pen(trailPath, ef),
        rnd = Rnd(spec.seed), v = spec.variant.coerceIn(0, 2), seed = spec.seed
    )
    drawEmblem(spec.motif, ctx)

    val pm = PathMeasure()
    pm.setPath(trailPath, false)
    val len = pm.length

    val dp = density
    val lineK = if (mode == ArtMode.THUMB) 0.022f else 0.011f
    val mainW = max(1.1f * dp, u * lineK)
    val softW = max(0.7f * dp, mainW * 0.55f)
    val accW = max(1.5f * dp, mainW * 1.35f)
    val glowCenter = Offset(ecx, ecy)
    val glowR = es * 0.6f
    val bright = lerp(c2, Color.White, 0.35f)
    return BuiltArt(
        size = size,
        bg = Brush.linearGradient(listOf(c0, c1, c2), start = Offset(startX, h), end = Offset(endX, 0f)),
        glow = Brush.radialGradient(listOf(bright.copy(alpha = 0.55f), bright.copy(alpha = 0.12f), Color.Transparent), glowCenter, glowR),
        vignette = Brush.radialGradient(
            listOf(Color.Transparent, Color.Transparent, Color.Black.copy(alpha = if (dark) 0.34f else 0.22f)),
            Offset(w / 2f, h / 2f), max(w, h) * 0.78f
        ),
        scrim = if (hero) heroTextScrim(c0, c1, c2, w, zoneW, rtl, density) else null,
        artZone = artZone,
        fieldSoft = fieldSoft,
        fieldFill = fieldFillPath,
        soft = soft, main = main, fill = fill, acc = acc,
        softStroke = Stroke(softW, cap = StrokeCap.Round, join = StrokeJoin.Round),
        mainStroke = Stroke(mainW, cap = StrokeCap.Round, join = StrokeJoin.Round),
        accStroke = Stroke(accW, cap = StrokeCap.Round, join = StrokeJoin.Round),
        softColor = Color.White.copy(alpha = if (mode == ArtMode.THUMB) 0.16f else 0.13f),
        mainColor = Color.White.copy(alpha = 0.84f),
        fillColor = Color.White.copy(alpha = 0.22f),
        accColor = spec.ink.copy(alpha = 0.96f),
        glowColor = spec.ink,
        emblemCenter = glowCenter,
        emblemR = glowR,
        trail = pm,
        trailLen = len,
        sheen = Brush.horizontalGradient(
            listOf(Color.Transparent, Color.White.copy(alpha = 0.16f), Color.Transparent), startX = 0f, endX = max(w, h) * 0.35f
        ),
        sheenW = max(w, h) * 0.35f,
        cover = isCover,
        spineX0 = spineX0,
        spineX1 = spineX1,
        spineBrush = if (isCover) Brush.horizontalGradient(
            listOf(Color.Black.copy(alpha = 0.34f), Color.White.copy(alpha = 0.12f), Color.Black.copy(alpha = 0.22f)),
            startX = spineX0, endX = spineX1
        ) else null,
        frameInset = u * 0.06f,
        ribbonX = if (rtl) spineX0 - w * 0.2f else spineX1 + w * 0.2f,
        dotR = max(1.6f * dp, u * if (mode == ArtMode.THUMB) 0.03f else 0.014f)
    )
}

/** رسم ایستای کامل هنر (زمینه، نشان، جزئیات جلد). بدون هیچ تخصیص. */
internal fun DrawScope.drawBookArt(a: BuiltArt) {
    drawRect(a.bg)
    val zone = a.artZone
    if (zone == null) {
        drawCircle(a.glow, a.emblemR, a.emblemCenter)
        drawPath(a.fieldSoft, a.softColor, style = a.softStroke)
        drawPath(a.fieldFill, a.fillColor)
        drawEmblemPaths(a)
    } else {
        // قاب پهن: بافت زمینه → پردهٔ خوانایی سمت متن → نشان فقط داخل ناحیهٔ خودش (سمت پایان).
        drawPath(a.fieldSoft, a.softColor, style = a.softStroke)
        drawPath(a.fieldFill, a.fillColor)
        a.scrim?.let { drawRect(it) }
        clipRect(zone.left, zone.top, zone.right, zone.bottom) {
            drawCircle(a.glow, a.emblemR, a.emblemCenter)
            drawEmblemPaths(a)
        }
    }
    if (a.cover) {
        val w = size.width; val h = size.height
        a.spineBrush?.let { drawRect(it, topLeft = Offset(a.spineX0, 0f), size = Size(a.spineX1 - a.spineX0, h)) }
        // خطوط زرین کنار عطف و قاب تذهیب داخلی
        val gold = a.accColor.copy(alpha = 0.7f)
        val edge = if (a.spineX0 == 0f) a.spineX1 else a.spineX0
        drawLine(gold, Offset(edge, 0f), Offset(edge, h), strokeWidth = a.softStroke.width)
        val ins = a.frameInset
        val left = if (a.spineX0 == 0f) a.spineX1 + ins else ins
        val right = if (a.spineX0 == 0f) w - ins else a.spineX0 - ins
        drawRect(gold.copy(alpha = 0.45f), topLeft = Offset(left, ins), size = Size(right - left, h - ins * 2f), style = a.softStroke)
        // نشانگر روبانی
        val rw = w * 0.07f
        val rx = a.ribbonX - rw / 2f
        drawRect(a.accColor.copy(alpha = 0.85f), topLeft = Offset(rx, 0f), size = Size(rw, h * 0.16f))
    }
    drawRect(a.vignette)
}

private fun DrawScope.drawEmblemPaths(a: BuiltArt) {
    drawPath(a.soft, a.softColor, style = a.softStroke)
    drawPath(a.fill, a.fillColor)
    drawPath(a.main, a.mainColor, style = a.mainStroke)
    drawPath(a.acc, a.accColor, style = a.accStroke)
}

// ───────────────────────── خوانایی قاب‌های پهن ─────────────────────────

/** پهنای ناحیهٔ هنر در قاب‌های پهن (dp)؛ متن قاب‌ها دست‌کم همین‌قدر از لبهٔ پایان فاصله می‌گیرد. */
const val HERO_ART_ZONE_DP = 120f

/** پهنای ناحیهٔ هنر به پیکسل: ۱۲۰dp ولی در صفحه‌های خیلی باریک حداکثر ۴۰٪ پهنا. */
internal fun heroArtZoneWidthPx(w: Float, density: Float): Float = min(HERO_ART_ZONE_DP * density, w * 0.4f)

/** بیشینهٔ روشنایی نسبی زیر متن سفید (≈ کنتراست ۴٫۵:۱ حتی برای متن با آلفای ۰٫۸۲). */
internal const val HERO_TEXT_MAX_LUMINANCE = 0.11f

/** روشن‌ترین رنگی که ممکن است زیر متن بیفتد: روشن‌ترین رنگ گرادیان + بافت سفید زمینه (۲۲٪). */
internal fun heroWorstBackground(c0: Color, c1: Color, c2: Color): Color {
    val brightest = listOf(c0, c1, c2).maxByOrNull { it.luminance() } ?: c0
    return lerp(brightest, Color.White, 0.22f)
}

/** رنگ پرده: تیره‌ترین رنگ همان پالت، تیره‌تر شده تا فام کتاب حفظ شود. */
internal fun heroScrimColor(c0: Color, c1: Color, c2: Color): Color {
    val darkest = listOf(c0, c1, c2).minByOrNull { it.luminance() } ?: c0
    return lerp(darkest, Color.Black, 0.62f)
}

/** کمینهٔ آلفای پرده تا روشنایی زیر متن از [HERO_TEXT_MAX_LUMINANCE] بیشتر نشود (یک بار هنگام ساخت). */
internal fun heroScrimAlpha(c0: Color, c1: Color, c2: Color): Float {
    val worst = heroWorstBackground(c0, c1, c2)
    val scrim = heroScrimColor(c0, c1, c2)
    var a = 0.30f
    while (a < 0.94f && lerp(worst, scrim, a).luminance() > HERO_TEXT_MAX_LUMINANCE) a += 0.02f
    return a.coerceAtMost(0.94f)
}

/**
 * پردهٔ خوانایی: از لبهٔ شروع (سمت متن) تا نزدیک ناحیهٔ هنر با آلفای کافی ثابت می‌ماند،
 * سپس نرم داخل ناحیهٔ هنر محو می‌شود تا نشان روشن و زنده بماند.
 */
private fun heroTextScrim(c0: Color, c1: Color, c2: Color, w: Float, zoneW: Float, rtl: Boolean, density: Float): Brush {
    val color = heroScrimColor(c0, c1, c2)
    val a = heroScrimAlpha(c0, c1, c2)
    val hold = ((w - zoneW + 4f * density) / w).coerceIn(0.3f, 0.95f)
    val fade = ((w - zoneW * 0.35f) / w).coerceIn(hold + 0.01f, 1f)
    return Brush.horizontalGradient(
        0f to color.copy(alpha = a),
        hold to color.copy(alpha = a),
        fade to color.copy(alpha = 0f),
        1f to color.copy(alpha = 0f),
        startX = if (rtl) w else 0f,
        endX = if (rtl) 0f else w
    )
}

/**
 * لایهٔ متحرک ظریف: ستارهٔ دنباله‌دار روی مسیر نقش‌مایه، تپش هاله و درخشش لغزان.
 * [t] از حلقهٔ مشترک rememberLoop می‌آید و فقط در مرحلهٔ رسم خوانده می‌شود؛ بدون تخصیص در هر فریم.
 */
internal fun DrawScope.drawBookArtAccent(a: BuiltArt, t: Float) {
    val zone = a.artZone
    if (zone != null) clipRect(zone.left, zone.top, zone.right, zone.bottom) { drawAccentLayer(a, t) } else drawAccentLayer(a, t)
    // درخشش مورب روی کل قاب، نه فقط نوار هنر: قبلاً بریده می‌شد و لبهٔ عمودیِ تیز وسط کارت می‌افتاد.
    drawSheen(a, t)
}

private fun DrawScope.drawSheen(a: BuiltArt, t: Float) {
    val phase = (t * 2f) % 1f
    if (phase < 0.4f) {
        val w = size.width
        val x = -a.sheenW + (w + a.sheenW * 2f) * (phase / 0.4f)
        translate(left = x) { drawRect(a.sheen, size = Size(a.sheenW, size.height)) }
    }
}

private fun DrawScope.drawAccentLayer(a: BuiltArt, t: Float) {
    val pulse = 0.5f + 0.5f * sin(t * 2f * PI.toFloat())
    drawCircle(a.glowColor.copy(alpha = 0.05f + 0.07f * pulse), a.emblemR * 0.55f, a.emblemCenter)
    if (a.trailLen > 1f) {
        val head = a.trailLen * t
        for (k in 4 downTo 1) {
            val d = head - a.trailLen * 0.018f * k
            if (d <= 0f) continue
            drawCircle(a.glowColor.copy(alpha = 0.16f * (5 - k) / 4f), a.dotR * (1f - k * 0.12f), a.trail.getPosition(d))
        }
        val p = a.trail.getPosition(head.coerceIn(0f, a.trailLen))
        drawCircle(a.glowColor.copy(alpha = 0.26f), a.dotR * 3.2f, p)
        drawCircle(a.glowColor.copy(alpha = 0.55f), a.dotR * 1.8f, p)
        drawCircle(Color.White, a.dotR, p)
    }
}
