package com.lakshya.myapplication.ui.screens

import android.view.LayoutInflater
import android.view.View
import android.webkit.WebView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import com.lakshya.myapplication.R
import com.lakshya.myapplication.viewmodel.MainViewModel

@Composable
fun SafePlacesScreen(viewModel: MainViewModel, navController: NavController) {
    AndroidView<View>(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            val view = LayoutInflater.from(ctx).inflate(R.layout.activity_safe_places, null)
            
            view.findViewById<View>(R.id.btnBackNav)?.setOnClickListener {
                navController.popBackStack()
            }

            val webView = view.findViewById<WebView>(R.id.webViewMap)
            webView?.apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                loadUrl("file:///android_asset/safe_places_map.html")
            }
            
            view
        }
    )
}
