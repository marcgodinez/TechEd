package com.teched.quiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import dagger.hilt.android.AndroidEntryPoint
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.teched.quiz.ui.screens.HomeScreen
import com.teched.quiz.ui.screens.QuizScreen
import com.teched.quiz.ui.screens.ResultScreen
import com.teched.quiz.ui.viewmodel.QuizViewModel
import com.teched.quiz.ui.navigation.Screen

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    NavHost(navController = navController, startDestination = Screen.Home.route) {
                        composable(Screen.Home.route) {
                            HomeScreen(
                                onStartClick = { navController.navigate(Screen.Quiz.route) }
                            )
                        }
                        composable(Screen.Quiz.route) {
                            val viewModel = hiltViewModel<QuizViewModel>()
                            val uiState by viewModel.uiState.collectAsState()
                            
                            // Effect to navigate when quiz is complete
                            LaunchedEffect(uiState.isQuizComplete) {
                                if (uiState.isQuizComplete) {
                                    navController.navigate(
                                        Screen.Result.createRoute(uiState.score, uiState.questions.size)
                                    ) {
                                        popUpTo(Screen.Home.route) { inclusive = false }
                                    }
                                }
                            }

                            // Start quiz if not started
                            LaunchedEffect(Unit) {
                                if (uiState.questions.isEmpty() && !uiState.isLoading && !uiState.isQuizComplete) {
                                     viewModel.startQuiz()
                                }
                            }

                            QuizScreen(
                                uiState = uiState,
                                onOptionSelected = { viewModel.submitAnswer(it) },
                                onNextClicked = { viewModel.nextQuestion() }
                            )
                        }
                        composable(
                            route = Screen.Result.route,
                            arguments = listOf(
                                navArgument("score") { type = NavType.IntType },
                                navArgument("total") { type = NavType.IntType }
                            )
                        ) { backStackEntry ->
                            val score = backStackEntry.arguments?.getInt("score") ?: 0
                            val total = backStackEntry.arguments?.getInt("total") ?: 0
                            ResultScreen(
                                score = score,
                                total = total,
                                onHomeClick = {
                                    navController.popBackStack(Screen.Home.route, inclusive = false)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
