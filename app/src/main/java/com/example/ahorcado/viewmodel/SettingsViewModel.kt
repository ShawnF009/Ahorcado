package com.example.ahorcado.viewmodel

import androidx.lifecycle.ViewModel
import com.example.ahorcado.data.GameConstants
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SettingsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun setDarkTheme(enabled: Boolean) {
        _uiState.update { it.copy(isDarkTheme = enabled) }
    }

    fun setWordsPerGame(count: Int) {
        val validCount = if (count == 10) 10 else GameConstants.DEFAULT_WORDS_PER_GAME
        _uiState.update { it.copy(wordsPerGame = validCount) }
    }

    fun setHintsEnabled(enabled: Boolean) {
        _uiState.update { it.copy(hintsEnabled = enabled) }
    }

    fun setShowCategoryInGame(show: Boolean) {
        _uiState.update { it.copy(showCategoryInGame = show) }
    }
}