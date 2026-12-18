package com.example.ui.zeroacademy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.zeroacademy.ZeroAcademyProgressSnapshot
import com.example.data.zeroacademy.ZeroTrack
import com.example.data.zeroacademy.zeroAcademyStoreFor
import com.example.ui.calm.CalmCard
import com.example.ui.calm.ScreenPadding
import com.example.ui.calm.StatusPill
import com.example.ui.calm.ThinProgress
import com.example.ui.calm.ds.hairline
import com.example.ui.calm.faDigits
import com.example.ui.calm.readableAccent
import com.example.ui.calm.reading.ArabicAwareText as Text

@Composable
fun rememberZeroAcademyProgress(): ZeroAcademyProgressSnapshot {
    val context = LocalContext.current
    val store = remember(context) { zeroAcademyStoreFor(context) }
    val snap by store.snapshot.collectAsState()
    return snap
}

@Composable
fun ZeroAcademyShowcaseCard(
    onOpenAcademy: (String?) -> Unit,
    modifier: Modifier = Modifier,
    progress: ZeroAcademyProgressSnapshot = rememberZeroAcademyProgress()
) {
    val colors = MaterialTheme.colorScheme
    val accent = colors.primary

    CalmCard(
        modifier = modifier
            .padding(horizontal = ScreenPadding, vertical = 6.dp)
            .testTag("zero_academy_showcase_card"),
        onClick = { onOpenAcademy(null) },
        tonal = true,
        accentBorder = accent.copy(alpha = 0.35f),
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.AutoAwesome,
                contentDescription = "آموزش از صفر مطلق",
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "آکادمی صفرِ مطلق (۵ درس پایه)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
                modifier = Modifier.weight(1f)
            )
            StatusPill(
                text = "${faDigits(progress.totalCompletedCount)} از ${faDigits(progress.totalModulesCount)} گام",
                color = accent
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = "ریاضی، علوم و فنون، عروض و قافیه، عربی و زبان انگلیسی با زبان خودمانی و مثال‌های فراوان از نقطهٔ صفر.",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))
        ThinProgress(fraction = progress.overallFraction, height = 5.dp, barColor = accent)
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ZeroTrack.entries.forEach { track ->
                val tAccent = readableAccent(track.accentColor)
                Surface(
                    onClick = { onOpenAcademy(track.id) },
                    shape = RoundedCornerShape(14.dp),
                    color = colors.surface,
                    border = BorderStroke(hairline(), tAccent.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("zero_academy_quick_${track.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = iconForTrack(track),
                            contentDescription = track.title,
                            tint = tAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = track.shortTitle,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSurface,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SubjectZeroAcademyBanner(
    subjectId: String,
    onOpenTrack: (String) -> Unit,
    modifier: Modifier = Modifier,
    progress: ZeroAcademyProgressSnapshot = rememberZeroAcademyProgress()
) {
    val tracks = remember(subjectId) {
        when (subjectId) {
            "math" -> listOf(ZeroTrack.MATH)
            "fonoon" -> listOf(ZeroTrack.FONOON, ZeroTrack.AROOZ)
            "arabic" -> listOf(ZeroTrack.ARABIC)
            "english" -> listOf(ZeroTrack.ENGLISH)
            else -> emptyList()
        }
    }
    if (tracks.isEmpty()) return

    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        tracks.forEach { track ->
            val accent = readableAccent(track.accentColor)
            val done = progress.trackCompletedCount(track)
            val total = progress.trackTotalCount(track)
            Surface(
                onClick = { onOpenTrack(track.id) },
                shape = RoundedCornerShape(16.dp),
                color = accent.copy(alpha = 0.09f),
                border = BorderStroke(hairline(), accent.copy(alpha = 0.42f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("subject_zero_academy_banner_${track.id}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = iconForTrack(track),
                        contentDescription = track.title,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = track.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface
                        )
                        Text(
                            text = "شروع از سطح صفر با مثال‌های فراوان (${faDigits(done)} از ${faDigits(total)} گام)",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "ورود",
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
