package ir.konkur.planner.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.konkur.planner.R
import ir.konkur.planner.data.BlockStatus

/** v9 row 57: the phone's «حذف انیمیشن‌ها» / animator scale 0 → no motion anywhere */
@Composable
fun reduceMotion(): Boolean {
    // integration: the app's own «کاهش حرکت» (which also follows the phone) inside the host
    ir.konkur.planner.bridge.LocalPlannerUi.current?.let { kit -> return kit.reduceMotion() }
    val ctx = LocalContext.current
    return remember { runCatching { android.provider.Settings.Global.getFloat(ctx.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f }.getOrDefault(false) }
}

/** v9 row 56: «کامل» (disc + check), «ناقص» (half-filled ring), «نخواندم» (empty ring + cross) — shape, not only colour */
fun statusRes(status: String): Int? = when (status) {
    BlockStatus.DONE -> R.drawable.st_done; BlockStatus.PARTIAL -> R.drawable.st_partial; BlockStatus.MISSED -> R.drawable.st_missed; else -> null
}

/** the status icon, popping in with a small spring the first time it appears (static with reduce-motion) */
@Composable
fun StatusGlyph(status: String, size: Dp = 20.dp, modifier: Modifier = Modifier, contentDescription: String? = null) {
    val res = statusRes(status) ?: return
    val still = reduceMotion()
    val s = remember(status) { Animatable(if (still) 1f else 0.4f) }
    LaunchedEffect(status) { if (!still) s.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)) }
    Image(painterResource(res), contentDescription, modifier.size(size).scale(s.value))
}
