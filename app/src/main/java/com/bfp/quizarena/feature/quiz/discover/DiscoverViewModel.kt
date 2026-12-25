package com.bfp.quizarena.feature.quiz.discover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bfp.quizarena.data.repository.QuizRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

class DiscoverViewModel(
    private val quizRepository: QuizRepository
) : ViewModel()
{
    private var searchJob: Job? = null
    private val _uiState = MutableStateFlow(DiscoverUiState())

    val uiState: StateFlow<DiscoverUiState> = _uiState.asStateFlow()

    init {
        onAction(DiscoverAction.Refresh)
    }
    fun onAction(action: DiscoverAction) {
        when(action) {
            is DiscoverAction.SearchTextChanged -> {
                _uiState.update { state ->
                    state.copy(
                        searchText = action.newText,
                        errorMessage = null
                    )
                }

                searchJob?.cancel()

                searchJob = viewModelScope.launch {
                    delay(400)
                    loadQuizzes(action.newText)
                }
            }
            DiscoverAction.Refresh -> {
                searchJob?.cancel()

                searchJob = viewModelScope.launch {
                    loadQuizzes(_uiState.value.searchText)
                }
            }
        }
    }
    private suspend fun loadQuizzes(searchText: String) {
        _uiState.update { state ->
            state.copy(
                isLoading = true,
                errorMessage = null
            )
        }
        try {
            val response = quizRepository.getQuizzes(
                searchText = searchText
            )
            val mappedQuizzes = response.content.mapNotNull { quiz ->
                val id = quiz.id ?: return@mapNotNull null
                val title = quiz.title ?: return@mapNotNull null
                val questionCount = quiz.totalQuestions ?: 0
                DiscoverQuizItem(
                    id = id,
                    title = title,
                    questionCount = questionCount
                )
            }
            _uiState.update { state ->
                state.copy(
                    quizzes = mappedQuizzes
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _uiState.update { state ->
                state.copy(
                    errorMessage = e.message ?: "Failed to load quizzes"
                )
            }
        } finally {
            _uiState.update { state ->
                state.copy(
                    isLoading = false
                )
            }
        }
    }
}
