package com.example.electromechanics.data.remote

import org.junit.Assert.*
import org.junit.Before
import org.junit.After
import org.junit.Test

class SessionManagerTest {

    @Before
    fun configurar() {
        SessionManager.cerrarSesion()
    }

    @After
    fun limpiar() {
        SessionManager.cerrarSesion()
    }

    private fun crearRespuesta(rol: String): LoginResponseDto {
        return LoginResponseDto(
            token = "token-prueba",
            usuario = UsuarioDto(
                id = "1",
                rut = "123456785",
                nombre = "Usuario Prueba",
                correo = "prueba@correo.cl",
                rol = rol
            )
        )
    }

    @Test
    fun estadoInicial() {
        assertNull(SessionManager.token)
        assertNull(SessionManager.rol)
        assertNull(SessionManager.usuarioId)
        assertFalse(SessionManager.esSupervisor)
    }

    @Test
    fun guardarToken() {
        SessionManager.iniciarSesion(crearRespuesta("TRABAJADOR"))

        assertEquals("token-prueba", SessionManager.token)
    }

    @Test
    fun guardarRol() {
        SessionManager.iniciarSesion(crearRespuesta("TRABAJADOR"))

        assertEquals("TRABAJADOR", SessionManager.rol)
    }

    @Test
    fun guardarUsuarioId() {
        SessionManager.iniciarSesion(crearRespuesta("TRABAJADOR"))

        assertEquals("1", SessionManager.usuarioId)
    }

    @Test
    fun identificarSupervisor() {
        SessionManager.iniciarSesion(crearRespuesta("SUPERVISOR"))

        assertTrue(SessionManager.esSupervisor)
    }

    @Test
    fun identificarTrabajador() {
        SessionManager.iniciarSesion(crearRespuesta("TRABAJADOR"))

        assertFalse(SessionManager.esSupervisor)
    }

    @Test
    fun cerrarSesion() {
        SessionManager.iniciarSesion(crearRespuesta("SUPERVISOR"))
        SessionManager.cerrarSesion()

        assertNull(SessionManager.token)
        assertNull(SessionManager.rol)
        assertNull(SessionManager.usuarioId)
        assertFalse(SessionManager.esSupervisor)
    }

    @Test
    fun reemplazarSesion() {
        SessionManager.iniciarSesion(crearRespuesta("SUPERVISOR"))

        val nuevaRespuesta = LoginResponseDto(
            token = "nuevo-token",
            usuario = UsuarioDto(
                id = "2",
                rut = "123456705",
                nombre = null,
                correo = null,
                rol = "TRABAJADOR"
            )
        )

        SessionManager.iniciarSesion(nuevaRespuesta)

        assertEquals("nuevo-token", SessionManager.token)
        assertEquals("2", SessionManager.usuarioId)
        assertEquals("TRABAJADOR", SessionManager.rol)
        assertFalse(SessionManager.esSupervisor)
    }
}