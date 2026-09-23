package com.buildsol.sakhicare.presentation.screen.splash
 data class SplashUiState(
     val loading:Boolean = false,
     val error:String? = null,
     val isAuthenticated:Boolean = false,
 )