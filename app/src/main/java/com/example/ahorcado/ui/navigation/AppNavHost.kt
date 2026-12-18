package com.example.ahorcado.ui.navigation

import android.net.Uri
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ahorcado.R
import com.example.ahorcado.data.model.Category
import com.example.ahorcado.data.model.Difficulty
import com.example.ahorcado.ui.screens.GameScreen
import com.example.ahorcado.ui.screens.HomeScreen
import com.example.ahorcado.ui.screens.ResultScreen
import com.example.ahorcado.ui.screens.SettingsScreen
import com.example.ahorcado.viewmodel.GameViewModel
import com.example.ahorcado.viewmodel.SettingsViewModel

@Composable
fun AppNavHost(
    settingsViewModel: SettingsViewModel,
    navController: NavHostController = rememberNavController()
) {
    val gameViewModel: GameViewModel = viewModel()
    val settingsUiState by settingsViewModel.uiState.collectAsState()
    val gameUiState by gameViewModel.uiState.collectAsState()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isSettingsTab = currentRoute == AppRoutes.SETTINGS

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = !isSettingsTab,
                    onClick = {
                        if (isSettingsTab) {
                            navController.navigate(AppRoutes.HOME) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    icon = { Icon(Icons.Default.PlayArrow, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_play)) }
                )
                NavigationBarItem(
                    selected = isSettingsTab,
                    onClick = {
                        if (!isSettingsTab) {
                            navController.navigate(AppRoutes.SETTINGS) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_settings)) }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppRoutes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(AppRoutes.HOME) {
                HomeScreen(
                    onStartGame = { player, category, difficulty ->
                        gameViewModel.clearSession()
                        navController.navigate(
                            AppRoutes.gameRoute(
                                player = Uri.encode(player),
                                category = category.name,
                                difficulty = difficulty.name
                            )
                        )
                    }
                )
            }

            composable(
                route = AppRoutes.GAME,
                arguments = listOf(
                    navArgument("jugador") { type = NavType.StringType },
                    navArgument("categoria") { type = NavType.StringType },
                    navArgument("dificultad") { type = NavType.StringType }
                )
            ) { entry ->
                val player = Uri.decode(entry.arguments?.getString("jugador").orEmpty())
                val category = Category.valueOf(
                    entry.arguments?.getString("categoria") ?: Category.ANIMALES.name
                )
                val difficulty = Difficulty.valueOf(
                    entry.arguments?.getString("dificultad") ?: Difficulty.NORMAL.name
                )

                LaunchedEffect(gameUiState.isGameFinished, currentRoute) {
                    if (gameUiState.isGameFinished && currentRoute == AppRoutes.GAME) {
                        navController.navigate(
                            AppRoutes.resultRoute(
                                Uri.encode(gameUiState.playerName),
                                gameUiState.score
                            )
                        ) {
                            popUpTo(AppRoutes.HOME) { inclusive = false }
                            launchSingleTop = true
                        }
                    }
                }

                GameScreen(
                    playerName = player,
                    category = category,
                    difficulty = difficulty,
                    settingsUiState = settingsUiState,
                    gameViewModel = gameViewModel,
                    onAbandonGame = {
                        gameViewModel.clearSession()
                        navController.popBackStack(AppRoutes.HOME, inclusive = false)
                    },
                    onGameFinished = { finalPlayer, finalScore ->
                        navController.navigate(
                            AppRoutes.resultRoute(Uri.encode(finalPlayer), finalScore)
                        ) {
                            popUpTo(AppRoutes.HOME) { inclusive = false }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(
                route = AppRoutes.RESULT,
                arguments = listOf(
                    navArgument("jugador") { type = NavType.StringType },
                    navArgument("puntuacion") { type = NavType.IntType }
                )
            ) { entry ->
                val player = Uri.decode(entry.arguments?.getString("jugador").orEmpty())
                val score = entry.arguments?.getInt("puntuacion") ?: 0

                ResultScreen(
                    playerName = player,
                    score = score,
                    gameViewModel = gameViewModel,
                    onPlayAgain = {
                        gameViewModel.clearSession()
                        navController.popBackStack(AppRoutes.HOME, inclusive = false)
                    }
                )
            }

            composable(AppRoutes.SETTINGS) {
                SettingsScreen(settingsViewModel = settingsViewModel)
            }
        }
    }
}