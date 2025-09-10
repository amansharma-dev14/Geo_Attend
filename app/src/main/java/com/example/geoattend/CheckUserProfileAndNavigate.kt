package com.example.geoattend


import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import io.github.jan.supabase.gotrue.gotrue

@Composable
fun CheckUserProfileAndNavigate(viewModel: AuthViewModel, navController: NavHostController) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var isChecking by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        val userId = supabaseClient.gotrue.currentUserOrNull()?.id

        if (userId != null) {
            val profileExists = viewModel.checkUserProfileExists()
            isChecking = false

            if (profileExists) {
                navController.navigate("home") {
                    popUpTo("login") { inclusive = true }
                }
            } else {
                navController.navigate("create_profile") {
                    popUpTo("login") { inclusive = true }
                }
            }
        } else {
            Toast.makeText(context, "User not logged in", Toast.LENGTH_SHORT).show()
            navController.navigate("login") {
                popUpTo("profile_check") { inclusive = true }
            }
        }
    }

    if (isChecking) {
        // Optional loading UI
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    }
}

