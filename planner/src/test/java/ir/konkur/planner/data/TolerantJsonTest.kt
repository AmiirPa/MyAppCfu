package ir.konkur.planner.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** I8: a settings value with one broken field keeps every other field instead of resetting to defaults. */
class TolerantJsonTest {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true; coerceInputValues = true }

    @Serializable data class Sample(val a: Int = 1, val b: String = "x", val c: List<Int> = emptyList(), val on: Boolean = true)

    @Test fun cleanValue_decodesUnchanged() {
        val r = TolerantJson.decode(json, Sample.serializer(), """{"a":5,"b":"y","c":[1],"on":false}""")
        assertEquals(Sample(5, "y", listOf(1), false), r.value)
        assertFalse(r.repaired); assertTrue(r.droppedKeys.isEmpty())
    }

    @Test fun oneBrokenField_onlyThatFieldTakesItsDefault() {
        val r = TolerantJson.decode(json, Sample.serializer(), """{"a":5,"b":{"old":"shape"},"c":[1,2],"on":false}""")
        assertEquals(Sample(5, "x", listOf(1, 2), false), r.value)
        assertTrue(r.repaired); assertEquals(listOf("b"), r.droppedKeys)
    }

    @Test fun unknownKeys_areIgnored() {
        val r = TolerantJson.decode(json, Sample.serializer(), """{"a":7,"gone":123}""")
        assertEquals(Sample(a = 7), r.value)
    }

    @Test fun notJson_returnsNull() {
        val r = TolerantJson.decode(json, Sample.serializer(), "not json at all")
        assertNull(r.value); assertFalse(r.repaired)
    }

    @Test fun realAppPrefs_keepNotificationChoice_whenAnotherFieldBreaks() {
        val saved = AppPrefs().copy(notificationsEnabled = false)
        val obj = json.parseToJsonElement(json.encodeToString(AppPrefs.serializer(), saved)).jsonObject
        // an update changed «theme» to an object: the old string no longer decodes
        val broken = JsonObject(obj + ("theme" to JsonObject(mapOf("mode" to JsonPrimitive("dark"))))).toString()
        val r = TolerantJson.decode(json, AppPrefs.serializer(), broken)
        assertEquals(false, r.value?.notificationsEnabled)
        assertEquals(AppPrefs().theme, r.value?.theme)
        assertEquals(listOf("theme"), r.droppedKeys)
    }
}
