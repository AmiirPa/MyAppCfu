package ir.konkur.planner.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.konkur.engine.Fa
import ir.konkur.planner.ui.theme.LocalK
import ir.konkur.planner.ui.theme.subjectColor

/**
 * v10 (the user 2026-12-04 «۱۰٪، مانده ۹۰٪» showed the two «٪» on different sides): every percent the app shows goes
 * through here. The number + «٪» is wrapped in a right-to-left isolate (RLI … PDI) that starts with an Arabic letter
 * mark, so the digits are always arabic-number runs and «٪» always sits on the left of its number, wherever the
 * percent is in the line (start, middle, end, next to Latin text). The digits and rounding are the engine's [Fa.percent].
 */
object Pct {
    const val RLI = '\u2067'; const val ALM = '\u061C'; const val PDI = '\u2069'
    /** isolate an already formatted percent («۹۰٪») */
    fun iso(s: String): String = "$RLI$ALM$s$PDI"
    fun of(x: Double, cap: Boolean = true): String = iso(Fa.percent(x, cap))
    fun of(x: Float): String = of(x.toDouble())
    /** a whole-number percent (0–100) */
    fun ofInt(n: Int): String = iso(Fa.digits(n) + "٪")
    /** text with the bidi controls removed (for tests / width measuring) */
    fun plain(s: String): String = s.filterNot { it == RLI || it == ALM || it == PDI || it == '\u2066' || it == '\u2068' }
}

/** v10: one icon per subject, used with [subjectColor] everywhere a subject is drawn */
object SubjectIcons {
    /** integration: the host app's icon of a host subject id (set while the planner is shown inside the host); null = own icons */
    @Volatile var host: ((String) -> ImageVector?)? = null

    fun of(id: String?): ImageVector {
        val h = host
        if (h != null) {
            val hostId = ir.konkur.planner.bridge.PlannerLinkRules.hostSubjectOfPlannerSubject(id)
            if (hostId != null) runCatching { h(hostId) }.getOrNull()?.let { return it }
        }
        return own(id)
    }

    private fun own(id: String?): ImageVector = when (id) {
        "literature" -> Icons.Filled.HistoryEdu
        "arabic" -> Icons.Filled.Translate
        "math" -> Icons.Filled.ShowChart
        "economy" -> Icons.Filled.TrendingUp
        "history" -> Icons.Filled.AccountBalance
        "geography" -> Icons.Filled.Public
        "sociology" -> Icons.Filled.Groups
        "philosophy_logic" -> Icons.Filled.Balance
        "psychology" -> Icons.Filled.Psychology
        "farsi" -> Icons.AutoMirrored.Filled.MenuBook
        "negaresh" -> Icons.Filled.Edit
        "dini" -> Icons.Filled.Mosque
        "english" -> Icons.Filled.Language
        "hoosh_moallemi" -> Icons.Filled.Lightbulb
        "talim_tarbiat" -> Icons.Filled.School
        "salamat" -> Icons.Filled.HealthAndSafety
        null, "all" -> Icons.Filled.AutoStories
        else -> Icons.Filled.AutoStories
    }
}

/** v13 per-state icons (read, partial, unread, review, test, mock, rest, commute) — shape, not only colour */
object StateIcons {
    fun of(state: String): ImageVector = when (state) {
        "read" -> Icons.Filled.TaskAlt
        "partial" -> Icons.Filled.Contrast
        "unread" -> Icons.Filled.RadioButtonUnchecked
        "review" -> Icons.Filled.Autorenew
        "test" -> Icons.Filled.Quiz
        "mock" -> Icons.Filled.Timer
        "rest" -> Icons.Filled.LocalCafe
        "commute" -> Icons.Filled.DirectionsBus
        else -> Icons.Filled.Circle
    }
    val ALL = listOf("read" to "خوانده", "partial" to "ناقص", "unread" to "نخوانده", "review" to "مرور", "test" to "تست", "mock" to "آزمون جامع", "rest" to "استراحت", "commute" to "رفت‌وآمد")
}

/** subject colour + icon as a round gradient badge (white glyph on the subject fill, ≥ 4.6:1) */
@Composable
fun SubjectBadge(subjectId: String?, size: Dp = 32.dp, modifier: Modifier = Modifier) {
    // integration: the app's own subject badge (its icon and colour for the same subject) when it knows the subject
    val kit = ir.konkur.planner.bridge.LocalPlannerUi.current
    val hostId = ir.konkur.planner.bridge.PlannerLinkRules.hostSubjectOfPlannerSubject(subjectId)
    if (kit != null && hostId != null && (subjectId == null || !ir.konkur.planner.ui.theme.SubjectColors.overrides.containsKey(subjectId))) { kit.SubjectBadge(hostId, size, modifier); return }
    val c = subjectColor(subjectId)
    Box(modifier.size(size).clip(CircleShape).background(if (kit != null) Brush.linearGradient(listOf(c, c)) else Brush.linearGradient(listOf(c, lerp(c, Color.Black, 0.18f)))),
        contentAlignment = Alignment.Center) {
        Icon(SubjectIcons.of(subjectId), null, Modifier.size(size * 0.56f), tint = Color.White)
    }
}

/** card with depth: soft shadow, rounded 24dp, optional gradient header strip */
@Composable
fun DepthCard(modifier: Modifier = Modifier, padding: Dp = 18.dp, content: @Composable ColumnScope.() -> Unit) {
    ir.konkur.planner.bridge.LocalPlannerUi.current?.let { kit -> kit.Card(modifier, null, false, padding, content); return }
    val k = LocalK.current
    val shape = RoundedCornerShape(24.dp)
    val bg = if (k.dark) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surfaceContainerLowest
    Column(modifier.shadow(if (k.dark || ir.konkur.planner.bridge.plannerCompact()) 0.dp else 6.dp, shape, ambientColor = k.grad1.copy(alpha = 0.25f), spotColor = k.grad1.copy(alpha = 0.25f))
        .clip(shape).background(bg)
        .let { if (k.vivid) it.background(Brush.verticalGradient(listOf(k.grad1.copy(alpha = 0.16f), k.grad2.copy(alpha = 0.06f)))) else it }
        .let { if (k.dark) it.border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape) else it }
        .padding(padding), content = content)
}

/** gradient header card: white text on the accent gradient (both ends darkened for ≥ 4.6:1) */
@Composable
fun GradientHeader(modifier: Modifier = Modifier, brush: Brush? = null, padding: Dp = 18.dp, content: @Composable ColumnScope.() -> Unit) {
    val k = LocalK.current
    val shape = RoundedCornerShape(26.dp)
    CompositionLocalProvider(LocalContentColor provides Color.White) {
        Column(modifier.shadow(if (ir.konkur.planner.bridge.plannerCompact()) 0.dp else 8.dp, shape, ambientColor = k.grad1.copy(alpha = 0.4f), spotColor = k.grad1.copy(alpha = 0.4f)).clip(shape)
            .background(brush ?: k.gradient).padding(padding), content = content)
    }
}

/**
 * Progress ring with a colour sweep and its value in the middle. [progress] 0..1; [color] null = accent gradient.
 * The centre text is the caller's (engine numbers, [Pct]).
 */
@Composable
fun BigRing(progress: Float, modifier: Modifier = Modifier, size: Dp = 120.dp, stroke: Dp = 12.dp, color: Color? = null,
            track: Color = MaterialTheme.colorScheme.surfaceContainerHighest, content: @Composable BoxScope.() -> Unit = {}) {
    val k = LocalK.current
    val still = reduceMotion()
    val anim by animateFloatAsState(progress.coerceIn(0f, 1f), if (still) snap() else tween(900, easing = FastOutSlowInEasing), label = "bigring")
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val sw = stroke.toPx()
            val r = Size(this.size.width - sw, this.size.height - sw)
            drawArc(track, 0f, 360f, false, Offset(sw / 2, sw / 2), r, style = Stroke(sw, cap = StrokeCap.Round))
            val brush = if (color != null) Brush.sweepGradient(listOf(lerp(color, Color.White, 0.25f), color, lerp(color, Color.White, 0.25f)))
            else Brush.sweepGradient(listOf(k.grad1, k.grad2, k.grad1))
            // RTL: the ring fills clockwise from the top, like a clock
            if (anim > 0f) drawArc(brush, -90f, 360f * anim, false, Offset(sw / 2, sw / 2), r, style = Stroke(sw, cap = StrokeCap.Round))
        }
        content()
    }
}

/** horizontal value bar with subject badge (pass-1 % per subject) */
@Composable
fun SubjectBar(subjectId: String?, title: String, frac: Float, value: String, modifier: Modifier = Modifier) {
    val c = subjectColor(subjectId)
    val anim by animateFloatAsState(frac.coerceIn(0f, 1f), tween(800), label = "sbar")
    Row(modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        SubjectBadge(subjectId, 30.dp)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AutoText(title, Modifier.weight(1f), style = MaterialTheme.typography.labelLarge, singleLine = true)
                Spacer(Modifier.width(6.dp))
                AutoText(value, style = MaterialTheme.typography.labelLarge, singleLine = true, color = MaterialTheme.colorScheme.onSurface)
            }
            Spacer(Modifier.height(4.dp))
            Box(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)).background(c.copy(alpha = 0.16f))) {
                Box(Modifier.fillMaxWidth(anim).fillMaxHeight().clip(RoundedCornerShape(5.dp))
                    .background(if (ir.konkur.planner.bridge.LocalPlannerUi.current != null) Brush.horizontalGradient(listOf(c, c)) else Brush.horizontalGradient(listOf(lerp(c, Color.White, 0.2f), c))))
            }
        }
    }
}
