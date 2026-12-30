package com.example.ui.calm.art

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.calm.SubjectSvgBadge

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
            glow = accent.copy(alpha = 0.12f)
        )
    }
}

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

@Composable
fun SubjectIllustration(subjectId: String, modifier: Modifier = Modifier, accent: Color? = null) {
    // «معلم ۲۸»: the subject emblem (gradient tile + duotone subject icon) in the default look.
    if (com.example.ui.calm.LocalLookSkin.current == null) {
        androidx.compose.foundation.layout.Box(modifier) { com.example.ui.m28.SubjectEmblem(subjectId, size = 44.dp) }
        return
    }
    SubjectSvgBadge(subjectId = subjectId, size = 44.dp, iconSize = 22.dp, modifier = modifier)
}

@Composable
fun SubjectKindIllustration(kind: SubjectArtKind, modifier: Modifier = Modifier, accent: Color = MaterialTheme.colorScheme.primary) {
    val subjectId = when (kind) {
        SubjectArtKind.LITERATURE -> "farsi"
        SubjectArtKind.ARABIC -> "arabic"
        SubjectArtKind.MATH -> "math"
        SubjectArtKind.HISTORY -> "history"
        SubjectArtKind.GEOGRAPHY -> "geography"
        SubjectArtKind.SOCIOLOGY -> "sociology"
        SubjectArtKind.PHILOSOPHY -> "philosophy"
        SubjectArtKind.PSYCHOLOGY -> "psychology"
        SubjectArtKind.ECONOMICS -> "economics"
        SubjectArtKind.RELIGION -> "dini"
        SubjectArtKind.FONOON -> "fonoon"
        SubjectArtKind.LANGUAGE -> "english"
        SubjectArtKind.GENERAL -> "farhangian"
    }
    if (com.example.ui.calm.LocalLookSkin.current == null) {
        androidx.compose.foundation.layout.Box(modifier) { com.example.ui.m28.SubjectEmblem(subjectId, size = 44.dp) }
        return
    }
    SubjectSvgBadge(subjectId = subjectId, size = 44.dp, iconSize = 22.dp, modifier = modifier)
}

internal fun DrawScope.glowDisc(p: ArtPalette, scaleK: Float = 1f) = Unit

internal fun DrawScope.drawTrimmed(path: Path, fraction: Float, color: Color, width: Float) {
    val pm = PathMeasure()
    pm.setPath(path, false)
    val out = Path()
    pm.getSegment(0f, pm.length * fraction.coerceIn(0f, 1f), out, true)
    drawPath(out, color, style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round))
}
