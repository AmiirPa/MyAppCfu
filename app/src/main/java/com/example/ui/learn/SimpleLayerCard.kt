package com.example.ui.learn

import com.example.ui.calm.focusUnit
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.SimpleLayer1406
import com.example.data.curriculum.SimpleLessonLayer
import com.example.data.curriculum.ZeroLesson
import com.example.ui.calm.ExpandableSection
import com.example.ui.calm.ds.Radius
import com.example.ui.calm.reading.ProvideFigureFont

/*
 * «خیلی ساده»: لایهٔ افزودهٔ بالای درس‌های «پایه از صفر» (پیش‌فرض باز). همهٔ متن‌ها ≥ ۱۴sp و بی‌حرکت.
 * متن کامل خود درس دست‌نخورده زیر عنوان «متن کامل درس» می‌ماند.
 */

// ۱۶sp؛ همیشه راست‌به‌چپ تا سطری که با فرمول یا کلمهٔ انگلیسی شروع می‌شود هم از راست چیده شود (فرمول خودش جزیرهٔ LTR است)
private val bodyBig @Composable get() = MaterialTheme.typography.bodyLarge.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Rtl)
private val headBig @Composable get() = MaterialTheme.typography.titleMedium

/** کارت «خیلی ساده» بالای درس + عنوان «متن کامل درس» برای متن اصلی زیر آن. */
@Composable
fun SimpleLayerCard(lesson: ZeroLesson, modifier: Modifier = Modifier) {
    val layer = remember(lesson.id) { SimpleLayer1406.forLesson(lesson.id) } ?: return
    val c = MaterialTheme.colorScheme
    // «تمرکز»: کارت «خیلی ساده» یک تکه (بیرون از خوانندهٔ درس بی‌اثر)
    Column(modifier.fillMaxWidth().focusUnit()) {
        ExpandableSection(
            title = "خیلی ساده",
            subtitle = "اول این را بخوان: جمله‌های کوتاه با مثال زندگی",
            initiallyExpanded = true,
            horizontalPadding = 0.dp,
            modifier = Modifier.testTag("simple_layer_card")
        ) {
            // «کلمه‌های تازه» (افزوده) پیش از مقدمه؛ متن خود لایه دست نمی‌خورد
            // crash-fix: matching hundreds of glossary words against the card ran on the UI thread while the lesson opened
            // (ANR / "crash" on slow phones). It now runs on one background thread; the result is handed back on the main
            // thread (Handler.post), so no coroutine of the composition is ever resumed on a worker thread. The section
            // appears when ready (at once the second time, from the cache), and a failure there can never take the lesson
            // down (the layer itself still shows).
            val glossaryState = remember(lesson.id) {
                androidx.compose.runtime.mutableStateOf(
                    com.example.data.curriculum.SimpleGlossary1406.cachedForLesson(lesson.id) ?: emptyList()
                )
            }
            androidx.compose.runtime.DisposableEffect(lesson.id) {
                val alive = java.util.concurrent.atomic.AtomicBoolean(true)
                if (com.example.data.curriculum.SimpleGlossary1406.cachedForLesson(lesson.id) == null) {
                    GlossaryLoader.load(lesson) { result -> if (alive.get()) glossaryState.value = result }
                }
                onDispose { alive.set(false) }
            }
            val glossary = glossaryState.value
            ProvideFigureFont {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SimpleGlossarySection(glossary)
                    SimpleLayerBody(layer)
                }
            }
        }
        Spacer(Modifier.padding(top = 10.dp))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().testTag("simple_layer_full_text_label")) {
            androidx.compose.foundation.layout.Box(Modifier.width(4.dp).height(40.dp).background(c.primary))
            Spacer(Modifier.width(8.dp))
            Column {
                FigText("متن کامل درس", style = headBig, color = c.onSurface)
                FigText("همان متن کامل قبلی، دست‌نخورده، از اینجا به پایین.", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun SimpleLayerBody(layer: SimpleLessonLayer) {
    val c = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        layer.intro.forEach { FigText(it, style = bodyBig, color = c.onSurface) }
        layer.ideas.forEachIndexed { i, idea ->
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.m)).background(c.surfaceContainerLow)
                    .border(2.dp, c.outlineVariant, RoundedCornerShape(Radius.m)).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    FigText((i + 1).fa(), style = headBig, color = c.onPrimary,
                        modifier = Modifier.clip(CircleShape).background(c.primary).padding(horizontal = 9.dp))
                    Spacer(Modifier.width(8.dp))
                    FigText(idea.text, style = bodyBig.copy(fontWeight = FontWeight.SemiBold), color = c.onSurface)
                }
                ExampleLine(idea.example)
            }
        }
        if (layer.worked.isNotEmpty()) {
            FigText(layer.workedTitle, style = headBig, color = c.onSurface, modifier = Modifier.padding(top = 4.dp))
            layer.worked.forEachIndexed { i, line ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.s)).background(c.primaryContainer).padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FigText("قدم ${(i + 1).fa()}", style = headBig.copy(fontWeight = FontWeight.Bold), color = c.onPrimary,
                        modifier = Modifier.widthIn(min = 52.dp).clip(RoundedCornerShape(Radius.s)).background(c.primary).padding(horizontal = 6.dp, vertical = 2.dp),
                        textAlign = TextAlign.Center)
                    Spacer(Modifier.width(8.dp))
                    FigText(line, style = bodyBig, color = c.onPrimaryContainer)
                }
            }
        }
        if (layer.remember.isNotEmpty()) {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.m)).background(c.tertiaryContainer).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FigText("یادت باشه", style = headBig, color = c.onTertiaryContainer)
                layer.remember.forEach {
                    // نقطهٔ فهرست جدا از متن: سطری که فقط فرمول است (مثل «x = …») کل متنش جزیرهٔ LTR می‌شود و نقطه نباید داخلش برود
                    Row(verticalAlignment = Alignment.Top) {
                        FigText("•", style = bodyBig, color = c.onTertiaryContainer)
                        Spacer(Modifier.width(6.dp))
                        FigText(it, style = bodyBig, color = c.onTertiaryContainer, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
        if (layer.mistake.isNotBlank()) {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.m)).background(c.errorContainer).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FigText("اشتباه رایج", style = headBig, color = c.onErrorContainer)
                FigText(layer.mistake, style = bodyBig, color = c.onErrorContainer)
            }
        }
    }
}

@Composable
private fun ExampleLine(example: String) {
    val c = MaterialTheme.colorScheme
    if (example.isBlank()) return
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.s)).background(c.secondaryContainer).padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.Top
    ) {
        FigText("مثال:", style = bodyBig.copy(fontWeight = FontWeight.Bold), color = c.onSecondaryContainer)
        Spacer(Modifier.width(6.dp))
        FigText(example, style = bodyBig, color = c.onSecondaryContainer)
    }
}

/** «خیلی ساده» بالای یک گام (اگر لایهٔ درس ایده‌ای برای این گام داشته باشد). */
@Composable
fun SimpleStepNote(lesson: ZeroLesson, stepIndex: Int, modifier: Modifier = Modifier) {
    val ideas = remember(lesson.id, stepIndex) { SimpleLayer1406.forLesson(lesson.id)?.ideasForStep(stepIndex).orEmpty() }
    if (ideas.isEmpty()) return
    val c = MaterialTheme.colorScheme
    if (com.example.ui.calm.LocalLookSkin.current != null) {
        // visual-redesign: «خیلی ساده» = بلوک با هویت خودش (همان متن و مثال‌ها)
        ProvideFigureFont {
            com.example.ui.calm.SkinBlockCard(
                com.example.ui.calm.SkinBlock.SIMPLE,
                "خیلی ساده",
                modifier = modifier.focusUnit().padding(bottom = 14.dp),
                tag = "simple_step_note"
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ideas.forEach { idea ->
                        FigText(idea.text, style = bodyBig, color = c.onSurface)
                        ExampleLine(idea.example)
                    }
                }
            }
        }
        return
    }
    ProvideFigureFont {
        Column(
            modifier.fillMaxWidth().focusUnit().padding(bottom = 14.dp).clip(RoundedCornerShape(Radius.m)).background(c.surfaceContainerLow)
                .border(2.dp, c.primary.copy(alpha = 0.55f), RoundedCornerShape(Radius.m)).padding(12.dp).testTag("simple_step_note"),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FigText("خیلی ساده", style = headBig, color = c.primary)
            ideas.forEach { idea ->
                FigText(idea.text, style = bodyBig, color = c.onSurface)
                ExampleLine(idea.example)
            }
        }
    }
}

/** شکل جعبه‌ای برچسب‌دار «خیلی ساده» (متن ≥ ۱۴sp، بی‌حرکت). */
@Composable
internal fun SimpleBoxesView(b: DBoxes) {
    val c = MaterialTheme.colorScheme
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        FigText(b.title, style = headBig, color = c.onPrimary, textAlign = TextAlign.Center,
            modifier = Modifier.clip(RoundedCornerShape(Radius.s)).background(c.primary).padding(horizontal = 12.dp, vertical = 6.dp))
        b.boxes.forEachIndexed { i, (label, text) ->
            if (b.flow && i > 0) FigText("↓", style = headBig, color = c.primary)
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.s)).background(c.primaryContainer)
                    .border(2.dp, c.primary.copy(alpha = 0.6f), RoundedCornerShape(Radius.s)).padding(10.dp)
            ) {
                FigText(label, style = headBig, color = c.onPrimaryContainer)
                if (text.isNotBlank()) FigText(text, style = bodyBig, color = c.onPrimaryContainer)
            }
        }
    }
}

/**
 * Builds a lesson's «کلمه‌های تازه» off the UI thread (one low-priority worker) and delivers the result on the main
 * thread. A failure gives an empty list (logged), never an exception in the lesson screen.
 */
internal object GlossaryLoader {
    private val main = android.os.Handler(android.os.Looper.getMainLooper())
    private val worker = java.util.concurrent.Executors.newSingleThreadExecutor { r ->
        Thread({
            android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND)
            r.run()
        }, "simple-glossary").apply { isDaemon = true }
    }

    fun load(lesson: ZeroLesson, onMain: (List<com.example.data.curriculum.SimpleGlossaryEntry>) -> Unit) {
        worker.execute {
            val result = try {
                com.example.data.curriculum.SimpleGlossary1406.forLesson(lesson)
            } catch (t: Throwable) {
                android.util.Log.w("SimpleGlossary", "glossary for ${lesson.id} failed", t)
                emptyList()
            }
            main.post { onMain(result) }
        }
    }
}
