package com.bfp.quizarena.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class QuizDto(
    val id: Long? = null,
    val title: String? = null,
    val totalQuestions: Int? = null
)