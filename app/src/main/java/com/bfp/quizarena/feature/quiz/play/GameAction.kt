package com.bfp.quizarena.feature.quiz.play

sealed interface GameAction {
    data class JoinRoom(
        val roomCode: String,
        val nick: String
    ) : GameAction

    data class CreateRoom(
        val quizId: Long,
        val hostNick: String,
        val quizTitle: String? = null,
        val questionCount: Int? = null
    ) : GameAction

    data class RejoinRoom(
        val roomCode: String,
        val playerId: String,
        val token: String,
        val isHost: Boolean = false
    ) : GameAction

    data object StartGame : GameAction

    data class SubmitAnswer(
        val questionId: Long,
        val optionId: Long
    ) : GameAction

    data object NextQuestion : GameAction

    data object Disconnect : GameAction
}