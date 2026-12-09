package ir.konkur.planner.v13

import ir.konkur.planner.island.Island
import ir.konkur.planner.island.Island.Ev
import ir.konkur.planner.island.Island.Phase
import ir.konkur.planner.island.Island.State
import ir.konkur.planner.notify.LiveSpec
import ir.konkur.planner.notify.SessionText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.awt.BasicStroke
import java.awt.Color
import java.awt.Font
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.font.TextAttribute
import java.awt.font.TextLayout
import java.awt.geom.Arc2D
import java.awt.geom.Ellipse2D
import java.awt.geom.Path2D
import java.awt.geom.RoundRectangle2D
import java.awt.image.BufferedImage
import java.io.File
import java.text.AttributedString
import javax.imageio.ImageIO

/**
 * v13 Live Update builder + «جزیره‌ی پویا» (state machine, time format, visual phases, geometry, settings persistence) and
 * the review renders review/v13_shots/live/ and island/ — Java2D SIMULATIONS drawn from the same pure geometry
 * ([Island.collapsedSize] / [Island.origin] / [Island.phase]); NOT screenshots, NOT verified on a Samsung device.
 */
class V13LiveIslandTest {
    private val T0 = 1_800_000_000_000L
    private val ses = Island.Session(7, "فارسی ۱۲", SessionText.body("فارسی دوازدهم درس ۱۶", "۲۱:۳۵ تا ۲۱:۵۷"), "ص ۱۰–۱۳ • سؤال‌های ۲ و ۳",
        0xFFE0457B.toInt(), T0, T0 + 22 * 60_000L)

    /* ------------------------------------------------------------------ Live Update */

    @Test fun liveUpdatePromotedShortTextAndSegmentColours() {
        val math = 0xFF1E88E5.toInt(); val arab = 0xFF26A69A.toInt()
        val p = LiveSpec.plan(22, math, 10, T0 + 12 * 60_000L, T0, breakMin = 8, nextMin = 30, nextColor = arab)
        assertEquals(listOf(22, 8, 30), p.segments.map { it.minutes })
        assertEquals(listOf(math, LiveSpec.BREAK_COLOR, arab), p.segments.map { it.color })
        assertEquals("points mark the break", listOf(22, 30), p.points.map { it.atMinute })
        assertEquals(10, p.progressMin)
        assertEquals("۱۲ دقیقه", p.shortText)
        val ex = LiveSpec.extras(p)
        assertEquals(true, ex[LiveSpec.EXTRA_REQUEST_PROMOTED]); assertEquals("۱۲ دقیقه", ex[LiveSpec.EXTRA_SHORT_TEXT])
        assertEquals("android.requestPromotedOngoing", LiveSpec.EXTRA_REQUEST_PROMOTED); assertEquals("android.shortCriticalText", LiveSpec.EXTRA_SHORT_TEXT)
        assertTrue("toggle off → no promotion extras", LiveSpec.extras(p.copy(promoted = false)).isEmpty())
        // no next session → one segment, no points
        val one = LiveSpec.plan(30, math, 5, T0 + 25 * 60_000L, T0)
        assertEquals(1, one.segments.size); assertTrue(one.points.isEmpty())
        assertEquals("۱ دقیقه", LiveSpec.shortText(5_000)); assertEquals("۱:۰۵", LiveSpec.shortText(65 * 60_000L))
    }

    @Test fun islandAndLiveNeverChangeTheStandardNotification() {
        // every combination of the toggles: the STANDARD notification is always posted first; the others are additions
        for (live in listOf(true, false)) for (isl in listOf(true, false)) for (perm in listOf(true, false)) for (sdk in listOf(34, 35, 36)) {
            val p = LiveSpec.posts(true, live, isl, perm, sdk)
            assertEquals(LiveSpec.Post.STANDARD, p.first()); assertEquals(1, p.count { it == LiveSpec.Post.STANDARD })
            assertEquals(live && sdk >= 36, LiveSpec.Post.LIVE_UPDATE in p); assertEquals(isl && perm, LiveSpec.Post.ISLAND in p)
        }
        assertEquals(listOf(LiveSpec.Post.STANDARD), LiveSpec.posts(false, true, true, true, 36))
        // the standard builder does not read the island / live settings at all (source scan of Notifications.build)
        val src = listOf(File("app/src/main/java/ir/konkur/planner/notify/Notifications.kt"), File("src/main/java/ir/konkur/planner/notify/Notifications.kt"),
            File("/workspace/work/kp4/app/app/src/main/java/ir/konkur/planner/notify/Notifications.kt")).first { it.exists() }.readText()
        val build = src.substring(src.indexOf("fun build("), src.indexOf("fun postCard("))
        listOf("IslandController", "Island.", "LiveSpec", "LiveStyle", "LiveNotif", "card.live").forEach { assertFalse("standard build references $it", build.contains(it)) }
        // v13.1 (the user: «یک اعلان»): ONE session notification — the Live Update is posted under the SAME chain id (it replaces the
        // standard card where promoted), the standard card otherwise; the island service posts nothing of its own
        val al = listOf(File("/workspace/work/kp4/app/app/src/main/java/ir/konkur/planner/notify/Alarms.kt"), File("src/main/java/ir/konkur/planner/notify/Alarms.kt")).first { it.exists() }.readText()
        val run = al.substring(al.indexOf("suspend fun running(ctx: Context, id: Long)"), al.indexOf("suspend fun end(ctx: Context"))
        assertTrue("live update under the chain id", run.contains("CHAIN_ID, ir.konkur.planner.ui.theme.subjectArgb"))
        assertTrue("standard card in the other branch", run.contains("Notifications.postCard(ctx, CHAIN_ID, c, Notifications.CH_ONGOING"))
        val isl = File("/workspace/work/kp4/app/app/src/main/java/ir/konkur/planner/island/IslandWindow.kt").readText()
        val svc = isl.substring(isl.indexOf("class IslandService"))
        assertFalse("no «island is on» notification is built", svc.contains("NotificationCompat.Builder") || svc.contains("setContentTitle"))
        assertTrue("reuses the session notification", svc.contains("startForeground(chain.id, chain.notification"))
    }

    @Test fun m3Tokens() {
        assertEquals(28f, Island.M3.CORNER_EXTRA_LARGE_DP); assertEquals(500L, Island.M3.DUR_EMPHASIZED_MS)
        assertEquals(6f, Island.M3.touchMargin(36f)); assertEquals(8f, Island.M3.touchMargin(32f)); assertEquals(4f, Island.M3.touchMargin(60f))
    }

    @Test fun manifestDeclaresPromotedPermissionAndIslandService() {
        val m = listOf(File("app/src/main/AndroidManifest.xml"), File("src/main/AndroidManifest.xml"), File("/workspace/work/kp4/app/app/src/main/AndroidManifest.xml")).first { it.exists() }.readText()
        assertTrue(m.contains("android.permission.POST_PROMOTED_NOTIFICATIONS"))
        assertTrue(m.contains(".island.IslandService") && m.contains("android.permission.SYSTEM_ALERT_WINDOW"))
    }

    /* ------------------------------------------------------------------ state machine */

    @Test fun stateMachine_idleRunningPausedBreakEnded() {
        var m = Island.Model()
        assertEquals(State.IDLE, m.state)
        m = Island.reduce(m, Ev.Start(ses)); assertEquals(State.RUNNING, m.state)
        assertEquals(12 * 60_000L, Island.remainingMs(m, T0 + 10 * 60_000L))
        m = Island.reduce(m, Ev.Pause(T0 + 10 * 60_000L)); assertEquals(State.PAUSED, m.state)
        assertEquals("time frozen while paused", 12 * 60_000L, Island.remainingMs(m, T0 + 15 * 60_000L))
        m = Island.reduce(m, Ev.Resume(T0 + 15 * 60_000L)); assertEquals(State.RUNNING, m.state)
        assertEquals("the end moved by the pause", T0 + 27 * 60_000L, m.session!!.endMs)
        m = Island.reduce(m, Ev.Tick(T0 + 27 * 60_000L)); assertEquals("time up → ENDED", State.ENDED, m.state)
        m = Island.reduce(m, Ev.Tick(T0 + 27 * 60_000L + Island.ENDED_MS)); assertEquals("✓ then auto-dismiss", State.IDLE, m.state)
        m = Island.reduce(m, Ev.Break(T0 + 40 * 60_000L)); assertEquals(State.BREAK, m.state)
        assertEquals(5 * 60_000L, Island.remainingMs(m, T0 + 35 * 60_000L))
        m = Island.reduce(m, Ev.Tick(T0 + 40 * 60_000L)); assertEquals("break over → idle", State.IDLE, m.state)
        // pause only from running; End from idle stays idle
        assertEquals(State.IDLE, Island.reduce(Island.Model(), Ev.Pause(T0)).state)
        assertEquals(State.IDLE, Island.reduce(Island.Model(), Ev.End(T0)).state)
        // hidden for this session: stays hidden on re-posts of the same block, not for the next one
        val h = Island.reduce(Island.reduce(Island.Model(), Ev.Start(ses)), Ev.Hide)
        assertTrue(Island.reduce(h, Ev.Start(ses)).hiddenForSession)
        assertFalse(Island.reduce(h, Ev.Start(ses.copy(blockId = 8))).hiddenForSession)
    }

    @Test fun visualPhases() {
        val run = Island.reduce(Island.Model(), Ev.Start(ses))
        assertEquals(Phase.STARTING, Island.phase(run, T0 + 100, T0))
        assertEquals(Phase.RUNNING, Island.phase(run, T0 + 60_000L, T0))
        assertEquals(Phase.LAST_MINUTE, Island.phase(run, ses.endMs - 30_000L, T0))
        assertEquals(Phase.PAUSED, Island.phase(Island.reduce(run, Ev.Pause(T0 + 1)), T0 + 2, T0))
        assertEquals(Phase.HIDDEN, Island.phase(Island.Model(), T0, T0))
        assertEquals(1f, Island.pulse(Phase.RUNNING, T0), 0f)
        val ps = (0 until 16).map { Island.pulse(Phase.PAUSED, T0 + it * 100L) }
        assertTrue("paused pulses", ps.max() - ps.min() > 0.3f)
        assertEquals(Island.BREAK_COLOR, Island.color(Phase.BREAK, "subject", 1, 2, true))
        assertEquals(0xFFFFFFFF.toInt(), Island.color(Phase.RUNNING, "mono", 1, 2, true))
        assertEquals(2, Island.color(Phase.RUNNING, "accent", 1, 2, true))
    }

    @Test fun timeFormatting() {
        assertEquals("\u2066۱۲:۳۴\u2069", Island.timeText(754_000L))
        assertEquals("\u2066۰۰:۰۰\u2069", Island.timeText(0))
        assertEquals("\u2066۱:۰۲:۰۳\u2069", Island.timeText(3_723_000L))
        assertEquals("rounded up, never shows 00:00 while time is left", "\u2066۰۰:۰۱\u2069", Island.timeText(200))
        assertEquals("۱۳ دقیقه", Island.timeText(754_000L, seconds = false))
        assertEquals("۱۲ دقیقه و ۳۴ ثانیه مانده", Island.spoken(754_000L))
        assertEquals("فارسی ۱۲", Island.shortSubject("فارسی دوازدهم درس ۱۶"))
    }

    @Test fun settingsPersistenceAndDefaults() {
        val d = Island.Settings.decode(null)
        assertTrue("live update on by default", d.live); assertFalse("island off by default", d.island)
        assertEquals("apple", d.style); assertTrue(d.seconds); assertEquals("subject", d.color)
        val s = Island.Settings(live = false, island = true, pos = "bottom", size = "small", style = "ring", seconds = false, color = "mono")
        assertEquals(s, Island.Settings.decode(s.encode()))
        assertEquals("unknown values fall back", Island.Settings(), Island.Settings.decode("live=maybe;style=xyz;pos=moon"))
    }

    @Test fun visibilityTicksAndService() {
        val on = Island.Settings(island = true); val run = Island.reduce(Island.Model(), Ev.Start(ses))
        assertTrue(Island.visible(run, on, true, false, false))
        assertFalse("over the app itself", Island.visible(run, on, true, true, false))
        assertFalse("no permission", Island.visible(run, on, false, false, false))
        assertTrue("fullscreen: apple stays (minimal circle)", Island.visible(run, on, true, false, true))
        assertFalse("fullscreen: other styles hide", Island.visible(run, on.copy(style = "samsung"), true, false, true))
        assertFalse("switched off", Island.visible(run, Island.Settings(), true, false, false))
        assertEquals(1_000L, Island.tickMs(run, true, true)); assertEquals(60_000L, Island.tickMs(run, true, false)); assertEquals(null, Island.tickMs(Island.Model(), true, true))
        assertFalse("no service when idle", Island.serviceNeeded(Island.Model(), on, true)); assertTrue(Island.serviceNeeded(run, on, true))
    }

    /** test phone-like geometry: 1080×2340, density 2.625, 32dp punch-hole at the top centre */
    private val testPhone = Island.Screen(1080, 2340, 2.625f, 92, 126, 505, 30, 575, 100)

    @Test fun geometryInsideSafeInsetsAndOnTheCamera() {
        for (style in Island.Settings.STYLES) for (pos in Island.Settings.POSITIONS) for (size in Island.Settings.SIZES) {
            val (w, h) = Island.collapsedSize(style, size, testPhone, 120f, 160f, false)
            val (x, y) = Island.origin(style, pos, testPhone, w, h)
            assertTrue("$style/$pos x", x >= 0f && x + w <= testPhone.w + 0.5f)
            assertTrue("$style/$pos y", y >= 0f && y + h <= testPhone.h - testPhone.navBottom + 0.5f)
        }
        val (rw, rh) = Island.collapsedSize("ring", "medium", testPhone, 90f, 0f, false)
        val (rx, ry) = Island.origin("ring", "cutout", testPhone, rw, rh)
        val ringD = testPhone.cutoutD + 12 * testPhone.density
        assertEquals("ring centred on the camera (x)", testPhone.cutoutCx, rx + ringD / 2, 0.6f)
        assertEquals("ring centred on the camera (y)", testPhone.cutoutCy, ry + rh / 2, 0.6f)
        val (aw, ah) = Island.collapsedSize("apple", "medium", testPhone, 120f, 0f, false)
        assertTrue("apple capsule ≤ 42 % of the width (status icons stay free)", aw <= testPhone.w * 0.42f + 0.5f)
        assertTrue("apple capsule covers the camera", ah >= testPhone.cutoutD)
        val (ax, ay) = Island.origin("apple", "cutout", testPhone, aw, ah)
        assertEquals(testPhone.cutoutCx, ax + aw / 2, 0.6f); assertEquals(testPhone.cutoutCy, ay + ah / 2, 0.6f)
    }

    /* ------------------------------------------------------------------ renders (simulation) */

    private val res: File = listOf(File("app/src/main/res"), File("src/main/res"), File("/workspace/work/kp4/app/app/src/main/res")).first { File(it, "font").exists() }
    private val reg by lazy { Font.createFont(Font.TRUETYPE_FONT, File(res, "font/vazirmatn_regular.ttf")) }
    private val bold by lazy { Font.createFont(Font.TRUETYPE_FONT, File(res, "font/vazirmatn_bold.ttf")) }
    private fun att(s: String, f: Font) = AttributedString(s.ifEmpty { " " }).apply { addAttribute(TextAttribute.FONT, f); addAttribute(TextAttribute.RUN_DIRECTION, TextAttribute.RUN_DIRECTION_RTL) }
    private fun Graphics2D.w(s: String, px: Float, f: Font) = if (s.isEmpty()) 0f else TextLayout(att(s, f.deriveFont(px)).iterator, fontRenderContext).advance
    private fun Graphics2D.txt(s: String, px: Float, f: Font, x: Float, cy: Float, c: Color, right: Boolean = false) {
        if (s.isEmpty()) return
        val tl = TextLayout(att(s, f.deriveFont(px)).iterator, fontRenderContext); color = c
        tl.draw(this, if (right) x - tl.advance else x, cy + (tl.ascent - tl.descent) / 2)
    }
    private fun alpha(c: Color, a: Float) = Color(c.red, c.green, c.blue, (a.coerceIn(0f, 1f) * 255).toInt())

    private val PHASES = listOf("starting", "running", "paused", "break", "last", "ended")

    /** draws [style] in [ph] on a phone-top mock (wallpaper, status bar, punch-hole); geometry from [Island] */
    private fun drawIsland(g: Graphics2D, style: String, ph: String, dark: Boolean, ox: Int, oy: Int, scrW: Int, scrH: Int, expanded: Boolean) {
        val scr = testPhone.copy(w = scrW, h = scrH)
        val d = scr.density
        val now = T0 + 10 * 60_000L
        val m = when (ph) {
            "paused" -> Island.Model(State.PAUSED, ses, pausedAt = now)
            "break" -> Island.Model(State.BREAK, ses, breakUntil = now + 480_000L)
            "ended" -> Island.Model(State.ENDED, ses, endedAt = now)
            "last" -> Island.Model(State.RUNNING, ses.copy(endMs = now + 42_000L))
            else -> Island.Model(State.RUNNING, ses)
        }
        val phase = Island.phase(m, now, if (ph == "starting") now - 200 else 0)
        val col = Color(Island.color(phase, "subject", ses.color, 0xFF5B6CF0.toInt(), true), true)
        val pulse = if (ph == "paused") 0.6f else if (ph == "last") 0.85f else 1f
        val time = if (phase == Phase.ENDED) "" else Island.timeText(Island.remainingMs(m, now))
        val label = Island.label(m)
        val px = 13.5f * d
        val (w0, h0) = Island.collapsedSize(style, "medium", scr, g.w(time, if (style == "ring") 11f * d else px, reg), g.w(label, px, bold), false)
        val (x0, y0) = Island.origin(style, "cutout", scr, w0, h0)
        val sc = if (ph == "starting") 0.85f else 1f
        val cx = ox + x0 + w0 / 2; val cy = oy + y0 + h0 / 2
        val w = w0 * sc; val h = h0 * sc; val x = cx - w / 2; val y = cy - h / 2
        val fg = Color.WHITE
        if (expanded && style != "minimal") {
            val cw = minOf(scr.w - 24 * d, 380 * d); val ch = 156 * d
            val ex = (ox + scr.w / 2f - cw / 2); val ey = oy + (if (style == "ring") scr.statusTop + 4 * d else y0)
            val light = (style == "samsung" || style == "glass") && !dark
            g.color = when { style == "glass" -> if (dark) Color(20, 20, 24, 200) else Color(255, 255, 255, 220); light -> Color(0xF7F7FA); style == "samsung" -> Color(0x232428); else -> Color.BLACK }
            g.fill(RoundRectangle2D.Float(ex, ey, cw, ch, (if (style == "samsung") 52 else 64) * d / 1, (if (style == "samsung") 52 else 64) * d / 1))
            val tf = if (light) Color(0x1B1C22) else Color.WHITE; val tf2 = if (light) Color(0x62666F) else Color(0xB0B4C0)
            val r = ex + cw - 16 * d
            g.color = col; g.fill(Ellipse2D.Float(r - 10 * d, ey + 19 * d, 10 * d, 10 * d))
            g.txt(label, 14 * d, bold, r - 16 * d, ey + 24 * d, tf, right = true)
            g.txt(Island.timeText(Island.remainingMs(m, now)), 22 * d, bold, ex + 16 * d, ey + 26 * d, if (ph == "paused") tf2 else col)
            g.txt(ses.body, 14 * d, reg, r, ey + 60 * d, tf, right = true)
            g.txt(ses.details, 12.5f * d, reg, r, ey + 82 * d, tf2, right = true)
            val acts = listOf((if (ph == "paused") "ادامه" else "مکث") to Color(0x1E8E4A), "۵ دقیقه" to (if (light) Color(0x6B7280) else Color(0x3A3D46)), "توقف" to Color(0xD03A3F))
            val bw = (cw - 32 * d - 16 * d) / 3
            acts.forEachIndexed { i, (l, c) ->
                val bx = r - (i + 1) * bw - i * 8 * d; val by = ey + 102 * d
                g.color = c; g.fill(RoundRectangle2D.Float(bx, by, bw, 40 * d, 40 * d, 40 * d))
                g.txt(l, 13.5f * d, bold, bx + bw / 2 - g.w(l, 13.5f * d, bold) / 2, by + 20 * d, Color.WHITE)
            }
            return
        }
        fun ring(rcx: Float, rcy: Float, rad: Float, sw: Float, f: Float) {
            g.stroke = BasicStroke(sw, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
            g.color = alpha(col, 0.28f); g.draw(Ellipse2D.Float(rcx - rad, rcy - rad, rad * 2, rad * 2))
            g.color = alpha(col, pulse); g.draw(Arc2D.Float(rcx - rad, rcy - rad, rad * 2, rad * 2, 90f, -360f * f, Arc2D.OPEN))
        }
        fun glyph(gx: Float, gy: Float, r: Float) {
            when (phase) {
                Phase.ENDED -> { g.color = Color(Island.DONE_COLOR); g.fill(Ellipse2D.Float(gx - r - 3 * d, gy - r - 3 * d, (r + 3 * d) * 2, (r + 3 * d) * 2))
                    g.color = Color.WHITE; g.stroke = BasicStroke(2f * d, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
                    g.draw(Path2D.Float().apply { moveTo(gx - r * 0.7f, gy); lineTo(gx - r * 0.2f, gy + r * 0.5f); lineTo(gx + r * 0.8f, gy - r * 0.6f) }) }
                Phase.PAUSED -> { g.color = alpha(col, pulse); g.fill(RoundRectangle2D.Float(gx - r, gy - r, r * 0.75f, r * 2, d, d)); g.fill(RoundRectangle2D.Float(gx + r * 0.25f, gy - r, r * 0.75f, r * 2, d, d)) }
                Phase.BREAK -> { g.color = col; g.stroke = BasicStroke(1.8f * d); g.draw(RoundRectangle2D.Float(gx - r, gy - r * 0.6f, r * 1.6f, r * 1.6f, 3 * d, 3 * d)); g.draw(Arc2D.Float(gx + r * 0.3f, gy - r * 0.3f, r * 0.9f, r * 0.9f, 90f, -180f, Arc2D.OPEN)) }
                else -> { g.color = alpha(col, pulse); g.fill(Ellipse2D.Float(gx - r, gy - r, r * 2, r * 2)) }
            }
        }
        val timeColor = when (phase) { Phase.PAUSED -> Color(0x9AA0AE); Phase.LAST_MINUTE -> Color(0xF2A33A); else -> fg }
        val prog = if (phase == Phase.ENDED) 1f else Island.progress(m, now)
        when (style) {
            "apple" -> { g.color = Color.BLACK; g.fill(RoundRectangle2D.Float(x, y, w, h, h, h))
                glyph(x + w - h / 2, cy, 5 * d)
                if (phase != Phase.ENDED) { ring(x + 18 * d, cy, 6 * d, 2 * d, prog); g.txt(time, px, reg, x + 28 * d, cy, timeColor) } }
            "samsung" -> { val bg = if (dark) Color(0x2B2C30) else Color(0xF2F3F5); val sf = if (dark) Color.WHITE else Color(0x1B1C22)
                g.color = bg; g.fill(RoundRectangle2D.Float(x, y, w, h, h, h))
                val ccy = y + (h - 6 * d) / 2
                val lw = g.w(label, px, bold)
                g.color = alpha(col, 0.18f); g.fill(RoundRectangle2D.Float(x + w - 12 * d - lw - 26 * d, ccy - 12 * d, lw + 26 * d, 24 * d, 24 * d, 24 * d))
                glyph(x + w - 23 * d, ccy, 4 * d); g.txt(label, px, bold, x + w - 32 * d, ccy, sf, right = true)
                if (phase != Phase.ENDED) g.txt(time, px, reg, x + 16 * d, ccy, if (timeColor == fg) sf else timeColor)
                g.color = alpha(sf, 0.16f); g.fill(RoundRectangle2D.Float(x + 16 * d, y + h - 9 * d, w - 32 * d, 3 * d, 4 * d, 4 * d))
                g.color = alpha(col, pulse); g.fill(RoundRectangle2D.Float(x + w - 16 * d - (w - 32 * d) * prog, y + h - 9 * d, (w - 32 * d) * prog, 3 * d, 4 * d, 4 * d)) }
            "ring" -> { val dR = scr.cutoutD + 12 * d; val rcx = x + dR / 2 * sc
                ring(rcx, cy, dR / 2 * sc - 2 * d, 3 * d, prog)
                if (phase == Phase.ENDED) glyph(rcx, cy, 6 * d) else {
                    val tw = g.w(time, 11f * d, reg); g.color = Color(0, 0, 0, 200)
                    g.fill(RoundRectangle2D.Float(rcx + dR / 2 + 4 * d, cy - 9 * d, tw + 6 * d, 18 * d, 18 * d, 18 * d)); g.txt(time, 11f * d, reg, rcx + dR / 2 + 7 * d, cy, timeColor) } }
            "minimal" -> { g.color = alpha(col, pulse); g.fill(java.awt.geom.Rectangle2D.Float(ox + scr.w - scr.w * prog, oy.toFloat(), scr.w * prog, 3 * d)) }
            "chip" -> { val bg = if (dark) Color(0x2B2D33) else Color(0xF1F1F6); val sf = if (dark) Color(0xE3E2E9) else Color(0x1B1C22)
                g.color = bg; g.fill(RoundRectangle2D.Float(x, y, w, h, 16 * d, 16 * d))
                g.color = if (dark) Color(0x8E9099) else Color(0x74777F); g.stroke = BasicStroke(d); g.draw(RoundRectangle2D.Float(x, y, w, h, 16 * d, 16 * d))
                glyph(x + w - 17 * d, cy, 5 * d); g.txt(label, px, bold, x + w - 30 * d, cy, sf, right = true)
                if (phase != Phase.ENDED) g.txt(time, px, reg, x + 12 * d, cy, if (timeColor == fg) sf else timeColor)
                g.color = alpha(col, pulse); g.fill(java.awt.geom.Rectangle2D.Float(x + w - 8 * d - (w - 16 * d) * prog, y + h - 2 * d, (w - 16 * d) * prog, 2 * d)) }
            else -> { val bg = if (dark) Color(20, 20, 24, 150) else Color(255, 255, 255, 175); val sf = if (dark) Color.WHITE else Color(0x1B1C22)
                g.color = bg; g.fill(RoundRectangle2D.Float(x, y, w, h, h, h))
                g.color = alpha(if (dark) Color.WHITE else Color.BLACK, 0.16f); g.stroke = BasicStroke(d); g.draw(RoundRectangle2D.Float(x, y, w, h, h, h))
                glyph(x + w - 16 * d, cy, 4.5f * d); g.txt(label, px, bold, x + w - 28 * d, cy, sf, right = true)
                if (phase != Phase.ENDED) g.txt(time, px, reg, x + 14 * d, cy, if (timeColor == fg) sf else timeColor) }
        }
    }

    private fun phoneTop(g: Graphics2D, ox: Int, oy: Int, w: Int, h: Int, dark: Boolean) {
        g.paint = java.awt.GradientPaint(ox.toFloat(), oy.toFloat(), if (dark) Color(0x1E2A3A) else Color(0x9FC3E8), ox.toFloat(), (oy + h).toFloat(), if (dark) Color(0x3A2340) else Color(0xE8C6D8))
        g.fillRect(ox, oy, w, h)
        val d = testPhone.density
        g.color = if (dark) Color.WHITE else Color(0x1B1C22); g.font = Font(Font.SANS_SERIF, Font.BOLD, (13 * d).toInt())
        g.drawString("21:46", ox + (18 * d).toInt(), oy + (testPhone.statusTop * 0.62f).toInt())
        g.fillRoundRect(ox + w - (60 * d).toInt(), oy + (testPhone.statusTop * 0.32f).toInt(), (40 * d).toInt(), (12 * d).toInt(), 12, 12)
        g.color = Color(0x050505); g.fill(Ellipse2D.Float(ox + testPhone.cutoutLeft.toFloat(), oy + testPhone.cutoutTop.toFloat(), (testPhone.cutoutRight - testPhone.cutoutLeft).toFloat(), (testPhone.cutoutBottom - testPhone.cutoutTop).toFloat()))
    }

    @Test fun renderIslandAndLive() {
        val out = System.getProperty("v13.shots")?.let { File(it) } ?: return
        val isl = File(out, "island").apply { mkdirs() }; val live = File(out, "live").apply { mkdirs() }
        val W = 1080; val H = 520
        for (style in Island.Settings.STYLES) for (dark in listOf(true, false)) {
            val rows = PHASES.size + 1
            val img = BufferedImage(W, H * rows / 2 + 60 + H / 2, BufferedImage.TYPE_INT_RGB)
            val g = img.createGraphics()
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
            g.color = Color(0x101114); g.fillRect(0, 0, img.width, img.height)
            (PHASES.map { it to false } + listOf("running" to true)).forEachIndexed { i, (ph, exp) ->
                val oy = 60 + i * H / 2
                phoneTop(g, 0, oy, W, if (exp) H - 8 else H / 2 - 8, dark)
                drawIsland(g, style, ph, dark, 0, oy, W, H, exp)
                g.font = Font(Font.SANS_SERIF, Font.PLAIN, 24); g.color = Color.WHITE
                g.drawString(if (exp) "expanded (tap)" else ph, 20, oy + H / 2 - 22)
            }
            g.font = Font(Font.SANS_SERIF, Font.BOLD, 28); g.color = Color.WHITE
            g.drawString("island style «$style» (${if (dark) "dark" else "light"}) — Java2D SIMULATION, testPhone-like 1080 px, not device-verified", 20, 40)
            g.dispose(); ImageIO.write(img, "png", File(isl, "${style}_${if (dark) "dark" else "light"}.png"))
        }
        // Live Update: status-bar chip + Now Bar / lock-screen card with subject segments and break points (simulation)
        val p = LiveSpec.plan(22, ses.color, 10, T0 + 12 * 60_000L, T0, breakMin = 8, nextMin = 30, nextColor = 0xFF26A69A.toInt())
        val img = BufferedImage(W, 900, BufferedImage.TYPE_INT_RGB); val g = img.createGraphics()
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
        phoneTop(g, 0, 0, W, 900, true)
        val d = testPhone.density
        // the chip (left of the status bar on One UI 8 / Android 16)
        g.color = Color(ses.color); g.fill(RoundRectangle2D.Float(150f, 20f, g.w(p.shortText, 12 * d, bold) + 40f, 30 * d, 30 * d, 30 * d))
        g.txt(p.shortText, 12 * d, bold, 170f, 20f + 15 * d, Color.WHITE)
        // the promoted card
        g.color = Color(0x232428); g.fill(RoundRectangle2D.Float(30f, 200f, W - 60f, 380f, 70f, 70f))
        g.txt("در حال مطالعه", 16 * d, bold, W - 70f, 260f, Color.WHITE, right = true)
        g.txt(SessionText.clean(ses.body), 14 * d, reg, W - 70f, 330f, Color(0xD0D3DA), right = true)
        val bx = 70f; val bw = W - 140f; var x = bx + bw; val total = p.totalMin.toFloat()
        p.segments.forEach { s -> val sw = bw * s.minutes / total; g.color = Color(s.color); g.fill(RoundRectangle2D.Float(x - sw + 3, 410f, sw - 6, 16f, 16f, 16f)); x -= sw }
        p.points.forEach { q -> val px = bx + bw - bw * q.atMinute / total; g.color = Color.WHITE; g.fill(Ellipse2D.Float(px - 10, 408f, 20f, 20f)) }
        val pr = bx + bw - bw * p.progressMin / total; g.color = Color.WHITE; g.fill(Ellipse2D.Float(pr - 14, 404f, 28f, 28f))
        val acts = listOf("▶ شروع" to Color(0x2EAD62), "۵ دقیقه بعد" to Color(0xD0D3DA), "توقف" to Color(0xE5484D))
        acts.forEachIndexed { i, (l, c) -> g.txt(l, 14 * d, bold, W - 120f - i * 300f, 520f, c, right = true) }
        g.font = Font(Font.SANS_SERIF, Font.PLAIN, 24); g.color = Color.WHITE
        g.drawString("Android 16 Live Update — chip «${p.shortText}», segments by subject, points = break (simulation, not device-verified)", 30, 640)
        g.dispose(); ImageIO.write(img, "png", File(live, "live_update_sim.png"))
    }
}
