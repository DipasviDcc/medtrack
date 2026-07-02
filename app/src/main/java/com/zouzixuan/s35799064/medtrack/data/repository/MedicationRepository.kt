package com.zouzixuan.s35799064.medtrack.data.repository

import com.zouzixuan.s35799064.medtrack.data.local.dao.MedicationDao
import com.zouzixuan.s35799064.medtrack.data.local.entity.MedicationEntity
import kotlinx.coroutines.flow.Flow

class MedicationRepository(
    private val medicationDao: MedicationDao
) {

    fun observeMedicationsForPatient(patientId: String): Flow<List<MedicationEntity>> {
        return medicationDao.observeMedicationsForPatient(patientId)
    }

    suspend fun getMedicationsForPatientOnce(patientId: String): List<MedicationEntity> {
        return medicationDao.getMedicationsForPatientOnce(patientId)
    }

    suspend fun addMedication(
        patientId: String,
        medicationName: String,
        dosage: String,
        frequency: String,
        scheduledTime: String,
        medicationType: String,
        notes: String
    ) {
        val medication = MedicationEntity(
            patientId = patientId,
            medicationName = medicationName,
            dosage = dosage,
            frequency = frequency,
            scheduledTime = scheduledTime,
            medicationType = medicationType,
            notes = notes
        )

        medicationDao.insertMedication(medication)
    }
}