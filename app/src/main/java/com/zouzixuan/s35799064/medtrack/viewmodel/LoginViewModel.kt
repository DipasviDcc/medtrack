package com.zouzixuan.s35799064.medtrack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zouzixuan.s35799064.medtrack.data.repository.LoginResult
import com.zouzixuan.s35799064.medtrack.data.repository.PatientRepository
import com.zouzixuan.s35799064.medtrack.session.SessionManager
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val patientId: String = "",
    val password: String = "",
    val patientIdError: String? = null,
    val passwordError: String? = null,
    val generalError: String? = null,
    val isLoading: Boolean = false
)

sealed interface LoginEvent {
    data object LoginSuccess : LoginEvent
}

class LoginViewModel(
    private val patientRepository: PatientRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<LoginEvent>()
    val events: SharedFlow<LoginEvent> = _events.asSharedFlow()

    fun onPatientIdChange(value: String) {
        _uiState.update {
            it.copy(
                patientId = value.trim(),
                patientIdError = null,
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

    fun login() {
        val state = _uiState.value

        val patientIdError =
            if (state.patientId.isBlank()) "Patient ID is required" else null

        val passwordError =
            if (state.password.isBlank()) "Password is required" else null

        if (patientIdError != null || passwordError != null) {
            _uiState.update {
                it.copy(
                    patientIdError = patientIdError,
                    passwordError = passwordError
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, generalError = null) }

            when (val result = patientRepository.login(state.patientId, state.password)) {
                is LoginResult.Success -> {
                    sessionManager.saveLoggedInPatientId(result.patient.patientId)
                    _uiState.update { it.copy(isLoading = false) }
                    _events.emit(LoginEvent.LoginSuccess)
                }

                LoginResult.PatientNotFound -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            generalError = "No patient found with this Patient ID"
                        )
                    }
                }

                LoginResult.AccountNotClaimed -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            generalError = "Account not claimed yet. Please claim your account first."
                        )
                    }
                }

                LoginResult.IncorrectPassword -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            generalError = "Incorrect password"
                        )
                    }
                }
            }
        }
    }
}

class LoginViewModelFactory(
    private val patientRepository: PatientRepository,
    private val sessionManager: SessionManager
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return LoginViewModel(
            patientRepository = patientRepository,
            sessionManager = sessionManager
        ) as T
    }
}