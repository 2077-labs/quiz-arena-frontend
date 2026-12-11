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

@Serializable
data object JoinRoomRoute

@Serializable
data object LobbyRoute

@Serializable
data object DiscoverRoute

@Serializable
data class QuizDetailsRoute(
    val quizId: Long
)

@Serializable
data class QuizPlayRoute(
    val quizId: Long
)
