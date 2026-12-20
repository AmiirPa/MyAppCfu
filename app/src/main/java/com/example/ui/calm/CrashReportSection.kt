package com.example.ui.calm

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import com.example.ui.calm.reading.ArabicAwareText as Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.calm.ds.Space
import com.example.util.CrashReporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * تنظیمات ‹ «گزارش آخرین خطا»: متن آخرین خرابی (و آخرین هنگ) که CrashReporter روی دستگاه ذخیره کرده،
 * با دکمهٔ کپی تا بدون adb برای عیب‌یابی فرستاده شود. چیزی به اینترنت فرستاده نمی‌شود.
 * خواندن فایل روی Dispatchers.IO است؛ اگر گزارشی نباشد فقط یک خط کوتاه نشان داده می‌شود.
 */
@Composable
fun CrashReportSection(includeHeader: Boolean = true) {
    val context = LocalContext.current.applicationContext
    var reloadTick by remember { mutableIntStateOf(0) }
    val report by produceState<String?>(null, reloadTick) {
        value = withContext(Dispatchers.IO) {
            val crash = CrashReporter.lastCrashReport(context)
            val anr = CrashReporter.lastAnrReport(context)
            listOfNotNull(crash, anr).joinToString("\n\n").ifBlank { "" }
        }
    }
    val clipboard = LocalClipboardManager.current
    val c = MaterialTheme.colorScheme
    if (includeHeader) SectionHeader("گزارش آخرین خطا")
    CalmCard(
        modifier = Modifier.padding(horizontal = Space.screen).padding(top = if (includeHeader) 0.dp else Space.s).testTag("settings_crash_report"),
        contentPadding = PaddingValues(horizontal = Space.l, vertical = Space.m)
    ) {
        if (!includeHeader) {
            Text("گزارش آخرین خطا", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = c.onSurface)
            Spacer(Modifier.height(4.dp))
        }
        val text = report
        when {
            text == null -> Text("در حال خواندن…", style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
            text.isEmpty() -> Text(
                "خطایی ثبت نشده است. اگر برنامه بسته شد یا هنگ کرد، متن خطا اینجا نشان داده می‌شود تا بتوانید کپی و ارسالش کنید.",
                style = MaterialTheme.typography.bodySmall,
                color = c.onSurfaceVariant
            )
            else -> Column {
                Text(
                    "برنامه آخرین بار با خطا بسته شد یا هنگ کرد. متن زیر را کپی کنید و برای رفع مشکل بفرستید.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                // ردپای پشته انگلیسی و چپ‌به‌راست است.
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    SelectionContainer {
                        Text(
                            text.take(6000),
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace, fontSize = 10.sp, lineHeight = 13.sp),
                            color = c.onSurface,
                            softWrap = false,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 220.dp)
                                .verticalScroll(rememberScrollState())
                                .horizontalScroll(rememberScrollState())
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = { clipboard.setText(AnnotatedString(text)) },
                        modifier = Modifier.testTag("crash_report_copy")
                    ) { Text("کپی گزارش", fontWeight = FontWeight.Bold) }
                    TextButton(
                        onClick = {
                            CrashReporter.clearAll(context)
                            reloadTick++
                        },
                        modifier = Modifier.testTag("crash_report_clear")
                    ) { Text("پاک کردن") }
                }
            }
        }
    }
}
