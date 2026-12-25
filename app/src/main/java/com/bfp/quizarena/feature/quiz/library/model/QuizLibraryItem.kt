package com.bfp.quizarena.feature.quiz.library.model

data class QuizLibraryItem(
    val id: Long,
    val title: String,
    val questionCount: Int,
    val month: String
)