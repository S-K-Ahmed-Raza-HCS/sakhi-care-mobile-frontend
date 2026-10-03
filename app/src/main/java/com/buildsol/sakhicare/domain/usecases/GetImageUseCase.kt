package com.buildsol.sakhicare.domain.usecases

import com.buildsol.sakhicare.domain.repository.ResourceRepository
import javax.inject.Inject

class GetImageUseCase @Inject constructor(
    private val resourceRepository: ResourceRepository
) {

    operator fun invoke(
        key: String
    ): String {
        return resourceRepository.getImages(
            key = key,
            default = ""
        )
    }
}