package com.example.geoattend.pages

import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.geoattend.AuthState
import com.example.geoattend.AuthViewModel
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.media3.common.util.Log
import androidx.media3.common.util.UnstableApi
import com.example.geoattend.SwipeToCheckButton


@OptIn(UnstableApi::class)
@Composable
fun HomePage(modifier: Modifier = Modifier, navController: NavController, authViewModel: AuthViewModel) {

    val authState = authViewModel.authState.collectAsState()

    LaunchedEffect(authState.value) {
        when (authState.value) {
            is AuthState.Unauthenticated -> navController.navigate("login")
            else -> Unit
        }
    }

    val authViewModel: AuthViewModel = viewModel()
    val userProfile by authViewModel.userProfile.collectAsState()

    LaunchedEffect(Unit) {
        authViewModel.fetchUserProfile()
    }


    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 18.dp)
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Profile image + name + role
                userProfile?.let { profile ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val imageUrl = authViewModel.getPublicProfileImageUrl(fullName = profile.fullName, id = profile.id)
                        AsyncImage(
                            model = imageUrl,
                            contentDescription = "Profile Image",
                            modifier = Modifier
                                .size(55.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = " ${profile.fullName}",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp, // Increase name size
                                    color = Color.Black // Set name color
                                )
                            )
                            Text(
                                text = " ${profile.jobRole}",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 18.sp, // Increase role size
                                    color = Color.DarkGray // Set role color
                                )
                            )
                        }

                    }

                    // Notification bell icon
                    IconButton(onClick = { /* Handle bell click */ }) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            modifier = Modifier
                                .size(35.dp)
                                .background(Color(0xFFF6F6F6), shape = CircleShape)
                                .padding(6.dp)
                        )
                    }
                }
            }

            SwipeToCheckButton(
                buttonText = "Slide to Check-In",
                onSwiped = {
                    try {
                        navController.navigate("camera_screen/check_in")
                    } catch (e: Exception) {
                        Log.e("NavigationError", "Failed to navigate: ${e.message}", e)
                    }
                }

            )
            SwipeToCheckButton(
                buttonText = "Slide to Check-Out",
                onSwiped = {

                }
            )
            
        }
    }
}

