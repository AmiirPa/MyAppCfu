package com.example.justplanner.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.justplanner.data.AiTutorRepository
import com.example.justplanner.model.TutorMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val TAG = "AiTutorViewModel"

sealed interface TutorStreamState {
    data object Idle : TutorStreamState
    data object Loading : TutorStreamState
    data class Streaming(val partialText: String) : TutorStreamState
    data class Error(val message: String) : TutorStreamState
}

class AiTutorViewModel(
    private val aiTutorRepository: AiTutorRepository
) : ViewModel() {

    private val _messages = MutableStateFlow(
        listOf(
            TutorMessage(
                id = "welcome_mentor",
                text = "سلام رفیق پرتلاش و معلم آینده ۱۴۰۶! 👋\n\nاصلاً نگران پایه ضعیف یا کنکورهای قبلی نباش. خیلی‌ها با شروع اصولی از صفر و ۳ دور مرور منظم به دانشگاه فرهنگیان رسیده‌اند؛ تو هم می‌توانی، قدم‌به‌قدم.\n\nهر درسی برات سخته (از ۱۴ صیغه عربی و کسر و معادله ریاضی گرفته تا عروض و آرایه و گرامر زبان) همین‌جا بپرس تا مثل کلاس خصوصی، قدم‌به‌قدم و خیلی ساده با هم یاد بگیریم.",
                fromUser = false
            )
        )
    )
    val messages: StateFlow<List<TutorMessage>> = _messages.asStateFlow()

    private val _streamState = MutableStateFlow<TutorStreamState>(TutorStreamState.Idle)
    val streamState: StateFlow<TutorStreamState> = _streamState.asStateFlow()

    fun sendMessage(userText: String) {
        val cleaned = userText.trim()
        if (cleaned.isEmpty() || _streamState.value is TutorStreamState.Loading || _streamState.value is TutorStreamState.Streaming) {
            return
        }

        val userMsg = TutorMessage(
            id = "u_${System.currentTimeMillis()}",
            text = cleaned,
            fromUser = true
        )
        _messages.value = _messages.value + userMsg
        _streamState.value = TutorStreamState.Loading

        viewModelScope.launch {
            var latestText = ""
            try {
                aiTutorRepository.streamTutorResponse(cleaned).collect { accumulated ->
                    latestText = accumulated
                    _streamState.value = TutorStreamState.Streaming(accumulated)
                }
                if (latestText.isNotBlank()) {
                    _messages.value = _messages.value + TutorMessage(
                        id = "ai_${System.currentTimeMillis()}",
                        text = latestText,
                        fromUser = false
                    )
                    _streamState.value = TutorStreamState.Idle
                } else {
                    _streamState.value = TutorStreamState.Error("پاسخی دریافت نشد. دوباره تلاش کنید.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Tutor response timed out", e)
                _streamState.value = TutorStreamState.Error(
                    "پاسخ‌دهی بیش از ۶۰ ثانیه طول کشید. لطفاً اتصال اینترنت را بررسی کرده و دوباره بفرستید."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Tutor response failed", e)
                _streamState.value = TutorStreamState.Error(
                    e.localizedMessage ?: "خطا در ارتباط با معلم هوشمند. لطفاً دوباره امتحان کنید."
                )
            }
        }
    }

    fun dismissError() {
        if (_streamState.value is TutorStreamState.Error) {
            _streamState.value = TutorStreamState.Idle
        }
    }
}
