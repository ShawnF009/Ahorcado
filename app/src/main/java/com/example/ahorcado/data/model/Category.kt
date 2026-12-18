package com.example.ahorcado.data.model

import androidx.annotation.StringRes
import com.example.ahorcado.R

enum class Category(@StringRes val labelRes: Int) {
    ANIMALES(R.string.category_animals),
    INFORMATICA(R.string.category_computers),
    DEPORTES(R.string.category_sports)
}