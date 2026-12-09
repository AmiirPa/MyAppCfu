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
    fun of(id: String?): ImageVector = when (id) {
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

/** نشان درس (Expressive): دایرهٔ تُنال با آیکون درس به رنگ هماهنگ‌شدهٔ همان درس. */
@Composable
fun SubjectBadge(subjectId: String?, size: Dp = 32.dp, modifier: Modifier = Modifier) {
    val c = subjectInk(subjectId)
    Box(modifier.size(size).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center) {
        Icon(SubjectIcons.of(subjectId), null, Modifier.size(size * 0.56f), tint = c)
    }
}

/** کارت Expressive: سطح تُنال surfaceContainer، گوشهٔ ۲۴، بدون سایه و کادر. */
@Composable
fun DepthCard(modifier: Modifier = Modifier, padding: Dp = 18.dp, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier
        .clip(RoundedCornerShape(24.dp)).background(MaterialTheme.colorScheme.surfaceContainer)
        .padding(padding), content = content)
}

/** قاب تأکیدی Expressive: ظرف رنگ اصلی تُنال با متن onPrimaryContainer ([brush] برای سازگاری؛ نادیده). */
@Composable
fun GradientHeader(modifier: Modifier = Modifier, brush: Brush? = null, padding: Dp = 18.dp, content: @Composable ColumnScope.() -> Unit) {
    val cs = MaterialTheme.colorScheme
    CompositionLocalProvider(LocalContentColor provides cs.onPrimaryContainer) {
        Column(modifier.clip(RoundedCornerShape(32.dp))
            .background(cs.primaryContainer).padding(padding), content = content)
    }
    @Suppress("UNUSED_VARIABLE") val unused = brush
}

/** حلقهٔ پیشرفت Expressive (قوس موجی تک‌رنگ با فاصله از ریل)؛ [color] null = رنگ اصلی. */
@Composable
fun BigRing(progress: Float, modifier: Modifier = Modifier, size: Dp = 120.dp, stroke: Dp = 12.dp, color: Color? = null,
            track: Color = MaterialTheme.colorScheme.secondaryContainer, content: @Composable BoxScope.() -> Unit = {}) {
    val cs = MaterialTheme.colorScheme
    val onHeader = LocalContentColor.current == cs.onPrimaryContainer
    XpRing(progress, size, stroke.coerceAtMost(10.dp), modifier,
        color = color ?: (if (onHeader) cs.onPrimaryContainer else cs.primary),
        track = if (onHeader) cs.onPrimaryContainer.copy(alpha = 0.16f) else track, content = content)
}

/** horizontal value bar with subject badge (pass-1 % per subject) */
@Composable
fun SubjectBar(subjectId: String?, title: String, frac: Float, value: String, modifier: Modifier = Modifier) {
    val anim = frac
    val c = subjectInk(subjectId)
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
            XpBar(anim, color = MaterialTheme.colorScheme.primary, thickness = 6.dp)
            @Suppress("UNUSED_VARIABLE") val unused = c
        }
    }
}
