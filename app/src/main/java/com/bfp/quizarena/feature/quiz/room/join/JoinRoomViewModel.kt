package com.bfp.quizarena.feature.quiz.room.join

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class JoinRoomViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(JoinRoomUiState())

    val uiState: StateFlow<JoinRoomUiState> =
        _uiState.asStateFlow()

    fun onAction(action: JoinRoomAction) {
        when(action) {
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
                        roomCode= action.roomCode,
                        errorMessage = null
                    )
                }
            }
        }
    }
    fun validateInput() : Boolean {
        _uiState.update { state ->
            val errorMessage = when {
                state.nickname.isBlank() -> "Nickname is required"
                state.roomCode.isBlank() -> "Room code is required"
                else -> null
            }

            state.copy(errorMessage = errorMessage)
        }
        return uiState.value.errorMessage == null
    }
    fun validateNickname(): Boolean {
        val errorMessage = if (uiState.value.nickname.isBlank()) {
            "Nickname is required"
        } else {
            null
        }

        _uiState.update { state ->
            state.copy(errorMessage = errorMessage)
        }

        return errorMessage == null
    }
}