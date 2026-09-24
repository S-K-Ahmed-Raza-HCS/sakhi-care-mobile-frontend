package com.buildsol.sakhicare.domain.repository

import com.buildsol.sakhicare.domain.model.AppConfig
import com.buildsol.sakhicare.domain.model.Result

interface AppConfigRepository {

    suspend fun getConfig(): Result<AppConfig>
}