package com.example.calmpulse.model

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

/**
 * Process-wide source of the current [NoiseLevel].
 *
 * It lives outside of any screen, so the measurement can keep running while the app is in the background
 * (it is driven by `NoiseMonitorService`). The UI only observes [noiseLevel] and [isListening].
 */
object NoiseMonitor {
    private val soundMeter = SoundMeter()

    private val _noiseLevel = MutableStateFlow(NoiseLevel.CALM)
    val noiseLevel: StateFlow<NoiseLevel> = _noiseLevel.asStateFlow()

    private val _isListening = MutableStateFlow(false)

    /** True while the microphone is being measured. */
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _smoothedDb = MutableSharedFlow<Float>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    /** Every smoothed measurement (about 10 per second), used to react to lasting noise. A number in RAM only. */
    val smoothedDb: SharedFlow<Float> = _smoothedDb

    private var job: Job? = null

    /** Weight of the newest measurement (chunks come every ~100 ms, so ~0.5 s time constant). */
    private const val SMOOTHING = 0.2f

    /**
     * Starts measuring in [scope]. Does nothing when already running. Needs the `RECORD_AUDIO` permission.
     * [onFinished] is called when the measurement ends *by itself* (e.g. the microphone is unavailable) - not when
     * it is ended with [stop].
     */
    @Synchronized
    fun start(scope: CoroutineScope, onFinished: () -> Unit = {}) {
        if (job?.isActive == true) return

        val newJob = scope.launch {
            var endedByItself = false
            try {
                var previous: Float? = null
                soundMeter.measure()
                    // Microphone unavailable / no permission: end quietly instead of crashing.
                    .catch { }
                    .collect { db ->
                        // Exponential moving average - one loud click should not change the level.
                        val smoothed = previous?.let { it + SMOOTHING * (db - it) } ?: db
                        previous = smoothed
                        _smoothedDb.tryEmit(smoothed)
                        _noiseLevel.value = NoiseLevel.resolve(smoothed, _noiseLevel.value)
                    }
            } finally {
                // The measurement ended by itself (e.g. no microphone): reflect that. A newer job must not be touched.
                synchronized(this@NoiseMonitor) {
                    if (job === coroutineContext[Job]) {
                        job = null
                        _isListening.value = false
                        endedByItself = true
                    }
                }
                if (endedByItself) onFinished()
            }
        }
        job = newJob
        _isListening.value = true
    }

    /** Stops measuring and releases the microphone. The level goes back to the neutral [NoiseLevel.CALM]. */
    @Synchronized
    fun stop() {
        job?.cancel()
        job = null
        _isListening.value = false
        _noiseLevel.value = NoiseLevel.CALM
    }
}
