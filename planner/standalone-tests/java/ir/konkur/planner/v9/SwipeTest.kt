package ir.konkur.planner.v9

import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ir.konkur.planner.ui.components.DaysPager
import ir.konkur.planner.ui.components.TabsPager
import ir.konkur.planner.ui.components.StepPager
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.launch

/**
 * v9: real touch swipes (MotionEvent DOWN / MOVE… / UP on the window) through the production pagers of the app,
 * nested the way the app nests them: RTL tab pager → plan tab → chip row + day pager → vertical list / horizontally
 * scrolled timeline. Asserts which page / day / month changed.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "fa-w411dp-h891dp-xxhdpi", shadows = [ir.konkur.planner.shots.FixVirtualDeviceManager::class])
class SwipeTest {
    private lateinit var tabs: PagerState
    private lateinit var days: PagerState
    private var month = 0

    private fun frames(n: Int = 40) = repeat(n) { ShadowLooper.idleMainLooper(16, TimeUnit.MILLISECONDS) }

    private fun setUp(nextLeft: Boolean, dayContent: String): View {
        val act = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        val cv = ComposeView(act); act.setContentView(cv)
        cv.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                tabs = rememberPagerState(initialPage = 1) { 4 }
                TabsPager(tabs, Modifier.fillMaxSize(), !nextLeft, key = { it }) { t ->
                    when (t) {
                        1 -> Column(Modifier.fillMaxSize()) {
                            LazyRow(Modifier.height(48.dp)) { items(12) { Text("نما $it", Modifier.padding(8.dp)) } }
                            days = rememberPagerState(initialPage = 5) { 30 }
                            DaysPager(days, !nextLeft, true, Modifier.fillMaxSize()) { d ->
                                when (dayContent) {
                                    "list" -> LazyColumn(Modifier.fillMaxSize()) {
                                        items(40) { Text("روز $d جلسه $it", Modifier.fillMaxWidth().clickable { }.padding(16.dp)) }
                                    }
                                    else -> Box(Modifier.fillMaxSize().horizontalScroll(rememberScrollState())) {
                                        Row { repeat(30) { Box(Modifier.size(120.dp, 300.dp).padding(4.dp).background(Color.Gray)) } }
                                    }
                                }
                            }
                        }
                        2 -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                            var m by remember { mutableIntStateOf(0) }
                            StepPager(m, { m = it; month = it }, nextLeft.not(), Modifier.fillMaxWidth().height(400.dp)) { Box(Modifier.fillMaxSize().background(Color.LightGray)) }
                            repeat(30) { Text("ردیف $it", Modifier.padding(16.dp)) }
                        }
                        else -> Box(Modifier.fillMaxSize())
                    }
                }
            }
        }
        frames(10)
        return act.window.decorView
    }

    /** finger from fx0 to fx1 (fractions of the width) at height fy */
    private fun swipe(v: View, fx0: Float, fx1: Float, fy: Float = 0.5f, steps: Int = 12) {
        val w = v.width.toFloat(); val h = v.height.toFloat(); val y = h * fy
        val t0 = SystemClock.uptimeMillis()
        fun ev(a: Int, x: Float, t: Long) = MotionEvent.obtain(t0, t, a, x, y, 0).also { v.dispatchTouchEvent(it); it.recycle() }
        ev(MotionEvent.ACTION_DOWN, w * fx0, t0)
        for (i in 1..steps) { ShadowLooper.idleMainLooper(16, TimeUnit.MILLISECONDS); ev(MotionEvent.ACTION_MOVE, w * (fx0 + (fx1 - fx0) * i / steps), t0 + 16L * i) }
        ShadowLooper.idleMainLooper(16, TimeUnit.MILLISECONDS)
        println("SWIPE mid days=${if (::days.isInitialized) "${days.currentPage}/${days.currentPageOffsetFraction}" else "-"} tabs=${tabs.currentPage}/${tabs.currentPageOffsetFraction} w=$w up=${SystemClock.uptimeMillis()} t0=$t0")
        ev(MotionEvent.ACTION_UP, w * fx1, t0 + 16L * (steps + 1))
        frames(80)
    }

    /** v12: natural RTL — the next day is the page on the LEFT, so the finger moving to the right pulls it in */
    @Test fun naturalRtlNextDayIsOnTheLeft() {
        val v = setUp(nextLeft = false, dayContent = "list")
        swipe(v, 0.15f, 0.85f)
        assertEquals("finger to the right pulls in the next day (it lies to the left)", 6, days.currentPage)
        assertEquals("the tab must not change", 1, tabs.currentPage)
        swipe(v, 0.85f, 0.15f)
        assertEquals("finger to the left → previous day", 5, days.currentPage)
        assertEquals(1, tabs.currentPage)
    }

    @Test fun mirrorSettingFlipsDaysAndTabsTogether() {
        val v = setUp(nextLeft = true, dayContent = "list")
        swipe(v, 0.85f, 0.15f)
        assertEquals("«برعکس»: finger to the left → next day", 6, days.currentPage)
        runOnTab(2)
        swipe(v, 0.85f, 0.15f, fy = 0.9f)
        assertEquals("«برعکس»: finger to the left → next tab too (same direction as the days)", 3, tabs.currentPage)
    }

    @Test fun horizontallyScrolledTimelineDoesNotSwallowTheDaySwipe() {
        val v = setUp(nextLeft = false, dayContent = "timeline")
        // the RTL timeline (30 × 120dp) scrolls first; repeated swipes reach its end and then turn the day
        var guard = 0
        while (days.currentPage == 5 && guard++ < 12) swipe(v, 0.1f, 0.9f)
        assertEquals("day swipe reaches the pager after the timeline's end", 6, days.currentPage)
        assertEquals(1, tabs.currentPage)
    }

    @Test fun tabsAndCalendarSwipe() {
        val v = setUp(nextLeft = false, dayContent = "list")
        runOnTab(2)
        swipe(v, 0.15f, 0.85f, fy = 0.2f)
        assertEquals("calendar card: next month is the page to the left", 1, month)
        assertEquals("calendar swipe must not turn the tab", 2, tabs.currentPage)
        swipe(v, 0.15f, 0.85f, fy = 0.9f)
        assertEquals("tab pager: the next tab is to the left, as in the bottom bar", 3, tabs.currentPage)
    }

    @OptIn(kotlinx.coroutines.DelicateCoroutinesApi::class)
    private fun runOnTab(i: Int) {
        val job = kotlinx.coroutines.GlobalScope.launch(kotlinx.coroutines.Dispatchers.Main) { tabs.scrollToPage(i) }
        frames(20); assertEquals(true, job.isCompleted)
    }
}
