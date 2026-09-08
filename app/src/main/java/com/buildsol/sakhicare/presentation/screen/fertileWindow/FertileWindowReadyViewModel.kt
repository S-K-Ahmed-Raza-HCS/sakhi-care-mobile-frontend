//package com.buildsol.sakhicare.presentation.screen.fertileWindow
//
//import androidx.lifecycle.ViewModel
//import androidx.lifecycle.viewModelScope
//import com.buildsol.sakhicare.presentation.screen.estimatedFertileDays.EstimatedFertileWindow
//import dagger.hilt.android.lifecycle.HiltViewModel
//import jakarta.inject.Inject
//import kotlinx.coroutines.channels.Channel
//import kotlinx.coroutines.flow.receiveAsFlow
//import kotlinx.coroutines.launch
//
///**
// * Receives the window that step 4 already computed instead of asking
// * FertileWindowProvider again — this screen's only job is to display it and
// * report the Continue click, per single responsibility.
// *
// * Koin registration (assisted-injection style, since [window] is a runtime
// * value, not something Koin can provide on its own):
// *
// *   viewModel { (window: EstimatedFertileWindow) -> FertileWindowReadyViewModel(window) }
// *
// * Called from the composable as:
// *
// *   koinViewModel(parameters = { parametersOf(window) })
// */
//
//@HiltViewModel
//class FertileWindowReadyViewModel @Inject constructor(
//    window: EstimatedFertileWindow,
//) : ViewModel() {
//
//    val uiState = FertileWindowReadyUiState(window = window)
//
//    private val _navigateNext = Channel<Unit>(Channel.BUFFERED)
//    val navigateNext = _navigateNext.receiveAsFlow()
//
//    fun onContinueClick() {
//        viewModelScope.launch { _navigateNext.send(Unit) }
//    }
//}