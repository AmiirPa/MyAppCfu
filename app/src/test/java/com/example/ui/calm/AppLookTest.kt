package com.example.ui.calm

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import com.example.ui.calm.ds.CalmPalette
import com.example.ui.calm.ds.toMinimalModern
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** «ظاهر و چیدمان»: پیش‌فرض، ذخیره پس از «باز شدن دوباره»، چگالی هر مدل (متن هرگز کوچک‌تر نمی‌شود)، کنتراست AA رنگ‌ها. */
@RunWith(RobolectricTestRunner::class)
class AppLookTest {

    private val ctx: Context get() = ApplicationProvider.getApplicationContext()

    @After
    fun reset() {
        AppLookState.updateLook(ctx, AppLook.CALM)
        AppLookState.updateNavMode(ctx, AppNavMode.TABS)
    }

    @Test
    fun defaultsAreTheCurrentLook() {
        ctx.getSharedPreferences(AppLookState.PREFS, 0).edit().clear().commit()
        AppLookState.resetForTest()
        AppLookState.init(ctx)
        assertEquals(AppLook.CALM, AppLookState.look)
        assertEquals(AppNavMode.TABS, AppLookState.navMode)
        assertEquals(CalmPalette.SAGE, CalmPalette.fromName(null))
        // پنج رنگ قبلی سر جایشان و به همان ترتیب
        assertEquals(listOf("SAGE", "OCEAN", "LAVENDER", "SAND", "ROSE"), CalmPalette.entries.take(5).map { it.name })
        assertEquals(listOf("CALM", "COMPACT", "LARGE", "TEXT_ONLY", "PAGE", "TILES", "BOLD"), AppLook.entries.map { it.name })
        // visual-redesign: ظاهرهای قبلی پوسته ندارند (همان کشیدن قبلی)، سه ظاهر تازه دارند
        assertEquals(listOf(false, false, false, false, true, true, true), AppLook.entries.map { it.skin != null })
    }

    @Test
    fun choiceSurvivesRestart() {
        AppLookState.updateLook(ctx, AppLook.LARGE)
        AppLookState.updateNavMode(ctx, AppNavMode.HOME_LIST)
        // مثل بسته شدن برنامه: وضعیت حافظه پاک و دوباره از پرونده خوانده می‌شود
        AppLookState.resetForTest()
        assertEquals(AppLook.CALM, AppLookState.look)
        AppLookState.init(ctx)
        assertEquals(AppLook.LARGE, AppLookState.look)
        assertEquals(AppNavMode.HOME_LIST, AppLookState.navMode)
        AppLookState.updateLook(ctx, AppLook.TEXT_ONLY)
        AppLookState.resetForTest(); AppLookState.init(ctx)
        assertEquals(AppLook.TEXT_ONLY, AppLookState.look)
        // نام ناشناخته (نسخهٔ آینده/خراب) ← پیش‌فرض
        assertEquals(AppLook.CALM, AppLook.fromName("NOPE"))
        assertEquals(AppNavMode.TABS, AppNavMode.fromName(null))
    }

    /** اندازهٔ واقعی متن = density × fontScale؛ هیچ مدلی آن را از «آرام» کمتر نمی‌کند (۱۴sp همیشه دست‌کم ۱۴sp). */
    @Test
    fun textNeverShrinks_andLayoutWidthNeverBelow320() {
        val bases = listOf(Density(1f, 1f), Density(2.625f, 1f), Density(0.75f, 1.12f), Density(3f, 0.85f))
        val widths = listOf(320f, 360f, 411f, 600f)
        for (b in bases) for (w in widths) for (look in AppLook.entries) {
            val d = lookDensity(b, look, w)
            val calmText = b.density * b.fontScale
            val text = d.density * d.fontScale
            assertTrue("$look text $text < $calmText (w=$w)", text >= calmText * 0.999f)
            // پهنای منطقی: «کارت بزرگ» هرگز زیر ۳۲۰dp نمی‌رود؛ «فشرده» پهن‌تر می‌شود
            val logicalWidth = w * b.density / d.density
            assertTrue("$look width $logicalWidth (w=$w)", logicalWidth >= minOf(w, MIN_LAYOUT_WIDTH_DP) - 0.01f)
        }
        // «آرام» و «فقط متن» = همان چگالی قبلی
        val b = Density(2f, 1.1f)
        assertEquals(b, lookDensity(b, AppLook.CALM, 411f))
        assertEquals(b, lookDensity(b, AppLook.TEXT_ONLY, 411f))
        // «فشرده»: فاصله‌ها ٪۱۲ کمتر، متن همان
        val c = lookDensity(b, AppLook.COMPACT, 411f)
        assertEquals(2f * 0.88f, c.density, 1e-4f)
        assertEquals(2f * 1.1f, c.density * c.fontScale, 1e-4f)
        // «کارت بزرگ»: روی ۴۱۱dp کاشی‌ها ٪۱۵ بزرگ‌تر؛ روی ۳۲۰dp فقط متن درشت‌تر (چیدمان همان ۳۲۰dp)
        val l411 = lookDensity(b, AppLook.LARGE, 411f)
        assertEquals(2f * 1.15f, l411.density, 1e-4f)
        assertEquals(2f * 1.1f * 1.12f, l411.density * l411.fontScale, 1e-4f)
        val l320 = lookDensity(b, AppLook.LARGE, 320f)
        assertEquals(2f, l320.density, 1e-4f)
        assertEquals(1.1f * 1.12f, l320.fontScale, 1e-4f)
    }

    private fun contrast(a: Color, b: Color): Double {
        val la = a.luminance().toDouble(); val lb = b.luminance().toDouble()
        return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
    }

    /** WCAG AA (۴٫۵) برای متن معمولی روی زمینه و رو‌یه‌ها، روشن و تیره، با همان پردازشی که CalmTheme می‌کند. */
    @Test
    fun newColoursMeetAA() {
        val new = listOf(CalmPalette.CREAM, CalmPalette.WHITE, CalmPalette.MINT, CalmPalette.SKY)
        for (p in new) for (dark in listOf(false, true)) {
            val raw = p.scheme(dark)
            val s = if (p.keepsBackground) raw else raw.toMinimalModern(dark, false)
            val name = "${p.name}/${if (dark) "dark" else "light"}"
            for ((surfaceName, surface) in listOf(
                "background" to s.background,
                "surfaceLowest" to s.surfaceContainerLowest,
                "surfaceLow" to s.surfaceContainerLow,
                "surfaceHigh" to s.surfaceContainerHigh,
                "surfaceHighest" to s.surfaceContainerHighest
            )) {
                assertTrue("$name onSurface/$surfaceName", contrast(s.onSurface, surface) >= 4.5)
                assertTrue("$name onSurfaceVariant/$surfaceName", contrast(s.onSurfaceVariant, surface) >= 4.5)
                assertTrue("$name primary/$surfaceName", contrast(s.primary, surface) >= 4.5)
            }
            assertTrue("$name onPrimary/primary", contrast(s.onPrimary, s.primary) >= 4.5)
            assertTrue("$name onPrimaryContainer/primaryContainer", contrast(s.onPrimaryContainer, s.primaryContainer) >= 4.5)
            assertTrue("$name onSecondaryContainer/secondaryContainer", contrast(s.onSecondaryContainer, s.secondaryContainer) >= 4.5)
        }
        // پیش‌فرض و رنگ‌های قبلی: متن اصلی و فرعی روی زمینه هم AA
        for (p in CalmPalette.entries) for (dark in listOf(false, true)) {
            val raw = p.scheme(dark)
            val s = if (p.keepsBackground) raw else raw.toMinimalModern(dark, false)
            assertTrue("${p.name} onSurface/bg", contrast(s.onSurface, s.background) >= 4.5)
            assertTrue("${p.name} onSurfaceVariant/bg", contrast(s.onSurfaceVariant, s.background) >= 4.5)
        }
    }

    /** visual-redesign: رنگ‌های سه ظاهر تازه، روشن و تیره: متن، متن فرعی و رنگ اصلی روی همهٔ رویه‌ها AA. */
    @Test
    fun skinColoursMeetAA() {
        for (look in AppLook.entries) {
            val skin = look.skin ?: continue
            for (dark in listOf(false, true)) {
                val s = skin.scheme(dark)
                val name = "${look.name}/${if (dark) "dark" else "light"}"
                for ((surfaceName, surface) in listOf(
                    "background" to s.background,
                    "surface" to s.surface,
                    "surfaceLowest" to s.surfaceContainerLowest,
                    "surfaceLow" to s.surfaceContainerLow,
                    "surfaceContainer" to s.surfaceContainer,
                    "surfaceHigh" to s.surfaceContainerHigh
                )) {
                    assertTrue("$name onSurface/$surfaceName", contrast(s.onSurface, surface) >= 4.5)
                    assertTrue("$name onSurfaceVariant/$surfaceName", contrast(s.onSurfaceVariant, surface) >= 4.5)
                    assertTrue("$name primary/$surfaceName", contrast(s.primary, surface) >= 4.5)
                    assertTrue("$name secondary/$surfaceName", contrast(s.secondary, surface) >= 4.5)
                    assertTrue("$name tertiary/$surfaceName", contrast(s.tertiary, surface) >= 4.5)
                }
                assertTrue("$name onPrimary/primary", contrast(s.onPrimary, s.primary) >= 4.5)
                assertTrue("$name onSecondary/secondary", contrast(s.onSecondary, s.secondary) >= 4.5)
                assertTrue("$name onTertiary/tertiary", contrast(s.onTertiary, s.tertiary) >= 4.5)
                assertTrue("$name onPrimaryContainer/primaryContainer", contrast(s.onPrimaryContainer, s.primaryContainer) >= 4.5)
                assertTrue("$name onSecondaryContainer/secondaryContainer", contrast(s.onSecondaryContainer, s.secondaryContainer) >= 4.5)
            }
        }
    }

    /** visual-redesign: «پاسخ…» در تمرینی از خط خودش جدا می‌شود و هیچ کلمه‌ای گم نمی‌شود. */
    @Test
    fun practiceAnswerSplitKeepsEveryWord() {
        val raw = "هجاهای «آسمان» را بشمار.\nپاسخ نمونه: آ / سِ / مان"
        val (q, a) = splitPracticeAnswer(raw)
        assertEquals("هجاهای «آسمان» را بشمار.", q)
        assertEquals("پاسخ نمونه: آ / سِ / مان", a)
        assertEquals(raw.replace("\n", ""), (q + a))
        // بی خط «پاسخ»: همه پیدا
        assertEquals("فقط صورت" to "", splitPracticeAnswer("فقط صورت"))
    }

    /**
     * قاعدهٔ شکل آدم‌ها (مرد آبی، زن صورتی با روسری) به رنگ برنامه وابسته نیست: رنگ‌های PersonFigures ثابت‌اند و
     * هیچ رنگ یا مدل ظاهری آن‌ها را عوض نمی‌کند. اینجا بدنهٔ مرد آبی و بدنه/روسری زن صورتی می‌ماند.
     */
    @Test
    fun genderFiguresKeepBlueAndPinkInEveryLook() {
        fun hue(c: Color): Float {
            val hsv = FloatArray(3)
            android.graphics.Color.RGBToHSV((c.red * 255).toInt(), (c.green * 255).toInt(), (c.blue * 255).toInt(), hsv)
            return hsv[0]
        }
        for (look in AppLook.entries) for (p in CalmPalette.entries) {
            val manBody = com.example.ui.learn.PersonFigures.man.first().color
            val womanBody = com.example.ui.learn.PersonFigures.woman.first().color
            assertTrue("$look/$p man blue", hue(manBody) in 190f..240f)
            assertTrue("$look/$p woman pink", hue(womanBody) >= 320f || hue(womanBody) <= 10f)
        }
    }
}
