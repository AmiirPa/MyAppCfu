package com.example.ui.calm

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.ui.svgtext.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.calm.ds.Radius
import com.example.ui.calm.ds.Space

/**
 * صفحهٔ خوش‌آمد اولین اجرا: «از کجا شروع کنیم؟»
 *  • «از صفر شروع می‌کنم» → امروز اول درس‌های «پایه از صفر» و پایه‌های لازم را پیشنهاد می‌دهد.
 *  • «پایه‌ها را بلدم» → مستقیم درس‌های کتاب.
 *  • «سنجش سطح» → آزمون تشخیصی (سطح شروع «از صفر» ثبت می‌شود تا نتیجهٔ سنجش آن را تنظیم کند).
 * گزینهٔ «از صفر» فقط وقتی با این عنوان نشان داده می‌شود که برنامه واقعاً درس «پایه از صفر» داشته باشد.
 */
@Composable
fun StartLevelOnboarding(
    hasFromZeroLessons: Boolean,
    onChoose: (StartLevel) -> Unit,
    onLevelCheck: () -> Unit
) {
    if (com.example.ui.theme.isWashUi()) com.example.ui.wash.WashStartLevelOnboarding(hasFromZeroLessons, onChoose, onLevelCheck) else if (com.example.ui.theme.isMinimalUi()) StartLevelOnboardingMinimal(hasFromZeroLessons = hasFromZeroLessons, onChoose = onChoose, onLevelCheck = onLevelCheck) else StartLevelOnboardingClassic(hasFromZeroLessons = hasFromZeroLessons, onChoose = onChoose, onLevelCheck = onLevelCheck)
}

@Composable
private fun StartLevelOnboardingClassic(
    hasFromZeroLessons: Boolean,
    onChoose: (StartLevel) -> Unit,
    onLevelCheck: () -> Unit
) {
    val c = MaterialTheme.colorScheme
    Box(
        Modifier
            .fillMaxSize()
            .background(c.background)
            .safeDrawingPadding()
            .testTag("start_level_onboarding"),
        contentAlignment = Alignment.TopCenter
    ) {
        // v7 فوق‌گرافیکی ۲: پس‌زمینهٔ شفق متحرک (با کاهش حرکت ایستا)
        com.example.ui.calm.art.AuroraBlobs(Modifier.fillMaxSize(), intensity = 0.8f)
        Column(
            Modifier
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Space.screen, vertical = Space.xxl),
            verticalArrangement = Arrangement.spacedBy(Space.m)
        ) {
            com.example.ui.calm.art.IllustratedHero(
                title = "از کجا شروع کنیم؟",
                eyebrow = "سلام 👋",
                subtitle = "مسیر مطالعه‌ات را بر اساس همین انتخاب می‌چینم. هر وقت خواستی از «امروز» یا تنظیمات عوضش کن.",
                accent = c.primary,
                artSize = 132.dp,
                minHeight = 220.dp,
                tag = "onboarding_hero",
                art = { m -> com.example.ui.calm.art.StudyDeskScene(m, night = c.background.red < 0.5f) },
                footer = {
                    com.example.ui.calm.art.SteppingPathArt(
                        done = 1, total = 7, accent = c.primary, onDark = true,
                        modifier = Modifier.fillMaxWidth().height(56.dp)
                    )
                }
            )
            Spacer(Modifier.height(Space.s))
            ChoiceCard(
                icon = Icons.Outlined.Spa,
                title = if (hasFromZeroLessons) StartLevel.FROM_ZERO.title else "از پایه‌های لازم شروع می‌کنم",
                subtitle = if (hasFromZeroLessons) "هیچ پیش‌زمینه‌ای لازم نیست؛ اول «پایه از صفر» و پایه‌های دهم، بعد کتاب‌ها."
                else "اول درس‌های کلیدی دهم که بنای یازدهم و دوازدهم‌اند، بعد بقیهٔ کتاب‌ها.",
                emphasized = true,
                art = { m -> com.example.ui.calm.art.PageFlipBookArt(m) },
                tag = "onboarding_from_zero",
                onClick = { onChoose(StartLevel.FROM_ZERO) }
            )
            ChoiceCard(
                icon = Icons.Outlined.AutoStories,
                title = StartLevel.KNOWS_BASICS.title,
                subtitle = StartLevel.KNOWS_BASICS.subtitle,
                emphasized = false,
                art = { m -> com.example.ui.calm.art.SubjectKindIllustration(com.example.ui.calm.art.SubjectArtKind.GENERAL, m, c.secondary) },
                tag = "onboarding_knows_basics",
                onClick = { onChoose(StartLevel.KNOWS_BASICS) }
            )
            ChoiceCard(
                icon = Icons.Outlined.Quiz,
                title = "مطمئن نیستم؛ سطحم را بسنج",
                subtitle = "چند پرسش کوتاه، بعد پیشنهاد نقطهٔ شروع.",
                emphasized = false,
                art = { m -> com.example.ui.calm.art.PracticeTargetArt(m) },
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
private fun StartLevelOnboardingMinimal(
    hasFromZeroLessons: Boolean,
    onChoose: (StartLevel) -> Unit,
    onLevelCheck: () -> Unit
) {
    // minimal-ui: بدون شفق و صحنهٔ مصوّر؛ سرصفحهٔ متنی و سه گزینهٔ تخت با آیکون خطی.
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
            Column(Modifier.fillMaxWidth().testTag("onboarding_hero")) {
                Text(
                    "سلام 👋",
                    style = MaterialTheme.typography.labelLarge,
                    color = c.onSurfaceVariant
                )
                Spacer(Modifier.height(Space.xxs))
                Text(
                    "از کجا شروع کنیم؟",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = c.onBackground
                )
                Spacer(Modifier.height(Space.s))
                Text(
                    "مسیر مطالعه‌ات را بر اساس همین انتخاب می‌چینم. هر وقت خواستی از «امروز» یا تنظیمات عوضش کن.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(Space.s))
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
    onClick: () -> Unit,
    art: (@Composable (Modifier) -> Unit)? = null
) {
    if (com.example.ui.theme.isMinimalUi()) ChoiceCardMinimal(icon = icon, title = title, subtitle = subtitle, emphasized = emphasized, tag = tag, onClick = onClick, art = art) else ChoiceCardClassic(icon = icon, title = title, subtitle = subtitle, emphasized = emphasized, tag = tag, onClick = onClick, art = art)
}

@Composable
private fun ChoiceCardClassic(
    icon: ImageVector,
    title: String,
    subtitle: String,
    emphasized: Boolean,
    tag: String,
    onClick: () -> Unit,
    art: (@Composable (Modifier) -> Unit)? = null
) {
    val c = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(Radius.l),
        color = if (emphasized) c.primaryContainer else c.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth().testTag(tag)
    ) {
        Row(Modifier.padding(Space.l), verticalAlignment = Alignment.CenterVertically) {
            val showArt = art != null && com.example.ui.theme.rememberUiPrefs().showIllustrations
            Box(
                Modifier
                    .size(if (showArt) 64.dp else 44.dp)
                    .clip(if (showArt) androidx.compose.foundation.shape.CircleShape else RoundedCornerShape(Radius.s))
                    .background(if (emphasized) c.surface.copy(alpha = 0.7f) else c.surface),
                contentAlignment = Alignment.Center
            ) {
                if (showArt) art?.invoke(Modifier.size(56.dp))
                else Icon(icon, null, tint = if (emphasized) c.onPrimaryContainer else c.primary, modifier = Modifier.size(24.dp))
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
                    color = if (emphasized) c.onPrimaryContainer.copy(alpha = 0.8f) else c.onSurfaceVariant
                )
            }
        }
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
private fun ChoiceCardMinimal(
    icon: ImageVector,
    title: String,
    subtitle: String,
    emphasized: Boolean,
    tag: String,
    onClick: () -> Unit,
    art: (@Composable (Modifier) -> Unit)? = null
) {
    // minimal-ui: کارت تخت با خط مویی (گزینهٔ پیشنهادی با خط رنگ تأکیدی) و آیکون خطی؛ بدون تصویر.
    val c = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(Radius.m),
        color = c.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, if (emphasized) c.primary else c.outlineVariant),
        modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp).testTag(tag)
    ) {
        Row(Modifier.padding(Space.l), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = if (emphasized) c.primary else c.onSurfaceVariant, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(Space.m))
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = c.onSurface
                )
                Spacer(Modifier.height(Space.xxs))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant
                )
            }
        }
    }
}
