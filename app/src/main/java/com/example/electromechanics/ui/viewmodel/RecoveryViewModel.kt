package com.example.electromechanics.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.electromechanics.util.RutValidator

class RecoveryViewModel : ViewModel() {

    var rut by mutableStateOf("")
        private set

    var rutError by mutableStateOf<String?>(null)
        private set

    fun onRutChanged(value: String) {
        rut = value
        rutError = null
    }

    fun validarFormulario(): Boolean {
        rutError = when {
            rut.isBlank() -> "Ingrese su RUT"
            !RutValidator.validarRut(rut.trim()) -> "El RUT ingresado no es válido"
            else -> null
        }

        return rutError == null
    }
}