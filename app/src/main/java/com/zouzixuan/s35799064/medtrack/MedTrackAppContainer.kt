package com.zouzixuan.s35799064.medtrack

import android.content.Context
import com.zouzixuan.s35799064.medtrack.data.local.AppDatabase
import com.zouzixuan.s35799064.medtrack.data.remote.gemini.GeminiRetrofitClient
import com.zouzixuan.s35799064.medtrack.data.remote.openfda.OpenFdaRetrofitClient
import com.zouzixuan.s35799064.medtrack.data.repository.ClinicianRepository
import com.zouzixuan.s35799064.medtrack.data.repository.MedCoachRepository
import com.zouzixuan.s35799064.medtrack.data.repository.MedicationRepository
import com.zouzixuan.s35799064.medtrack.data.repository.PatientRepository
import com.zouzixuan.s35799064.medtrack.data.repository.SymptomRepository
import com.zouzixuan.s35799064.medtrack.data.repository.TakenStatusRepository
import com.zouzixuan.s35799064.medtrack.session.SessionManager


class MedTrackAppContainer(context: Context) {

    private val appContext = context.applicationContext

    val database: AppDatabase = AppDatabase.getDatabase(appContext)

    val sessionManager: SessionManager = SessionManager(appContext)

    val patientRepository: PatientRepository =
        PatientRepository(database.patientDao())

    val medicationRepository: MedicationRepository =
        MedicationRepository(database.medicationDao())

    val symptomRepository: SymptomRepository =
        SymptomRepository(database.symptomDao())

    val openFdaApiService =
        OpenFdaRetrofitClient.create()

    val geminiApiService =
        GeminiRetrofitClient.create()

    val medCoachRepository: MedCoachRepository =
        MedCoachRepository(
            medCoachTipDao = database.medCoachTipDao(),
            openFdaApiService = openFdaApiService,
            geminiApiService = geminiApiService
        )

    val takenStatusRepository: TakenStatusRepository =
        TakenStatusRepository(database.takenStatusDao())

    val clinicianRepository: ClinicianRepository =
        ClinicianRepository(
            clinicianDao = database.clinicianDao(),
            geminiApiService = geminiApiService
        )
}