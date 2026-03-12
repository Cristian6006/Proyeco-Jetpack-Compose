package com.example.frontendaxxionsystem.login.ui.login

sealed class LoginUiState {
    object Splash: LoginUiState()
    object IngresandoCredenciales : LoginUiState()
    object Cargando : LoginUiState()
    object SolicitandoBiometria : LoginUiState()
    object Exito : LoginUiState()
    data class Error(val mensaje: String) : LoginUiState()
}