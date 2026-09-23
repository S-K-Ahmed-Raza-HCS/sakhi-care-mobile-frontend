package com.buildsol.sakhicare.presentation.screen.auth

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buildsol.sakhicare.BuildConfig
import com.buildsol.sakhicare.domain.model.Result
import com.buildsol.sakhicare.domain.usecase.auth.SignupUseCase
import com.buildsol.sakhicare.domain.usecases.GoogleSignInUseCase
import com.buildsol.sakhicare.domain.usecases.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val signupUseCase: SignupUseCase,
    private val googleSignInUseCase: GoogleSignInUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())

    val uiState: StateFlow<AuthUiState> =
        _uiState.asStateFlow()


    fun onEvent(event: AuthEvent) {
        println(event.toString())
        when (event) {
            is AuthEvent.Login -> {
                login(
                    email = event.email,
                    password = event.password
                )
            }
            is AuthEvent.Signup -> {
                signup(
                    email = event.email,
                    password = event.password,
                    name = event.name
                )
            }
            is AuthEvent.GoogleLogin -> {
                println("google login")
                googleLogin(context = event.context)
            }
            AuthEvent.ClearError -> {
                _uiState.update {
                    it.copy(error = null)
                }
            }
        }
    }


    private fun login(
        email: String,
        password: String
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (
                val result = loginUseCase(
                    email = email,
                    password = password
                )
            ) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isAuthenticated = true,
                            user = result.value.user,
                            error = null
                        )
                    }
                    println(result)
                }
                is Result.Failure -> {
                    _uiState.update {
                        it.copy(isLoading = false, error = result.error.message)
                    }
                    println(result.data)
                }

            }
        }
    }

    private fun signup(
        email: String,
        password: String,
        name: String?
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            when (
                val result = signupUseCase(
                    email = email,
                    password = password,
                    name = name
                )
            ) {
                is Result.Success -> {

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isAuthenticated = true,
                            user = result.value.user,
                            error = null
                        )
                    }
                    println(result.value)
                }
                is Result.Failure -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = result.error.message
                        )
                    }
                    println(result.error.message)
                }
            }
        }
    }


    private fun googleLogin(context : Context) {
        Log.d("AuthViewModel", "googleLogin: called ${BuildConfig.GOOGLE_AUTH_ID.length}")
        Log.d("AuthViewModel", "googleLogin: called ${BuildConfig.CLIENT_ID.length}")


        println("this is the google login")
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = googleSignInUseCase(context)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isAuthenticated = true,
                            user = result.value.user,
                            error = null
                        )
                    }
                }
                is Result.Failure -> {
                    _uiState.update { it.copy(isLoading = false, error = result.error.message) }
                }
            }
        }
    }
}