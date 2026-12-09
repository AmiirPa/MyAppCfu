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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.filled.Check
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
 * ترتیب فهرست درس‌ها (درخواست کاربر، ۱۹ آذر ۱۴۰۵): «ضریب کنکور» (پیش‌فرض)، «ضریب نهایی»، «الفبا»، «پیشرفت».
 * یک تنظیم مشترک برای همهٔ فهرست‌های درس (CalmPrefs.subjectSort).
 */

/** گزینه‌های ترتیب فهرست درس‌ها. */
enum class SubjectSort(val label: String) {
    /** نام ذخیره‌شدهٔ قدیمی «COEFFICIENT» همان «ضریب کنکور» است (سازگاری با تنظیم ذخیره‌شده). */
    COEFFICIENT("ضریب کنکور"),
    /** ضریب امتحان نهایی (بیشتر ← کمتر)؛ هم‌ضریب‌ها با ضریب کنکور، بعد الفبایی. */
    FINAL_COEFFICIENT("ضریب نهایی"),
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
        SubjectSort.FINAL_COEFFICIENT -> compareByDescending<SubjectSummary> { SubjectCoefficients.nahaee[it.meta.id] ?: 0.0 }
            .thenByDescending { SubjectCoefficients.konkoor[it.meta.id] ?: 0.0 }
            .then(alpha)
        SubjectSort.PROGRESS -> compareBy<SubjectSummary> { it.fraction }.then(alpha)
    }
    return sortedWith(cmp)
}

/** ترتیب انتخاب‌شدهٔ کاربر (مشترک بین همهٔ فهرست‌ها). */
@Composable
fun currentSubjectSort(): SubjectSort = LocalCalmPrefs.current.subjectSort

/**
 * کنترل ترتیب (Expressive): «ترتیب» و چهار کپسول انتخاب. کپسول‌ها به اندازهٔ متن خودشان‌اند و اگر جا نشوند
 * افقی می‌لغزند، پس هیچ برچسبی بریده نمی‌شود. ناحیهٔ لمس هر کپسول دست‌کم ۴۸dp.
 */
@Composable
fun SubjectSortBar(modifier: Modifier = Modifier, hPad: androidx.compose.ui.unit.Dp = ScreenPadding) {
    val prefs = LocalCalmPrefs.current
    val current = prefs.subjectSort
    val c = MaterialTheme.colorScheme
    val haptic = rememberHaptic()
    Row(
        modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = hPad)
            .testTag("subject_sort_bar"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text("ترتیب", style = MaterialTheme.typography.labelLarge, color = c.onSurfaceVariant)
        Spacer(Modifier.width(2.dp))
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
                Row(
                    Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(if (sel) c.secondaryContainer else c.surfaceContainerHigh)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (sel) {
                        androidx.compose.material3.Icon(
                            androidx.compose.material.icons.Icons.Filled.Check, null,
                            tint = c.onSecondaryContainer, modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                    }
                    Text(
                        s.label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                        color = if (sel) c.onSecondaryContainer else c.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

/**
 * همان ترتیب مشترک برای هر فهرستی که از روی شناسهٔ درس ساخته شده (مثلاً «حفظ‌کردنی‌ها»):
 * [id] شناسهٔ درس، [title] نام نمایشی، [fraction] پیشرفت ۰ تا ۱.
 */
fun <T> List<T>.sortedBySubject(sort: SubjectSort, id: (T) -> String, title: (T) -> String, fraction: (T) -> Float): List<T> {
    if (size < 2) return this
    val collator = java.text.Collator.getInstance(java.util.Locale("fa")).apply { strength = java.text.Collator.PRIMARY }
    val alpha = Comparator<T> { a, b -> collator.compare(title(a), title(b)) }
    val cmp: Comparator<T> = when (sort) {
        SubjectSort.ALPHABET -> alpha
        SubjectSort.COEFFICIENT -> compareByDescending<T> { SubjectCoefficients.konkoor[id(it)] ?: 0.0 }
            .thenByDescending { SubjectCoefficients.nahaee[id(it)] ?: 0.0 }
            .then(alpha)
        SubjectSort.FINAL_COEFFICIENT -> compareByDescending<T> { SubjectCoefficients.nahaee[id(it)] ?: 0.0 }
            .thenByDescending { SubjectCoefficients.konkoor[id(it)] ?: 0.0 }
            .then(alpha)
        SubjectSort.PROGRESS -> compareBy<T> { fraction(it) }.then(alpha)
    }
    return sortedWith(cmp)
}
