package com.example.ui.calm

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.ZeroLesson
import com.example.data.curriculum.normalizedSubjectId
import com.example.data.memorization.LessonMemo
import com.example.data.memorization.MemoGroup
import com.example.data.memorization.MemoItem
import com.example.data.memorization.MemoKind
import com.example.data.memorization.MemorizationCatalog
import com.example.data.memorization.MemorizedStore
import com.example.ui.components.BidiFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.material.icons.outlined.Lightbulb as LightbulbOutlined

internal const val SCOPE_ESS = "ess:"
internal const val SCOPE_FLASH = "flash:"

@Composable
internal fun rememberMemorizedStore(): MemorizedStore {
    val ctx = LocalContext.current
    return remember { MemorizedStore.get(ctx) }
}

/** نوار کنترل مطالعه: حالت خودآزمایی (پنهان کردن جواب) + فیلتر حفظ‌نشده‌ها. */
@Composable
internal fun MemoStudyControlsRow(
    recallMode: Boolean,
    onToggleRecall: () -> Unit,
    onlyUnlearned: Boolean,
    onToggleUnlearned: () -> Unit,
    accent: Color,
    modifier: Modifier = Modifier
) {
    if (com.example.ui.theme.isMinimalUi()) MemoStudyControlsRowMinimal(recallMode = recallMode, onToggleRecall = onToggleRecall, onlyUnlearned = onlyUnlearned, onToggleUnlearned = onToggleUnlearned, accent = accent, modifier = modifier) else MemoStudyControlsRowClassic(recallMode = recallMode, onToggleRecall = onToggleRecall, onlyUnlearned = onlyUnlearned, onToggleUnlearned = onToggleUnlearned, accent = accent, modifier = modifier)
}

@Composable
private fun MemoStudyControlsRowClassic(
    recallMode: Boolean,
    onToggleRecall: () -> Unit,
    onlyUnlearned: Boolean,
    onToggleUnlearned: () -> Unit,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.colorScheme
    HScrollRow(
        modifier = modifier.padding(vertical = 4.dp),
        contentPadding = PaddingValues(horizontal = ScreenPadding),
        snap = false,
        tag = "memo_study_controls_row"
    ) {
        item(key = "recall_mode") {
            FilterChip(
                selected = recallMode,
                onClick = onToggleRecall,
                leadingIcon = {
                    Icon(
                        imageVector = if (recallMode) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                label = {
                    Text(
                        text = if (recallMode) "خودآزمایی روشن (جواب پنهان)" else "حالت خودآزمایی",
                        maxLines = 1,
                        softWrap = false
                    )
                },
                shape = RoundedCornerShape(14.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = accent,
                    selectedLabelColor = Color.White,
                    selectedLeadingIconColor = Color.White
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("memo_recall_toggle")
            )
        }
        item(key = "unlearned_only") {
            FilterChip(
                selected = onlyUnlearned,
                onClick = onToggleUnlearned,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.BookmarkAdded,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                label = { Text("فقط حفظ‌نشده‌ها", maxLines = 1, softWrap = false) },
                shape = RoundedCornerShape(14.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = c.secondary,
                    selectedLabelColor = c.onSecondary,
                    selectedLeadingIconColor = c.onSecondary
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("memo_unlearned_toggle")
            )
        }
    }
}

@Composable
private fun MemoStudyControlsRowMinimal(
    recallMode: Boolean,
    onToggleRecall: () -> Unit,
    onlyUnlearned: Boolean,
    onToggleUnlearned: () -> Unit,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.colorScheme
    HScrollRow(
        modifier = modifier.padding(vertical = 4.dp),
        contentPadding = PaddingValues(horizontal = ScreenPadding),
        snap = false,
        tag = "memo_study_controls_row"
    ) {
        item(key = "recall_mode") {
            FilterChip(
                selected = recallMode,
                onClick = onToggleRecall,
                leadingIcon = {
                    Icon(
                        imageVector = if (recallMode) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                label = {
                    Text(
                        text = if (recallMode) "خودآزمایی روشن (جواب پنهان)" else "حالت خودآزمایی",
                        maxLines = 1,
                        softWrap = false
                    )
                },
                shape = RoundedCornerShape(8.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = accent,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("memo_recall_toggle")
            )
        }
        item(key = "unlearned_only") {
            FilterChip(
                selected = onlyUnlearned,
                onClick = onToggleUnlearned,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.BookmarkAdded,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                label = { Text("فقط حفظ‌نشده‌ها", maxLines = 1, softWrap = false) },
                shape = RoundedCornerShape(8.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = accent,
                    selectedLabelColor = c.onPrimary,
                    selectedLeadingIconColor = c.onPrimary
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("memo_unlearned_toggle")
            )
        }
    }
}

/** ردیف فیلتر نوع حفظ‌کردنی (فرمول، تعریف، تاریخ، آیه و پیام…). */
@Composable
internal fun MemoKindFilterRow(
    availableKinds: List<MemoKind>,
    selectedKind: MemoKind?,
    onSelectKind: (MemoKind?) -> Unit,
    accent: Color,
    modifier: Modifier = Modifier
) {
    if (com.example.ui.theme.isMinimalUi()) MemoKindFilterRowMinimal(availableKinds = availableKinds, selectedKind = selectedKind, onSelectKind = onSelectKind, accent = accent, modifier = modifier) else MemoKindFilterRowClassic(availableKinds = availableKinds, selectedKind = selectedKind, onSelectKind = onSelectKind, accent = accent, modifier = modifier)
}

@Composable
private fun MemoKindFilterRowClassic(
    availableKinds: List<MemoKind>,
    selectedKind: MemoKind?,
    onSelectKind: (MemoKind?) -> Unit,
    accent: Color,
    modifier: Modifier = Modifier
) {
    if (availableKinds.size <= 1) return
    HScrollRow(
        modifier = modifier.padding(vertical = 2.dp),
        contentPadding = PaddingValues(horizontal = ScreenPadding),
        snap = false,
        tag = "memo_kind_filter_row"
    ) {
        item(key = "kind_all") {
            FilterChip(
                selected = selectedKind == null,
                onClick = { onSelectKind(null) },
                label = { Text("همه", maxLines = 1, softWrap = false) },
                shape = RoundedCornerShape(14.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = accent,
                    selectedLabelColor = Color.White
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("memo_kind_all")
            )
        }
        items(availableKinds, key = { it.name }) { kind ->
            FilterChip(
                selected = selectedKind == kind,
                onClick = { onSelectKind(if (selectedKind == kind) null else kind) },
                label = { Text(kind.label, maxLines = 1, softWrap = false) },
                shape = RoundedCornerShape(14.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = accent,
                    selectedLabelColor = Color.White
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("memo_kind_${kind.name.lowercase()}")
            )
        }
    }
}

@Composable
private fun MemoKindFilterRowMinimal(
    availableKinds: List<MemoKind>,
    selectedKind: MemoKind?,
    onSelectKind: (MemoKind?) -> Unit,
    accent: Color,
    modifier: Modifier = Modifier
) {
    if (availableKinds.size <= 1) return
    HScrollRow(
        modifier = modifier.padding(vertical = 2.dp),
        contentPadding = PaddingValues(horizontal = ScreenPadding),
        snap = false,
        tag = "memo_kind_filter_row"
    ) {
        item(key = "kind_all") {
            FilterChip(
                selected = selectedKind == null,
                onClick = { onSelectKind(null) },
                label = { Text("همه", maxLines = 1, softWrap = false) },
                shape = RoundedCornerShape(8.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = accent,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("memo_kind_all")
            )
        }
        items(availableKinds, key = { it.name }) { kind ->
            FilterChip(
                selected = selectedKind == kind,
                onClick = { onSelectKind(if (selectedKind == kind) null else kind) },
                label = { Text(kind.label, maxLines = 1, softWrap = false) },
                shape = RoundedCornerShape(8.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = accent,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("memo_kind_${kind.name.lowercase()}")
            )
        }
    }
}

/** کارت یک گروه حفظی؛ هر ردیف با لمس «حفظ شد» علامت می‌خورد و از خودآزمایی پشتیبانی می‌کند. */
@Composable
fun MemoGroupCard(
    group: MemoGroup,
    accentRaw: Color,
    scope: String,
    store: MemorizedStore,
    modifier: Modifier = Modifier,
    recallMode: Boolean = false,
    onlyUnlearned: Boolean = false
) {
    if (com.example.ui.theme.isMinimalUi()) MemoGroupCardMinimal(group = group, accentRaw = accentRaw, scope = scope, store = store, modifier = modifier, recallMode = recallMode, onlyUnlearned = onlyUnlearned) else MemoGroupCardClassic(group = group, accentRaw = accentRaw, scope = scope, store = store, modifier = modifier, recallMode = recallMode, onlyUnlearned = onlyUnlearned)
}

@Composable
private fun MemoGroupCardClassic(
    group: MemoGroup,
    accentRaw: Color,
    scope: String,
    store: MemorizedStore,
    modifier: Modifier = Modifier,
    recallMode: Boolean = false,
    onlyUnlearned: Boolean = false
) {
    val c = MaterialTheme.colorScheme
    val accent = readableAccent(accentRaw)
    val groupKeys = remember(scope, group) { group.items.map { LessonMemo.itemKey(scope, it) } }
    val doneCount = remember(groupKeys, store.keys) { LessonMemo.countMemorizedKeys(groupKeys, store.keys) }
    val allDone = doneCount == group.items.size && group.items.isNotEmpty()
    val visibleItems = remember(group.items, onlyUnlearned, store.keys) {
        if (!onlyUnlearned) group.items
        else group.items.filter { !store.isMemorized(LessonMemo.itemKey(scope, it)) }
    }
    if (visibleItems.isEmpty()) return

    CalmCard(modifier = modifier, contentPadding = PaddingValues(start = 6.dp, end = 6.dp, top = 12.dp, bottom = 6.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    group.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = c.onSurface
                )
                Text(
                    "${faDigits(doneCount)} از ${faDigits(group.items.size)} حفظ شد",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (allDone) CalmSuccess else c.onSurfaceVariant
                )
            }
            StatusPill(text = group.kind.label, color = accent)
            TextButton(
                onClick = { store.setBatch(groupKeys, !allDone) },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = Icons.Filled.DoneAll,
                    contentDescription = if (allDone) "بازنشانی تیک‌های گروه" else "تیک زدن همهٔ گروه",
                    tint = if (allDone) CalmSuccess else accent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = if (allDone) "پاک" else "همه",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (allDone) CalmSuccess else accent
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        visibleItems.forEachIndexed { i, item ->
            MemoItemRow(
                item = item,
                index = i,
                scope = scope,
                accent = accent,
                store = store,
                recallMode = recallMode
            )
        }
    }
}

@Composable
private fun MemoGroupCardMinimal(
    group: MemoGroup,
    accentRaw: Color,
    scope: String,
    store: MemorizedStore,
    modifier: Modifier = Modifier,
    recallMode: Boolean = false,
    onlyUnlearned: Boolean = false
) {
    val c = MaterialTheme.colorScheme
    val accent = readableAccent(accentRaw)
    val groupKeys = remember(scope, group) { group.items.map { LessonMemo.itemKey(scope, it) } }
    val doneCount = remember(groupKeys, store.keys) { LessonMemo.countMemorizedKeys(groupKeys, store.keys) }
    val allDone = doneCount == group.items.size && group.items.isNotEmpty()
    val visibleItems = remember(group.items, onlyUnlearned, store.keys) {
        if (!onlyUnlearned) group.items
        else group.items.filter { !store.isMemorized(LessonMemo.itemKey(scope, it)) }
    }
    if (visibleItems.isEmpty()) return

    CalmCard(modifier = modifier, contentPadding = PaddingValues(start = 6.dp, end = 6.dp, top = 12.dp, bottom = 6.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    group.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = c.onSurface
                )
                Text(
                    "${faDigits(doneCount)} از ${faDigits(group.items.size)} حفظ شد",
                    style = MaterialTheme.typography.labelSmall,
                    color = c.onSurfaceVariant
                )
            }
            StatusPill(text = group.kind.label, color = accent)
            TextButton(
                onClick = { store.setBatch(groupKeys, !allDone) },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = Icons.Filled.DoneAll,
                    contentDescription = if (allDone) "بازنشانی تیک‌های گروه" else "تیک زدن همهٔ گروه",
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = if (allDone) "پاک" else "همه",
                    style = MaterialTheme.typography.labelMedium,
                    color = accent
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        visibleItems.forEachIndexed { i, item ->
            MemoItemRow(
                item = item,
                index = i,
                scope = scope,
                accent = accent,
                store = store,
                recallMode = recallMode
            )
        }
    }
}

@Composable
internal fun MemoItemRow(
    item: MemoItem,
    index: Int,
    scope: String,
    accent: Color,
    store: MemorizedStore,
    compact: Boolean = false,
    recallMode: Boolean = false
) {
    if (com.example.ui.theme.isMinimalUi()) MemoItemRowMinimal(item = item, index = index, scope = scope, accent = accent, store = store, compact = compact, recallMode = recallMode) else MemoItemRowClassic(item = item, index = index, scope = scope, accent = accent, store = store, compact = compact, recallMode = recallMode)
}

@Composable
private fun MemoItemRowClassic(
    item: MemoItem,
    index: Int,
    scope: String,
    accent: Color,
    store: MemorizedStore,
    compact: Boolean = false,
    recallMode: Boolean = false
) {
    val c = MaterialTheme.colorScheme
    val key = remember(scope, item) { LessonMemo.itemKey(scope, item) }
    val done = store.isMemorized(key)
    var revealed by rememberSaveable(key, recallMode) { mutableStateOf(false) }
    val showDetail = !recallMode || revealed
    val badgeBg by animateColorAsState(if (done) accent else accent.copy(alpha = 0.13f), spring(), label = "memoBadge")

    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable {
                if (recallMode && !revealed) {
                    revealed = true
                } else if (!recallMode) {
                    store.toggle(key)
                } else {
                    revealed = false
                }
            }
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .clickable { store.toggle(key) },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                if (done) Icon(Icons.Filled.Check, contentDescription = "حفظ شد", tint = c.surface, modifier = Modifier.size(15.dp))
                else Text(faDigits(index + 1), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = accent)
            }
        }
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                com.example.ui.calm.reading.rememberArabicStyled(BidiFormatter.formatMixedPersianText(item.title)),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (done) c.onSurfaceVariant else c.onSurface,
                maxLines = if (compact) 3 else Int.MAX_VALUE,
                overflow = TextOverflow.Ellipsis
            )
            if (item.detail.isNotBlank()) {
                if (!showDetail) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = accent.copy(alpha = 0.10f),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Text(
                            text = "برای دیدن پاسخ و بررسی حفظ‌بودن لمس کن",
                            style = MaterialTheme.typography.labelMedium,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                } else {
                    val codeParse = remember(item.detail) { com.example.ui.calm.art.CodeLetterParser.parse(item.detail) }
                    if (!compact && codeParse.isCode) {
                        Spacer(Modifier.height(6.dp))
                        com.example.ui.calm.art.MnemonicCodeTiles(letters = codeParse.letters, base = accent)
                        if (codeParse.rest.isNotEmpty()) {
                            Text(
                                com.example.ui.calm.reading.rememberArabicStyled(BidiFormatter.formatMixedPersianText(codeParse.rest.joinToString("\n"))),
                                style = MaterialTheme.typography.bodyMedium,
                                color = c.onSurfaceVariant
                            )
                        }
                    } else {
                        Text(
                            com.example.ui.calm.reading.rememberArabicStyled(BidiFormatter.formatMixedPersianText(item.detail)),
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.onSurfaceVariant,
                            maxLines = if (compact) 3 else Int.MAX_VALUE,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (recallMode) {
                        Row(
                            modifier = Modifier.padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = { if (!done) store.toggle(key) else revealed = false },
                                shape = RoundedCornerShape(10.dp),
                                color = if (done) CalmSuccess.copy(alpha = 0.14f) else accent.copy(alpha = 0.14f),
                                modifier = Modifier.heightIn(min = 36.dp)
                            ) {
                                Text(
                                    text = if (done) "حفظ شد ✓" else "بلد بودم؛ تیک بزن",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (done) CalmSuccess else accent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MemoItemRowMinimal(
    item: MemoItem,
    index: Int,
    scope: String,
    accent: Color,
    store: MemorizedStore,
    compact: Boolean = false,
    recallMode: Boolean = false
) {
    val c = MaterialTheme.colorScheme
    val key = remember(scope, item) { LessonMemo.itemKey(scope, item) }
    val done = store.isMemorized(key)
    var revealed by rememberSaveable(key, recallMode) { mutableStateOf(false) }
    val showDetail = !recallMode || revealed
    val badgeBg by animateColorAsState(if (done) accent else accent.copy(alpha = 0.13f), spring(), label = "memoBadge")

    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable {
                if (recallMode && !revealed) {
                    revealed = true
                } else if (!recallMode) {
                    store.toggle(key)
                } else {
                    revealed = false
                }
            }
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .clickable { store.toggle(key) },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                if (done) Icon(Icons.Filled.Check, contentDescription = "حفظ شد", tint = c.surface, modifier = Modifier.size(15.dp))
                else Text(faDigits(index + 1), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = accent)
            }
        }
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                com.example.ui.calm.reading.rememberArabicStyled(BidiFormatter.formatMixedPersianText(item.title)),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (done) c.onSurfaceVariant else c.onSurface,
                maxLines = if (compact) 3 else Int.MAX_VALUE,
                overflow = TextOverflow.Ellipsis
            )
            if (item.detail.isNotBlank()) {
                if (!showDetail) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, c.outlineVariant),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Text(
                            text = "برای دیدن پاسخ و بررسی حفظ‌بودن لمس کن",
                            style = MaterialTheme.typography.labelMedium,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                } else {
                    val codeParse = remember(item.detail) { com.example.ui.calm.art.CodeLetterParser.parse(item.detail) }
                    if (!compact && codeParse.isCode) {
                        Spacer(Modifier.height(6.dp))
                        com.example.ui.calm.art.MnemonicCodeTiles(letters = codeParse.letters, base = accent)
                        if (codeParse.rest.isNotEmpty()) {
                            Text(
                                com.example.ui.calm.reading.rememberArabicStyled(BidiFormatter.formatMixedPersianText(codeParse.rest.joinToString("\n"))),
                                style = MaterialTheme.typography.bodyMedium,
                                color = c.onSurfaceVariant
                            )
                        }
                    } else {
                        Text(
                            com.example.ui.calm.reading.rememberArabicStyled(BidiFormatter.formatMixedPersianText(item.detail)),
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.onSurfaceVariant,
                            maxLines = if (compact) 3 else Int.MAX_VALUE,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (recallMode) {
                        Row(
                            modifier = Modifier.padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = { if (!done) store.toggle(key) else revealed = false },
                                shape = RoundedCornerShape(8.dp),
                                color = Color.Transparent,
                                border = BorderStroke(1.dp, if (done) c.outlineVariant else accent),
                                modifier = Modifier.heightIn(min = 36.dp)
                            ) {
                                Text(
                                    text = if (done) "حفظ شد" else "بلد بودم؛ تیک بزن",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (done) c.onSurfaceVariant else accent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** کارت تکی (نتیجهٔ جستجو یا فلش‌کارت) با تیک «حفظ شد». */
@Composable
internal fun MemoStandaloneCard(
    source: String?,
    item: MemoItem,
    scope: String,
    rawColor: Color,
    store: MemorizedStore,
    modifier: Modifier = Modifier,
    recallMode: Boolean = false,
    onOpen: (() -> Unit)?
) {
    val accent = readableAccent(rawColor)
    CalmCard(modifier = modifier, onClick = onOpen, contentPadding = PaddingValues(start = 6.dp, end = 6.dp, top = 8.dp, bottom = 4.dp)) {
        if (source != null) {
            Text(
                source,
                style = MaterialTheme.typography.labelMedium,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 10.dp)
            )
        }
        MemoItemRow(item, 0, scope, accent, store, compact = onOpen != null, recallMode = recallMode && onOpen == null)
    }
}

/** کارت ورودی «حفظ‌کردنی‌های این درس» در بخش هر درس (SubjectDetailScreen). */
@Composable
fun SubjectMemorizablesCard(
    subjectId: String,
    lessons: List<ZeroLesson>,
    nav: CalmNavigator,
    modifier: Modifier = Modifier
) {
    if (com.example.ui.theme.isMinimalUi()) SubjectMemorizablesCardMinimal(subjectId = subjectId, lessons = lessons, nav = nav, modifier = modifier) else SubjectMemorizablesCardClassic(subjectId = subjectId, lessons = lessons, nav = nav, modifier = modifier)
}

@Composable
private fun SubjectMemorizablesCardClassic(
    subjectId: String,
    lessons: List<ZeroLesson>,
    nav: CalmNavigator,
    modifier: Modifier = Modifier
) {
    val meta = remember(subjectId) { SubjectCatalog.getSubjectById(subjectId) }
    val store = rememberMemorizedStore()
    val accent = readableAccent(meta.color)
    val c = MaterialTheme.colorScheme
    val essCount = remember(subjectId) {
        MemorizationCatalog.subjectEssentialCount(subjectId) + (LessonMemo.goldenCodes(subjectId)?.items?.size ?: 0)
    }
    val flashCount = rememberFlashCount(subjectId)
    val allKeys by produceState<List<String>?>(null, subjectId, lessons) {
        value = withContext(Dispatchers.Default) { LessonMemo.subjectAllKeys(subjectId, lessons) }
    }
    val totalCount = allKeys?.size ?: (essCount + flashCount)
    val doneCount = remember(allKeys, store.keys) {
        val keys = allKeys ?: return@remember 0
        LessonMemo.countMemorizedKeys(keys, store.keys)
    }
    if (totalCount <= 0) return

    val dark = c.background.red < 0.5f
    Surface(
        onClick = { nav.push(Route.Memorize(subjectId)) },
        shape = RoundedCornerShape(22.dp),
        color = meta.color.copy(alpha = if (dark) 0.16f else 0.08f).compositeOver(c.surfaceContainerLow),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.24f)),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = 10.dp)
            .testTag("subject_memorizables_card_$subjectId")
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = accent, modifier = Modifier.size(21.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "حفظ‌کردنی‌های ${meta.shortTitle}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = c.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(Modifier.width(8.dp))
                        StatusPill(text = "${faDigits(totalCount)} مورد", color = accent)
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = buildString {
                            if (essCount > 0) append("${faDigits(essCount)} نکته قطعی")
                            if (flashCount > 0) {
                                if (isNotEmpty()) append(" • ")
                                append("${faDigits(flashCount)} فلش‌کارت")
                            }
                            if (doneCount > 0) {
                                if (isNotEmpty()) append(" • ")
                                append("${faDigits(doneCount)} حفظ شده")
                            } else if (isEmpty()) {
                                append("فرمول‌ها، تعاریف، واژه‌ها و نکات امتحانی")
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = c.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            if (doneCount > 0 && totalCount > 0) {
                Spacer(Modifier.height(10.dp))
                ThinProgress(doneCount.toFloat() / totalCount, height = 5.dp, barColor = accent)
            }
        }
    }
}

@Composable
private fun SubjectMemorizablesCardMinimal(
    subjectId: String,
    lessons: List<ZeroLesson>,
    nav: CalmNavigator,
    modifier: Modifier = Modifier
) {
    val meta = remember(subjectId) { SubjectCatalog.getSubjectById(subjectId) }
    val store = rememberMemorizedStore()
    val accent = readableAccent(meta.color)
    val c = MaterialTheme.colorScheme
    val essCount = remember(subjectId) {
        MemorizationCatalog.subjectEssentialCount(subjectId) + (LessonMemo.goldenCodes(subjectId)?.items?.size ?: 0)
    }
    val flashCount = rememberFlashCount(subjectId)
    val allKeys by produceState<List<String>?>(null, subjectId, lessons) {
        value = withContext(Dispatchers.Default) { LessonMemo.subjectAllKeys(subjectId, lessons) }
    }
    val totalCount = allKeys?.size ?: (essCount + flashCount)
    val doneCount = remember(allKeys, store.keys) {
        val keys = allKeys ?: return@remember 0
        LessonMemo.countMemorizedKeys(keys, store.keys)
    }
    if (totalCount <= 0) return

    Surface(
        onClick = { nav.push(Route.Memorize(subjectId)) },
        shape = RoundedCornerShape(12.dp),
        color = c.surface,
        border = BorderStroke(1.dp, c.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = 10.dp)
            .testTag("subject_memorizables_card_$subjectId")
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.LightbulbOutlined, contentDescription = null, tint = c.onSurfaceVariant, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "حفظ‌کردنی‌های ${meta.shortTitle}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = c.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(Modifier.width(8.dp))
                        StatusPill(text = "${faDigits(totalCount)} مورد", color = accent)
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = buildString {
                            if (essCount > 0) append("${faDigits(essCount)} نکته قطعی")
                            if (flashCount > 0) {
                                if (isNotEmpty()) append(" • ")
                                append("${faDigits(flashCount)} فلش‌کارت")
                            }
                            if (doneCount > 0) {
                                if (isNotEmpty()) append(" • ")
                                append("${faDigits(doneCount)} حفظ شده")
                            } else if (isEmpty()) {
                                append("فرمول‌ها، تعاریف، واژه‌ها و نکات امتحانی")
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = c.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = null,
                    tint = c.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }
            if (doneCount > 0 && totalCount > 0) {
                Spacer(Modifier.height(10.dp))
                ThinProgress(doneCount.toFloat() / totalCount, height = 4.dp, barColor = accent)
            }
        }
    }
}

/** کارت دسترسی سریع «حفظ‌کردنی‌ها» برای صفحهٔ امروز. */
@Composable
fun MemorizablesQuickCard(
    nextLesson: ZeroLesson?,
    nav: CalmNavigator,
    modifier: Modifier = Modifier
) {
    if (com.example.ui.theme.isMinimalUi()) MemorizablesQuickCardMinimal(nextLesson = nextLesson, nav = nav, modifier = modifier) else MemorizablesQuickCardClassic(nextLesson = nextLesson, nav = nav, modifier = modifier)
}

@Composable
private fun MemorizablesQuickCardClassic(
    nextLesson: ZeroLesson?,
    nav: CalmNavigator,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.colorScheme
    val warm = Tone.tertiary
    val store = rememberMemorizedStore()
    val totalMemorized = store.keys.size
    CalmCard(
        modifier = modifier
            .padding(horizontal = ScreenPadding, vertical = 6.dp)
            .testTag("today_memorizables_card"),
        onClick = { nav.push(Route.Memorize(null)) },
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(warm.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = warm, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "حفظ‌کردنی‌ها",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = c.onSurface
                    )
                    Spacer(Modifier.width(8.dp))
                    StatusPill(
                        text = if (totalMemorized > 0) "${faDigits(totalMemorized)} حفظ شده" else "همهٔ دروس",
                        color = warm
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    "هرچیزی که قطعا باید حفظ کنی؛ تفکیک‌شده برای هر درس",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = warm, modifier = Modifier.size(22.dp))
        }
        if (nextLesson != null) {
            val nextMeta = remember(nextLesson.id) { SubjectCatalog.getSubjectById(nextLesson.normalizedSubjectId()) }
            Spacer(Modifier.height(10.dp))
            Surface(
                onClick = { nav.push(Route.LessonMemorize(nextLesson.id)) },
                shape = RoundedCornerShape(12.dp),
                color = c.surfaceContainerHigh,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("today_next_lesson_memorize_btn")
            ) {
                Row(
                    Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "حفظ‌کردنی‌های درس بعدی (${nextMeta.shortTitle})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = readableAccent(nextMeta.color),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = null,
                        tint = readableAccent(nextMeta.color),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MemorizablesQuickCardMinimal(
    nextLesson: ZeroLesson?,
    nav: CalmNavigator,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.colorScheme
    val warm = MaterialTheme.colorScheme.primary
    val store = rememberMemorizedStore()
    val totalMemorized = store.keys.size
    CalmCard(
        modifier = modifier
            .padding(horizontal = ScreenPadding, vertical = 6.dp)
            .testTag("today_memorizables_card"),
        onClick = { nav.push(Route.Memorize(null)) },
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.LightbulbOutlined, contentDescription = null, tint = c.onSurfaceVariant, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "حفظ‌کردنی‌ها",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = c.onSurface
                    )
                    Spacer(Modifier.width(8.dp))
                    StatusPill(
                        text = if (totalMemorized > 0) "${faDigits(totalMemorized)} حفظ شده" else "همهٔ دروس",
                        color = warm
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    "هرچیزی که قطعا باید حفظ کنی؛ تفکیک‌شده برای هر درس",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = c.onSurfaceVariant, modifier = Modifier.size(22.dp))
        }
        if (nextLesson != null) {
            val nextMeta = remember(nextLesson.id) { SubjectCatalog.getSubjectById(nextLesson.normalizedSubjectId()) }
            Spacer(Modifier.height(10.dp))
            Surface(
                onClick = { nav.push(Route.LessonMemorize(nextLesson.id)) },
                shape = RoundedCornerShape(8.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, c.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("today_next_lesson_memorize_btn")
            ) {
                Row(
                    Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "حفظ‌کردنی‌های درس بعدی (${nextMeta.shortTitle})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = readableAccent(nextMeta.color),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = null,
                        tint = readableAccent(nextMeta.color),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

/** کارت «پیش از درس بعدی، این‌ها را حفظ کن» (نگه‌داشته‌شده برای سازگاری). */
@Composable
fun MemorizeBeforeCard(next: ZeroLesson, nav: CalmNavigator, modifier: Modifier = Modifier) {
    if (com.example.ui.theme.isMinimalUi()) MemorizeBeforeCardMinimal(next = next, nav = nav, modifier = modifier) else MemorizeBeforeCardClassic(next = next, nav = nav, modifier = modifier)
}

@Composable
private fun MemorizeBeforeCardClassic(next: ZeroLesson, nav: CalmNavigator, modifier: Modifier = Modifier) {
    val subjectId = remember(next.id) { next.normalizedSubjectId() }
    val meta = remember(subjectId) { SubjectCatalog.getSubjectById(subjectId) }
    val preview: MemoGroup? = remember(next.id) {
        LessonMemo.groupsFor(next, enrich = false).firstOrNull() ?: MemorizationCatalog.subjectEssentials(subjectId).firstOrNull()
    }
    val c = MaterialTheme.colorScheme
    val warm = Tone.tertiary
    CalmCard(
        modifier = modifier.testTag("today_memorize_card"),
        onClick = { nav.push(Route.LessonMemorize(next.id)) },
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(36.dp).clip(RoundedCornerShape(11.dp)).background(warm.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = warm, modifier = Modifier.size(19.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("اول این‌ها را حفظ کن", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = c.onSurface)
                Text(preview?.title ?: "حفظ‌کردنی‌های ${meta.shortTitle}", style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant, maxLines = 3, overflow = TextOverflow.Ellipsis)
            }
        }
        val items = preview?.items.orEmpty().take(3)
        if (items.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            items.forEach { item ->
                Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
                    Box(Modifier.padding(top = 8.dp).size(5.dp).clip(CircleShape).background(readableAccent(meta.color)))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        com.example.ui.calm.reading.rememberArabicStyled(BidiFormatter.formatMixedPersianText(if (item.detail.isBlank()) item.title else "${item.title}: ${item.detail}")),
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.onSurface,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun MemorizeBeforeCardMinimal(next: ZeroLesson, nav: CalmNavigator, modifier: Modifier = Modifier) {
    val subjectId = remember(next.id) { next.normalizedSubjectId() }
    val meta = remember(subjectId) { SubjectCatalog.getSubjectById(subjectId) }
    val preview: MemoGroup? = remember(next.id) {
        LessonMemo.groupsFor(next, enrich = false).firstOrNull() ?: MemorizationCatalog.subjectEssentials(subjectId).firstOrNull()
    }
    val c = MaterialTheme.colorScheme
    val warm = MaterialTheme.colorScheme.primary
    CalmCard(
        modifier = modifier.testTag("today_memorize_card"),
        onClick = { nav.push(Route.LessonMemorize(next.id)) },
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.LightbulbOutlined, contentDescription = null, tint = c.onSurfaceVariant, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("اول این‌ها را حفظ کن", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = c.onSurface)
                Text(preview?.title ?: "حفظ‌کردنی‌های ${meta.shortTitle}", style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant, maxLines = 3, overflow = TextOverflow.Ellipsis)
            }
        }
        val items = preview?.items.orEmpty().take(3)
        if (items.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            items.forEach { item ->
                Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
                    Box(Modifier.padding(top = 8.dp).size(5.dp).clip(CircleShape).background(readableAccent(meta.color)))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        com.example.ui.calm.reading.rememberArabicStyled(BidiFormatter.formatMixedPersianText(if (item.detail.isBlank()) item.title else "${item.title}: ${item.detail}")),
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.onSurface,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
