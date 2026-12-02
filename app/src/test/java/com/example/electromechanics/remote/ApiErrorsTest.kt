package com.example.electromechanics.data.remote

import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import java.io.IOException

class ApiErrorsTest {

    private fun errorHttp(codigo: Int): HttpException {
        val error = mockk<HttpException>()
        every { error.code() } returns codigo
        return error
    }

    @Test
    fun error400() {
        assertEquals(
            "Datos incorrectos. Revisa los campos.",
            mensajeApi(errorHttp(400))
        )
    }

    @Test
    fun error401() {
        assertEquals(
            "Credenciales incorrectas o sesión vencida.",
            mensajeApi(errorHttp(401))
        )
    }

    @Test
    fun error403() {
        assertEquals(
            "Tu usuario no tiene permiso para realizar esta acción.",
            mensajeApi(errorHttp(403))
        )
    }

    @Test
    fun error404() {
        assertEquals(
            "No se encontró el recurso solicitado.",
            mensajeApi(errorHttp(404))
        )
    }

    @Test
    fun error409() {
        assertEquals(
            "El RUT ya está registrado.",
            mensajeApi(errorHttp(409))
        )
    }

    @Test
    fun error500() {
        assertEquals(
            "El servidor respondió con error 500.",
            mensajeApi(errorHttp(500))
        )
    }

    @Test
    fun errorConexion() {
        assertEquals(
            "No se pudo conectar con el servidor. Revisa Docker y la dirección IP.",
            mensajeApi(IOException())
        )
    }

    @Test
    fun errorConMensaje() {
        assertEquals(
            "Error de prueba",
            mensajeApi(Exception("Error de prueba"))
        )
    }

    @Test
    fun errorSinMensaje() {
        assertEquals(
            "Ocurrió un error inesperado.",
            mensajeApi(Exception())
        )
    }
}