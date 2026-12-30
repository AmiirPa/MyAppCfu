package com.example.ui.calm

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import com.example.ui.calm.reading.ArabicAwareText as Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** یک حلقهٔ مسیر راهنما؛ [onClick] = null یعنی صفحهٔ فعلی. */
data class Crumb(val label: String, val onClick: (() -> Unit)?)

/**
 * مسیر راهنما (breadcrumb) زیر سربرگ: دروس › درس › کتاب › فصل.
 * هر حلقه (جز آخری) با لمس، به همان سطح برمی‌گردد.
 */
@Composable
fun Breadcrumbs(crumbs: List<Crumb>, modifier: Modifier = Modifier) {
    if (crumbs.size < 2) return
    val colors = MaterialTheme.colorScheme
    val m28 = m28Look()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = ScreenPadding, vertical = if (m28) 6.dp else 2.dp)
            .testTag("breadcrumbs"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (m28) 4.dp else 2.dp)
    ) {
        crumbs.forEachIndexed { i, c ->
            val isLast = i == crumbs.lastIndex
            Text(
                text = c.label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isLast) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isLast) colors.onSurface else colors.primary,
                maxLines = 1,
                modifier = Modifier
                    .clip(if (m28) RoundedCornerShape(50) else RoundedCornerShape(8.dp))
                    // m28: «معلم ۲۸» crumbs = small tinted chips with a thin primary border
                    .then(if (m28 && !isLast) Modifier.background(colors.primary.copy(alpha = 0.08f)).border(1.dp, colors.primary.copy(alpha = 0.30f), RoundedCornerShape(50)) else Modifier)
                    .then(if (!isLast && c.onClick != null) Modifier.clickable { c.onClick?.invoke() } else Modifier)
                    .padding(horizontal = if (m28) 10.dp else 4.dp, vertical = 4.dp)
            )
            if (!isLast) Text("›", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
        }
    }
}

/** حلقه‌های استاندارد مسیر یک درس/کتاب/فصل. */
fun subjectCrumbs(nav: CalmNavigator, subjectId: String, subjectTitle: String): List<Crumb> = listOf(
    Crumb("درس‌ها") { nav.goToSubjectsRoot() },
    Crumb(subjectTitle) { nav.goTo(Route.Subject(subjectId)) }
)
