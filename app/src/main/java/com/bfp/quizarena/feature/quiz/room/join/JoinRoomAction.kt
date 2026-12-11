package com.bfp.quizarena.feature.quiz.room.join

sealed interface JoinRoomAction {
    data class NicknameChanged(val nickname: String) : JoinRoomAction
    data class RoomCodeChanged(val roomCode: String) : JoinRoomAction
    object JoinClicked : JoinRoomAction
}