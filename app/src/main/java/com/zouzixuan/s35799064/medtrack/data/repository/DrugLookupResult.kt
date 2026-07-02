package com.zouzixuan.s35799064.medtrack.data.repository

import com.zouzixuan.s35799064.medtrack.data.remote.openfda.DrugInfo

sealed interface DrugLookupResult {
    data class Success(val drugInfo: DrugInfo) : DrugLookupResult
    data object NotFound : DrugLookupResult
    data class Error(val message: String) : DrugLookupResult
}