package com.bfp.quizarena.feature.quiz.play

import com.bfp.quizarena.data.remote.websocket.messages.ErrorDto
import com.bfp.quizarena.data.remote.websocket.messages.QuestionDto
import com.bfp.quizarena.data.remote.websocket.messages.RoomState
import com.bfp.quizarena.data.remote.websocket.messages.RoundLeaderboardEntryDto
import com.bfp.quizarena.data.remote.websocket.messages.RoundResultDto
import com.bfp.quizarena.data.remote.websocket.messages.ServerMessage

data class GameUiState(
    val roomState: RoomState = RoomState.LOBBY,
    val roomCode: String = "",
    val selectedQuizTitle: String? = null,
    val selectedQuizQuestionCount: Int? = null,
    val players: List<String> = emptyList(),
    val question: QuestionDto? = null,
    val roundResult: RoundResultDto? = null,
    val leaderboard: List<RoundLeaderboardEntryDto> = emptyList(),
    val isConnected: Boolean = false,
    val isHost: Boolean = false,
    val hostConnected: Boolean = true,
    val hostClosesAt: Long? = null,
    val error: ErrorDto? = null,
    val alreadyAnswered: Boolean = false,
    val isSubmittingAnswer: Boolean = false,
    val myScore: Int = 0,
    val isCreatingRoom: Boolean = false
)