package com.bfp.quizarena.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.toRoute
import com.bfp.quizarena.feature.quiz.creator.CreateQuizAction
import com.bfp.quizarena.feature.quiz.creator.CreateQuizScreen
import com.bfp.quizarena.feature.quiz.creator.CreateQuizViewModel
import com.bfp.quizarena.feature.quiz.creator.QuestionEditorScreen
import com.bfp.quizarena.feature.quiz.details.QuizDetailsScreen
import com.bfp.quizarena.feature.quiz.details.QuizDetailsViewModel
import com.bfp.quizarena.feature.quiz.discover.DiscoverScreen
import com.bfp.quizarena.feature.quiz.library.LibraryScreen
import com.bfp.quizarena.feature.quiz.library.LibraryViewModel
import com.bfp.quizarena.feature.quiz.navigation.CreateQuizRoute
import com.bfp.quizarena.feature.quiz.navigation.DiscoverRoute
import com.bfp.quizarena.feature.quiz.navigation.JoinRoomRoute
import com.bfp.quizarena.feature.quiz.navigation.LibraryRoute
import com.bfp.quizarena.feature.quiz.navigation.LobbyRoute
import com.bfp.quizarena.feature.quiz.navigation.QuestionEditorRoute
import com.bfp.quizarena.feature.quiz.navigation.QuizDetailsRoute
import com.bfp.quizarena.feature.quiz.navigation.QuizPlayRoute
import com.bfp.quizarena.feature.quiz.room.join.JoinRoomScreen
import com.bfp.quizarena.feature.quiz.room.join.JoinRoomViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import java.util.UUID
import com.bfp.quizarena.feature.quiz.play.GameViewModel
import androidx.compose.runtime.LaunchedEffect
import com.bfp.quizarena.feature.quiz.room.lobby.LobbyScreen

@Composable
fun AppNavHost(
    navController: NavHostController,
    viewModel: CreateQuizViewModel,
    modifier: Modifier = Modifier,
    onExit: () -> Unit,
    onQuizSaved: () -> Unit
) {
    val gameViewModel: GameViewModel = koinViewModel()
    val gameUiState by gameViewModel.uiState.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    LaunchedEffect(gameUiState.isConnected, currentDestination) {
        if (
            gameUiState.isConnected &&
            currentDestination?.hasRoute<JoinRoomRoute>() == true
        ) {
            navController.navigate(LobbyRoute) {
                launchSingleTop = true
            }
        }
    }

    val showBottomNavigation =
        currentDestination?.hasRoute<JoinRoomRoute>() == true ||
                currentDestination?.hasRoute<DiscoverRoute>() == true ||
                currentDestination?.hasRoute<LibraryRoute>() == true

    val selectedTab = when {
        currentDestination?.hasRoute<DiscoverRoute>() == true ->
            MainTab.DISCOVER

        currentDestination?.hasRoute<LibraryRoute>() == true ->
            MainTab.LIBRARY

        else -> MainTab.JOIN
    }
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        NavHost(
            navController = navController,
            startDestination = JoinRoomRoute,
            modifier = Modifier.weight(1f)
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
            composable<JoinRoomRoute> {
                JoinRoomScreen(
                    gameViewModel = gameViewModel
                )
            }

            composable<LobbyRoute> {
                LobbyScreen(
                    gameViewModel = gameViewModel,
                    onLeaveRoom = {
                        navController.popBackStack()
                    }
                )
            }

            composable<DiscoverRoute> {
                DiscoverScreen(
                    onQuizClick = { quizId ->
                        navController.navigate(
                            QuizDetailsRoute(quizId = quizId)
                        )
                    }
                )
            }
            composable<QuizDetailsRoute> { backStackEntry ->
                val route = backStackEntry.toRoute<QuizDetailsRoute>()
                val detailsViewModel: QuizDetailsViewModel = koinViewModel {
                    parametersOf(route.quizId)
                }
                QuizDetailsScreen(
                    viewModel = detailsViewModel,
                    onBack = {
                        navController.popBackStack()
                    },
                    onStartQuiz = {
                        navController.navigate(
                            QuizPlayRoute(quizId = route.quizId)
                        )
                    }
                )
            }
            composable<QuizPlayRoute> { backStackEntry ->

                val route = backStackEntry.toRoute<QuizPlayRoute>()

                Text(
                    text = "Playing quiz ID: ${route.quizId}"
                )
            }
        }
        if (showBottomNavigation) {
            AppBottomNavigation(
                selectedTab = selectedTab,
                onDiscoverClick = {
                    navController.navigate(DiscoverRoute) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onJoinClick = {
                    navController.navigate(JoinRoomRoute) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onLibraryClick = {
                    navController.navigate(LibraryRoute) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}