package com.example.calmpulse

import android.app.Application
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.test.platform.app.InstrumentationRegistry
import com.example.calmpulse.model.NoiseLevel
import com.example.calmpulse.model.NoiseMonitor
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
}
