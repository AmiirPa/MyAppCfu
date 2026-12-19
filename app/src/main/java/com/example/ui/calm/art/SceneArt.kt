package com.example.ui.calm.art

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.calm.reading.ArabicAwareText as Text

/*
 * نشان‌های تمیز و سبک به‌جای صحنه‌های Canvas سنگین و متحرک.
 */

@Composable
fun StudyDeskScene(modifier: Modifier = Modifier, night: Boolean = false) = Unit

@Composable
fun StreakFlame(modifier: Modifier = Modifier, lit: Boolean = true) {
    val c = MaterialTheme.colorScheme
    val warmFlame = Color(0xFFD97706)
    Box(
        modifier = modifier.then(
            if (lit) Modifier.drawBehind {
                val r = size.minDimension * 0.72f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(warmFlame.copy(alpha = 0.24f), Color.Transparent),
                        center = center,
                        radius = r
                    ),
                    radius = r,
                    center = center
                )
            } else Modifier
        ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.LocalFireDepartment,
            contentDescription = null,
            tint = if (lit) warmFlame else c.onSurfaceVariant.copy(alpha = 0.45f),
            modifier = Modifier.fillMaxSize(0.82f)
        )
    }
}

@Composable
fun AchievementBadge(modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.tertiary, earned: Boolean = true) {
    val c = MaterialTheme.colorScheme
    val tint = if (earned) color else c.onSurfaceVariant.copy(alpha = 0.45f)
    Box(
        modifier
            .clip(CircleShape)
            .background(tint.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.EmojiEvents,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.fillMaxSize(0.54f)
        )
    }
}

@Composable
fun TrophyArt(modifier: Modifier = Modifier) = Unit

@Composable
fun EmptySearchArt(modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    Box(
        modifier
            .clip(CircleShape)
            .background(c.surfaceContainerHigh),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Outlined.Search, contentDescription = null, tint = c.onSurfaceVariant, modifier = Modifier.fillMaxSize(0.5f))
    }
}

@Composable
fun EmptyBoxArt(modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    Box(
        modifier
            .clip(CircleShape)
            .background(c.surfaceContainerHigh),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Outlined.Inbox, contentDescription = null, tint = c.onSurfaceVariant, modifier = Modifier.fillMaxSize(0.5f))
    }
}

@Composable
fun PracticeTargetArt(modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    Box(
        modifier
            .clip(CircleShape)
            .background(c.primary.copy(alpha = 0.10f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Outlined.TrackChanges, contentDescription = null, tint = c.primary, modifier = Modifier.fillMaxSize(0.52f))
    }
}

@Composable
fun PageFlipBookArt(modifier: Modifier = Modifier, accent: Color = MaterialTheme.colorScheme.primary) {
    val c = MaterialTheme.colorScheme
    Box(modifier, contentAlignment = Alignment.Center) {
        Icon(Icons.AutoMirrored.Outlined.MenuBook, contentDescription = null, tint = c.onSurfaceVariant, modifier = Modifier.fillMaxSize(0.52f))
    }
}

@Composable
fun PlannerCalendarArt(modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    Box(
        modifier
            .clip(CircleShape)
            .background(c.primary.copy(alpha = 0.10f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = c.primary, modifier = Modifier.fillMaxSize(0.52f))
    }
}

@Composable
fun GearsArt(modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    Box(
        modifier
            .clip(CircleShape)
            .background(c.surfaceContainerHigh),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Outlined.Settings, contentDescription = null, tint = c.onSurfaceVariant, modifier = Modifier.fillMaxSize(0.52f))
    }
}

@Composable
fun BookmarkHeartArt(modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    Box(
        modifier
            .clip(CircleShape)
            .background(c.primary.copy(alpha = 0.10f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Outlined.BookmarkBorder, contentDescription = null, tint = c.primary, modifier = Modifier.fillMaxSize(0.52f))
    }
}

@Composable
fun ConfettiArt(modifier: Modifier = Modifier, count: Int = 22) = Unit

@Composable
fun AvatarOrbitArt(initial: String, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    Box(
        modifier
            .clip(CircleShape)
            .background(c.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = c.onPrimaryContainer
        )
    }
}

@Composable
fun BouncingDots(modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.primary) {
    Box(modifier, contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            color = color,
            strokeWidth = 2.dp
        )
    }
}
