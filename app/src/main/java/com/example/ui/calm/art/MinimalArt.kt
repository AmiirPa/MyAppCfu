package com.example.ui.calm.art

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.LayoutDirection
import com.example.data.curriculum.ZeroLesson
import com.example.data.curriculum.normalizedSubjectId
import com.example.ui.theme.ArtStyle
import com.example.ui.theme.rememberUiPrefs
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.min

/*
 * ─────────────────────────────────────────────────────────────────────────────
 *  سبک گرافیکی «مینیمال»
 * ─────────────────────────────────────────────────────────────────────────────
 *  جایگزین سبک «گرافیکی با جزییات» در همهٔ جاهایی که هنر کتاب/درس دیده می‌شود
 *  (جلد کتاب‌ها، قاب بالای درس، کارت دروس، کارت «درس بعدی»، تراشه‌ها، مدال قاب‌ها).
 *  • هر تصویر = یک سطح تخت و آرام هم‌رنگ درس + یک نشانهٔ هندسی ساده با خط نازک.
 *    بدون گرادیان، پیچک، ستاره، مدار، بافت یا هاله.
 *  • کاملاً ایستا: مسیرها فقط وقتی اندازه عوض شود ساخته می‌شوند (drawWithCache)؛ هیچ حلقهٔ
 *    انیمیشنی، هیچ بازترکیبی و هیچ تخصیصی در هر رسم ندارد.
 *  • «نمایش تصاویر» خاموش همچنان همه‌چیز را پنهان می‌کند (میزبان‌ها پیش از صدا زدن هنر آن را می‌سنجند).
 *  مختصات هر نشانه در مربع واحد [۰،۱] است.
 */

/** نشانه‌های سبک مینیمال: ۱۵ خانوادهٔ درسی + ۵ حالت (۲۰ تصویر). */
enum class MinimalGlyph(val label: String) {
    LITERATURE("ادبیات"),
    ARABIC("عربی"),
    RELIGION("دینی"),
    ENGLISH("زبان انگلیسی"),
    MATH("ریاضی"),
    PHYSICS("فیزیک"),
    CHEMISTRY("شیمی"),
    BIOLOGY("زیست"),
    GEOLOGY("زمین‌شناسی"),
    HISTORY("تاریخ"),
    GEOGRAPHY("جغرافیا"),
    ECONOMICS("اقتصاد"),
    PSYCHOLOGY("روان‌شناسی"),
    SOCIOLOGY("جامعه‌شناسی"),
    PHILOSOPHY("فلسفه و منطق"),
    BOOK("کتاب / مطالعه"),
    EMPTY("خالی"),
    COMPLETE("درس کامل شد"),
    QUIZ("آزمون"),
    STREAK("پیوستگی")
}

/** بازنویسی سبک برای پیش‌نمایش زندهٔ تنظیمات؛ null یعنی «همان تنظیم کاربر». */
val LocalArtStyleOverride: ProvidableCompositionLocal<ArtStyle?> = staticCompositionLocalOf { null }

/** آیا سبک گرافیکی «مینیمال» فعال است؟ (خواندنی ارزان؛ فقط یک mutableState) */
@Composable
fun minimalArtOn(): Boolean =
    (LocalArtStyleOverride.current ?: rememberUiPrefs().artStyle) == ArtStyle.MINIMAL

// ───────────────────────── نگاشت درس ← نشانه ─────────────────────────

fun minimalGlyphForSubject(subjectId: String): MinimalGlyph = when (subjectId) {
    "farsi", "negaresh", "fonoon", "arooz", "honar" -> MinimalGlyph.LITERATURE
    "arabic" -> MinimalGlyph.ARABIC
    "dini", "quran", "hedyeh", "payam" -> MinimalGlyph.RELIGION
    "english" -> MinimalGlyph.ENGLISH
    "math" -> MinimalGlyph.MATH
    "science" -> MinimalGlyph.PHYSICS
    "philosophy", "logic" -> MinimalGlyph.PHILOSOPHY
    "sociology", "social_psych_econ", "social_identity" -> MinimalGlyph.SOCIOLOGY
    "history", "history_geo", "defa" -> MinimalGlyph.HISTORY
    "geography", "social_studies" -> MinimalGlyph.GEOGRAPHY
    "psychology", "tafakkor" -> MinimalGlyph.PSYCHOLOGY
    "economics", "karfan" -> MinimalGlyph.ECONOMICS
    "general_humanities", "media_environment" -> MinimalGlyph.BIOLOGY
    else -> MinimalGlyph.BOOK
}

/** همان نگاشت، از روی نقش‌مایهٔ کتاب (برای BookArt که فقط مشخصات را دارد). */
fun minimalGlyphForMotif(motif: BookMotif): MinimalGlyph = when (motif) {
    BookMotif.GIRIH, BookMotif.QALAM, BookMotif.AROOZ, BookMotif.PALETTE -> MinimalGlyph.LITERATURE
    BookMotif.ARABESQUE -> MinimalGlyph.ARABIC
    BookMotif.MIHRAB, BookMotif.ROSETTE -> MinimalGlyph.RELIGION
    BookMotif.DIALOG -> MinimalGlyph.ENGLISH
    BookMotif.GRAPH -> MinimalGlyph.MATH
    BookMotif.ATOM -> MinimalGlyph.PHYSICS
    BookMotif.LOGIC, BookMotif.COSMOS -> MinimalGlyph.PHILOSOPHY
    BookMotif.NEURON, BookMotif.BULB -> MinimalGlyph.PSYCHOLOGY
    BookMotif.NETWORK, BookMotif.FINGERPRINT -> MinimalGlyph.SOCIOLOGY
    BookMotif.MARKET, BookMotif.GEARS -> MinimalGlyph.ECONOMICS
    BookMotif.TIMELINE, BookMotif.SHIELD -> MinimalGlyph.HISTORY
    BookMotif.GLOBE -> MinimalGlyph.GEOGRAPHY
    BookMotif.HEALTH, BookMotif.ECO -> MinimalGlyph.BIOLOGY
    BookMotif.LAMP, BookMotif.HOURGLASS, BookMotif.STARS -> MinimalGlyph.BOOK
}

fun minimalGlyphForKind(kind: SubjectArtKind): MinimalGlyph = when (kind) {
    SubjectArtKind.LITERATURE, SubjectArtKind.FONOON -> MinimalGlyph.LITERATURE
    SubjectArtKind.ARABIC -> MinimalGlyph.ARABIC
    SubjectArtKind.MATH -> MinimalGlyph.MATH
    SubjectArtKind.HISTORY -> MinimalGlyph.HISTORY
    SubjectArtKind.GEOGRAPHY -> MinimalGlyph.GEOGRAPHY
    SubjectArtKind.SOCIOLOGY -> MinimalGlyph.SOCIOLOGY
    SubjectArtKind.PHILOSOPHY -> MinimalGlyph.PHILOSOPHY
    SubjectArtKind.PSYCHOLOGY -> MinimalGlyph.PSYCHOLOGY
    SubjectArtKind.ECONOMICS -> MinimalGlyph.ECONOMICS
    SubjectArtKind.RELIGION -> MinimalGlyph.RELIGION
    SubjectArtKind.LANGUAGE -> MinimalGlyph.ENGLISH
    SubjectArtKind.GENERAL -> MinimalGlyph.BOOK
}

private val SCIENCE_KEYS: List<Pair<MinimalGlyph, List<String>>> = listOf(
    MinimalGlyph.BIOLOGY to listOf("زیست", "سلول", "گیاه", "جانور", "بدن", "ژن", "تنفس", "گوارش", "اندام", "میکروب", "بیماری"),
    MinimalGlyph.CHEMISTRY to listOf("شیمی", "مولکول", "عنصر", "واکنش", "اسید", "باز ", "محلول", "مخلوط", "اتم", "ترکیب"),
    MinimalGlyph.GEOLOGY to listOf("زمین‌شناسی", "سنگ", "کانی", "آتشفشان", "زلزله", "زمین‌لرزه", "خاک", "فسیل", "ورقه"),
    MinimalGlyph.PHYSICS to listOf("فیزیک", "نیرو", "حرکت", "انرژی", "الکتریس", "مغناطیس", "نور", "فشار", "گرما", "صوت")
)

private val lessonGlyphCache = ConcurrentHashMap<String, MinimalGlyph>()

/** نشانهٔ یک درس: نشانهٔ درسش؛ علوم بر اساس عنوان به فیزیک/شیمی/زیست/زمین تفکیک می‌شود (کش‌شده). */
fun minimalGlyphForLesson(lesson: ZeroLesson): MinimalGlyph = lessonGlyphCache.getOrPut(lesson.id) {
    val subjectId = lesson.normalizedSubjectId()
    if (subjectId != "science") minimalGlyphForSubject(subjectId)
    else minimalGlyphForScienceTitle(lesson.title + " " + lesson.bookTitle)
}

fun minimalGlyphForScienceTitle(text: String): MinimalGlyph =
    SCIENCE_KEYS.firstOrNull { (_, keys) -> keys.any { text.contains(it) } }?.first ?: MinimalGlyph.PHYSICS

// ───────────────────────── رنگ سطح ─────────────────────────

/** رنگ تخت سطح مینیمال یک کتاب: همیشه آن‌قدر عمیق که متن/شمارهٔ سفید رویش خوانا بماند. */
internal fun minimalSurface(spec: BookArtSpec, dark: Boolean): Color {
    val base = lerp(spec.c0, spec.c1, 0.42f)
    // اگر رنگ روشن باشد تیره‌ترش کن تا کنتراست متن سفید حفظ شود
    val k = ((base.luminance() - 0.16f).coerceAtLeast(0f) * 1.6f + if (dark) 0.14f else 0f).coerceAtMost(0.55f)
    return lerp(base, Color.Black, k)
}

/** رنگ خط نشانه روی سطح تیره: سفید آرام. */
private val GlyphOnDeep = Color.White.copy(alpha = 0.86f)

// ───────────────────────── رسم ─────────────────────────

/** مسیرهای ساختهٔ یک نشانه در مختصات پیکسل. */
internal class MinimalGlyphPaths(val stroke: Path, val fill: Path, val strokeWidth: Float)

/** هنر کتاب/درس در سبک مینیمال (جای BookArt). */
@Composable
internal fun MinimalBookArt(spec: BookArtSpec, mode: ArtMode, glyph: MinimalGlyph, modifier: Modifier = Modifier) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val surface = remember(spec, dark) { minimalSurface(spec, dark) }
    val draw = remember(glyph, mode, surface) {
        Modifier.drawWithCache {
            val w = size.width
            val h = size.height
            val rtl = layoutDirection == LayoutDirection.Rtl
            // جای نشانه در هر حالت (متن قاب‌ها در سمت شروع است؛ نشانه در سمت پایان)
            val paths: MinimalGlyphPaths? = when (mode) {
                ArtMode.COVER -> {
                    val s = min(w * 0.56f, h * 0.44f)
                    buildMinimalGlyph(glyph, (w - s) / 2f, h * 0.40f - s / 2f, s)
                }
                ArtMode.THUMB -> {
                    val s = min(w, h) * 0.58f
                    buildMinimalGlyph(glyph, (w - s) / 2f, (h - s) / 2f, s)
                }
                ArtMode.LESSON_HERO -> {
                    val s = min(h * 0.46f, w * 0.20f)
                    val cx = if (rtl) w * 0.13f else w * 0.87f
                    buildMinimalGlyph(glyph, cx - s / 2f, (h - s) / 2f, s)
                }
                // قاب پهن کتاب جلد مینیمال خودش را کنارش دارد؛ سطح تخت کافی است.
                ArtMode.HERO -> null
            }
            val line = if (paths != null) Stroke(paths.strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round) else null
            val ink = if (mode == ArtMode.LESSON_HERO) Color.White.copy(alpha = 0.55f) else GlyphOnDeep
            onDrawBehind {
                drawRect(surface)
                if (paths != null && line != null) {
                    drawPath(paths.fill, ink)
                    drawPath(paths.stroke, ink, style = line)
                }
            }
        }
    }
    Box(modifier.then(draw))
}

/** فقط نشانه روی زمینهٔ شفاف (داخل مدال‌ها، حالت‌های خالی، کاشی‌ها). */
@Composable
fun MinimalGlyphArt(glyph: MinimalGlyph, color: Color, modifier: Modifier = Modifier) {
    val draw = remember(glyph, color) {
        Modifier.drawWithCache {
            val s = min(size.width, size.height) * 0.78f
            val p = buildMinimalGlyph(glyph, (size.width - s) / 2f, (size.height - s) / 2f, s)
            val line = Stroke(p.strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
            onDrawBehind {
                drawPath(p.fill, color)
                drawPath(p.stroke, color, style = line)
            }
        }
    }
    Box(modifier.then(draw))
}

/** رسم مستقیم یک نشانه در یک DrawScope (برای جاهایی که Canvas خودشان را دارند). */
internal fun DrawScope.drawMinimalGlyph(p: MinimalGlyphPaths, color: Color) {
    drawPath(p.fill, color)
    drawPath(p.stroke, color, style = Stroke(p.strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

/**
 * ساخت مسیرهای یک نشانه در مربع (x, y, s). فقط هنگام تغییر اندازه صدا زده می‌شود.
 * همهٔ نشانه‌ها: چند شکل ساده، خط یکسان نازک، بدون جزئیات تزئینی.
 */
internal fun buildMinimalGlyph(g: MinimalGlyph, x: Float, y: Float, s: Float): MinimalGlyphPaths {
    val st = Path()
    val fl = Path()
    fun px(u: Float) = x + u * s
    fun py(v: Float) = y + v * s
    fun m(u: Float, v: Float) = st.moveTo(px(u), py(v))
    fun l(u: Float, v: Float) = st.lineTo(px(u), py(v))
    fun q(cu: Float, cv: Float, u: Float, v: Float) = st.quadraticTo(px(cu), py(cv), px(u), py(v))
    fun line(u0: Float, v0: Float, u1: Float, v1: Float) { m(u0, v0); l(u1, v1) }
    fun ring(u: Float, v: Float, r: Float) = st.addOval(Rect(px(u - r), py(v - r), px(u + r), py(v + r)))
    fun dot(u: Float, v: Float, r: Float) = fl.addOval(Rect(px(u - r), py(v - r), px(u + r), py(v + r)))
    fun box(u0: Float, v0: Float, u1: Float, v1: Float, r: Float) =
        st.addRoundRect(RoundRect(px(u0), py(v0), px(u1), py(v1), CornerRadius(r * s, r * s)))
    fun solid(u0: Float, v0: Float, u1: Float, v1: Float, r: Float) =
        fl.addRoundRect(RoundRect(px(u0), py(v0), px(u1), py(v1), CornerRadius(r * s, r * s)))

    when (g) {
        // نوک قلم: لوزی کشیده + شکاف + نقطه
        MinimalGlyph.LITERATURE -> {
            m(0.5f, 0.14f); l(0.70f, 0.50f); l(0.5f, 0.86f); l(0.30f, 0.50f); st.close()
            line(0.5f, 0.58f, 0.5f, 0.86f)
            dot(0.5f, 0.50f, 0.055f)
        }
        // «ن»: کاسهٔ نیم‌دایره + نقطه
        MinimalGlyph.ARABIC -> {
            m(0.22f, 0.42f); q(0.22f, 0.80f, 0.5f, 0.80f); q(0.78f, 0.80f, 0.78f, 0.42f)
            dot(0.5f, 0.30f, 0.065f)
        }
        // محراب: طاق جناغی + کف
        MinimalGlyph.RELIGION -> {
            m(0.28f, 0.82f); l(0.28f, 0.48f); q(0.28f, 0.26f, 0.5f, 0.16f); q(0.72f, 0.26f, 0.72f, 0.48f); l(0.72f, 0.82f)
            line(0.20f, 0.82f, 0.80f, 0.82f)
        }
        // حباب گفتگو با یک خط
        MinimalGlyph.ENGLISH -> {
            box(0.16f, 0.22f, 0.84f, 0.64f, 0.12f)
            m(0.34f, 0.64f); l(0.30f, 0.82f); l(0.50f, 0.64f)
            line(0.32f, 0.43f, 0.68f, 0.43f)
        }
        // محورها + سهمی
        MinimalGlyph.MATH -> {
            line(0.20f, 0.16f, 0.20f, 0.82f); l(0.86f, 0.82f)
            m(0.30f, 0.24f); q(0.52f, 1.18f, 0.80f, 0.24f)
        }
        // آونگ: تکیه‌گاه، نخ، وزنهٔ توپر
        MinimalGlyph.PHYSICS -> {
            line(0.26f, 0.18f, 0.74f, 0.18f)
            line(0.5f, 0.18f, 0.64f, 0.62f)
            dot(0.67f, 0.71f, 0.10f)
        }
        // ارلن: گردن، بدنه، سطح مایع
        MinimalGlyph.CHEMISTRY -> {
            m(0.42f, 0.16f); l(0.42f, 0.40f); l(0.22f, 0.82f); l(0.78f, 0.82f); l(0.58f, 0.40f); l(0.58f, 0.16f)
            line(0.36f, 0.16f, 0.64f, 0.16f)
            line(0.31f, 0.64f, 0.69f, 0.64f)
        }
        // برگ با رگبرگ میانی
        MinimalGlyph.BIOLOGY -> {
            m(0.22f, 0.80f); q(0.22f, 0.24f, 0.80f, 0.20f); q(0.78f, 0.76f, 0.22f, 0.80f); st.close()
            line(0.22f, 0.80f, 0.60f, 0.42f)
        }
        // کوه و لایهٔ زمین
        MinimalGlyph.GEOLOGY -> {
            m(0.14f, 0.70f); l(0.40f, 0.28f); l(0.54f, 0.50f); l(0.66f, 0.36f); l(0.86f, 0.70f)
            line(0.12f, 0.70f, 0.88f, 0.70f)
            line(0.22f, 0.84f, 0.78f, 0.84f)
        }
        // ستون: سرستون، دو بدنه، پایه
        MinimalGlyph.HISTORY -> {
            line(0.24f, 0.20f, 0.76f, 0.20f)
            line(0.38f, 0.28f, 0.38f, 0.74f)
            line(0.62f, 0.28f, 0.62f, 0.74f)
            line(0.22f, 0.82f, 0.78f, 0.82f)
        }
        // کره: دایره، استوا، یک نصف‌النهار
        MinimalGlyph.GEOGRAPHY -> {
            ring(0.5f, 0.5f, 0.32f)
            line(0.18f, 0.5f, 0.82f, 0.5f)
            st.addOval(Rect(px(0.37f), py(0.18f), px(0.63f), py(0.82f)))
        }
        // سه ستون توپر رو به رشد + خط پایه
        MinimalGlyph.ECONOMICS -> {
            solid(0.24f, 0.58f, 0.36f, 0.80f, 0.03f)
            solid(0.44f, 0.42f, 0.56f, 0.80f, 0.03f)
            solid(0.64f, 0.24f, 0.76f, 0.80f, 0.03f)
            line(0.16f, 0.86f, 0.84f, 0.86f)
        }
        // حرف ψ
        MinimalGlyph.PSYCHOLOGY -> {
            line(0.5f, 0.16f, 0.5f, 0.84f)
            m(0.26f, 0.22f); q(0.26f, 0.62f, 0.5f, 0.62f); q(0.74f, 0.62f, 0.74f, 0.22f)
        }
        // سه نقطهٔ پیوسته (شبکهٔ اجتماعی)
        MinimalGlyph.SOCIOLOGY -> {
            m(0.5f, 0.26f); l(0.26f, 0.70f); l(0.74f, 0.70f); st.close()
            dot(0.5f, 0.26f, 0.09f)
            dot(0.26f, 0.70f, 0.09f)
            dot(0.74f, 0.70f, 0.09f)
        }
        // دو دایرهٔ هم‌پوشان (وِن)
        MinimalGlyph.PHILOSOPHY -> {
            ring(0.39f, 0.5f, 0.23f)
            ring(0.61f, 0.5f, 0.23f)
        }
        // کتاب باز
        MinimalGlyph.BOOK -> {
            m(0.5f, 0.30f); l(0.16f, 0.24f); l(0.16f, 0.74f); l(0.5f, 0.80f); l(0.84f, 0.74f); l(0.84f, 0.24f); st.close()
            line(0.5f, 0.30f, 0.5f, 0.80f)
        }
        // سینی خالی
        MinimalGlyph.EMPTY -> {
            m(0.16f, 0.52f); l(0.36f, 0.52f); l(0.40f, 0.62f); l(0.60f, 0.62f); l(0.64f, 0.52f); l(0.84f, 0.52f)
            l(0.84f, 0.78f); l(0.16f, 0.78f); st.close()
            line(0.28f, 0.30f, 0.72f, 0.30f)
        }
        // دایره و تیک
        MinimalGlyph.COMPLETE -> {
            ring(0.5f, 0.5f, 0.33f)
            m(0.36f, 0.51f); l(0.46f, 0.61f); l(0.65f, 0.41f)
        }
        // برگهٔ آزمون: قاب + سه خط + سه مربع کوچک
        MinimalGlyph.QUIZ -> {
            box(0.24f, 0.14f, 0.76f, 0.86f, 0.06f)
            line(0.44f, 0.34f, 0.66f, 0.34f)
            line(0.44f, 0.50f, 0.66f, 0.50f)
            line(0.44f, 0.66f, 0.66f, 0.66f)
            solid(0.32f, 0.31f, 0.37f, 0.37f, 0.01f)
            solid(0.32f, 0.47f, 0.37f, 0.53f, 0.01f)
            solid(0.32f, 0.63f, 0.37f, 0.69f, 0.01f)
        }
        // شعله: یک قطرهٔ ساده
        MinimalGlyph.STREAK -> {
            m(0.5f, 0.14f); q(0.80f, 0.48f, 0.72f, 0.68f); q(0.64f, 0.86f, 0.5f, 0.86f)
            q(0.36f, 0.86f, 0.28f, 0.68f); q(0.20f, 0.48f, 0.5f, 0.14f); st.close()
            dot(0.5f, 0.68f, 0.07f)
        }
    }
    return MinimalGlyphPaths(st, fl, (s * 0.058f).coerceAtLeast(1f))
}
