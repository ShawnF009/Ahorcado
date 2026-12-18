package com.example.ahorcado.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ahorcado.R
import com.example.ahorcado.data.GameConstants
import com.example.ahorcado.viewmodel.SettingsUiState
import com.example.ahorcado.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    settingsViewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val state by settingsViewModel.uiState.collectAsState()

    SettingsContent(
        state = state,
        onToggleDarkTheme = settingsViewModel::setDarkTheme,
        onSelectWordsPerGame = settingsViewModel::setWordsPerGame,
        onToggleHints = settingsViewModel::setHintsEnabled,
        onToggleShowCategory = settingsViewModel::setShowCategoryInGame,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsContent(
    state: SettingsUiState,
    onToggleDarkTheme: (Boolean) -> Unit,
    onSelectWordsPerGame: (Int) -> Unit,
    onToggleHints: (Boolean) -> Unit,
    onToggleShowCategory: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.settings_title)) })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.dark_theme_setting))
                    Switch(checked = state.isDarkTheme, onCheckedChange = onToggleDarkTheme)
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.words_per_game_setting),
                        style = MaterialTheme.typography.titleMedium
                    )
                    listOf(
                        GameConstants.DEFAULT_WORDS_PER_GAME,
                        GameConstants.ALTERNATIVE_WORDS_PER_GAME
                    ).forEach { count ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectWordsPerGame(count) }
                                .padding(vertical = 4.dp)
                        ) {
                            RadioButton(
                                selected = state.wordsPerGame == count,
                                onClick = { onSelectWordsPerGame(count) }
                            )
                            Text(stringResource(R.string.words_count_option, count))
                        }
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(stringResource(R.string.hints_setting))
                        Switch(checked = state.hintsEnabled, onCheckedChange = onToggleHints)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleShowCategory(!state.showCategoryInGame) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = state.showCategoryInGame,
                            onCheckedChange = onToggleShowCategory
                        )
                        Text(stringResource(R.string.show_category_setting))
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    SettingsContent(
        state = SettingsUiState(),
        onToggleDarkTheme = {},
        onSelectWordsPerGame = {},
        onToggleHints = {},
        onToggleShowCategory = {}
    )
}