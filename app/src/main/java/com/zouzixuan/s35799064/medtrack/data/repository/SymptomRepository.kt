package com.zouzixuan.s35799064.medtrack.data.repository


import com.zouzixuan.s35799064.medtrack.data.local.dao.SymptomDao
import com.zouzixuan.s35799064.medtrack.data.local.entity.SymptomEntity
import kotlinx.coroutines.flow.Flow

class SymptomRepository(
    private val symptomDao: SymptomDao
) {

    fun observeSymptomsForPatient(patientId: String): Flow<List<SymptomEntity>> {
        return symptomDao.observeSymptomsForPatient(patientId)
    }

    suspend fun getSymptomsForPatientOnce(patientId: String): List<SymptomEntity> {
        return symptomDao.getSymptomsForPatientOnce(patientId)
    }

    suspend fun addSymptom(
        patientId: String,
        category: String,
        severity: Int,
        notes: String,
        dateTime: String
    ) {
        val symptom = SymptomEntity(
            patientId = patientId,
            category = category,
            severity = severity,
            notes = notes,
            dateTime = dateTime
        )

        symptomDao.insertSymptom(symptom)
    }
}