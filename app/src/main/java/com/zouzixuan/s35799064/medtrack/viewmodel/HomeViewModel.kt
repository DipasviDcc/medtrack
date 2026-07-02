package com.zouzixuan.s35799064.medtrack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zouzixuan.s35799064.medtrack.data.local.entity.MedicationEntity
import com.zouzixuan.s35799064.medtrack.data.local.entity.PatientEntity
import com.zouzixuan.s35799064.medtrack.data.repository.MedicationRepository
import com.zouzixuan.s35799064.medtrack.data.repository.PatientRepository
import com.zouzixuan.s35799064.medtrack.data.repository.TakenStatusRepository
import com.zouzixuan.s35799064.medtrack.session.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.text.get

data class MedicationUiModel(
    val medication: MedicationEntity,
    val isTaken: Boolean
)

data class HomeUiState(
    val patient: PatientEntity? = null,
    val medications: List<MedicationUiModel> = emptyList(),
    val todayText: String = "",
    val takenCount: Int = 0,
    val totalCount: Int = 0,
    val errorMessage: String? = null
)

class HomeViewModel(
    private val patientRepository: PatientRepository,
    private val medicationRepository: MedicationRepository,
    private val takenStatusRepository: TakenStatusRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        HomeUiState(
            todayText = getTodayText()
        )
    )
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val patientId: String? = sessionManager.getLoggedInPatientId()

    init {
        clearOldTakenStatuses()
        observeHomeData()
    }

    private fun clearOldTakenStatuses() {
        viewModelScope.launch {
            takenStatusRepository.clearOldStatuses()
        }
    }

    private fun observeHomeData() {
        val currentPatientId = patientId

        if (currentPatientId == null) {
            _uiState.update {
                it.copy(errorMessage = "No logged-in patient found")
            }
            return
        }

        viewModelScope.launch {
            combine(
                patientRepository.observePatient(currentPatientId),
                medicationRepository.observeMedicationsForPatient(currentPatientId),
                takenStatusRepository.observeTodayTakenStatuses(currentPatientId)
            ) { patient, medications, takenStatuses ->

                val takenMap = takenStatuses.associateBy { it.medicationId }

                val medicationUiModels = medications.map { medication ->
                    MedicationUiModel(
                        medication = medication,
                        isTaken = takenMap[medication.id]?.isTaken == true
                    )
                }

                HomeUiState(
                    patient = patient,
                    medications = medicationUiModels,
                    todayText = getTodayText(),
                    takenCount = medicationUiModels.count { it.isTaken },
                    totalCount = medicationUiModels.size,
                    errorMessage = null
                )
            }.collect { newState ->
                _uiState.value = newState
            }
        }
    }

    fun toggleMedicationTaken(medicationId: Int, isTaken: Boolean) {
        val currentPatientId = patientId ?: return

        viewModelScope.launch {
            takenStatusRepository.setTakenStatus(
                patientId = currentPatientId,
                medicationId = medicationId,
                isTaken = isTaken
            )
        }
    }

    private fun getTodayText(): String {
        val formatter = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault())
        return formatter.format(Date())
    }
}

class HomeViewModelFactory(
    private val patientRepository: PatientRepository,
    private val medicationRepository: MedicationRepository,
    private val takenStatusRepository: TakenStatusRepository,
    private val sessionManager: SessionManager
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return HomeViewModel(
            patientRepository = patientRepository,
            medicationRepository = medicationRepository,
            takenStatusRepository = takenStatusRepository,
            sessionManager = sessionManager
        ) as T
    }
}