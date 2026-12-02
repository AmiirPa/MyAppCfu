package com.example.data.local

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Each signed-in account has its own local data; the old shared (guest) data is adopted once. */
@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class LocalKonkoorStoreAccountIsolationTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        listOf(
            "konkoor_local_offline_store",
            LocalKonkoorStore.prefsNameFor("alice"),
            LocalKonkoorStore.prefsNameFor("bob")
        ).forEach { context.getSharedPreferences(it, Context.MODE_PRIVATE).edit().clear().commit() }
    }

    @Test
    fun accountsDoNotSeeEachOthersProgress() {
        val store = LocalKonkoorStore(context, "alice")
        store.saveLessonProgress("l1", "math", true, false, "", 100)
        assertEquals("alice", store.lessonProgress.value.single().userId)

        store.switchAccount("bob")
        assertTrue(store.lessonProgress.value.none { it.lessonId == "l1" })
        store.saveLessonProgress("l2", "arabic", true, false, "", 80)

        store.switchAccount("alice")
        assertEquals(listOf("l1"), store.lessonProgress.value.map { it.lessonId })
    }

    @Test
    fun firstAccountAdoptsOldSharedDataOnceAndGuestKeepsIt() {
        val guest = LocalKonkoorStore(context)
        guest.saveLessonProgress("old", "math", true, false, "یادداشت", 90)
        assertEquals(LocalKonkoorStore.LOCAL_USER_ID, guest.lessonProgress.value.single().userId)

        val alice = LocalKonkoorStore(context, "alice")
        assertEquals(listOf("old"), alice.lessonProgress.value.map { it.lessonId })
        assertEquals("alice", alice.lessonProgress.value.single().userId)

        val bob = LocalKonkoorStore(context, "bob")
        assertFalse(bob.lessonProgress.value.any { it.lessonId == "old" })

        guest.switchAccount("alice"); guest.switchAccount(null)
        assertEquals(listOf("old"), guest.lessonProgress.value.map { it.lessonId })
    }
}
