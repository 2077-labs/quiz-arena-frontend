package com.bfp.quizarena.data.repository

import com.bfp.quizarena.data.remote.dto.AnswerOptionDto
import com.bfp.quizarena.data.remote.dto.CreateQuizRequest
import com.bfp.quizarena.data.remote.dto.PagedQuizzesResponse
import com.bfp.quizarena.data.remote.dto.QuestionDto
import com.bfp.quizarena.data.remote.dto.QuizDto
import com.bfp.quizarena.data.remote.dto.QuizWithQuestionsDto

class FakeQuizRepository : QuizRepository {
    private val savedQuizzes = mutableListOf<CreateQuizRequest>()

    override suspend fun createQuiz(
        createQuizRequest: CreateQuizRequest
    ): Int {
        savedQuizzes.add(createQuizRequest)

        return 201
    }

    override suspend fun updateQuiz(
        quizId: Long,
        createQuizRequest: CreateQuizRequest
    ): Int {
        if (quizId <= 0 || quizId > savedQuizzes.size.toLong()) {
            return 404
        }
        val index = (quizId - 1).toInt()

        savedQuizzes[index] = createQuizRequest

        return 200
    }
    override suspend fun getQuizzes(
        page: Int,
        size: Int,
        sort: List<String>,
        searchText: String?
    ): PagedQuizzesResponse {

        val quizzes = savedQuizzes.mapIndexed { index, quiz ->
            QuizDto(
                id = (index + 1).toLong(),
                title = quiz.title,
                totalQuestions = quiz.questions.size
            )
        }

        val query = searchText?.trim()

        val filteredQuizzes = if (query.isNullOrEmpty()) {
            quizzes
        } else {
            quizzes.filter { quiz ->
                quiz.title.orEmpty().contains(
                    query,
                    ignoreCase = true
                )
            }
        }

        val sortedQuizzes = filteredQuizzes.sortedWith(
            Comparator { first, second ->
                var result = 0

                for (criterion in sort) {
                    val parts = criterion.split(",", limit = 2)
                    val field = parts[0].trim()

                    val descending = parts.getOrNull(1)
                        ?.trim()
                        ?.equals("desc", ignoreCase = true) == true

                    result = when (field) {
                        "id" -> (first.id ?: 0L).compareTo(
                            second.id ?: 0L
                        )

                        "title" -> first.title.orEmpty().compareTo(
                            second.title.orEmpty(),
                            ignoreCase = true
                        )

                        "totalQuestions" -> (
                                first.totalQuestions ?: 0
                                ).compareTo(
                                second.totalQuestions ?: 0
                            )

                        else -> 0
                    }

                    if (result != 0) {
                        if (descending) {
                            result = -result
                        }
                        break
                    }
                }

                result
            }
        )

        val safePage = page.coerceAtLeast(0)
        val safeSize = size.coerceAtLeast(1)

        val fromIndex = (
                safePage.toLong() * safeSize
                ).coerceAtMost(sortedQuizzes.size.toLong()).toInt()

        val pageContent = sortedQuizzes
            .drop(fromIndex)
            .take(safeSize)

        val totalElements = filteredQuizzes.size

        val totalPages = (
                (totalElements.toLong() + safeSize - 1) / safeSize
                ).toInt()

        return PagedQuizzesResponse(
            totalElements = totalElements.toLong(),
            totalPages = totalPages,
            pageSize = safeSize,
            content = pageContent
        )
    }

    override suspend fun getQuizById(
        quizId: Long
    ): QuizWithQuestionsDto {

        if (quizId <= 0 || quizId > savedQuizzes.size.toLong()) {
            throw NoSuchElementException("Quiz not found")
        }

        val quiz = savedQuizzes[(quizId - 1).toInt()]

        return QuizWithQuestionsDto(
            id = quizId,
            title = quiz.title,
            description = quiz.description,
            questions = quiz.questions.mapIndexed { questionIndex, question ->

                QuestionDto(
                    id = (questionIndex + 1).toLong(),
                    position = questionIndex,
                    text = question.text,
                    options = question.options.mapIndexed { answerIndex, answer ->

                        AnswerOptionDto(
                            id = (answerIndex + 1).toLong(),
                            text = answer.text,
                            position = answerIndex,
                            correct = answer.correct
                        )
                    }
                )
            }
        )
    }
}