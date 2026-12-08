package ir.konkur.planner.notify

import ir.konkur.engine.Fa

/**
 * v13 Android 16 «Live Updates» for the running session (the user: «مثل Dynamic Island»; Samsung phone, One UI 8 → Now Bar).
 *
 * A promoted ongoing notification needs: ongoing, a title, the standard template (no custom views → the app-font
 * DecoratedCustomViewStyle is skipped on this path), not colorized, and the extras the Android 16 Builder writes:
 * [EXTRA_REQUEST_PROMOTED] (setRequestPromotedOngoing) and [EXTRA_SHORT_TEXT] (setShortCriticalText, the status-bar chip).
 * They are plain extras, so they are set through NotificationCompat on every SDK (ignored before 36); the
 * Notification.ProgressStyle (segments coloured by subject, points at the breaks) is applied by reflection on SDK ≥ 36
 * ([LiveStyle]) because the offline SDK is android-34 and androidx core here has no ProgressStyle. Older systems get the
 * normal ongoing notification with its progress bar. Pure: unit-tested on the JVM (V13LiveIslandTest).
 */
object LiveSpec {
    const val EXTRA_REQUEST_PROMOTED = "android.requestPromotedOngoing"
    const val EXTRA_SHORT_TEXT = "android.shortCriticalText"
    const val BREAK_COLOR = 0xFF9AA0AE.toInt()
    const val POINT_COLOR = 0xFFFFFFFF.toInt()

    data class Seg(val minutes: Int, val color: Int, val kind: String)
    data class Point(val atMinute: Int, val color: Int)
    data class Plan(val segments: List<Seg>, val points: List<Point>, val progressMin: Int, val endAt: Long, val shortText: String, val promoted: Boolean) {
        val totalMin: Int get() = segments.sumOf { it.minutes }
    }

    /**
     * the current session ([curMin] long, [elapsedMin] done, subject [curColor]) then the break after it and the next
     * session ([nextMin] / [nextColor]) when there is one; the points mark the break's start and end.
     */
    fun plan(curMin: Int, curColor: Int, elapsedMin: Int, endAt: Long, nowMs: Long, breakMin: Int = 0, nextMin: Int? = null, nextColor: Int? = null,
             promoted: Boolean = true): Plan {
        val segs = ArrayList<Seg>(); val pts = ArrayList<Point>()
        val cur = curMin.coerceAtLeast(1)
        segs += Seg(cur, curColor, "study")
        if (nextMin != null && nextMin > 0) {
            if (breakMin > 0) { pts += Point(cur, POINT_COLOR); segs += Seg(breakMin, BREAK_COLOR, "break"); pts += Point(cur + breakMin, POINT_COLOR) }
            else pts += Point(cur, POINT_COLOR)
            segs += Seg(nextMin, nextColor ?: curColor, "study")
        }
        return Plan(segs, pts, elapsedMin.coerceIn(0, cur), endAt, shortText(endAt - nowMs), promoted)
    }

    /** the status-bar chip: «۱۲ دقیقه»; an hour or more «۱:۰۵»; the last minute «۱ دقیقه» (kept short for the chip) */
    fun shortText(remainingMs: Long): String {
        val min = ((remainingMs.coerceAtLeast(0) + 59_999) / 60_000).toInt().coerceAtLeast(1)
        return if (min < 60) "${Fa.digits(min)} دقیقه" else Fa.digits("${min / 60}:${"%02d".format(min % 60)}")
    }

    /**
     * v13 (the user: «اعلان عادی همیشه همان بماند»): what is posted for a session. The STANDARD chain notification is ALWAYS
     * posted, unchanged by these toggles; the Live Update (Android 16+, its own silent notification) and the island are
     * additions only.
     */
    enum class Post { STANDARD, LIVE_UPDATE, ISLAND }
    fun posts(ongoingSession: Boolean, liveOn: Boolean, islandOn: Boolean, islandPermitted: Boolean, sdk: Int): List<Post> = buildList {
        add(Post.STANDARD)
        if (ongoingSession && liveOn && sdk >= 36) add(Post.LIVE_UPDATE)
        if (ongoingSession && islandOn && islandPermitted) add(Post.ISLAND)
    }

    /** the extras the promoted path adds (what the Android 16 Builder setters write) */
    fun extras(p: Plan): Map<String, Any> = if (!p.promoted) emptyMap() else mapOf(EXTRA_REQUEST_PROMOTED to true, EXTRA_SHORT_TEXT to p.shortText)
}
