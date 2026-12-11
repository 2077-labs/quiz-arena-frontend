package com.bfp.quizarena.data.remote.websocket.messages

import kotlinx.serialization.Serializable

@Serializable
data class QuestionDto(
    val id: Long,
    val timeLimitSec: Int,
    val points: Int,
    val position: Int,
    val text: String,
    val options: List<AnswerOptionDto>
)