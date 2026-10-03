package com.buildsol.sakhicare.domain.usecases

import com.buildsol.sakhicare.domain.repository.ResourceRepository
import javax.inject.Inject

class GetTextUseCase @Inject constructor(
    private val resourceRepository: ResourceRepository
) {

    operator fun invoke(
        key: String,
        default: String = ""
    ): String {
        return resourceRepository.getText(
            key = key,
            default = default
        )
    }
}