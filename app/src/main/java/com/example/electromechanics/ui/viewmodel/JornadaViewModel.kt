package com.example.electromechanics.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.electromechanics.data.remote.ApiClient
import com.example.electromechanics.data.remote.IniciarJornadaRequest
import com.example.electromechanics.data.remote.JornadaDto
import com.example.electromechanics.data.remote.SessionManager
import com.example.electromechanics.data.remote.mensajeApi
import kotlinx.coroutines.launch

class JornadaViewModel : ViewModel() {
    var jornadas by mutableStateOf<List<JornadaDto>>(emptyList())
        private set
    var cargando by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    val turnoIniciado: Boolean get() = jornadas.any { it.estado == "EN_CURSO" }

    fun cargar() {
        if (cargando) return
        cargando = true
        viewModelScope.launch {
            try {
                jornadas = if (SessionManager.esSupervisor) ApiClient.jornadas.todas() else ApiClient.jornadas.mias()
                error = null
            } catch (e: Exception) {
                error = mensajeApi(e)
            } finally {
                cargando = false
            }
        }
    }

    fun iniciar(latitud: Double?, longitud: Double?) {
        if (cargando || SessionManager.esSupervisor) return
        cargando = true
        viewModelScope.launch {
            try {
                ApiClient.jornadas.iniciar(IniciarJornadaRequest(latitud, longitud))
                jornadas = ApiClient.jornadas.mias()
                error = null
            } catch (e: Exception) {
                error = mensajeApi(e)
            } finally {
                cargando = false
            }
        }
    }

    fun finalizar() {
        if (cargando || SessionManager.esSupervisor) return
        cargando = true
        viewModelScope.launch {
            try {
                ApiClient.jornadas.finalizar()
                jornadas = ApiClient.jornadas.mias()
                error = null
            } catch (e: Exception) {
                error = mensajeApi(e)
            } finally {
                cargando = false
            }
        }
    }
}
