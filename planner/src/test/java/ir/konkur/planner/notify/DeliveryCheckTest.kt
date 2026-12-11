package ir.konkur.planner.notify

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DeliveryCheckTest {
    @Test fun asksOnlyForWhatIsMissingAndOnlyOnce() {
        val bad = DeliveryCheck.State(notifications = true, exact = false, battery = false, samsung = true)
        assertEquals(listOf("exact", "battery"), DeliveryCheck.needs(bad))
        assertEquals(emptyList<String>(), DeliveryCheck.needs(bad.copy(exact = true, battery = true)))
        assertTrue(DeliveryCheck.shouldPrompt(listOf("exact", "battery"), null))
        assertFalse(DeliveryCheck.shouldPrompt(listOf("exact", "battery"), "battery,exact"))
        assertTrue(DeliveryCheck.shouldPrompt(listOf("battery"), "exact"))
        assertFalse(DeliveryCheck.shouldPrompt(emptyList(), null))
    }
}
