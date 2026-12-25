package com.bfp.quizarena.data.remote.websocket.messages

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed interface ServerMessage {

    @Serializable
    @SerialName("joined")
    data class Joined(
        val playerId: String,
        val token: String,
        val roomCode: String
    ) : ServerMessage

    @Serializable
    @SerialName("lobby_update")
    data class LobbyUpdate(
        val nicks: List<String>
    ) : ServerMessage

    @Serializable
    @SerialName("question")
    data class QuestionMsg(
        val question: QuestionDto
    ) : ServerMessage

    @Serializable
    @SerialName("answer_ack")
    data class AnswerAck(
        val questionId: Long
    ) : ServerMessage

    @Serializable
    @SerialName("round_result")
    data class RoundResult(
        val roundResult: RoundResultDto
    ) : ServerMessage

    @Serializable
    @SerialName("game_over")
    data class GameOver(
        val leaderboard: List<RoundLeaderboardEntryDto>
    ) : ServerMessage

    @Serializable
    @SerialName("rejoin_snapshot")
    data class RejoinSnapshot(
        val snapshot: RejoinSnapshotData
    ) : ServerMessage

    @Serializable
    @SerialName("error")
    data class ErrorMsg(
        val error: ErrorDto
    ) : ServerMessage

    @Serializable
    @SerialName("host_status")
    data class HostStatus(
        val connected: Boolean,
        val closesAt: Long? = null
    ) : ServerMessage

    @Serializable
    @SerialName("room_closed")
    data class RoomClosed(
        val reason: String
    ) : ServerMessage
}

@Serializable
data class RejoinSnapshotData(
    val roomState: RoomState,
    val question: QuestionDto?,
    val alreadyAnswered: Boolean,
    val myScore: Int,
    val leaderboard: List<RoundLeaderboardEntryDto>,
    val lastResult: RoundResultDto? = null,
    val hostConnected: Boolean = false
)