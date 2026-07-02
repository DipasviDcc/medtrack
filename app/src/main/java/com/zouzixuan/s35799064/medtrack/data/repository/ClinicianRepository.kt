package com.zouzixuan.s35799064.medtrack.data.repository


import com.zouzixuan.s35799064.medtrack.BuildConfig
import com.zouzixuan.s35799064.medtrack.data.local.dao.ClinicianDao
import com.zouzixuan.s35799064.medtrack.data.remote.gemini.GeminiApiService
import com.zouzixuan.s35799064.medtrack.data.remote.gemini.GeminiContent
import com.zouzixuan.s35799064.medtrack.data.remote.gemini.GeminiGenerateRequest
import com.zouzixuan.s35799064.medtrack.data.remote.gemini.GeminiPart
import retrofit2.HttpException
import java.io.IOException

class ClinicianRepository(
    private val clinicianDao: ClinicianDao,
    private val geminiApiService: GeminiApiService
) {

    suspend fun getDashboardStats(): ClinicianStats {
        return ClinicianStats(
            totalPatients = clinicianDao.getTotalPatients(),
            averageMedicationsPerPatient =
                clinicianDao.getAverageMedicationsPerPatient() ?: 0.0,
            mostCommonSymptomCategory =
                clinicianDao.getMostCommonSymptomCategory() ?: "No symptoms logged",
            averageSymptomSeverity =
                clinicianDao.getAverageSymptomSeverity() ?: 0.0
        )
    }

    suspend fun generateInsights(stats: ClinicianStats): ClinicianInsightsResult {
        val apiKey = BuildConfig.GEMINI_API_KEY

        if (apiKey.isBlank()) {
            return ClinicianInsightsResult.Error("Gemini API key is missing.")
        }

        val prompt = buildInsightsPrompt(stats)

        return try {
            val request = GeminiGenerateRequest(
                contents = listOf(
                    GeminiContent(
                        parts = listOf(
                            GeminiPart(text = prompt)
                        )
                    )
                )
            )

            val response = geminiApiService.generateContent(
                model = "gemini-3.5-flash",
                apiKey = apiKey,
                request = request
            )

            val rawText = response.candidates
                ?.firstOrNull()
                ?.content
                ?.parts
                ?.firstOrNull()
                ?.text
                ?.trim()

            if (rawText.isNullOrBlank()) {
                ClinicianInsightsResult.Error("Gemini returned an empty response.")
            } else {
                ClinicianInsightsResult.Success(
                    insights = parseInsights(rawText)
                )
            }
        } catch (e: HttpException) {
            ClinicianInsightsResult.Error("Gemini request failed. Check API key or model access.")
        } catch (e: IOException) {
            ClinicianInsightsResult.Error("Network unavailable. Please check your internet connection.")
        } catch (e: Exception) {
            ClinicianInsightsResult.Error("Unexpected error while generating insights.")
        }
    }

    private fun buildInsightsPrompt(stats: ClinicianStats): String {
        return """
            You are analysing an anonymised medication and symptom dataset for a clinician dashboard.

            Aggregate data:
            - Total patients: ${stats.totalPatients}
            - Average medications per patient: ${String.format("%.2f", stats.averageMedicationsPerPatient)}
            - Most common symptom category: ${stats.mostCommonSymptomCategory}
            - Average symptom severity: ${String.format("%.2f", stats.averageSymptomSeverity)} out of 10

            Task:
            Generate exactly 3 short, data-driven observations.
            
            Rules:
            - Return only the 3 observations.
            - Number them 1, 2, and 3.
            - Do not diagnose patients.
            - Do not invent individual patient details.
            - Keep each observation one sentence.
            - Base the observations only on the aggregate data above.
        """.trimIndent()
    }

    private fun parseInsights(rawText: String): List<String> {
        val lines = rawText
            .lines()
            .map { it.trim() }
            .filter { it.isNotBlank() }

        val cleaned = lines.map { line ->
            line
                .removePrefix("1.")
                .removePrefix("2.")
                .removePrefix("3.")
                .removePrefix("-")
                .trim()
        }.filter { it.isNotBlank() }

        return cleaned.take(3).ifEmpty {
            listOf(rawText)
        }
    }
}

data class ClinicianStats(
    val totalPatients: Int,
    val averageMedicationsPerPatient: Double,
    val mostCommonSymptomCategory: String,
    val averageSymptomSeverity: Double
)