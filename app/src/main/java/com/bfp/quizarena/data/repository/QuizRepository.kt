package com.bfp.quizarena.data.repository

import com.bfp.quizarena.data.remote.dto.CreateQuizRequest
import com.bfp.quizarena.data.remote.dto.PagedQuizzesResponse
import com.bfp.quizarena.data.remote.dto.QuizWithQuestionsDto

interface QuizRepository {
    suspend fun createQuiz(createQuizRequest: CreateQuizRequest): Int
    suspend fun getQuizzes(
        page: Int = 0,
        size: Int = 10,
        sort: List<String> = listOf("id,ASC"),
        searchText: String? = null
    ) : PagedQuizzesResponse
    suspend fun getQuizById(
        quizId: Long
    ): QuizWithQuestionsDto
    suspend fun updateQuiz(
        quizId: Long,
        createQuizRequest: CreateQuizRequest
    ): Int
}