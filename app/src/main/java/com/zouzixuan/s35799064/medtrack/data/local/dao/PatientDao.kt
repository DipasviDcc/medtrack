package com.zouzixuan.s35799064.medtrack.data.local.dao

import androidx.room.*
import com.zouzixuan.s35799064.medtrack.data.local.entity.PatientEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PatientDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPatient(patient: PatientEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPatients(patients: List<PatientEntity>)

    @Query("SELECT * FROM patients WHERE patientId = :patientId")
    fun observePatient(patientId: String): Flow<PatientEntity?>

    @Query("SELECT * FROM patients WHERE patientId = :patientId")
    suspend fun getPatientById(patientId: String): PatientEntity?

    @Query("""
        SELECT * FROM patients 
        WHERE patientId = :patientId AND phoneNumber = :phoneNumber
        LIMIT 1
    """)
    suspend fun findForClaim(patientId: String, phoneNumber: String): PatientEntity?

    @Query("""
        SELECT * FROM patients 
        WHERE patientId = :patientId AND password = :password
        LIMIT 1
    """)
    suspend fun login(patientId: String, password: String): PatientEntity?

    @Query("UPDATE patients SET password = :password WHERE patientId = :patientId")
    suspend fun updatePassword(patientId: String, password: String)

    @Query("SELECT COUNT(*) FROM patients")
    suspend fun countPatients(): Int

    @Query("SELECT MAX(patientId) FROM patients")
    suspend fun getMaxPatientId(): String?
}