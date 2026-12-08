package ir.konkur.planner.notify

import org.junit.Assert.*
import org.junit.Test

/** v7: every block notification (before / start / running / end / snooze) and the status notification share ONE id,
 *  so the shade can never hold two app notifications of the study chain at once; secondary posts (summaries, quotes,
 *  reports, wake / bed) go to the same id and never cover a block alert. */
class OneChainTest {
    @Test fun oneIdPerChain() {
        val ids = (1L..500L).map { BlockNotifs.CHAIN_ID }.toSet()
        assertEquals(setOf(BlockNotifs.CHAIN_ID), ids)
        assertEquals(BlockNotifs.CHAIN_ID, Notifications.ID_ONGOING)
        assertEquals(BlockNotifs.CHAIN_ID, PauseNotif.ID)
    }

    @Test fun secondaryNeverCoversABlockAlert() {
        val chain = BlockNotifs.CHAIN_ID
        for (t in listOf("before", "study", "ongoing", "end", "pause"))
            assertFalse("summary over $t", OnePolicy.mayReplace(7100, chain, t, NotifCard.Kind.INFO))
        assertTrue("summary when nothing is shown", OnePolicy.mayReplace(7100, chain, null, NotifCard.Kind.INFO))
        assertTrue("summary over a finished info", OnePolicy.mayReplace(7200, chain, "review", NotifCard.Kind.INFO))
        assertFalse("bedtime never covers an unanswered end question", OnePolicy.mayReplace(7701, chain, "end", NotifCard.Kind.BED))
        assertTrue("wake replaces yesterday's info", OnePolicy.mayReplace(7700, chain, "review", NotifCard.Kind.WAKE))
        for (t in listOf(null, "before", "study", "ongoing", "end", "pause", "review"))
            assertTrue("the chain itself always updates", OnePolicy.mayReplace(chain, chain, t, NotifCard.Kind.RUNNING))
    }

    /** the running card's signature does not change while time passes inside one 5 % step → no re-post per second/minute */
    @Test fun runningSignatureIsStableBetweenSteps() {
        val end = 1_800_000_000_000L
        val a = NotifTexts.running("عربی", "درسنامه", null, "arabic", 0.401f, end)
        val b = NotifTexts.running("عربی", "درسنامه", null, "arabic", 0.449f, end)
        assertEquals(a.signature(), b.signature())
        assertNotEquals(a.signature(), NotifTexts.running("عربی", "تست", null, "arabic", 0.449f, end).signature())
    }
}
