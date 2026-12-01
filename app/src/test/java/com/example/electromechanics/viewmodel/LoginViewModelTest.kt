package com.example.electromechanics.ui.viewmodel

import android.content.Context
import com.example.electromechanics.data.remote.*
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private lateinit var viewModel: LoginViewModel
    private val context = mockk<Context>()
    private val dispatcher = StandardTestDispatcher()
    private val api = mockk<UsuarioApi>()

    @Before
    fun configurar() {
        Dispatchers.setMain(dispatcher)

        mockkObject(ApiClient)
        every { ApiClient.usuarios } returns api

        SessionManager.cerrarSesion()

        viewModel = LoginViewModel()
    }

    @After
    fun limpiar() {
        unmockkObject(ApiClient)
        SessionManager.cerrarSesion()
        Dispatchers.resetMain()
    }

    private fun completarFormulario() {
        viewModel.onRutChanged("12.345.678-5")
        viewModel.onPasswordChanged("123456")
    }

    private fun crearRespuesta(): LoginResponseDto {
        return LoginResponseDto(
            token = "token-prueba",
            usuario = UsuarioDto(
                id = "1",
                rut = "123456785",
                nombre = "Usuario Prueba",
                correo = null,
                rol = "TRABAJADOR"
            )
        )
    }

    @Test
    fun actualizarRut() {
        viewModel.onRutChanged("12.345.678-5")

        assertEquals("12.345.678-5", viewModel.uiState.rut)
    }

    @Test
    fun actualizarPassword() {
        viewModel.onPasswordChanged("123456")

        assertEquals("123456", viewModel.uiState.password)
    }

    @Test
    fun loginConCamposVacios() {
        viewModel.onLoginClick(context) {
            fail("No debería iniciar sesión")
        }

        assertEquals(
            "Ingrese RUT y contraseña",
            viewModel.errorMessage
        )

        assertFalse(viewModel.cargando)
    }

    @Test
    fun loginSinRut() {
        viewModel.onPasswordChanged("123456")

        viewModel.onLoginClick(context) {
            fail("No debería iniciar sesión")
        }

        assertEquals(
            "Ingrese RUT y contraseña",
            viewModel.errorMessage
        )
    }

    @Test
    fun loginSinPassword() {
        viewModel.onRutChanged("12.345.678-5")

        viewModel.onLoginClick(context) {
            fail("No debería iniciar sesión")
        }

        assertEquals(
            "Ingrese RUT y contraseña",
            viewModel.errorMessage
        )
    }

    @Test
    fun loginConRutInvalido() {
        viewModel.onRutChanged("12.345.678-9")
        viewModel.onPasswordChanged("123456")

        viewModel.onLoginClick(context) {
            fail("No debería iniciar sesión")
        }

        assertEquals(
            "El RUT ingresado no es válido",
            viewModel.errorMessage
        )

        assertFalse(viewModel.cargando)
    }

    @Test
    fun limpiarErrorAlCambiarRut() {
        viewModel.onLoginClick(context) {
            fail("No debería iniciar sesión")
        }

        viewModel.onRutChanged("12.345.678-5")

        assertNull(viewModel.errorMessage)
    }

    @Test
    fun limpiarErrorAlCambiarPassword() {
        viewModel.onLoginClick(context) {
            fail("No debería iniciar sesión")
        }

        viewModel.onPasswordChanged("123456")

        assertNull(viewModel.errorMessage)
    }

    @Test
    fun loginExitoso() = runTest(dispatcher) {
        completarFormulario()

        coEvery {
            api.login(any())
        } returns crearRespuesta()

        var rolRecibido: String? = null

        viewModel.onLoginClick(context) {
            rolRecibido = it
        }

        assertTrue(viewModel.cargando)

        advanceUntilIdle()

        assertEquals("TRABAJADOR", rolRecibido)
        assertEquals("token-prueba", SessionManager.token)
        assertEquals("1", SessionManager.usuarioId)
        assertEquals("TRABAJADOR", SessionManager.rol)
        assertNull(viewModel.errorMessage)
        assertFalse(viewModel.cargando)

        coVerify(exactly = 1) {
            api.login(
                CredencialesRequest(
                    "123456785",
                    "123456"
                )
            )
        }
    }

    @Test
    fun errorAlIniciarSesion() = runTest(dispatcher) {
        completarFormulario()

        coEvery {
            api.login(any())
        } throws Exception("Credenciales incorrectas")

        viewModel.onLoginClick(context) {
            fail("No debería iniciar sesión")
        }

        advanceUntilIdle()

        assertEquals(
            "Credenciales incorrectas",
            viewModel.errorMessage
        )

        assertFalse(viewModel.cargando)
        assertNull(SessionManager.token)
    }

    @Test
    fun evitarLoginDuplicado() = runTest(dispatcher) {
        completarFormulario()

        coEvery {
            api.login(any())
        } returns crearRespuesta()

        var iniciosExitosos = 0

        viewModel.onLoginClick(context) {
            iniciosExitosos++
        }

        viewModel.onLoginClick(context) {
            iniciosExitosos++
        }

        advanceUntilIdle()

        coVerify(exactly = 1) {
            api.login(any())
        }

        assertEquals(1, iniciosExitosos)
        assertFalse(viewModel.cargando)
    }
}