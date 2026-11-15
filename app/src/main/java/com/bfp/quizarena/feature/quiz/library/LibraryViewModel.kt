package com.bfp.quizarena.feature.quiz.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bfp.quizarena.data.repository.QuizRepository
import com.bfp.quizarena.feature.quiz.library.model.QuizLibraryItem
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LibraryViewModel(
    private val quizRepository: QuizRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LibraryUiState())
    val uiState: StateFlow<LibraryUiState> = _uiState.asStateFlow()

    fun onAction(action: LibraryAction)
    {
        when(action)
        {
            is LibraryAction.SearchTextChanged -> {
                _uiState.update { state ->
                    state.copy(
                        searchText = action.text
                    )
                }
                loadQuizzes(action.text)
            }
            is LibraryAction.Refresh -> {
                loadQuizzes(uiState.value.searchText)
            }
        }
    }

    private fun loadQuizzes(
        searchText: String
    ) {
        viewModelScope.launch {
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

                    QuizLibraryItem(
                        id = id,
                        title = title,
                        questionCount = quiz.totalQuestions ?: 0,
                        month = "Date unavailable"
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
                    state.copy(isLoading = false)
                }
            }
        }
    }
}