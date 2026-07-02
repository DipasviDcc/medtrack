package com.zouzixuan.s35799064.medtrack.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.zouzixuan.s35799064.medtrack.data.local.entity.TakenStatusEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TakenStatusDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTakenStatus(status: TakenStatusEntity)

    @Query("""
        SELECT * FROM taken_status
        WHERE patientId = :patientId AND date = :date
    """)
    fun observeTakenStatusForDate(
        patientId: String,
        date: String
    ): Flow<List<TakenStatusEntity>>

    @Query("""
        SELECT * FROM taken_status
        WHERE patientId = :patientId 
        AND medicationId = :medicationId
        AND date = :date
        LIMIT 1
    """)
    suspend fun getTakenStatus(
        patientId: String,
        medicationId: Int,
        date: String
    ): TakenStatusEntity?

    @Query("""
        DELETE FROM taken_status
        WHERE date != :today
    """)
    suspend fun deleteOldTakenStatuses(today: String)
}