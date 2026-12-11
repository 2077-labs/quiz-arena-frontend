package com.bfp.quizarena.data.remote.websocket.messages

import kotlinx.serialization.Serializable

@Serializable
data class RoundLeaderboardEntryDto(
    val nick: String,
    val score: Int
)