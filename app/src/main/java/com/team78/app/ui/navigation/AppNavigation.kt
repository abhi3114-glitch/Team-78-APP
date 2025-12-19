package com.team78.app.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.team78.app.di.SupabaseModule
import com.team78.app.ui.screens.dashboard.DashboardScreen
import com.team78.app.ui.screens.leaderboard.LeaderboardScreen
import com.team78.app.ui.screens.profile.ProfileScreen
import com.team78.app.ui.screens.admin.AdminDashboardScreen
import com.team78.app.ui.screens.profile.PublicProfileScreen
import com.team78.app.ui.screens.task.LogTaskScreen
import io.github.jan.supabase.auth.auth

@Composable
fun AppNavigation() {
    var isLoggedIn by remember { mutableStateOf<Boolean?>(null) } 
    val context = androidx.compose.ui.platform.LocalContext.current
    val authRepository = remember { com.team78.app.data.repository.AuthRepositoryImpl(context) }
    
    LaunchedEffect(Unit) {
        // Attempt to restore session
        isLoggedIn = authRepository.restoreSession()
    }
    
    if (isLoggedIn == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color.White)
        }
    } else if (isLoggedIn == true) {
        val navController = rememberNavController()
        NavHost(navController = navController, startDestination = "dashboard") {
            composable("dashboard") {
                DashboardScreen(
                    onNavigateToLogTask = { navController.navigate("log_task") },
                    onNavigateToLeaderboard = { navController.navigate("leaderboard") },
                    onNavigateToProfile = { navController.navigate("profile") },
                    onNavigateToAdmin = { navController.navigate("admin") },
                    onNavigateToPublicProfile = { userId -> navController.navigate("public_profile/$userId") }
                )
            }
            composable("log_task") {
                LogTaskScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable("leaderboard") {
                LeaderboardScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onUserClick = { userId -> navController.navigate("public_profile/$userId") }
                )
            }
            composable("profile") {
                ProfileScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onLogout = { 
                        isLoggedIn = false 
                    }
                )
            }
            composable("admin") {
                AdminDashboardScreen(
                     onNavigateBack = { navController.popBackStack() }
                )
            }
            composable("public_profile/{userId}") { backStackEntry ->
                val userId = backStackEntry.arguments?.getString("userId") ?: return@composable
                PublicProfileScreen(
                    userId = userId,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    } else {
        AuthNavigation(
            onAuthSuccess = { isLoggedIn = true }
        )
    }
}
