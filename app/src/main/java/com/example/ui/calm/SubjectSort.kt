package com.example.ui.calm

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import com.example.ui.calm.reading.ArabicAwareText as Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.adaptive.Konkoor1406TarazCalculator

/*
 * ترتیب فهرست درس‌ها (درخواست کاربر، ۱۹ آذر ۱۴۰۵): «ضریب» (پیش‌فرض)، «الفبا»، «پیشرفت».
 * یک تنظیم مشترک برای همهٔ فهرست‌های درس (CalmPrefs.subjectSort).
 */

/** گزینه‌های ترتیب فهرست درس‌ها. */
enum class SubjectSort(val label: String) {
    COEFFICIENT("ضریب"),
    ALPHABET("الفبا"),
    PROGRESS("پیشرفت");

    companion object {
        fun fromName(name: String?): SubjectSort = entries.firstOrNull { it.name == name } ?: COEFFICIENT
    }
}

/**
 * ضریب هر درس برای ترتیب: اول ضریب کنکور ۱۴۰۶ انسانی (جغرافیا همراه تاریخ)، بعد ضریب امتحان نهایی.
 * درس‌های بدون ضریب آخر می‌آیند؛ هم‌ضریب‌ها الفبایی.
 */
private object SubjectCoefficients {
    val konkoor: Map<String, Double> = buildMap {
        Konkoor1406TarazCalculator.KONKOOR_SPECS.forEach { put(it.id, it.coefficient) }
        get("history")?.let { putIfAbsent("geography", it) }
    }
    val nahaee: Map<String, Double> = Konkoor1406TarazCalculator.NAHAEE_SPECS.associate { it.id to it.coefficient }
}

private val faCollator: ThreadLocal<java.text.Collator> = object : ThreadLocal<java.text.Collator>() {
    // ThreadLocal.withInitial نیاز به API 26 دارد؛ minSdk برنامه ۲۴ است.
    override fun initialValue(): java.text.Collator =
        java.text.Collator.getInstance(java.util.Locale("fa")).apply { strength = java.text.Collator.PRIMARY }
}

/** مرتب‌کردن فهرست درس‌ها؛ ترتیب خالص و بدون حالت (برای remember). */
fun List<SubjectSummary>.sortedForList(sort: SubjectSort): List<SubjectSummary> {
    if (size < 2) return this
    val collator = faCollator.get()!! // perf: Collator.getInstance گران است؛ یکی برای هر ترد (Collator ایمن هم‌زمان نیست)
    val alpha = Comparator<SubjectSummary> { a, b -> collator.compare(a.meta.shortTitle, b.meta.shortTitle) }
    val cmp: Comparator<SubjectSummary> = when (sort) {
        SubjectSort.ALPHABET -> alpha
        SubjectSort.COEFFICIENT -> compareByDescending<SubjectSummary> { SubjectCoefficients.konkoor[it.meta.id] ?: 0.0 }
            .thenByDescending { SubjectCoefficients.nahaee[it.meta.id] ?: 0.0 }
            .then(alpha)
        SubjectSort.PROGRESS -> compareBy<SubjectSummary> { it.fraction }.then(alpha)
    }
    return sortedWith(cmp)
}

/** ترتیب انتخاب‌شدهٔ کاربر (مشترک بین همهٔ فهرست‌ها). */
@Composable
fun currentSubjectSort(): SubjectSort = LocalCalmPrefs.current.subjectSort

/**
 * کنترل آرام ترتیب: «ترتیب:» و سه کپسول کوچک. لمس هر کپسول ترتیب را عوض می‌کند و ذخیره می‌شود.
 * ناحیهٔ لمس هر کپسول دست‌کم ۴۸dp ارتفاع دارد.
 */
@Composable
fun SubjectSortBar(modifier: Modifier = Modifier, hPad: androidx.compose.ui.unit.Dp = ScreenPadding) {
    val prefs = LocalCalmPrefs.current
    val current = prefs.subjectSort
    val c = MaterialTheme.colorScheme
    val haptic = rememberHaptic()
    Row(
        modifier
            .padding(horizontal = hPad)
            .testTag("subject_sort_bar"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text("ترتیب:", style = MaterialTheme.typography.labelLarge, color = c.onSurfaceVariant)
        Spacer(Modifier.width(4.dp))
        SubjectSort.entries.forEach { s ->
            val sel = s == current
            Box(
                Modifier
                    .heightIn(min = 48.dp)
                    .clickable(role = Role.RadioButton) {
                        if (!sel) { haptic(); prefs.updateSubjectSort(s) }
                    }
                    .semantics { selected = sel; contentDescription = "ترتیب بر اساس ${s.label}" }
                    .testTag("subject_sort_${s.name.lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    s.label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (sel) c.onSecondaryContainer else c.onSurfaceVariant,
                    maxLines = 1,
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(if (sel) c.secondaryContainer else c.surfaceContainerHigh.copy(alpha = 0.45f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}
