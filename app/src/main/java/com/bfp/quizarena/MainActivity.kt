package com.bfp.quizarena

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.bfp.quizarena.feature.quiz.creator.CreateQuizViewModel
import com.bfp.quizarena.navigation.AppNavHost
import com.bfp.quizarena.ui.theme.QuizArenaTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuizArenaTheme {
                val snackbarHostState = remember {
                    SnackbarHostState()
                }

                val scope = rememberCoroutineScope()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    snackbarHost = {
                        SnackbarHost(
                            hostState = snackbarHostState
                        )
                    }
                ) { innerPadding ->
                    QuizArenaNavigation(
                        modifier = Modifier.padding(innerPadding),
                        onExit = {},
                        onQuizSaved = {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    "Quiz saved successfully!"
                                )
                            }
                        }
                    )
                }
            }

        }
    }
}

@Composable
fun QuizArenaNavigation(
    modifier: Modifier = Modifier,
    onExit: () -> Unit,
    onQuizSaved: () -> Unit
) {
    val navController = rememberNavController()
    val viewModel: CreateQuizViewModel = koinViewModel()
    AppNavHost(
        navController = navController,
        viewModel = viewModel,
        modifier = modifier,
        onExit = onExit,
        onQuizSaved = onQuizSaved
    )
}

