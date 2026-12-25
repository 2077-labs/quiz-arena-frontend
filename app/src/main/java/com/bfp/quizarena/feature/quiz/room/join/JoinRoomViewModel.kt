package com.bfp.quizarena.feature.quiz.room.join

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bfp.quizarena.data.repository.QuizRepository
import com.bfp.quizarena.feature.quiz.discover.DiscoverQuizItem
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class JoinRoomViewModel(
    private val quizRepository: QuizRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(JoinRoomUiState())

    val uiState: StateFlow<JoinRoomUiState> =
        _uiState.asStateFlow()

    init {
        loadQuizzes()
    }

    fun onAction(action: JoinRoomAction) {
        when (action) {
            JoinRoomAction.JoinClicked -> {
                validateInput()
            }

            is JoinRoomAction.NicknameChanged -> {
                _uiState.update { state ->
                    state.copy(
                        nickname = action.nickname,
                        errorMessage = null
                    )
                }
            }

            is JoinRoomAction.RoomCodeChanged -> {
                _uiState.update { state ->
                    state.copy(
                        roomCode = action.roomCode,
                        errorMessage = null
                    )
                }
            }
            is JoinRoomAction.QuizSelected -> {
                _uiState.update { state ->
                    state.copy(
                        selectedQuizId = action.quizId,
                        errorMessage = null
                    )
                }
            }
        }
    }

    private fun loadQuizzes() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoadingQuizzes = true,
                    quizLoadError = null
                )
            }

            try {
                val response = quizRepository.getQuizzes()

                val mappedQuizzes = response.content.mapNotNull { quiz ->
                    val id = quiz.id ?: return@mapNotNull null
                    val title = quiz.title ?: return@mapNotNull null

                    DiscoverQuizItem(
                        id = id,
                        title = title,
                        questionCount = quiz.totalQuestions ?: 0
                    )
                }

                _uiState.update { state ->
                    state.copy(
                        quizzes = mappedQuizzes
                    )
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { state ->
                    state.copy(
                        quizLoadError = e.message
                            ?: "Failed to load quizzes"
                    )
                }
            } finally {
                _uiState.update {
                    it.copy(isLoadingQuizzes = false)
                }
            }
        }
    }

    fun validateInput(): Boolean {
        _uiState.update { state ->
            val errorMessage = when {
                state.nickname.isBlank() ->
                    "Nickname is required"

                state.roomCode.isBlank() ->
                    "Room code is required"

                else -> null
            }

            state.copy(errorMessage = errorMessage)
        }

        return uiState.value.errorMessage == null
    }

    fun validateNickname(): Boolean {
        val errorMessage =
            if (uiState.value.nickname.isBlank()) {
                "Nickname is required"
            } else {
                null
            }

        _uiState.update { state ->
            state.copy(errorMessage = errorMessage)
        }

        return errorMessage == null
    }

    fun validateCreateRoom(): Boolean {
        val errorMessage = when {
            uiState.value.nickname.isBlank() ->
                "Nickname is required"

            uiState.value.selectedQuizId == null ->
                "Please select a quiz"

            else -> null
        }

        _uiState.update { state ->
            state.copy(errorMessage = errorMessage)
        }

        return errorMessage == null
    }
}