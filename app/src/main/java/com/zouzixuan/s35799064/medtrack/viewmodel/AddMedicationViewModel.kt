package com.zouzixuan.s35799064.medtrack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zouzixuan.s35799064.medtrack.data.repository.MedicationRepository
import com.zouzixuan.s35799064.medtrack.session.SessionManager

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddMedicationUiState(
    val medicationName: String = "",
    val dosage: String = "",
    val frequency: String = "Once daily",
    val scheduledTime: String = "",
    val medicationType: String = "Tablet",
    val notes: String = "",

    val medicationNameError: String? = null,
    val dosageError: String? = null,
    val scheduledTimeError: String? = null,
    val generalError: String? = null,

    val isSaving: Boolean = false
)

sealed interface AddMedicationEvent {
    data object SaveSuccess : AddMedicationEvent
}

class AddMedicationViewModel(
    private val medicationRepository: MedicationRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddMedicationUiState())
    val uiState: StateFlow<AddMedicationUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<AddMedicationEvent>()
    val events: SharedFlow<AddMedicationEvent> = _events.asSharedFlow()

    val frequencyOptions = listOf(
        "Once daily",
        "Twice daily",
        "Three times daily",
        "As needed"
    )

    val medicationTypeOptions = listOf(
        "Tablet",
        "Capsule",
        "Liquid",
        "Injection",
        "Topical",
        "Other"
    )

    fun onMedicationNameChange(value: String) {
        _uiState.update {
            it.copy(
                medicationName = value,
                medicationNameError = null,
                generalError = null
            )
        }
    }

    fun onDosageChange(value: String) {
        _uiState.update {
            it.copy(
                dosage = value,
                dosageError = null,
                generalError = null
            )
        }
    }

    fun onFrequencyChange(value: String) {
        _uiState.update {
            it.copy(
                frequency = value,
                generalError = null
            )
        }
    }

    fun onScheduledTimeChange(value: String) {
        _uiState.update {
            it.copy(
                scheduledTime = value,
                scheduledTimeError = null,
                generalError = null
            )
        }
    }

    fun onMedicationTypeChange(value: String) {
        _uiState.update {
            it.copy(
                medicationType = value,
                generalError = null
            )
        }
    }

    fun onNotesChange(value: String) {
        _uiState.update {
            it.copy(
                notes = value,
                generalError = null
            )
        }
    }

    fun clearForm() {
        _uiState.value = AddMedicationUiState()
    }

    fun saveMedication() {
        val state = _uiState.value

        val nameError =
            if (state.medicationName.isBlank()) "Medication name is required" else null

        val dosageError = when {
            state.dosage.isBlank() -> "Dosage is required"
            !state.dosage.matches(Regex("^\\d+(\\.\\d+)?(mg|ml|g)$", RegexOption.IGNORE_CASE)) ->
                "Use a dosage like 500mg, 10ml, or 1.5g"
            else -> null
        }

        val timeError = when {
            state.scheduledTime.isBlank() -> "Scheduled time is required"
            !state.scheduledTime.matches(Regex("^([01]\\d|2[0-3]):[0-5]\\d$")) ->
                "Use 24-hour time format, e.g. 08:00 or 21:30"
            else -> null
        }

        if (nameError != null || dosageError != null || timeError != null) {
            _uiState.update {
                it.copy(
                    medicationNameError = nameError,
                    dosageError = dosageError,
                    scheduledTimeError = timeError
                )
            }
            return
        }

        val patientId = sessionManager.getLoggedInPatientId()

        if (patientId == null) {
            _uiState.update {
                it.copy(generalError = "No logged-in patient found")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, generalError = null) }

            medicationRepository.addMedication(
                patientId = patientId,
                medicationName = state.medicationName.trim(),
                dosage = state.dosage.trim(),
                frequency = state.frequency,
                scheduledTime = state.scheduledTime.trim(),
                medicationType = state.medicationType,
                notes = state.notes.trim()
            )

            _uiState.update { it.copy(isSaving = false) }
            _events.emit(AddMedicationEvent.SaveSuccess)
        }
    }
}

class AddMedicationViewModelFactory(
    private val medicationRepository: MedicationRepository,
    private val sessionManager: SessionManager
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AddMedicationViewModel(
            medicationRepository = medicationRepository,
            sessionManager = sessionManager
        ) as T
    }
}