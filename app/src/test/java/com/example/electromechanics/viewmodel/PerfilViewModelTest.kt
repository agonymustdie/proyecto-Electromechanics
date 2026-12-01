package com.example.electromechanics

import com.example.electromechanics.data.remote.LoginResponseDto
import com.example.electromechanics.data.remote.SessionManager
import com.example.electromechanics.data.remote.UsuarioDto
import com.example.electromechanics.ui.viewmodel.PerfilViewModel
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class PerfilViewModelTest {

    private lateinit var viewModel: PerfilViewModel

    @Before
    fun setup() {
        SessionManager.iniciarSesion(
            LoginResponseDto(
                token = "token-prueba",
                usuario = UsuarioDto(
                    id = "1",
                    rut = "123456785",
                    nombre = "Usuario Prueba",
                    correo = "usuario@example.com",
                    rol = "TRABAJADOR"
                )
            )
        )

        viewModel = PerfilViewModel()
    }

    @After
    fun tearDown() {
        SessionManager.cerrarSesion()
    }

    @Test
    fun cargarDatosIniciales() {
        assertEquals("123456785", viewModel.rut)
        assertEquals("TRABAJADOR", viewModel.rol)
        assertEquals("Usuario Prueba", viewModel.nombre)
        assertEquals("usuario@example.com", viewModel.correo)
    }

    @Test
    fun actualizarNombre() {
        viewModel.onNombreChanged("Nuevo Nombre")

        assertEquals("Nuevo Nombre", viewModel.nombre)
    }

    @Test
    fun actualizarCorreo() {
        viewModel.onCorreoChanged("nuevo@example.com")

        assertEquals("nuevo@example.com", viewModel.correo)
    }

    @Test
    fun validarNombreVacio() {
        viewModel.onNombreChanged("")

        assertFalse(viewModel.validarFormulario())
        assertEquals("Ingrese su nombre", viewModel.nombreError)
    }

    @Test
    fun validarNombreCorto() {
        viewModel.onNombreChanged("A")

        assertFalse(viewModel.validarFormulario())
        assertEquals(
            "El nombre es demasiado corto",
            viewModel.nombreError
        )
    }

    @Test
    fun validarCorreoVacio() {
        viewModel.onCorreoChanged("")

        assertFalse(viewModel.validarFormulario())
        assertEquals("Ingrese su correo", viewModel.correoError)
    }

    @Test
    fun validarCorreoInvalido() {
        viewModel.onCorreoChanged("correo-invalido")

        assertFalse(viewModel.validarFormulario())
        assertEquals(
            "Ingrese un correo válido",
            viewModel.correoError
        )
    }

    @Test
    fun validarFormularioCorrecto() {
        assertTrue(viewModel.validarFormulario())
        assertNull(viewModel.nombreError)
        assertNull(viewModel.correoError)
    }

    @Test
    fun limpiarErrorNombre() {
        viewModel.onNombreChanged("")
        viewModel.validarFormulario()

        viewModel.onNombreChanged("Usuario Prueba")

        assertNull(viewModel.nombreError)
    }

    @Test
    fun limpiarErrorCorreo() {
        viewModel.onCorreoChanged("")
        viewModel.validarFormulario()

        viewModel.onCorreoChanged("usuario@example.com")

        assertNull(viewModel.correoError)
    }

    @Test
    fun cargarPerfilSinSesion() {
        SessionManager.cerrarSesion()

        val perfil = PerfilViewModel()

        assertEquals("", perfil.rut)
        assertEquals("", perfil.rol)
        assertEquals("", perfil.nombre)
        assertEquals("", perfil.correo)
    }

    @Test
    fun actualizarPerfilEnSesion() {
        SessionManager.actualizarPerfil(
            "Nuevo Nombre",
            "nuevo@example.com"
        )

        val perfil = PerfilViewModel()

        assertEquals("Nuevo Nombre", perfil.nombre)
        assertEquals("nuevo@example.com", perfil.correo)
        assertEquals("123456785", perfil.rut)
        assertEquals("TRABAJADOR", perfil.rol)
    }
}