package com.zouzixuan.s35799064.medtrack.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.zouzixuan.s35799064.medtrack.data.local.entity.MedCoachTipEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MedCoachTipDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTip(tip: MedCoachTipEntity)

    @Query("""
        SELECT * FROM medcoach_tips
        WHERE patientId = :patientId
        ORDER BY timestamp DESC
    """)
    fun observeTipsForPatient(patientId: String): Flow<List<MedCoachTipEntity>>

    @Query("""
        SELECT * FROM medcoach_tips
        WHERE patientId = :patientId
        ORDER BY timestamp DESC
    """)
    suspend fun getTipsForPatientOnce(patientId: String): List<MedCoachTipEntity>
}