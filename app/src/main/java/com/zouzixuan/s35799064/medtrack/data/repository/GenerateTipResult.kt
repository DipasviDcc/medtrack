package com.zouzixuan.s35799064.medtrack.data.repository

sealed interface GenerateTipResult {
    data class Success(val tipText: String) : GenerateTipResult
    data class Error(val message: String) : GenerateTipResult
}