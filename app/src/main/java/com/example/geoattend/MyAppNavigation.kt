package com.example.geoattend

import android.annotation.SuppressLint
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.geoattend.pages.CameraScreen
import com.example.geoattend.pages.HomePage
import com.example.geoattend.pages.LoginPage
import com.example.geoattend.pages.SignUpPage

@SuppressLint("StateFlowValueCalledInComposition")
@Composable
fun MyAppNavigation(modifier: Modifier = Modifier, authViewModel: AuthViewModel) {
    val navController = rememberNavController()


    if (authViewModel.authState.value is AuthState.Authenticated) {
        CheckUserProfileAndNavigate(authViewModel, navController)
    }

    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginPage(modifier, navController, authViewModel)
        }
        composable("signup") {
            SignUpPage(modifier, navController, authViewModel)
        }
        composable("home") {
            HomePage(modifier, navController, authViewModel)
        }
        composable("create_profile") {
            CreateProfileScreen(
                onProfileCreated = {
                    navController.navigate("home") {
                        popUpTo("create_profile") { inclusive = true }
                    }
                }
            )
        }
        composable("profile_check") {
            CheckUserProfileAndNavigate(authViewModel, navController)
        }

        composable("camera_screen/{type}") { backStackEntry ->
            val type = backStackEntry.arguments?.getString("type") ?: "check_in"
            CameraScreen(
                navController = navController,
                type = type,
                authViewModel = authViewModel,
                onClose = { navController.popBackStack() }
            )
        }

    }
}


