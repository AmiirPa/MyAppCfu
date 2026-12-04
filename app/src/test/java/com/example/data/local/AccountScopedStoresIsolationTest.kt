package com.example.data.local

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.adaptive.AdaptiveLocalStore
import com.example.data.adaptive.ReviewCardState
import com.example.data.focus.FocusSessionStore
import com.example.data.memorization.MemorizedStore
import com.example.ui.calm.LessonMarksStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Adaptive history, focus sessions, memorised items and lesson marks are per account
 * (same pattern as LocalKonkoorStore, dc453fd): the legacy owner adopts the old device-wide
 * data once (a copy; the guest file keeps it), other accounts start empty, nothing is lost.
 */
@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class AccountScopedStoresIsolationTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        ActiveAccount.set(null)
        val bases = listOf(
            "konkoor_local_offline_store", AdaptiveLocalStore.PREFS_NAME, FocusSessionStore.PREFS_NAME,
            MemorizedStore.PREFS_NAME, LessonMarksStore.PREFS_NAME
        )
        val names = bases + bases.flatMap { b -> listOf("alice", "bob").map { AccountScopedPrefs.prefsNameFor(b, it) } } +
            listOf("account_scope_meta_v1", LocalKonkoorStore.prefsNameFor("alice"), LocalKonkoorStore.prefsNameFor("bob"))
        names.forEach { context.getSharedPreferences(it, Context.MODE_PRIVATE).edit().clear().commit() }
    }

    private fun card(id: String) = ReviewCardState(
        itemId = id, topicId = "t-$id", subjectId = "math", leitnerBox = 2, errorCount = 0,
        totalReviews = 1, consecutiveCorrect = 1, lastReviewEpochDay = 10L, nextReviewEpochDay = 12L
    )

    @Test
    fun adaptiveStore_accountsAreIsolated_andLegacyIsAdoptedOnceByFirstAccount() {
        val guest = AdaptiveLocalStore(context)
        guest.saveReviewCard(card("old"))

        val alice = AdaptiveLocalStore(context, "alice")
        assertEquals(listOf("old"), alice.reviewCards.value.map { it.itemId })
        alice.saveReviewCard(card("a1"))

        alice.switchAccount("bob")
        assertTrue(alice.reviewCards.value.isEmpty())
        alice.saveReviewCard(card("b1"))

        alice.switchAccount("alice")
        assertEquals(setOf("old", "a1"), alice.reviewCards.value.map { it.itemId }.toSet())

        alice.switchAccount(null)
        assertEquals(listOf("old"), alice.reviewCards.value.map { it.itemId })
    }

    @Test
    fun focusStore_accountsAreIsolated_andGuestKeepsItsSessions() {
        val store = FocusSessionStore(context)
        store.recordFocusInterval(600, true, 0, 1_000L, 2_000L)

        store.switchAccount("alice")
        assertEquals(1, store.sessions.value.size)
        store.recordFocusInterval(300, true, 0, 3_000L, 4_000L)
        assertEquals(2, store.sessions.value.size)

        store.switchAccount("bob")
        assertTrue(store.sessions.value.isEmpty())

        store.switchAccount(null)
        assertEquals(1, store.sessions.value.size)
        val reopened = FocusSessionStore(context, accountId = "alice")
        assertEquals(2, reopened.sessions.value.size)
    }

    @Test
    fun memorizedAndMarks_followTheAccount() {
        val memo = MemorizedStore(context, null)
        memo.toggle("math#k1")
        val marks = LessonMarksStore(context, null)
        marks.toggle("l1", "بند اول")

        memo.switchAccount("alice"); marks.switchAccount("alice")
        assertTrue(memo.isMemorized("math#k1"))
        assertTrue(marks.isMarked("l1", "بند اول"))
        memo.toggle("math#k2")

        memo.switchAccount("bob"); marks.switchAccount("bob")
        assertTrue(memo.keys.isEmpty())
        assertFalse(marks.isMarked("l1", "بند اول"))
        marks.toggle("l2", "بند دوم")

        memo.switchAccount("alice"); marks.switchAccount("alice")
        assertEquals(setOf("math#k1", "math#k2"), memo.keys)
        assertFalse(marks.isMarked("l2", "بند دوم"))

        memo.switchAccount(null); marks.switchAccount(null)
        assertEquals(setOf("math#k1"), memo.keys)
        assertTrue(marks.isMarked("l1", "بند اول"))
    }

    @Test
    fun legacyOwner_isTheSameAccountForEveryStore() {
        // Old device-wide progress exists; bob signs in first, alice later.
        LocalKonkoorStore(context).saveLessonProgress("old", "math", true, false, "", 90)
        MemorizedStore(context, null).toggle("math#old")

        LocalKonkoorStore(context, "bob")
        // A store opened later (e.g. memorised items screen) still gives the old data to bob.
        val aliceMemo = MemorizedStore(context, "alice")
        assertTrue(aliceMemo.keys.isEmpty())
        val bobMemo = MemorizedStore(context, "bob")
        assertEquals(setOf("math#old"), bobMemo.keys)
        assertEquals("bob", AccountScopedPrefs.legacyOwner(context, "alice"))
    }

    @Test
    fun activeAccount_notifiesListenersOnlyOnChange() {
        val seen = mutableListOf<String?>()
        ActiveAccount.addListener { seen += it }
        ActiveAccount.set("alice"); ActiveAccount.set("alice"); ActiveAccount.set(" "); ActiveAccount.set(null)
        assertEquals(listOf<String?>("alice", null), seen)
    }
}
