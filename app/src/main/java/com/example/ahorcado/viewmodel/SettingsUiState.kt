package com.example.ahorcado.viewmodel

import com.example.ahorcado.data.GameConstants

data class SettingsUiState(
    val isDarkTheme: Boolean = GameConstants.DEFAULT_DARK_THEME,
    val wordsPerGame: Int = GameConstants.DEFAULT_WORDS_PER_GAME,
    val hintsEnabled: Boolean = GameConstants.DEFAULT_HINTS_ENABLED,
    val showCategoryInGame: Boolean = GameConstants.DEFAULT_SHOW_CATEGORY
)