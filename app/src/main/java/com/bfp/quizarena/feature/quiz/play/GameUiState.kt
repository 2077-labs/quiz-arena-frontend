package com.bfp.quizarena.feature.quiz.play

import com.bfp.quizarena.data.remote.websocket.messages.ErrorDto
import com.bfp.quizarena.data.remote.websocket.messages.QuestionDto
import com.bfp.quizarena.data.remote.websocket.messages.RoomState
import com.bfp.quizarena.data.remote.websocket.messages.RoundLeaderboardEntryDto
import com.bfp.quizarena.data.remote.websocket.messages.ServerMessage

data class GameUiState(
    val roomState: RoomState = RoomState.LOBBY,
    val roomCode: String = "",
    val players: List<String> = emptyList(),
    val question: QuestionDto? = null,
    val roundResult: ServerMessage.RoundResult? = null,
    val leaderboard: List<RoundLeaderboardEntryDto> = emptyList(),
    val isConnected: Boolean = false,
    val error: ErrorDto? = null,
    val alreadyAnswered: Boolean = false,
    val myScore: Int = 0
)