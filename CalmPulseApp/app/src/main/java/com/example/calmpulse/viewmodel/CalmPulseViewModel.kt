package com.example.calmpulse.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.calmpulse.model.NoiseLevel
import com.example.calmpulse.model.NoiseMonitor
import com.example.calmpulse.service.NoiseMonitorService
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

data class CalmPulseUiState(
    val noiseLevel: NoiseLevel = NoiseLevel.CALM,
    /** True while the microphone is being measured (the mute button shows the "unmuted" icon). */
    val isListening: Boolean = false,
    /** Keep measuring the noise after the app leaves the screen (Foreground Service with a silent notification). */
    val runInBackground: Boolean = true,

    var isBreathing: Boolean = false,

    var inhaleDuration: Int = 4,
    var breatheOutDuration: Int = 4,
    var waitDuration: Int = 4,

    var secondsLeft: Int = 3,
    var isFinishedCounting: Boolean = false,

    var circleString: String = "Guided Breathing",
)

class CalmPulseViewModel(application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(CalmPulseUiState())
    val uiState: StateFlow<CalmPulseUiState> = _uiState.asStateFlow()

    init {
        // The measurement itself is done by NoiseMonitorService; the screen only observes the level and state.
        viewModelScope.launch {
            NoiseMonitor.noiseLevel.collect { level -> _uiState.update { it.copy(noiseLevel = level) } }
        }
        viewModelScope.launch {
            NoiseMonitor.isListening.collect { listening -> _uiState.update { it.copy(isListening = listening) } }
        }
    }

    /** Starts listening. The caller must already hold the `RECORD_AUDIO` permission and be visible to the user. */
    fun startListening() {
        NoiseMonitorService.start(getApplication())
    }

    /** Stops listening and releases the microphone. */
    fun stopListening() {
        NoiseMonitorService.stop(getApplication())
        // Do not wait for the service shutdown to update the UI.
        NoiseMonitor.stop()
    }

    fun setRunInBackground(enabled: Boolean) {
        _uiState.update { it.copy(runInBackground = enabled) }
    }

    private var timerJob: Job? = null

    fun startBreathing(startSeconds: Int = 3){
        _uiState.value.isBreathing = true
        timerJob?.cancel()

        if (_uiState.value.isBreathing){
            timerJob = viewModelScope.launch {
                for (time in startSeconds downTo 1){
                    _uiState.update { it.copy(secondsLeft = time, isFinishedCounting = false, circleString = time.toString()) }
                    delay(1000.milliseconds)
                }

                _uiState.update { it.copy(secondsLeft = 0, isFinishedCounting = true, circleString = "0") }
            }

            if (_uiState.value.isFinishedCounting){

                for (i in 1..4){
                    timerJob?.cancel()
                    timerJob = viewModelScope.launch {
                        for (time in _uiState.value.breatheOutDuration downTo 1){
                            _uiState.update { it.copy(breatheOutDuration = time, circleString = "Breathe in... ${_uiState.value.breatheOutDuration}") }
                        }

                        _uiState.update { it.copy(breatheOutDuration = 4) }
                    }

                    timerJob?.cancel()
                    timerJob = viewModelScope.launch {
                        for (time in _uiState.value.breatheOutDuration downTo 1){
                            _uiState.update { it.copy(breatheOutDuration = time, circleString = "Hold... ${_uiState.value.breatheOutDuration}") }
                        }
                        _uiState.update { it.copy(breatheOutDuration = 4) }
                    }

                    timerJob?.cancel()
                    timerJob = viewModelScope.launch {
                        for (time in _uiState.value.breatheOutDuration downTo 1){
                            _uiState.update { it.copy(breatheOutDuration = time, circleString = "Breathe out... ${_uiState.value.breatheOutDuration}") }
                        }
                        _uiState.update { it.copy(breatheOutDuration = 4) }
                    }
                }

                _uiState.update { it.copy(isBreathing = false, breatheOutDuration = 4, circleString = "Guided Breathing") }
            }
        }

        _uiState.value.isBreathing = false
    }

    fun stopBreathing(){

    }
}
