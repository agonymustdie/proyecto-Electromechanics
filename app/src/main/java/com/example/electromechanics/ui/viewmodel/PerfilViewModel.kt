package com.example.electromechanics.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.electromechanics.data.remote.ActualizarPerfilRequest
import com.example.electromechanics.data.remote.ApiClient
import com.example.electromechanics.data.remote.SessionManager
import com.example.electromechanics.data.remote.mensajeApi
import kotlinx.coroutines.launch

class PerfilViewModel : ViewModel() {

    val rut: String
        get() = SessionManager.usuario?.rut.orEmpty()

    val rol: String
        get() = SessionManager.usuario?.rol.orEmpty()

    var nombre by mutableStateOf(
        SessionManager.usuario?.nombre.orEmpty()
    )
        private set

    var correo by mutableStateOf(
        SessionManager.usuario?.correo.orEmpty()
    )
        private set

    var nombreError by mutableStateOf<String?>(null)
        private set

    var correoError by mutableStateOf<String?>(null)
        private set

    var mensaje by mutableStateOf<String?>(null)
        private set

    var cargando by mutableStateOf(false)
        private set

    fun onNombreChanged(value: String) {
        nombre = value
        nombreError = null
        mensaje = null
    }

    fun onCorreoChanged(value: String) {
        correo = value
        correoError = null
        mensaje = null
    }

    fun validarFormulario(): Boolean {

        nombreError = when {
            nombre.isBlank() -> "Ingrese su nombre"
            nombre.trim().length < 2 -> "El nombre es demasiado corto"
            else -> null
        }

        correoError = when {
            correo.isBlank() -> "Ingrese su correo"
            !Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
                .matches(correo.trim()) -> "Ingrese un correo válido"
            else -> null
        }

        return nombreError == null && correoError == null
    }

    fun guardarCambios() {
        mensaje = null
        if (!validarFormulario()) return

        val id = SessionManager.usuarioId
        if (id.isNullOrBlank()) {
            mensaje = "No hay una sesión activa."
            return
        }

        if (cargando) return
        cargando = true

        val nombreTrim = nombre.trim()
        val correoTrim = correo.trim()

        viewModelScope.launch {
            try {
                val usuarioActualizado = ApiClient.usuarios.actualizarPerfil(
                    id = id,
                    request = ActualizarPerfilRequest(
                        nombre = nombreTrim,
                        correo = correoTrim
                    )
                )
                SessionManager.actualizarPerfil(
                    nombre = usuarioActualizado.nombre,
                    correo = usuarioActualizado.correo
                )
                mensaje = "Perfil actualizado con éxito."
            } catch (e: Exception) {
                mensaje = mensajeApi(e)
            } finally {
                cargando = false
            }
        }
    }
}
