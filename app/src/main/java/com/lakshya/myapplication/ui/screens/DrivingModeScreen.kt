package com.lakshya.myapplication.ui.screens

import android.view.LayoutInflater
import android.view.View
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import com.lakshya.myapplication.R
import com.lakshya.myapplication.viewmodel.MainViewModel

@Composable
fun DrivingModeScreen(viewModel: MainViewModel, navController: NavController) {
    AndroidView<View>(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            val view = LayoutInflater.from(ctx).inflate(R.layout.activity_driving_mode, null)
            
            view.findViewById<View>(R.id.btnBack)?.setOnClickListener {
                navController.popBackStack()
            }
            
            view
        }
    )
}
