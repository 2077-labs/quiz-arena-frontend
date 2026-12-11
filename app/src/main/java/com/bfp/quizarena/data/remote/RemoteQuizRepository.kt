package com.bfp.quizarena.data.remote

import io.ktor.http.ContentType
import com.bfp.quizarena.data.remote.dto.CreateQuizRequest
import com.bfp.quizarena.data.remote.dto.PagedQuizzesResponse
import com.bfp.quizarena.data.remote.dto.QuizWithQuestionsDto
import com.bfp.quizarena.data.repository.QuizRepository
import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.contentType
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.call.body
import io.ktor.client.request.patch

class RemoteQuizRepository(
    private val httpClient: HttpClient
):  QuizRepository
{

    override suspend fun createQuiz(
        createQuizRequest: CreateQuizRequest
    ): Int
    {
        val response = httpClient.post("${ApiConfig.BASE_URL}/api/quizzes") {
            contentType(ContentType.Application.Json)
            setBody(createQuizRequest)
        }
        return response.status.value
    }

    override suspend fun getQuizzes(
        page: Int,
        size: Int,
        sort: List<String>,
        searchText: String?
    ): PagedQuizzesResponse {

        val response = httpClient.get(
            "${ApiConfig.BASE_URL}/api/quizzes"
        ) {
            parameter("page", page)
            parameter("size", size)

            sort.forEach { sortCriterion ->
                parameter("sort", sortCriterion)
            }

            searchText
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
                ?.let { query ->
                    parameter("searchText", query)
                }
        }

        return response.body<PagedQuizzesResponse>()
    }

    override suspend fun getQuizById(
        quizId: Long
    ): QuizWithQuestionsDto {

        val response = httpClient.get(
            "${ApiConfig.BASE_URL}/api/quizzes/$quizId"
        )

        return response.body<QuizWithQuestionsDto>()
    }
    override suspend fun updateQuiz(
        quizId: Long,
        createQuizRequest: CreateQuizRequest
    ): Int {
        val response = httpClient.patch(
            "${ApiConfig.BASE_URL}/api/quizzes/$quizId"
        ) {
            contentType(ContentType.Application.Json)
            setBody(createQuizRequest)
        }

        return response.status.value
    }
}