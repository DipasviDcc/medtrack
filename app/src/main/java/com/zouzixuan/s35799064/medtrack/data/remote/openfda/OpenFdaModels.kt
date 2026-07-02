package com.zouzixuan.s35799064.medtrack.data.remote.openfda

import com.google.gson.annotations.SerializedName

data class OpenFdaDrugLabelResponse(
    val results: List<OpenFdaDrugLabelResult>?
)

data class OpenFdaDrugLabelResult(
    val purpose: List<String>?,

    val warnings: List<String>?,

    @SerializedName("dosage_and_administration")
    val dosageAndAdministration: List<String>?,

    @SerializedName("active_ingredient")
    val activeIngredient: List<String>?,

    @SerializedName("indications_and_usage")
    val indicationsAndUsage: List<String>?,

    val openfda: OpenFdaInfo?
)


data class OpenFdaInfo(
@SerializedName("brand_name")
val brandName: List<String>?,

@SerializedName("generic_name")
val genericName: List<String>?,

@SerializedName("manufacturer_name")
val manufacturerName: List<String>?
)
