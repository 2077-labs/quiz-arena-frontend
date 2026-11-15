package com.bfp.quizarena.feature.quiz.navigation
import kotlinx.serialization.Serializable

@Serializable
data object CreateQuizRoute

@Serializable
data class QuestionEditorRoute(
    val questionId: String
)

@Serializable
data object LibraryRoute