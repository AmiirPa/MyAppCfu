package com.example.ui.wash

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.calm.StartLevel
import com.example.ui.svgtext.Text

/**
 * اولین اجرا در «موج رنگ»: «از کجا شروع کنیم؟» با تصویر برداری بزرگ و سه گزینهٔ تصویردار
 * (همان سه انتخاب و همان متن‌های نسخهٔ مینیمال + «بعداً»).
 */
@Composable
fun WashStartLevelOnboarding(hasFromZeroLessons: Boolean, onChoose: (StartLevel) -> Unit, onLevelCheck: () -> Unit) {
    WashScope("onboard_start") {
        val c = MaterialTheme.colorScheme
        val small = isSmallScreen()
        Box(Modifier.fillMaxSize().safeDrawingPadding().testTag("start_level_onboarding"), contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier.widthIn(max = 560.dp).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val wc = LocalWashColors.current
                if (wc != null) {
                    WashIllustration("today", wc, Modifier.size(if (small) 110.dp else 180.dp).align(Alignment.CenterHorizontally).testTag("onboarding_hero"))
                }
                Text("سلام", style = MaterialTheme.typography.titleMedium, color = c.onBackground)
                Text("از کجا شروع کنیم؟", style = MaterialTheme.typography.displaySmall, color = c.onBackground)
                Text(
                    "مسیر مطالعه‌ات را بر اساس همین انتخاب می‌چینم. هر وقت خواستی از «امروز» یا تنظیمات عوضش کن.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.onBackground
                )
                Choice(
                    art = "onboard_start",
                    title = if (hasFromZeroLessons) StartLevel.FROM_ZERO.title else "از پایه‌های لازم شروع می‌کنم",
                    subtitle = if (hasFromZeroLessons) "هیچ پیش‌زمینه‌ای لازم نیست؛ اول «پایه از صفر» و پایه‌های دهم، بعد کتاب‌ها."
                    else "اول درس‌های کلیدی دهم که بنای یازدهم و دوازدهم‌اند، بعد بقیهٔ کتاب‌ها.",
                    emphasized = true,
                    tag = "onboarding_from_zero"
                ) { onChoose(StartLevel.FROM_ZERO) }
                Choice("onboard_summit", StartLevel.KNOWS_BASICS.title, StartLevel.KNOWS_BASICS.subtitle, false, "onboarding_knows_basics") {
                    onChoose(StartLevel.KNOWS_BASICS)
                }
                Choice("onboard_check", "مطمئن نیستم؛ سطحم را بسنج", "چند پرسش کوتاه، بعد پیشنهاد نقطهٔ شروع.", false, "onboarding_level_check", onLevelCheck)
                WashGhostButton("بعداً", onClick = { onChoose(StartLevel.KNOWS_BASICS) }, modifier = Modifier.align(Alignment.CenterHorizontally))
            }
        }
    }
}

@Composable
private fun Choice(art: String, title: String, subtitle: String, emphasized: Boolean, tag: String, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val dark = LocalWashDark.current
    val wc = remember(art, dark) { WashPalette.colors(art, dark) }
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(WashShapes.l)
            .background(if (emphasized) wc.bgDeep else c.surface)
            .border(2.dp, if (emphasized) wc.primary else c.outline, WashShapes.l)
            .clickable(role = Role.Button) { onClick() }
            .padding(10.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        WashIllustration(art, wc, Modifier.size(56.dp), idle = false)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = c.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.onSurface, textAlign = TextAlign.Start)
        }
    }
}
