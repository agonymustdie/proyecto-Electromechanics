package com.example.electromechanics.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.electromechanics.data.remote.ApiClient
import com.example.electromechanics.data.remote.RecuperarRequest
import com.example.electromechanics.data.remote.RestablecerRequest
import com.example.electromechanics.data.remote.mensajeApi
import com.example.electromechanics.util.RutValidator
import kotlinx.coroutines.launch
import retrofit2.HttpException

class RecoveryViewModel : ViewModel() {

    var rut by mutableStateOf("")
        private set
    var rutError by mutableStateOf<String?>(null)
        private set
    var codigo by mutableStateOf("")
        private set
    var nuevaPassword by mutableStateOf("")
        private set
    var confirmarPassword by mutableStateOf("")
        private set
    var codigoEnviado by mutableStateOf(false)
        private set
    var mensaje by mutableStateOf<String?>(null)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var cargando by mutableStateOf(false)
        private set

    fun onRutChanged(value: String) {
        rut = value
        rutError = null
        error = null
    }

    fun onCodigoChanged(value: String) {
        codigo = value.filter { it.isDigit() }.take(6)
        error = null
    }

    fun onNuevaPasswordChanged(value: String) {
        nuevaPassword = value
        error = null
    }

    fun onConfirmarPasswordChanged(value: String) {
        confirmarPassword = value
        error = null
    }

    private fun rutNormalizado(): String =
        rut.replace(".", "").replace("-", "").replace(" ", "").uppercase()

    private fun validarRut(): Boolean {
        rutError = when {
            rut.isBlank() -> "Ingrese su RUT"
            !RutValidator.validarRut(rut.trim()) -> "El RUT ingresado no es valido"
            else -> null
        }
        return rutError == null
    }

    fun solicitarCodigo() {
        if (cargando || !validarRut()) return
        viewModelScope.launch {
            cargando = true
            try {
                ApiClient.usuarios.solicitarRecuperacion(RecuperarRequest(rutNormalizado()))
                codigoEnviado = true
                mensaje = "codigo generado."
            } catch (e: Exception) {
                error = mensajeApi(e)
            } finally {
                cargando = false
            }
        }
    }

    fun restablecer(onExito: () -> Unit) {
        if (cargando) return
        error = when {
            codigo.length != 6 -> "El codigo tiene 6 digitos"
            nuevaPassword.length < 6 -> "La contraseña debe tener al menos 6 caracteres"
            nuevaPassword != confirmarPassword -> "Las contraseñas no coinciden"
            else -> null
        }
        if (error != null) return

        viewModelScope.launch {
            cargando = true
            try {
                ApiClient.usuarios.restablecer(
                    RestablecerRequest(rutNormalizado(), codigo, nuevaPassword)
                )
                onExito()
            } catch (e: HttpException) {
                error = if (e.code() == 400) "Codigo invalido o vencido" else mensajeApi(e)
            } catch (e: Exception) {
                error = mensajeApi(e)
            } finally {
                cargando = false
            }
        }
    }
}