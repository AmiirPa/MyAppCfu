package com.example.ui.calm

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.calm.ds.Space
import com.example.ui.calm.ds.hairline
import com.example.ui.calm.reading.ArabicAwareText as Text
import com.example.ui.keypad.keypadFocusRing

/*
 * «ظاهر و چیدمان»: قاب چیدمان «یک فهرست خانه» و پیش‌نمایش زندهٔ تنظیمات.
 * هیچ متن درسی این‌جا نوشته نشده؛ پیش‌نمایش فقط برچسب‌های خود برنامه را نشان می‌دهد.
 */

/** چیدمان «یک فهرست خانه»: بخش‌های غیر از «امروز» یک دکمهٔ «خانه» بالای خود دارند. */
@Composable
fun HomeListFrame(tab: CalmTab, enabled: Boolean, onHome: () -> Unit, isCurrent: Boolean = true, content: @Composable () -> Unit) {
    if (!enabled || tab == CalmTab.TODAY) {
        content()
        return
    }
    Column(Modifier.fillMaxSize()) {
        HomeBackBar(tab = tab, onHome = onHome, isCurrent = isCurrent)
        Box(Modifier.weight(1f).fillMaxWidth()) { content() }
    }
}

@Composable
private fun HomeBackBar(tab: CalmTab, onHome: () -> Unit, isCurrent: Boolean) {
    val c = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = Space.s, vertical = Space.xxs)
    ) {
        Row(
            Modifier
                .heightIn(min = 48.dp)
                // «حالت هانوفر»: کلید ۰ / منو فوکوس را این‌جا می‌آورد (نوار پایین در این چیدمان نیست)
                .then(if (isCurrent) Modifier.focusRequester(com.example.ui.keypad.LocalKeypadNavFocus.current) else Modifier)
                .keypadFocusRing(RoundedCornerShape(12.dp))
                .clickable(role = Role.Button) { onHome() }
                .semantics { contentDescription = "برگشت به خانه؛ این‌جا: ${tab.label}" }
                .padding(horizontal = Space.s)
                .testTag("home_back_${tab.name.lowercase()}"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = c.primary, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(Space.s))
            Text("خانه", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = c.primary)
        }
    }
}

/** چیدمان «یک فهرست خانه»: فهرست بخش‌ها روی «امروز» (همان پنج تب؛ چیزی حذف نشده). */
@Composable
fun HomeSectionsList(onSelect: (CalmTab) -> Unit) {
    Column(Modifier.padding(top = Space.s).testTag("home_sections")) {
        GroupCard {
            val others = CalmTab.entries.filter { it != CalmTab.TODAY }
            others.forEachIndexed { i, t ->
                GroupRow(
                    title = t.label,
                    icon = t.icon,
                    modifier = Modifier.keypadFocusRing(RoundedCornerShape(12.dp)).testTag("home_section_${t.name.lowercase()}"),
                    onClick = { onSelect(t) }
                )
                if (i < others.lastIndex) GroupDivider()
            }
        }
    }
}

/** پیش‌نمایش زنده: همان قطعه‌های برنامه با مدل، رنگ و چیدمان فعلی (هر انتخاب بی‌درنگ همه‌جا اعمال می‌شود). */
@Composable
fun LookPreview(showLesson: Boolean, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val homeList = AppLookState.navMode == AppNavMode.HOME_LIST
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = c.background,
        border = BorderStroke(1.dp, c.outline.copy(alpha = 0.6f)),
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = "پیش‌نمایش ${AppLookState.look.title}" }
            .testTag("look_preview")
    ) {
        Column(Modifier.padding(vertical = Space.s)) {
            if (showLesson) {
                PreviewLesson()
            } else {
                PreviewToday(homeList)
            }
        }
    }
}

@Composable
private fun PreviewToday(homeList: Boolean) {
    val c = MaterialTheme.colorScheme
    Text(
        "امروز",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = c.onSurface,
        modifier = Modifier.padding(horizontal = ScreenPadding, vertical = Space.xs)
    )
    CalmCard(modifier = Modifier.padding(horizontal = ScreenPadding)) {
        Text("درس بعدی", style = MaterialTheme.typography.bodyMedium.atLeast14(), color = c.primary, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(Space.xs))
        Text("نام درس این‌جا", style = MaterialTheme.typography.titleMedium, color = c.onSurface)
    }
    if (homeList) {
        Column(Modifier.padding(top = Space.xs)) {
            GroupCard {
                val others = CalmTab.entries.filter { it != CalmTab.TODAY }
                others.forEachIndexed { i, t ->
                    GroupRow(title = t.label, icon = t.icon, onClick = {})
                    if (i < others.lastIndex) GroupDivider()
                }
            }
        }
    } else {
        Column(Modifier.padding(top = Space.xs)) {
            GroupCard {
                GroupRow(title = "همهٔ درس‌ها و پیشرفت", icon = CalmTab.SUBJECTS.icon, onClick = {})
                GroupDivider()
                GroupRow(title = "مسیر و نقشهٔ راه", icon = CalmTab.TODAY.icon, onClick = {})
            }
        }
        PreviewNavBar()
    }
}

@Composable
private fun PreviewNavBar() {
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().padding(top = Space.s)) {
        androidx.compose.material3.HorizontalDivider(thickness = hairline(), color = c.outlineVariant)
        Row(Modifier.fillMaxWidth().padding(top = Space.xs), horizontalArrangement = Arrangement.SpaceEvenly) {
            CalmTab.entries.forEach { t ->
                val sel = t == CalmTab.TODAY
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Box(
                        Modifier
                            .size(width = 48.dp, height = 26.dp)
                            .background(if (sel) c.primaryContainer else Color.Transparent, RoundedCornerShape(50)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(if (sel) t.selectedIcon else t.icon, null, tint = if (sel) c.onPrimaryContainer else c.onSurfaceVariant, modifier = Modifier.size(20.dp))
                    }
                    Text(
                        t.label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (sel) c.primary else c.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Clip,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun PreviewLesson() {
    val c = MaterialTheme.colorScheme
    val style = rememberReadingStyle()
    Text(
        "صفحهٔ درس",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = c.onSurface,
        modifier = Modifier.padding(horizontal = ScreenPadding, vertical = Space.xs)
    )
    Text(
        "سبک خواندن: ${style.label}",
        style = MaterialTheme.typography.bodyMedium.atLeast14(),
        color = c.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = ScreenPadding)
    )
    Spacer(Modifier.height(Space.s))
    CalmCard(modifier = Modifier.padding(horizontal = ScreenPadding), contentPadding = PaddingValues(Space.l)) {
        Text("گام ۱", style = MaterialTheme.typography.bodyMedium.atLeast14(), color = c.primary, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(Space.xs))
        Text(
            "متن درس با همین اندازه، فاصله و رنگ نشان داده می‌شود.",
            style = MaterialTheme.typography.bodyLarge,
            color = c.onSurface
        )
    }
}
