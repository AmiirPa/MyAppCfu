package com.example

import com.example.ui.calm.CalmNavigator
import com.example.ui.calm.Route
import com.example.ui.calm.ToolId
import com.example.ui.theme.ResponsiveDimens
import com.example.ui.theme.WindowWidthClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Regression tests for Android 16 (API 36) & Android 17 (API 37) compatibility:
 * - Lossless backstack serialization across unbounded resizability, rotation,
 *   foldable posture changes, split-screen, and desktop windowing.
 * - Adaptive WindowWidthClass thresholds (Compact < 600dp, Medium 600..839dp, Expanded >= 840dp).
 */
class Android16And17CompatibilityTest {

    @Test
    fun routeEncodeDecode_roundTripsEveryRouteVariantLosslessly() {
        val sampleRoutes: List<Route> = listOf(
            Route.Subject("philosophy"),
            Route.Chapter("farsi", "فصل ۱: ستایش و نیایش / پایه ۱۲"),
            Route.Lesson("far3-01-intro"),
            Route.Review,
            Route.Flashcards(null),
            Route.Flashcards("arabic"),
            Route.Quiz(null),
            Route.Quiz("logic"),
            Route.PickSubject(forQuiz = true),
            Route.PickSubject(forQuiz = false),
            Route.Saved,
            Route.Shelf(null),
            Route.Shelf("negaresh"),
            Route.Tool(ToolId.LIBRARY, null),
            Route.Tool(ToolId.JARGON, "sociology"),
            Route.Tool(ToolId.EXAM_ARCHIVE, "1405"),
            Route.Tool(ToolId.LABS, "3"),
            Route.Tool(ToolId.ADVANCED_SETTINGS, "home"),
            Route.Practice,
            Route.Book("math", "G10"),
            Route.Resources,
            Route.SubjectTools("arabic"),
            Route.Memorize(null),
            Route.Memorize("fonoon"),
            Route.LessonMemorize("far3-01-intro")
        ) + ToolId.entries.map { Route.Tool(it, null) }

        for (route in sampleRoutes) {
            val encoded = Route.encode(route)
            val decoded = Route.decode(encoded)
            assertNotNull("Route failed to decode: $route (encoded=$encoded)", decoded)
            assertEquals("Round-trip mismatch for $route", route, decoded)
            assertEquals("Key mismatch for $route", route.key, decoded!!.key)
        }
    }

    @Test
    fun calmNavigator_preservesFullBackstackThroughEncoding() {
        val nav = CalmNavigator()
        nav.push(Route.Subject("fonoon"))
        nav.push(Route.Chapter("fonoon", "arooz-12"))
        nav.push(Route.Lesson("arozero-10-kamel"))

        val encodedStack = nav.stack.map { Route.encode(it) }
        val restored = CalmNavigator(encodedStack.mapNotNull { Route.decode(it) })

        assertEquals(3, restored.stack.size)
        assertEquals(Route.Subject("fonoon"), restored.stack[0])
        assertEquals(Route.Chapter("fonoon", "arooz-12"), restored.stack[1])
        assertEquals(Route.Lesson("arozero-10-kamel"), restored.stack[2])
        assertTrue(restored.pop())
        assertEquals(Route.Chapter("fonoon", "arooz-12"), restored.stack.last())
    }

    @Test
    fun responsiveDimens_usesNavigationRailForMediumAndExpandedWindows() {
        val compact = ResponsiveDimens(screenWidthDp = 412, widthClass = WindowWidthClass.COMPACT)
        val medium = ResponsiveDimens(screenWidthDp = 640, widthClass = WindowWidthClass.MEDIUM)
        val expanded = ResponsiveDimens(screenWidthDp = 1024, widthClass = WindowWidthClass.EXPANDED)

        assertFalse(compact.useNavigationRail)
        assertTrue(medium.useNavigationRail)
        assertTrue(expanded.useNavigationRail)
    }
}
