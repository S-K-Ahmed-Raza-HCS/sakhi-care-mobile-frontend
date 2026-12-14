package com.sakhicare.app.data.mapper

import com.sakhicare.app.data.remote.dto.HelpSupportResponseDto
import com.sakhicare.app.data.remote.dto.SubmitHelpRequestDto
import com.sakhicare.app.data.remote.dto.SubmitSuggestionRequestDto
import com.sakhicare.app.data.remote.dto.SuggestionResponseDto
import com.sakhicare.app.domain.model.HelpSupportRequest
import com.sakhicare.app.domain.model.HelpSupportResult
import com.sakhicare.app.domain.model.SuggestionRequest
import com.sakhicare.app.domain.model.SuggestionResult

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