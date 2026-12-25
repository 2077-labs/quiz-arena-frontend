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
import com.bfp.quizarena.data.local.GameSessionStorage


class GameViewModel(
    private val quizWebSocketClient: QuizWebSocketClient,
    private val roomRepository: RoomRepository,
    private val gameSessionStorage: GameSessionStorage
) : ViewModel() {
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()
    private var isJoinInProgress = false
    private var isRoomCreationInProgress = false
    private var messageListenerJob: Job? = null

    init {
        val savedSession = gameSessionStorage.getSession()

        if (savedSession != null && savedSession.gameStarted) {
            Log.d(
                "GameViewModel",
                "Odnaleziono sesję trwającej gry: ${savedSession.roomCode}"
            )

            onAction(
                GameAction.RejoinRoom(
                    roomCode = savedSession.roomCode,
                    playerId = savedSession.playerId,
                    token = savedSession.token,
                    isHost = savedSession.isHost
                )
            )
        } else {
            if (savedSession != null) {
                Log.d(
                    "GameViewModel",
                    "Zapisana sesja dotyczy lobby. Usuwam ją."
                )
                gameSessionStorage.clear()
            } else {
                Log.d(
                    "GameViewModel",
                    "Brak zapisanej sesji pokoju"
                )
            }
        }
    }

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
                    gameSessionStorage.clear()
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

                _uiState.update { state ->
                    state.copy(
                        isHost = false
                    )
                }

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

                _uiState.update { state ->
                    state.copy(
                        isCreatingRoom = true,
                        error = null
                    )
                }

                viewModelScope.launch {
                    try {
                        val response = roomRepository.createRoom(
                            CreateRoomRequest(
                                quizId = action.quizId,
                                hostNick = action.hostNick
                            )
                        )

                        gameSessionStorage.save(
                            roomCode = response.roomCode,
                            playerId = response.playerId,
                            token = response.token,
                            isHost = true
                        )

                        _uiState.update { state ->
                            state.copy(
                                selectedQuizTitle = action.quizTitle,
                                selectedQuizQuestionCount = action.questionCount,
                                isHost = true
                            )
                        }

                        Log.d(
                            "GameViewModel",
                            "Utworzono pokój: ${response.roomCode}"
                        )

                        onAction(
                            GameAction.RejoinRoom(
                                roomCode = response.roomCode,
                                playerId = response.playerId,
                                token = response.token,
                                isHost = true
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
                                isCreatingRoom = false,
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
            GameAction.NextQuestion -> {
            val currentState = _uiState.value

            if (
                !currentState.isHost ||
                !currentState.isConnected ||
                currentState.roomState != RoomState.RESULT
            ) {
                return
            }

            viewModelScope.launch {
                try {
                    quizWebSocketClient.sendMessage(
                        ClientMessage.NextQuestion
                    )

                    Log.d(
                        "GameViewModel",
                        "Wysłano wiadomość NextQuestion"
                    )

                } catch (e: Exception) {
                    Log.e(
                        "GameViewModel",
                        "Błąd przechodzenia do następnego pytania",
                        e
                    )

                    _uiState.update { state ->
                        state.copy(
                            error = ErrorDto(
                                code = "NEXT_QUESTION_FAILED",
                                message = e.message
                                    ?: "Nie udało się przejść do następnego pytania",
                                validationErrors = emptyMap()
                            )
                        )
                    }
                }
            }
        }
            is GameAction.RejoinRoom -> {
                if (isJoinInProgress || _uiState.value.isConnected) {
                    Log.d("GameViewModel", "Pomijam ponowne dołączenie")
                    return
                }

                isJoinInProgress = true

                _uiState.update {
                    it.copy(
                        roomCode = action.roomCode,
                        isHost = action.isHost,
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
            GameAction.StartGame -> {
                if (!_uiState.value.isHost || !_uiState.value.isConnected) {
                    return
                }

                viewModelScope.launch {
                    try {
                        quizWebSocketClient.sendMessage(
                            ClientMessage.StartGame
                        )

                        Log.d(
                            "GameViewModel",
                            "Wysłano wiadomość StartGame"
                        )

                    } catch (e: Exception) {
                        Log.e(
                            "GameViewModel",
                            "Błąd podczas rozpoczynania gry",
                            e
                        )

                        _uiState.update { state ->
                            state.copy(
                                error = ErrorDto(
                                    code = "START_GAME_FAILED",
                                    message = e.message ?: "Nie udało się rozpocząć gry",
                                    validationErrors = emptyMap()
                                )
                            )
                        }
                    }
                }
            }
            is GameAction.SubmitAnswer -> {
                val currentState = _uiState.value
                val currentQuestion = currentState.question

                if (
                    !currentState.isConnected ||
                    currentState.roomState != RoomState.QUESTION ||
                    currentState.alreadyAnswered ||
                    currentState.isSubmittingAnswer ||
                    currentQuestion == null ||
                    currentQuestion.questionId != action.questionId
                ) {
                    return
                }

                _uiState.update {
                    it.copy(
                        isSubmittingAnswer = true,
                        error = null
                    )
                }

                viewModelScope.launch {
                    try {
                        quizWebSocketClient.sendMessage(
                            ClientMessage.SubmitAnswer(
                                questionId = action.questionId,
                                optionId = action.optionId
                            )
                        )

                        Log.d(
                            "GameViewModel",
                            "Wysłano odpowiedź: ${action.optionId}"
                        )

                    } catch (e: Exception) {
                        Log.e(
                            "GameViewModel",
                            "Błąd wysyłania odpowiedzi",
                            e
                        )

                        _uiState.update {
                            it.copy(
                                isSubmittingAnswer = false,
                                error = ErrorDto(
                                    code = "SUBMIT_ANSWER_FAILED",
                                    message = e.message ?: "Nie udało się wysłać odpowiedzi",
                                    validationErrors = emptyMap()
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    private suspend fun listenToMessages() {
        quizWebSocketClient.incomingMessages().collect { message ->
            Log.d("GameViewModel", "Odebrano z serwera: $message")
            when (message) {
                is ServerMessage.AnswerAck -> {
                    _uiState.update { state ->
                        state.copy(
                            alreadyAnswered = true,
                            isSubmittingAnswer = false
                        )
                    }
                }
                is ServerMessage.ErrorMsg -> {
                    isJoinInProgress = false

                    _uiState.update { state ->
                        state.copy(
                            error = message.error,
                            isCreatingRoom = false,
                            isSubmittingAnswer = false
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

                    gameSessionStorage.save(
                        roomCode = message.roomCode,
                        playerId = message.playerId,
                        token = message.token
                    )

                    _uiState.update { state ->
                        state.copy(
                            isConnected = true,
                            roomCode = message.roomCode,
                            isCreatingRoom = false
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
                        gameSessionStorage.markGameStarted()
                        state.copy(
                            roomState = RoomState.QUESTION,
                            question = message.question,
                            alreadyAnswered = false,
                            isSubmittingAnswer = false,
                            roundResult = null,
                            error = null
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
                            isConnected = true,
                            isCreatingRoom = false,
                            roundResult = message.snapshot.lastResult,
                            hostConnected =  message.snapshot.hostConnected,
                            hostClosesAt = null,
                        )
                    }
                }
                is ServerMessage.RoundResult -> {
                    _uiState.update { state ->
                        state.copy(
                            roomState = RoomState.RESULT,
                            roundResult = message.roundResult,
                            leaderboard = message.roundResult.leaderboard,
                            isSubmittingAnswer = false
                        )
                    }
                }
                is ServerMessage.HostStatus -> {
                    _uiState.update { state ->
                        state.copy(
                            hostConnected = message.connected,
                            hostClosesAt = message.closesAt
                        )
                    }
                }
                is ServerMessage.RoomClosed -> {
                    _uiState.update { state ->
                        state.copy(
                            isConnected = false,
                            error = ErrorDto(
                                code = "ROOM_CLOSED",
                                message = "Pokój został zamknięty: ${message.reason}",
                                validationErrors = emptyMap()
                            )
                        )
                    }
                }
            }
        }
    }
}