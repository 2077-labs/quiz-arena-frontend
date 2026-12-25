package com.bfp.quizarena.data.remote.websocket.messages

import kotlinx.serialization.Serializable

@Serializable
data class QuestionDto(
    val questionId: Long,
    val index: Int,
    val totalQuestions: Int,
    val text: String,
    val options: List<AnswerOptionDto>,
    val endsAt: Long,
    val serverNow: Long
)