package com.zouzixuan.s35799064.medtrack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zouzixuan.s35799064.medtrack.data.local.entity.SymptomEntity
import com.zouzixuan.s35799064.medtrack.data.repository.SymptomRepository
import com.zouzixuan.s35799064.medtrack.session.SessionManager
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SymptomsUiState(
    val symptoms: List<SymptomEntity> = emptyList(),

    val selectedCategory: String = "",
    val severity: Float = 5f,
    val notes: String = "",
    val dateTime: String = "",

    val categoryError: String? = null,
    val dateTimeError: String? = null,
    val generalError: String? = null,

    val isSaving: Boolean = false
)

sealed interface SymptomsEvent {
    data object SaveSuccess : SymptomsEvent
}

class SymptomsViewModel(
    private val symptomRepository: SymptomRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(SymptomsUiState())
    val uiState: StateFlow<SymptomsUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<SymptomsEvent>()
    val events: SharedFlow<SymptomsEvent> = _events.asSharedFlow()

    val categoryOptions = listOf(
        "Pain",
        "Nausea",
        "Dizziness",
        "Fatigue",
        "Headache",
        "Skin Reaction",
        "Other"
    )

    private val patientId: String? = sessionManager.getLoggedInPatientId()

    init {
        observeSymptoms()
    }

    private fun observeSymptoms() {
        val currentPatientId = patientId

        if (currentPatientId == null) {
            _uiState.update {
                it.copy(generalError = "No logged-in patient found")
            }
            return
        }

        viewModelScope.launch {
            symptomRepository
                .observeSymptomsForPatient(currentPatientId)
                .collect { symptoms ->
                    _uiState.update {
                        it.copy(symptoms = symptoms)
                    }
                }
        }
    }

    fun onCategoryChange(value: String) {
        _uiState.update {
            it.copy(
                selectedCategory = value,
                categoryError = null,
                generalError = null
            )
        }
    }

    fun onSeverityChange(value: Float) {
        _uiState.update {
            it.copy(severity = value)
        }
    }

    fun onNotesChange(value: String) {
        if (value.length <= 200) {
            _uiState.update {
                it.copy(notes = value)
            }
        }
    }

    fun onDateTimeChange(value: String) {
        _uiState.update {
            it.copy(
                dateTime = value,
                dateTimeError = null,
                generalError = null
            )
        }
    }

    fun useCurrentDateTime() {
        _uiState.update {
            it.copy(
                dateTime = getCurrentDateTime(),
                dateTimeError = null
            )
        }
    }

    fun clearForm() {
        _uiState.update {
            it.copy(
                selectedCategory = "",
                severity = 5f,
                notes = "",
                dateTime = "",
                categoryError = null,
                dateTimeError = null,
                generalError = null
            )
        }
    }

    fun saveSymptom() {
        val state = _uiState.value

        val categoryError =
            if (state.selectedCategory.isBlank()) "Please select a symptom category" else null

        val dateTimeError = when {
            state.dateTime.isBlank() -> "Date and time is required"
            !state.dateTime.matches(Regex("^\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}$")) ->
                "Use format yyyy-MM-dd HH:mm, e.g. 2026-03-20 14:30"
            else -> null
        }

        if (categoryError != null || dateTimeError != null) {
            _uiState.update {
                it.copy(
                    categoryError = categoryError,
                    dateTimeError = dateTimeError
                )
            }
            return
        }

        val currentPatientId = patientId

        if (currentPatientId == null) {
            _uiState.update {
                it.copy(generalError = "No logged-in patient found")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, generalError = null) }

            symptomRepository.addSymptom(
                patientId = currentPatientId,
                category = state.selectedCategory,
                severity = state.severity.toInt(),
                notes = state.notes.trim(),
                dateTime = state.dateTime.trim()
            )

            _uiState.update {
                it.copy(
                    isSaving = false,
                    selectedCategory = "",
                    severity = 5f,
                    notes = "",
                    dateTime = "",
                    categoryError = null,
                    dateTimeError = null
                )
            }

            _events.emit(SymptomsEvent.SaveSuccess)
        }
    }

    private fun getCurrentDateTime(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        return formatter.format(Date())
    }
}

class SymptomsViewModelFactory(
    private val symptomRepository: SymptomRepository,
    private val sessionManager: SessionManager
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return SymptomsViewModel(
            symptomRepository = symptomRepository,
            sessionManager = sessionManager
        ) as T
    }
}