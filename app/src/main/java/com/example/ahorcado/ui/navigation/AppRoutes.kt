package com.example.ahorcado.ui.navigation

object AppRoutes {
    const val HOME = "inicio"
    const val SETTINGS = "ajustes"
    const val GAME = "juego/{jugador}/{categoria}/{dificultad}"
    const val RESULT = "resultado/{jugador}/{puntuacion}"

    fun gameRoute(player: String, category: String, difficulty: String): String =
        "juego/$player/$category/$difficulty"

    fun resultRoute(player: String, score: Int): String =
        "resultado/$player/$score"
}