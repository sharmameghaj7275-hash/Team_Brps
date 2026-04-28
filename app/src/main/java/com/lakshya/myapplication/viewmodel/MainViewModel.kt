package com.lakshya.myapplication.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.AuthCredential
import com.lakshya.myapplication.data.Incident
import com.lakshya.myapplication.data.User
import com.lakshya.myapplication.repository.FirebaseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}

class MainViewModel(private val repository: FirebaseRepository) : ViewModel() {

    private val _userState = MutableStateFlow<UiState<User?>>(UiState.Loading)
    val userState: StateFlow<UiState<User?>> = _userState.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _incidents = MutableStateFlow<List<Incident>>(emptyList())
    val incidents: StateFlow<List<Incident>> = _incidents.asStateFlow()

    private val _authState = MutableStateFlow<Boolean>(repository.isUserLoggedIn())
    val authState: StateFlow<Boolean> = _authState.asStateFlow()

    private val _onboardingRequired = MutableStateFlow(false)
    val onboardingRequired: StateFlow<Boolean> = _onboardingRequired.asStateFlow()

    private val _isFirstTimeSetup = MutableStateFlow(false)
    val isFirstTimeSetup: StateFlow<Boolean> = _isFirstTimeSetup.asStateFlow()

    private var hasLoaded = false

    init {
        if (repository.isUserLoggedIn()) {
            loadUserData()
        } else {
            _userState.value = UiState.Success(null)
            hasLoaded = true
        }
    }

    private fun loadUserData() {
        viewModelScope.launch {
            _userState.value = UiState.Loading
            try {
                val uid = repository.getCurrentUserId()
                if (uid != null) {
                    val user = repository.getUser(uid)
                    _userState.value = UiState.Success(user)

                    if (user == null) {
                        _onboardingRequired.value = true
                        _isFirstTimeSetup.value = true
                    } else {
                        val isNameBlank = user.name.isBlank()
                        _onboardingRequired.value = !user.isOnboarded || isNameBlank
                        _isFirstTimeSetup.value = !user.isOnboarded || isNameBlank
                    }

                    hasLoaded = true
                    if (user != null) {
                        observeIncidents()
                        setupRemoteTriggerListener()
                    }
                } else {
                    _userState.value = UiState.Success(null)
                    _onboardingRequired.value = false
                    hasLoaded = true
                }
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error loading user data", e)
                _userState.value = UiState.Error("Init Error: ${e.message}")
                hasLoaded = false
            }
        }
    }

    fun ensureLoaded() {
        if (!hasLoaded && repository.isUserLoggedIn()) {
            loadUserData()
        }
    }

    fun login(email: String, pass: String) {
        viewModelScope.launch {
            _isSaving.value = true
            try {
                repository.signIn(email, pass)
                hasLoaded = false
                _authState.value = true
                loadUserData()
            } catch (e: Exception) {
                _userState.value = UiState.Error("Login Failed: ${e.message}")
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun signInWithCredential(credential: AuthCredential, displayName: String? = null) {
        viewModelScope.launch {
            _isSaving.value = true
            try {
                Log.i("AUTH_DEBUG", "Step 3: Calling Firebase signInWithCredential...")
                
                // Add a timeout to prevent infinite hang
                val result = withTimeoutOrNull(15000) {
                    repository.signInWithCredential(credential)
                    true
                }

                if (result == null) {
                    Log.e("AUTH_DEBUG", "Step 3 FAIL: Firebase timed out. Check SHA-1 and Internet.")
                    _userState.value = UiState.Error("Firebase timed out. Check connection/SHA-1.")
                    return@launch
                }

                Log.i("AUTH_DEBUG", "Step 4: Firebase Auth Success!")
                val uid = repository.getCurrentUserId()
                if (uid != null) {
                    val existingUser = repository.getUser(uid)
                    if (existingUser == null) {
                        Log.i("AUTH_DEBUG", "Step 5: New user, creating profile...")
                        val newUser = User(id = uid, name = displayName ?: "Google User", isOnboarded = false)
                        repository.saveUser(newUser)
                    }
                }
                hasLoaded = false
                _authState.value = true
                loadUserData()
            } catch (e: Exception) {
                Log.e("AUTH_DEBUG", "Step 3 FAIL: Firebase Exception: ${e.message}", e)
                _userState.value = UiState.Error("Google Login Failed: ${e.message}")
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun register(email: String, pass: String) {
        viewModelScope.launch {
            _isSaving.value = true
            try {
                repository.signUp(email, pass)
                hasLoaded = false
                _onboardingRequired.value = true
                _isFirstTimeSetup.value = true
                _authState.value = true
                loadUserData()
            } catch (e: Exception) {
                _userState.value = UiState.Error("Registration Failed: ${e.message}")
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun logout() {
        repository.signOut()
        _authState.value = false
        _userState.value = UiState.Success(null)
        _onboardingRequired.value = false
        _isFirstTimeSetup.value = false
        hasLoaded = false
    }

    fun triggerOnboarding() {
        _onboardingRequired.value = true
        _isFirstTimeSetup.value = false
    }

    fun cancelOnboarding() {
        _onboardingRequired.value = false
    }

    fun saveUser(user: User) {
        if (_isSaving.value) return

        viewModelScope.launch {
            _isSaving.value = true
            try {
                val uid = repository.getCurrentUserId()
                if (uid == null) {
                    _userState.value = UiState.Error("Not logged in.")
                    return@launch
                }
                val userWithId = user.copy(id = uid, isOnboarded = true)
                repository.saveUser(userWithId)
                _userState.value = UiState.Success(userWithId)
                _onboardingRequired.value = false
                _isFirstTimeSetup.value = false
                hasLoaded = true
                observeIncidents()
                setupRemoteTriggerListener()
            } catch (e: Exception) {
                _userState.value = UiState.Error("Save failed: ${e.message}")
            } finally {
                _isSaving.value = false
            }
        }
    }

    private fun observeIncidents() {
        viewModelScope.launch {
            repository.getIncidents().collect {
                _incidents.value = it
            }
        }
    }

    private fun setupRemoteTriggerListener() {
        repository.listenToRemoteTrigger { type ->
            Log.d("Medlink", "Remote trigger: $type")
        }
    }

    fun triggerEmergency(context: Context, source: String = "manual") {
        viewModelScope.launch {
            val currentUser = (userState.value as? UiState.Success)?.data
            val userName = currentUser?.name ?: "Unknown"
            repository.triggerEmergency(context, source, userName)
        }
    }

    fun simulateTrigger(type: String) {
        viewModelScope.launch {
            repository.simulateTrigger(type)
        }
    }

    suspend fun fetchUserById(userId: String): User? {
        return repository.getUser(userId)
    }
}
