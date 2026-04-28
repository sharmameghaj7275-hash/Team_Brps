package com.lakshya.myapplication.ui.screens

import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import com.lakshya.myapplication.R
import com.lakshya.myapplication.viewmodel.MainViewModel

@Composable
fun EmergencyReportScreen(viewModel: MainViewModel, navController: NavController) {
    AndroidView<View>(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            val view = LayoutInflater.from(ctx).inflate(R.layout.activity_emergency_report, null)
            
            view.findViewById<View>(R.id.btnBack)?.setOnClickListener {
                navController.popBackStack()
            }

            view.findViewById<Button>(R.id.btnCancelEmergency)?.setOnClickListener {
                navController.popBackStack()
            }
            
            view
        }
    )
}
