package com.example.electromechanics.ui.viewmodel

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.ByteArrayOutputStream
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.electromechanics.data.remote.ApiClient
import com.example.electromechanics.data.remote.CrearReporteRequest
import com.example.electromechanics.data.remote.EstadoReporteRequest
import com.example.electromechanics.data.remote.ReporteDto
import com.example.electromechanics.data.remote.SessionManager
import com.example.electromechanics.data.remote.mensajeApi
import kotlinx.coroutines.launch

class ReporteViewModel : ViewModel() {
    var titulo by mutableStateOf("")
        private set
    var descripcion by mutableStateOf("")
        private set
    var tituloError by mutableStateOf("")
        private set
    var descripcionError by mutableStateOf("")
        private set
    var reportes by mutableStateOf<List<ReporteDto>>(emptyList())
        private set
    var cargando by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var mensaje by mutableStateOf<String?>(null)
        private set
    var fotoServidor by mutableStateOf<Bitmap?>(null)
        private set
    var fotoReporteId by mutableStateOf<Long?>(null)
        private set

    fun onTituloChanged(nuevoTitulo: String) {
        titulo = nuevoTitulo
        tituloError = ""
    }

    fun onDescripcionChanged(nuevaDescripcion: String) {
        descripcion = nuevaDescripcion
        descripcionError = ""
    }

    fun validarReporte(): Boolean {
        tituloError = if (titulo.isBlank()) "Ingrese un título" else ""
        descripcionError = if (descripcion.isBlank()) "Ingrese una descripción" else ""
        return tituloError.isEmpty() && descripcionError.isEmpty()
    }

    fun cargar() {
        if (cargando) return
        cargando = true
        viewModelScope.launch {
            try {
                reportes = if (SessionManager.esSupervisor) ApiClient.reportes.todos() else ApiClient.reportes.mios()
                error = null
            } catch (e: Exception) {
                error = mensajeApi(e)
            } finally {
                cargando = false
            }
        }
    }

    fun enviar(foto: Bitmap?) {
        if (cargando || SessionManager.esSupervisor || !validarReporte()) return
        cargando = true
        mensaje = null
        viewModelScope.launch {
            try {
                val imagenUrl = if (foto != null) {
                    val bytes = withContext(Dispatchers.Default) {
                        ByteArrayOutputStream().use { salida ->
                            foto.compress(Bitmap.CompressFormat.JPEG, 85, salida)
                            salida.toByteArray()
                        }
                    }
                    val cuerpo = bytes.toRequestBody("image/jpeg".toMediaType())
                    val parte = MultipartBody.Part.createFormData("imagen", "reporte.jpg", cuerpo)
                    ApiClient.reportes.subirImagen(parte).imagenUrl
                } else null
                ApiClient.reportes.crear(CrearReporteRequest(titulo.trim(), descripcion.trim(), imagenUrl))
                reportes = ApiClient.reportes.mios()
                titulo = ""
                descripcion = ""
                error = null
                mensaje = "Reporte guardado en el servidor."
            } catch (e: Exception) {
                error = mensajeApi(e)
            } finally {
                cargando = false
            }
        }
    }

    fun verFoto(id: Long, imagenUrl: String) {
        val nombre = imagenUrl.substringAfterLast('/')
        if (!nombre.matches(Regex("[0-9a-fA-F-]{36}\\.jpg"))) {
            error = "La ruta de la imagen no es válida."
            return
        }
        viewModelScope.launch {
            try {
                val bytes = ApiClient.reportes.verImagen(nombre).use { it.bytes() }
                fotoServidor = withContext(Dispatchers.Default) {
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                }
                fotoReporteId = id
                error = null
            } catch (e: Exception) {
                error = mensajeApi(e)
            }
        }
    }

    fun cambiarEstado(id: Long, estado: String) {
        if (cargando || !SessionManager.esSupervisor) return
        cargando = true
        viewModelScope.launch {
            try {
                ApiClient.reportes.cambiarEstado(id, EstadoReporteRequest(estado))
                reportes = ApiClient.reportes.todos()
                error = null
            } catch (e: Exception) {
                error = mensajeApi(e)
            } finally {
                cargando = false
            }
        }
    }
}
