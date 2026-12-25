package com.bfp.quizarena.feature.quiz.room.lobby

import android.content.ClipData
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.toClipEntry
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bfp.quizarena.feature.quiz.play.GameViewModel
import kotlinx.coroutines.launch
import com.bfp.quizarena.feature.quiz.play.GameAction

@Composable
fun LobbyScreen(
    gameViewModel: GameViewModel,
    onLeaveRoom: () -> Unit
) {
    val gameUiState by gameViewModel.uiState.collectAsStateWithLifecycle()
    val selectedQuizTitle = gameUiState.selectedQuizTitle.orEmpty()
    val clipboard = LocalClipboard.current
    val coroutineScope = rememberCoroutineScope()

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
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Game Lobby",
            color = Color.White,
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(modifier = Modifier.height(24.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = Color.White
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "ROOM CODE",
                    color = Color(0xFF777681),
                    style = MaterialTheme.typography.labelMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = gameUiState.roomCode,
                    color = Color(0xFF541AC7),
                    style = MaterialTheme.typography.headlineLarge
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        coroutineScope.launch {
                            clipboard.setClipEntry(
                                ClipData.newPlainText(
                                    "Room code",
                                    gameUiState.roomCode
                                ).toClipEntry()
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE8DEF8),
                        contentColor = Color(0xFF40109F)
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Copy room code")
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                gameViewModel.onAction(GameAction.Disconnect)
                onLeaveRoom()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = Color(0xFF541AC7)
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "Leave room",
                style = MaterialTheme.typography.titleMedium
            )
        }
        Spacer(modifier = Modifier.height(16.dp))

        if (selectedQuizTitle.isNotBlank()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color.White
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "SELECTED QUIZ",
                        color = Color(0xFF777681),
                        style = MaterialTheme.typography.labelMedium
                    )

                    Text(
                        text = selectedQuizTitle,
                        color = Color(0xFF1A1B21),
                        style = MaterialTheme.typography.titleLarge
                    )

                    gameUiState.selectedQuizQuestionCount?.let { count ->
                        Text(
                            text = "$count questions",
                            color = Color(0xFF777681),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = Color.White
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "PLAYERS (${gameUiState.players.size})",
                    color = Color(0xFF1A1B21),
                    style = MaterialTheme.typography.titleLarge
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(
                        items = gameUiState.players,
                        key = { player -> player }
                    ) { player ->

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier.size(44.dp),
                                shape = CircleShape,
                                color = Color(0xFFE8DEF8)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = player.take(1).uppercase(),
                                        color = Color(0xFF541AC7),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = player,
                                    color = Color(0xFF1A1B21),
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text(
                                    text = "Room participant",
                                    color = Color(0xFF777681),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }
        if (gameUiState.isHost) {
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    gameViewModel.onAction(GameAction.StartGame)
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
                Text(
                    text = "Rozpocznij grę",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}
