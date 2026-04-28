package com.lakshya.myapplication.ui.screens

import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import com.lakshya.myapplication.R
import com.lakshya.myapplication.viewmodel.MainViewModel
import com.lakshya.myapplication.viewmodel.UiState

@Composable
fun PersonalScreen(viewModel: MainViewModel, navController: NavController) {
    val context = LocalContext.current
    val userState by viewModel.userState.collectAsState()

    AndroidView<View>(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            val view = LayoutInflater.from(ctx).inflate(R.layout.activity_main, null)
            
            // SOS Routing
            view.findViewById<View>(R.id.btnSOS)?.setOnClickListener {
                navController.navigate("emergency_report")
            }

            // Edit Profile Routing
            view.findViewById<View>(R.id.btnEdit)?.setOnClickListener {
                viewModel.triggerOnboarding()
            }

            // Driving Mode Routing from Quick Actions
            view.findViewById<View>(R.id.cardDrivingMode)?.setOnClickListener {
                navController.navigate("driving_mode")
            }

            view
        },
        update = { view ->
            val state = userState
            if (state is UiState.Success) {
                val data = state.data
                if (data != null) {
                    // Update Name
                    view.findViewById<TextView>(R.id.tvUserName)?.text = data.name.ifBlank { "User" }
                    
                    // Update Initials
                    val avatarText = if (data.name.isNotBlank()) {
                        val parts = data.name.split(" ")
                        if (parts.size > 1) {
                            parts[0].take(1).uppercase() + parts.last().take(1).uppercase()
                        } else {
                            data.name.take(1).uppercase()
                        }
                    } else "U"
                    
                    view.findViewById<TextView>(R.id.tvAvatar)?.text = avatarText
                    
                    // Find and update Blood/Medical tags by searching for common patterns
                    findAndSetText(view, "Blood:", "Blood: ${data.bloodGroup}")
                    findAndSetText(view, "Non-diabetic", if (data.medicalHistory.isNotBlank()) data.medicalHistory else "No conditions")
                }
            }
        }
    )
}

/**
 * Recursive helper to find TextViews with specific placeholder text
 * and update them, as activity_main.xml structure is deep.
 */
private fun findAndSetText(root: View, placeholder: String, newText: String) {
    if (root is TextView && root.text.toString().contains(placeholder, ignoreCase = true)) {
        root.text = newText
        return
    }
    if (root is android.view.ViewGroup) {
        for (i in 0 until root.childCount) {
            findAndSetText(root.getChildAt(i), placeholder, newText)
        }
    }
}
