
package com.bfp.quizarena.feature.quiz.creator

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bfp.quizarena.feature.quiz.model.QuestionType
import java.util.UUID

@Composable
fun QuestionEditorScreen(
    questionId: UUID,
    viewModel: CreateQuizViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val question = uiState.quiz.questions.find {
        it.id == questionId
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F3FA))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
                .height(56.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color(0xFF354479)
                )
            }

            Text(
                text = "Edit question",
                modifier = Modifier.align(Alignment.Center),
                fontSize = 24.sp,
                color = Color(0xFF1A1B21),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (question == null) {
            Text("Question not found")
        } else {
            OutlinedTextField(
                value = question.text,
                onValueChange = { text ->
                    viewModel.onAction(
                        CreateQuizAction.QuestionTextChanged(
                            questionId = questionId,
                            text = text
                        )
                    )
                },
                label = {
                    Text("Question")
                },
                modifier = Modifier.fillMaxWidth(),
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

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Answers",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF1A1B21)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                question.options.forEachIndexed { index, answer ->
                    key(answer.id) {
                        var menuExpanded by remember {
                            mutableStateOf(false)
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .background(
                                    Color(0xFFE9E7EF),
                                    if (index == 0) {
                                        RoundedCornerShape(0.dp)
                                    } else {
                                        RoundedCornerShape(4.dp)
                                    }
                                )
                                .padding(
                                    start = 4.dp,
                                    top = 4.dp,
                                    end = 16.dp,
                                    bottom = 4.dp
                                ),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            when (question.type) {
                                QuestionType.SINGLE_CHOICE -> {
                                    RadioButton(
                                        selected = answer.isCorrect,
                                        onClick = {
                                            viewModel.onAction(
                                                CreateQuizAction.AnswerCorrectnessChanged(
                                                    questionId = questionId,
                                                    answerId = answer.id,
                                                    isCorrect = true
                                                )
                                            )
                                        }
                                    )
                                }

                                QuestionType.MULTIPLE_CHOICE -> {
                                    Checkbox(
                                        checked = answer.isCorrect,
                                        onCheckedChange = { isChecked ->
                                            viewModel.onAction(
                                                CreateQuizAction.AnswerCorrectnessChanged(
                                                    questionId = questionId,
                                                    answerId = answer.id,
                                                    isCorrect = isChecked
                                                )
                                            )
                                        }
                                    )
                                }
                            }

                            BasicTextField(
                                value = answer.text,
                                onValueChange = { text ->
                                    viewModel.onAction(
                                        CreateQuizAction.AnswerTextChanged(
                                            questionId = questionId,
                                            answerId = answer.id,
                                            text = text
                                        )
                                    )
                                },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                textStyle = TextStyle(
                                    fontSize = 16.sp,
                                    color = Color(0xFF1A1B21)
                                )
                            )

                            Box(
                                modifier = Modifier.size(24.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        menuExpanded = true
                                    },
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MoreVert,
                                        contentDescription = "More options",
                                        tint = Color(0xFF1A1B21),
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                DropdownMenu(
                                    expanded = menuExpanded,
                                    onDismissRequest = {
                                        menuExpanded = false
                                    }
                                ) {
                                    DropdownMenuItem(
                                        text = {
                                            Text("Delete answer")
                                        },
                                        onClick = {
                                            menuExpanded = false
                                            viewModel.onAction(
                                                CreateQuizAction.RemoveAnswer(
                                                    questionId = questionId,
                                                    answerId = answer.id
                                                )
                                            )
                                        },
                                        enabled = question.options.size > 2
                                    )
                                }
                            }
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .background(Color(0xFFDCE1FF))
                        .clickable {
                            viewModel.onAction(
                                CreateQuizAction.AddAnswer(questionId)
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Add answer",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFF354479)
                    )
                }
            }
        }
    }
}
