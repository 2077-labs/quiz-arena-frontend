package com.bfp.quizarena.data.repository

import com.bfp.quizarena.data.remote.dto.CreateRoomRequest
import com.bfp.quizarena.data.remote.dto.CreateRoomResponse

interface RoomRepository {

    suspend fun createRoom(
        request: CreateRoomRequest
    ): CreateRoomResponse
}