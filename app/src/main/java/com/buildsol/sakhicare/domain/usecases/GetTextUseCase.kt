package com.buildsol.sakhicare.domain.usecases

import com.buildsol.sakhicare.domain.repository.TextRepository
import javax.inject.Inject

class GetTextUseCase @Inject constructor(
    private val textRepository: TextRepository
) {

    operator fun invoke(
        key: String,
        default: String = ""
    ): String {
        return textRepository.getText(
            key = key,
            default = default
        )
    }
}