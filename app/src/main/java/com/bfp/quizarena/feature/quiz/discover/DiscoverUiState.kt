package com.bfp.quizarena.feature.quiz.discover

data class DiscoverUiState(
    val searchText: String = "",
    val quizzes: List<DiscoverQuizItem> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)