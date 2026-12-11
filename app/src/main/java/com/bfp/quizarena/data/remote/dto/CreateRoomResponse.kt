package com.bfp.quizarena.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class CreateRoomResponse(
    val roomCode: String,
    val playerId: String,
    val token: String
)