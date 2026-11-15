package com.bfp.quizarena.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.bfp.quizarena.feature.quiz.creator.CreateQuizAction
import com.bfp.quizarena.feature.quiz.creator.CreateQuizScreen
import com.bfp.quizarena.feature.quiz.creator.CreateQuizViewModel
import com.bfp.quizarena.feature.quiz.creator.QuestionEditorScreen
import com.bfp.quizarena.feature.quiz.library.LibraryScreen
import com.bfp.quizarena.feature.quiz.library.LibraryViewModel
import com.bfp.quizarena.feature.quiz.navigation.CreateQuizRoute
import com.bfp.quizarena.feature.quiz.navigation.LibraryRoute
import com.bfp.quizarena.feature.quiz.navigation.QuestionEditorRoute
import org.koin.compose.viewmodel.koinViewModel
import java.util.UUID

@Composable
fun AppNavHost(
    navController: NavHostController,
    viewModel: CreateQuizViewModel,
    modifier: Modifier = Modifier,
    onExit: () -> Unit,
    onQuizSaved: () -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = LibraryRoute,
        modifier = modifier
    ) {
        composable<CreateQuizRoute> {
            CreateQuizScreen(
                viewModel = viewModel,
                onEditQuestion = { questionId ->
                    navController.navigate(
                        QuestionEditorRoute(
                            questionId = questionId.toString()
                        )
                    )
                },
                onQuizSaved = {
                    navController.popBackStack()
                    onQuizSaved()
                },
                onBack = {
                    if (!navController.popBackStack()) {
                        onExit()
                    }
                }

            )
        }
        composable<QuestionEditorRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<QuestionEditorRoute>()
            val questionId = UUID.fromString(route.questionId)
            QuestionEditorScreen(
                questionId = questionId,
                viewModel = viewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }
        composable<LibraryRoute> {
            val libraryViewModel: LibraryViewModel = koinViewModel()
            val uiState = libraryViewModel.uiState
                .collectAsStateWithLifecycle()

            LibraryScreen(
                onCreateQuiz = {
                    navController.navigate(CreateQuizRoute)
                },
                onEditQuiz = { quizId ->
                    viewModel.onAction(CreateQuizAction.LoadQuiz(quizId))
                    navController.navigate(CreateQuizRoute)
                },
                uiState = uiState.value,
                onAction = libraryViewModel::onAction
            )
        }
    }
}