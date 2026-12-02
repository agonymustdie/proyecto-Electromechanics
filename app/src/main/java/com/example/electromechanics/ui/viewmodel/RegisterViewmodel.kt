package com.example.electromechanics.ui.viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.electromechanics.data.remote.ApiClient
import com.example.electromechanics.data.remote.CredencialesRequest
import com.example.electromechanics.data.remote.mensajeApi
import com.example.electromechanics.model.RegisterModel
import com.example.electromechanics.util.RutValidator
import kotlinx.coroutines.launch

class RegisterViewmodel : ViewModel() {
    var uiState by mutableStateOf(RegisterModel())
        private set
    var cargando by mutableStateOf(false)
        private set

    fun onRutChanged(rut: String) {
        uiState = uiState.copy(rut = rut, errorMessage = null)
    }

    fun onPasswordChanged(password: String) {
        uiState = uiState.copy(password = password, errorMessage = null)
    }

    fun onConfirmPasswordChanged(confirmPassword: String) {
        uiState = uiState.copy(confirmPassword = confirmPassword, errorMessage = null)
    }

    fun onRegisterClick(context: Context, onSuccess: () -> Unit) {
        val state = uiState
        if (state.rut.isBlank() || state.password.isBlank() || state.confirmPassword.isBlank()) {
            uiState = uiState.copy(errorMessage = "Por favor completa todos los campos.")
            return
        }
        if (!RutValidator.validarRut(state.rut)) {
            uiState = uiState.copy(errorMessage = "El RUT ingresado no es válido.")
            return
        }
        if (state.password != state.confirmPassword) {
            uiState = uiState.copy(errorMessage = "Las contraseñas no coinciden.")
            return
        }
        if (cargando) return
        cargando = true
        viewModelScope.launch {
            try {
                val normalizado = state.rut.replace(".", "").replace("-", "").replace(" ", "").uppercase()
                ApiClient.usuarios.registrar(CredencialesRequest(normalizado, state.password))
                uiState = uiState.copy(errorMessage = null)
                onSuccess()
            } catch (e: Exception) {
                android.util.Log.e("REGISTRO", "error", e)
                uiState = uiState.copy(errorMessage = mensajeApi(e))
            } finally {
                cargando = false
            }
        }
    }
}
