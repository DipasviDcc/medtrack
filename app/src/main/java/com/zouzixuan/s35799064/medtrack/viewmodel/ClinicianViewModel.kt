package com.zouzixuan.s35799064.medtrack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zouzixuan.s35799064.medtrack.data.repository.ClinicianInsightsResult
import com.zouzixuan.s35799064.medtrack.data.repository.ClinicianRepository
import com.zouzixuan.s35799064.medtrack.data.repository.ClinicianStats
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ClinicianUiState(
    val accessKey: String = "",
    val accessKeyError: String? = null,

    val stats: ClinicianStats? = null,
    val isLoadingStats: Boolean = false,
    val statsError: String? = null,

    val insights: List<String> = emptyList(),
    val isGeneratingInsights: Boolean = false,
    val insightsError: String? = null
)

sealed interface ClinicianEvent {
    data object LoginSuccess : ClinicianEvent
}

class ClinicianViewModel(
    private val clinicianRepository: ClinicianRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ClinicianUiState())
    val uiState: StateFlow<ClinicianUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<ClinicianEvent>()
    val events: SharedFlow<ClinicianEvent> = _events.asSharedFlow()

    private val correctAccessKey = "dollar-entry-apples"

    fun onAccessKeyChange(value: String) {
        _uiState.update {
            it.copy(
                accessKey = value,
                accessKeyError = null
            )
        }
    }

    fun validateAccessKey() {
        val key = _uiState.value.accessKey.trim()

        if (key.isBlank()) {
            _uiState.update {
                it.copy(accessKeyError = "Access key is required")
            }
            return
        }

        if (key != correctAccessKey) {
            _uiState.update {
                it.copy(accessKeyError = "Incorrect clinician access key")
            }
            return
        }

        viewModelScope.launch {
            _events.emit(ClinicianEvent.LoginSuccess)
        }
    }

    fun loadDashboardStats() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoadingStats = true,
                    statsError = null
                )
            }

            try {
                val stats = clinicianRepository.getDashboardStats()

                _uiState.update {
                    it.copy(
                        isLoadingStats = false,
                        stats = stats
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingStats = false,
                        statsError = "Unable to load clinician statistics"
                    )
                }
            }
        }
    }

    fun generateInsights() {
        val currentStats = _uiState.value.stats

        if (currentStats == null) {
            _uiState.update {
                it.copy(insightsError = "Dashboard statistics must load before generating insights.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isGeneratingInsights = true,
                    insightsError = null,
                    insights = emptyList()
                )
            }

            when (val result = clinicianRepository.generateInsights(currentStats)) {
                is ClinicianInsightsResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isGeneratingInsights = false,
                            insights = result.insights,
                            insightsError = null
                        )
                    }
                }

                is ClinicianInsightsResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isGeneratingInsights = false,
                            insightsError = result.message
                        )
                    }
                }
            }
        }
    }
}

class ClinicianViewModelFactory(
    private val clinicianRepository: ClinicianRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ClinicianViewModel(
            clinicianRepository = clinicianRepository
        ) as T
    }
}