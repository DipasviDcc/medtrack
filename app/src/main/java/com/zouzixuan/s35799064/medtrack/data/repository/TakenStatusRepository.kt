package com.zouzixuan.s35799064.medtrack.data.repository

import com.zouzixuan.s35799064.medtrack.data.local.dao.TakenStatusDao
import com.zouzixuan.s35799064.medtrack.data.local.entity.TakenStatusEntity
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TakenStatusRepository(
    private val takenStatusDao: TakenStatusDao
) {

    fun observeTodayTakenStatuses(patientId: String): Flow<List<TakenStatusEntity>> {
        return takenStatusDao.observeTakenStatusForDate(
            patientId = patientId,
            date = today()
        )
    }

    suspend fun setTakenStatus(
        patientId: String,
        medicationId: Int,
        isTaken: Boolean
    ) {
        takenStatusDao.upsertTakenStatus(
            TakenStatusEntity(
                medicationId = medicationId,
                patientId = patientId,
                date = today(),
                isTaken = isTaken
            )
        )
    }

    suspend fun clearOldStatuses() {
        takenStatusDao.deleteOldTakenStatuses(today())
    }

    private fun today(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return formatter.format(Date())
    }
}