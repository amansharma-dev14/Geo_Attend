package com.example.geoattend

import kotlinx.serialization.Serializable

@Serializable
data class AttendanceRecord(
    //val user_id: String,
    val type: String,
    val timestamp: String,
    val latitude: Double,
    val longitude: Double,
    val date: String,
    val is_in_office: Boolean
)
