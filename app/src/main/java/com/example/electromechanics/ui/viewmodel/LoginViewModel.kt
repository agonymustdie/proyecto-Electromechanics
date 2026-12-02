package com.example.electromechanics.ui.viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.electromechanics.data.remote.ApiClient
import com.example.electromechanics.data.remote.CredencialesRequest
import com.example.electromechanics.data.remote.SessionManager
import com.example.electromechanics.data.remote.mensajeApi
import com.example.electromechanics.model.LoginModel
import com.example.electromechanics.util.RutValidator
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {
    var uiState by mutableStateOf(LoginModel())
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set
    var cargando by mutableStateOf(false)
        private set

    fun onRutChanged(rut: String) {
        uiState = uiState.copy(rut = rut)
        errorMessage = null
    }

    fun onPasswordChanged(password: String) {
        uiState = uiState.copy(password = password)
        errorMessage = null
    }

    fun onLoginClick(context: Context, onSuccess: (String) -> Unit) {
        val rut = uiState.rut.trim()
        val password = uiState.password
        if (rut.isBlank() || password.isBlank()) {
            errorMessage = "Ingrese RUT y contraseña"
            return
        }
        if (!RutValidator.validarRut(rut)) {
            errorMessage = "El RUT ingresado no es válido"
            return
        }
        if (cargando) return
        cargando = true
        viewModelScope.launch {
            try {
                val normalizado = rut.replace(".", "").replace("-", "").replace(" ", "").uppercase()
                val respuesta = ApiClient.usuarios.login(CredencialesRequest(normalizado, password))
                SessionManager.iniciarSesion(respuesta)
                errorMessage = null
                onSuccess(respuesta.usuario.rol)
            } catch (e: Exception) {
                errorMessage = mensajeApi(e)
            } finally {
                cargando = false
            }
        }
    }
}
