package com.example.ui.m28

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Public
import androidx.compose.foundation.clickable
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import com.example.ui.calm.reading.ArabicAwareText as Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/*
 * Batch-1 additions (restyle «عین معلم ۲۸»): the «معلم ۲۸» subject tile (NotesScreens.SubjectTile), the numbered
 * chapter card of a subject page, the «بیشتر» list card (FancyCard + IconBadge) and the home «این هفته» card
 * (HomeScreen.WeekCard). Pure UI: callers hand in their own data.
 */

/**
 * Subject tile of the «درسنامه‌ها» list: a gradient band in the subject's colours with its emblem disc, title and
 * percentage in white, then an info line, an optional badge chip and the progress bar.
 */
@Composable
fun M28SubjectTile(
    id: String,
    title: String,
    line: String,
    progress: Float?,
    modifier: Modifier = Modifier,
    badge: String? = null,
    icon: ImageVector = AppIcons.subject(id),
    /** v77: Moalem28 SubjectTile `share` — the ShareBadge label (globe = common to all, groups = several). */
    share: String? = null,
    shareAll: Boolean = true,
    onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val small = Compact.on
    val tn = subjectTones(id)
    val shape = RoundedCornerShape(if (small) 10.dp else 20.dp)
    Column(
        modifier.fillMaxWidth().staggerIn().pressable(onClick)
            .then(if (small || cs.isDark) Modifier else Modifier.shadow(3.dp, shape, ambientColor = tn.text.copy(alpha = 0.30f), spotColor = tn.text.copy(alpha = 0.30f)))
            .clip(shape)
            .background(cs.surfaceContainerLow)
            .border(1.dp, tn.text.copy(alpha = if (small) 0.8f else 0.35f), shape),
    ) {
        Row(
            Modifier.fillMaxWidth().bandBackground(tn).padding(horizontal = if (small) 7.dp else 12.dp, vertical = if (small) 5.dp else 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(if (small) 28.dp else 40.dp).clip(CircleShape).background(Color.White.copy(alpha = if (small) 0f else 0.20f))
                    .border(if (small) 0.dp else 1.dp, Color.White.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center,
            ) { Icon(icon, null, tint = tn.onBand, modifier = Modifier.size(if (small) 22.dp else 24.dp)) }
            Spacer(Modifier.width(if (small) 6.dp else 10.dp))
            Text(title.fa(), Modifier.weight(1f), fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleSmall, color = tn.onBand, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (progress != null) {
                Spacer(Modifier.width(6.dp))
                Text("${(progress.coerceIn(0f, 1f) * 100).toInt().fa()}٪", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black, color = tn.onBand)
            }
        }
        Column(Modifier.padding(horizontal = if (small) 8.dp else 14.dp, vertical = if (small) 5.dp else 10.dp)) {
            if (line.isNotBlank()) Text(line.fa(), style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (!badge.isNullOrBlank()) M28BadgeChip(badge, tn.text, Modifier.padding(top = 4.dp))
            if (!share.isNullOrBlank()) M28ShareBadge(share, shareAll, Modifier.padding(top = 4.dp))
            if (progress != null) {
                Spacer(Modifier.height(if (small) 5.dp else 8.dp))
                SmoothBar(progress, color = tn.text, height = if (small) 5.dp else 7.dp)
            }
        }
    }
}

/** The small outlined chip under a subject tile («مشترک در همه آزمون‌ها» style). */
@Composable
fun M28BadgeChip(text: String, color: Color, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(50)
    Box(
        modifier.clip(shape).background(lerpColor(cs.surfaceContainerLow, color, if (cs.isDark) 0.16f else 0.08f))
            .border(1.dp, color.copy(alpha = 0.40f), shape).padding(horizontal = 12.dp, vertical = 4.dp),
    ) { Text(text.fa(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = cs.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis) }
}

/**
 * A chapter / lesson card of a subject page: the number on a disc in the subject colour (a read one shows a check on
 * the subject gradient), title, a tags line in the subject colour and an optional trailing slot.
 */
@Composable
fun M28ChapterCard(
    number: Int?,
    title: String,
    line: String,
    done: Boolean,
    tones: SubjectTones,
    modifier: Modifier = Modifier,
    progress: Float? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)?,
) {
    val col = tones.text
    FancyCard(modifier = modifier, onClick = onClick, accent = col) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(34.dp).clip(CircleShape).then(
                    if (done) Modifier.bandBackground(tones, decor = false)
                    else Modifier.background(col.copy(alpha = 0.15f)).border(1.5.dp, col.copy(alpha = 0.55f), CircleShape),
                ),
                contentAlignment = Alignment.Center,
            ) {
                if (done) Icon(Icons.Rounded.CheckCircle, null, tint = tones.onBand, modifier = Modifier.size(20.dp))
                else if (number != null) Text(number.fa(), color = col, fontWeight = FontWeight.Black, style = MaterialTheme.typography.labelLarge)
                else Box(Modifier.size(8.dp).clip(CircleShape).background(col))
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(title.fa(), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, maxLines = 4, overflow = TextOverflow.Ellipsis)
                if (line.isNotBlank()) Text(line.fa(), style = MaterialTheme.typography.labelSmall, color = col, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (progress != null && progress > 0f) {
                    Spacer(Modifier.height(6.dp))
                    SmoothBar(progress, color = col, height = 5.dp)
                }
            }
            if (trailing != null) { Spacer(Modifier.width(6.dp)); trailing() }
        }
    }
}

/** One row of the «بیشتر» page: a FancyCard with an icon badge, a bold title and a subtitle. */
@Composable
fun M28ListCard(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    color: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)?,
) {
    FancyCard(modifier = modifier, onClick = onClick, accent = color) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (Compact.on) IconBadge(icon, color, 32.dp) else ColorEmblem(icon, color, 46.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title.fa(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface, maxLines = 3, overflow = TextOverflow.Ellipsis)
                if (!subtitle.isNullOrBlank()) Text(subtitle.fa(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3, overflow = TextOverflow.Ellipsis)
            }
            if (trailing != null) { Spacer(Modifier.width(8.dp)); trailing() }
        }
    }
}

/**
 * Home «این هفته» card (HomeScreen.WeekCard of «معلم ۲۸»): minutes per day Saturday…Friday as bars (today in the
 * gradient), the week's total, and three stat chips (streak, lessons this week, quizzes). With nothing recorded yet,
 * the seedling art and one line that points at the timer and the lessons.
 *
 * @param minutes seven values, Saturday first. @param today index of today in [minutes] (0 = Saturday).
 */
@Composable
fun M28WeekCard(
    minutes: List<Int>,
    today: Int,
    streak: Int,
    lessonsWeek: Int,
    quizzesWeek: Int,
    modifier: Modifier = Modifier,
    studiedDays: Set<Int> = emptySet(),
    onClick: (() -> Unit)? = null,
) {
    val cs = MaterialTheme.colorScheme
    val small = Compact.on
    val tones = tonesOf(IdentityBands[5])
    val weekMinutes = minutes.sum()
    val empty = weekMinutes <= 0 && streak <= 0 && lessonsWeek <= 0 && quizzesWeek <= 0 && studiedDays.isEmpty()
    FancyCard(modifier = modifier.testTag("m28_week_card"), onClick = onClick, accent = tones.text) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("این هفته", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
            Text("${animatedInt(weekMinutes).fa()} دقیقه", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = tones.text)
        }
        Spacer(Modifier.height(if (small) 4.dp else 8.dp))
        if (empty) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!small) { SeedlingArt(76.dp); Spacer(Modifier.width(10.dp)) }
                Column(Modifier.weight(1f)) {
                    Text("هنوز مطالعه‌ای ثبت نشده", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        "تایمر را بزن یا اولین درس را بخوان و کامل کن؛ نمودار هفته و زنجیرهٔ روزها از همین‌جا رشد می‌کند.",
                        style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant,
                    )
                }
            }
            return@FancyCard
        }
        // A studied day without timer minutes still shows (as a dot in the subject colour, not an invented bar).
        WeekBars(minutes, today, tones, height = if (small) 48.dp else 80.dp)
        if (studiedDays.isNotEmpty()) {
            Row(Modifier.fillMaxWidth()) {
                for (i in 0 until 7) {
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        if (i in studiedDays && minutes.getOrElse(i) { 0 } <= 0) {
                            Box(Modifier.padding(top = 2.dp).size(6.dp).clip(CircleShape).background(tones.text))
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(if (small) 4.dp else 10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(if (small) 4.dp else 6.dp), modifier = Modifier.fillMaxWidth()) {
            StatChip(AppIcons.TabFreq, "$streak", "روز پیاپی", IdentityBands[2], Modifier.weight(1f))
            StatChip(AppIcons.Notes, "$lessonsWeek", "درس این هفته", IdentityBands[1], Modifier.weight(1f))
            StatChip(AppIcons.Test, "$quizzesWeek", "آزمون", IdentityBands[3], Modifier.weight(1f))
        }
    }
}

/**
 * v77: literal Moalem28 Motion.ShareBadge: «همه» on the primary container (globe), «N رشته» on the secondary container
 * (groups), 1 dp border at 35 %, labelSmall Black. The shimmer of the big variant is left out (no endless animation).
 */
@Composable
fun M28ShareBadge(label: String, all: Boolean = true, modifier: Modifier = Modifier, big: Boolean = false, onClick: (() -> Unit)? = null) {
    if (label.isBlank()) return
    val cs = MaterialTheme.colorScheme
    val bg = if (all) cs.primaryContainer else cs.secondaryContainer
    val fg = if (all) cs.onPrimaryContainer else cs.onSecondaryContainer
    Row(
        modifier.clip(CircleShape)
            .background(bg)
            .border(1.dp, (if (all) cs.primary else cs.secondary).copy(alpha = 0.35f), CircleShape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = if (big) 12.dp else 8.dp, vertical = if (big) 5.dp else 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        androidx.compose.material3.Icon(
            if (all) androidx.compose.material.icons.Icons.Rounded.Public else androidx.compose.material.icons.Icons.Rounded.Groups,
            null, tint = fg, modifier = Modifier.size(if (big) 16.dp else 13.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(label.fa(), color = fg, style = if (big) MaterialTheme.typography.labelLarge else MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black, maxLines = 1)
    }
}
