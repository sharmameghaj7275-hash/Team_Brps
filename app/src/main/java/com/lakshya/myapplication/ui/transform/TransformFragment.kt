package com.lakshya.myapplication.ui.transform

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.lakshya.myapplication.R

/**
 * Simplified TransformFragment to resolve build errors related to missing view binding.
 * This fragment now uses standard inflation with the template layout.
 */
class TransformFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the template layout which is used across various screens
        return inflater.inflate(R.layout.activity_main, container, false)
    }
}
