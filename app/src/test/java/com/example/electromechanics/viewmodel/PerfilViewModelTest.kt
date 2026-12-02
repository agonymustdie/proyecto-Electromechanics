package com.example.electromechanics.viewmodel

import com.example.electromechanics.ui.viewmodel.PerfilViewModel

import com.example.electromechanics.data.remote.ApiClient
import com.example.electromechanics.data.remote.LoginResponseDto
import com.example.electromechanics.data.remote.SessionManager
import com.example.electromechanics.data.remote.UsuarioApi
import com.example.electromechanics.data.remote.UsuarioDto
import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PerfilViewModelTest {

    private lateinit var viewModel: PerfilViewModel
    private val dispatcher = StandardTestDispatcher()
    private val usuarioApi = mockk<UsuarioApi>()

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
        mockkObject(ApiClient)

        coEvery { ApiClient.usuarios } returns usuarioApi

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
        unmockkObject(ApiClient)
        Dispatchers.resetMain()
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

    @Test
    fun guardarCambiosExitoso() = runTest(dispatcher) {
        val dtoRespuesta = UsuarioDto(
            id = "1",
            rut = "123456785",
            nombre = "Nombre Editado",
            correo = "editado@example.com",
            rol = "TRABAJADOR"
        )
        coEvery { usuarioApi.actualizarPerfil("1", any()) } returns dtoRespuesta

        viewModel.onNombreChanged("Nombre Editado")
        viewModel.onCorreoChanged("editado@example.com")

        viewModel.guardarCambios()
        advanceUntilIdle()

        assertEquals("Perfil actualizado con éxito.", viewModel.mensaje)
        assertEquals("Nombre Editado", SessionManager.usuario?.nombre)
        assertEquals("editado@example.com", SessionManager.usuario?.correo)
    }

    @Test
    fun guardarCambiosErrorApi() = runTest(dispatcher) {
        coEvery { usuarioApi.actualizarPerfil("1", any()) } throws IOException("Error de red")

        viewModel.onNombreChanged("Nombre Editado")
        viewModel.onCorreoChanged("editado@example.com")

        viewModel.guardarCambios()
        advanceUntilIdle()

        assertEquals("No se pudo conectar con el servidor. Revisa Docker y la dirección IP.", viewModel.mensaje)
        assertEquals("Usuario Prueba", SessionManager.usuario?.nombre)
    }

    @Test
    fun guardarCambiosInvalido() {
        viewModel.onNombreChanged("")

        viewModel.guardarCambios()

        assertEquals("Ingrese su nombre", viewModel.nombreError)
    }

    @Test
    fun guardarCambiosSinSesion() {
        SessionManager.cerrarSesion()

        val perfil = PerfilViewModel()
        perfil.onNombreChanged("Juan Perez")
        perfil.onCorreoChanged("juan@example.com")
        perfil.guardarCambios()

        assertEquals("No hay una sesión activa.", perfil.mensaje)
    }
}
