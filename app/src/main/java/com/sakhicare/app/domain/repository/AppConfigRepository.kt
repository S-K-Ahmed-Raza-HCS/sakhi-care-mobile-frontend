package com.sakhicare.app.domain.repository

import com.sakhicare.app.domain.model.AppConfig
import com.sakhicare.app.domain.model.Result

interface AppConfigRepository {

    suspend fun getConfig(): Result<AppConfig>
}