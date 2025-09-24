package com.example.noteapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.noteapp.ui.theme.screens.HomeScreen
import com.example.noteapp.ui.theme.screens.LoginScreen
import com.example.noteapp.ui.theme.screens.SignupScreen
import com.example.noteapp.viewmodel.AuthViewModel
import com.example.noteapp.viewmodel.NoteViewModel

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Signup : Screen("signup")
    object Home : Screen("home")
}

@Composable
fun AppNavigation(authViewModel: AuthViewModel, noteViewModel: NoteViewModel) {
    val navController = rememberNavController()
    val isAuthenticated by authViewModel.isAuthenticated.collectAsState()

    println("🧭 Navigation: isAuthenticated = $isAuthenticated")

    // Handle authentication state changes
    LaunchedEffect(isAuthenticated) {
        println("🧭 Auth state changed: $isAuthenticated")
        if (isAuthenticated) {
            println("✅ User authenticated, navigating to Home")
            navController.navigate(Screen.Home.route) {
                popUpTo(Screen.Login.route) { inclusive = true }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = if (isAuthenticated) Screen.Home.route else Screen.Login.route
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onNavigateToSignup = {
                    navController.navigate(Screen.Signup.route)
                },
                onLoginSuccess = {
                    // This will be handled by the LaunchedEffect above
                    println("🎯 Login success callback received")
                }
            )
        }

        composable(Screen.Signup.route) {
            SignupScreen(
                authViewModel = authViewModel,
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route)
                },
                onSignupSuccess = {
                    // This will be handled by the LaunchedEffect above
                    println("🎯 Signup success callback received")
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                noteViewModel = noteViewModel,
                authViewModel = authViewModel,
                onLogout = {
                    authViewModel.logout()
                }
            )
        }
    }
}