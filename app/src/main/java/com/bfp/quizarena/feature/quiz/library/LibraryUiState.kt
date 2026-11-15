package com.bfp.quizarena.feature.quiz.library

import com.bfp.quizarena.feature.quiz.library.model.QuizLibraryItem

data class LibraryUiState(
    val searchText: String = "",
    val quizzes: List<QuizLibraryItem> =
        emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)