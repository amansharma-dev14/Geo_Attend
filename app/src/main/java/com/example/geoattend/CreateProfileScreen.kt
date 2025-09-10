@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.geoattend


import android.net.Uri
import io.github.jan.supabase.gotrue.gotrue
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import io.github.jan.supabase.storage.storage


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateProfileScreen(
    onProfileCreated: () -> Unit
) {
    val context = LocalContext.current

    val userId = supabaseClient.gotrue.currentUserOrNull()?.id

    var fullName by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var jobRole by remember { mutableStateOf("") }
    var dateOfJoining by remember { mutableStateOf("") }
    var emailAddress by remember { mutableStateOf("") }
    val branchOptions = listOf("Noida", "Mumbai", "Patna")
    var expanded by remember { mutableStateOf(false) }
    var selectedBranch by remember { mutableStateOf("") }
    var profileImageUrl by remember { mutableStateOf("") }

    var isUploading by remember { mutableStateOf(false) }

    val imageUri = remember { mutableStateOf<Uri?>(null) }
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        imageUri.value = uri
    }


    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(30.dp))
            Text(
                "Create Your Profile",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(20.dp))

            // image preview
            imageUri.value?.let {
                AsyncImage(
                    model = it,
                    contentDescription = "Profile Image",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentScale = ContentScale.Crop
                )
            }

           // Button to select image
            Button(onClick = { imagePickerLauncher.launch("image/*") }) {
                Text("Select Profile Image")
            }

            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("Full Name") },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedLabelColor = Color.DarkGray,
                    unfocusedLabelColor = Color.DarkGray,
                    focusedBorderColor = Color(0xFFF26C5B),
                    unfocusedBorderColor = Color.Gray
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = emailAddress,
                onValueChange = { emailAddress = it },
                label = { Text("Email Address") },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedLabelColor = Color.DarkGray,
                    unfocusedLabelColor = Color.DarkGray,
                    focusedBorderColor = Color(0xFFF26C5B),
                    unfocusedBorderColor = Color.Gray,
                    cursorColor = Color.Black
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { phoneNumber = it },
                label = { Text("Phone Number") },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedLabelColor = Color.DarkGray,
                    unfocusedLabelColor = Color.DarkGray,
                    focusedBorderColor = Color(0xFFF26C5B),
                    unfocusedBorderColor = Color.Gray,
                    cursorColor = Color.Black
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = selectedBranch,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Branch Office") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedLabelColor = Color.DarkGray,
                        unfocusedLabelColor = Color.DarkGray,
                        focusedBorderColor = Color(0xFFF26C5B),
                        unfocusedBorderColor = Color.Gray,
                        cursorColor = Color.Black
                    )
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    Surface(color = Color.White) {
                        Column {
                            branchOptions.forEach { branch ->
                                DropdownMenuItem(
                                    text = { Text(branch) },
                                    onClick = {
                                        selectedBranch = branch
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }

            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = jobRole,
                onValueChange = { jobRole = it },
                label = { Text("Job Role") },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedLabelColor = Color.DarkGray,
                    unfocusedLabelColor = Color.DarkGray,
                    focusedBorderColor = Color(0xFFF26C5B),
                    unfocusedBorderColor = Color.Gray,
                    cursorColor = Color.Black
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = dateOfJoining,
                onValueChange = { dateOfJoining = it },
                label = { Text("Date of Joining") },
                placeholder = { Text("DD/MM/YYYY") },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedLabelColor = Color.DarkGray,
                    unfocusedLabelColor = Color.DarkGray,
                    focusedBorderColor = Color(0xFFF26C5B),
                    unfocusedBorderColor = Color.Gray,
                    cursorColor = Color.Black
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Save Profile Button

            Button(
                onClick = {
                    if (userId.isNullOrEmpty()) {
                        Toast.makeText(context, "User not logged in", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    if (
                        fullName.isBlank() || phoneNumber.isBlank() || jobRole.isBlank()
                        || selectedBranch.isBlank() || dateOfJoining.isBlank() || emailAddress.isBlank()
                    ) {
                        Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    isUploading = true

                    val id = supabaseClient.gotrue.currentUserOrNull()?.id ?: return@Button

                    val email = supabaseClient.gotrue.currentUserOrNull()?.email ?: return@Button
                    val profile = mapOf(
                        "id" to id,
                        "fullName" to fullName,
                        "phoneNumber" to phoneNumber,
                        "jobRole" to jobRole,
                        "email" to email,
                        "branchOffice" to selectedBranch,
                        "dateOfJoining" to dateOfJoining)



                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            // Upload image to Supabase Storage
                            val imageFileName = "${id}_${fullName.replace(" ", "_")}.jpg"
                            val inputStream = context.contentResolver.openInputStream(imageUri.value!!)
                            val imageBytes = inputStream?.readBytes()

                            if (imageBytes != null) {
                                supabaseClient.storage
                                    .from("profile-images")
                                    .upload(imageFileName, imageBytes, upsert = true)
                            }

                            supabaseClient.postgrest["profile"].insert(profile)
                            withContext(Dispatchers.Main) {
                               // navController.navigate("home")
                                Toast.makeText(context, "Profile created successfully!", Toast.LENGTH_SHORT).show()
                                onProfileCreated()
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                            withContext(Dispatchers.Main) {
                                Toast.makeText(context, "Error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                },
                enabled = !isUploading,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF26C5B))
            ) {
                Text("Save Profile")
            }
        }
    }
}

