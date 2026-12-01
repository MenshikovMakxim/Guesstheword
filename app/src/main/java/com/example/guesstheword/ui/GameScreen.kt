package com.example.guesstheword.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.guesstheword.domain.model.LeaderboardEntry
import com.example.guesstheword.domain.model.LetterStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(viewModel: GameViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Guess the Word") },
                actions = {
                    TextButton(onClick = viewModel::onShowLeaderboard) {
                        Text("Leaderboard")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            when {
                state.isLoading -> LoadingContent()

                state.errorMessage != null && state.secretLength == 0 -> {
                    ErrorContent(
                        message = state.errorMessage.orEmpty(),
                        onRetry = viewModel::onRetryLoad,
                    )
                }

                else -> GameContent(state = state, viewModel = viewModel)
            }
        }
    }

    if (state.isNicknameDialogVisible && !state.isLoading && state.secretLength > 0) {
        NicknameDialog(
            initialNickname = state.nickname,
            error = state.nicknameError,
            onConfirm = viewModel::onNicknameEntered,
            onSkip = viewModel::onNicknameSkipped,
        )
    }

    if (state.isLeaderboardVisible) {
        LeaderboardDialog(
            entries = state.leaderboard,
            onDismiss = viewModel::onDismissLeaderboard,
        )
    }
}

@Composable
private fun LoadingContent() {
    Spacer(Modifier.height(48.dp))
    CircularProgressIndicator()
    Spacer(Modifier.height(16.dp))
    Text("Loading words...")
}

@Composable
private fun ErrorContent(message: String, onRetry: () -> Unit) {
    Spacer(Modifier.height(48.dp))
    Text("Could not start the game", style = MaterialTheme.typography.titleLarge)
    Spacer(Modifier.height(8.dp))
    Text(message, textAlign = TextAlign.Center)
    Spacer(Modifier.height(16.dp))
    Button(onClick = onRetry) {
        Text("Retry")
    }
}

@Composable
private fun ColumnScope.GameContent(state: GameUiState, viewModel: GameViewModel) {
    Text(
        text = "Player: ${state.nickname.ifBlank { "Player" }}",
        style = MaterialTheme.typography.titleMedium,
    )
    state.topic?.let { topic ->
        Text(
            text = "Topic: $topic",
            style = MaterialTheme.typography.bodyMedium,
        )
    }
    Text(
        text = "Score: ${state.score}   Attempts left: ${state.remainingAttempts}/${state.maxAttempts}",
        style = MaterialTheme.typography.bodyMedium,
    )
    Spacer(Modifier.height(12.dp))

    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        GameBoard(state = state)

        Spacer(Modifier.height(12.dp))
        state.message?.let { message ->
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
            )
        }

        if (state.isRoundLost) {
            state.revealedSecret?.let { secret ->
                Text(
                    text = "Secret: $secret",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }

        state.errorMessage?.let { error ->
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
            )
        }

        if (state.isRoundOver) {
            Spacer(Modifier.height(8.dp))
            Button(onClick = viewModel::onRestart) {
                Text("Play again")
            }
        }
    }

    Spacer(Modifier.height(8.dp))

    GameKeyboard(
        keyboard = state.keyboard,
        enabled = !state.isRoundOver,
        onKey = viewModel::onKeyClick,
        onBackspace = viewModel::onBackspace,
        onEnter = viewModel::onSubmitGuess,
    )
}

@Composable
private fun GameBoard(state: GameUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(state.maxAttempts) { rowIndex ->
            val attempt = state.attempts.getOrNull(rowIndex)
            val isCurrentRow = rowIndex == state.attempts.size && !state.isRoundOver

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(state.secretLength) { columnIndex ->
                    val hint = attempt?.hints?.getOrNull(columnIndex)
                    val letter = when {
                        attempt != null -> attempt.word.getOrNull(columnIndex)?.toString().orEmpty()
                        isCurrentRow -> state.currentInput.getOrNull(columnIndex)?.toString().orEmpty()
                        else -> ""
                    }
                    LetterCell(letter = letter, status = hint?.status)
                }
            }
        }
    }
}

@Composable
private fun LetterCell(letter: String, status: LetterStatus?) {
    val background = status.cellColor()
    val borderColor = if (status == null) MaterialTheme.colorScheme.outline else background

    Box(
        modifier = Modifier
            .size(44.dp)
            .background(background, RoundedCornerShape(6.dp))
            .border(1.dp, borderColor, RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = letter,
            color = if (status == null) MaterialTheme.colorScheme.onSurface else Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun GameKeyboard(
    keyboard: Map<Char, LetterStatus>,
    enabled: Boolean,
    onKey: (Char) -> Unit,
    onBackspace: () -> Unit,
    onEnter: () -> Unit,
) {
    val rows = listOf("QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM")

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                row.forEach { char ->
                    val status = keyboard[char]
                    Button(
                        onClick = { onKey(char) },
                        enabled = enabled,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = status.keyContainerColor(),
                            contentColor = status.keyContentColor(),
                        ),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp),
                    ) {
                        Text(char.toString(), fontSize = 14.sp)
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = onBackspace,
                enabled = enabled,
                modifier = Modifier
                    .weight(1.5f)
                    .height(42.dp),
            ) {
                Text("DEL")
            }
            Button(
                onClick = onEnter,
                enabled = enabled,
                modifier = Modifier
                    .weight(1.5f)
                    .height(42.dp),
            ) {
                Text("ENTER")
            }
        }
    }
}

@Composable
private fun NicknameDialog(
    initialNickname: String,
    error: String?,
    onConfirm: (String) -> Unit,
    onSkip: () -> Unit,
) {
    var nickname by remember(initialNickname) { mutableStateOf(initialNickname) }

    AlertDialog(
        onDismissRequest = {},
        title = { Text("Enter your nickname") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nickname,
                    onValueChange = { nickname = it },
                    singleLine = true,
                    isError = error != null,
                    label = { Text("Nickname") },
                )
                if (error != null) {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(nickname) }) {
                Text("Start")
            }
        },
        dismissButton = {
            TextButton(onClick = onSkip) {
                Text("Play as guest")
            }
        },
    )
}

@Composable
private fun LeaderboardDialog(
    entries: List<LeaderboardEntry>,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Leaderboard") },
        text = {
            if (entries.isEmpty()) {
                Text("No records yet.")
            } else {
                Column(
                    modifier = Modifier
                        .heightIn(max = 320.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    entries.forEachIndexed { index, entry ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("${index + 1}. ${entry.nickname}")
                            Text("${entry.score} pts")
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        },
    )
}

private fun LetterStatus?.cellColor(): Color = when (this) {
    LetterStatus.CORRECT -> Color(0xFF6AAA64)
    LetterStatus.PRESENT -> Color(0xFFC9B458)
    LetterStatus.ABSENT -> Color(0xFF787C7E)
    null -> Color.Transparent
}

private fun LetterStatus?.keyContainerColor(): Color = when (this) {
    LetterStatus.CORRECT -> Color(0xFF6AAA64)
    LetterStatus.PRESENT -> Color(0xFFC9B458)
    LetterStatus.ABSENT -> Color(0xFF787C7E)
    null -> Color(0xFFD3D6DA)
}

private fun LetterStatus?.keyContentColor(): Color =
    if (this == null) Color(0xFF1A1A1A) else Color.White
