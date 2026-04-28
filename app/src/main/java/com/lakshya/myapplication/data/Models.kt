package com.lakshya.myapplication.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class User(
    @DocumentId val id: String = "",
    val name: String = "",
    val dob: String = "",
    val gender: String = "",
    val bloodGroup: String = "",
    val phone: String = "", // User's own phone number
    val emergencyContactName: String = "", // Separate name
    val emergencyContactPhone: String = "", // Separate phone
    val medicalHistory: String = "",
    val otherConditions: String = "",
    val medicalFiles: String = "",
    val isOnboarded: Boolean = false
)

data class Incident(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val timestamp: Timestamp = Timestamp.now(),
    val source: String = "manual",
    val status: String = "active"
)

data class RemoteTrigger(
    val type: String = "SHAKE",
    val active: Boolean = false
)

data class BusinessItem(
    val id: String = "",
    val name: String = "",
    val category: String = "",
    val price: String = "",
    val description: String = ""
)
