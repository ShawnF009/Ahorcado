package com.example.ahorcado.viewmodel

import com.example.ahorcado.data.GameConstants
import com.example.ahorcado.data.model.Category
import com.example.ahorcado.data.model.Difficulty

data class PlayedWord(
    val word: String,
    val guessed: Boolean
)

typealias PlayedWordSummary = PlayedWord

data class GameUiState(
    val playerName: String = "",
    val category: Category = Category.ANIMALES,
    val difficulty: Difficulty = Difficulty.NORMAL,
    val secretWord: String = "",
    val maskedWord: String = "",
    val usedLetters: Set<Char> = emptySet(),
    val wrongAttempts: Int = 0,
    val maxAttempts: Int = 6,
    val score: Int = 0,
    val currentWordNumber: Int = 1,
    val totalWords: Int = GameConstants.DEFAULT_WORDS_PER_GAME,
    val letterInput: String = "",
    val isLetterRepeatedError: Boolean = false,
    val isRoundFinished: Boolean = false,
    val isCurrentWordGuessed: Boolean = false,
    val isGameFinished: Boolean = false,
    val playedWords: List<PlayedWord> = emptyList()
)