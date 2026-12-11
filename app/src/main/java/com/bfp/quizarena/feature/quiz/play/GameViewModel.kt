package com.bfp.quizarena.feature.quiz.play

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bfp.quizarena.data.remote.websocket.QuizWebSocketClient
import com.bfp.quizarena.data.remote.websocket.messages.ClientMessage
import com.bfp.quizarena.data.remote.websocket.messages.RoomState
import com.bfp.quizarena.data.remote.websocket.messages.ServerMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import android.util.Log
import kotlinx.coroutines.Job
import com.bfp.quizarena.data.repository.RoomRepository
import com.bfp.quizarena.data.remote.dto.CreateRoomRequest
import com.bfp.quizarena.data.remote.websocket.messages.ErrorDto

class GameViewModel(
    private val quizWebSocketClient: QuizWebSocketClient,
    private val roomRepository: RoomRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()
    private var isJoinInProgress = false
    private var isRoomCreationInProgress = false
    private var messageListenerJob: Job? = null

    fun onAction(action: GameAction) {
        when(action) {
            GameAction.Disconnect -> {
                viewModelScope.launch {
                    messageListenerJob?.cancel()
                    messageListenerJob = null

                    isJoinInProgress = false

                    try {
                        quizWebSocketClient.disconnect()
                    } catch (e: Exception) {
                        Log.e(
                            "GameViewModel",
                            "Błąd podczas rozłączania WebSocket",
                            e
                        )
                    } finally {
                        _uiState.value = GameUiState()
                    }
                }
            }

            is GameAction.JoinRoom -> {
                if (isJoinInProgress || _uiState.value.isConnected) {
                    Log.d("GameViewModel", "Pomijam ponowne dołączenie")
                    return
                }

                isJoinInProgress = true

                viewModelScope.launch {
                    try {
                        if (messageListenerJob?.isActive != true) {
                            Log.d("GameViewModel", "1. Rozpoczynam połączenie")

                            quizWebSocketClient.connect()

                            Log.d("GameViewModel", "2. Połączono z WebSocket")

                            messageListenerJob = viewModelScope.launch {
                                listenToMessages()
                            }
                        }

                        quizWebSocketClient.sendMessage(
                            ClientMessage.Join(
                                roomCode = action.roomCode,
                                nick = action.nick
                            )
                        )

                        Log.d("GameViewModel", "3. Wysłano wiadomość Join")

                    } catch (e: Exception) {
                        isJoinInProgress = false
                        messageListenerJob?.cancel()
                        messageListenerJob = null

                        Log.e("GameViewModel", "Błąd dołączania do pokoju", e)
                    }
                }
            }
            is GameAction.CreateRoom -> {
                if (
                    isRoomCreationInProgress ||
                    isJoinInProgress ||
                    _uiState.value.isConnected
                ) {
                    Log.d("GameViewModel", "Tworzenie pokoju już trwa")
                    return
                }

                isRoomCreationInProgress = true

                viewModelScope.launch {
                    try {
                        val response = roomRepository.createRoom(
                            CreateRoomRequest(
                                quizId = action.quizId,
                                hostNick = action.hostNick
                            )
                        )

                        Log.d(
                            "GameViewModel",
                            "Utworzono pokój: ${response.roomCode}"
                        )

                        onAction(
                            GameAction.RejoinRoom(
                                roomCode = response.roomCode,
                                playerId = response.playerId,
                                token = response.token
                            )
                        )

                    } catch (e: Exception) {
                        Log.e(
                            "GameViewModel",
                            "Błąd podczas tworzenia pokoju",
                            e
                        )
                        _uiState.update {
                            it.copy(
                                error = ErrorDto(
                                    code = "ROOM_CREATION_FAILED",
                                    message = e.message ?: "Nie udało się utworzyć pokoju",
                                    validationErrors = emptyMap()
                                )
                            )
                        }
                    } finally {
                        isRoomCreationInProgress = false
                    }
                }
            }
            GameAction.NextQuestion -> TODO()
            is GameAction.RejoinRoom -> {
                if (isJoinInProgress || _uiState.value.isConnected) {
                    Log.d("GameViewModel", "Pomijam ponowne dołączenie")
                    return
                }

                isJoinInProgress = true

                _uiState.update {
                    it.copy(
                        roomCode = action.roomCode,
                        error = null
                    )
                }

                viewModelScope.launch {
                    try {
                        if (messageListenerJob?.isActive != true) {
                            quizWebSocketClient.connect()

                            messageListenerJob = viewModelScope.launch {
                                listenToMessages()
                            }
                        }

                        quizWebSocketClient.sendMessage(
                            ClientMessage.Rejoin(
                                roomCode = action.roomCode,
                                playerId = action.playerId,
                                token = action.token
                            )
                        )

                        Log.d("GameViewModel", "Wysłano wiadomość Rejoin")

                    } catch (e: Exception) {
                        isJoinInProgress = false
                        messageListenerJob?.cancel()
                        messageListenerJob = null

                        Log.e(
                            "GameViewModel",
                            "Błąd ponownego dołączania do pokoju",
                            e
                        )
                    }
                }
            }
            GameAction.StartGame -> TODO()
            is GameAction.SubmitAnswer -> TODO()
        }
    }

    private suspend fun listenToMessages() {
        quizWebSocketClient.incomingMessages().collect { message ->
            Log.d("GameViewModel", "Odebrano z serwera: $message")
            when (message) {
                is ServerMessage.AnswerAck -> {
                    _uiState.update { state ->
                        state.copy(
                            alreadyAnswered = true
                        )
                    }
                }
                is ServerMessage.ErrorMsg -> {
                    isJoinInProgress = false

                    _uiState.update { state ->
                        state.copy(
                            error = message.error
                        )
                    }
                }
                is ServerMessage.GameOver -> {
                    _uiState.update { state ->
                        state.copy(
                            roomState = RoomState.FINISHED,
                            leaderboard = message.leaderboard
                        )
                    }
                }
                is ServerMessage.Joined -> {
                    isJoinInProgress = false

                    _uiState.update { state ->
                        state.copy(
                            isConnected = true,
                            roomCode = message.roomCode
                        )
                    }
                }
                is ServerMessage.LobbyUpdate -> {
                    _uiState.update { state ->
                        state.copy(
                            players = message.nicks
                        )
                    }
                }
                is ServerMessage.QuestionMsg -> {
                    _uiState.update { state ->
                        state.copy(
                            roomState = RoomState.QUESTION,
                            question = message.question,
                            alreadyAnswered = false
                        )
                    }
                }
                is ServerMessage.RejoinSnapshot -> {
                    isJoinInProgress = false

                    _uiState.update { state ->
                        state.copy(
                            roomState = message.snapshot.roomState,
                            question = message.snapshot.question,
                            alreadyAnswered = message.snapshot.alreadyAnswered,
                            myScore = message.snapshot.myScore,
                            leaderboard = message.snapshot.leaderboard,
                            isConnected = true
                        )
                    }
                }
                is ServerMessage.RoundResult -> {
                    _uiState.update { state ->
                        state.copy(
                            roomState = RoomState.RESULT,
                            roundResult = message,
                            leaderboard = message.leaderboard
                        )
                    }
                }
                is ServerMessage.HostStatus -> {
                    Log.d(
                        "GameViewModel",
                        "Status hosta: ${message.connected}"
                    )
                    
                }
            }
        }
    }
}