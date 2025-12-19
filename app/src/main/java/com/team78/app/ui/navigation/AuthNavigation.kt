package com.team78.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.team78.app.ui.screens.auth.AuthViewModel
import com.team78.app.ui.screens.auth.LoginScreen
import com.team78.app.ui.screens.auth.SignUpScreen
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun AuthNavigation(
    onAuthSuccess: () -> Unit
) {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()

    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginScreen(
                onNavigateToSignUp = { navController.navigate("signup") },
                onLoginSuccess = onAuthSuccess,
                viewModel = authViewModel
            )
        }
        composable("signup") {
            SignUpScreen(
                onNavigateToLogin = { navController.popBackStack() },
                onSignUpSuccess = onAuthSuccess,
                viewModel = authViewModel
            )
        }
    }
}
