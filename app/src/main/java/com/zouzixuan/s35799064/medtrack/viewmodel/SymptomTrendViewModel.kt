package com.zouzixuan.s35799064.medtrack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zouzixuan.s35799064.medtrack.data.local.entity.SymptomEntity
import com.zouzixuan.s35799064.medtrack.data.repository.SymptomRepository
import com.zouzixuan.s35799064.medtrack.session.SessionManager

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SymptomTrendPoint(
    val date: String,
    val averageSeverity: Float
)

data class SymptomTrendUiState(
    val allSymptoms: List<SymptomEntity> = emptyList(),
    val categories: List<String> = emptyList(),
    val selectedCategory: String = "All",
    val trendPoints: List<SymptomTrendPoint> = emptyList(),
    val highestSeveritySymptom: SymptomEntity? = null,
    val averageSeverity: Float = 0f,
    val errorMessage: String? = null
)

class SymptomTrendViewModel(
    private val symptomRepository: SymptomRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(SymptomTrendUiState())
    val uiState: StateFlow<SymptomTrendUiState> = _uiState.asStateFlow()

    private val patientId: String? = sessionManager.getLoggedInPatientId()

    init {
        observeSymptoms()
    }

    private fun observeSymptoms() {
        val currentPatientId = patientId

        if (currentPatientId == null) {
            _uiState.update {
                it.copy(errorMessage = "No logged-in patient found")
            }
            return
        }

        viewModelScope.launch {
            symptomRepository
                .observeSymptomsForPatient(currentPatientId)
                .collect { symptoms ->
                    val categories = listOf("All") + symptoms
                        .map { it.category }
                        .distinct()
                        .sorted()

                    val currentCategory = _uiState.value.selectedCategory
                    val validCategory = if (currentCategory in categories) {
                        currentCategory
                    } else {
                        "All"
                    }

                    val filteredSymptoms = filterSymptoms(
                        symptoms = symptoms,
                        category = validCategory
                    )

                    _uiState.update {
                        it.copy(
                            allSymptoms = symptoms,
                            categories = categories,
                            selectedCategory = validCategory,
                            trendPoints = buildTrendPoints(filteredSymptoms),
                            highestSeveritySymptom = filteredSymptoms.maxByOrNull { symptom -> symptom.severity },
                            averageSeverity = filteredSymptoms
                                .map { symptom -> symptom.severity }
                                .average()
                                .takeIf { average -> !average.isNaN() }
                                ?.toFloat() ?: 0f,
                            errorMessage = null
                        )
                    }
                }
        }
    }

    fun onCategorySelected(category: String) {
        val symptoms = _uiState.value.allSymptoms
        val filteredSymptoms = filterSymptoms(
            symptoms = symptoms,
            category = category
        )

        _uiState.update {
            it.copy(
                selectedCategory = category,
                trendPoints = buildTrendPoints(filteredSymptoms),
                highestSeveritySymptom = filteredSymptoms.maxByOrNull { symptom -> symptom.severity },
                averageSeverity = filteredSymptoms
                    .map { symptom -> symptom.severity }
                    .average()
                    .takeIf { average -> !average.isNaN() }
                    ?.toFloat() ?: 0f
            )
        }
    }

    private fun filterSymptoms(
        symptoms: List<SymptomEntity>,
        category: String
    ): List<SymptomEntity> {
        return if (category == "All") {
            symptoms
        } else {
            symptoms.filter { it.category == category }
        }
    }

    private fun buildTrendPoints(
        symptoms: List<SymptomEntity>
    ): List<SymptomTrendPoint> {
        return symptoms
            .groupBy { symptom ->
                // Expected format: yyyy-MM-dd HH:mm
                symptom.dateTime.take(10)
            }
            .map { (date, symptomsOnDate) ->
                SymptomTrendPoint(
                    date = date,
                    averageSeverity = symptomsOnDate
                        .map { it.severity }
                        .average()
                        .toFloat()
                )
            }
            .sortedBy { it.date }
    }
}

class SymptomTrendViewModelFactory(
    private val symptomRepository: SymptomRepository,
    private val sessionManager: SessionManager
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return SymptomTrendViewModel(
            symptomRepository = symptomRepository,
            sessionManager = sessionManager
        ) as T
    }
}