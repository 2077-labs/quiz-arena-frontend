package com.bfp.quizarena.data.remote.websocket.messages

import kotlinx.serialization.Serializable

@Serializable
public enum class RoomState {
    LOBBY, QUESTION, RESULT, FINISHED
}