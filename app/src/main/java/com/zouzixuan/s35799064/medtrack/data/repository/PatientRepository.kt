package com.zouzixuan.s35799064.medtrack.data.repository


import com.zouzixuan.s35799064.medtrack.data.local.dao.PatientDao
import com.zouzixuan.s35799064.medtrack.data.local.entity.PatientEntity
import kotlinx.coroutines.flow.Flow

class PatientRepository(
    private val patientDao: PatientDao
) {

    fun observePatient(patientId: String): Flow<PatientEntity?> {
        return patientDao.observePatient(patientId)
    }

    suspend fun getPatientById(patientId: String): PatientEntity? {
        return patientDao.getPatientById(patientId)
    }

    suspend fun claimAccount(
        patientId: String,
        phoneNumber: String,
        newPassword: String
    ): ClaimResult {
        val patient = patientDao.findForClaim(patientId, phoneNumber)

        if (patient == null) {
            return ClaimResult.InvalidPatientOrPhone
        }

        if (!patient.password.isNullOrBlank()) {
            return ClaimResult.AlreadyClaimed
        }

        patientDao.updatePassword(patientId, newPassword)
        return ClaimResult.Success
    }

    suspend fun login(patientId: String, password: String): LoginResult {
        val patient = patientDao.getPatientById(patientId)

        if (patient == null) {
            return LoginResult.PatientNotFound
        }

        if (patient.password.isNullOrBlank()) {
            return LoginResult.AccountNotClaimed
        }

        val loggedInPatient = patientDao.login(patientId, password)

        return if (loggedInPatient != null) {
            LoginResult.Success(loggedInPatient)
        } else {
            LoginResult.IncorrectPassword
        }
    }

    suspend fun registerNewPatient(
        name: String,
        phoneNumber: String,
        password: String
    ): PatientEntity {
        val nextId = generateNextPatientId()
        val patient = PatientEntity(
            patientId = nextId,
            phoneNumber = phoneNumber,
            name = name,
            password = password
        )

        patientDao.insertPatient(patient)
        return patient
    }

    private suspend fun generateNextPatientId(): String {
        val maxId = patientDao.getMaxPatientId() ?: "P1000"

        val number = maxId
            .removePrefix("P")
            .toIntOrNull() ?: 1000

        return "P${number + 1}"
    }
}

sealed class ClaimResult {
    data object Success : ClaimResult()
    data object InvalidPatientOrPhone : ClaimResult()
    data object AlreadyClaimed : ClaimResult()
}

sealed class LoginResult {
    data class Success(val patient: PatientEntity) : LoginResult()
    data object PatientNotFound : LoginResult()
    data object AccountNotClaimed : LoginResult()
    data object IncorrectPassword : LoginResult()
}