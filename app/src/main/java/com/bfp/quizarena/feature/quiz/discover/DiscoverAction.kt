package com.bfp.quizarena.feature.quiz.discover

sealed interface DiscoverAction {
    data class SearchTextChanged(val newText: String) : DiscoverAction
    object Refresh : DiscoverAction
}