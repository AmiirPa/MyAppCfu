package com.example.ui.calm.art

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.Grade
import com.example.data.curriculum.ZeroLesson
import com.example.ui.calm.SubjectSvgBadge
import com.example.ui.calm.ds.hairline
import com.example.ui.calm.readableAccent
import com.example.ui.calm.reading.ArabicAwareText as Text

/*
 * نمایشگرهای سبک و مینیمال برای کتاب و درس:
 * جایگزین تمام بافت‌های رستری و انیمیشن‌های سنگین با نشان‌های برداری سبک و کارت‌های تمیز.
 */

@Composable
fun BookArt(spec: BookArtSpec, mode: ArtMode, modifier: Modifier = Modifier, animated: Boolean = false) {
    val c = MaterialTheme.colorScheme
    val tint = readableAccent(spec.c1)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = tint.copy(alpha = 0.12f),
        border = BorderStroke(hairline(), tint.copy(alpha = 0.25f)),
        shadowElevation = 0.dp
    ) {}
}

@Composable
fun BookCover(subjectId: String, grade: Grade, modifier: Modifier = Modifier, animated: Boolean = false) {
    val spec = remember(subjectId, grade) { bookArtSpec(subjectId, grade) }
    val tint = readableAccent(spec.c1)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = tint.copy(alpha = 0.11f),
        border = BorderStroke(hairline(), tint.copy(alpha = 0.28f)),
        shadowElevation = 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            SubjectSvgBadge(subjectId = subjectId, size = 34.dp, iconSize = 18.dp)
        }
    }
}

@Composable
fun LessonThumb(lesson: ZeroLesson, modifier: Modifier = Modifier) {
    SubjectSvgBadge(subjectId = lesson.subjectId, size = 40.dp, iconSize = 20.dp, modifier = modifier)
}

@Composable
fun LessonHeroArt(lesson: ZeroLesson, modifier: Modifier = Modifier) = Unit

val HeroArtZone: Dp = HERO_ART_ZONE_DP.dp

@Composable
fun illustrationsOn(): Boolean = false

fun subjectCoverGrade(subjectId: String): Grade = if (subjectId == "philosophy") Grade.G11 else Grade.G10

@Composable
fun SubjectCoverObject(subjectId: String, width: Dp, modifier: Modifier = Modifier, corner: Dp = 8.dp) {
    val shape = RoundedCornerShape(corner)
    Box(
        modifier = modifier
            .width(width)
            .aspectRatio(0.74f)
            .clip(shape),
        contentAlignment = Alignment.Center
    ) {
        SubjectSvgBadge(subjectId = subjectId, size = (width * 0.85f).coerceAtLeast(36.dp), iconSize = (width * 0.42f).coerceAtLeast(18.dp))
    }
}

@Composable
fun BookCoverObject(subjectId: String, grade: Grade, width: Dp, modifier: Modifier = Modifier, corner: Dp = 10.dp) {
    val shape = RoundedCornerShape(corner)
    BookCover(
        subjectId = subjectId,
        grade = grade,
        modifier = modifier
            .width(width)
            .aspectRatio(0.74f)
            .clip(shape)
    )
}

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
    val c = MaterialTheme.colorScheme
    val accent = remember(subjectId, grade) { bookArtSpec(subjectId, grade).c1 }
    MinimalHeroSurface(modifier = modifier, accent = readableAccent(accent), tag = "book_hero_${subjectId}_${grade.name}") {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                GlassIconButton(onClick = onBack, description = "بازگشت")
                Spacer(Modifier.height(10.dp))
                MinimalEyebrow(eyebrow, accent)
                Spacer(Modifier.height(6.dp))
                Text(
                    title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = c.onSurface,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            SubjectSvgBadge(subjectId = subjectId, size = 50.dp, iconSize = 25.dp)
        }
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            HeroBar(fraction, Modifier.weight(1f))
            Spacer(Modifier.width(10.dp))
            Text(
                progressLabel,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = c.onSurfaceVariant
            )
        }
        if (footer != null) {
            Spacer(Modifier.height(10.dp))
            footer()
        }
    }
}
