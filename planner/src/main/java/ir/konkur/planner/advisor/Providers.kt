package ir.konkur.planner.advisor

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import ir.konkur.engine.AdvisorContext
import ir.konkur.engine.AdvisorPrompt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.*
import java.net.HttpURLConnection
import java.net.URL
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/** Online advisor presets. "openai" style = /chat/completions; anthropic and gemini have their own request shapes. */
data class Provider(val id: String, val fa: String, val endpoint: String, val models: List<String>, val style: String = "openai", val keyHint: String = "")

object Providers {
    val ALL = listOf(
        // v9 (audit: outdated model names): current model ids
        Provider("openai", "OpenAI", "https://api.openai.com/v1/chat/completions", listOf("gpt-5-mini", "gpt-5", "gpt-4.1-mini", "gpt-4.1"), keyHint = "sk-…"),
        Provider("anthropic", "Anthropic", "https://api.anthropic.com/v1/messages", listOf("claude-haiku-4-5", "claude-sonnet-4-5"), "anthropic", "sk-ant-…"),
        Provider("gemini", "Google Gemini", "https://generativelanguage.googleapis.com/v1beta/models", listOf("gemini-3.8-flash", "gemini-3.5-flash-lite", "gemini-4-hydrogen"), "gemini", "AIza…"),
        Provider("openrouter", "OpenRouter", "https://openrouter.ai/api/v1/chat/completions", listOf("openai/gpt-4o-mini", "anthropic/claude-haiku-4.5", "google/gemini-3.5-flash-lite", "deepseek/deepseek-chat"), keyHint = "sk-or-…"),
        Provider("deepseek", "DeepSeek", "https://api.deepseek.com/chat/completions", listOf("deepseek-chat", "deepseek-reasoner")),
        Provider("groq", "Groq", "https://api.groq.com/openai/v1/chat/completions", listOf("llama-3.3-70b-versatile", "llama-3.1-8b-instant")),
        Provider("mistral", "Mistral", "https://api.mistral.ai/v1/chat/completions", listOf("mistral-small-latest", "mistral-large-latest")),
        Provider("xai", "xAI Grok", "https://api.x.ai/v1/chat/completions", listOf("grok-2-latest", "grok-beta")),
        Provider("custom", "سازگار با OpenAI (دلخواه)", "", listOf())
    )
    fun of(id: String?) = ALL.firstOrNull { it.id == id } ?: ALL[0]

    /**
     * v58.1: OpenRouter ids that no longer answer (checked against openrouter.ai/api/v1/models on 2026-12-09:
     * Google shut Gemini 2.0 Flash, and claude-3.5-haiku is gone from the list) → the current id of the same kind, so a
     * model saved by an older version keeps working without the student changing anything.
     */
    private val RETIRED = mapOf(
        "google/gemini-2.0-flash-001" to "google/gemini-3.5-flash-lite",
        "anthropic/claude-3.5-haiku" to "anthropic/claude-haiku-4.5"
    )
    fun currentModel(model: String): String = RETIRED[model.trim()] ?: model
}

/** API key in an AES-GCM blob whose key lives in the Android Keystore (never exported, never in backups). */
/**
 * M7 (audit 2026-12-26): the network config allows cleartext to LAN hosts (*.local, *.lan, home.arpa) for a self-hosted
 * advisor, so a student's own API key could travel unencrypted. The settings screens show [WARNING] under the address
 * field whenever it starts with http://.
 */
object EndpointSecurity {
    const val WARNING = "هشدار: این آدرس با http:// شروع می‌شود؛ کلیدت بدون رمزگذاری فرستاده می‌شود و هر کسی در همان شبکه می‌تواند آن را ببیند. اگر می‌شود از https:// استفاده کن."

    fun isCleartext(endpoint: String): Boolean = endpoint.trim().startsWith("http://", ignoreCase = true)
}

object SecureStore {
    private const val ALIAS = "konkur_llm_key"
    private fun sp(ctx: Context) = ctx.getSharedPreferences(ir.konkur.planner.PlannerNs.sp("secure"), Context.MODE_PRIVATE)
    private fun key(): SecretKey {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (ks.getEntry(ALIAS, null) as? KeyStore.SecretKeyEntry)?.let { return it.secretKey }
        val g = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        g.init(KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build())
        return g.generateKey()
    }
    /** v9 (audit: errors swallowed, UI said «ذخیره شد»): true only when the encrypted key was written and reads back */
    fun put(ctx: Context, name: String, value: String): Boolean {
        if (value.isBlank()) return sp(ctx).edit().remove(name).commit()
        return runCatching {
            val c = Cipher.getInstance("AES/GCM/NoPadding"); c.init(Cipher.ENCRYPT_MODE, key())
            val blob = c.iv + c.doFinal(value.toByteArray())
            sp(ctx).edit().putString(name, Base64.encodeToString(blob, Base64.NO_WRAP)).commit() && get(ctx, name) == value
        }.getOrDefault(false)
    }
    fun get(ctx: Context, name: String): String = runCatching {
        val blob = Base64.decode(sp(ctx).getString(name, null) ?: return "", Base64.NO_WRAP)
        val c = Cipher.getInstance("AES/GCM/NoPadding"); c.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, blob, 0, 12))
        String(c.doFinal(blob, 12, blob.size - 12))
    }.getOrDefault("")
    fun keyFor(ctx: Context, provider: String) = get(ctx, "key:$provider")
    fun setKeyFor(ctx: Context, provider: String, v: String): Boolean = put(ctx, "key:$provider", v)
    /** the one read path of the key (every caller: settings, advisor, test button) */
    fun keyOf(ctx: Context, provider: String?): String = keyFor(ctx, Providers.of(provider).id)
}

/** One chat call in the provider's own shape; returns the reply text. */
object LlmClient {
    /** v9: the exact request of each provider (pure, unit-tested): url, JSON body, headers. Gemini's key goes in the
     *  x-goog-api-key header, never in the URL; Anthropic uses x-api-key + anthropic-version; OpenAI-style uses Bearer. */
    fun request(p: Provider, endpoint: String, model: String, key: String, prompt: String, maxTokens: Int = 900): Triple<String, String, Map<String, String>> =
        when (p.style) {
            "anthropic" -> Triple(endpoint, buildJsonObject {
                put("model", model); put("max_tokens", maxTokens)
                putJsonArray("messages") { addJsonObject { put("role", "user"); put("content", prompt) } }
            }.toString(), mapOf("x-api-key" to key, "anthropic-version" to "2023-06-01"))
            "gemini" -> Triple("${endpoint.trimEnd('/')}/$model:generateContent", buildJsonObject {
                putJsonArray("contents") { addJsonObject { put("role", "user"); putJsonArray("parts") { addJsonObject { put("text", prompt) } } } }
                putJsonObject("generationConfig") { put("maxOutputTokens", maxTokens) }
            }.toString(), mapOf("x-goog-api-key" to key))
            else -> Triple(endpoint, buildJsonObject {
                put("model", model)
                // reasoning models (gpt-5*, o*) accept only the default temperature
                if (!Regex("^(gpt-5|o[1-9])").containsMatchIn(model)) put("temperature", 0.4)
                putJsonArray("messages") { addJsonObject { put("role", "user"); put("content", prompt) } }
            }.toString(), if (key.isNotBlank()) mapOf("Authorization" to "Bearer $key") else emptyMap())
        }

    /** the reply text of each provider's response JSON (pure) */
    fun reply(p: Provider, o: JsonObject): String = when (p.style) {
        "anthropic" -> o["content"]!!.jsonArray.joinToString("") { it.jsonObject["text"]?.jsonPrimitive?.content.orEmpty() }
        "gemini" -> o["candidates"]!!.jsonArray[0].jsonObject["content"]!!.jsonObject["parts"]!!.jsonArray.joinToString("") { it.jsonObject["text"]?.jsonPrimitive?.content.orEmpty() }
        else -> o["choices"]!!.jsonArray[0].jsonObject["message"]!!.jsonObject["content"]!!.jsonPrimitive.content
    }

    suspend fun chat(p: Provider, endpoint: String, model: String, key: String, prompt: String, maxTokens: Int = 900): String = withContext(Dispatchers.IO) {
        val (url, body, headers) = request(p, endpoint, model, key, prompt, maxTokens)
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"; connectTimeout = 15000; readTimeout = 60000; doOutput = true
            setRequestProperty("Content-Type", "application/json"); headers.forEach { (k, v) -> setRequestProperty(k, v) }
        }
        try {
            conn.outputStream.use { it.write(body.toByteArray()) }
            if (conn.responseCode !in 200..299) error("HTTP ${conn.responseCode}")
            reply(p, Json.parseToJsonElement(conn.inputStream.bufferedReader().use { it.readText() }).jsonObject)
        } finally { conn.disconnect() }
    }

    suspend fun test(p: Provider, endpoint: String, model: String, key: String): Result<String> =
        runCatching { chat(p, endpoint, model, key, "فقط بنویس: سلام", 20).trim().take(60) }

    fun advisorPrompt(ctx: AdvisorContext) = AdvisorPrompt.build(ctx) +
        "\nپاسخ فارسی، کوتاه، امیدوارکننده و عملی بده؛ بدون پرانتز و بدون نام معلم یا مؤسسه."
}
