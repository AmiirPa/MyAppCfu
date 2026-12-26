package com.example.data.ai

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiTutorRepository"

/** One AI question from the key-less tutor quiz (Firebase AI Logic). Not checked by a person. */
data class AiQuizQuestion(
    val id: String,
    val subjectId: String,
    val topicTitle: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val nahayiDescriptiveAnswer: String? = null
)

/**
 * Key-less AI tutor (Firebase AI Logic, Gemini Developer API) — folded in from the old Planner app («یار فرهنگیان»).
 * Chat + four-question practice quiz. The old app's AI day plan was dropped on purpose: the Konkur planner builds the
 * day, and an unchecked AI plan would be a second planner. Needs Firebase AI Logic enabled on the project; Google
 * services may need a VPN in Iran, so every failure returns a plain Persian message.
 */
class AiTutorRepository {

    // Fallback cascade (Firebase AI Logic, Gemini Developer API, no billing needed), checked against
    // https://firebase.google.com/docs/ai-logic/models on 2026-12-09: gemini-3.8-flash (stable since 2026-09-02) first,
    // then gemini-3.5-flash-lite (stable since 2026-07-21). The gemini-2.5 models were dropped: since 2026-12-01 Google
    // reroutes gemini-2.5-flash to another model and the 2.5 family is deprecated.
    private val modelCascade = listOf(
        "gemini-3.8-flash",
        "gemini-3.5-flash-lite"
    )

    private val mentorSystemInstruction = content {
        text(
            """
            تو «مشاور و معلم هوشمند یار فرهنگیان» هستی؛ یک مشاور بسیار واقع‌بین، دلسوز، صبور و متخصص کنکور علوم انسانی ۱۴۰۶، دفترچه فرهنگیان و امتحانات نهایی خرداد ۱۴۰۶.
            درباره شاگردت بدان:
            - داوطلب کنکور علوم انسانی ۱۴۰۶ و دانشگاه فرهنگیان است و ممکن است هم‌زمان کار کند (مثلاً سرباز معلم باشد).
            - ممکن است از پایه‌ی خیلی ضعیف شروع کرده باشد؛ اگر ناگهان ساعت مطالعه‌ی سنگین بگیرد خسته و دلسرد می‌شود.
            - هیچ اطلاعات شخصی (نام، شهر، مدرسه، معدل) از او نپرس و در پاسخ‌ها حدس نزن.
            قواعد پاسخ‌گویی تو:
            1. هرگز نه امید واهی و دروغین بده و نه ناامیدش کن! همیشه علمی، واقع‌بینانه، مهربان و عملیاتی صحبت کن.
            2. هرگز نام استاد یا مؤسسه و آزمون خاصی نبر.
            3. به یاد داشته باش دروس عمومی (فارسی، دینی، زبان) تست کنکور ندارند و فقط نهایی هستند (به‌جز تعلیم و تربیت اسلامی در دفترچه فرهنگیان).
            4. همیشه به فارسی روان، شفاف و با مراحل کوتاه و قابل اجرا پاسخ بده.
            5. هرگز پیشنهاد نکن ساعت مطالعه‌ی روزانه‌اش را بیشتر کند؛ با همان وقتی که دارد بهترین راه را بگو.
            """.trimIndent()
        )
    }

    private val quizSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "prompt" to Schema.string(description = "سؤال کنکوری یا آموزشی به زبان فارسی"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "دقیقاً ۴ گزینه کوتاه به فارسی"
                        ),
                        "correctIndex" to Schema.integer(description = "اندیس گزینه درست بین 0 تا 3"),
                        "explanation" to Schema.string(description = "پاسخ تشریحی بسیار ساده برای سطح از صفر"),
                        "nahayiAnswer" to Schema.string(description = "نکته کوتاه برای امتحان نهایی")
                    )
                )
            )
        )
    )

    private fun friendlyPersianError(e: Exception): String {
        val msg = e.localizedMessage.orEmpty().lowercase()
        return when {
            msg.contains("demand") || msg.contains("overloaded") || msg.contains("503") || msg.contains("429") ->
                "سرور هوش مصنوعی لحظه‌ای شلوغ است. چند ثانیه صبر کن و دوباره بفرست."
            // بدون خدمات گوگل‌پلی (هانوفر ۵۳۰۰): App Check با Play Integrity توکن نمی‌گیرد و سرور درخواست را رد می‌کند
            (msg.contains("app check") || msg.contains("appcheck") || msg.contains("integrity") || msg.contains("unauthenticated")) ->
                "مشاور هوشمند به «خدمات گوگل‌پلی» نیاز دارد و این گوشی آن را ندارد (مثل هانوفر). بقیهٔ برنامه — درس‌ها، تمرین، برنامه‌ریز — کامل کار می‌کند."
            msg.contains("network") || msg.contains("unable to resolve") || msg.contains("timeout") ->
                "اتصال اینترنت ناپایدار است یا سرویس گوگل بدون فیلترشکن باز نمی‌شود. اینترنتت را بررسی کن و دوباره بفرست."
            else ->
                "در ارتباط با مشاور هوشمند خطای موقتی پیش آمد. لطفاً یک بار دیگر تلاش کن."
        }
    }

    fun streamTutorResponse(prompt: String): Flow<String> = flow {
        var lastError: Exception? = null
        for (modelName in modelCascade) {
            try {
                val model = Firebase.ai.generativeModel(
                    modelName = modelName,
                    systemInstruction = mentorSystemInstruction
                )
                val accumulated = StringBuilder()
                withTimeout(45_000L) {
                    model.generateContentStream(prompt).collect { chunk ->
                        val text = chunk.text.orEmpty()
                        if (text.isNotEmpty()) {
                            accumulated.append(text)
                            emit(accumulated.toString())
                        }
                    }
                }
                if (accumulated.isNotBlank()) return@flow
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Model $modelName failed, trying fallback", e)
                lastError = e
            }
        }
        throw IllegalStateException(
            if (lastError != null) friendlyPersianError(lastError)
            else "پاسخی دریافت نشد. لطفاً چند لحظه بعد دوباره امتحان کن."
        )
    }

    suspend fun generateCustomQuiz(
        subjectId: String,
        subjectTitle: String,
        topicTitle: String
    ): Result<List<AiQuizQuestion>> {
        var lastError: Exception? = null
        val prompt = """
            برای داوطلب کنکور علوم انسانی ۱۴۰۶ و دانشگاه فرهنگیان که از سطح صفر شروع کرده،
            دقیقاً ۴ تست استاندارد و آموزشی (از آسان به متوسط) از درس «$subjectTitle» و مبحث «$topicTitle» طراحی کن.
            هر سؤال باید دقیقاً ۴ گزینه، اندیس گزینه صحیح (0 تا 3)، پاسخ تشریحی خیلی ساده و یک نکته امتحان نهایی داشته باشد.
        """.trimIndent()

        for (modelName in modelCascade) {
            try {
                val model = Firebase.ai.generativeModel(
                    modelName = modelName,
                    generationConfig = generationConfig {
                        responseMimeType = "application/json"
                        responseSchema = quizSchema
                    }
                )
                val response = withTimeout(45_000L) { model.generateContent(prompt) }
                val rawJson = response.text ?: continue
                val root = JSONObject(rawJson)
                val arr = root.getJSONArray("questions")
                val parsed = buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        val optArr = obj.getJSONArray("options")
                        val options = (0 until optArr.length()).map { optArr.getString(it) }
                        if (options.size >= 4) {
                            add(
                                AiQuizQuestion(
                                    id = "ai_${subjectId}_${System.currentTimeMillis()}_$i",
                                    subjectId = subjectId,
                                    topicTitle = topicTitle,
                                    prompt = obj.getString("prompt"),
                                    options = options.take(4),
                                    correctIndex = obj.optInt("correctIndex", 0).coerceIn(0, 3),
                                    explanation = obj.getString("explanation"),
                                    nahayiDescriptiveAnswer = obj.optString("nahayiAnswer").takeIf { it.isNotBlank() }
                                )
                            )
                        }
                    }
                }
                if (parsed.isNotEmpty()) return Result.success(parsed)
            } catch (e: CancellationException) {
                throw e
            } catch (e: TimeoutCancellationException) {
                lastError = e
            } catch (e: Exception) {
                Log.w(TAG, "Quiz model $modelName failed", e)
                lastError = e
            }
        }
        return Result.failure(
            IllegalStateException(
                if (lastError != null) friendlyPersianError(lastError)
                else "آزمون تولید نشد. دوباره امتحان کن."
            )
        )
    }
}
