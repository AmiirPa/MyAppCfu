package com.example.justplanner.data

import android.util.Log
import com.example.justplanner.model.QuizQuestion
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

data class GeneratedTaskSuggestion(
    val title: String,
    val timeSlot: String,
    val subjectId: String,
    val category: String,
    val durationMinutes: Long
)

class AiTutorRepository {

    // Automatic fallback cascade: if primary model experiences high demand spikes, seamlessly falls back!
    private val modelCascade = listOf(
        "gemini-2.5-flash",
        "gemini-2.5-flash-lite",
        "gemini-3.8-flash"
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
            2. هرگز نام استاد یا موسسه و آزمون خاصی نبر.
            3. به یاد داشته باش دروس عمومی (فارسی، دینی، زبان) تست کنکور ندارند و فقط نهایی هستند (بجز تعلیم و تربیت اسلامی در دفترچه فرهنگیان).
            4. همیشه به فارسی روان، شفاف و با مراحل کوتاه و قابل اجرا پاسخ بده.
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

    private val scheduleSchema = Schema.obj(
        properties = mapOf(
            "tasks" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string(description = "عنوان دقیق همراه با پایه دهم یازدهم یا دوازدهم به فارسی"),
                        "timeSlot" to Schema.string(description = "بازه زمانی مثل ۱۷:۰۰ تا ۱۷:۴۵"),
                        "subjectId" to Schema.enumeration(
                            values = listOf(
                                "arabic_zero", "math_zero", "fonoon_zero", "farhangian_hoosh",
                                "psychology", "economics", "philosophy_logic", "sociology",
                                "history_geo", "nahayi_general"
                            )
                        ),
                        "category" to Schema.enumeration(
                            values = listOf("walk_review", "zero_bootcamp", "konkoor", "nahayi", "farhangian")
                        ),
                        "durationMinutes" to Schema.integer(description = "مدت دقیقه بین 25 تا 75")
                    )
                )
            )
        )
    )

    private fun friendlyPersianError(e: Exception): String {
        val msg = e.localizedMessage.orEmpty().lowercase()
        return when {
            msg.contains("demand") || msg.contains("overloaded") || msg.contains("503") || msg.contains("429") ->
                "سرور هوش مصنوعی لحظه‌ای شلوغ است. چند ثانیه صبر کن و دوباره پیام بده (از لینک‌های مستقیم مشاوره هم می‌توانی استفاده کنی)."
            msg.contains("network") || msg.contains("unable to resolve") || msg.contains("timeout") ->
                "اتصال اینترنت یا فیلترشکن ناپایدار است. لطفاً اینترنتت را چک کن و دوباره ارسال بزن."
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
    ): Result<List<QuizQuestion>> {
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
                                QuizQuestion(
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

    suspend fun generateAdaptiveDailyTasks(
        startHour: Int,
        levelLabel: String,
        locationLabel: String,
        summary: String
    ): Result<List<GeneratedTaskSuggestion>> {
        var lastError: Exception? = null
        val prompt = """
            یک برنامه مطالعاتی دقیق و متعادل ۴ پارتی برای امروز یک سرباز معلم کنکوری انسانی ۱۴۰۶ بساز.
            - سطح فعلی داوطلب: $levelLabel (اصلاً ساعت سنگین ناگهانی نگذار!)
            - موقعیت امروز: $locationLabel
            - ساعت شروع مطالعه: $startHour
            - وضعیت: $summary
            در عنوان هر پارت حتماً پایه (دهم / یازدهم / دوازدهم) را بنویس. تعادل بین درس سنگین و سبک را رعایت کن.
        """.trimIndent()

        for (modelName in modelCascade) {
            try {
                val model = Firebase.ai.generativeModel(
                    modelName = modelName,
                    generationConfig = generationConfig {
                        responseMimeType = "application/json"
                        responseSchema = scheduleSchema
                    }
                )
                val response = withTimeout(45_000L) { model.generateContent(prompt) }
                val rawJson = response.text ?: continue
                val root = JSONObject(rawJson)
                val arr = root.getJSONArray("tasks")
                val items = buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        add(
                            GeneratedTaskSuggestion(
                                title = obj.getString("title").take(120),
                                timeSlot = obj.getString("timeSlot").take(40),
                                subjectId = obj.getString("subjectId"),
                                category = obj.getString("category"),
                                durationMinutes = obj.optLong("durationMinutes", 40L).coerceIn(25L, 75L)
                            )
                        )
                    }
                }
                if (items.isNotEmpty()) return Result.success(items)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Schedule model $modelName failed", e)
                lastError = e
            }
        }
        return Result.failure(
            IllegalStateException(
                if (lastError != null) friendlyPersianError(lastError)
                else "برنامه تولید نشد. دوباره امتحان کن."
            )
        )
    }
}
