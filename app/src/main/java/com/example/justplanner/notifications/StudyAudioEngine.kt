package com.example.justplanner.notifications

import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

object StudyAudioEngine {
    private fun isPhoneQuiet(context: Context): Boolean = runCatching {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        val ringerQuiet = audio != null && audio.ringerMode != AudioManager.RINGER_MODE_NORMAL
        val dnd = nm != null && nm.currentInterruptionFilter > NotificationManager.INTERRUPTION_FILTER_ALL
        ringerQuiet || dnd
    }.getOrDefault(false)

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /**
     * Plays a pleasant, warm harmonic bell chord for Study Start (uplifting C5 -> E5 -> G5 arpeggio)
     * or a calm, relaxing descending chime for Break Start (A4 -> F4 -> C4).
     * Runs strictly off the Main Thread with adjustable volume level 1..10.
     */
    fun playChime(isBreakSound: Boolean, volumeLevel: Int, context: Context? = null) {
        // Respect the phone: no chime in silent / vibrate mode or when Do Not Disturb is on.
        if (context != null && isPhoneQuiet(context)) return
        val clampedVol = (volumeLevel.coerceIn(1, 10) / 10f) * 0.72f
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val notes = if (isBreakSound) {
                    // Calm soothing break chime (soft descending warm triad)
                    doubleArrayOf(587.33, 493.88, 392.00)
                } else {
                    // Uplifting clear study start bell (warm ascending triad)
                    doubleArrayOf(523.25, 659.25, 783.99)
                }
                val noteSamples = (sampleRate * 0.28).toInt()
                val tailSamples = (sampleRate * 0.35).toInt()
                val totalSamples = noteSamples * notes.size + tailSamples
                val pcm = ShortArray(totalSamples)

                for (nIdx in notes.indices) {
                    val freq = notes[nIdx]
                    val startOffset = nIdx * noteSamples
                    val dur = noteSamples + tailSamples
                    for (i in 0 until dur) {
                        val pos = startOffset + i
                        if (pos >= totalSamples) break
                        val t = i.toDouble() / sampleRate
                        val attack = (i / (sampleRate * 0.015)).coerceAtMost(1.0)
                        val decay = exp(-t * 4.8)
                        val fundamental = sin(2.0 * PI * freq * t)
                        val softOvertone = 0.28 * sin(2.0 * PI * freq * 2.0 * t)
                        val sample = (fundamental + softOvertone) * attack * decay * clampedVol * 18000.0
                        val mixed = (pcm[pos].toDouble() + sample).coerceIn(-32000.0, 32000.0)
                        pcm[pos] = mixed.toInt().toShort()
                    }
                }

                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(pcm.size * 2)

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                // delay() instead of Thread.sleep(): suspends without blocking a Default-dispatcher thread.
                delay((totalSamples * 1000L / sampleRate) + 120L)
                track.stop()
                track.release()
            }
        }
    }
}
