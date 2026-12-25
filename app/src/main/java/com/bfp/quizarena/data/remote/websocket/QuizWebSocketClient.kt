package com.bfp.quizarena.data.remote.websocket

import com.bfp.quizarena.data.remote.ApiConfig
import io.ktor.client.HttpClient
import io.ktor.client.plugins.websocket.webSocketSession
import io.ktor.websocket.Frame
import io.ktor.websocket.WebSocketSession
import io.ktor.websocket.close
import io.ktor.websocket.readText
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.Json
import com.bfp.quizarena.data.remote.websocket.messages.ClientMessage
import com.bfp.quizarena.data.remote.websocket.messages.ServerMessage
import kotlinx.serialization.encodeToString
import android.util.Log


class QuizWebSocketClient(
    private val httpClient: HttpClient,
    private val json: Json
) {
    private var session: WebSocketSession? = null

    suspend fun connect() {

        val baseUrl = ApiConfig.BASE_URL

        val webSocketBaseUrl = when {
            baseUrl.startsWith("https://") ->
                baseUrl.replaceFirst("https://", "wss://")

            baseUrl.startsWith("http://") ->
                baseUrl.replaceFirst("http://", "ws://")

            else -> error("Unsupported backend URL")
        }

        val webSocketUrl = webSocketBaseUrl.removeSuffix("/") + "/ws"

        session = httpClient.webSocketSession(
            urlString = webSocketUrl
        )
    }

    suspend fun sendMessage(message: ClientMessage) {
        val currentSession = session
            ?: error("WebSocket is not connected")

        val messageJson = json.encodeToString<ClientMessage>(message)

        currentSession.send(Frame.Text(messageJson))
    }

    fun decodeMessage(message: String): ServerMessage {
        return json.decodeFromString<ServerMessage>(message)
    }

    fun incomingMessages(): Flow<ServerMessage> = flow {
        val currentSession = session
            ?: error("WebSocket is not connected")

        for (frame in currentSession.incoming) {
            if (frame is Frame.Text) {
                val rawMessage = frame.readText()

                if (rawMessage.contains("rejoin_snapshot")) {
                    Log.d(
                        "QuizWebSocketClient",
                        "REJOIN SNAPSHOT RAW: $rawMessage"
                    )
                }

                emit(decodeMessage(rawMessage))
            }
        }
    }

    suspend fun disconnect() {
        val currentSession = session
        session = null
        currentSession?.close()
    }
}