package com.example.ahorcado.viewmodel

import androidx.lifecycle.ViewModel
import com.example.ahorcado.data.GameConstants
import com.example.ahorcado.data.model.Category
import com.example.ahorcado.data.model.Difficulty
import com.example.ahorcado.data.words.animalWords
import com.example.ahorcado.data.words.computerWords
import com.example.ahorcado.data.words.sportWords
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class GameViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val usedWords = mutableSetOf<String>()
    private var sessionActive = false
    private var sessionKey: String = ""

    fun startSessionIfNeeded(
        playerName: String,
        category: Category,
        difficulty: Difficulty,
        totalWords: Int
    ) {
        val key = "$playerName/${category.name}/${difficulty.name}/$totalWords"
        if (sessionActive && sessionKey == key) return

        sessionActive = true
        sessionKey = key
        usedWords.clear()

        val firstWord = pickNextWord(category)
        val maxAttempts = difficultyMaxAttempts(difficulty)

        _uiState.value = GameUiState(
            playerName = playerName,
            category = category,
            difficulty = difficulty,
            secretWord = firstWord,
            maskedWord = buildMaskedWord(firstWord, emptySet()),
            usedLetters = emptySet(),
            wrongAttempts = 0,
            maxAttempts = maxAttempts,
            score = 0,
            currentWordNumber = 1,
            totalWords = totalWords
        )
    }

    fun clearSession() {
        sessionActive = false
        sessionKey = ""
        usedWords.clear()
        _uiState.value = GameUiState()
    }

    fun updateLetterInput(input: String) {
        val cleaned = input.trim().take(1).uppercase()
        _uiState.update {
            it.copy(
                letterInput = cleaned,
                isLetterRepeatedError = false
            )
        }
    }

    fun submitLetter() {
        val current = _uiState.value
        if (current.isRoundFinished) return

        val letter = current.letterInput.firstOrNull() ?: return
        if (letter in current.usedLetters) {
            _uiState.update { it.copy(isLetterRepeatedError = true) }
            return
        }

        val updatedUsed = current.usedLetters + letter
        val isHit = current.secretWord.contains(letter, ignoreCase = true)
        val updatedWrong = if (isHit) current.wrongAttempts else current.wrongAttempts + 1
        val updatedMasked = buildMaskedWord(current.secretWord, updatedUsed)

        val guessed = !updatedMasked.contains('_')
        val lost = updatedWrong >= current.maxAttempts
        val roundFinished = guessed || lost

        val remaining = (current.maxAttempts - updatedWrong).coerceAtLeast(0)
        val scoreDelta = if (guessed) {
            GameConstants.SCORE_INCREASE + remaining * GameConstants.BONUS_PER_REMAINING_ATTEMPT
        } else {
            0
        }

        val updatedPlayed = if (roundFinished) {
            current.playedWords + PlayedWord(word = current.secretWord, guessed = guessed)
        } else {
            current.playedWords
        }

        _uiState.update {
            it.copy(
                maskedWord = if (lost) current.secretWord.toCharArray().joinToString(" ") else updatedMasked,
                usedLetters = updatedUsed,
                wrongAttempts = updatedWrong,
                score = it.score + scoreDelta,
                letterInput = "",
                isLetterRepeatedError = false,
                isRoundFinished = roundFinished,
                isCurrentWordGuessed = guessed,
                playedWords = updatedPlayed
            )
        }
    }

    fun revealHintLetter() {
        val current = _uiState.value
        if (current.isRoundFinished) return
        val remaining = current.maxAttempts - current.wrongAttempts
        if (remaining <= 1) return

        val candidate = current.secretWord
            .uppercase()
            .firstOrNull { it.isLetter() && it !in current.usedLetters } ?: return

        val updatedUsed = current.usedLetters + candidate
        val updatedWrong = current.wrongAttempts + 1
        val updatedMasked = buildMaskedWord(current.secretWord, updatedUsed)
        val guessed = !updatedMasked.contains('_')
        val lost = updatedWrong >= current.maxAttempts
        val roundFinished = guessed || lost

        val updatedPlayed = if (roundFinished) {
            current.playedWords + PlayedWord(word = current.secretWord, guessed = guessed)
        } else {
            current.playedWords
        }

        _uiState.update {
            it.copy(
                maskedWord = if (lost) current.secretWord.toCharArray().joinToString(" ") else updatedMasked,
                usedLetters = updatedUsed,
                wrongAttempts = updatedWrong,
                letterInput = "",
                isLetterRepeatedError = false,
                isRoundFinished = roundFinished,
                isCurrentWordGuessed = guessed,
                playedWords = updatedPlayed
            )
        }
    }

    fun advanceRoundOrFinishGame() {
        val current = _uiState.value
        if (current.currentWordNumber >= current.totalWords) {
            sessionActive = false
            _uiState.update { it.copy(isGameFinished = true) }
            return
        }

        val nextWord = pickNextWord(current.category)
        _uiState.update {
            it.copy(
                secretWord = nextWord,
                maskedWord = buildMaskedWord(nextWord, emptySet()),
                usedLetters = emptySet(),
                wrongAttempts = 0,
                currentWordNumber = it.currentWordNumber + 1,
                letterInput = "",
                isLetterRepeatedError = false,
                isRoundFinished = false,
                isCurrentWordGuessed = false
            )
        }
    }

    private fun pickNextWord(category: Category): String {
        val pool = when (category) {
            Category.ANIMALES -> animalWords
            Category.INFORMATICA -> computerWords
            Category.DEPORTES -> sportWords
        }.map { it.uppercase() }

        val available = pool.filterNot { it in usedWords }
        val chosen = (available.ifEmpty { pool }).random()
        usedWords.add(chosen)
        return chosen
    }

    private fun buildMaskedWord(word: String, usedLetters: Set<Char>): String =
        word.uppercase().map { ch ->
            if (!ch.isLetter() || ch in usedLetters) ch else '_'
        }.joinToString(" ")

    private fun difficultyMaxAttempts(difficulty: Difficulty): Int = when (difficulty.name) {
        "FACIL" -> 8
        "NORMAL" -> 6
        "DIFICIL" -> 4
        else -> 6
    }
}