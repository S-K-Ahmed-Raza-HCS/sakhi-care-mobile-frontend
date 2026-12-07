package com.buildsol.sakhicare.data.mapper

import com.buildsol.sakhicare.data.remote.dto.HelpSupportResponseDto
import com.buildsol.sakhicare.data.remote.dto.SubmitHelpRequestDto
import com.buildsol.sakhicare.data.remote.dto.SubmitSuggestionRequestDto
import com.buildsol.sakhicare.data.remote.dto.SuggestionResponseDto
import com.buildsol.sakhicare.domain.model.HelpSupportRequest
import com.buildsol.sakhicare.domain.model.HelpSupportResult
import com.buildsol.sakhicare.domain.model.SuggestionRequest
import com.buildsol.sakhicare.domain.model.SuggestionResult

fun HelpSupportRequest.toDto() = SubmitHelpRequestDto(
    subject = subject,
    message = message,
    category = category
)

fun HelpSupportResponseDto.toDomain() = HelpSupportResult(
    id = id,
    subject = subject,
    message = message,
    category = category,
    status = status,
    createdAt = createdAt
)

fun SuggestionRequest.toDto() = SubmitSuggestionRequestDto(
    suggestion = suggestion
)

fun SuggestionResponseDto.toDomain() = SuggestionResult(
    id = id,
    suggestion = suggestion,
    status = status,
    createdAt = createdAt
)