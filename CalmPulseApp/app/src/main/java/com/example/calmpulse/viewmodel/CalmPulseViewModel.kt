package com.example.calmpulse.viewmodel

import android.app.Application
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.annotation.RequiresApi
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.calmpulse.R
import com.example.calmpulse.model.BreathingText
import com.example.calmpulse.model.CalmingMessage
import com.example.calmpulse.model.QuietPlaces
import com.example.calmpulse.model.calmingMessages
import com.example.calmpulse.model.NoiseLevel
import com.example.calmpulse.model.NoiseMonitor
import com.example.calmpulse.model.Sensitivity
import com.example.calmpulse.model.SensitivityStore
import com.example.calmpulse.model.SoothingOption
import com.example.calmpulse.model.mapsGeoUri
import com.example.calmpulse.model.mapsWebUrl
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
    /** How early the app warns about noise; chosen on the main screen and remembered. */
    val sensitivity: Sensitivity = Sensitivity.DEFAULT,

    var isBreathing: Boolean = false,

    var inhaleDuration: Int = 4,
    var breatheOutDuration: Int = 4,
    var waitDuration: Int = 4,

    var secondsLeft: Int = 3,
    var isFinishedCounting: Boolean = false,

    var circleText: BreathingText = BreathingText.Idle,

    /** Target size of the breathing circles: 0 = small (lungs empty), 1 = large (lungs full). The UI animates to it. */
    val breathScale: Float = 0f,
    /** How long the circles take to reach [breathScale] (milliseconds). */
    val breathAnimMs: Int = 600,

    /** The calming text (title + line under it) at the top of the quiet mode screen. */
    val calmingMessage: CalmingMessage = calmingMessages.first(),

    /** The option chosen in the selector on the quiet mode screen. */
    val selectedSoothing: SoothingOption = SoothingOption.RAIN,
    /** True while the selected option is running (e.g. the phone is gently vibrating). */
    val isSoothingPlaying: Boolean = false,
)

class CalmPulseViewModel(application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(CalmPulseUiState())
    val uiState: StateFlow<CalmPulseUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            SensitivityStore.sensitivity(getApplication()).collect { chosen -> _uiState.update { it.copy(sensitivity = chosen) } }
        }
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

    /** Saves the choice; the screen and the background service pick it up from the store. */
    fun setSensitivity(sensitivity: Sensitivity) {
        viewModelScope.launch { SensitivityStore.set(getApplication(), sensitivity) }
    }

    fun setRunInBackground(enabled: Boolean) {
        _uiState.update { it.copy(runInBackground = enabled) }
    }

    private var breathingJob: Job? = null

    private companion object {
        const val FINISH_MESSAGE_MS = 3_000L
        const val GOOGLE_MAPS_PACKAGE = "com.google.android.apps.maps"

        // Vibration pattern, repeated until stopped: wait 0 ms, vibrate 700 ms at a low strength (60 of 255),
        // pause 300 ms. The short pause keeps it feeling continuous (a long pause felt like "it vibrated once").
        val PULSE_TIMINGS_MS = longArrayOf(0, 700, 300)
        val PULSE_AMPLITUDES = intArrayOf(0, 60, 0)
        const val REPEAT_FROM_START = 0
    }

    /**
     * Guided breathing: a [startSeconds] countdown (3, 2, 1), then [cycles] times: breathe in -> hold -> breathe out.
     * Everything runs in ONE coroutine, one step after another, so each phase really waits for the previous one.
     */
    fun startBreathing(startSeconds: Int = 3, cycles: Int = 4) {
        breathingJob?.cancel() // a second tap restarts the exercise instead of running two at once
        breathingJob = viewModelScope.launch {
            _uiState.update { it.copy(isBreathing = true, isFinishedCounting = false) }

            for (time in startSeconds downTo 1) {
                _uiState.update { it.copy(secondsLeft = time, circleText = BreathingText.Countdown(time)) }
                delay(1000.milliseconds)
            }
            _uiState.update { it.copy(secondsLeft = 0, isFinishedCounting = true) }

            val state = _uiState.value
            repeat(cycles) {
                showPhase(R.string.breathing_in, state.inhaleDuration, breathScale = 1f)
                showPhase(R.string.breathing_hold, state.waitDuration, breathScale = 1f)
                showPhase(R.string.breathing_out, state.breatheOutDuration, breathScale = 0f)
                showPhase(R.string.breathing_hold, state.waitDuration, breathScale = 0f)
            }

            // Finished: a short, calm confirmation for 3 s (the Start button is available again), then back to the idle text.
            _uiState.update { it.copy(isBreathing = false, circleText = BreathingText.Done) }
            delay(FINISH_MESSAGE_MS.milliseconds)
            resetBreathing()
        }
    }

    /**
     * Shows "[label]... 4s", "[label]... 3s" ... for [seconds] seconds in the circle ([label] is a string resource). At the start of the phase the
     * circles are told to move to [breathScale]; they take the whole phase to get there (a hold keeps the size).
     */
    private suspend fun showPhase(@StringRes label: Int, seconds: Int, breathScale: Float) {
        _uiState.update { it.copy(breathScale = breathScale, breathAnimMs = seconds * 1000) }
        for (time in seconds downTo 1) {
            _uiState.update { it.copy(circleText = BreathingText.Phase(label, time)) }
            delay(1000.milliseconds)
        }
    }

    fun stopBreathing() {
        breathingJob?.cancel()
        resetBreathing()
    }

    private fun resetBreathing() {
        _uiState.update {
            it.copy(isBreathing = false, secondsLeft = 3, isFinishedCounting = false, circleText = BreathingText.Idle,
                breathScale = 0f, breathAnimMs = 600)
        }
    }

    private var calmingMessageIndex = 0

    /** Switches to the next calming text (called when the user leaves the quiet mode screen, so the next visit differs). */
    fun nextCalmingMessage() {
        calmingMessageIndex = (calmingMessageIndex + 1) % calmingMessages.size
        _uiState.update { it.copy(calmingMessage = calmingMessages[calmingMessageIndex]) }
    }

    // --- Soothing options: gentle vibration and rain sounds ---

    private val vibrator: Vibrator? by lazy {
        val app = getApplication<Application>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            app.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            app.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    /** Chooses an option. If another one is running, it is stopped first. */
    fun selectSoothing(option: SoothingOption) {
        if (option == _uiState.value.selectedSoothing) return
        stopSoothing()
        _uiState.update { it.copy(selectedSoothing = option) }
    }

    /** The Start / Stop button: starts the selected option, or stops it when it is already running. */
    fun toggleSoothing() {
        if (_uiState.value.isSoothingPlaying) stopSoothing() else startSoothing()
    }

    fun startSoothing() {
        val started = when (_uiState.value.selectedSoothing) {
            SoothingOption.VIBRATION -> startVibration()
            SoothingOption.RAIN -> startRain()
        }
        _uiState.update { it.copy(isSoothingPlaying = started) }
    }

    fun stopSoothing() {
        stopVibration()
        stopRain()
        _uiState.update { it.copy(isSoothingPlaying = false) }
    }

    /**
     * Soft, steady pulsing (0.7 s on, 0.3 s off) that repeats until [stopVibration]. Returns false without a motor.
     *
     * The vibration must declare WHY it vibrates (its usage). Without it Android treats it as "unknown" and many
     * phones silently drop it (dumpsys showed `ignored_for_settings`). The user starts it on purpose with a button,
     * so it is an "alarm"-class vibration: it is not blocked by Do Not Disturb or the touch feedback setting.
     */
    @Suppress("DEPRECATION")
    private fun startVibration(): Boolean {
        val v = vibrator?.takeIf { it.hasVibrator() } ?: return false
        val audioAttributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build()
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ->
                v.vibrate(pulseEffect(v), VibrationAttributes.createForUsage(VibrationAttributes.USAGE_ALARM))
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O ->
                v.vibrate(pulseEffect(v), audioAttributes)
            else ->
                v.vibrate(PULSE_TIMINGS_MS, REPEAT_FROM_START, audioAttributes)
        }
        return true
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun pulseEffect(v: Vibrator): VibrationEffect =
        if (v.hasAmplitudeControl()) {
            VibrationEffect.createWaveform(PULSE_TIMINGS_MS, PULSE_AMPLITUDES, REPEAT_FROM_START)
        } else {
            VibrationEffect.createWaveform(PULSE_TIMINGS_MS, REPEAT_FROM_START)
        }

    private fun stopVibration() {
        vibrator?.cancel()
    }

    private var rainPlayer: MediaPlayer? = null

    /** Plays res/raw/rain_sound.mp3 in a loop (offline, from the app itself). Returns false if it cannot be played. */
    private fun startRain(): Boolean {
        stopRain()
        val player = MediaPlayer.create(
            getApplication(),
            R.raw.rain_sound,
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build(),
            0 // audio session id: let the system choose
        ) ?: return false
        player.isLooping = true
        player.setOnErrorListener { _, _, _ ->
            stopSoothing() // a broken player must not leave the button stuck on "Stop"
            true
        }
        player.start()
        rainPlayer = player
        return true
    }

    private fun stopRain() {
        rainPlayer?.release() // stops the sound and frees the player
        rainPlayer = null
    }

    override fun onCleared() {
        stopVibration() // never leave the phone vibrating after the ViewModel is gone
        stopRain()
        super.onCleared()
    }

    // --- Quiet places (opens Google Maps) ---

    /**
     * Opens Google Maps with a search for [place] around the user. Only the search phrase leaves the app; Maps
     * itself knows where the user is, so the app never reads the location and needs no network permission.
     * Falls back to the browser when there is no Maps app, and does nothing (no crash) when there is no browser.
     */
    fun openQuietPlace(place: QuietPlaces) {
        val app = getApplication<Application>()
        val query = app.getString(place.queryRes) // in the language of the phone
        val mapsApp = Intent(Intent.ACTION_VIEW, Uri.parse(mapsGeoUri(query)))
            .setPackage(GOOGLE_MAPS_PACKAGE)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) // started from the application context
        val browser = Intent(Intent.ACTION_VIEW, Uri.parse(mapsWebUrl(query)))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            app.startActivity(mapsApp)
        } catch (_: ActivityNotFoundException) {
            try {
                app.startActivity(browser)
            } catch (_: ActivityNotFoundException) {
                // Nothing can show a map on this device; staying on the screen is the calmest reaction.
            }
        }
    }
}
