package com.buildsol.sakhicare.domain.usecases

import javax.inject.Inject

class ValidateHelpSupportMessageUseCase @Inject constructor() {

    operator fun invoke(message: String): Boolean {
        return message.isNotBlank() &&
                message.length <= 500
    }
}