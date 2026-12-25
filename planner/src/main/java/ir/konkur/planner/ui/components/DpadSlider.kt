package ir.konkur.planner.ui.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

/**
 * M8 (audit 2026-12-26): keypad phones (Hanofer 5300) reach a focused planner slider with the D-pad, but nothing moved
 * it. This modifier moves the value one step per DPAD left / right press: one tick for a stepped slider, 5 % of the
 * range otherwise. In RTL the slider fills from the right, so «right» lowers the value there, as the thumb moves.
 * Up / down / centre are left alone, so focus still travels between rows.
 */
object DpadSlider {
    /** the next value after one press; [towardsEnd] = towards [range].endInclusive */
    fun step(value: Float, range: ClosedFloatingPointRange<Float>, steps: Int, towardsEnd: Boolean): Float {
        val span = range.endInclusive - range.start
        if (span <= 0f) return range.start
        val inc = if (steps > 0) span / (steps + 1) else span / 20f
        return (value + if (towardsEnd) inc else -inc).coerceIn(range.start, range.endInclusive)
    }

    /** DPAD_RIGHT in LTR / DPAD_LEFT in RTL move towards the end of the range */
    fun towardsEnd(isRightKey: Boolean, rtl: Boolean): Boolean = isRightKey != rtl
}

fun Modifier.dpadSlider(
    value: Float,
    range: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    enabled: Boolean = true,
    onFinished: (() -> Unit)? = null,
    onChange: (Float) -> Unit
): Modifier = composed {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val v by rememberUpdatedState(value)
    val change by rememberUpdatedState(onChange)
    val finished by rememberUpdatedState(onFinished)
    onPreviewKeyEvent { e ->
        if (!enabled) return@onPreviewKeyEvent false
        val right = when (e.key) { Key.DirectionRight -> true; Key.DirectionLeft -> false; else -> return@onPreviewKeyEvent false }
        when (e.type) {
            KeyEventType.KeyDown -> {
                val next = DpadSlider.step(v, range, steps, DpadSlider.towardsEnd(right, rtl))
                if (next != v) change(next)
                true
            }
            KeyEventType.KeyUp -> { finished?.invoke(); true }
            else -> false
        }
    }
}
