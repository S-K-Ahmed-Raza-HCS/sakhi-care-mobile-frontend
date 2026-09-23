package com.buildsol.sakhicare.presentation.screen.privacy

import androidx.lifecycle.ViewModel
import com.buildsol.sakhicare.domain.model.ConsentSelection
import com.buildsol.sakhicare.domain.model.PrivacyConsentUiItem
import com.buildsol.sakhicare.domain.usecases.GetTextUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@HiltViewModel
class PrivacyPolicyViewModel @Inject constructor(
    private val getTextUseCase: GetTextUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        PrivacyPolicyUiState()
    )

    val uiState: StateFlow<PrivacyPolicyUiState> =
        _uiState.asStateFlow()

    init {
        loadTexts()
    }

    private fun loadTexts() {

        val consents = consentConfigs.map{ config ->
            PrivacyConsentUiItem(
                key = config.key,
                text = getTextUseCase(
                    key = config.key,
                    default = config.defaultText
                ),
                isRequired = config.isRequired,
                showOptionalLabel = config.showOptionalLabel
            )
        }


        _uiState.update {
            it.copy(
                consents = consents
            )
        }
    }

    fun onConsentChanged(
        policyKey: String,
        checked: Boolean
    ) {
        _uiState.update { state ->
            state.copy(
                consents = state.consents.map { consent ->
                    if (consent.key == policyKey) {
                        consent.copy(checked = checked)
                    } else {
                        consent
                    }
                },
                errorMessage = null
            )
        }
    }

    fun setSubmitting(isSubmitting: Boolean) {
        _uiState.update {
            it.copy(
                isSubmitting = isSubmitting,
                errorMessage = if (isSubmitting) null else it.errorMessage
            )
        }
    }

    fun setError(message: String?) {
        _uiState.update {
            it.copy(
                isSubmitting = false,
                errorMessage = message
            )
        }
    }

    fun getAcceptedPolicyKeys(): List<String> {
        return _uiState.value.acceptedConsents
            .map { it.key }
    }

    fun getConsentSelections(): List<ConsentSelection> {
        return _uiState.value.consents.map {
            ConsentSelection(
                policyKey = it.key,
                isAccepted = it.checked
            )
        }
    }
}