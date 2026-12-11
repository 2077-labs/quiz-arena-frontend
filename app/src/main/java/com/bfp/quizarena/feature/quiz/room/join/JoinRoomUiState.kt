package com.bfp.quizarena.feature.quiz.room.join

data class JoinRoomUiState(
    val nickname: String = "",
    val roomCode: String = "",
    val isJoining: Boolean = false,
    val errorMessage: String? = null
)