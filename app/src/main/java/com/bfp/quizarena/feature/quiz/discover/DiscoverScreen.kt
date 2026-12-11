
package com.bfp.quizarena.feature.quiz.discover

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DiscoverScreen(
    viewModel: DiscoverViewModel = koinViewModel(),
    onQuizClick: (Long) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F3FA))
            .padding(
                horizontal = 12.dp,
                vertical = 8.dp
            ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Discover",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Find quizzes to play",
                fontSize = 14.sp,
                color = Color(0xFF777681),
                fontWeight = FontWeight.Normal
            )
        }

        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = uiState.searchText,
            onValueChange = { newText ->
                viewModel.onAction(
                    DiscoverAction.SearchTextChanged(newText)
                )
            },
            placeholder = {
                Text("Search quizzes...")
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            when {
                uiState.isLoading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }

                !uiState.errorMessage.isNullOrEmpty() -> {
                    item {
                        Text(
                            text = uiState.errorMessage.orEmpty(),
                            fontSize = 14.sp,
                            color = Color.Red
                        )
                    }
                }

                uiState.quizzes.isEmpty() -> {
                    item {
                        Text(
                            text = "No quizzes found",
                            modifier = Modifier.padding(16.dp),
                            fontSize = 14.sp,
                            color = Color(0xFF45464F)
                        )
                    }
                }

                else -> {
                    items(uiState.quizzes) { quiz ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onQuizClick(quiz.id)
                                }
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = quiz.title,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Text(
                                    text = "${quiz.questionCount} questions",
                                    fontSize = 14.sp,
                                    color = Color(0xFF777681)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
