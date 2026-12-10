package ir.konkur.planner.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import ir.konkur.engine.Fa
import ir.konkur.engine.Jalali
import ir.konkur.engine.JalaliDate
import ir.konkur.planner.ui.theme.LocalK
import java.time.DayOfWeek
import java.time.LocalDate

/** Shows typed Latin digits as Persian digits (same length, so offsets are identical). */
object PersianDigitsTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString) = TransformedText(AnnotatedString(Fa.digits(text.text)), OffsetMapping.Identity)
}

/* ---------------- time picker (RTL-safe: HH:MM always reads like a clock) ---------------- */

@Composable
fun TimeField(label: String, minute: Int, modifier: Modifier = Modifier, onChange: (Int) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Column(modifier.clip(RoundedCornerShape(18.dp)).background(MaterialTheme.colorScheme.surfaceContainerHigh).clickable { open = true }
        .padding(horizontal = 14.dp, vertical = 10.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(Fa.clockIso(minute), style = MaterialTheme.typography.titleLarge)
    }
    if (open) TimePickerDialog(label, minute, { open = false }) { onChange(it); open = false }
}

@Composable
fun TimePickerDialog(title: String, initial: Int, onDismiss: () -> Unit, onConfirm: (Int) -> Unit) {
    var h by remember { mutableIntStateOf((initial / 60) % 24) }
    var m by remember { mutableIntStateOf(initial % 60) }
    var tab by remember { mutableIntStateOf(0) }
    val k = LocalK.current
    Dialog(onDismiss) {
        Surface(shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh) {
            Column(Modifier.padding(20.dp)) {
                Text(title, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(14.dp))
                // force LTR so the clock reads hour : minute from left to right, like every clock
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        TimeBox(Fa.digits("%02d".format(h)), tab == 0) { tab = 0 }
                        Text(" : ", style = MaterialTheme.typography.displaySmall)
                        TimeBox(Fa.digits("%02d".format(m)), tab == 1) { tab = 1 }
                    }
                }
                Text(if (tab == 0) "ساعت را انتخاب کن" else "دقیقه را انتخاب کن", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp, bottom = 6.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    val items = if (tab == 0) (0..23).toList() else (0..55 step 5).toList()
                    LazyVerticalGrid(GridCells.Fixed(if (tab == 0) 6 else 4), Modifier.heightIn(max = 260.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(items) { v ->
                            val sel = if (tab == 0) v == h else v == m - m % 5
                            Box(Modifier.height(44.dp).clip(RoundedCornerShape(50))
                                .background(if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest)
                                .clickable { if (tab == 0) { h = v; tab = 1 } else m = v }, contentAlignment = Alignment.Center) {
                                Text(Fa.digits("%02d".format(v)), color = if (sel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
                if (tab == 1) Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalButton({ m = (m + 59) % 60 }) { AutoText("− ۱ دقیقه") }
                    Spacer(Modifier.width(8.dp))
                    FilledTonalButton({ m = (m + 1) % 60 }) { AutoText("+ ۱ دقیقه") }
                }
                Row(Modifier.fillMaxWidth().padding(top = 14.dp), horizontalArrangement = Arrangement.End) {
                    TextButton(onDismiss) { AutoText("انصراف") }
                    Spacer(Modifier.width(6.dp))
                    Button({ onConfirm(h * 60 + m) }) { AutoText("تأیید") }
                }
            }
        }
    }
}

@Composable
private fun TimeBox(text: String, selected: Boolean, onClick: () -> Unit) {
    val k = LocalK.current
    // Pixel (ورودی زمان M3): انتخاب‌شده = ظرف رنگ اصلی، بقیه = سطح بالاترین؛ گوشهٔ ۸، رقم‌ها displayLarge
    Box(Modifier.size(width = 96.dp, height = 80.dp).clip(RoundedCornerShape(8.dp))
        .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest).clickable(onClick = onClick),
        contentAlignment = Alignment.Center) {
        Text(text, fontSize = 45.sp, fontWeight = FontWeight.Normal, color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface)
    }
}

/* ---------------- Jalali date picker ---------------- */

@Composable
fun JalaliDatePickerDialog(
    initial: Long, minDay: Long? = null, maxDay: Long? = null, holidays: Map<Long, String> = emptyMap(),
    heat: Map<Long, Double> = emptyMap(), onDismiss: () -> Unit, onPick: (Long) -> Unit
) {
    var month by remember { mutableStateOf(JalaliDate.ofEpochDay(initial).let { it.year to it.month }) }
    var sel by remember { mutableLongStateOf(initial) }
    Dialog(onDismiss, DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh, modifier = Modifier.widthIn(max = 420.dp).padding(16.dp)) {
            Column(Modifier.padding(18.dp)) {
                Text("برو به تاریخ", style = MaterialTheme.typography.titleLarge)
                Text(Fa.dateWithWeekday(sel), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(10.dp))
                JalaliMonthGrid(month.first, month.second, sel, minDay, maxDay, holidays, heat,
                    onMonth = { y, m -> month = y to m }) { sel = it }
                Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    TextButton({ val t = LocalDate.now().toEpochDay(); sel = t; month = JalaliDate.ofEpochDay(t).let { it.year to it.month } }) { AutoText("امروز") }
                    Spacer(Modifier.weight(1f))
                    TextButton(onDismiss) { AutoText("انصراف") }
                    Button({ onPick(sel) }) { AutoText("برو") }
                }
            }
        }
    }
}

fun shiftMonth(y: Int, m: Int, d: Int): Pair<Int, Int> { val t = y * 12 + (m - 1) + d; return t / 12 to t % 12 + 1 }

/** Month grid used by the date picker and the calendar. Saturday first, Fridays/holidays red, optional heat colours. */
@Composable
fun JalaliMonthGrid(
    year: Int, month: Int, selected: Long?, minDay: Long?, maxDay: Long?, holidays: Map<Long, String>, heat: Map<Long, Double>,
    dots: Map<Long, Int> = emptyMap(), cellHeight: androidx.compose.ui.unit.Dp = 44.dp,
    onMonth: (Int, Int) -> Unit, onPick: (Long) -> Unit
) {
    val k = LocalK.current
    val today = LocalDate.now().toEpochDay()
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton({ val (y, m) = shiftMonth(year, month, -1); onMonth(y, m) }) { Icon(Icons.Filled.ChevronRight, "ماه قبل") }
        Text(Fa.monthYear(year, month), Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium)
        IconButton({ val (y, m) = shiftMonth(year, month, 1); onMonth(y, m) }) { Icon(Icons.Filled.ChevronLeft, "ماه بعد") }
    }
    Row(Modifier.fillMaxWidth()) {
        Fa.WEEK.forEach { d ->
            Text(Fa.weekdayShort(d), Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium,
                color = if (d == DayOfWeek.FRIDAY) k.danger else MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    val first = JalaliDate(year, month, 1).toEpochDay()
    val offset = Fa.WEEK.indexOf(LocalDate.ofEpochDay(first).dayOfWeek)
    val len = Jalali.monthLength(year, month)
    val rows = (offset + len + 6) / 7
    for (r in 0 until rows) {
        Row(Modifier.fillMaxWidth()) {
            for (c in 0..6) {
                val idx = r * 7 + c - offset
                if (idx < 0 || idx >= len) { Spacer(Modifier.weight(1f).height(cellHeight)); continue }
                val day = first + idx
                val enabled = (minDay == null || day >= minDay) && (maxDay == null || day <= maxDay)
                val hol = holidays.containsKey(day) || LocalDate.ofEpochDay(day).dayOfWeek == DayOfWeek.FRIDAY
                val h = heat[day]
                // Pixel: نقشهٔ گرمایی = پله‌های تُنال رنگ اصلی (نه قرمز/زرد/سبز)؛ انتخاب‌شده = قرص پر رنگ اصلی
                val cs = MaterialTheme.colorScheme
                val heatStep = when { h == null || h < 0 -> -1; h >= 0.8 -> 3; h >= 0.4 -> 2; h > 0.0 -> 1; else -> 0 }
                val heatBg = when (heatStep) {
                    3 -> cs.primary
                    2 -> androidx.compose.ui.graphics.lerp(cs.primaryContainer, cs.primary, 0.45f)
                    1 -> cs.primaryContainer
                    0 -> cs.surfaceContainerHighest
                    else -> Color.Transparent
                }
                val heatInk = when (heatStep) { 3 -> cs.onPrimary; 2 -> if (heatBg.luminance() < 0.42f) cs.onPrimary else cs.onPrimaryContainer; 1 -> cs.onPrimaryContainer; else -> cs.onSurface }
                val isSel = day == selected
                val cellShape = RoundedCornerShape(50)
                Box(Modifier.weight(1f).height(cellHeight).padding(2.dp).clip(cellShape)
                    .background(if (isSel) cs.primary else heatBg)
                    .let { if (day == today && !isSel) it.border(1.dp, cs.primary, cellShape) else it }
                    .clickable(enabled) { onPick(day) },
                    contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(Fa.digits(idx + 1), fontWeight = FontWeight.Bold,
                            color = when { isSel -> cs.onPrimary; !enabled -> cs.outline; heatStep >= 1 -> heatInk; hol -> cs.error; else -> cs.onSurface })
                        val n = dots[day] ?: 0
                        if (n > 0) Row { repeat(n.coerceAtMost(4)) { Box(Modifier.padding(1.dp).size(4.dp).clip(CircleShape).background(if (isSel) cs.onPrimary else if (heatStep >= 2) heatInk else cs.primary)) } }
                    }
                }
            }
        }
    }
}

/* ---------------- numbers: in-app keypad or system keyboard ---------------- */

@Composable
fun NumericKeypad(onDigit: (Int) -> Unit, onBackspace: () -> Unit, onDone: (() -> Unit)? = null) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        val keys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "<", "0", "ok")
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            keys.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { key ->
                        val k = LocalK.current
                        val isOk = key == "ok"
                        Box(Modifier.weight(1f).height(54.dp).clip(RoundedCornerShape(18.dp))
                            .background(if (isOk) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest)
                            .clickable {
                                when (key) { "<" -> onBackspace(); "ok" -> onDone?.invoke(); else -> onDigit(key.toInt()) }
                            }, contentAlignment = Alignment.Center) {
                            when (key) {
                                "<" -> Icon(Icons.AutoMirrored.Filled.Backspace, "پاک کردن")
                                "ok" -> Icon(Icons.Filled.Check, "تأیید", tint = MaterialTheme.colorScheme.onPrimary)
                                else -> Text(Fa.digits(key), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Number entry that works with the in-app keypad (one shared keypad for a group of fields) or the phone keyboard.
 * [active] = this field receives keypad input.
 */
@Composable
fun NumberField(label: String, value: Int?, useKeypad: Boolean, active: Boolean, color: Color = MaterialTheme.colorScheme.primary,
                modifier: Modifier = Modifier, onActivate: () -> Unit, onChange: (Int?) -> Unit) {
    if (useKeypad) {
        val k = LocalK.current
        Column(modifier.clip(RoundedCornerShape(18.dp))
            .background(if (active) color.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceContainerHigh)
            .border(if (active) 2.dp else 0.dp, if (active) color else Color.Transparent, RoundedCornerShape(18.dp))
            .clickable(onClick = onActivate).padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = color, maxLines = 1)
            Text(value?.let { Fa.digits(it) } ?: "—", fontSize = 26.sp, fontWeight = FontWeight.Black)
        }
    } else {
        var text by remember(value) { mutableStateOf(value?.toString() ?: "") }
        TextField(text, { s ->
            val clean = Fa.toLatinDigits(s).filter { it.isDigit() }.take(4)
            text = clean; onChange(clean.toIntOrNull())
        }, modifier, label = { AutoText(label) }, singleLine = true, visualTransformation = PersianDigitsTransformation,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
    }
}

fun keypadAppend(cur: Int?, d: Int, max: Int = 999): Int = ((cur ?: 0) * 10 + d).coerceAtMost(max)
fun keypadBack(cur: Int?): Int? = cur?.let { if (it < 10) null else it / 10 }
