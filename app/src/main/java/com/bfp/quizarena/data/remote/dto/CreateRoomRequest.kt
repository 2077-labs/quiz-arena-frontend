package com.bfp.quizarena.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class CreateRoomRequest(
    val quizId: Long,
    val hostNick: String
)