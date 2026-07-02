package com.zouzixuan.s35799064.medtrack.data.local.dao

import androidx.room.*
import com.zouzixuan.s35799064.medtrack.data.local.entity.MedicationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedication(medication: MedicationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedications(medications: List<MedicationEntity>)

    @Query("""
        SELECT * FROM medications 
        WHERE patientId = :patientId 
        ORDER BY scheduledTime ASC
    """)
    fun observeMedicationsForPatient(patientId: String): Flow<List<MedicationEntity>>

    @Query("""
        SELECT * FROM medications 
        WHERE patientId = :patientId 
        ORDER BY scheduledTime ASC
    """)
    suspend fun getMedicationsForPatientOnce(patientId: String): List<MedicationEntity>
}