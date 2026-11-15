package com.bfp.quizarena.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class QuizWithQuestionsDto(
    val id: Long? = null,
    val title: String? = null,
    val description: String? = null,
    val questions: List<QuestionDto> = emptyList()
)

@Serializable
data class QuestionDto(
    val id: Long? = null,
    val timeLimitSec: Int? = null,
    val points: Int? = null,
    val position: Int? = null,
    val text: String? = null,
    val options: List<AnswerOptionDto> = emptyList()
)

@Serializable
data class AnswerOptionDto(
    val id: Long? = null,
    val text: String? = null,
    val position: Int? = null,
    val correct: Boolean? = null
)