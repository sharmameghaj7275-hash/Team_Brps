package com.lakshya.myapplication.ui.screens

import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import com.lakshya.myapplication.R
import com.lakshya.myapplication.util.QRHelper
import com.lakshya.myapplication.viewmodel.MainViewModel
import com.lakshya.myapplication.viewmodel.UiState

@Composable
fun ProfileScreen(viewModel: MainViewModel, navController: NavController) {
    val userState by viewModel.userState.collectAsState()
    var showLogoutDialog by remember { mutableStateOf(false) }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Logout") },
            text = { Text("Are you sure you want to log out of MedLink?") },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                    viewModel.logout()
                }) {
                    Text("Logout")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    AndroidView<View>(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            val view = LayoutInflater.from(ctx).inflate(R.layout.fragment_profile, null)
            
            view.findViewById<View>(R.id.btnEditProfile)?.setOnClickListener {
                viewModel.triggerOnboarding()
            }

            view.findViewById<View>(R.id.btnLogout)?.setOnClickListener {
                showLogoutDialog = true
            }

            view
        },
        update = { view ->
            val state = userState
            if (state is UiState.Success) {
                val user = state.data
                view.findViewById<TextView>(R.id.tvProfileName)?.text = user?.name ?: "Full Name"
                view.findViewById<TextView>(R.id.tvProfileAge)?.text = 
                    "${user?.dob ?: "DDMMYYYY"} • ${user?.gender ?: "Unknown"} • ${user?.bloodGroup ?: "Unknown"}"
                
                view.findViewById<TextView>(R.id.tvBloodGroup)?.text = user?.bloodGroup ?: "N/A"
                view.findViewById<TextView>(R.id.tvConditions)?.text = user?.medicalHistory ?: "None"

                user?.let { u ->
                    // Construct offline data string
                    val offlineData = "MEDLINK_v1\n" +
                            "Name: ${u.name}\n" +
                            "Blood: ${u.bloodGroup}\n" +
                            "DOB: ${u.dob}\n" +
                            "Conditions: ${u.medicalHistory}\n" +
                            "Other: ${u.otherConditions}\n" +
                            "Contact: ${u.emergencyContactName} (${u.emergencyContactPhone})"
                    
                    val qrBitmap = QRHelper.generateQRCode(offlineData)
                    qrBitmap?.let {
                        view.findViewById<ImageView>(R.id.ivQRCode)?.setImageBitmap(it)
                    }
                }
            }
        }
    )
}
