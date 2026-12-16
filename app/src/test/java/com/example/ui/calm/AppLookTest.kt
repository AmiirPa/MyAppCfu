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
        // looks-10: هفت ظاهر قبلی سر جایشان و به همان ترتیب، ده ظاهر مطالعه‌محور بعد از آن‌ها
        assertEquals(
            listOf("CALM", "COMPACT", "LARGE", "TEXT_ONLY", "PAGE", "TILES", "BOLD",
                "PRINT", "SEPIA", "NIGHT_DIM", "LARGE_READ", "NARROW", "FOCUS", "REVIEW", "QUIZ", "PLAIN", "HIGH_CONTRAST"),
            AppLook.entries.map { it.name }
        )
        // visual-redesign: ظاهرهای قبلی پوسته ندارند (همان کشیدن قبلی)، سه ظاهر تازه و ده ظاهر looks-10 دارند
        assertEquals(List(4) { false } + List(13) { true }, AppLook.entries.map { it.skin != null })
        // ده ظاهر تازه واقعاً متفاوت‌اند: هیچ دو ظاهری رنگ یکسان ندارند و ترکیب (سرتیتر، قاب، نوار، کمک خواندن) تکراری نیست
        val skins = AppLook.entries.mapNotNull { it.skin }
        assertEquals(skins.size, skins.map { it.palette }.distinct().size)
        assertEquals(
            skins.size,
            skins.map { listOf(it.header, it.frame, it.bar, it.focus, it.mutedBody, it.flat, it.columnChars, it.emphasize, it.bodySize) }.distinct().size
        )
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

    /** looks-10: «کنتراست بالا AAA»: همهٔ جفت‌های متن/رویه دست‌کم ۷ به ۱، روشن و تیره. */
    @Test
    fun highContrastMeetsAAA() {
        val skin = AppLook.HIGH_CONTRAST.skin!!
        for (dark in listOf(false, true)) {
            val s = skin.scheme(dark)
            val name = "HIGH_CONTRAST/${if (dark) "dark" else "light"}"
            for (surface in listOf(s.background, s.surface, s.surfaceContainerLowest, s.surfaceContainerLow, s.surfaceContainer, s.surfaceContainerHigh, s.surfaceContainerHighest)) {
                for (fg in listOf(s.onSurface, s.onSurfaceVariant, s.primary, s.secondary, s.tertiary, s.error)) {
                    assertTrue("$name ${contrast(fg, surface)}", contrast(fg, surface) >= 7.0)
                }
            }
            for ((fg, bg) in listOf(s.onPrimary to s.primary, s.onSecondary to s.secondary, s.onTertiary to s.tertiary,
                    s.onPrimaryContainer to s.primaryContainer, s.onSecondaryContainer to s.secondaryContainer,
                    s.onTertiaryContainer to s.tertiaryContainer, s.onError to s.error)) {
                assertTrue("$name on-colour ${contrast(fg, bg)}", contrast(fg, bg) >= 7.0)
            }
        }
    }

    /** looks-10: هر ظاهر کار مطالعه‌ای خودش را دارد و متن درس هیچ‌جا زیر ۱۴sp نیست. */
    @Test
    fun studyLooksHaveTheirOwnJob() {
        fun s(l: AppLook) = l.skin!!
        assertTrue(s(AppLook.FOCUS).focus)
        assertTrue(s(AppLook.NIGHT_DIM).alwaysDark)
        // «شب کم‌نور»: زمینه خاکستری تیره نه سیاه خالص، متن سفید ملایم نه سفید خالص (روشن و تیره هر دو تیره‌اند)
        for (dark in listOf(false, true)) {
            val sc = s(AppLook.NIGHT_DIM).scheme(dark)
            assertTrue(sc.background.luminance() in 0.005f..0.05f)
            assertTrue(sc.onSurface != Color.White && sc.onSurface.luminance() in 0.6f..0.9f)
        }
        assertTrue(s(AppLook.LARGE_READ).bodySize in 21f..22f)
        assertTrue(s(AppLook.LARGE_READ).bodyLine / s(AppLook.LARGE_READ).bodySize >= 1.85f)
        assertTrue(s(AppLook.NARROW).columnChars in 55..65)
        assertTrue(s(AppLook.REVIEW).mutedBody && s(AppLook.REVIEW).keyTerms && SkinBlock.BOOK_EXAMPLE in s(AppLook.REVIEW).emphasize)
        assertTrue(SkinBlock.PRACTICE in s(AppLook.QUIZ).emphasize)
        assertTrue(s(AppLook.QUIZ).bodySize < s(AppLook.PAGE).bodySize)
        assertTrue(!s(AppLook.PLAIN).icons && s(AppLook.PLAIN).flat && s(AppLook.PLAIN).cardBorder.value == 0f)
        assertTrue(s(AppLook.PRINT).keyTerms)
        // «کتاب چاپی»: بی رنگ؛ فقط رنگ سوم (کلمه‌های کلیدی) رنگی است
        val pr = s(AppLook.PRINT).scheme(false)
        fun sat(c: Color): Float { val hsv = FloatArray(3); android.graphics.Color.RGBToHSV((c.red * 255).toInt(), (c.green * 255).toInt(), (c.blue * 255).toInt(), hsv); return hsv[1] }
        for (c in listOf(pr.background, pr.onSurface, pr.onSurfaceVariant, pr.primary, pr.secondary, pr.outline)) assertTrue(sat(c) < 0.05f)
        assertTrue(sat(pr.tertiary) > 0.5f)
        for (l in AppLook.entries) l.skin?.let { assertTrue("$l body ${it.bodySize}", it.bodySize >= 14f && it.titleSize >= 14f) }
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
