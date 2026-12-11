package com.bfp.quizarena.feature.quiz.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bfp.quizarena.data.repository.QuizRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class QuizDetailsViewModel(
    private val quizRepository: QuizRepository,
    private val quizId: Long
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuizDetailsUiState())

    val uiState: StateFlow<QuizDetailsUiState> = _uiState.asStateFlow()

    init {
        loadQuizDetails()
    }

    private fun loadQuizDetails() {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            try {
                val quiz = quizRepository.getQuizById(quizId)

                _uiState.update { state ->
                    state.copy(
                        title = quiz.title ?: "",
                        description = quiz.description ?: "",
                        questionCount = quiz.questions.size
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { state ->
                    state.copy(
                        errorMessage = e.message ?: "Failed to load quiz details"
                    )
                }
            } finally {
                _uiState.update { state ->
                    state.copy(isLoading = false)
                }
            }
        }
    }
}