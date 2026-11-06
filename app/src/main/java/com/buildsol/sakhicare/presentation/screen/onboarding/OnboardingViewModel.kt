package com.buildsol.sakhicare.presentation.screen.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buildsol.sakhicare.data.local.text.TextKey
import com.buildsol.sakhicare.domain.model.UpdateProfileParams
import com.buildsol.sakhicare.domain.usecases.GetResUseCase
import com.buildsol.sakhicare.domain.usecases.UpdateProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch



@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val getResUseCase: GetResUseCase,
    private val updateProfileUseCase: UpdateProfileUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<OnboardingEvent>()
    val events = _events.asSharedFlow()

    init {
        loadTexts(OnboardingStep.WhatSakhiDoes)
    }

    fun onAction(action: OnboardingAction) {
        when (action) {
            OnboardingAction.OnContinueClicked -> onContinue()
            OnboardingAction.OnBackClicked -> onBack()

            is OnboardingAction.OnTermsConsentToggled -> {
                _uiState.update {
                    it.copy(
                        privacyConsents = it.privacyConsents.copy(
                            agreedToTerms = action.checked
                        )
                    )
                }
            }

            is OnboardingAction.OnDataProcessingConsentToggled -> {
                _uiState.update {
                    it.copy(
                        privacyConsents = it.privacyConsents.copy(
                            agreedToDataProcessing = action.checked
                        )
                    )
                }
            }

            is OnboardingAction.OnTelemedicineConsentToggled -> {
                _uiState.update {
                    it.copy(
                        privacyConsents = it.privacyConsents.copy(
                            agreedToTelemedicineSharing = action.checked
                        )
                    )
                }
            }

            is OnboardingAction.OnGoalToggled -> {
                _uiState.update {
                    val goals = it.selectedGoals
                    it.copy(
                        selectedGoals = if (action.goal in goals) goals - action.goal else goals + action.goal
                    )
                }
            }

            is OnboardingAction.OnNameChanged -> {
                _uiState.update { it.copy(name = action.value) }
            }

            is OnboardingAction.OnAgeChanged -> {
                _uiState.update { it.copy(age = action.value.filter(Char::isDigit)) }
            }

            is OnboardingAction.OnPhoneNumberChanged -> {
                _uiState.update {
                    it.copy(phoneNumber = action.value.filter(Char::isDigit).take(10))
                }
            }

            is OnboardingAction.OnUsageOptionSelected -> {
                onUsageOptionSelected(action.option)
            }

            is OnboardingAction.OnFamilyMemberSelected -> {
                _uiState.update { it.copy(selectedFamilyMember = action.member) }
            }

            is OnboardingAction.OnOrgCodeChanged -> {
                _uiState.update {
                    it.copy(orgCode = action.value.trim().uppercase())
                }
            }
        }
    }

    private fun onContinue() {
        val state = _uiState.value
        val nextStep = nextStep(_uiState.value.currentStep)
        if(state.currentStep == OnboardingStep.Details){
            viewModelScope.launch{
                try{
                    val response = updateProfileUseCase(
                        UpdateProfileParams(
                            name = state.name,
                            age = state.age.toIntOrNull() ?: 0,
                            phoneNumber = state.phoneNumber
                        )
                    )
                    response.fold(
                        onSuccess = {
                            launch {
                                _events.emit(OnboardingEvent.OnboardingCompleted)
                            }
                        },
                        onFailure = {
                            launch {
                                _events.emit(OnboardingEvent.OnboardingCompleted)
                            }
                        }
                    )
                }catch (e:Exception){
                    e.printStackTrace()
                    _events.emit(OnboardingEvent.OnboardingCompleted)
                }
            }
        }

        if (nextStep == null) {
            viewModelScope.launch {
                _events.emit(OnboardingEvent.OnboardingCompleted)
            }
            return
        }

        navigateTo(nextStep)
    }

    private fun onBack() {
        val previousStep = previousStep(_uiState.value.currentStep) ?: return
        navigateTo(previousStep, OnboardingEvent.NavigateBack)
    }

    private fun onUsageOptionSelected(option: UsageOption) {
        _uiState.update { it.copy(selectedUsageOption = option) }

        val nextStep = when (option) {
            UsageOption.Myself -> OnboardingStep.Details
            UsageOption.FamilyMember -> OnboardingStep.FamilyMemberSelection
            UsageOption.OrgCode -> OnboardingStep.OrgCode
        }

        val event = when (option) {
            UsageOption.Myself -> OnboardingEvent.NavigateNext
            UsageOption.FamilyMember -> OnboardingEvent.NavigateToLoggingForSelection
            UsageOption.OrgCode -> OnboardingEvent.NavigateToOrgCodeEntry
        }

        navigateTo(nextStep, event)
    }

    private fun navigateTo(step: OnboardingStep, event: OnboardingEvent = OnboardingEvent.NavigateNext) {
        loadTexts(step)
        viewModelScope.launch {
            _events.emit(event)
        }
    }

    private fun nextStep(current: OnboardingStep): OnboardingStep? {
        return when (current) {
            OnboardingStep.WhatSakhiDoes -> OnboardingStep.PrivacyFirst
            OnboardingStep.PrivacyFirst -> OnboardingStep.WhatMattersMost
            OnboardingStep.HowWouldYouUseSakhi -> handleUsageContinue()
            OnboardingStep.FamilyMemberSelection -> OnboardingStep.Details
            OnboardingStep.OrgCode -> OnboardingStep.Details
            OnboardingStep.Details -> null
            OnboardingStep.WhatMattersMost -> OnboardingStep.HowWouldYouUseSakhi
        }
    }

    private fun previousStep(current: OnboardingStep): OnboardingStep? {
        return when (current) {
            OnboardingStep.WhatSakhiDoes -> null
            OnboardingStep.PrivacyFirst -> OnboardingStep.WhatSakhiDoes
            OnboardingStep.WhatMattersMost -> OnboardingStep.PrivacyFirst
            OnboardingStep.FamilyMemberSelection -> OnboardingStep.HowWouldYouUseSakhi
            OnboardingStep.OrgCode -> OnboardingStep.HowWouldYouUseSakhi
            OnboardingStep.Details -> when (_uiState.value.selectedUsageOption) {
                UsageOption.FamilyMember -> OnboardingStep.FamilyMemberSelection
                UsageOption.OrgCode -> OnboardingStep.OrgCode
                UsageOption.Myself, null -> OnboardingStep.HowWouldYouUseSakhi
            }
            OnboardingStep.HowWouldYouUseSakhi -> OnboardingStep.WhatMattersMost
        }
    }

    private fun handleUsageContinue(): OnboardingStep? {
        return when (_uiState.value.selectedUsageOption) {
            UsageOption.Myself -> OnboardingStep.Details
            UsageOption.FamilyMember -> OnboardingStep.FamilyMemberSelection
            UsageOption.OrgCode -> OnboardingStep.OrgCode
            null -> null
        }
    }

    private fun loadTexts(step: OnboardingStep) {
        val fetched = keysFor(step).associateWith { key -> getResUseCase(key) }

        _uiState.update {
            it.copy(currentStep = step, texts = it.texts + fetched)
        }
    }

    private fun keysFor(step: OnboardingStep): List<String> {
        return when (step) {
            OnboardingStep.WhatSakhiDoes -> listOf(
                TextKey.Onboarding.ABOUT_TITLE,
                TextKey.Onboarding.ABOUT_SUBTITLE,
                TextKey.Onboarding.ABOUT_FEAT_TRACK,
                TextKey.Onboarding.ABOUT_FEAT_TRACK_SUBTEXT,
                TextKey.Onboarding.ABOUT_FEAT_RECORD,
                TextKey.Onboarding.ABOUT_FEAT_RECORD_SUBTEXT,
                TextKey.Onboarding.ABOUT_FEAT_PATTERN,
                TextKey.Onboarding.ABOUT_FEAT_PATTERN_SUBTEXT,
                TextKey.Onboarding.ABOUT_DIAGNOSE_WARNING
            )

            OnboardingStep.PrivacyFirst -> listOf(
                TextKey.Onboarding.PRIVACY,
                TextKey.Onboarding.PRIVACY_SUBTEXT,
                TextKey.Consent.TERMS_AND_PRIVACY_CONSENT,
                TextKey.Consent.HEALTH_DATA_PROCESSING,
                TextKey.Consent.TELEMEDICINE_HISTORY_SHARING
            )

            OnboardingStep.HowWouldYouUseSakhi -> listOf(
                TextKey.Onboarding.SAKHI_USE_TITLE,
                TextKey.Onboarding.SAKHI_USE_SUBTITLE,
                TextKey.Onboarding.SAKHI_USE_MYSELF_OPTION_TITLE,
                TextKey.Onboarding.SAKHI_USE_MYSELF_OPTION_SUBTEXT,
                TextKey.Onboarding.SAKHI_USE_FAMILY_MEMBER_OPTION_TITLE,
                TextKey.Onboarding.SAKHI_USE_FAMILY_MEMBER_OPTION_SUBTEXT,
                TextKey.Onboarding.SAKHI_USE_ORG_CODE_OPTION_TITLE,
                TextKey.Onboarding.SAKHI_USE_ORG_CODE_OPTION_SUBTEXT
            )

            OnboardingStep.FamilyMemberSelection -> emptyList()

            OnboardingStep.OrgCode -> listOf(
                TextKey.Onboarding.ORG_CODE_TITLE,
                TextKey.Onboarding.ORG_CODE_SUBTITLE
            )

            OnboardingStep.Details -> listOf(
                TextKey.Onboarding.DETAILS_TITLE,
                TextKey.Onboarding.DETAILS_SUBTITLE
            )

            OnboardingStep.WhatMattersMost -> listOf(
                TextKey.Onboarding.SAKHI_FEATURE_TITLE,
                TextKey.Onboarding.SAKHI_FEATURE_SUBTITLE,
                TextKey.Onboarding.SAKHI_FEATURE_TRACKING_PERIOD_FEAT,
                TextKey.Onboarding.SAKHI_FEATURE_LOG_HEALTH_FEAT,
                TextKey.Onboarding.SAKHI_FEATURE_DOCTOR_VISIT_FEAT
            )
        }
    }
}