package com.sakhicare.app.domain.usecases

import com.sakhicare.app.domain.repository.ResourceRepository
import javax.inject.Inject

class GetResUseCase @Inject constructor(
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