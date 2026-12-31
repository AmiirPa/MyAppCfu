package com.example.ui.m28

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.util.Calendar

/*
 * «معلم ۲۸» app-shell pieces for MyAppCfu (restyle phase 1): the home hero header, the countdown card, the coloured
 * quick tiles, the subject progress rings strip and the lesson reader header (gradient + subject watermark, progress,
 * sliding tabs, count chips). Data-free: callers pass their own values and actions, so no feature moves.
 */

/** Today as «چهارشنبه ۹ دی ۱۴۰۵» (Jalali, Persian digits). */
fun jalaliToday(cal: Calendar = Calendar.getInstance()): String {
    val gy = cal.get(Calendar.YEAR); val gm = cal.get(Calendar.MONTH) + 1; val gd = cal.get(Calendar.DAY_OF_MONTH)
    val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
    val gy2 = if (gm > 2) gy + 1 else gy
    var days = 355666 + 365 * gy + (gy2 + 3) / 4 - (gy2 + 99) / 100 + (gy2 + 399) / 400 + gd + gdm[gm - 1]
    var jy = -1595 + 33 * (days / 12053)
    days %= 12053
    jy += 4 * (days / 1461)
    days %= 1461
    if (days > 365) { jy += (days - 1) / 365; days = (days - 1) % 365 }
    val jm = if (days < 186) 1 + days / 31 else 7 + (days - 186) / 30
    val jd = 1 + if (days < 186) days % 31 else (days - 186) % 30
    val months = arrayOf("فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور", "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند")
    val wd = when (cal.get(Calendar.DAY_OF_WEEK)) {
        Calendar.SATURDAY -> "شنبه"; Calendar.SUNDAY -> "یکشنبه"; Calendar.MONDAY -> "دوشنبه"; Calendar.TUESDAY -> "سه‌شنبه"
        Calendar.WEDNESDAY -> "چهارشنبه"; Calendar.THURSDAY -> "پنجشنبه"; else -> "جمعه"
    }
    return "$wd $jd ${months[jm - 1]} $jy".fa()
}

/** Home header: «سلام» + date, stars backdrop, accent rule and the app mark (launcher icon) on the left. */
@Composable
fun M28HomeHeader(title: String, subtitle: String, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    HeroHeader(
        title = title,
        subtitle = subtitle,
        modifier = modifier.testTag("m28_home_header"),
        trailing = if (Compact.on) null else ({
            AppMark(Modifier.size(52.dp).shadow(6.dp, RoundedCornerShape(30), ambientColor = cs.primary, spotColor = cs.primary))
        }),
    )
}

/** «N روز تا کنکور» card: big day count, date line, a line of this week's study, the book art and a progress ring. */
@Composable
fun M28CountdownCard(
    daysLeft: Int,
    dateLine: String,
    studyLine: String,
    progress: Float,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val cs = MaterialTheme.colorScheme
    FancyCard(modifier = modifier.testTag("m28_countdown_card"), accent = cs.primary, onClick = onClick) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val roomy = maxWidth >= 330.dp // v69: literal «معلم ۲۸» rule (art beside the text from 330dp)
            val tiny = maxWidth < 260.dp // keypad phones (240dp): one compact block, no ring, so the tiles stay on screen
            val ring = 76.dp
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        if (daysLeft >= 0) "${daysLeft.fa()} روز" else "—",
                        style = if (tiny) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black, color = cs.primary,
                    )
                    Text(dateLine.fa(), style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, maxLines = if (tiny) 1 else 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                    if (studyLine.isNotBlank()) {
                        Spacer(Modifier.height(if (tiny) 2.dp else 8.dp))
                        Text(studyLine.fa(), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = cs.onSurface, maxLines = if (tiny) 1 else 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                    }
                }
                if (roomy && !Compact.on) BookArt(76.dp)
                if (!tiny) {
                Spacer(Modifier.width(6.dp))
                ProgressRing(progress, modifier = Modifier.size(ring), stroke = 7.dp) {
                    Text("${animatedInt((progress * 100).toInt(), 1300).fa()}٪", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                } else {
                    Text("${(progress * 100).toInt().fa()}٪", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = cs.primary, maxLines = 1)
                }
            }
        }
    }
}

/** One home quick tile: label, duotone icon, identity hue (index into [IdentityBands]) and its action. */
data class M28Tile(val label: String, val icon: () -> ImageVector, val hue: Int, val tag: String, val onClick: () -> Unit)

/** The «معلم ۲۸» quick-tile grid (≥72dp cells, each tile its own hue). */
@Composable
fun M28QuickTiles(tiles: List<M28Tile>, modifier: Modifier = Modifier) {
    // keypad phones (240dp) get the small grid too: 3 tiles a row instead of 2 oversized ones
    val small = Compact.on || androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp < 300
    AdaptiveGrid(
        tiles.size, minCell = if (small) 60.dp else 72.dp,
        modifier = modifier.padding(horizontal = if (small) 6.dp else 12.dp, vertical = if (small) 2.dp else 4.dp).testTag("m28_quick_tiles"),
        spacing = if (small) 4.dp else 6.dp, maxColumns = 8,
    ) { i ->
        val t = tiles[i]
        M28QuickTile(t.label, t.icon(), IdentityBands[t.hue % IdentityBands.size], Modifier.fillMaxWidth().testTag(t.tag), t.onClick)
    }
}

@Composable
fun M28QuickTile(label: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val compact = Compact.on
    val shape = RoundedCornerShape(if (compact) 12.dp else 20.dp)
    val wash = remember(color) { Brush.verticalGradient(listOf(color.copy(alpha = 0.10f), Color.Transparent)) }
    Column(
        modifier.fillMaxHeight().staggerIn().pressable(onClick)
            .then(if (compact || cs.isDark) Modifier else Modifier.shadow(2.dp, shape, ambientColor = color.copy(alpha = 0.28f), spotColor = color.copy(alpha = 0.28f)))
            .clip(shape)
            .background(cs.surfaceContainer)
            .then(if (compact) Modifier else Modifier.background(wash))
            .border(1.dp, if (compact) cs.outlineVariant else color.copy(alpha = if (cs.isDark) 0.40f else 0.22f), shape)
            .padding(vertical = if (compact) 5.dp else 12.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ColorEmblem(icon, color, if (compact) 28.dp else 40.dp)
        Spacer(Modifier.height(if (compact) 2.dp else 6.dp))
        Text(label.fa(), style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, maxLines = 2, softWrap = true, color = cs.onSurface)
    }
}

/** One subject in the «پیشرفت درس‌های من» strip. */
data class M28SubjectProgress(val id: String, val title: String, val progress: Float, val line: String)

/** Horizontal strip of [SubjectRingCard]s; tap → [onOpen] with the subject id. */
@Composable
fun M28SubjectRings(items: List<M28SubjectProgress>, modifier: Modifier = Modifier, onOpen: (String) -> Unit) {
    val small = Compact.on
    Row(
        modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = if (small) 6.dp else 16.dp, vertical = 4.dp).testTag("m28_subject_rings"),
        horizontalArrangement = Arrangement.spacedBy(if (small) 4.dp else 8.dp),
    ) {
        items.forEachIndexed { i, s ->
            StaggerIndex(i) {
                SubjectRingCard(s.id, s.title, s.progress, s.line, modifier = Modifier.staggerIn()) { onOpen(s.id) }
            }
        }
    }
}

/** A count chip under the lesson tabs («نکات تستی ۱۰» style): icon, label, a count bubble. */
data class M28Chip(val label: String, val icon: ImageVector?, val count: Int?, val tag: String, val onClick: () -> Unit)

/**
 * Lesson reader header in the «معلم ۲۸» style: subject-tinted gradient with the subject icon as a watermark, back
 * arrow, 2–3 line title, subtitle, a progress bar with its line and the subject emblem (with ring), sliding tabs and
 * a row of count chips, closed by a 4dp band in the subject colour. [trailing] holds the page's own buttons.
 */
@Composable
fun M28LessonHeader(
    subjectId: String,
    title: String,
    subtitle: String,
    progress: Float,
    progressLine: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
    tabs: List<Pair<String, ImageVector?>> = emptyList(),
    selectedTab: Int = 0,
    onTab: (Int) -> Unit = {},
    chips: List<M28Chip> = emptyList(),
    below: @Composable () -> Unit = {},
    /** v72: the emblem ring shows the subject's read share (Moalem28: «خوانده‌شده»), the bar the position in the book. */
    emblemProgress: Float? = null,
) {
    val t = subjectTones(subjectId)
    val cs = MaterialTheme.colorScheme
    // v72: literal port of Moalem28 LessonScreen's HeroHeader block (NotesScreens.kt).
    HeroHeader(
        title = title,
        subtitle = subtitle,
        modifier = modifier.testTag("m28_lesson_header"),
        onBack = onBack,
        tint = t.text,
        tint2 = t.band2,
        icon = subjectIcon(subjectId),
        trailing = trailing,
        compactTitleLines = 1,
    ) {
        val compact = Compact.on
        // Small screens: the subtitle already says «درس x از n»; the progress row is dropped to save height.
        if (!compact) {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                SubjectEmblem(subjectIcon(subjectId), t, 46.dp, emblemProgress ?: progress)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    SmoothBar(progress, color = t.text)
                    Spacer(Modifier.height(4.dp))
                    Text(progressLine.fa(), style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant, maxLines = 1)
                }
            }
        }
        if (tabs.size > 1 || chips.isNotEmpty()) {
            Spacer(Modifier.height(if (compact) 3.dp else 10.dp))
            // Segmented tabs with a sliding indicator (درسنامه / حفظی‌ها).
            SlidingTabs(tabs.map { it.first }, tabs.map { it.second }, selectedTab, t.text, Modifier.testTag("m28_lesson_tabs"), onTab)
        }
        if (chips.isNotEmpty()) {
            Spacer(Modifier.height(if (compact) 3.dp else 8.dp))
            M28StudyChips(chips, t)
        }
        below()
    }
}

/** Literal port of Moalem28 `StudyChips` (LessonExtras.kt): equal-width pills, icon (not on small screens), label, count. */
@Composable
private fun M28StudyChips(chips: List<M28Chip>, tones: SubjectTones) {
    val cs = MaterialTheme.colorScheme
    val compact = Compact.on
    // Narrow or large-font phones: no chip icons, so the labels are not cut («بخ…»).
    val conf = androidx.compose.ui.platform.LocalConfiguration.current
    val noIcons = compact || conf.screenWidthDp < 380 || conf.fontScale > 1.15f
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp)) {
        chips.forEach { c ->
            val shape = RoundedCornerShape(50)
            val fg = tones.text
            Row(
                Modifier.weight(1f).heightIn(min = if (compact) 30.dp else 36.dp).testTag(c.tag).focusRing(shape).clip(shape)
                    .background(tones.text.copy(alpha = if (cs.isDark) 0.14f else 0.08f))
                    .border(1.dp, tones.text.copy(alpha = 0.45f), shape)
                    .clickable(onClick = c.onClick)
                    .padding(horizontal = if (compact) 4.dp else 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center,
            ) {
                if (!noIcons && c.icon != null) { Icon(c.icon, null, Modifier.size(16.dp), tint = fg); Spacer(Modifier.width(3.dp)) }
                Text(c.label.fa(), color = fg, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                c.count?.let { n ->
                    Spacer(Modifier.width(4.dp))
                    Box(
                        Modifier.clip(CircleShape).background(tones.text.copy(alpha = 0.16f)).padding(horizontal = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) { Text(n.fa(), color = fg, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1) }
                }
            }
        }
    }
}

/** Plain «معلم ۲۸» screen header for a pushed page (no list): back arrow, title, subtitle. */
@Composable
fun M28PageHeader(title: String, subtitle: String = "", onBack: (() -> Unit)? = null, tint: Color = MaterialTheme.colorScheme.primary, trailing: (@Composable () -> Unit)? = null) {
    HeroHeader(title = title, subtitle = subtitle, onBack = onBack, tint = tint, trailing = trailing)
}
