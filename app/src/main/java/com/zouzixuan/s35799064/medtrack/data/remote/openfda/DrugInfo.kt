package com.zouzixuan.s35799064.medtrack.data.remote.openfda

data class DrugInfo(
    val displayName: String,
    val genericName: String,
    val activeIngredient: String,
    val purpose: String,
    val warnings: String,
    val dosageAndAdministration: String
)