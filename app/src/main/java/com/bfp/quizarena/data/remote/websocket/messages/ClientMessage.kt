package com.bfp.quizarena.data.remote.websocket.messages

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed interface ClientMessage {
    @Serializable
    @SerialName("join")
    data class Join(val roomCode: String, val nick: String) : ClientMessage
    @Serializable
    @SerialName("rejoin")
    data class Rejoin(val roomCode: String, val playerId: String, val token: String) : ClientMessage
    @Serializable
    @SerialName("start_game")
    object StartGame : ClientMessage

    @Serializable
    @SerialName("submit_answer")
    data class SubmitAnswer(
        val questionId: Long,
        val optionId: Long
    ) : ClientMessage

    @Serializable
    @SerialName("next_question")
    object NextQuestion : ClientMessage
}