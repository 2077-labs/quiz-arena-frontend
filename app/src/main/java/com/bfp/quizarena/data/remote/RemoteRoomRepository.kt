package com.bfp.quizarena.data.remote

import com.bfp.quizarena.data.remote.dto.CreateRoomRequest
import com.bfp.quizarena.data.remote.dto.CreateRoomResponse
import com.bfp.quizarena.data.repository.RoomRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class RemoteRoomRepository(
    private val httpClient: HttpClient
) : RoomRepository {

    override suspend fun createRoom(
        request: CreateRoomRequest
    ): CreateRoomResponse {

        val response = httpClient.post(
            "${ApiConfig.BASE_URL}/api/rooms"
        ) {
            contentType(ContentType.Application.Json)
            setBody(request)
        }

        return response.body<CreateRoomResponse>()
    }
}