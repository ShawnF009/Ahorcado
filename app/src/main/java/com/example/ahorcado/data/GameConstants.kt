package com.example.ahorcado.data

object GameConstants {
    const val SCORE_INCREASE = 100
    const val BONUS_PER_REMAINING_ATTEMPT = 5
    const val DEFAULT_WORDS_PER_GAME = 5
    const val ALTERNATIVE_WORDS_PER_GAME = 10
    val WORDS_PER_GAME_OPTIONS = listOf(DEFAULT_WORDS_PER_GAME, ALTERNATIVE_WORDS_PER_GAME)
    const val DEFAULT_HINTS_ENABLED = true
    const val DEFAULT_SHOW_CATEGORY = true
    const val DEFAULT_DARK_THEME = false
}