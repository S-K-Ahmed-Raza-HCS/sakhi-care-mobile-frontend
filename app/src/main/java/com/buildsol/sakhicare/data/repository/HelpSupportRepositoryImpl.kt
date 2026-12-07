package com.buildsol.sakhicare.data.repository

import com.buildsol.sakhicare.data.mapper.toDomain
import com.buildsol.sakhicare.data.mapper.toDto
import com.buildsol.sakhicare.data.remote.api.HelpSupportApiService
import com.buildsol.sakhicare.data.remote.dto.ApiResponse
import com.buildsol.sakhicare.domain.model.HelpSupportRequest
import com.buildsol.sakhicare.domain.model.HelpSupportResult
import com.buildsol.sakhicare.domain.model.SuggestionRequest
import com.buildsol.sakhicare.domain.model.SuggestionResult
import com.buildsol.sakhicare.domain.repository.HelpSupportRepository
import kotlinx.coroutines.CancellationException
import retrofit2.Response
import timber.log.Timber
import javax.inject.Inject

class HelpSupportRepositoryImpl @Inject constructor(
    private val api: HelpSupportApiService
) : HelpSupportRepository {

    private companion object {
        private const val TAG = "HelpSupportRepository"
    }

    override suspend fun submitHelpRequest(
        request: HelpSupportRequest
    ): Result<HelpSupportResult> {
        val dto = request.toDto()
        Timber.tag(TAG).d("Submitting Help Request -> DTO: $dto")

        return safeApiCall(
            action = "Submit Help Request",
            apiCall = { api.submitHelpRequest(dto) }
        ).map { data ->
            val domain = data.toDomain()
            Timber.tag(TAG).d("Submit Help Request SUCCESS -> Result: $domain")
            domain
        }
    }

    override suspend fun submitSuggestion(
        request: SuggestionRequest
    ): Result<SuggestionResult> {
        val dto = request.toDto()
        Timber.tag(TAG).d("Submitting Suggestion Request -> DTO: ${dto}")

        return safeApiCall(
            action = "Submit Suggestion",
            apiCall = { api.submitSuggestion(dto) }
        ).map { data ->
            val domain = data.toDomain()
            Timber.tag(TAG).d("Submit Suggestion SUCCESS -> Result: $domain")
            domain
        }
    }

    private suspend fun <T : Any> safeApiCall(
        action: String,
        apiCall: suspend () -> Response<ApiResponse<T>>
    ): Result<T> {
        return try {
            val response = apiCall()
            Timber.tag(TAG).d("$action HTTP Code: ${response.code()}, Body: ${response.body()}")

            if (response.isSuccessful) {
                val data = response.body()?.result?.data

                if (data != null) {
                    Result.success(data)
                } else {
                    val err = IllegalStateException("Server returned an empty response.")
                    Timber.tag(TAG).e(err, "$action Failed: Empty data in response")
                    Result.failure(err)
                }
            } else {
                val errorBody = response.errorBody()?.string()
                val errorMsg = errorBody?.takeIf { it.isNotBlank() }
                    ?: "Request failed: ${response.code()}"
                Timber.tag(TAG).e("$action HTTP Failure -> ErrorBody: $errorMsg")

                Result.failure(Exception(errorMsg))
            }
        } catch (e: CancellationException) {
            Timber.tag(TAG).w("$action Cancelled")
            throw e
        } catch (e: Exception) {
            Timber.tag(TAG).e(e, "$action Exception occurred")
            Result.failure(e)
        }
    }
}
