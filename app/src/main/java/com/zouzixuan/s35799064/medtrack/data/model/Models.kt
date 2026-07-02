package com.zouzixuan.s35799064.medtrack.data.model

data class Patient(
    val patientId: String,
    val phoneNumber: String,
    val name: String,
    val password: String
)

data class Medication(
    val patientId: String,
    val medicationName: String,
    val dosage: String,
    val frequency: String,
    val scheduledTime: String,
    val medicationType: String,
    val notes: String
)

data class Symptom(
    val patientId: String,
    val category: String,
    val severity: Int,
    val notes: String,
    val dateTime: String
)