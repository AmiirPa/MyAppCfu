package ir.konkur.planner.data

import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject

/**
 * I8 (audit 2026-12-26): a stored settings value that no longer decodes (an update changed a field's type, a value out of
 * range) used to fall back to the defaults as a whole, so the student's notification and alarm settings — and even
 * «onboarding done» — silently reset. This decoder keeps every field that still decodes and drops only the broken ones,
 * which then take their own default. Every field of the planner's settings classes has a default, so an object with
 * fewer keys always decodes.
 */
object TolerantJson {
    data class Result<T>(val value: T?, val droppedKeys: List<String>, val repaired: Boolean)

    fun <T> decode(json: Json, serializer: KSerializer<T>, raw: String): Result<T> {
        try {
            return Result(json.decodeFromString(serializer, raw), emptyList(), repaired = false)
        } catch (_: Exception) { }
        val obj: JsonObject = try { json.parseToJsonElement(raw).jsonObject } catch (_: Exception) {
            return Result(null, emptyList(), repaired = false)
        }
        // field by field: a key whose value fails on its own (all other fields at their defaults) is dropped
        val dropped = mutableListOf<String>()
        val kept = LinkedHashMap<String, kotlinx.serialization.json.JsonElement>()
        for ((k, v) in obj) {
            val ok = try { json.decodeFromJsonElement(serializer, JsonObject(mapOf(k to v))); true } catch (_: Exception) { false }
            if (ok) kept[k] = v else dropped += k
        }
        val value = try { json.decodeFromJsonElement(serializer, JsonObject(kept)) } catch (_: Exception) {
            // two fields that only fail together: fall back to the defaults (the raw value is still backed up by the caller)
            try { json.decodeFromJsonElement(serializer, JsonObject(emptyMap())) } catch (_: Exception) { null }
        }
        return Result(value, dropped, repaired = value != null)
    }
}
