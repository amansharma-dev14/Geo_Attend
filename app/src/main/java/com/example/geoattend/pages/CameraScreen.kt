package com.example.geoattend.pages

import android.widget.Toast
import androidx.camera.core.CameraSelector
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavHostController
import com.example.geoattend.AuthViewModel
import com.example.geoattend.utils.captureBitmapFromCamera
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberPermissionState
import kotlinx.coroutines.delay

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraScreen(
    navController: NavHostController,
    type: String,
    authViewModel: AuthViewModel,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val cameraPermissionState = rememberPermissionState(android.Manifest.permission.CAMERA)
    val locationPermissionState = rememberPermissionState(android.Manifest.permission.ACCESS_FINE_LOCATION)

    // Camera controller with front camera
    val cameraController = remember {
        LifecycleCameraController(context).apply {
            cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA
        }
    }

    // Launch permission request once
    LaunchedEffect(Unit) {
        cameraPermissionState.launchPermissionRequest()
        locationPermissionState.launchPermissionRequest()
    }

    // Camera Preview View
    AndroidView(
        factory = { ctx ->
            PreviewView(ctx).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
                controller = cameraController
            }
        },
        modifier = Modifier.fillMaxSize()
    )

    // Face match + attendance logic runs only once
    LaunchedEffect(Unit) {
        try {
            cameraController.bindToLifecycle(lifecycleOwner)
            delay(2000)

            val bitmap = captureBitmapFromCamera(context, cameraController)
            //val matched = authViewModel.matchFaceWithSupabase(context,bitmap)
            val matched = authViewModel.matchFaceWithSupabaseUsingFaceNet(context, bitmap)
            val location = authViewModel.getCurrentLocation(context)

            if (matched) {
                authViewModel.markAttendance(type, location)
                Toast.makeText(context, "$type success", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Face mismatch", Toast.LENGTH_SHORT).show()
            }

            // Navigate back after operation
            onClose()
        } catch (e: Exception) {
            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    // Optional: manual back button
    Button(onClick = onClose) {
        Text("Back")
    }
}

