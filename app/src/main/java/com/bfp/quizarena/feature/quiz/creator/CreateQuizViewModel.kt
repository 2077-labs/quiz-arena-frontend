package com.bfp.quizarena.feature.quiz.creator

import androidx.lifecycle.ViewModel
import com.bfp.quizarena.feature.quiz.creator.model.AnswerDraft
import com.bfp.quizarena.feature.quiz.creator.model.QuestionDraft
import com.bfp.quizarena.feature.quiz.creator.model.QuizDraft
import com.bfp.quizarena.feature.quiz.model.QuestionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import com.bfp.quizarena.data.repository.QuizRepository
import com.bfp.quizarena.data.remote.dto.CreateAnswerRequest
import com.bfp.quizarena.data.remote.dto.CreateQuestionRequest
import com.bfp.quizarena.data.remote.dto.CreateQuizRequest
import androidx.lifecycle.viewModelScope
import com.bfp.quizarena.data.remote.dto.QuizWithQuestionsDto
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

class CreateQuizViewModel(
    private val quizRepository: QuizRepository
) : ViewModel()
{
    private val _uiState = MutableStateFlow<CreateQuizUiState>(CreateQuizUiState())
    val uiState: StateFlow<CreateQuizUiState> = _uiState.asStateFlow()

    fun onAction(action: CreateQuizAction) {
        when(action)
        {
            is CreateQuizAction.TitleChanged -> {
                _uiState.update { state ->
                    state.copy(
                        quiz = state.quiz.copy(
                            title = action.title
                        ),
                        errorMessage = null
                    )
                }
            }
            is CreateQuizAction.DescriptionChanged -> {
                _uiState.update { state ->
                    state.copy(
                        quiz = state.quiz.copy(
                            description = action.description
                        ),
                        errorMessage = null
                    )
                }
            }
            is CreateQuizAction.AddQuestion -> {
                _uiState.update { state ->
                    val newQuestion = QuestionDraft(
                        type = action.questionType,
                        options = listOf(AnswerDraft(), AnswerDraft())
                    )
                    val newQuestionList = state.quiz.questions + newQuestion
                    state.copy(
                        quiz = state.quiz.copy(
                            questions = newQuestionList
                        ),
                        errorMessage = null
                    )
                }
            }
            is CreateQuizAction.QuestionTextChanged -> {
                _uiState.update { state ->
                    val updatedQuestions = state.quiz.questions.map { question ->
                        if (action.questionId == question.id)
                        {
                            question.copy(text = action.text)
                        } else {
                            question
                        }
                    }
                    state.copy(
                        quiz = state.quiz.copy(
                            questions = updatedQuestions
                        ),
                        errorMessage = null
                    )
                }
            }
            is CreateQuizAction.AnswerTextChanged -> {
                _uiState.update { state ->
                    val updatedQuestions = state.quiz.questions.map { question ->
                        if (action.questionId == question.id)
                        {
                            val updatedOptions = question.options.map { answer ->
                                if (action.answerId == answer.id)
                                {
                                    answer.copy(text = action.text)
                                } else {
                                    answer
                                }
                            }
                            question.copy(options = updatedOptions)
                        } else {
                            question
                        }
                    }
                    state.copy(
                        quiz = state.quiz.copy(
                            questions = updatedQuestions
                        ),
                        errorMessage = null
                    )
                }
            }
            is CreateQuizAction.AnswerCorrectnessChanged -> {
                _uiState.update { state ->
                    val updatedQuestions = state.quiz.questions.map { question ->
                        if (action.questionId == question.id)
                        {
                            val updatedOptions = question.options.map { answer ->
                                if (action.answerId == answer.id)
                                {
                                    answer.copy(isCorrect = action.isCorrect)
                                } else if (
                                    question.type == QuestionType.SINGLE_CHOICE &&
                                    action.isCorrect
                                ) {
                                    answer.copy(isCorrect = false)
                                } else {
                                    answer
                                }
                            }
                            question.copy(options = updatedOptions)
                        } else {
                            question
                        }
                    }
                    state.copy(
                        quiz = state.quiz.copy(
                            questions = updatedQuestions
                        ),
                        errorMessage = null
                    )
                }
            }
            is CreateQuizAction.RemoveQuestion -> {
                _uiState.update { state ->
                    val updatedQuestions = state.quiz.questions.filterNot { question ->
                        question.id == action.questionId
                    }
                    state.copy(
                        quiz = state.quiz.copy(
                            questions = updatedQuestions
                        ),
                        errorMessage = null
                    )
                }
            }
            is CreateQuizAction.RemoveAnswer -> {
                _uiState.update { state ->
                    val updatedQuestions = state.quiz.questions.map { question ->
                        if (question.id == action.questionId)
                        {
                            if (question.options.size > 2) {
                                question.copy(
                                    options = question.options.filterNot { answer ->
                                        answer.id == action.answerId
                                    }
                                )
                            } else {
                                question
                            }
                        } else {
                            question
                        }
                    }
                    state.copy(
                        quiz = state.quiz.copy(
                            questions = updatedQuestions
                        ),
                        errorMessage = null
                    )
                }
            }
            is CreateQuizAction.AddAnswer -> {
                _uiState.update { state ->
                    val newAnswer = AnswerDraft()
                    val updatedQuestions = state.quiz.questions.map { question ->
                        if (question.id == action.questionId)
                        {
                            question.copy(
                                options = question.options + newAnswer
                            )
                        } else {
                            question
                        }
                    }
                    state.copy(
                        quiz = state.quiz.copy(
                            questions = updatedQuestions
                        ),
                        errorMessage = null
                    )
                }
            }
            is CreateQuizAction.ReorderQuestions -> {
                _uiState.update { state ->
                    val updatedQuestions = state.quiz.questions.toMutableList()
                    val movedQuestion = updatedQuestions.removeAt(action.fromIndex)
                    updatedQuestions.add(action.toIndex, movedQuestion)
                    state.copy(
                        quiz = state.quiz.copy(
                            questions = updatedQuestions
                        )
                    )
                }
            }
            is CreateQuizAction.LoadQuiz -> {
                loadQuiz(action.quizId)
            }
            CreateQuizAction.SuccessMessageConsumed -> {
                _uiState.update { state ->
                    state.copy(successMessage = null)
                }
            }
            CreateQuizAction.SaveQuiz -> {
                val quiz = _uiState.value.quiz
                val editingQuizId = _uiState.value.editingQuizId
                val validationError = validateQuiz(quiz)
                if (validationError != null) {
                    _uiState.update { state ->
                        state.copy(
                            errorMessage = validationError,
                            successMessage = null
                        )
                    }
                } else {
                    _uiState.update { state ->
                        state.copy(errorMessage = null)
                    }
                    viewModelScope.launch {
                        _uiState.update { state ->
                            state.copy(
                                isSaving = true,
                                errorMessage = null,
                                successMessage = null
                            )
                        }
                        try {
                            val statusCode = if (editingQuizId == null) {
                                quizRepository.createQuiz(
                                    createQuizRequest = toCreateQuizRequest(quiz)
                                )
                            } else {
                                quizRepository.updateQuiz(
                                    quizId = editingQuizId,
                                    createQuizRequest = toCreateQuizRequest(quiz)
                                )
                            }

                            val expectedStatusCode = if (editingQuizId == null) {
                                201
                            } else {
                                200
                            }

                            if (statusCode == expectedStatusCode) {
                                _uiState.update { state ->
                                    state.copy(
                                        quiz = QuizDraft(),
                                        editingQuizId = null,
                                        isSaving = false,
                                        errorMessage = null,
                                        successMessage = "Quiz saved successfully!"
                                    )
                                }
                            } else {
                                _uiState.update { state ->
                                    state.copy(
                                        isSaving = false,
                                        errorMessage = "Failed to save quiz. HTTP code: $statusCode",
                                        successMessage = null
                                    )
                                }
                            }
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            _uiState.update { state ->
                                state.copy(
                                    isSaving = false,
                                    errorMessage = "Something went wrong. Please try again.",
                                    successMessage = null
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private fun toCreateQuizRequest(
        quiz: QuizDraft
    ): CreateQuizRequest {
        return CreateQuizRequest(
            title = quiz.title,
            description = quiz.description,
            questions = quiz.questions.map { question ->
                CreateQuestionRequest(
                    text = question.text,
                    options = question.options.map { answer ->
                        CreateAnswerRequest(
                            text = answer.text,
                            correct = answer.isCorrect
                        )
                    }
                )
            }
        )
    }
    private fun validateQuiz(quiz: QuizDraft): String? {
        if (quiz.title.isBlank()) {
            return "Enter a quiz title."
        }

        if (quiz.description.isBlank()) {
            return "Enter a quiz description."
        }

        if (quiz.questions.isEmpty()) {
            return "Add at least one question."
        }

        for ((questionIndex, question) in quiz.questions.withIndex()) {
            val questionNumber = questionIndex + 1

            if (question.text.isBlank()) {
                return "Enter the text for question $questionNumber."
            }

            if (question.options.size < 2) {
                return "Question $questionNumber must have at least two answers."
            }

            for ((answerIndex, answer) in question.options.withIndex()) {
                if (answer.text.isBlank()) {
                    val answerNumber = answerIndex + 1
                    return "Enter answer $answerNumber for question $questionNumber."
                }
            }

            val correctAnswersCount = question.options.count { answer ->
                answer.isCorrect
            }

            when (question.type) {
                QuestionType.SINGLE_CHOICE -> {
                    if (correctAnswersCount != 1) {
                        return "Question $questionNumber must have exactly one correct answer."
                    }
                }

                QuestionType.MULTIPLE_CHOICE -> {
                    if (correctAnswersCount < 2) {
                        return "Question $questionNumber must have at least two correct answers."
                    }
                }
            }
        }
        return null
    }
    private fun loadQuiz(
        quizId: Long
    ) {
        _uiState.update { state ->
            state.copy(
                isLoadingQuiz = true,
                errorMessage = null
            )
        }
        viewModelScope.launch {
            try {
                val response = quizRepository.getQuizById(quizId)
                val quizDraft = response.toQuizDraft()
                _uiState.update { state ->
                    state.copy(
                        quiz = quizDraft,
                        editingQuizId = quizId,
                        errorMessage = null
                    )
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { state ->
                    state.copy(
                        errorMessage = e.message ?: "Failed to load quiz"
                    )
                }
            } finally {
                _uiState.update { state ->
                    state.copy(
                        isLoadingQuiz = false
                    )
                }
            }
        }
    }
    private fun QuizWithQuestionsDto.toQuizDraft(): QuizDraft {
        return QuizDraft(
            title = title.orEmpty(),
            description = description.orEmpty(),
            questions = questions.map { question ->

                val correctAnswersCount = question.options.count {
                    it.correct == true
                }

                QuestionDraft(
                    type = if (correctAnswersCount > 1) {
                        QuestionType.MULTIPLE_CHOICE
                    } else {
                        QuestionType.SINGLE_CHOICE
                    },
                    text = question.text.orEmpty(),
                    remoteId = question.id,
                    options = question.options.map { answer ->
                        AnswerDraft(
                            text = answer.text.orEmpty(),
                            isCorrect = answer.correct ?: false,
                            remoteId = answer.id
                        )
                    }
                )
            }
        )
    }
}