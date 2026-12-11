package com.bfp.quizarena.feature.quiz.details

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun QuizDetailsScreen(
    viewModel: QuizDetailsViewModel,
    onBack: () -> Unit,
    onStartQuiz: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        TextButton(
            onClick = onBack
        ) {
            Text("Back")
        }

        if (uiState.isLoading) {
            CircularProgressIndicator()
        }

        uiState.errorMessage?.let { error ->
            Text(
                text = error
            )
        }
        if (!uiState.isLoading && uiState.errorMessage == null) {
            Text(
                text = uiState.title
            )
            Text(
                text = uiState.description
            )
            Text(
                text = "Number of questions: ${uiState.questionCount}"
            )
            Button(
                onClick = onStartQuiz
            ) {
                Text("Start Quiz")
            }
        }
    }
}