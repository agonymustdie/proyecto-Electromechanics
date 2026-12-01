package com.example.electromechanics.ui.viewmodel

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.electromechanics.data.remote.ApiClient
import com.example.electromechanics.data.remote.ReporteDto
import com.example.electromechanics.data.remote.EstadoReporteRequest
import com.example.electromechanics.data.remote.SessionManager
import com.example.electromechanics.data.remote.mensajeApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AdminReportesViewModel : ViewModel() {

    var reportes by mutableStateOf<List<ReporteDto>>(emptyList())
        private set

    var cargando by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var fotoServidor by mutableStateOf<Bitmap?>(null)
        private set

    var fotoReporteId by mutableStateOf<Long?>(null)
        private set

    var cargandoFoto by mutableStateOf(false)
        private set

    fun cargarReportes() {
        if (cargando) return

        cargando = true
        errorMessage = null

        viewModelScope.launch {
            try {
                reportes = ApiClient.reportes.todos()
            } catch (e: Exception) {
                errorMessage = mensajeApi(e)
            } finally {
                cargando = false
            }
        }
    }

    fun verFoto(id: Long, imagenUrl: String) {
        if (cargandoFoto) return

        val nombre = imagenUrl.substringAfterLast('/')

        if (!nombre.matches(Regex("[0-9a-fA-F-]{36}\\.jpg"))) {
            errorMessage = "La ruta de la imagen no es válida."
            return
        }

        cargandoFoto = true
        errorMessage = null
        fotoServidor = null
        fotoReporteId = null

        viewModelScope.launch {
            try {
                val imagen = withContext(Dispatchers.IO) {
                    val bytes = ApiClient.reportes.verImagen(nombre)
                        .use { it.bytes() }

                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                }

                if (imagen != null) {
                    fotoServidor = imagen
                    fotoReporteId = id
                } else {
                    errorMessage = "No se pudo visualizar la fotografía."
                }
            } catch (e: Exception) {
                errorMessage = mensajeApi(e)
            } finally {
                cargandoFoto = false
            }
        }
    }

    fun cerrarFoto() {
        fotoServidor = null
        fotoReporteId = null
    }

    fun cambiarEstado(id: Long, estado: String) {
        if (cargando || !SessionManager.esSupervisor) return

        cargando = true
        errorMessage = null

        viewModelScope.launch {
            try {
                val actualizado = ApiClient.reportes.cambiarEstado(
                    id,
                    EstadoReporteRequest(estado)
                )

                reportes = reportes.map {
                    if (it.id == id) actualizado else it
                }
            } catch (e: Exception) {
                errorMessage = mensajeApi(e)
            } finally {
                cargando = false
            }
        }
    }
}
