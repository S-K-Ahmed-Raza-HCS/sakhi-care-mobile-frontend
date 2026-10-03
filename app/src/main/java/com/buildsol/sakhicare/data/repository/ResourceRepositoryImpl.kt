package com.buildsol.sakhicare.data.repository

import android.util.Log
import com.buildsol.sakhicare.data.remote.api.TextApi
import com.buildsol.sakhicare.data.local.text.ResMap
import com.buildsol.sakhicare.domain.model.Result
import com.buildsol.sakhicare.domain.model.TextError
import com.buildsol.sakhicare.domain.repository.ResourceRepository
import javax.inject.Inject

class ResourceRepositoryImpl @Inject constructor(
    private val textApi: TextApi,
    private val textMap: ResMap
) : ResourceRepository {

    override suspend fun syncTexts(
        language: String
    ): Result<Unit> {

        return try {

            val response = textApi.getTexts(
                language = language,
                format = "dict"
            )

            response.result.error?.let { error ->
                return Result.failure(
                    TextError.UNKNOWN
                )
            }

            textMap.update(
                response.result.data
            )
            Log.println(Log.DEBUG,"textMap",response.toString())
            Result.success(Unit)

        } catch (e: Exception) {

            Result.failure(
                TextError.UNKNOWN
            )
        }
    }

    override fun getText(
        key: String,
        default: String
    ): String {
        return textMap.getOrDefault(
            key = key,
            default = default
        )
    }

    override fun getImages(key: String, default: String): String {
        return  textMap.getOrDefaultImages(
            key = key,
            default = default
        )
    }
}