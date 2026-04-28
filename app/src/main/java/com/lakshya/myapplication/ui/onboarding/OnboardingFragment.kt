package com.lakshya.myapplication.ui.onboarding

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.ViewModelProvider
import com.lakshya.myapplication.R
import com.lakshya.myapplication.data.User
import com.lakshya.myapplication.repository.FirebaseRepository
import com.lakshya.myapplication.viewmodel.MainViewModel

/**
 * Legacy Fragment. The project is moving towards Compose-based OnboardingScreen.
 * Fixed layout references and IDs to resolve build errors.
 */
class OnboardingFragment : Fragment() {

    private val viewModel: MainViewModel by activityViewModels {
        object : ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return MainViewModel(FirebaseRepository()) as T
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Use activity_onboarding as it is the current standard Step 1 layout
        return inflater.inflate(R.layout.activity_onboarding, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Using IDs from activity_onboarding.xml: etFullName and btnContinue
        val etFullName = view.findViewById<EditText>(R.id.etFullName)
        val btnContinue = view.findViewById<Button>(R.id.btnContinue)

        btnContinue?.setOnClickListener {
            val name = etFullName?.text?.toString()?.trim().orEmpty()

            if (name.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter your name", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.saveUser(
                User(
                    name = name,
                    dob = "",
                    gender = "Unknown",
                    bloodGroup = "Unknown",
                    phone = "",
                    emergencyContactName = "",
                    emergencyContactPhone = "",
                    medicalHistory = "None",
                    isOnboarded = true
                )
            )
        }
    }
}
