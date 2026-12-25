package com.bfp.quizarena.data.local

import android.content.Context
import androidx.core.content.edit

data class SavedGameSession(
    val roomCode: String,
    val playerId: String,
    val token: String,
    val isHost: Boolean,
    val gameStarted: Boolean
)

class GameSessionStorage(context: Context) {

    private val preferences = context.getSharedPreferences(
        "game_session",
        Context.MODE_PRIVATE
    )

    fun save(
        roomCode: String,
        playerId: String,
        token: String,
        isHost: Boolean = false
    ) {
        preferences.edit {
            putString("roomCode", roomCode)
            putString("playerId", playerId)
            putString("token", token)
            putBoolean("isHost", isHost)
            putBoolean("gameStarted", false)
        }
    }

    fun markGameStarted() {
        preferences.edit {
            putBoolean("gameStarted", true)
        }
    }

    fun getSession(): SavedGameSession? {
        val roomCode = preferences.getString("roomCode", null)
        val playerId = preferences.getString("playerId", null)
        val token = preferences.getString("token", null)
        val isHost = preferences.getBoolean("isHost", false)
        val gameStarted = preferences.getBoolean("gameStarted", false)

        if (
            roomCode.isNullOrBlank() ||
            playerId.isNullOrBlank() ||
            token.isNullOrBlank()
        ) {
            return null
        }

        return SavedGameSession(
            roomCode = roomCode,
            playerId = playerId,
            token = token,
            isHost = isHost,
            gameStarted = gameStarted
        )
    }

    fun clear() {
        preferences.edit {
            clear()
        }
    }
}