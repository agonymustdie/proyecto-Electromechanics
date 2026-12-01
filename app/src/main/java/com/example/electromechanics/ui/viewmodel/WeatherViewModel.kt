package com.example.electromechanics.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.electromechanics.data.remote.CurrentWeather
import com.example.electromechanics.data.remote.WeatherClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class WeatherViewModel : ViewModel() {

    var clima by mutableStateOf<CurrentWeather?>(null)
        private set

    var cargando by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun cargarClima() {
        if (cargando) return

        viewModelScope.launch {
            cargando = true
            errorMessage = null

            try {
                clima = WeatherClient.api.obtenerClima(
                    latitud = -33.4489,
                    longitud = -70.6693
                ).current
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorMessage = "No se pudo obtener el clima"
            } finally {
                cargando = false
            }
        }
    }

    fun descripcionClima(codigo: Int): String {
        return when (codigo) {
            0 -> "Despejado"
            1, 2 -> "Parcialmente nublado"
            3 -> "Nublado"
            45, 48 -> "Niebla"
            51, 53, 55, 56, 57 -> "Llovizna"
            61, 63, 65, 66, 67 -> "Lluvia"
            71, 73, 75, 77, 85, 86 -> "Nieve"
            80, 81, 82 -> "Chubascos"
            95, 96, 99 -> "Tormenta"
            else -> "No disponible"
        }
    }
}