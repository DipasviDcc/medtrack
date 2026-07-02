package com.zouzixuan.s35799064.medtrack.data.local.dao

import androidx.room.Dao
import androidx.room.Query

@Dao
interface ClinicianDao {

    @Query("SELECT COUNT(*) FROM patients")
    suspend fun getTotalPatients(): Int

    @Query("""
        SELECT AVG(medication_count) 
        FROM (
            SELECT p.patientId, COUNT(m.id) AS medication_count
            FROM patients p
            LEFT JOIN medications m ON p.patientId = m.patientId
            GROUP BY p.patientId
        )
    """)
    suspend fun getAverageMedicationsPerPatient(): Double?

    @Query("""
        SELECT category
        FROM symptoms
        GROUP BY category
        ORDER BY COUNT(*) DESC
        LIMIT 1
    """)
    suspend fun getMostCommonSymptomCategory(): String?

    @Query("SELECT AVG(severity) FROM symptoms")
    suspend fun getAverageSymptomSeverity(): Double?
}