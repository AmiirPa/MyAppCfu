package com.example.ui.calm.art.backgrounds

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import com.example.ui.calm.Route
import com.example.ui.calm.art.AppBackdrop
import com.example.ui.theme.BackgroundStyle

/*
 * API عمومی کتابخانهٔ پس‌زمینه:
 *   AppBackground(modifier, kind)        — رسم یک صحنه (پیش‌فرض: LocalAppBackground.current)
 *   AppBackgroundHost(subjectId)         — همان، با پیش‌فرض ویژهٔ درس و گذار نرم؛ پشت Scaffold در CalmApp
 *   LocalAppBackground                   — نوع انتخاب‌شده (در CalmTheme فراهم می‌شود)
 *   AppBackgroundPicker()                — انتخابگر خودبسنده برای تنظیمات
 */

/**
 * [veil]: پردهٔ رنگ تم روی صحنه‌های واقع‌گرا برای خوانایی (پیش‌نمایش‌ها کمتر).
 * [animate]: false یعنی قاب ایستا (پیش‌نمایش‌های انتخابگر).
 */
@Composable
fun AppBackground(
    modifier: Modifier = Modifier.fillMaxSize(),
    kind: BackgroundKind = LocalAppBackground.current,
    veil: Boolean = true,
    animate: Boolean = true
) {
    CompositionLocalProvider(LocalBgFrozen provides !animate) {
        Box(modifier.graphicsLayer()) {
            if (kind.realistic) {
                val dark = isDarkBg()
                SceneFor(kind, dark)
                SceneFinish(dark, veil)
            } else {
                ClassicFor(kind)
            }
        }
    }
}

@Composable
private fun SceneFor(kind: BackgroundKind, dark: Boolean) {
    when (kind) {
        BackgroundKind.AURORA -> AuroraScene(dark)
        BackgroundKind.STARFIELD -> StarfieldScene(dark)
        BackgroundKind.NEBULA -> NebulaScene(dark)
        BackgroundKind.OCEAN -> OceanScene(dark)
        BackgroundKind.RAIN_GLASS -> RainGlassScene(dark)
        BackgroundKind.SAKURA -> PetalsScene(dark, autumn = false)
        BackgroundKind.AUTUMN -> PetalsScene(dark, autumn = true)
        BackgroundKind.SNOW -> SnowScene(dark)
        BackgroundKind.SUNSET -> SunsetScene(dark)
        BackgroundKind.GIRIH -> GirihScene(dark)
        BackgroundKind.DUNES -> DunesScene(dark)
        BackgroundKind.MOUNTAINS -> MountainsScene(dark)
        BackgroundKind.BOKEH -> BokehScene(dark)
        BackgroundKind.PAPER_INK -> PaperInkScene(dark)
        BackgroundKind.LIBRARY -> LibraryScene(dark)
        BackgroundKind.MESH -> MeshScene(dark)
        BackgroundKind.NIGHT_CITY -> NightCityScene(dark)
        else -> Unit
    }
}

/** پس‌زمینه‌های کلاسیک قدیمی (فایل Backgrounds.kt بدون تغییر). */
@Composable
private fun ClassicFor(kind: BackgroundKind) {
    when (kind) {
        BackgroundKind.DAWN -> AppBackdrop(BackgroundStyle.DAWN)
        BackgroundKind.WAVES -> AppBackdrop(BackgroundStyle.WAVES)
        BackgroundKind.PARTICLES -> AppBackdrop(BackgroundStyle.PARTICLES)
        else -> Unit
    }
}

/** دانه، تاریکی لبه و پردهٔ خوانایی؛ ایستا. */
@Composable
private fun SceneFinish(dark: Boolean, strongVeil: Boolean) {
    val bg = MaterialTheme.colorScheme.background
    StaticLayer {
        grain(if (dark) 0.22f else 0.28f)
        vignette(if (dark) 0.35f else 0.12f)
        veil(bg, if (!strongVeil) 0.08f else if (dark) 0.30f else 0.42f)
    }
}

/** پس‌زمینهٔ کل برنامه، پشت Scaffold؛ با پیش‌فرض ویژهٔ درس (اختیاری) و گذار نرم بین صحنه‌ها. */
@Composable
fun AppBackgroundHost(subjectId: String? = null, modifier: Modifier = Modifier.fillMaxSize()) {
    val prefs = rememberBackgroundPrefs()
    val kind = SubjectBackgrounds.effective(LocalAppBackground.current, prefs.perSubject, subjectId)
    val smooth = bgMotionAllowed()
    Crossfade(targetState = kind, animationSpec = tween(if (smooth) 450 else 0), label = "appBackground") { k ->
        AppBackground(modifier, k)
    }
}

/** شناسهٔ درسِ صفحهٔ بالای پشته (برای پیش‌فرض ویژهٔ درس)؛ برای صفحه‌های عمومی null. */
fun backgroundSubjectOf(route: Route?): String? = when (route) {
    is Route.Subject -> route.subjectId
    is Route.Chapter -> route.subjectId
    is Route.Book -> route.subjectId
    is Route.SubjectTools -> route.subjectId
    is Route.Memorize -> route.subjectId
    is Route.MemoBook -> route.subjectId
    is Route.Flashcards -> route.subjectId
    is Route.Quiz -> route.subjectId
    else -> null
}
