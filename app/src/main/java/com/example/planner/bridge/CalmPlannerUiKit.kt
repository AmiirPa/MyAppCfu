package com.example.planner.bridge

import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.konkur.planner.bridge.PlannerUiKit

/**
 * The app's own design system («آرام» / مینیمال مدرن: CalmCard, BackHeader, SectionAccentTick, PrimaryAction,
 * SecondaryAction, StatusPill, ThinProgress, EmptyStateView, GemTile, SubjectSvgBadge) handed to the Konkur planner, so
 * every planner screen is drawn with exactly the components of the rest of the app (same cards, corners, borders, press
 * feedback, header and back button, buttons, section titles, pills, progress bars, empty states, icon tiles and subject
 * badges). Every token (minimal-modern on/off, density, corner style, haptics, reduce motion) is read by those
 * components themselves, so a change in «ظاهر» reaches the planner at once.
 */
object CalmPlannerUiKit : PlannerUiKit {

    /**
     * «معلم ۲۸» restyle: in the default look (no LookSkin chosen in «ظاهر») the planner's pills, bars, empty states,
     * icon tiles, subject badges and short segmented controls are the m28 components (ui/m28), like the rest of the
     * app; a chosen LookSkin keeps the calm components. Cards / headers / section titles / buttons go through the calm
     * components, which follow the m28 look themselves.
     */
    @Composable
    private fun m28(): Boolean = com.example.ui.calm.LocalLookSkin.current == null

    @Composable
    override fun Card(modifier: Modifier, onClick: (() -> Unit)?, tonal: Boolean, padding: Dp, content: @Composable ColumnScope.() -> Unit) {
        val c = MaterialTheme.colorScheme
        if (m28() && !compact()) {
            // v68: the planner's cards are the app's m28 cards (FancyCard look: accent wash, side bar, soft lift)
            com.example.ui.m28look.M28Panel(
                modifier = modifier,
                onClick = onClick,
                bar = !tonal,
                container = if (tonal) c.primaryContainer else null,
                contentPadding = padding,
            ) {
                val scope = this
                CompositionLocalProvider(LocalContentColor provides if (tonal) c.onPrimaryContainer else c.onSurface) { scope.content() }
            }
            return
        }
        com.example.ui.calm.CalmCard(
            modifier = modifier,
            onClick = onClick,
            tonal = tonal,
            contentPadding = PaddingValues(padding)
        ) {
            val scope = this
            // the planner's card content reads LocalContentColor (its old tinted cards were white-on-accent)
            CompositionLocalProvider(LocalContentColor provides if (tonal) c.onPrimaryContainer else c.onSurface) { scope.content() }
        }
    }

    @Composable
    override fun Header(title: String, subtitle: String?, onBack: (() -> Unit)?, actions: @Composable RowScope.() -> Unit) {
        if (m28()) {
            // v68: the same gradient header (back arrow, title, subtitle, actions) as every other screen of the app
            com.example.ui.m28.HeroHeader(
                title = title, subtitle = subtitle.orEmpty(), onBack = onBack,
                trailing = { Row(verticalAlignment = Alignment.CenterVertically) { actions() } },
            )
            return
        }
        if (onBack != null) {
            com.example.ui.calm.BackHeader(title = title, subtitle = subtitle, onBack = onBack, trailing = { Row(verticalAlignment = Alignment.CenterVertically) { actions() } })
        } else {
            com.example.ui.calm.ScreenTitle(title = title, subtitle = subtitle, trailing = { Row(verticalAlignment = Alignment.CenterVertically) { actions() } })
        }
    }

    @Composable
    override fun SectionTitle(title: String, modifier: Modifier, action: (@Composable () -> Unit)?) {
        // the app's SectionHeader look (accent tick + bold title; minimal-modern: a small accent title), without its own
        // screen padding — planner screens already pad their content
        val c = MaterialTheme.colorScheme
        if (m28()) {
            // v68: the app's m28 section label (gradient dash + bold label)
            Row(modifier.fillMaxWidth().padding(top = 16.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.foundation.layout.Box(
                    Modifier.size(width = 14.dp, height = 6.dp).clip(androidx.compose.foundation.shape.CircleShape)
                        .background(androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(c.primary, c.secondary)))
                )
                Spacer(Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = c.onSurfaceVariant, maxLines = 3, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                if (action != null) action()
            }
            return
        }
        val minimal = com.example.ui.calm.ds.minimalModern()
        Row(modifier.fillMaxWidth().padding(top = 20.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (!minimal) {
                com.example.ui.calm.SectionAccentTick()
                Spacer(Modifier.width(10.dp))
            }
            Text(
                text = title,
                style = if (minimal) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium,
                fontWeight = if (minimal) FontWeight.SemiBold else FontWeight.Bold,
                color = if (minimal) c.primary else c.onBackground,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (action != null) action()
        }
    }

    @Composable
    override fun PrimaryButton(text: String, modifier: Modifier, icon: ImageVector?, enabled: Boolean, onClick: () -> Unit) =
        if (m28() && !compact()) com.example.ui.m28look.M28Button(text = text, modifier = modifier, primary = true, enabled = enabled, icon = icon, onClick = onClick)
        else com.example.ui.calm.PrimaryAction(text = text, modifier = modifier, enabled = enabled, icon = icon, onClick = onClick)

    @Composable
    override fun SecondaryButton(text: String, modifier: Modifier, icon: ImageVector?, enabled: Boolean, onClick: () -> Unit) =
        if (m28() && !compact()) com.example.ui.m28look.M28Button(text = text, modifier = modifier, primary = false, enabled = enabled, icon = icon, onClick = onClick)
        else com.example.ui.calm.SecondaryAction(text = text, modifier = modifier, enabled = enabled, icon = icon, onClick = onClick)

    @Composable
    override fun Pill(text: String, color: Color, modifier: Modifier) {
        if (m28()) com.example.ui.m28.Pill(text = text, color = color, modifier = modifier)
        else com.example.ui.calm.StatusPill(text = text, color = color, modifier = modifier)
    }

    @Composable
    override fun Progress(fraction: Float, modifier: Modifier, color: Color, height: Dp) =
        if (m28()) com.example.ui.m28.SmoothBar(
            progress = fraction,
            color = if (color == Color.Unspecified) MaterialTheme.colorScheme.primary else color,
            modifier = modifier,
            height = maxOf(height, 6.dp)
        ) else com.example.ui.calm.ThinProgress(
            fraction = fraction, modifier = modifier, height = height,
            barColor = if (color == Color.Unspecified) MaterialTheme.colorScheme.primary else color
        )

    @Composable
    override fun Empty(icon: ImageVector, title: String?, text: String, modifier: Modifier) {
        if (m28()) {
            com.example.ui.m28.EmptyState(icon = icon, title = if (title.isNullOrBlank()) text else title, hint = if (title.isNullOrBlank()) "" else text, modifier = modifier)
            return
        }
        Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            com.example.ui.calm.EmptyStateView(message = if (title.isNullOrBlank()) text else "$title\n$text")
        }
    }

    @Composable
    override fun IconTile(icon: ImageVector, color: Color, size: Dp) {
        val accent = if (color == Color.Unspecified) MaterialTheme.colorScheme.primary else color
        if (m28()) { com.example.ui.m28.IconBadge(icon = icon, color = accent, size = size); return }
        com.example.ui.calm.GemTile(accent = accent, size = size, shape = RoundedCornerShape(size * 0.32f)) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(size * 0.53f))
        }
    }

    @Composable
    override fun SubjectBadge(hostSubjectId: String, size: Dp, modifier: Modifier) {
        if (m28()) com.example.ui.m28.SubjectEmblem(hostSubjectId, size = size, modifier = modifier)
        else com.example.ui.calm.SubjectSvgBadge(subjectId = hostSubjectId, size = size, iconSize = size * 0.55f, modifier = modifier)
    }

    // the «معلم ۲۸» duotone subject icon (ic_m_s_*), as in the app's lesson lists
    override fun subjectIcon(hostSubjectId: String): ImageVector? =
        runCatching { com.example.ui.m28.AppIcons.subject(hostSubjectId) }.getOrNull()
            ?: runCatching { com.example.ui.calm.CalmSvgIcons.forSubject(hostSubjectId) }.getOrNull()

    @Composable
    override fun reduceMotion(): Boolean = !com.example.ui.calm.transitionsEnabled()

    @Composable
    override fun compact(): Boolean = com.example.ui.keypad.LocalKeypadActive.current

    @Composable
    override fun ListRow(title: String, sub: String?, icon: ImageVector?, onClick: () -> Unit): Boolean {
        com.example.ui.calm.GroupRow(title = title, subtitle = sub, icon = icon, onClick = onClick)
        return true
    }

    @Composable
    override fun Segmented(labels: List<String>, selectedIndex: Int, modifier: Modifier, onSelect: (Int) -> Unit): Boolean {
        androidx.compose.foundation.layout.Box(modifier) {
            // m28 sliding pill tabs for short sets; longer sets keep the calm control (it wraps onto two rows)
            if (m28() && labels.size in 1..4 && labels.all { it.length <= 12 }) com.example.ui.m28.SlidingTabs(labels, labels.map { null }, selectedIndex, MaterialTheme.colorScheme.primary, onSelect = onSelect)
            else com.example.ui.calm.Segmented(labels, selectedIndex, "planner_seg", onSelect)
        }
        return true
    }

    @Composable
    override fun controlShape(): androidx.compose.ui.graphics.Shape =
        com.example.ui.calm.LocalLookSkin.current?.buttonShape ?: com.example.ui.calm.ds.Minimal.pill

    @Composable
    override fun fieldShape(): androidx.compose.ui.graphics.Shape =
        com.example.ui.calm.LocalLookSkin.current?.let { RoundedCornerShape(minOf(it.buttonRadius.value, 16f).dp) } ?: RoundedCornerShape(14.dp)

    @Composable
    override fun Skeleton(modifier: Modifier): Boolean {
        com.example.ui.calm.SkeletonBlock(modifier)
        return true
    }
}
