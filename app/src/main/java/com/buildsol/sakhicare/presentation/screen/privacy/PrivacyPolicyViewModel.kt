package com.buildsol.sakhicare.presentation.screen.privacy

import androidx.lifecycle.ViewModel
import com.buildsol.sakhicare.domain.model.ConsentSelection
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@HiltViewModel
class PrivacyPolicyViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(PrivacyPolicyUiState())
    val uiState: StateFlow<PrivacyPolicyUiState> = _uiState.asStateFlow()

    fun onConsentChanged(
        policyKey: String,
        checked: Boolean
    ) {
        _uiState.update { state ->
            state.copy(
                consents = state.consents.map { consent ->
                    if (consent.policyKey == policyKey) {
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
        return _uiState.value.acceptedConsents.map { it.policyKey }
    }

    fun getConsentSelections(): List<ConsentSelection> {
        return _uiState.value.consents.map {
            ConsentSelection(
                policyKey = it.policyKey,
                isAccepted = it.checked
            )
        }
    }
}


