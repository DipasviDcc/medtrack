package com.zouzixuan.s35799064.medtrack.data.local

import android.content.Context
import com.zouzixuan.s35799064.medtrack.data.local.entity.MedicationEntity
import com.zouzixuan.s35799064.medtrack.data.local.entity.PatientEntity
import com.zouzixuan.s35799064.medtrack.data.local.entity.SymptomEntity
import kotlin.text.iterator

class CsvSeeder(
    private val context: Context,
    private val database: AppDatabase
) {

    suspend fun seedDatabase() {
        val patients = readPatientsCsv()
        val medications = readMedicationsCsv()
        val symptoms = readSymptomsCsv()

        // Insert patients first because medications and symptoms depend on PatientID.
        database.patientDao().insertPatients(patients)
        database.medicationDao().insertMedications(medications)
        database.symptomDao().insertSymptoms(symptoms)
    }

    private fun readPatientsCsv(): List<PatientEntity> {
        return readCsvFile("patients.csv")
            .drop(1) // remove header
            .mapNotNull { row ->
                if (row.size < 4) return@mapNotNull null

                PatientEntity(
                    patientId = row[0].trim(),
                    phoneNumber = row[1].trim(),
                    name = row[2].trim(),

                    // A3 account claiming: CSV passwords are not used for login.
                    // Patient sets a new password after claiming account.
                    password = null
                )
            }
    }

    private fun readMedicationsCsv(): List<MedicationEntity> {
        return readCsvFile("medications.csv")
            .drop(1)
            .mapNotNull { row ->
                if (row.size < 7) return@mapNotNull null

                MedicationEntity(
                    patientId = row[0].trim(),
                    medicationName = row[1].trim(),
                    dosage = row[2].trim(),
                    frequency = row[3].trim(),
                    scheduledTime = row[4].trim(),
                    medicationType = row[5].trim(),
                    notes = row[6].trim()
                )
            }
    }

    private fun readSymptomsCsv(): List<SymptomEntity> {
        return readCsvFile("symptoms.csv")
            .drop(1)
            .mapNotNull { row ->
                if (row.size < 5) return@mapNotNull null

                SymptomEntity(
                    patientId = row[0].trim(),
                    category = row[1].trim(),
                    severity = row[2].trim().toIntOrNull() ?: 1,
                    notes = row[3].trim(),
                    dateTime = row[4].trim()
                )
            }
    }

    private fun readCsvFile(fileName: String): List<List<String>> {
        return context.assets.open(fileName)
            .bufferedReader()
            .useLines { lines ->
                lines
                    .filter { it.isNotBlank() }
                    .map { parseCsvLine(it) }
                    .toList()
            }
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var insideQuotes = false

        for (char in line) {
            when {
                char == '"' -> {
                    insideQuotes = !insideQuotes
                }

                char == ',' && !insideQuotes -> {
                    result.add(current.toString())
                    current.clear()
                }

                else -> {
                    current.append(char)
                }
            }
        }

        result.add(current.toString())
        return result
    }
}