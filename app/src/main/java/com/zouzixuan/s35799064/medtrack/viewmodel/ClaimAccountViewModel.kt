package com.zouzixuan.s35799064.medtrack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zouzixuan.s35799064.medtrack.data.repository.ClaimResult
import com.zouzixuan.s35799064.medtrack.data.repository.PatientRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ClaimAccountUiState(
    val patientId: String = "",
    val phoneNumber: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val patientIdError: String? = null,
    val phoneError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val generalError: String? = null,
    val isLoading: Boolean = false
)

sealed interface ClaimAccountEvent {
    data object ClaimSuccess : ClaimAccountEvent
}

class ClaimAccountViewModel(
    private val patientRepository: PatientRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ClaimAccountUiState())
    val uiState: StateFlow<ClaimAccountUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<ClaimAccountEvent>()
    val events: SharedFlow<ClaimAccountEvent> = _events.asSharedFlow()

    fun onPatientIdChange(value: String) {
        _uiState.update {
            it.copy(
                patientId = value.trim(),
                patientIdError = null,
                generalError = null
            )
        }
    }

    fun onPhoneNumberChange(value: String) {
        _uiState.update {
            it.copy(
                phoneNumber = value.trim(),
                phoneError = null,
                generalError = null
            )
        }
    }

    fun onPasswordChange(value: String) {
        _uiState.update {
            it.copy(
                password = value,
                passwordError = null,
                generalError = null
            )
        }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update {
            it.copy(
                confirmPassword = value,
                confirmPasswordError = null,
                generalError = null
            )
        }
    }

    fun claimAccount() {
        val state = _uiState.value

        val patientIdError =
            if (state.patientId.isBlank()) "Patient ID is required" else null

        val phoneError = when {
            state.phoneNumber.isBlank() -> "Phone number is required"
            !state.phoneNumber.matches(Regex("^04\\d{8}$")) ->
                "Phone number must start with 04 and contain 10 digits"
            else -> null
        }

        val passwordError = when {
            state.password.isBlank() -> "Password is required"
            state.password.length < 8 -> "Password must be at least 8 characters"
            !state.password.any { it.isLetter() } ->
                "Password must contain at least one letter"
            !state.password.any { it.isDigit() } ->
                "Password must contain at least one number"
            else -> null
        }

        val confirmPasswordError = when {
            state.confirmPassword.isBlank() -> "Please confirm your password"
            state.confirmPassword != state.password -> "Passwords do not match"
            else -> null
        }

        if (
            patientIdError != null ||
            phoneError != null ||
            passwordError != null ||
            confirmPasswordError != null
        ) {
            _uiState.update {
                it.copy(
                    patientIdError = patientIdError,
                    phoneError = phoneError,
                    passwordError = passwordError,
                    confirmPasswordError = confirmPasswordError
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, generalError = null) }

            when (
                patientRepository.claimAccount(
                    patientId = state.patientId,
                    phoneNumber = state.phoneNumber,
                    newPassword = state.password
                )
            ) {
                ClaimResult.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _events.emit(ClaimAccountEvent.ClaimSuccess)
                }

                ClaimResult.InvalidPatientOrPhone -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            generalError = "Patient ID and phone number do not match"
                        )
                    }
                }

                ClaimResult.AlreadyClaimed -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            generalError = "This account has already been claimed"
                        )
                    }
                }
            }
        }
    }
}

class ClaimAccountViewModelFactory(
    private val patientRepository: PatientRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ClaimAccountViewModel(
            patientRepository = patientRepository
        ) as T
    }
}