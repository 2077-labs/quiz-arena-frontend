package com.bfp.quizarena.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class PagedQuizzesResponse(
    val totalElements: Long? = null,
    val totalPages: Int? = null,
    val pageSize: Int? = null,
    val content: List<QuizDto> = emptyList()
)