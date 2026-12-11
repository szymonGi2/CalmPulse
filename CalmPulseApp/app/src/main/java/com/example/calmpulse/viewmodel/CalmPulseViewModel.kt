package com.example.calmpulse.viewmodel

import androidx.lifecycle.ViewModel
import com.example.calmpulse.model.NoiseLevel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CalmPulseUiState(
    val noiseLevel: NoiseLevel = NoiseLevel.CALM
)

class CalmPulseViewModel: ViewModel() {
    private val _uiState = MutableStateFlow(CalmPulseUiState())
    val uiState: StateFlow<CalmPulseUiState> = _uiState.asStateFlow()

    fun ListenToSurroundings(){


    }
}