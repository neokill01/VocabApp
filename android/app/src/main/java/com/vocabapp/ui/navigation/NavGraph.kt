package com.vocabapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.vocabapp.ui.auth.LoginScreen
import com.vocabapp.ui.auth.RegisterScreen
import com.vocabapp.ui.home.HomeScreen
import com.vocabapp.ui.learn.LearnScreen
import com.vocabapp.ui.quiz.QuizScreen
import com.vocabapp.ui.stats.StatsScreen

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val LEARN = "learn"
    const val QUIZ = "quiz"
    const val STATS = "stats"
}

@Composable
fun AppNavGraph(
    navController: NavHostController,
    startDestination: String = Routes.LOGIN,
) {
    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) },
                onLoginSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                onNavigateToLogin = { navController.popBackStack() },
                onRegisterSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                onNavigateToLearn = { navController.navigate(Routes.LEARN) },
                onNavigateToQuiz = { navController.navigate(Routes.QUIZ) },
                onNavigateToStats = { navController.navigate(Routes.STATS) },
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
            )
        }

        composable(Routes.LEARN) {
            LearnScreen(
                onBack = { navController.popBackStack() },
            )
        }

        composable(Routes.QUIZ) {
            QuizScreen(
                onBack = { navController.popBackStack() },
            )
        }

        composable(Routes.STATS) {
            StatsScreen(
                onBack = { navController.popBackStack() },
            )
        }
    }
}
