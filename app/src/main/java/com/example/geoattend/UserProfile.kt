package com.example.geoattend

import kotlinx.serialization.Serializable

@Serializable

data class UserProfile(
    val id: String,
    val fullName: String,
    val phoneNumber: String,
    val jobRole: String,
    val email: String,
    val branchOffice: String,
    val dateOfJoining: String

)
