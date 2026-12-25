package com.bfp.quizarena.data.remote.websocket.messages

import kotlinx.serialization.Serializable

@Serializable
data class RoundResultDto(
    val questionId: Long,
    val correctOptionIds: List<Long>,
    val distribution: Map<Long, List<PlayerQuestionChoiceDto>>,
    val leaderboard: List<RoundLeaderboardEntryDto>,
    val answeredCorrectly: Boolean?,
    val pointsEarned: Int
)

@Serializable
data class PlayerQuestionChoiceDto(
    val id: String,
    val nick: String
)