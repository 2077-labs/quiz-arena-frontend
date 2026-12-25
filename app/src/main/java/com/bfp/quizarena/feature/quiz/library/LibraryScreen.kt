package com.bfp.quizarena.feature.quiz.library

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.bfp.quizarena.feature.quiz.library.model.QuizLibraryItem
import com.bfp.quizarena.ui.theme.QuizArenaTheme

@Composable
fun LibraryScreen(
    onCreateQuiz: () -> Unit,
    onEditQuiz: (Long) -> Unit,
    uiState: LibraryUiState,
    onAction: (LibraryAction) -> Unit
) {
    val quizzesByMonth = uiState.quizzes.groupBy { quiz ->
        quiz.month
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        onAction(LibraryAction.Refresh)
    }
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
        OutlinedTextField(
            value = uiState.searchText,
            onValueChange = { newText ->
                onAction(LibraryAction.SearchTextChanged(newText))
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Search quizzes")
            },
            singleLine = true
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Surface(
                    onClick = onCreateQuiz,
                    color = Color(0xFFDCE1FF),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 8.dp
                        ),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = Color(0xFF354479),
                            modifier = Modifier.size(24.dp)
                        )

                        Text(
                            text = "Create new quiz",
                            fontSize = 16.sp,
                            color = Color(0xFF354479)
                        )
                    }
                }
            }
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

                uiState.errorMessage != null -> {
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
                            text = if (uiState.searchText.isBlank()) {
                                "No quizzes available"
                            } else {
                                "No quizzes found"
                            },
                            fontSize = 14.sp,
                            color = Color(0xFF45464F)
                        )
                    }
                }
                else -> {
                    quizzesByMonth.forEach { (month, monthlyQuizzes) ->

                        item {
                            Text(
                                text = month,
                                fontSize = 14.sp,
                                color = Color(0xFF1A1B21),
                                fontWeight = FontWeight.Medium
                            )
                        }

                        items(monthlyQuizzes) { quiz ->
                            QuizCard(
                                title = quiz.title,
                                questionCount = quiz.questionCount,
                                onEdit = {
                                    onEditQuiz(quiz.id)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuizCard(
    title: String,
    questionCount: Int,
    onEdit: () -> Unit
) {
    Surface(
        color = Color(0xFFE9E7EF),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .padding(
                    horizontal = 12.dp,
                    vertical = 8.dp
                )
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        color = Color(0xFFD9D9D9),
                        shape = RoundedCornerShape(4.dp)
                    )
            ) {

            }
            Column(
                modifier = Modifier.weight(1f)
            )  {

                Text(
                    text = title,
                    fontSize = 16.sp,
                    color = Color(0xFF1A1B21)
                )
                Text(
                    text = "$questionCount questions",
                    fontSize = 14.sp,
                    color = Color(0xFF45464F)
                )
            }
            IconButton(
                onClick = onEdit
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit quiz",
                    tint = Color(0xFF354479)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LibraryScreenPreview()
{
    QuizArenaTheme() {
        LibraryScreen(
            onCreateQuiz = {},
            onEditQuiz = {},
            uiState = LibraryUiState(quizzes = sampleQuizzes),
            onAction = {}
        )
    }
}

private val sampleQuizzes:
        List<QuizLibraryItem> = listOf(
    QuizLibraryItem(
        id = 1L,
        "European Animals",
        31,
        "Dec 2025"
    ),
    QuizLibraryItem(
        id = 2L,
        "Cartoons of 中国人",
        7,
        "Oct 2025"
    ),
    QuizLibraryItem(
        id = 3L,
        "The Ultimate Flag Quiz",
        195,
        "Oct 2025"
    )
)