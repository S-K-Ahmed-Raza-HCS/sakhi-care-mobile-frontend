package com.buildsol.sakhicare.core.presentation.app

import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

abstract class AppViewModel  : ViewModel(){
    private val _appUiState = MutableStateFlow(AppUiState())
    val appUiState = _appUiState.asStateFlow()

    protected fun updateUiState(reducer: (AppUiState) -> AppUiState) {
        _appUiState.update(reducer)
    }

}

@Composable
inline fun <reified T : AppViewModel> appViewModel(
    noinline onSetAppUiState:(AppUiState) -> Unit
):T {
    val viewModel:T = hiltViewModel()

    AppUiStateEffect(
        appUiStateFlow = viewModel.appUiState,
        onSetAppUiState = onSetAppUiState
    )

    return viewModel
}
