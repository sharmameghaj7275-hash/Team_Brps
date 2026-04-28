package com.lakshya.myapplication.ui.screens

import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.widget.*
import androidx.compose.runtime.*
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import com.lakshya.myapplication.R
import com.lakshya.myapplication.data.User
import com.lakshya.myapplication.viewmodel.MainViewModel
import com.lakshya.myapplication.viewmodel.UiState

@Composable
fun OnboardingScreen(viewModel: MainViewModel, navController: NavController) {
    val userState by viewModel.userState.collectAsState()
    val isSaving by viewModel.isSaving.collectAsState()
    val isFirstTimeSetup by viewModel.isFirstTimeSetup.collectAsState()
    
    val currentUserData = remember { mutableStateOf(User()) }

    LaunchedEffect(userState) {
        if (userState is UiState.Success) {
            (userState as UiState.Success<User?>).data?.let {
                currentUserData.value = it
            }
        }
    }

    var currentStep by remember { mutableIntStateOf(1) }

    key(currentStep) {
        AndroidView<View>(
            factory = { ctx ->
                val layoutId = when (currentStep) {
                    1 -> R.layout.activity_onboarding
                    2 -> R.layout.activity_onboarding_step2
                    3 -> R.layout.activity_onboarding_step3
                    else -> R.layout.activity_onboarding
                }
                LayoutInflater.from(ctx).inflate(layoutId, null)
            },
            update = { view ->
                when (currentStep) {
                    1 -> setupStep1(view, viewModel, currentUserData, isFirstTimeSetup) { currentStep = 2 }
                    2 -> setupStep2(view, currentUserData, { currentStep = 1 }, { currentStep = 3 })
                    3 -> setupStep3(view, viewModel, currentUserData, isSaving) { currentStep = 2 }
                }
            }
        )
    }
}

private fun setupStep1(view: View, viewModel: MainViewModel, data: MutableState<User>, isFirstTime: Boolean, onNext: () -> Unit) {
    val etFullName = view.findViewById<EditText>(R.id.etFullName)
    val etDOB = view.findViewById<EditText>(R.id.etDOB)
    val etPhone = view.findViewById<EditText>(R.id.etPhone)
    val rgGender = view.findViewById<RadioGroup>(R.id.rgGender)
    val btnContinue = view.findViewById<Button>(R.id.btnContinue)
    val btnBack = view.findViewById<Button>(R.id.btnBack)

    etFullName?.setText(data.value.name)
    etDOB?.setText(data.value.dob)
    etPhone?.setText(data.value.phone)
    
    if (data.value.gender == "Male") view.findViewById<RadioButton>(R.id.rbMale)?.isChecked = true
    else if (data.value.gender == "Female") view.findViewById<RadioButton>(R.id.rbFemale)?.isChecked = true

    val validate = {
        val isValid = etFullName?.text?.isNotBlank() == true && 
                      etDOB?.text?.isNotBlank() == true && 
                      etPhone?.text?.isNotBlank() == true
        btnContinue?.isEnabled = isValid
        btnContinue?.alpha = if (isValid) 1f else 0.5f
    }
    
    val watcher = object : TextWatcher {
        override fun afterTextChanged(s: Editable?) { validate() }
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
    }

    etFullName?.addTextChangedListener(watcher)
    etDOB?.addTextChangedListener(watcher)
    etPhone?.addTextChangedListener(watcher)
    validate()

    btnBack?.setOnClickListener { 
        if (isFirstTime) viewModel.logout() else viewModel.cancelOnboarding()
    }
    
    btnContinue?.setOnClickListener {
        val selectedGenderId = rgGender?.checkedRadioButtonId ?: -1
        val gender = if (selectedGenderId != -1) {
            view.findViewById<RadioButton>(selectedGenderId)?.text?.toString() ?: ""
        } else ""

        data.value = data.value.copy(
            name = etFullName?.text?.toString().orEmpty(),
            dob = etDOB?.text?.toString().orEmpty(),
            gender = gender,
            phone = etPhone?.text?.toString().orEmpty()
        )
        onNext()
    }
}

private fun setupStep2(view: View, data: MutableState<User>, onBack: () -> Unit, onNext: () -> Unit) {
    val spinBloodGroup = view.findViewById<Spinner>(R.id.spinBloodGroup)
    val cbDiabetic = view.findViewById<CheckBox>(R.id.cbDiabetic)
    val cbHeart = view.findViewById<CheckBox>(R.id.cbHeartCondition)
    val cbAsthma = view.findViewById<CheckBox>(R.id.cbAsthma)
    val cbEpilepsy = view.findViewById<CheckBox>(R.id.cbEpilepsy)
    val cbHighBP = view.findViewById<CheckBox>(R.id.cbHighBP)
    val etOtherConditions = view.findViewById<EditText>(R.id.etOtherConditions)
    val btnContinue = view.findViewById<Button>(R.id.btnContinue)
    val btnBack = view.findViewById<Button>(R.id.btnBack)

    val bloodGroups = view.context.resources.getStringArray(R.array.blood_groups)
    val adapter = ArrayAdapter(view.context, android.R.layout.simple_spinner_item, bloodGroups)
    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
    spinBloodGroup?.adapter = adapter

    val selection = bloodGroups.indexOf(data.value.bloodGroup)
    if (selection != -1) spinBloodGroup?.setSelection(selection)

    val history = data.value.medicalHistory
    cbDiabetic?.isChecked = history.contains("Diabetic")
    cbHeart?.isChecked = history.contains("Heart Condition")
    cbAsthma?.isChecked = history.contains("Asthma")
    cbEpilepsy?.isChecked = history.contains("Epilepsy")
    cbHighBP?.isChecked = history.contains("High BP")
    
    etOtherConditions?.setText(data.value.otherConditions)

    btnBack?.setOnClickListener { onBack() }
    btnContinue?.setOnClickListener {
        val conditions = mutableListOf<String>()
        if (cbDiabetic?.isChecked == true) conditions.add("Diabetic")
        if (cbHeart?.isChecked == true) conditions.add("Heart Condition")
        if (cbAsthma?.isChecked == true) conditions.add("Asthma")
        if (cbEpilepsy?.isChecked == true) conditions.add("Epilepsy")
        if (cbHighBP?.isChecked == true) conditions.add("High BP")
        
        data.value = data.value.copy(
            bloodGroup = spinBloodGroup?.selectedItem?.toString() ?: "Unknown",
            medicalHistory = conditions.joinToString(", "),
            otherConditions = etOtherConditions?.text?.toString().orEmpty()
        )
        onNext()
    }
}

private fun setupStep3(view: View, viewModel: MainViewModel, data: MutableState<User>, isSaving: Boolean, onBack: () -> Unit) {
    val etContactName = view.findViewById<EditText>(R.id.etContactName)
    val etContactPhone = view.findViewById<EditText>(R.id.etContactPhone)
    val etMedicalFiles = view.findViewById<EditText>(R.id.etMedicalFiles)
    val btnFinish = view.findViewById<Button>(R.id.btnFinish)
    val btnBack = view.findViewById<Button>(R.id.btnBack)

    etContactName?.setText(data.value.emergencyContactName)
    etContactPhone?.setText(data.value.emergencyContactPhone)
    etMedicalFiles?.setText(data.value.medicalFiles)

    val validate = {
        val isValid = etContactName?.text?.isNotBlank() == true && 
                      etContactPhone?.text?.isNotBlank() == true
        btnFinish?.isEnabled = !isSaving && isValid
        btnFinish?.alpha = if (isValid) 1f else 0.5f
    }
    
    val watcher = object : TextWatcher {
        override fun afterTextChanged(s: Editable?) { validate() }
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
    }

    etContactName?.addTextChangedListener(watcher)
    etContactPhone?.addTextChangedListener(watcher)
    validate()

    btnBack?.setOnClickListener { onBack() }
    btnFinish?.setOnClickListener {
        val finalUser = data.value.copy(
            emergencyContactName = etContactName?.text?.toString().orEmpty(),
            emergencyContactPhone = etContactPhone?.text?.toString().orEmpty(),
            medicalFiles = etMedicalFiles?.text?.toString().orEmpty(),
            isOnboarded = true
        )
        viewModel.saveUser(finalUser)
    }
}
