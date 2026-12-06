package com.example.ui.components.gestures

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.ViewConfiguration
import kotlin.math.abs

/*
 * حرکت‌های بوم‌ها (نمودار درختی، تصویر کتاب، درخت حافظه) بدون قفل کردن پیمایش صفحه:
 *  • دو انگشت: بزرگ‌نمایی + جابه‌جایی (مصرف می‌شود)
 *  • یک انگشت افقی‌غالب: جابه‌جایی افقی بوم (مصرف می‌شود)
 *  • یک انگشت عمودی‌غالب: مصرف نمی‌شود ← صفحه/فهرست بیرونی پیمایش می‌کند
 * [onPan] پیکسل‌های جابه‌جایی را می‌گیرد؛ [allowVerticalPan] برای بوم‌هایی که بعد از افقی‌شدن
 * می‌خواهند آزادانه دو‌بعدی حرکت کنند.
 */
fun Modifier.canvasPanZoom(
    key: Any?,
    onZoom: (Float) -> Unit,
    onPan: (Offset) -> Unit,
    allowVerticalPan: Boolean = true
): Modifier = this.pointerInput(key) {
    val slop = viewConfiguration.touchSlop
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false)
        var decided = false
        var mine = false
        var total = Offset.Zero
        do {
            val event = awaitPointerEvent()
            val pressed = event.changes.count { it.pressed }
            if (pressed >= 2) {
                val z = event.calculateZoom()
                val p = event.calculatePan()
                if (z != 1f) onZoom(z)
                if (p != Offset.Zero) onPan(p)
                event.changes.forEach { it.consume() }
                decided = true; mine = true
            } else if (pressed == 1) {
                val ch = event.changes.first { it.pressed }
                val d = ch.positionChange()
                if (!decided) {
                    total += d
                    if (abs(total.x) > slop || abs(total.y) > slop) {
                        decided = true
                        mine = abs(total.x) > abs(total.y) * 1.2f
                    }
                }
                if (decided && mine && !ch.isConsumed) {
                    onPan(if (allowVerticalPan) d else Offset(d.x, 0f))
                    ch.consume()
                }
            }
        } while (event.changes.any { it.pressed })
    }
}

/** فقط دو انگشت (بزرگ‌نمایی)؛ هر حرکت تک‌انگشتی آزاد می‌ماند برای پیمایش‌های افقی/عمودی. */
fun Modifier.twoFingerZoom(key: Any?, onZoom: (Float) -> Unit): Modifier = this.pointerInput(key) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false)
        do {
            val event = awaitPointerEvent()
            if (event.changes.count { it.pressed } >= 2) {
                val z = event.calculateZoom()
                if (z != 1f) onZoom(z)
                event.changes.forEach { it.consume() }
            }
        } while (event.changes.any { it.pressed })
    }
}

@Suppress("unused")
private fun ViewConfiguration.slop(): Float = touchSlop
