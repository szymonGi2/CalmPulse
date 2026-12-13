package com.example.calmpulse.model

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlin.math.log10
import kotlin.math.sqrt

/**
 * Measures the loudness of the surroundings in dB. It only *listens*: the microphone is read in short chunks,
 * the level of each chunk is computed and the samples are immediately overwritten by the next chunk.
 * Audio is never recorded, written to disk, stored or sent anywhere (ADR-001).
 */
class SoundMeter {

    /**
     * Cold flow of the current noise level in dB (approximate SPL, see [CALIBRATION_OFFSET_DB]), emitted about
     * every [CHUNK_MS] ms. Listening starts when the flow is collected and stops (the microphone is released)
     * when the collector is cancelled.
     *
     * The caller must hold the `RECORD_AUDIO` permission; without it the flow fails with a
     * [SecurityException] / [IllegalStateException].
     */
    @SuppressLint("MissingPermission") // permission is requested by the UI layer before collecting
    fun measure(): Flow<Float> = flow {
        val minBuffer = AudioRecord.getMinBufferSize(SAMPLE_RATE, CHANNEL_CONFIG, AUDIO_FORMAT)
        check(minBuffer > 0) { "Microphone is not available" }

        val chunkSamples = SAMPLE_RATE * CHUNK_MS / 1000
        val recorder = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            SAMPLE_RATE,
            CHANNEL_CONFIG,
            AUDIO_FORMAT,
            maxOf(minBuffer, chunkSamples * BYTES_PER_SAMPLE * 2)
        )

        try {
            check(recorder.state == AudioRecord.STATE_INITIALIZED) { "Microphone could not be initialized" }
            recorder.startRecording()

            // One small buffer, reused for every chunk - lives only in RAM.
            val buffer = ShortArray(chunkSamples)
            while (true) {
                currentCoroutineContext().ensureActive()
                val read = recorder.read(buffer, 0, buffer.size)
                if (read > 0) emit(computeDb(buffer, read))
            }
        } finally {
            recorder.release()
        }
    }.flowOn(Dispatchers.IO)

    companion object {
        /**
         * RMS of the first [count] samples converted to dB: dBFS (<= 0) shifted by [CALIBRATION_OFFSET_DB] to
         * approximate dB SPL, limited to [MIN_DB]..[MAX_DB]. An empty chunk gives [MIN_DB].
         */
        internal fun computeDb(samples: ShortArray, count: Int): Float {
            val n = count.coerceIn(0, samples.size)
            if (n == 0) return MIN_DB
            var sumSquares = 0.0
            for (i in 0 until n) {
                val s = samples[i].toDouble()
                sumSquares += s * s
            }
            val rms = sqrt(sumSquares / n).coerceAtLeast(1.0) // avoid log10(0)
            val dbFs = 20.0 * log10(rms / FULL_SCALE)
            return (dbFs + CALIBRATION_OFFSET_DB).toFloat().coerceIn(MIN_DB, MAX_DB)
        }

        private const val SAMPLE_RATE = 44_100
        private const val CHANNEL_CONFIG = AudioFormat.CHANNEL_IN_MONO
        private const val AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT
        private const val BYTES_PER_SAMPLE = 2
        private const val CHUNK_MS = 100
        private const val FULL_SCALE = 32_768.0

        /**
         * Shift from dBFS to approximate dB SPL. Phone microphones differ a lot (and apply gain control),
         * so this value is only a starting point and has to be calibrated against a reference sound meter.
         */
        const val CALIBRATION_OFFSET_DB = 90f

        internal const val MIN_DB = 0f
        internal const val MAX_DB = 120f
    }
}
