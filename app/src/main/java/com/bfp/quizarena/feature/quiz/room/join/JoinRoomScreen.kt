package com.bfp.quizarena.feature.quiz.room.join

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bfp.quizarena.R
import com.bfp.quizarena.feature.quiz.play.GameAction
import com.bfp.quizarena.feature.quiz.play.GameViewModel
import org.koin.compose.viewmodel.koinViewModel

private val PrimaryPurple = Color(0xFF541AC7)
private val DeepPurple = Color(0xFF40109F)
private val AccentBlue = Color(0xFF4D5C92)
private val LightPurple = Color(0xFFE8DEF8)
private val BackgroundLight = Color(0xFFF4F3FA)
private val TextDark = Color(0xFF1A1B21)

@Composable
fun JoinRoomScreen(
    gameViewModel: GameViewModel,
    modifier: Modifier = Modifier,
    viewModel: JoinRoomViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val gameUiState by gameViewModel.uiState.collectAsStateWithLifecycle()
    var quizDropdownExpanded by remember {
        mutableStateOf(false)
    }
    val selectedQuiz = uiState.quizzes.firstOrNull {
        it.id == uiState.selectedQuizId
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        DeepPurple,
                        PrimaryPurple,
                        Color(0xFF692EDB)
                    )
                )
            )
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 75.dp, y = (-65).dp)
                .size(210.dp)
                .background(
                    Color.White.copy(alpha = 0.06f),
                    CircleShape
                )
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-65).dp, y = (-110).dp)
                .size(170.dp)
                .background(
                    Color.White.copy(alpha = 0.05f),
                    CircleShape
                )
        )

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        horizontal = 24.dp,
                        vertical = 16.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .size(159.dp)
                        .shadow(
                            elevation = 14.dp,
                            shape = RoundedCornerShape(38.dp)
                        ),
                    shape = RoundedCornerShape(38.dp),
                    color = Color.White
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(
                                id = R.drawable.quizarena_logo
                            ),
                            contentDescription = "QuizArena logo",
                            modifier = Modifier.size(135.dp),
                            contentScale = ContentScale.Fit
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .widthIn(max = 340.dp)
                        .fillMaxWidth()
                        .shadow(
                            elevation = 12.dp,
                            shape = RoundedCornerShape(28.dp)
                        ),
                    shape = RoundedCornerShape(28.dp),
                    color = Color.White
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = 22.dp,
                                vertical = 24.dp
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Join with code",
                            color = TextDark,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = "Enter your room details to join the game",
                            color = Color(0xFF777681),
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        OutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = uiState.roomCode,
                            onValueChange = { newRoomCode ->
                                viewModel.onAction(
                                    JoinRoomAction.RoomCodeChanged(newRoomCode)
                                )
                            },
                            label = {
                                Text("Room code")
                            },
                            placeholder = {
                                Text("Enter room code")
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryPurple,
                                unfocusedBorderColor = Color(0xFFD8D4E2),
                                focusedLabelColor = PrimaryPurple,
                                unfocusedLabelColor = Color(0xFF777681),
                                cursorColor = PrimaryPurple,
                                focusedTextColor = TextDark,
                                unfocusedTextColor = TextDark
                            )
                        )

                        OutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = uiState.nickname,
                            onValueChange = { newNickname ->
                                viewModel.onAction(
                                    JoinRoomAction.NicknameChanged(newNickname)
                                )
                            },
                            label = {
                                Text("Nickname")
                            },
                            placeholder = {
                                Text("Enter your nickname")
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryPurple,
                                unfocusedBorderColor = Color(0xFFD8D4E2),
                                focusedLabelColor = PrimaryPurple,
                                unfocusedLabelColor = Color(0xFF777681),
                                cursorColor = PrimaryPurple,
                                focusedTextColor = TextDark,
                                unfocusedTextColor = TextDark
                            )
                        )

                        Box(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = {
                                    quizDropdownExpanded = true
                                },
                                enabled = uiState.quizzes.isNotEmpty(),
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LightPurple,
                                    contentColor = DeepPurple
                                ),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text(
                                    text = when {
                                        uiState.isLoadingQuizzes -> "Loading quizzes..."
                                        selectedQuiz != null -> selectedQuiz.title
                                        else -> "Select quiz"
                                    }
                                )
                            }

                            DropdownMenu(
                                expanded = quizDropdownExpanded,
                                onDismissRequest = {
                                    quizDropdownExpanded = false
                                }
                            ) {
                                uiState.quizzes.forEach { quiz ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(
                                                    text = quiz.title,
                                                    fontWeight = FontWeight.SemiBold
                                                )

                                                Text(
                                                    text = "${quiz.questionCount} questions",
                                                    fontSize = 12.sp,
                                                    color = Color.Gray
                                                )
                                            }
                                        },
                                        onClick = {
                                            viewModel.onAction(
                                                JoinRoomAction.QuizSelected(quiz.id)
                                            )

                                            quizDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        uiState.quizLoadError?.let { error ->
                            Text(
                                text = "Could not load quizzes: $error",
                                color = Color(0xFFD32F2F),
                                fontSize = 12.sp
                            )
                        }

                        uiState.errorMessage?.let { message ->
                            Text(
                                text = message,
                                color = Color(0xFFD32F2F),
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        if (viewModel.validateInput()) {
                            gameViewModel.onAction(
                                GameAction.JoinRoom(
                                    roomCode = uiState.roomCode,
                                    nick = uiState.nickname
                                )
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .shadow(
                            elevation = 8.dp,
                            shape = CircleShape,
                            ambientColor = DeepPurple
                        ),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LightPurple,
                        contentColor = DeepPurple
                    ),
                    shape = CircleShape,
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 2.dp
                    )
                ) {
                    Text(
                        text = "Join",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        if (viewModel.validateCreateRoom()) {
                            uiState.selectedQuizId?.let { quizId ->
                                gameViewModel.onAction(
                                    GameAction.CreateRoom(
                                        quizId = quizId,
                                        hostNick = uiState.nickname.trim(),
                                        quizTitle = selectedQuiz?.title,
                                        questionCount = selectedQuiz?.questionCount
                                    )
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = DeepPurple
                    ),
                    shape = CircleShape
                ) {
                    Text(
                        text = "Create room",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (gameUiState.isConnected) {
                    Text(
                        text = "Successfully joined the room!",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Players: ${gameUiState.players.joinToString(", ")}",
                        color = Color.White,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}
