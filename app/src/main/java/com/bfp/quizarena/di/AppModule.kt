
package com.bfp.quizarena.di

import com.bfp.quizarena.data.remote.RemoteQuizRepository
import com.bfp.quizarena.data.repository.QuizRepository
import com.bfp.quizarena.feature.quiz.creator.CreateQuizViewModel
import com.bfp.quizarena.feature.quiz.details.QuizDetailsViewModel
import com.bfp.quizarena.feature.quiz.discover.DiscoverViewModel
import com.bfp.quizarena.feature.quiz.library.LibraryViewModel
import com.bfp.quizarena.feature.quiz.room.join.JoinRoomViewModel

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.serialization.kotlinx.json.json

import kotlinx.serialization.json.Json

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

import com.bfp.quizarena.data.remote.websocket.QuizWebSocketClient
import com.bfp.quizarena.feature.quiz.play.GameViewModel
import com.bfp.quizarena.data.remote.RemoteRoomRepository
import com.bfp.quizarena.data.repository.RoomRepository
import com.bfp.quizarena.data.local.GameSessionStorage

val appModule = module {

    single<Json> {
        Json {
            ignoreUnknownKeys = true
        }
    }

    single<HttpClient> {
        val jsonConfig = get<Json>()

        HttpClient(CIO) {
            install(ContentNegotiation) {
                json(jsonConfig)
            }

            install(WebSockets)
        }
    }

    single<QuizWebSocketClient> {
        QuizWebSocketClient(
            httpClient = get(),
            json = get()
        )
    }

    single<GameSessionStorage> {
        GameSessionStorage(get())
    }

    // Repository
    single<QuizRepository> {
        RemoteQuizRepository(get())
    }
    single<RoomRepository> {
        RemoteRoomRepository(get())
    }

    // ViewModels
    viewModel { CreateQuizViewModel(get()) }
    viewModel { LibraryViewModel(get()) }
    viewModel { JoinRoomViewModel(get()) }
    viewModel { DiscoverViewModel(get()) }
    viewModel { GameViewModel(get(), get(), get()) }
    viewModel { (quizId: Long) ->
        QuizDetailsViewModel(
            quizRepository = get(),
            quizId = quizId
        )
    }
}
