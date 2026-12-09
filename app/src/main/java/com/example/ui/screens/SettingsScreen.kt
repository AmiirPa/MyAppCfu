@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.BuildConfig
import com.example.data.firebase.onGoogleSignInClicked
import com.example.data.firebase.signOut
import com.example.ui.calm.BackHeader
import com.example.ui.calm.CalmCard
import com.example.ui.calm.GroupCard
import com.example.ui.calm.GroupDivider
import com.example.ui.calm.GroupRow
import com.example.ui.calm.LocalCalmPrefs
import com.example.ui.calm.Tone
import com.example.ui.calm.MinimalDivider
import com.example.ui.calm.MinimalListRow
import com.example.ui.calm.ScreenPadding
import com.example.ui.calm.SectionLabel
import com.example.ui.components.BidiFormatter
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.BuiltInFontPreset
import com.example.ui.theme.DiacriticsColorPalette
import com.example.ui.theme.HighlighterColorPalette
import com.example.ui.theme.LocalAppThemeController
import com.example.ui.theme.TextAlignmentPreset
import com.example.ui.theme.UnderlineColorPalette
import java.io.File
import java.io.FileInputStream

/*
 * v7: همهٔ تنظیمات ظاهر، متن، مطالعه و حرکت در «تنظیمات» تازه (CalmSettingsScreen) است.
 * از این صفحهٔ قدیمی فقط «حساب و همگام‌سازی» و «داده، پشتیبان و عیب‌یابی» مانده‌اند
 * (ورودی‌شان در تنظیمات تازه است)؛ صفحه‌های تکراری قدیمی (پالت‌های قدیم، ترتیب بخش‌های امروز، …) حذف شدند.
 */
private enum class SettingsPage(val title: String) {
    ACCOUNT("حساب و همگام‌سازی"),
    DATA("داده، پشتیبان و عیب‌یابی"),
    DIAGNOSTICS("ثبت خطا و عیب‌یاب")
}

private fun SettingsPage.parent(): SettingsPage = when (this) {
    SettingsPage.DIAGNOSTICS -> SettingsPage.DATA
    else -> this
}

@Composable
fun SettingsScreen(
    currentUserId: String? = null,
    userDisplayName: String? = null,
    onBack: () -> Unit = {},
    onShowMessage: (String) -> Unit,
    initialPage: String? = null
) {
    val context = LocalContext.current
    val themeController = LocalAppThemeController.current

    var showResetDialog by remember { mutableStateOf(false) }
    val startPage = remember(initialPage) {
        SettingsPage.entries.firstOrNull { it.name.equals(initialPage, ignoreCase = true) } ?: SettingsPage.DATA
    }
    var currentPageName by rememberSaveable { mutableStateOf(startPage.name) }
    val currentPage = SettingsPage.valueOf(currentPageName)
    // «بازگشت» از صفحهٔ آغازین مستقیم از این صفحه خارج می‌شود.
    val navigateBack: () -> Unit = {
        if (currentPage == startPage || currentPage.parent() == currentPage) onBack()
        else currentPageName = currentPage.parent().name
    }
    BackHandler(enabled = currentPage != startPage && currentPage.parent() != currentPage) {
        navigateBack()
    }

    val apkFileName = "Sefr_Ta_Farhangian_v${BuildConfig.VERSION_NAME}.apk"
    val apkExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.android.package-archive")
    ) { targetUri ->
        if (targetUri != null) {
            runCatching {
                val sourceApk = File(context.applicationInfo.sourceDir)
                FileInputStream(sourceApk).use { input ->
                    context.contentResolver.openOutputStream(targetUri)?.use { output ->
                        input.copyTo(output)
                    }
                }
            }.onSuccess {
                onShowMessage("فایل نصبی ذخیره شد.")
            }.onFailure {
                onShowMessage("خطا در ذخیرهٔ فایل نصبی.")
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("بازنشانی تنظیمات", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) },
            text = {
                Text(
                    "همهٔ تنظیمات ظاهر، فونت و مطالعه به حالت پیش‌فرض برگردند؟",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showResetDialog = false
                    themeController.resetAllAppearanceToStandard()
                    onShowMessage("تنظیمات به حالت پیش‌فرض برگشت.")
                }) { Text("بازنشانی", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { showResetDialog = false }) { Text("انصراف") } }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        BackHeader(title = currentPage.title, onBack = navigateBack)
        Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            androidx.compose.animation.AnimatedContent(
                targetState = currentPage,
                transitionSpec = {
                    val forward = targetState.ordinal > initialState.ordinal
                    val d = if (forward) -1 else 1
                    (androidx.compose.animation.slideInHorizontally(tween(280)) { d * it / 8 } + androidx.compose.animation.fadeIn(tween(280))) togetherWith
                        androidx.compose.animation.fadeOut(tween(160))
                },
                label = "settingsPages"
            ) { page ->
                when (page) {
                    SettingsPage.ACCOUNT -> AccountPage(currentUserId, userDisplayName, onShowMessage)
                    SettingsPage.DATA -> DataPage(
                        onExportApk = { apkExportLauncher.launch(apkFileName) },
                        onOpenDiagnostics = { currentPageName = SettingsPage.DIAGNOSTICS.name },
                        onResetAll = { showResetDialog = true },
                        onShowMessage = onShowMessage
                    )
                    SettingsPage.DIAGNOSTICS -> DiagnosticsPage(onShowMessage = onShowMessage)
                }
            }
        }
    }
}

/* ───────── قطعات مشترک ───────── */

/** کارت گروه تنظیمات: پس‌زمینهٔ سطح با کادر ظریف؛ ردیف‌ها بدون جداکنندهٔ اضافه کنار هم. */
@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    CalmCard(
        modifier = Modifier.padding(horizontal = ScreenPadding),
        contentPadding = PaddingValues(vertical = 4.dp),
        content = content
    )
}

@Composable
private fun SettingsPageColumn(tag: String, content: LazyListScope.() -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 640.dp)
            .testTag(tag),
        contentPadding = PaddingValues(top = 0.dp, bottom = 48.dp),
        content = content
    )
}

@Composable
private fun InCardDivider() {
    androidx.compose.material3.HorizontalDivider(
        modifier = Modifier.padding(horizontal = ScreenPadding),
        thickness = 0.5.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
    )
}

/* ───────── حساب ───────── */

@Composable
private fun AccountPage(currentUserId: String?, userDisplayName: String?, onShowMessage: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isSigningIn by remember { mutableStateOf(false) }
    SettingsPageColumn("settings_account") {
        item { SectionLabel("حساب گوگل") }
        item {
            SettingsCard {
                if (currentUserId == null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .clickable(enabled = !isSigningIn) {
                                isSigningIn = true
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = {
                                        isSigningIn = false
                                        onShowMessage("حساب گوگل متصل شد.")
                                    },
                                    onAuthError = { errMsg ->
                                        isSigningIn = false
                                        onShowMessage(errMsg)
                                    },
                                    scope = scope,
                                    onAuthCancelled = { isSigningIn = false }
                                )
                            }
                            .padding(horizontal = ScreenPadding, vertical = 14.dp)
                            .testTag("optional_google_sign_in_button"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("اتصال به حساب گوگل", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.primary)
                            Text("پشتیبان‌گیری ابری پیشرفت (اختیاری)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (isSigningIn) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .padding(horizontal = ScreenPadding, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(userDisplayName ?: "حساب گوگل", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("متصل و همگام", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        TextButton(
                            onClick = {
                                signOut(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onSignOutComplete = { onShowMessage("از حساب خارج شدید.") },
                                    scope = scope
                                )
                            },
                            modifier = Modifier.testTag("optional_sign_out_button")
                        ) { Text("خروج") }
                    }
                }
            }
        }
        item {
            Text(
                "بدون اتصال هم همهٔ پیشرفت‌ها امن روی همین دستگاه ذخیره می‌شوند.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = ScreenPadding + 4.dp, vertical = 12.dp)
            )
        }
    }
}

/* ───────── داده و عیب‌یابی ───────── */

@Composable
private fun DataPage(
    onExportApk: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    onResetAll: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val themeController = LocalAppThemeController.current
    val ui = com.example.ui.theme.rememberUiPrefs()
    SettingsPageColumn("settings_data") {
        item { SectionLabel("نگهداری") }
        item {
            SettingsCard {
                MinimalListRow(
                    title = "پاک‌سازی حافظهٔ موقت",
                    onClick = { onShowMessage(themeController.clearTemporaryCache()) },
                    modifier = Modifier.testTag("clear_cache_btn")
                )
                InCardDivider()
                MinimalListRow(
                    title = "ذخیرهٔ فایل نصبی (APK)",
                    subtitle = "برای نصب روی گوشی دیگر",
                    onClick = onExportApk,
                    modifier = Modifier.testTag("export_clean_apk_btn")
                )
                InCardDivider()
                MinimalListRow(
                    title = "ثبت خطا و عیب‌یاب",
                    trailingText = if (themeController.bugLogs.isNotEmpty()) BidiFormatter.applyPreferredDigits(themeController.bugLogs.size.toString()) else null,
                    onClick = onOpenDiagnostics,
                    modifier = Modifier.testTag("compact_bug_logger_card")
                )
            }
        }
        item { SectionLabel("بازنشانی") }
        item {
            SettingsCard {
                MinimalListRow(
                    title = "بازنشانی شخصی‌سازی ظاهر",
                    subtitle = "انیمیشن، گوشه‌ها، تراکم، پس‌زمینه، نوار پایین و چیدمان امروز",
                    showChevron = false,
                    onClick = {
                        ui.resetAll()
                        themeController.updateReduceMotion(false)
                        onShowMessage("شخصی‌سازی ظاهر به حالت پیش‌فرض برگشت.")
                    }
                )
                InCardDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clickable { onResetAll() }
                        .padding(horizontal = ScreenPadding, vertical = 16.dp)
                        .testTag("reset_all_settings_top_btn"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "بازنشانی همهٔ تنظیمات به پیش‌فرض",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun DiagnosticsPage(
    onShowMessage: (String) -> Unit
) {
    if (com.example.ui.theme.isMinimalUi()) DiagnosticsPageMinimal(onShowMessage = onShowMessage) else DiagnosticsPageClassic(onShowMessage = onShowMessage)
}

@Composable
private fun DiagnosticsPageClassic(
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val themeController = LocalAppThemeController.current
    val categories = listOf("فونت", "نمایش", "محتوا", "برنامه", "سایر")
    var selectedCategory by remember { mutableStateOf(categories.first()) }
    var bugText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 640.dp),
        contentPadding = PaddingValues(horizontal = ScreenPadding, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    val selected = selectedCategory == cat
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(
                                if (selected) MaterialTheme.colorScheme.surfaceVariant
                                else Color.Transparent
                            )
                            .border(
                                width = 0.5.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(9.dp)
                            )
                            .clickable { selectedCategory = cat }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = cat,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = bugText,
                onValueChange = { bugText = it },
                placeholder = { Text("توضیح کوتاه خطا…", style = MaterialTheme.typography.bodyMedium) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bug_logger_input")
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        if (bugText.isNotBlank()) {
                            themeController.addBugLog(selectedCategory, bugText)
                            bugText = ""
                            onShowMessage("خطا ثبت شد.")
                        } else {
                            onShowMessage("توضیح کوتاهی بنویسید.")
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("submit_bug_log_btn")
                ) {
                    Text("ثبت خطا")
                }

                TextButton(
                    onClick = {
                        val report = themeController.buildDeviceDiagnosticsSummary()
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        clipboard?.setPrimaryClip(ClipData.newPlainText("BugReport", report))
                        onShowMessage("گزارش فنی کپی شد.")
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("copy_bug_diagnostics_btn")
                ) {
                    Text("کپی گزارش")
                }
            }
        }

        item {
            Text(
                text = BidiFormatter.formatMixedPersianText(
                    "${Build.MANUFACTURER} ${Build.MODEL} · Android ${Build.VERSION.RELEASE}"
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (themeController.bugLogs.isNotEmpty()) {
            item { MinimalDivider(modifier = Modifier.padding(horizontal = 0.dp)) }
            itemsIndexed(themeController.bugLogs.take(10), key = { i, _ -> "buglog_$i" }, contentType = { _, _ -> "bug_log" }) { _, entry ->
                Text(
                    text = BidiFormatter.formatMixedPersianText(
                        "${entry.category}: ${entry.description}"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            item {
                TextButton(
                    onClick = {
                        themeController.clearBugLogs()
                        onShowMessage("گزارش‌ها پاک شد.")
                    }
                ) {
                    Text("پاک کردن گزارش‌ها", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun DiagnosticsPageMinimal(
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val themeController = LocalAppThemeController.current
    val categories = listOf("فونت", "نمایش", "محتوا", "برنامه", "سایر")
    var selectedCategory by remember { mutableStateOf(categories.first()) }
    var bugText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 640.dp),
        contentPadding = PaddingValues(horizontal = ScreenPadding, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    val selected = selectedCategory == cat
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(
                                if (selected) MaterialTheme.colorScheme.primaryContainer
                                else Color.Transparent
                            )
                            .border(
                                width = 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(9.dp)
                            )
                            .clickable { selectedCategory = cat }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = cat,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = bugText,
                onValueChange = { bugText = it },
                placeholder = { Text("توضیح کوتاه خطا…", style = MaterialTheme.typography.bodyMedium) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bug_logger_input")
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        if (bugText.isNotBlank()) {
                            themeController.addBugLog(selectedCategory, bugText)
                            bugText = ""
                            onShowMessage("خطا ثبت شد.")
                        } else {
                            onShowMessage("توضیح کوتاهی بنویسید.")
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("submit_bug_log_btn")
                ) {
                    Text("ثبت خطا")
                }

                TextButton(
                    onClick = {
                        val report = themeController.buildDeviceDiagnosticsSummary()
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        clipboard?.setPrimaryClip(ClipData.newPlainText("BugReport", report))
                        onShowMessage("گزارش فنی کپی شد.")
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("copy_bug_diagnostics_btn")
                ) {
                    Text("کپی گزارش")
                }
            }
        }

        item {
            Text(
                text = BidiFormatter.formatMixedPersianText(
                    "${Build.MANUFACTURER} ${Build.MODEL} · Android ${Build.VERSION.RELEASE}"
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (themeController.bugLogs.isNotEmpty()) {
            item { MinimalDivider(modifier = Modifier.padding(horizontal = 0.dp)) }
            itemsIndexed(themeController.bugLogs.take(10), key = { i, _ -> "buglog_$i" }, contentType = { _, _ -> "bug_log" }) { _, entry ->
                Text(
                    text = BidiFormatter.formatMixedPersianText(
                        "${entry.category}: ${entry.description}"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            item {
                TextButton(
                    onClick = {
                        themeController.clearBugLogs()
                        onShowMessage("گزارش‌ها پاک شد.")
                    }
                ) {
                    Text("پاک کردن گزارش‌ها", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

// ── قطعات مینیمال اختصاصی تنظیمات ──


