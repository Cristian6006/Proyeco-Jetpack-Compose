package com.example.frontendaxxionsystem.login.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.frontendaxxionsystem.data.local.SessionManager
import com.example.frontendaxxionsystem.login.data.remote.RetrofitClient
import com.example.frontendaxxionsystem.login.data.remote.dto.LoginRequest
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel: ViewModel() {

    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Splash)
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _email = MutableStateFlow("")
    val email = _email.asStateFlow()

    private val _password = MutableStateFlow("")
    val password = _password.asStateFlow()

    private val _isPasswordVisible = MutableStateFlow(false)
    val isPasswordVisible = _isPasswordVisible.asStateFlow()

    private val _passwordStrength = MutableStateFlow(0f)
    val passwordStrength = _passwordStrength.asStateFlow()

    init {
        viewModelScope.launch {
            delay(2500)
            _uiState.value = LoginUiState.IngresandoCredenciales
        }
    }

    fun onEmailChanged(nuevoEmail: String) {
        _email.value = nuevoEmail
    }

    fun onPasswordChanged(nuevaPassword: String) {
        _password.value = nuevaPassword
        calcularFortaleza(nuevaPassword)
    }

    fun togglePasswordVisibility() {
        _isPasswordVisible.value = !_isPasswordVisible.value
    }

    private fun calcularFortaleza(pass: String) {
        var score = 0f
        if (pass.length >= 8) score += 0.3f
        if (pass.any {it.isUpperCase()}) score += 0.3f
        if (pass.any {it.isDigit()}) score += 0.4f
        _passwordStrength.value = score
    }

    fun realizarLogin() {
        if (_email.value.isBlank() || _password.value.isBlank()) {
            _uiState.value = LoginUiState.Error("Por favor, llena todos los campos")
            return
        }

        _uiState.value = LoginUiState.Cargando

        viewModelScope.launch {
            try {
                val request = LoginRequest(
                    email = _email.value.trim(),
                    password = _password.value,
                    deviceName = "Android App"
                )

                val response = RetrofitClient.api.login(request)

                if (response.isSuccessful && response.body() != null) {
                    val loginData = response.body()!!
                    val token = loginData.accessToken

                    SessionManager.guardarToken(token)

                    println("¡ÉXITO! Token recibido: $token")

                    _uiState.value = LoginUiState.SolicitandoBiometria

                } else {
                    _uiState.value = LoginUiState.Error("Credenciales incorrectas")

                    delay(2000)
                    _uiState.value = LoginUiState.IngresandoCredenciales
                }

            } catch(e: Exception) {
                e.printStackTrace()
                _uiState.value = LoginUiState.Error("Error de conexión al servidor")

                delay(2000)
                _uiState.value = LoginUiState.IngresandoCredenciales
            }
        }
    }

    fun finalizarFlujoLogin() {
        _uiState.value = LoginUiState.Exito
    }
}