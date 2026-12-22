package com.example.ui.zeroacademy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.zeroacademy.ZeroAcademyCatalog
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
fun ZeroAcademyGroupRow(
    onOpenAcademy: (String?) -> Unit,
    modifier: Modifier = Modifier,
    progress: ZeroAcademyProgressSnapshot = rememberZeroAcademyProgress()
) {
    val accent = MaterialTheme.colorScheme.primary
    com.example.ui.calm.GroupRow(
        title = "آکادمی منفی صفر (${faDigits(ZeroAcademyCatalog.tracks.size)} درس کامل)",
        subtitle = "${faDigits(ZeroAcademyCatalog.modules.size)} مبحث و ${faDigits(ZeroAcademyCatalog.totalExamplesCount)} مثال از منفی صفر + تقلب‌نامه",
        icon = Icons.Outlined.AutoAwesome,
        tint = accent,
        trailingText = "${faDigits(progress.totalCompletedCount)}/${faDigits(progress.totalModulesCount)}",
        onClick = { onOpenAcademy(null) },
        modifier = modifier.testTag("zero_academy_showcase_card")
    )
}

@Composable
fun ZeroAcademyShowcaseCard(
    onOpenAcademy: (String?) -> Unit,
    modifier: Modifier = Modifier,
    progress: ZeroAcademyProgressSnapshot = rememberZeroAcademyProgress()
) {
    com.example.ui.calm.GroupCard(modifier = modifier.padding(vertical = 4.dp)) {
        ZeroAcademyGroupRow(onOpenAcademy = onOpenAcademy, progress = progress)
    }
}

fun zeroTracksForSubject(subjectId: String): List<ZeroTrack> = when (subjectId) {
    "math" -> listOf(ZeroTrack.MATH)
    "fonoon" -> listOf(ZeroTrack.FONOON, ZeroTrack.AROOZ)
    "arabic" -> listOf(ZeroTrack.ARABIC)
    "english" -> listOf(ZeroTrack.ENGLISH)
    "philosophy" -> listOf(ZeroTrack.PHILOSOPHY)
    "sociology" -> listOf(ZeroTrack.SOCIOLOGY)
    "history" -> listOf(ZeroTrack.HISTORY)
    "geography" -> listOf(ZeroTrack.GEOGRAPHY)
    "psychology" -> listOf(ZeroTrack.PSYCHOLOGY)
    "economics" -> listOf(ZeroTrack.ECONOMICS)
    "farsi" -> listOf(ZeroTrack.FARSI)
    "dini" -> listOf(ZeroTrack.DINI)
    "farhangian" -> listOf(ZeroTrack.FARHANGIAN)
    "social_identity" -> listOf(ZeroTrack.SOCIAL_IDENTITY)
    "general_humanities" -> listOf(ZeroTrack.HEALTH)
    else -> emptyList()
}

@Composable
fun SubjectZeroAcademyGroupRows(
    tracks: List<ZeroTrack>,
    onOpenTrack: (String) -> Unit,
    showLeadingDivider: Boolean = false,
    progress: ZeroAcademyProgressSnapshot = rememberZeroAcademyProgress()
) {
    tracks.forEachIndexed { idx, track ->
        if (idx > 0 || showLeadingDivider) com.example.ui.calm.GroupDivider()
        val accent = readableAccent(track.accentColor)
        val done = progress.trackCompletedCount(track)
        val total = progress.trackTotalCount(track)
        com.example.ui.calm.GroupRow(
            title = track.title,
            subtitle = "شروع از سطح صفر با مثال‌های فراوان",
            icon = iconForTrack(track),
            tint = accent,
            trailingText = "${faDigits(done)}/${faDigits(total)} گام",
            onClick = { onOpenTrack(track.id) },
            modifier = Modifier.testTag("subject_zero_academy_banner_${track.id}")
        )
    }
}

@Composable
fun SubjectZeroAcademyBanner(
    subjectId: String,
    onOpenTrack: (String) -> Unit,
    modifier: Modifier = Modifier,
    progress: ZeroAcademyProgressSnapshot = rememberZeroAcademyProgress()
) {
    val tracks = remember(subjectId) { zeroTracksForSubject(subjectId) }
    if (tracks.isEmpty()) return
    com.example.ui.calm.GroupCard(modifier = modifier.padding(vertical = 4.dp)) {
        SubjectZeroAcademyGroupRows(tracks = tracks, onOpenTrack = onOpenTrack, progress = progress)
    }
}
