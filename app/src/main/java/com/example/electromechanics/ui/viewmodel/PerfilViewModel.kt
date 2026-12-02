package com.example.electromechanics.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.electromechanics.data.remote.SessionManager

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

    fun onNombreChanged(value: String) {
        nombre = value
        nombreError = null
    }

    fun onCorreoChanged(value: String) {
        correo = value
        correoError = null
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
}