package com.bfp.quizarena.feature.quiz.details

data class QuizDetailsUiState(
    val title: String = "",
    val description: String = "",
    val questionCount: Int = 0,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)