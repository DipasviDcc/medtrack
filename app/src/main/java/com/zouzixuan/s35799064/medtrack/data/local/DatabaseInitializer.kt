package com.zouzixuan.s35799064.medtrack.data.local

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DatabaseInitializer(
    private val context: Context,
    private val database: AppDatabase
) {
    private val prefs = context.getSharedPreferences(
        "medtrack_prefs",
        Context.MODE_PRIVATE
    )

    suspend fun seedIfNeeded() {
        val alreadySeeded = prefs.getBoolean("db_seeded", false)

        if (!alreadySeeded) {
            withContext(Dispatchers.IO) {
                CsvSeeder(context, database).seedDatabase()

                prefs.edit()
                    .putBoolean("db_seeded", true)
                    .apply()
            }
        }
    }
}