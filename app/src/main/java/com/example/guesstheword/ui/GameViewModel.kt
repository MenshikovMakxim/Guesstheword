package com.example.guesstheword.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.guesstheword.data.ApiWordSource
import com.example.guesstheword.data.ArrayWordSource
import com.example.guesstheword.data.FallbackWordSource
import com.example.guesstheword.data.StreamWordSource
import com.example.guesstheword.data.ValidatedWordSource
import com.example.guesstheword.data.WordSource
import com.example.guesstheword.data.leaderboard.JsonFileLeaderboardRepository
import com.example.guesstheword.domain.logic.GameManager
import com.example.guesstheword.domain.model.GuessResult
import com.example.guesstheword.util.DEFAULT_WORDS
import com.example.guesstheword.util.message
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = JsonFileLeaderboardRepository(
        File(application.filesDir, "leaderboard.json"),
    )

    private val wordSource: WordSource = FallbackWordSource(
        primary = ValidatedWordSource(
            delegate = ApiWordSource(),
            expectedLength = 5,
        ),
        fallback = FallbackWordSource(
            primary = ValidatedWordSource(
                delegate = StreamWordSource { application.assets.open("words.txt") },
            ),
            fallback = ValidatedWordSource(ArrayWordSource(DEFAULT_WORDS)),
        ),
    )

    private var manager: GameManager? = null
    private var totalScore: Int = 0

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    init {
        loadGame()
    }

    fun loadGame() {
        _uiState.update { it.copy(isLoading = true, nicknameError = null, errorMessage = null) }
        viewModelScope.launch {
            try {
                manager = GameManager.create(wordSource, repository)
                totalScore = 0
                applyManagerState()
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Could not load the word list.",
                    )
                }
            }
        }
    }

    fun onNicknameEntered(name: String) {
        val nickname = name.trim()
        if (nickname.isEmpty()) {
            _uiState.update { it.copy(nicknameError = "Nickname cannot be empty.") }
            return
        }
        manager?.setPlayer(nickname)
        _uiState.update {
            it.copy(
                nickname = nickname,
                isNicknameDialogVisible = false,
                nicknameError = null,
                errorMessage = null,
            )
        }
    }

    fun onNicknameSkipped() {
        viewModelScope.launch {
            val nickname = generateGuestNickname()
            manager?.setPlayer(nickname)
            _uiState.update {
                it.copy(
                    nickname = nickname,
                    isNicknameDialogVisible = false,
                    nicknameError = null,
                    errorMessage = null,
                )
            }
        }
    }

    fun onKeyClick(char: Char) {
        _uiState.update { state ->
            if (state.isRoundOver || !char.isLetter()) {
                return@update state
            }
            if (state.currentInput.length >= state.secretLength) {
                return@update state
            }
            state.copy(currentInput = state.currentInput + char.uppercaseChar())
        }
    }

    fun onBackspace() {
        _uiState.update { state ->
            if (state.isRoundOver) {
                return@update state
            }
            state.copy(currentInput = state.currentInput.dropLast(1))
        }
    }

    fun onSubmitGuess() {
        val state = _uiState.value
        if (state.nickname.isBlank()) {
            _uiState.update {
                it.copy(
                    nicknameError = "Enter a nickname to play.",
                    isNicknameDialogVisible = true,
                )
            }
            return
        }

        val currentManager = manager ?: return
        val guess = state.currentInput
        if (guess.isEmpty()) {
            _uiState.update { it.copy(message = "Move ignored: The guess is empty.") }
            return
        }

        viewModelScope.launch {
            val result = currentManager.submitGuess(guess)
            if (result is GuessResult.Win) {
                totalScore += 1
            }
            _uiState.update { it.copy(currentInput = "", message = result.message()) }
            applyManagerState()
            if (result is GuessResult.Win) {
                refreshLeaderboardSilently()
            }
        }
    }

    fun onRestart() {
        viewModelScope.launch {
            val currentManager = manager ?: return@launch
            val nickname = currentManager.currentNickname
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val newManager = GameManager.create(wordSource, repository)
                if (nickname.isNotBlank()) {
                    newManager.setPlayer(nickname)
                }
                manager = newManager
                _uiState.update { it.copy(currentInput = "", message = null) }
                applyManagerState()
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Could not load the next word.",
                    )
                }
            }
        }
    }

    fun onShowLeaderboard() {
        _uiState.update { it.copy(isLeaderboardVisible = true) }
        viewModelScope.launch {
            try {
                val entries = manager?.fetchLeaderboard(10).orEmpty()
                _uiState.update { it.copy(leaderboard = entries) }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(errorMessage = error.message ?: "Could not load the leaderboard.")
                }
            }
        }
    }

    fun onDismissLeaderboard() {
        _uiState.update { it.copy(isLeaderboardVisible = false) }
    }

    fun onRetryLoad() {
        loadGame()
    }

    private fun applyManagerState() {
        val currentManager = manager ?: return
        _uiState.update { state ->
            state.copy(
                isLoading = false,
                nickname = currentManager.currentNickname,
                attempts = currentManager.attempts,
                keyboard = currentManager.keyboardState,
                secretLength = currentManager.secretLength,
                maxAttempts = currentManager.maxAttempts,
                remainingAttempts = currentManager.remainingAttempts,
                score = totalScore,
                topic = currentManager.currentTopic,
                isRoundWon = currentManager.isRoundWon,
                isRoundLost = currentManager.isRoundLost,
                revealedSecret = currentManager.revealedSecret,
                isNicknameDialogVisible = if (currentManager.currentNickname.isBlank()) {
                    state.isNicknameDialogVisible
                } else {
                    false
                },
                nicknameError = null,
                errorMessage = null,
            )
        }
    }

    private suspend fun generateGuestNickname(): String {
        val taken = try {
            manager?.fetchLeaderboard(Int.MAX_VALUE)
                .orEmpty()
                .map { it.nickname.lowercase() }
                .toSet()
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            emptySet()
        }

        var index = 1
        while ("player$index" in taken) {
            index++
        }
        return "Player$index"
    }

    private suspend fun refreshLeaderboardSilently() {
        try {
            val entries = manager?.fetchLeaderboard(10).orEmpty()
            _uiState.update { it.copy(leaderboard = entries) }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            // The leaderboard is secondary to the current round.
        }
    }

}
