package com.example.calmpulse

import com.example.calmpulse.model.BreathingText
import android.app.Application
import android.os.Vibrator
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.test.platform.app.InstrumentationRegistry
import com.example.calmpulse.model.NoiseLevel
import com.example.calmpulse.model.NoiseMonitor
import com.example.calmpulse.model.SoothingOption
import com.example.calmpulse.model.calmingMessages
import com.example.calmpulse.viewmodel.CalmPulseViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CalmPulseViewModelInstrumentedTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private lateinit var store: ViewModelStore
    private lateinit var viewModel: CalmPulseViewModel

    @Before
    fun setUp() {
        NoiseMonitor.stop()
        store = ViewModelStore()
        instrumentation.runOnMainSync {
            val app = instrumentation.targetContext.applicationContext as Application
            viewModel = ViewModelProvider(store, ViewModelProvider.AndroidViewModelFactory.getInstance(app))[
                CalmPulseViewModel::class.java
            ]
        }
    }

    @After
    fun tearDown() {
        instrumentation.runOnMainSync { store.clear() }
        NoiseMonitor.stop()
    }

    @Test
    fun initialState_isCalm_notListening_andRunsInBackground() {
        val state = viewModel.uiState.value
        assertEquals(NoiseLevel.CALM, state.noiseLevel)
        assertFalse(state.isListening)
        assertTrue(state.runInBackground)
    }

    @Test
    fun setRunInBackground_updatesTheState() {
        viewModel.setRunInBackground(false)
        assertFalse(viewModel.uiState.value.runInBackground)
        viewModel.setRunInBackground(true)
        assertTrue(viewModel.uiState.value.runInBackground)
    }

    @Test
    fun stopListening_whenNeverStarted_isHarmless_evenCalledManyTimes() {
        repeat(20) { viewModel.stopListening() }
        instrumentation.waitForIdleSync()
        assertFalse(viewModel.uiState.value.isListening)
        assertEquals(NoiseLevel.CALM, viewModel.uiState.value.noiseLevel)
    }

    // --- calming messages ---

    @Test
    fun calmingMessage_startsWithTheFirstOne_andNextMovesThroughTheListAndWraps() {
        assertEquals(calmingMessages.first(), viewModel.uiState.value.calmingMessage)
        calmingMessages.drop(1).forEach { expected ->
            viewModel.nextCalmingMessage()
            assertEquals(expected, viewModel.uiState.value.calmingMessage)
        }
        viewModel.nextCalmingMessage() // full round
        assertEquals(calmingMessages.first(), viewModel.uiState.value.calmingMessage)
    }

    // --- soothing options ---

    @Test
    fun selectSoothing_changesTheOption_andStopsWhatWasPlaying() {
        viewModel.selectSoothing(SoothingOption.VIBRATION)
        assertEquals(SoothingOption.VIBRATION, viewModel.uiState.value.selectedSoothing)
        viewModel.toggleSoothing()
        viewModel.selectSoothing(SoothingOption.RAIN)
        assertEquals(SoothingOption.RAIN, viewModel.uiState.value.selectedSoothing)
        assertFalse("changing the option must stop the previous one", viewModel.uiState.value.isSoothingPlaying)
    }

    @Test
    fun vibration_toggleStartsAndStops_dependingOnTheDevice() {
        val vibrator = instrumentation.targetContext.getSystemService(Vibrator::class.java)
        viewModel.selectSoothing(SoothingOption.VIBRATION)

        viewModel.toggleSoothing()
        // Without a vibration motor (e.g. an emulator) nothing can start, and the state must not lie about it.
        assertEquals(vibrator?.hasVibrator() == true, viewModel.uiState.value.isSoothingPlaying)

        viewModel.toggleSoothing()
        assertFalse(viewModel.uiState.value.isSoothingPlaying)
    }

    @Test
    fun stopSoothing_whenNothingPlays_isHarmless_evenCalledManyTimes() {
        repeat(20) { viewModel.stopSoothing() }
        assertFalse(viewModel.uiState.value.isSoothingPlaying)
    }

    @Test
    fun rain_startsAndStops_andCanBeRepeated() {
        viewModel.selectSoothing(SoothingOption.RAIN)
        repeat(3) {
            viewModel.toggleSoothing()
            assertTrue("rain should be playing", viewModel.uiState.value.isSoothingPlaying)
            viewModel.toggleSoothing()
            assertFalse(viewModel.uiState.value.isSoothingPlaying)
        }
    }

    // --- breathing exercise (starts a coroutine on the main thread) ---

    @Test
    fun breathing_startsWithTheCountdown_andStopResetsEverything() {
        instrumentation.runOnMainSync { viewModel.startBreathing() }
        var state = viewModel.uiState.value
        assertTrue(state.isBreathing)
        assertEquals(BreathingText.Countdown(3), state.circleText)

        instrumentation.runOnMainSync { viewModel.stopBreathing() }
        state = viewModel.uiState.value
        assertFalse(state.isBreathing)
        assertEquals(BreathingText.Idle, state.circleText)
        assertEquals(0f, state.breathScale, 0f)
    }

    @Test
    fun breathing_startingTwice_restartsInsteadOfRunningTwo() {
        instrumentation.runOnMainSync {
            viewModel.startBreathing()
            viewModel.startBreathing()
        }
        assertTrue(viewModel.uiState.value.isBreathing)
        assertEquals(BreathingText.Countdown(3), viewModel.uiState.value.circleText) // restarted from the countdown
        instrumentation.runOnMainSync { viewModel.stopBreathing() }
        assertFalse(viewModel.uiState.value.isBreathing)
    }

    @Test
    fun breathing_stopWhenNotStarted_isHarmless() {
        instrumentation.runOnMainSync { repeat(5) { viewModel.stopBreathing() } }
        assertFalse(viewModel.uiState.value.isBreathing)
    }
}
