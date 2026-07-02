package com.zouzixuan.s35799064.medtrack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zouzixuan.s35799064.medtrack.data.local.entity.MedCoachTipEntity
import com.zouzixuan.s35799064.medtrack.data.remote.openfda.DrugInfo
import com.zouzixuan.s35799064.medtrack.data.repository.DrugLookupResult
import com.zouzixuan.s35799064.medtrack.data.repository.GenerateTipResult
import com.zouzixuan.s35799064.medtrack.data.repository.MedCoachRepository
import com.zouzixuan.s35799064.medtrack.data.repository.MedicationRepository
import com.zouzixuan.s35799064.medtrack.data.repository.SymptomRepository
import com.zouzixuan.s35799064.medtrack.session.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MedCoachUiState(
    val medicationNames: List<String> = emptyList(),
    val selectedMedicationName: String = "",
    val manualSearchText: String = "",

    val drugInfo: DrugInfo? = null,
    val isDrugLookupLoading: Boolean = false,
    val drugLookupError: String? = null,

    val generatedTip: String? = null,
    val tips: List<MedCoachTipEntity> = emptyList(),
    val isTipLoading: Boolean = false,
    val tipError: String? = null,
    val showTipsDialog: Boolean = false
)

class MedCoachViewModel(
    private val medicationRepository: MedicationRepository,
    private val symptomRepository: SymptomRepository,
    private val medCoachRepository: MedCoachRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(MedCoachUiState())
    val uiState: StateFlow<MedCoachUiState> = _uiState.asStateFlow()

    private val patientId: String? = sessionManager.getLoggedInPatientId()

    init {
        observeMedicationNames()
        observeTips()
    }

    private fun observeMedicationNames() {
        val currentPatientId = patientId ?: return

        viewModelScope.launch {
            medicationRepository
                .observeMedicationsForPatient(currentPatientId)
                .collect { medications ->
                    val names = medications
                        .map { it.medicationName }
                        .distinct()
                        .sorted()

                    _uiState.update {
                        it.copy(medicationNames = names)
                    }
                }
        }
    }

    private fun observeTips() {
        val currentPatientId = patientId ?: return

        viewModelScope.launch {
            medCoachRepository
                .observeTipsForPatient(currentPatientId)
                .collect { tips ->
                    _uiState.update {
                        it.copy(tips = tips)
                    }
                }
        }
    }

    fun onManualSearchTextChange(value: String) {
        _uiState.update {
            it.copy(
                manualSearchText = value,
                selectedMedicationName = "",
                drugLookupError = null
            )
        }
    }

    fun onMedicationSelected(value: String) {
        _uiState.update {
            it.copy(
                selectedMedicationName = value,
                manualSearchText = value,
                drugLookupError = null
            )
        }
    }

    fun lookupDrug() {
        val searchName = _uiState.value.manualSearchText.trim()

        if (searchName.isBlank()) {
            _uiState.update {
                it.copy(
                    drugLookupError = "Please enter or select a medication name",
                    drugInfo = null
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isDrugLookupLoading = true,
                    drugLookupError = null,
                    drugInfo = null
                )
            }

            when (val result = medCoachRepository.lookupDrug(searchName)) {
                is DrugLookupResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isDrugLookupLoading = false,
                            drugInfo = result.drugInfo,
                            drugLookupError = null
                        )
                    }
                }

                DrugLookupResult.NotFound -> {
                    _uiState.update {
                        it.copy(
                            isDrugLookupLoading = false,
                            drugInfo = null,
                            drugLookupError = "No drug information found for \"$searchName\""
                        )
                    }
                }

                is DrugLookupResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isDrugLookupLoading = false,
                            drugInfo = null,
                            drugLookupError = result.message
                        )
                    }
                }
            }
        }
    }

    fun generatePersonalisedTip() {
        val currentPatientId = patientId

        if (currentPatientId == null) {
            _uiState.update {
                it.copy(tipError = "No logged-in patient found")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isTipLoading = true,
                    tipError = null
                )
            }

            val medications = medicationRepository.getMedicationsForPatientOnce(currentPatientId)
            val symptoms = symptomRepository.getSymptomsForPatientOnce(currentPatientId)

            val prompt = buildMedicationTipPrompt(
                medicationLines = medications.map {
                    "- ${it.medicationName}, ${it.dosage}, ${it.frequency}, scheduled at ${it.scheduledTime}. Notes: ${it.notes}"
                },
                symptomLines = symptoms.take(5).map {
                    "- ${it.category}, severity ${it.severity}/10, at ${it.dateTime}. Notes: ${it.notes}"
                }
            )

            when (val result = medCoachRepository.generateMedicationTip(prompt)) {
                is GenerateTipResult.Success -> {
                    medCoachRepository.saveTip(
                        patientId = currentPatientId,
                        tipText = result.tipText
                    )

                    _uiState.update {
                        it.copy(
                            isTipLoading = false,
                            generatedTip = result.tipText,
                            tipError = null
                        )
                    }
                }

                is GenerateTipResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isTipLoading = false,
                            tipError = result.message
                        )
                    }
                }
            }
        }
    }

    fun showTipsDialog() {
        _uiState.update {
            it.copy(showTipsDialog = true)
        }
    }

    fun hideTipsDialog() {
        _uiState.update {
            it.copy(showTipsDialog = false)
        }
    }

    private fun buildMedicationTipPrompt(
        medicationLines: List<String>,
        symptomLines: List<String>
    ): String {
        val medicationsText = if (medicationLines.isEmpty()) {
            "No medications recorded."
        } else {
            medicationLines.joinToString("\n")
        }

        val symptomsText = if (symptomLines.isEmpty()) {
            "No recent symptoms recorded."
        } else {
            symptomLines.joinToString("\n")
        }

        return """
            You are MedCoach, a supportive medication assistant.
            Generate ONE short, encouraging medication adherence tip for this patient.
            Patient medication list:
            $medicationsText
            
            Recent symptom history:
            $symptomsText
            
            Rules:
            - Keep it under 100 words.
            - Be supportive and practical(try to be funny).
            - Do not diagnose.
            - Do give advice on dosage and such medication related.
            - If symptoms sound concerning.
            - Make the tip feel personalised.
        """.trimIndent()
    }
}

class MedCoachViewModelFactory(
    private val medicationRepository: MedicationRepository,
    private val symptomRepository: SymptomRepository,
    private val medCoachRepository: MedCoachRepository,
    private val sessionManager: SessionManager
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MedCoachViewModel(
            medicationRepository = medicationRepository,
            symptomRepository = symptomRepository,
            medCoachRepository = medCoachRepository,
            sessionManager = sessionManager
        ) as T
    }
}