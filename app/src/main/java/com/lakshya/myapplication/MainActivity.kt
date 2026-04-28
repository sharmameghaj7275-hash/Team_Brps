package com.lakshya.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.lakshya.myapplication.repository.FirebaseRepository
import com.lakshya.myapplication.ui.screens.*
import com.lakshya.myapplication.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Force Light Mode to avoid UI errors in hardcoded layouts
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)

        val repository = FirebaseRepository()
        val viewModel = MainViewModel(repository)

        setContent {
            val navController = rememberNavController()
            val authState by viewModel.authState.collectAsState()
            val onboardingRequired by viewModel.onboardingRequired.collectAsState()

            if (!authState) {
                AuthScreen(viewModel)
            } else if (onboardingRequired) {
                OnboardingScreen(viewModel, navController)
            } else {
                MainApp(viewModel)
            }
        }
    }
}

sealed class Screen(val route: String) {
    object SafePlaces : Screen("safe_places")
    object Scanner : Screen("scanner")
    object DrivingMode : Screen("driving_mode")
    object EmergencyReport : Screen("emergency_report")
}
