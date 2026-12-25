package com.bfp.quizarena.feature.quiz.creator

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FormatPaint
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bfp.quizarena.feature.quiz.creator.model.QuestionDraft
import com.bfp.quizarena.feature.quiz.model.QuestionType
import org.koin.compose.viewmodel.koinViewModel
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState
import java.util.UUID

@Composable
fun CreateQuizScreen(
    modifier: Modifier = Modifier,
    viewModel: CreateQuizViewModel = koinViewModel(),
    onEditQuestion: (UUID) -> Unit,
    onBack: () -> Unit,
    onQuizSaved: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.successMessage) {
        if (uiState.successMessage != null) {
            viewModel.onAction(
                CreateQuizAction.SuccessMessageConsumed
            )
            onQuizSaved()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
        }
    }
    val lazyListState = rememberLazyListState()

    val reorderableLazyListState =
        rememberReorderableLazyListState(lazyListState) { from, to ->
            viewModel.onAction(
                CreateQuizAction.ReorderQuestions(
                    fromIndex = from.index - 1,
                    toIndex = to.index - 1
                )
            )
        }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF4F3FA))
    ) {
        if (uiState.isLoadingQuiz) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center)
            )
        } else {
            LazyColumn(
                modifier = Modifier.padding(horizontal = 16.dp),
                state = lazyListState,
                contentPadding = PaddingValues(top = 16.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(20.dp)
                                .background(
                                    color = Color(0xFFE3E1E8),
                                    shape = CircleShape
                                )
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color(0xFF354479),
                                modifier = Modifier.size(14.dp)
                            )
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        Button(
                            onClick = {
                                viewModel.onAction(CreateQuizAction.SaveQuiz)
                            },
                            modifier = Modifier.height(40.dp),
                            shape = RoundedCornerShape(percent = 50),
                            contentPadding = PaddingValues(
                                horizontal = 16.dp,
                                vertical = 0.dp
                            ),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF354479),
                                contentColor = Color.White
                            ),
                            enabled = !uiState.isSaving
                        ) {
                            if (uiState.isSaving) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                                Text(
                                    text = "Saving...",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            } else {
                                Text(
                                    text = "Save",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                    }

                    QuizHeader()

                    QuizTitleField(uiState.quiz.title) {
                        viewModel.onAction(
                            CreateQuizAction.TitleChanged(it)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    QuizDescriptionField(uiState.quiz.description) {
                        viewModel.onAction(
                            CreateQuizAction.DescriptionChanged(it)
                        )
                    }

                    Text(
                        text = "Questions",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF1A1B21),
                        modifier = Modifier.padding(top = 24.dp)
                    )
                }

                itemsIndexed(
                    items = uiState.quiz.questions,
                    key = { _, draft -> draft.id }
                ) { index, draft ->
                    ReorderableItem(
                        reorderableLazyListState,
                        key = draft.id
                    ) { _ ->
                        val dismissState = rememberSwipeToDismissBoxState()

                        SwipeToDismissBox(
                            state = dismissState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .longPressDraggableHandle(),
                            enableDismissFromStartToEnd = false,
                            enableDismissFromEndToStart = true,
                            onDismiss = { dismissValue ->
                                if (dismissValue == SwipeToDismissBoxValue.EndToStart) {
                                    viewModel.onAction(
                                        CreateQuizAction.RemoveQuestion(draft.id)
                                    )
                                }
                            },
                            backgroundContent = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(top = 2.dp)
                                        .background(
                                            Color(0xFFD9534F),
                                            RoundedCornerShape(4.dp)
                                        ),
                                    contentAlignment = Alignment.CenterEnd
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete question",
                                        tint = Color.White,
                                        modifier = Modifier.padding(end = 20.dp)
                                    )
                                }
                            },
                            content = {
                                QuestionCard(
                                    question = draft,
                                    questionNumber = index + 1,
                                    onClick = {
                                        onEditQuestion(draft.id)
                                    },
                                    onDelete = {
                                        viewModel.onAction(
                                            CreateQuizAction.RemoveQuestion(draft.id)
                                        )
                                    }
                                )
                            }
                        )
                    }
                }

                item {
                    AddQuestionSection { questionType ->
                        viewModel.onAction(
                            CreateQuizAction.AddQuestion(questionType)
                        )
                    }
                }
            }
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(
                    horizontal = 16.dp,
                    vertical = 16.dp
                )
        ) { snackbarData ->

            val isSuccess =
                snackbarData.visuals.message == "Quiz saved successfully!"

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = if (isSuccess) {
                    Color(0xFF2E7D32)
                } else {
                    MaterialTheme.colorScheme.inverseSurface
                },
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (isSuccess) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }

                    Text(
                        text = snackbarData.visuals.message,
                        color = if (isSuccess) {
                            Color.White
                        } else {
                            MaterialTheme.colorScheme.inverseOnSurface
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun QuestionCard(
    question: QuestionDraft,
    questionNumber: Int,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFFE9E7EF))
                .clickable(onClick = onClick)
                .padding(
                    start = 12.dp,
                    top = 8.dp,
                    end = 8.dp,
                    bottom = 8.dp
                ),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        Color(0xFFF0EFF5),
                        RoundedCornerShape(4.dp)
                    )
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = question.text.ifBlank {
                        "Question $questionNumber"
                    },
                    fontSize = 16.sp,
                    color = Color(0xFF1A1B21)
                )

                val questionTypeLabel = when (question.type) {
                    QuestionType.SINGLE_CHOICE -> "Single choice"
                    QuestionType.MULTIPLE_CHOICE -> "Multiple choice"
                }

                Text(
                    text = "$questionTypeLabel • ${question.options.size} answers",
                    fontSize = 14.sp,
                    color = Color(0xFF45464F)
                )
            }

            Box(
                modifier = Modifier.size(40.dp)
            ) {
                IconButton(
                    onClick = {
                        menuExpanded = true
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "More options",
                        tint = Color(0xFF45464F)
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 5.dp, end = 5.dp)
                        .size(4.dp)
                        .background(
                            Color(0xFF4D5C92),
                            CircleShape
                        )
                )

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = {
                        menuExpanded = false
                    }
                ) {
                    DropdownMenuItem(
                        text = {
                            Text("Edit question")
                        },
                        onClick = {
                            menuExpanded = false
                            onClick()
                        }
                    )

                    DropdownMenuItem(
                        text = {
                            Text("Delete question")
                        },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AddQuestionSection(
    onAddQuestion: (QuestionType) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp)
            .background(Color(0xFFE9E7EF))
            .padding(
                start = 12.dp,
                top = 12.dp,
                end = 12.dp,
                bottom = 4.dp
            ),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = "Add question",
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal,
            color = Color(0xFF1A1B21)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .background(Color(0xFFF4F3FA))
                    .clickable {
                        onAddQuestion(QuestionType.SINGLE_CHOICE)
                    }
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Single choice",
                    fontSize = 14.sp,
                    color = Color(0xFF354479)
                )

                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .background(Color(0xFFD9D9D9)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.RadioButtonChecked,
                        contentDescription = null,
                        tint = Color(0xFF4D5C92),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .background(
                        Color(0xFFF4F3FA),
                        RoundedCornerShape(4.dp)
                    )
                    .clickable {
                        onAddQuestion(QuestionType.MULTIPLE_CHOICE)
                    }
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Multiple choice",
                    fontSize = 14.sp,
                    color = Color(0xFF354479)
                )

                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .background(Color(0xFFD9D9D9)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckBox,
                        contentDescription = null,
                        tint = Color(0xFF4D5C92),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .background(Color(0xFFF4F3FA))
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Picasso",
                    fontSize = 14.sp,
                    color = Color(0xFF354479)
                )

                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .background(Color(0xFFD9D9D9)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.FormatPaint,
                        contentDescription = null,
                        tint = Color(0xFF4D5C92),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun QuizTitleField(
    title: String,
    onTitleChange: (String) -> Unit
) {
    OutlinedTextField(
        value = title,
        onValueChange = onTitleChange,
        label = { Text("Title") },
        modifier = Modifier.fillMaxWidth(),
        trailingIcon = {
            IconButton(
                onClick = {
                    onTitleChange("")
                }
            ) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Clear title"
                )
            }
        }
    )
}

@Composable
fun QuizDescriptionField(
    description: String,
    onDescriptionChange: (String) -> Unit
) {
    OutlinedTextField(
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp),
        value = description,
        onValueChange = onDescriptionChange,
        label = {
            Text(
                text = "Description",
                fontSize = 12.sp,
                color = Color(0xFF45464F)
            )
        },
        minLines = 3,
        shape = RoundedCornerShape(4.dp),
        textStyle = TextStyle(
            fontSize = 16.sp,
            color = Color(0xFF1A1B21)
        ),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = Color(0xFF767680),
            focusedBorderColor = Color(0xFF767680),
            unfocusedLabelColor = Color(0xFF45464F),
            focusedLabelColor = Color(0xFF45464F)
        )
    )

    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = 16.dp,
                top = 4.dp,
                end = 16.dp
            ),
        text = "${description.length}/120 characters",
        textAlign = TextAlign.Start,
        fontSize = 12.sp,
        color = Color(0xFF45464F)
    )
}

@Composable
fun QuizHeader() {
    Text(
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
        text = "Create quiz",
        color = Color(0xFF1A1B21),
        fontSize = 24.sp
    )
}