package com.sakhicare.app.data.repository

import com.sakhicare.app.data.mapper.toDomain
import com.sakhicare.app.data.remote.api.ConfigApi
import com.sakhicare.app.domain.model.AppConfig
import com.sakhicare.app.domain.model.AppConfigError
import com.sakhicare.app.domain.repository.AppConfigRepository
import com.sakhicare.app.domain.model.Result
import java.io.IOException
import javax.inject.Inject

class AppConfigRepositoryImpl @Inject constructor(
    private val configApi: ConfigApi
) : AppConfigRepository {

    override suspend fun getConfig(): Result<AppConfig> {

        return try {
            val response = configApi.getConfig()
            val data = response.result.data
            if(data != null){
                Result.success(
                    data.toDomain()
                )
            }else{
                Result.failure(
                    AppConfigError.UNKNOWN( response.result.error ?: "Invalid configuration received")
                )
            }
        } catch (e: IOException) {
            Result.failure(
                AppConfigError.NETWORK_ERROR
            )
        } catch (e: Exception) {
            Result.failure(AppConfigError.UNKNOWN(e.message ?: "Unknown error"))
        }
    }
}