package com.example.ahorcado.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ahorcado.R
import com.example.ahorcado.data.model.Category
import com.example.ahorcado.data.model.Difficulty
import com.example.ahorcado.ui.theme.AhorcadoTheme
import com.example.ahorcado.viewmodel.GameUiState
import com.example.ahorcado.viewmodel.GameViewModel
import com.example.ahorcado.viewmodel.SettingsUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    playerName: String,
    category: Category,
    difficulty: Difficulty,
    settingsUiState: SettingsUiState,
    gameViewModel: GameViewModel,
    onAbandonGame: () -> Unit,
    onGameFinished: (playerName: String, score: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by gameViewModel.uiState.collectAsState()
    var showAbandonDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(playerName, category, difficulty, settingsUiState.wordsPerGame) {
        gameViewModel.startSessionIfNeeded(
            playerName = playerName,
            category = category,
            difficulty = difficulty,
            totalWords = settingsUiState.wordsPerGame
        )
    }

    LaunchedEffect(uiState.isGameFinished) {
        if (uiState.isGameFinished) {
            onGameFinished(uiState.playerName, uiState.score)
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.game_title)) },
                actions = {
                    TextButton(onClick = { showAbandonDialog = true }) {
                        Text(stringResource(R.string.abandon_game))
                    }
                }
            )
        }
    ) { innerPadding ->
        GameContent(
            uiState = uiState,
            letterInput = uiState.letterInput,
            showCategory = settingsUiState.showCategoryInGame,
            hintsEnabled = settingsUiState.hintsEnabled,
            onLetterInputChange = gameViewModel::updateLetterInput,
            onSubmitLetter = gameViewModel::submitLetter,
            onUseHint = gameViewModel::revealHintLetter,
            onNextWord = gameViewModel::advanceRoundOrFinishGame,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        )
    }

    if (showAbandonDialog) {
        AlertDialog(
            onDismissRequest = { showAbandonDialog = false },
            title = { Text(stringResource(R.string.abandon_dialog_title)) },
            text = { Text(stringResource(R.string.abandon_dialog_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showAbandonDialog = false
                        onAbandonGame()
                    }
                ) {
                    Text(stringResource(R.string.confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showAbandonDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
private fun GameContent(
    uiState: GameUiState,
    letterInput: String,
    showCategory: Boolean,
    hintsEnabled: Boolean,
    onLetterInputChange: (String) -> Unit,
    onSubmitLetter: () -> Unit,
    onUseHint: () -> Unit,
    onNextWord: () -> Unit,
    modifier: Modifier = Modifier
) {
    val remainingAttempts = (uiState.maxAttempts - uiState.wrongAttempts).coerceAtLeast(0)
    val progress = if (uiState.maxAttempts > 0) {
        remainingAttempts.toFloat() / uiState.maxAttempts.toFloat()
    } else {
        0f
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(
                    R.string.word_progress,
                    uiState.currentWordNumber,
                    uiState.totalWords
                ),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = stringResource(R.string.score_label, uiState.score),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (showCategory) {
            Text(
                text = stringResource(
                    R.string.category_label,
                    stringResource(uiState.category.labelRes)
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        Image(
            painter = painterResource(id = hangmanDrawableForErrors(uiState.wrongAttempts)),
            contentDescription = stringResource(R.string.hangman_cd, uiState.wrongAttempts),
            modifier = Modifier.size(180.dp)
        )

        Text(
            text = stringResource(R.string.attempts_label, remainingAttempts, uiState.maxAttempts),
            style = MaterialTheme.typography.bodyMedium
        )
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Text(
                text = uiState.maskedWord,
                style = MaterialTheme.typography.headlineMedium,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp, horizontal = 12.dp)
            )
        }

        val usedLettersText = if (uiState.usedLetters.isEmpty()) {
            stringResource(R.string.used_letters_empty)
        } else {
            uiState.usedLetters.sorted().joinToString(", ")
        }
        Text(
            text = stringResource(R.string.used_letters_label, usedLettersText),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )

        if (!uiState.isRoundFinished) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = letterInput,
                    onValueChange = onLetterInputChange,
                    label = { Text(stringResource(R.string.letter_input_label)) },
                    supportingText = {
                        if (uiState.isLetterRepeatedError) {
                            Text(stringResource(R.string.repeated_letter_error))
                        }
                    },
                    isError = uiState.isLetterRepeatedError,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { onSubmitLetter() }
                    ),
                    modifier = Modifier.weight(1f)
                )

                Button(
                    onClick = onSubmitLetter,
                    enabled = letterInput.isNotBlank(),
                    modifier = Modifier.height(56.dp)
                ) {
                    Text(stringResource(R.string.submit_letter))
                }
            }

            if (hintsEnabled) {
                OutlinedButton(
                    onClick = onUseHint,
                    enabled = remainingAttempts > 0,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.hint_button))
                }
            }
        } else {
            val resultMessage = if (uiState.isCurrentWordGuessed) {
                stringResource(R.string.round_won)
            } else {
                stringResource(R.string.round_lost, uiState.maskedWord.replace(" ", ""))
            }
            Text(
                text = resultMessage,
                style = MaterialTheme.typography.titleMedium,
                color = if (uiState.isCurrentWordGuessed) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                },
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = onNextWord,
                modifier = Modifier.fillMaxWidth()
            ) {
                val buttonText = if (uiState.currentWordNumber >= uiState.totalWords) {
                    R.string.finish_game
                } else {
                    R.string.next_word
                }
                Text(stringResource(buttonText))
            }
        }
    }
}

@DrawableRes
private fun hangmanDrawableForErrors(errors: Int): Int = when (errors.coerceIn(0, 8)) {
    0 -> R.drawable.ahoracado_0
    1 -> R.drawable.ahoracado_1
    2 -> R.drawable.ahoracado_2
    3 -> R.drawable.ahoracado_3
    4 -> R.drawable.ahoracado_4
    5 -> R.drawable.ahoracado_5
    6 -> R.drawable.ahoracado_6
    7 -> R.drawable.ahoracado_7
    else -> R.drawable.ahoracado_8
}

@Preview(showBackground = true)
@Composable
private fun GameScreenPreview() {
    AhorcadoTheme {
        GameContent(
            uiState = GameUiState(
                playerName = "Antonio",
                category = Category.INFORMATICA,
                difficulty = Difficulty.NORMAL,
                maskedWord = "A _ G _ R _ T _ O",
                usedLetters = setOf('A', 'G', 'R', 'T', 'O', 'X'),
                wrongAttempts = 1,
                maxAttempts = 6,
                score = 120,
                currentWordNumber = 2,
                totalWords = 5,
                letterInput = "I"
            ),
            letterInput = "I",
            showCategory = true,
            hintsEnabled = true,
            onLetterInputChange = {},
            onSubmitLetter = {},
            onUseHint = {},
            onNextWord = {},
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        )
    }
}