package com.lakshya.myapplication.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.GoogleAuthProvider
import com.lakshya.myapplication.R
import com.lakshya.myapplication.viewmodel.MainViewModel
import com.lakshya.myapplication.viewmodel.UiState
import kotlinx.coroutines.launch

private fun Context.findActivity(): Activity? {
    var context = this
    while (context is ContextWrapper) {
        if (context is Activity) return context
        context = context.baseContext
    }
    return null
}

@Composable
fun AuthScreen(viewModel: MainViewModel) {
    val isSaving by viewModel.isSaving.collectAsState()
    val userState by viewModel.userState.collectAsState()
    var isRegistering by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = CredentialManager.create(context)

    LaunchedEffect(userState) {
        if (userState is UiState.Error) {
            Toast.makeText(context, (userState as UiState.Error).message, Toast.LENGTH_LONG).show()
        }
    }

    AndroidView<View>(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            val view = LayoutInflater.from(ctx).inflate(R.layout.activity_login, null)
            
            val etEmail = view.findViewById<EditText>(R.id.etEmail)
            val etPassword = view.findViewById<EditText>(R.id.etPassword)
            val btnLogin = view.findViewById<Button>(R.id.btnLogin)
            val btnGoogle = view.findViewById<Button>(R.id.btnGoogleSignIn)
            val tvRegister = view.findViewById<TextView>(R.id.tvRegister)
            val tvWelcomeTitle = view.findViewById<TextView>(R.id.tvWelcomeTitle)
            val tvWelcomeSubtitle = view.findViewById<TextView>(R.id.tvWelcomeSubtitle)
            val tvPrompt = view.findViewById<TextView>(R.id.tvPrompt)

            fun updateUi() {
                if (isRegistering) {
                    tvWelcomeTitle?.text = "Create Account"
                    tvWelcomeSubtitle?.text = "Join our medical ecosystem"
                    btnLogin?.text = "Register"
                    tvPrompt?.text = "Already have an account? "
                    tvRegister?.text = "Login"
                } else {
                    tvWelcomeTitle?.text = "Welcome Back"
                    tvWelcomeSubtitle?.text = "Login to your medical ecosystem"
                    btnLogin?.text = "Login"
                    tvPrompt?.text = "Need an account? "
                    tvRegister?.text = "Register"
                }
            }

            btnLogin?.setOnClickListener {
                val email = etEmail?.text?.toString()?.trim().orEmpty()
                val password = etPassword?.text?.toString()?.trim().orEmpty()

                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(ctx, "Please enter email and password", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                if (isRegistering) {
                    viewModel.register(email, password)
                } else {
                    viewModel.login(email, password)
                }
            }

            tvRegister?.setOnClickListener {
                isRegistering = !isRegistering
                updateUi()
            }

            btnGoogle?.setOnClickListener {
                scope.launch {
                    try {
                        val activity = context.findActivity() ?: return@launch
                        
                        val googleIdOption = GetGoogleIdOption.Builder()
                            .setFilterByAuthorizedAccounts(false)
                            .setServerClientId(ctx.getString(R.string.default_web_client_id))
                            .setAutoSelectEnabled(true)
                            .build()

                        val request = GetCredentialRequest.Builder()
                            .addCredentialOption(googleIdOption)
                            .build()

                        val result = credentialManager.getCredential(activity, request)
                        val credential = result.credential

                        if (credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                            val authCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
                            viewModel.signInWithCredential(authCredential, googleIdTokenCredential.displayName)
                        }
                    } catch (e: GetCredentialException) {
                        Log.e("AuthScreen", "Google Sign-In failed", e)
                        Toast.makeText(ctx, "Google Sign-In failed: ${e.message}", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        Log.e("AuthScreen", "Unexpected error during Sign-In", e)
                    }
                }
            }
            updateUi()
            view
        },
        update = { view ->
            val btnLogin = view.findViewById<Button>(R.id.btnLogin)
            val btnGoogle = view.findViewById<Button>(R.id.btnGoogleSignIn)
            btnLogin?.isEnabled = !isSaving
            btnGoogle?.isEnabled = !isSaving
            btnLogin?.alpha = if (isSaving) 0.5f else 1.0f
        }
    )
}
