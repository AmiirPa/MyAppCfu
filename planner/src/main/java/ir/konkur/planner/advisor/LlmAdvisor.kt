package ir.konkur.planner.advisor

import ir.konkur.engine.*

/**
 * Optional online advisor. v9 (audit): one path for every provider — [LlmClient.chat] builds the provider's own
 * request (OpenAI-style, Anthropic, Gemini) with the key read from [SecureStore] by the caller.
 * Falls back to the rule-based advisor on any error.
 */
class LlmAdvisor(private val provider: Provider, private val endpoint: String, private val model: String, private val apiKey: String) : Advisor {
    override val id = "llm"

    override suspend fun advise(ctx: AdvisorContext): List<Advice> {
        val content = LlmClient.chat(provider, endpoint.ifBlank { provider.endpoint }, model, apiKey, LlmClient.advisorPrompt(ctx))
        return parse(content)
    }

    companion object {
        fun parse(content: String): List<Advice> = content.lines().map { it.trim().trimStart('-', '*', '·', ' ') }.filter { it.length > 3 }.take(8).map { line ->
            val t = line.substringBefore(':', "").substringBefore('：', "")
            if (t.isNotBlank() && t.length < 60) Advice(AdviceKind.TIP, t.trim(), line.substringAfter(':').trim())
            else Advice(AdviceKind.TIP, "مشاور آنلاین", line)
        }
    }
}
