package com.example.ui.wash

import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.nativeKeyCode
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.ui.calm.faDigits
import com.example.ui.svgtext.Text
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

/*
 * خوانندهٔ درس «موج رنگ» با شش حالت خواندن (ReadingMode). صفحه به رنگ درس است؛ هر بخش (مقدمه، گام‌ها،
 * مثال‌ها، جمع‌بندی با واژه‌نامه و کادرهای نکته/دام/رمز، سؤال پایانی) همان کامپوزبل خوانندهٔ اصلی است
 * و فقط ظرفش عوض می‌شود. کلیدهای گوشی: چپ/۶ = بعدی (RTL)، راست/۴ = قبلی، بالا/پایین/۲/۸ = پیمایش
 * (در عمودی صفحه‌ای، در انتهای صفحه به صفحهٔ بعد)، ۵ = متوجه شدم.
 */
@Composable
fun WashReaderFrame(
    subjectId: String,
    breadcrumb: String,
    sectionLabels: List<String>,
    index: Int,
    onIndexChange: (Int) -> Unit,
    finished: Boolean,
    onFinish: () -> Unit,
    onClose: () -> Unit,
    headerActions: @Composable RowScope.() -> Unit,
    chips: @Composable RowScope.() -> Unit,
    track: @Composable () -> Unit,
    section: @Composable ColumnScope.(Int) -> Unit,
    focusText: @Composable ColumnScope.() -> Unit,
    finishedContent: @Composable () -> Unit
) {
    val dark = LocalWashDark.current
    val wc = remember(subjectId, dark) { WashPalette.colors(subjectId, dark) }
    val c = MaterialTheme.colorScheme
    val small = isSmallScreen()
    val chosen = rememberReadingMode()
    val mode = chosen.resolve(small)
    val count = sectionLabels.size.coerceAtLeast(1)
    var showPicker by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val rootFocus = remember { FocusRequester() }
    val motion = washMotionLevel()

    // وضعیت ظرف‌ها (بالا آورده شده تا کلیدهای گوشی به آن‌ها دسترسی داشته باشند)
    val pageScrolls = remember(count) { List(count) { ScrollState(0) } }
    val hPager = rememberPagerState(initialPage = index.coerceIn(0, count - 1)) { count }
    val vPager = rememberPagerState(initialPage = index.coerceIn(0, count - 1)) { count }
    val list = rememberLazyListState(initialFirstVisibleItemIndex = index.coerceIn(0, count - 1))
    val focusList = rememberLazyListState()
    var viewportPx by remember { mutableStateOf(600f) }

    // همگام‌سازی صفحه‌گردان‌ها با شمارهٔ بخش
    LaunchedEffect(mode, hPager) { snapshotFlow { hPager.settledPage }.collect { if (mode == ReadingMode.HORIZONTAL_RTL) onIndexChange(it) } }
    LaunchedEffect(mode, vPager) { snapshotFlow { vPager.settledPage }.collect { if (mode == ReadingMode.VERTICAL_PAGER) onIndexChange(it) } }
    LaunchedEffect(mode, list) {
        snapshotFlow { list.firstVisibleItemIndex }.collect { if (mode == ReadingMode.VERTICAL_SCROLL) onIndexChange(it.coerceIn(0, count - 1)) }
    }
    LaunchedEffect(index, mode) {
        when (mode) {
            ReadingMode.HORIZONTAL_RTL -> if (hPager.currentPage != index) hPager.scrollToPage(index.coerceIn(0, count - 1))
            ReadingMode.VERTICAL_PAGER -> if (vPager.currentPage != index) vPager.scrollToPage(index.coerceIn(0, count - 1))
            else -> Unit
        }
    }
    LaunchedEffect(Unit) { runCatching { rootFocus.requestFocus() } }

    val isLast = index >= count - 1
    val goNext: () -> Unit = {
        if (isLast) onFinish() else when (mode) {
            ReadingMode.HORIZONTAL_RTL -> scope.launch { hPager.animateScrollToPage(index + 1) }
            ReadingMode.VERTICAL_PAGER -> scope.launch { vPager.animateScrollToPage(index + 1) }
            ReadingMode.VERTICAL_SCROLL -> scope.launch { list.animateScrollToItem(index + 1) }
            else -> onIndexChange(index + 1)
        }
    }
    val goPrev: () -> Unit = {
        if (index > 0) when (mode) {
            ReadingMode.HORIZONTAL_RTL -> scope.launch { hPager.animateScrollToPage(index - 1) }
            ReadingMode.VERTICAL_PAGER -> scope.launch { vPager.animateScrollToPage(index - 1) }
            ReadingMode.VERTICAL_SCROLL -> scope.launch { list.animateScrollToItem(index - 1) }
            else -> onIndexChange(index - 1)
        }
    }
    fun scrollBy(down: Boolean): Boolean {
        val delta = viewportPx * 0.6f * (if (down) 1f else -1f)
        when (mode) {
            ReadingMode.VERTICAL_SCROLL -> {
                val can = if (down) list.canScrollForward else list.canScrollBackward
                if (!can) return false
                scope.launch { list.animateScrollBy(delta) }; return true
            }
            ReadingMode.FOCUS_TEXT -> {
                val can = if (down) focusList.canScrollForward else focusList.canScrollBackward
                if (!can) return false
                scope.launch { focusList.animateScrollBy(delta) }; return true
            }
            else -> {
                val i = when (mode) {
                    ReadingMode.HORIZONTAL_RTL -> hPager.currentPage
                    ReadingMode.VERTICAL_PAGER -> vPager.currentPage
                    else -> index
                }.coerceIn(0, count - 1)
                val s = pageScrolls[i]
                val can = if (down) s.canScrollForward else s.canScrollBackward
                if (can) { scope.launch { s.animateScrollBy(delta) }; return true }
                if (mode == ReadingMode.VERTICAL_PAGER) {
                    if (down && i < count - 1) { scope.launch { vPager.animateScrollToPage(i + 1) }; return true }
                    if (!down && i > 0) { scope.launch { vPager.animateScrollToPage(i - 1) }; return true }
                }
                return false
            }
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .washBackground(wc)
            .focusRequester(rootFocus)
            .focusable()
            .onPreviewKeyEvent { ev ->
                if (ev.type != KeyEventType.KeyDown || finished || showPicker) return@onPreviewKeyEvent false
                when (ev.key.nativeKeyCode) {
                    AndroidKeyEvent.KEYCODE_DPAD_LEFT, AndroidKeyEvent.KEYCODE_6, AndroidKeyEvent.KEYCODE_MEDIA_NEXT -> {
                        if (mode == ReadingMode.VERTICAL_SCROLL || mode == ReadingMode.FOCUS_TEXT) false else { if (!isLast) goNext(); true }
                    }
                    AndroidKeyEvent.KEYCODE_DPAD_RIGHT, AndroidKeyEvent.KEYCODE_4, AndroidKeyEvent.KEYCODE_MEDIA_PREVIOUS -> {
                        if (mode == ReadingMode.VERTICAL_SCROLL || mode == ReadingMode.FOCUS_TEXT) false else { goPrev(); true }
                    }
                    AndroidKeyEvent.KEYCODE_DPAD_DOWN, AndroidKeyEvent.KEYCODE_8, AndroidKeyEvent.KEYCODE_PAGE_DOWN -> scrollBy(true)
                    AndroidKeyEvent.KEYCODE_DPAD_UP, AndroidKeyEvent.KEYCODE_2, AndroidKeyEvent.KEYCODE_PAGE_UP -> scrollBy(false)
                    AndroidKeyEvent.KEYCODE_5 -> { goNext(); true }
                    // «حالت هانوفر»: * و # = بخش قبلی / بعدی در همهٔ حالت‌ها
                    AndroidKeyEvent.KEYCODE_STAR -> { goPrev(); true }
                    AndroidKeyEvent.KEYCODE_POUND -> { if (!isLast) goNext(); true }
                    else -> false
                }
            }
            .testTag("wash_lesson_reader")
    ) {
        // ── سربرگ ──
        Row(
            Modifier.fillMaxWidth().padding(start = 6.dp, end = 6.dp, top = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WashIconButton(Icons.Outlined.Close, "بستن درس", onClick = onClose)
            if (!small) {
                WashIllustration(subjectId, wc, Modifier.size(40.dp), idle = false)
                Spacer(Modifier.width(6.dp))
            }
            Text(
                breadcrumb,
                style = MaterialTheme.typography.labelLarge,
                color = c.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
            )
            // تراشهٔ «حالت خواندن» با نام حالت فعلی (در گوشی کوچک فقط آیکون)
            if (small) {
                WashIconButton(Icons.Outlined.AutoStories, "حالت خواندن: ${mode.label}", onClick = { showPicker = true }, modifier = Modifier.testTag("reading_mode_btn"))
            } else {
                WashChip(mode.label.substringBefore(' '), selected = false, icon = Icons.Outlined.AutoStories, onClick = { showPicker = true }, modifier = Modifier.testTag("reading_mode_btn"))
            }
            headerActions()
        }
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = chips
        )
        if (!finished) {
            SegmentedProgress(count, index, Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
            if (!small) Box(Modifier.padding(horizontal = 16.dp, vertical = 2.dp)) { track() }
        }

        // قلم و اندازهٔ «متن درس» (و «متن انگلیسی» برای درس‌های انگلیسی) از تنظیمات «فونت»
        val fontArea = if (subjectId == "english") WashFontArea.ENGLISH else WashFontArea.LESSON
        val fonts = rememberWashFonts()
        val lessonFamily = fonts.fonts[fontArea]?.family()
        val lessonScale = fonts.scales[fontArea] ?: 1f
        val baseTypo = MaterialTheme.typography
        val lessonTypo = remember(baseTypo, lessonFamily, lessonScale) {
            baseTypo.copy(
                bodyLarge = baseTypo.bodyLarge.copy(fontFamily = lessonFamily ?: baseTypo.bodyLarge.fontFamily, fontSize = baseTypo.bodyLarge.fontSize * lessonScale, lineHeight = baseTypo.bodyLarge.lineHeight * lessonScale),
                bodyMedium = baseTypo.bodyMedium.copy(fontFamily = lessonFamily ?: baseTypo.bodyMedium.fontFamily, fontSize = baseTypo.bodyMedium.fontSize * lessonScale, lineHeight = baseTypo.bodyMedium.lineHeight * lessonScale)
            )
        }
        val keepIndication = androidx.compose.foundation.LocalIndication.current
        MaterialTheme(colorScheme = MaterialTheme.colorScheme, typography = lessonTypo, shapes = MaterialTheme.shapes) {
        androidx.compose.runtime.CompositionLocalProvider(androidx.compose.foundation.LocalIndication provides keepIndication) {
        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val vp = with(LocalDensity.current) { maxHeight.toPx() }
                LaunchedEffect(vp) { viewportPx = vp }
                if (finished) {
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) { finishedContent() }
                } else when (mode) {
                    ReadingMode.HORIZONTAL_RTL -> HorizontalPager(
                        state = hPager,
                        contentPadding = PaddingValues(horizontal = if (small) 10.dp else 22.dp),
                        pageSpacing = 10.dp,
                        beyondViewportPageCount = 0,
                        modifier = Modifier.fillMaxSize().testTag("reader_horizontal")
                    ) { page ->
                        ReaderCard(
                            label = sectionLabels.getOrElse(page) { "" },
                            pos = page, count = count,
                            scroll = pageScrolls[page],
                            modifier = Modifier.graphicsLayer {
                                if (motion == WashMotionLevel.FULL) {
                                    val off = ((hPager.currentPage - page) + hPager.currentPageOffsetFraction).absoluteValue.coerceIn(0f, 1f)
                                    val sc = 1f - 0.06f * off
                                    scaleX = sc; scaleY = sc
                                    rotationZ = (hPager.currentPage - page + hPager.currentPageOffsetFraction) * -2.5f
                                }
                            }
                        ) { section(page) }
                    }
                    ReadingMode.VERTICAL_PAGER -> VerticalPager(
                        state = vPager,
                        beyondViewportPageCount = 0,
                        modifier = Modifier.fillMaxSize().testTag("reader_vertical_pager")
                    ) { page ->
                        ReaderCard(
                            label = sectionLabels.getOrElse(page) { "" },
                            pos = page, count = count,
                            scroll = pageScrolls[page],
                            modifier = Modifier.padding(horizontal = if (small) 10.dp else 18.dp, vertical = 6.dp)
                        ) { section(page) }
                    }
                    ReadingMode.VERTICAL_SCROLL -> LazyColumn(
                        state = list,
                        modifier = Modifier.fillMaxSize().testTag("reader_vertical_scroll"),
                        contentPadding = PaddingValues(start = if (small) 10.dp else 18.dp, end = if (small) 10.dp else 18.dp, bottom = 24.dp)
                    ) {
                        items(count, key = { "sec_$it" }) { i ->
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                                    .clip(WashShapes.l)
                                    .background(c.surface)
                                    .border(2.dp, c.outlineVariant, WashShapes.l)
                                    .padding(horizontal = 16.dp, vertical = 14.dp)
                            ) {
                                SectionKickerWash(sectionLabels.getOrElse(i) { "" }, i, count)
                                section(i)
                            }
                        }
                        item(key = "finish") {
                            WashButton(
                                "متوجه شدم، تمام",
                                onClick = onFinish,
                                modifier = Modifier.fillMaxWidth().padding(top = 10.dp).testTag("reader_finish")
                            )
                        }
                    }
                    ReadingMode.FOCUS_TEXT -> {
                        val base = LocalDensity.current
                        val big = remember(base) { Density(base.density, (base.fontScale * 1.22f).coerceAtMost(2f)) }
                        androidx.compose.runtime.CompositionLocalProvider(LocalDensity provides big) {
                            LazyColumn(
                                state = focusList,
                                modifier = Modifier.fillMaxSize().background(c.surface).testTag("reader_focus_text"),
                                contentPadding = PaddingValues(horizontal = if (small) 14.dp else 24.dp, vertical = 16.dp)
                            ) {
                                item(key = "focus") { Column { focusText() } }
                                item(key = "finish") {
                                    WashButton("متوجه شدم، تمام", onClick = onFinish, modifier = Modifier.fillMaxWidth().padding(top = 16.dp))
                                }
                            }
                        }
                    }
                    else -> { // STEP_CARDS (و AUTO که به یکی از حالت‌ها تبدیل شده)
                        AnimatedContent(
                            targetState = index.coerceIn(0, count - 1),
                            transitionSpec = {
                                when (motion) {
                                    WashMotionLevel.OFF -> fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                                    WashMotionLevel.SIMPLE -> fadeIn(tween(120)) togetherWith fadeOut(tween(80))
                                    WashMotionLevel.FULL -> {
                                        val fwd = targetState > initialState
                                        (slideInHorizontally(tween(260)) { if (fwd) -it / 3 else it / 3 } + fadeIn(tween(200)) + scaleIn(tween(260), initialScale = 0.94f)) togetherWith
                                            (slideOutHorizontally(tween(200)) { if (fwd) it / 4 else -it / 4 } + fadeOut(tween(160)))
                                    }
                                }
                            },
                            label = "stepCard",
                            modifier = Modifier.fillMaxSize()
                        ) { i ->
                            ReaderCard(
                                label = sectionLabels.getOrElse(i) { "" },
                                pos = i, count = count,
                                scroll = pageScrolls[i],
                                modifier = Modifier.padding(horizontal = if (small) 8.dp else 18.dp, vertical = 6.dp)
                            ) { section(i) }
                        }
                    }
                }
            }
        }

        }
        }
        // ── پایین: قبلی / شمارنده / متوجه شدم ──
        if (!finished && (mode == ReadingMode.HORIZONTAL_RTL || mode == ReadingMode.VERTICAL_PAGER || mode == ReadingMode.STEP_CARDS)) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(c.surface)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    "${faDigits(index + 1)} از ${faDigits(count)}",
                    style = MaterialTheme.typography.titleSmall.withNumberFont(),
                    color = c.onSurface,
                    modifier = Modifier.fillMaxWidth().semantics { contentDescription = "بخش ${faDigits(index + 1)} از ${faDigits(count)}" },
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    maxLines = 1
                )
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    WashButton(
                        if (isLast) "تمام" else "بعدی",
                        onClick = goNext,
                        compact = small,
                        modifier = Modifier.weight(1f).testTag("reader_next")
                    )
                    WashGhostButton(
                        "قبلی",
                        onClick = goPrev,
                        enabled = index > 0,
                        compact = small,
                        modifier = Modifier.weight(1f).testTag("reader_prev")
                    )
                }
            }
        }
    }

    if (showPicker) {
        ReadingModePicker(current = chosen, onDismiss = { showPicker = false })
    }
}

/** نوار پیشرفت تکه‌تکه: هر بخش یک تکه (خوانده‌شده پر، فعلی پررنگ). */
@Composable
private fun SegmentedProgress(count: Int, index: Int, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth().height(6.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        repeat(count.coerceAtMost(40)) { i ->
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .clip(WashShapes.pill)
                    .background(if (i <= index) c.primary else c.primary.copy(alpha = 0.22f))
            )
        }
    }
}

@Composable
private fun SectionKickerWash(label: String, pos: Int, count: Int) {
    val c = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            color = c.onPrimary,
            maxLines = 1,
            modifier = Modifier.clip(WashShapes.pill).background(c.primary).padding(horizontal = 12.dp, vertical = 3.dp)
        )
        Spacer(Modifier.weight(1f))
        Text("${faDigits(pos + 1)} از ${faDigits(count)}", style = MaterialTheme.typography.labelMedium, color = c.onSurfaceVariant)
    }
}

/** کارت یک بخش: کاغذ روشن، گوشهٔ ۲۴، لبهٔ ۲dp، پیمایش عمودی داخلی. */
@Composable
private fun ReaderCard(
    label: String,
    pos: Int,
    count: Int,
    scroll: ScrollState,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val c = MaterialTheme.colorScheme
    Box(modifier.fillMaxSize().padding(vertical = 6.dp), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier
                .fillMaxSize()
                .widthIn(max = 700.dp)
                .clip(WashShapes.l)
                .background(c.surface)
                .border(2.dp, c.outlineVariant, WashShapes.l)
                .verticalScroll(scroll)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            SectionKickerWash(label, pos, count)
            val wc = LocalWashColors.current
            if (pos == 0 && wc != null && !isSmallScreen()) {
                WashIllustration(wc.key, wc, Modifier.size(96.dp).align(Alignment.CenterHorizontally))
            }
            content()
            Spacer(Modifier.height(12.dp))
        }
    }
}

/** انتخابگر «حالت خواندن» (از داخل درس). انتخاب ذخیره می‌شود و همان تنظیم صفحهٔ تنظیمات است. */
@Composable
fun ReadingModePicker(current: ReadingMode, onDismiss: () -> Unit) {
    val context = LocalContext.current
    Dialog(onDismissRequest = onDismiss) {
        val c = MaterialTheme.colorScheme
        Column(
            Modifier
                .fillMaxWidth()
                .clip(WashShapes.l)
                .background(c.surface)
                .padding(14.dp)
                .verticalScroll(rememberScrollState())
                .testTag("reading_mode_picker")
        ) {
            Text("حالت خواندن", style = MaterialTheme.typography.headlineSmall, color = c.onSurface)
            Spacer(Modifier.height(8.dp))
            ReadingModeOptions(current) { m -> ReadingModeState.update(context, m); onDismiss() }
        }
    }
}

/** گزینه‌های «حالت خواندن» (مشترک بین تنظیمات و خوانندهٔ درس). */
@Composable
fun ReadingModeOptions(current: ReadingMode, onSelect: (ReadingMode) -> Unit) {
    val c = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        ReadingMode.entries.forEach { m ->
            val sel = m == current
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clip(WashShapes.m)
                    .background(if (sel) c.primary else c.surface)
                    .border(2.dp, if (sel) c.primary else c.outline, WashShapes.m)
                    .clickable(role = Role.RadioButton) { onSelect(m) }
                    .semantics { selected = sel }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .testTag("reading_mode_${m.name.lowercase()}"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(m.label, style = MaterialTheme.typography.titleSmall, color = if (sel) c.onPrimary else c.onSurface)
                    Text(m.subtitle, style = MaterialTheme.typography.bodySmall, color = if (sel) c.onPrimary else c.onSurfaceVariant)
                }
            }
        }
    }
}

