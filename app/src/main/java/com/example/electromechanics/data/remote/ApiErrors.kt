package com.example.electromechanics.data.remote

import java.io.IOException
import retrofit2.HttpException

fun mensajeApi(error: Exception): String = when (error) {
    is HttpException -> when (error.code()) {
        400 -> "Datos incorrectos. Revisa los campos."
        401 -> "Credenciales incorrectas o sesión vencida."
        403 -> "Tu usuario no tiene permiso para realizar esta acción."
        404 -> "No se encontró el recurso solicitado."
        409 -> "El RUT ya está registrado."
        else -> "El servidor respondió con error ${error.code()}."
    }
    is IOException -> "No se pudo conectar con el servidor. Revisa Docker y la dirección IP."
    else -> error.message ?: "Ocurrió un error inesperado."
}
