package com.bfp.quizarena.feature.quiz.library

sealed interface LibraryAction {
    data class SearchTextChanged(
        val text: String
    ) : LibraryAction
    data object Refresh : LibraryAction
}