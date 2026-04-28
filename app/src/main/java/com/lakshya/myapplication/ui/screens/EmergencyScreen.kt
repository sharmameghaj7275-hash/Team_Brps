package com.lakshya.myapplication.ui.screens

import android.view.LayoutInflater
import android.view.View
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import com.lakshya.myapplication.R
import com.lakshya.myapplication.Screen
import com.lakshya.myapplication.viewmodel.MainViewModel

@Composable
fun EmergencyScreen(viewModel: MainViewModel, navController: NavController) {
    AndroidView<View>(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            val view = LayoutInflater.from(ctx).inflate(R.layout.fragment_organisations, null)
            
            // Map to the new IDs in fragment_organisations.xml
            view.findViewById<View>(R.id.cardRFIDScanner)?.setOnClickListener {
                navController.navigate(Screen.Scanner.route)
            }

            view.findViewById<View>(R.id.cardSafePlaces)?.setOnClickListener {
                navController.navigate(Screen.SafePlaces.route)
            }

            view
        },
        update = { view ->
        }
    )
}
