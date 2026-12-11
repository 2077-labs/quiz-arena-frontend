package com.bfp.quizarena.data.remote.websocket.messages

import kotlinx.serialization.Serializable

@Serializable
data class AnswerOptionDto(
    val id: Long,
    val text: String,
    val position: Int,
    val correct: Boolean
)