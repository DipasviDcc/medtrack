package com.zouzixuan.s35799064.medtrack.session

import android.content.Context

class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences(
        "medtrack_prefs",
        Context.MODE_PRIVATE
    )

    fun saveLoggedInPatientId(patientId: String) {
        prefs.edit()
            .putString("logged_in_patient_id", patientId)
            .apply()
    }

    fun getLoggedInPatientId(): String? {
        return prefs.getString("logged_in_patient_id", null)
    }

    fun isLoggedIn(): Boolean {
        return getLoggedInPatientId() != null
    }

    fun logout() {
        prefs.edit()
            .remove("logged_in_patient_id")
            .apply()
    }
}