
package com.bfp.quizarena.feature.quiz.play

import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.bfp.quizarena.data.remote.websocket.messages.RoomState
import kotlinx.coroutines.delay

@Composable
fun GameScreen(
    gameUiState: GameUiState,
    onAction: (GameAction) -> Unit,
    onLeaveRoom: () -> Unit
) {
    when (gameUiState.roomState) {
        RoomState.QUESTION -> {
            QuestionContent(gameUiState, onAction)
        }

        RoomState.RESULT -> {
            RoundResultContent(gameUiState, onAction)
        }

        RoomState.FINISHED -> {
            GameOverContent(
                gameUiState = gameUiState,
                onLeaveRoom = onLeaveRoom
            )
        }

        RoomState.LOBBY -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Oczekiwanie na rozpoczęcie gry")
            }
        }
    }
}

@Composable
private fun QuestionContent(
    gameUiState: GameUiState,
    onAction: (GameAction) -> Unit
) {
    val question = gameUiState.question

    if (question == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val durationMillis =
        (question.endsAt - question.serverNow).coerceAtLeast(0L)

    var remainingMillis by remember(
        question.questionId,
        question.endsAt,
        question.serverNow
    ) {
        mutableStateOf(durationMillis)
    }

    LaunchedEffect(
        question.questionId,
        question.endsAt,
        question.serverNow
    ) {
        val deadline = SystemClock.elapsedRealtime() + durationMillis

        while (true) {
            val remaining = (
                    deadline - SystemClock.elapsedRealtime()
                    ).coerceAtLeast(0L)

            remainingMillis = remaining

            if (remaining == 0L) break

            delay(100L)
        }
    }

    val remainingSeconds =
        ((remainingMillis + 999L) / 1000L).toInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF40109F),
                        Color(0xFF541AC7),
                        Color(0xFF692EDB)
                    )
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = "QUIZ ARENA",
            color = Color.White,
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Pytanie ${question.index + 1} / ${question.totalQuestions}",
            color = Color.White,
            style = MaterialTheme.typography.titleLarge
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = Color.White
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "POZOSTAŁY CZAS",
                    color = Color.Gray,
                    style = MaterialTheme.typography.labelLarge
                )

                Text(
                    text = "${remainingSeconds}s",
                    color = Color(0xFF541AC7),
                    style = MaterialTheme.typography.headlineLarge
                )

                Text(
                    text = question.text,
                    color = Color(0xFF1A1B21),
                    style = MaterialTheme.typography.headlineSmall
                )
            }
        }

        Text(
            text = "WYBIERZ ODPOWIEDŹ",
            color = Color.White,
            style = MaterialTheme.typography.titleMedium
        )

        question.options.forEach { option ->
            Button(
                onClick = {
                    onAction(
                        GameAction.SubmitAnswer(
                            questionId = question.questionId,
                            optionId = option.id
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 60.dp),
                enabled = gameUiState.isConnected &&
                        !gameUiState.alreadyAnswered &&
                        !gameUiState.isSubmittingAnswer &&
                        remainingMillis > 0L,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color(0xFF541AC7),
                    disabledContainerColor = Color(0xFFE8DEF8),
                    disabledContentColor = Color.Gray
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = option.text,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        when {
            gameUiState.isSubmittingAnswer -> {
                CircularProgressIndicator(color = Color.White)

                Text(
                    text = "Wysyłanie odpowiedzi...",
                    color = Color.White
                )
            }

            gameUiState.alreadyAnswered -> {
                Text(
                    text = "Odpowiedź przyjęta! Czekamy na pozostałych graczy.",
                    color = Color.White,
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            remainingMillis == 0L -> {
                Text(
                    text = "Czas minął! Czekamy na wyniki.",
                    color = Color.White
                )
            }
        }

        gameUiState.error?.let { error ->
            Text(
                text = error.message,
                color = Color(0xFFFFCDD2)
            )
        }
    }
}

@Composable
private fun RoundResultContent(
    gameUiState: GameUiState,
    onAction: (GameAction) -> Unit
) {
    val result = gameUiState.roundResult

    val correctOptions = gameUiState.question
        ?.options
        ?.filter { option ->
            option.id in result?.correctOptionIds.orEmpty()
        }
        .orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF541AC7))
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = "WYNIKI RUNDY",
            color = Color.White,
            style = MaterialTheme.typography.headlineLarge
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = Color.White
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Poprawna odpowiedź:",
                    color = Color.Gray,
                    style = MaterialTheme.typography.labelLarge
                )

                if (correctOptions.isEmpty()) {
                    Text(
                        text = "Brak dostępnych informacji o odpowiedzi",
                        color = Color.Gray
                    )
                } else {
                    correctOptions.forEach { option ->
                        Text(
                            text = option.text,
                            color = Color(0xFF2E7D32),
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }

                HorizontalDivider()

                Text(
                    text = when (result?.answeredCorrectly) {
                        true -> "Brawo! Twoja odpowiedź była poprawna."
                        false -> "Niestety, Twoja odpowiedź była niepoprawna."
                        null -> "Nie udzieliłeś odpowiedzi."
                    },
                    color = Color(0xFF541AC7),
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = "Zdobyte punkty: ${result?.pointsEarned ?: 0}",
                    color = Color(0xFF541AC7),
                    style = MaterialTheme.typography.titleLarge
                )

                HorizontalDivider()

                Text(
                    text = "RANKING",
                    color = Color(0xFF541AC7),
                    style = MaterialTheme.typography.titleLarge
                )

                gameUiState.leaderboard.forEachIndexed { index, player ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${index + 1}. ${player.nick}",
                            color = Color(0xFF1A1B21)
                        )

                        Text(
                            text = "${player.score} pkt",
                            color = Color(0xFF541AC7)
                        )
                    }
                }
            }
        }

        if (gameUiState.isHost) {
            Button(
                onClick = {
                    onAction(GameAction.NextQuestion)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = gameUiState.isConnected,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFFD54F),
                    contentColor = Color(0xFF40109F)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Następne pytanie")
            }
        } else {
            Text(
                text = "Oczekiwanie na hosta...",
                color = Color.White
            )
        }

        gameUiState.error?.let {
            Text(it.message, color = Color.White)
        }
    }
}

@Composable
private fun GameOverContent(
    gameUiState: GameUiState,
    onLeaveRoom: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF541AC7))
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = "KONIEC GRY!",
            color = Color.White,
            style = MaterialTheme.typography.headlineLarge
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = Color.White
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "KOŃCOWY RANKING",
                    color = Color(0xFF541AC7),
                    style = MaterialTheme.typography.titleLarge
                )

                gameUiState.leaderboard.forEachIndexed { index, player ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${index + 1}. ${player.nick}",
                            color = Color(0xFF1A1B21)
                        )

                        Text(
                            text = "${player.score} pkt",
                            color = Color(0xFF541AC7)
                        )
                    }
                }
            }
        }
        Button(
            onClick = onLeaveRoom,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFFD54F),
                contentColor = Color(0xFF40109F)
            )
        ) {
            Text("Wróć do menu")
        }
    }
}
