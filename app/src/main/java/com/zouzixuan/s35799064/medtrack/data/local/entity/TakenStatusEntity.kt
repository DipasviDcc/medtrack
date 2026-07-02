package com.zouzixuan.s35799064.medtrack.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "taken_status",
    primaryKeys = ["medicationId", "patientId", "date"],
    foreignKeys = [
        ForeignKey(
            entity = MedicationEntity::class,
            parentColumns = ["id"],
            childColumns = ["medicationId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = PatientEntity::class,
            parentColumns = ["patientId"],
            childColumns = ["patientId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("medicationId"),
        Index("patientId")
    ]
)
data class TakenStatusEntity(
    val medicationId: Int,
    val patientId: String,
    val date: String, // yyyy-MM-dd
    val isTaken: Boolean
)