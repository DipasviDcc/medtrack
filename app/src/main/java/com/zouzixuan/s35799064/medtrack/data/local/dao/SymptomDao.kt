package com.zouzixuan.s35799064.medtrack.data.local.dao

import androidx.room.*
import com.zouzixuan.s35799064.medtrack.data.local.entity.SymptomEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SymptomDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSymptom(symptom: SymptomEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSymptoms(symptoms: List<SymptomEntity>)

    @Query("""
        SELECT * FROM symptoms 
        WHERE patientId = :patientId 
        ORDER BY dateTime DESC
    """)
    fun observeSymptomsForPatient(patientId: String): Flow<List<SymptomEntity>>

    @Query("""
        SELECT * FROM symptoms 
        WHERE patientId = :patientId 
        ORDER BY dateTime DESC
    """)
    suspend fun getSymptomsForPatientOnce(patientId: String): List<SymptomEntity>
}