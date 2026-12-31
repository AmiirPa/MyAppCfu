package com.example.ui.calm

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.calm.art.MinimalEyebrow
import com.example.ui.calm.art.MinimalHeroSurface
import com.example.ui.calm.ds.Minimal
import com.example.ui.calm.ds.Radius
import com.example.ui.calm.ds.Space
import com.example.ui.calm.ds.hairline
import com.example.ui.calm.reading.ArabicAwareText as Text

/**
 * صفحهٔ خوش‌آمد اولین اجرا: «از کجا شروع کنیم؟»
 */
@Composable
fun StartLevelOnboarding(
    hasFromZeroLessons: Boolean,
    onChoose: (StartLevel) -> Unit,
    onLevelCheck: () -> Unit
) {
    if (m28Look()) { M28StartPick(hasFromZeroLessons, onChoose, onLevelCheck); return }
    val c = MaterialTheme.colorScheme
    Box(
        Modifier
            .fillMaxSize()
            .background(c.background)
            .safeDrawingPadding()
            .testTag("start_level_onboarding"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            Modifier
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Space.screen, vertical = Space.xxl),
            verticalArrangement = Arrangement.spacedBy(Space.m)
        ) {
            MinimalHeroSurface(tag = "onboarding_hero") {
                MinimalEyebrow("خوش آمدی", c.primary)
                Spacer(Modifier.height(Space.s))
                Text(
                    "از کجا شروع کنیم؟",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = c.onSurface
                )
                Spacer(Modifier.height(Space.xs))
                Text(
                    "مسیر مطالعه‌ات را بر اساس همین انتخاب می‌چینم. هر وقت خواستی از «امروز» یا تنظیمات عوضش کن.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(Space.xs))
            ChoiceCard(
                icon = Icons.Outlined.Spa,
                title = if (hasFromZeroLessons) StartLevel.FROM_ZERO.title else "از پایه‌های لازم شروع می‌کنم",
                subtitle = if (hasFromZeroLessons) "هیچ پیش‌زمینه‌ای لازم نیست؛ اول «پایه از صفر» و پایه‌های دهم، بعد کتاب‌ها."
                else "اول درس‌های کلیدی دهم که بنای یازدهم و دوازدهم‌اند، بعد بقیهٔ کتاب‌ها.",
                emphasized = true,
                tag = "onboarding_from_zero",
                onClick = { onChoose(StartLevel.FROM_ZERO) }
            )
            ChoiceCard(
                icon = Icons.Outlined.AutoStories,
                title = StartLevel.KNOWS_BASICS.title,
                subtitle = StartLevel.KNOWS_BASICS.subtitle,
                emphasized = false,
                tag = "onboarding_knows_basics",
                onClick = { onChoose(StartLevel.KNOWS_BASICS) }
            )
            ChoiceCard(
                icon = Icons.Outlined.Quiz,
                title = "مطمئن نیستم؛ سطحم را بسنج",
                subtitle = "چند پرسش کوتاه، بعد پیشنهاد نقطهٔ شروع.",
                emphasized = false,
                tag = "onboarding_level_check",
                onClick = onLevelCheck
            )
            Spacer(Modifier.height(Space.s))
            TextButton(onClick = { onChoose(StartLevel.KNOWS_BASICS) }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("بعداً", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun ChoiceCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    emphasized: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    val c = MaterialTheme.colorScheme
    val isDark = c.background.red < 0.5f
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(Minimal.card),
        color = if (emphasized) c.primaryContainer else if (isDark) c.surfaceContainerLow else c.surfaceContainerLowest,
        border = if (emphasized) null else BorderStroke(hairline(), c.outlineVariant.copy(alpha = if (isDark) 0.7f else 0.8f)),
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth().testTag(tag)
    ) {
        Row(Modifier.padding(Space.l), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(Radius.s))
                    .background(if (emphasized) c.surface.copy(alpha = 0.7f) else c.primary.copy(alpha = 0.10f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = if (emphasized) c.onPrimaryContainer else c.primary, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(Space.m))
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (emphasized) c.onPrimaryContainer else c.onSurface
                )
                Spacer(Modifier.height(Space.xxs))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (emphasized) c.onPrimaryContainer.copy(alpha = 0.85f) else c.onSurfaceVariant
                )
            }
        }
    }
}


/**
 * v75: first run in the Moalem28 look = literal port of Moalem28 AppRoot.JobPick (centred scrolling Column, padding 24,
 * width ≤ 640dp, headlineSmall bold question + bodyMedium line, one tertiary FancyCard for the side question
 * («مدرک روانشناسی داری؟» → «مطمئن نیستم؟» level check), then one FancyCard with a titleMedium bold title per choice).
 * MyAppCfu has no jobs: the choices are its start levels.
 */
@Composable
private fun M28StartPick(hasFromZeroLessons: Boolean, onChoose: (StartLevel) -> Unit, onLevelCheck: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxSize().background(cs.background).safeDrawingPadding().verticalScroll(rememberScrollState())
            .padding(24.dp).wrapContentWidth().widthIn(max = 640.dp).testTag("start_level_onboarding"),
        verticalArrangement = Arrangement.Center,
    ) {
        androidx.compose.material3.Text("از کجا شروع می‌کنی؟", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        androidx.compose.material3.Text("مسیر مطالعه و درس‌های «امروز» بر اساس همین انتخاب چیده می‌شود. بعداً از «ظاهر و تنظیمات» قابل تغییر است.", style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp, bottom = 12.dp))
        com.example.ui.m28.FancyCard(modifier = Modifier.testTag("onboarding_level_check"), onClick = onLevelCheck, accent = cs.tertiary) {
            androidx.compose.material3.Text("مطمئن نیستی؟", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = cs.tertiary)
            androidx.compose.material3.Text("با چند پرسش کوتاه ببین از کجا شروع کنی", style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.size(10.dp))
        com.example.ui.m28.FancyCard(modifier = Modifier.testTag("onboarding_from_zero"), onClick = { onChoose(StartLevel.FROM_ZERO) }) {
            androidx.compose.material3.Text(if (hasFromZeroLessons) StartLevel.FROM_ZERO.title else "از پایه‌های لازم شروع می‌کنم", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        com.example.ui.m28.FancyCard(modifier = Modifier.testTag("onboarding_knows_basics"), onClick = { onChoose(StartLevel.KNOWS_BASICS) }) {
            androidx.compose.material3.Text(StartLevel.KNOWS_BASICS.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}
