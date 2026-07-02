package com.zouzixuan.s35799064.medtrack.data.repository

sealed interface ClinicianInsightsResult {
    data class Success(val insights: List<String>) : ClinicianInsightsResult
    data class Error(val message: String) : ClinicianInsightsResult
}