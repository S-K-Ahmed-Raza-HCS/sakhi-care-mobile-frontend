package com.buildsol.sakhicare.domain.usecases

class ValidateHelpSupportMessageUseCase {

    operator fun invoke(message: String): Boolean {
        return message.isNotBlank() &&
                message.length <= 500
    }
}