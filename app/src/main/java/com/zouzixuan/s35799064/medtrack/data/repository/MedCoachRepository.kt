package com.zouzixuan.s35799064.medtrack.data.repository
import com.zouzixuan.s35799064.medtrack.BuildConfig
import com.zouzixuan.s35799064.medtrack.data.local.dao.MedCoachTipDao
import com.zouzixuan.s35799064.medtrack.data.local.entity.MedCoachTipEntity
import com.zouzixuan.s35799064.medtrack.data.remote.gemini.GeminiApiService
import com.zouzixuan.s35799064.medtrack.data.remote.gemini.GeminiContent
import com.zouzixuan.s35799064.medtrack.data.remote.gemini.GeminiGenerateRequest
import com.zouzixuan.s35799064.medtrack.data.remote.gemini.GeminiPart
import com.zouzixuan.s35799064.medtrack.data.remote.openfda.DrugInfo
import com.zouzixuan.s35799064.medtrack.data.remote.openfda.OpenFdaApiService
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException
import java.io.IOException

class MedCoachRepository(
    private val medCoachTipDao: MedCoachTipDao,
    private val openFdaApiService: OpenFdaApiService,
    private val geminiApiService: GeminiApiService
) {

    fun observeTipsForPatient(patientId: String): Flow<List<MedCoachTipEntity>> {
        return medCoachTipDao.observeTipsForPatient(patientId)
    }

    suspend fun getTipsForPatientOnce(patientId: String): List<MedCoachTipEntity> {
        return medCoachTipDao.getTipsForPatientOnce(patientId)
    }

    suspend fun saveTip(patientId: String, tipText: String) {
        val tip = MedCoachTipEntity(
            patientId = patientId,
            tipText = tipText,
            timestamp = System.currentTimeMillis()
        )

        medCoachTipDao.insertTip(tip)
    }

    suspend fun generateMedicationTip(prompt: String): GenerateTipResult {
        val apiKey = BuildConfig.GEMINI_API_KEY

        if (apiKey.isBlank()) {
            return GenerateTipResult.Error("Gemini API key is missing.")
        }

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

            val tipText = response.candidates
                ?.firstOrNull()
                ?.content
                ?.parts
                ?.firstOrNull()
                ?.text
                ?.trim()

            if (tipText.isNullOrBlank()) {
                GenerateTipResult.Error("Gemini returned an empty response.")
            } else {
                GenerateTipResult.Success(tipText)
            }
        } catch (e: HttpException) {
            GenerateTipResult.Error("Gemini request failed. Check your API key or model access.")
        } catch (e: IOException) {
            GenerateTipResult.Error("Network unavailable. Please check your internet connection.")
        } catch (e: Exception) {
            GenerateTipResult.Error("Unexpected error while generating tip.")
        }
    }

    suspend fun lookupDrug(drugName: String): DrugLookupResult {
        val cleanedDrugName = drugName.trim()

        if (cleanedDrugName.isBlank()) {
            return DrugLookupResult.Error("Please enter a medication name")
        }

        return try {
            val brandSearch = "openfda.brand_name:\"$cleanedDrugName\""
            val brandResponse = openFdaApiService.searchDrugLabel(
                search = brandSearch,
                limit = 1
            )

            val brandResult = brandResponse.results?.firstOrNull()

            val result = brandResult ?: run {
                val genericSearch = "openfda.generic_name:\"$cleanedDrugName\""
                val genericResponse = openFdaApiService.searchDrugLabel(
                    search = genericSearch,
                    limit = 1
                )
                genericResponse.results?.firstOrNull()
            }

            if (result == null) {
                DrugLookupResult.NotFound
            } else {
                DrugLookupResult.Success(
                    DrugInfo(
                        displayName = result.openfda?.brandName.firstTextOrFallback(cleanedDrugName),
                        genericName = result.openfda?.genericName.firstTextOrFallback("Not available"),
                        activeIngredient = result.activeIngredient.firstTextOrFallback("Not available"),
                        purpose = result.purpose.firstTextOrFallback("Not available"),
                        warnings = result.warnings.firstTextOrFallback("Not available"),
                        dosageAndAdministration = result.dosageAndAdministration.firstTextOrFallback(
                            "Not available"
                        )
                    )
                )
            }
        } catch (e: HttpException) {
            if (e.code() == 404) {
                DrugLookupResult.NotFound
            } else {
                DrugLookupResult.Error("Drug lookup failed. Please try again.")
            }
        } catch (e: IOException) {
            DrugLookupResult.Error("Network unavailable. Please check your internet connection.")
        } catch (e: Exception) {
            DrugLookupResult.Error("Unexpected error while looking up this drug.")
        }
    }
}

private fun List<String>?.firstTextOrFallback(fallback: String): String {
    return this
        ?.firstOrNull()
        ?.takeIf { it.isNotBlank() }
        ?: fallback
}