package com.zouzixuan.s35799064.medtrack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zouzixuan.s35799064.medtrack.data.local.entity.PatientEntity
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

data class SettingsUiState(
    val patient: PatientEntity? = null,
    val errorMessage: String? = null
)

sealed interface SettingsEvent {
    data object LogoutSuccess : SettingsEvent
}

class SettingsViewModel(
    private val patientRepository: PatientRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<SettingsEvent>()
    val events: SharedFlow<SettingsEvent> = _events.asSharedFlow()

    private val patientId: String? = sessionManager.getLoggedInPatientId()

    init {
        observeCurrentPatient()
    }

    private fun observeCurrentPatient() {
        val currentPatientId = patientId

        if (currentPatientId == null) {
            _uiState.update {
                it.copy(errorMessage = "No logged-in patient found")
            }
            return
        }

        viewModelScope.launch {
            patientRepository.observePatient(currentPatientId)
                .collect { patient ->
                    _uiState.update {
                        it.copy(
                            patient = patient,
                            errorMessage = if (patient == null) {
                                "Patient record not found"
                            } else {
                                null
                            }
                        )
                    }
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            sessionManager.logout()
            _events.emit(SettingsEvent.LogoutSuccess)
        }
    }
}

class SettingsViewModelFactory(
    private val patientRepository: PatientRepository,
    private val sessionManager: SessionManager
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return SettingsViewModel(
            patientRepository = patientRepository,
            sessionManager = sessionManager
        ) as T
    }
}