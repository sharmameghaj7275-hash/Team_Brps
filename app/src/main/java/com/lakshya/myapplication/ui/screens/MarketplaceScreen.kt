package com.lakshya.myapplication.ui.screens

import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.lakshya.myapplication.R

@Composable
fun MarketplaceScreen() {
    AndroidView<View>(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            val view = LayoutInflater.from(ctx).inflate(R.layout.fragment_marketplace, null)
            
            view.findViewById<View>(R.id.cardMedicines)?.setOnClickListener {
                Toast.makeText(ctx, "Opening Pharmacy...", Toast.LENGTH_SHORT).show()
            }
            
            view.findViewById<View>(R.id.cardDoctors)?.setOnClickListener {
                Toast.makeText(ctx, "Finding Doctors Near You...", Toast.LENGTH_SHORT).show()
            }

            view.findViewById<View>(R.id.cardTests)?.setOnClickListener {
                Toast.makeText(ctx, "Loading Lab Tests...", Toast.LENGTH_SHORT).show()
            }
            
            view
        },
        update = { view ->
        }
    )
}
