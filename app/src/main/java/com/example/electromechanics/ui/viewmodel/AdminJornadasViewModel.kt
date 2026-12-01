package com.example.electromechanics.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.electromechanics.data.remote.ApiClient
import com.example.electromechanics.data.remote.JornadaDto
import com.example.electromechanics.data.remote.mensajeApi
import kotlinx.coroutines.launch

class AdminJornadasViewModel : ViewModel() {

    var jornadas by mutableStateOf<List<JornadaDto>>(emptyList())
        private set

    var cargando by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun cargarJornadas() {
        if (cargando) return

        cargando = true
        errorMessage = null

        viewModelScope.launch {
            try {
                jornadas = ApiClient.jornadas.todas()
            } catch (e: Exception) {
                errorMessage = mensajeApi(e)
            } finally {
                cargando = false
            }
        }
    }
}
