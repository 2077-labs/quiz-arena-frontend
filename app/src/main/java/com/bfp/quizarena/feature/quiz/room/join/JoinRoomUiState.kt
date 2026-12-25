package com.bfp.quizarena.feature.quiz.room.join

import com.bfp.quizarena.feature.quiz.discover.DiscoverQuizItem

data class JoinRoomUiState(
    val nickname: String = "",
    val roomCode: String = "",
    val isJoining: Boolean = false,
    val errorMessage: String? = null,

    val quizzes: List<DiscoverQuizItem> = emptyList(),
    val selectedQuizId: Long? = null,
    val isLoadingQuizzes: Boolean = false,
    val quizLoadError: String? = null
)