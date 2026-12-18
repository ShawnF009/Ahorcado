package com.example.ahorcado.data.model

import androidx.annotation.StringRes
import com.example.ahorcado.R

enum class Difficulty(@StringRes val labelRes: Int, val maxAttempts: Int) {
    FACIL(R.string.difficulty_easy, 8),
    NORMAL(R.string.difficulty_normal, 6),
    DIFICIL(R.string.difficulty_hard, 4)
}