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
class RegisterViewModelTest {

    private lateinit var viewModel: RegisterViewmodel
    private val context = mockk<Context>()
    private val dispatcher = StandardTestDispatcher()
    private val api = mockk<UsuarioApi>()

    @Before
    fun configurar() {
        Dispatchers.setMain(dispatcher)

        mockkObject(ApiClient)
        every { ApiClient.usuarios } returns api

        viewModel = RegisterViewmodel()
    }

    @After
    fun limpiar() {
        unmockkObject(ApiClient)
        Dispatchers.resetMain()
    }

    private fun completarFormulario() {
        viewModel.onRutChanged("12.345.678-5")
        viewModel.onPasswordChanged("123456")
        viewModel.onConfirmPasswordChanged("123456")
    }

    private fun crearUsuario(): UsuarioDto {
        return UsuarioDto(
            id = "1",
            rut = "123456785",
            nombre = null,
            correo = null,
            rol = "TRABAJADOR"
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
    fun actualizarConfirmacionPassword() {
        viewModel.onConfirmPasswordChanged("123456")

        assertEquals(
            "123456",
            viewModel.uiState.confirmPassword
        )
    }

    @Test
    fun registroConCamposVacios() {
        viewModel.onRegisterClick(context) {
            fail("No debería registrarse")
        }

        assertEquals(
            "Por favor completa todos los campos.",
            viewModel.uiState.errorMessage
        )

        assertFalse(viewModel.cargando)
    }

    @Test
    fun registroSinPassword() {
        viewModel.onRutChanged("12.345.678-5")
        viewModel.onConfirmPasswordChanged("123456")

        viewModel.onRegisterClick(context) {
            fail("No debería registrarse")
        }

        assertEquals(
            "Por favor completa todos los campos.",
            viewModel.uiState.errorMessage
        )
    }

    @Test
    fun registroSinConfirmacion() {
        viewModel.onRutChanged("12.345.678-5")
        viewModel.onPasswordChanged("123456")

        viewModel.onRegisterClick(context) {
            fail("No debería registrarse")
        }

        assertEquals(
            "Por favor completa todos los campos.",
            viewModel.uiState.errorMessage
        )
    }

    @Test
    fun registroConRutInvalido() {
        viewModel.onRutChanged("12.345.678-9")
        viewModel.onPasswordChanged("123456")
        viewModel.onConfirmPasswordChanged("123456")

        viewModel.onRegisterClick(context) {
            fail("No debería registrarse")
        }

        assertEquals(
            "El RUT ingresado no es válido.",
            viewModel.uiState.errorMessage
        )

        assertFalse(viewModel.cargando)
    }

    @Test
    fun registroConPasswordsDistintas() {
        viewModel.onRutChanged("12.345.678-5")
        viewModel.onPasswordChanged("123456")
        viewModel.onConfirmPasswordChanged("654321")

        viewModel.onRegisterClick(context) {
            fail("No debería registrarse")
        }

        assertEquals(
            "Las contraseñas no coinciden.",
            viewModel.uiState.errorMessage
        )

        assertFalse(viewModel.cargando)
    }

    @Test
    fun limpiarErrorAlCambiarRut() {
        viewModel.onRegisterClick(context) {}

        viewModel.onRutChanged("12.345.678-5")

        assertNull(viewModel.uiState.errorMessage)
    }

    @Test
    fun limpiarErrorAlCambiarPassword() {
        viewModel.onRegisterClick(context) {}

        viewModel.onPasswordChanged("123456")

        assertNull(viewModel.uiState.errorMessage)
    }

    @Test
    fun limpiarErrorAlCambiarConfirmacion() {
        viewModel.onRegisterClick(context) {}

        viewModel.onConfirmPasswordChanged("123456")

        assertNull(viewModel.uiState.errorMessage)
    }

    @Test
    fun registroExitoso() = runTest(dispatcher) {
        completarFormulario()

        coEvery {
            api.registrar(any())
        } returns crearUsuario()

        var registroExitoso = false

        viewModel.onRegisterClick(context) {
            registroExitoso = true
        }

        assertTrue(viewModel.cargando)

        advanceUntilIdle()

        assertTrue(registroExitoso)
        assertNull(viewModel.uiState.errorMessage)
        assertFalse(viewModel.cargando)

        coVerify(exactly = 1) {
            api.registrar(
                CredencialesRequest(
                    "123456785",
                    "123456"
                )
            )
        }
    }

    @Test
    fun errorAlRegistrarUsuario() = runTest(dispatcher) {
        completarFormulario()

        coEvery {
            api.registrar(any())
        } throws Exception("El RUT ya está registrado.")

        viewModel.onRegisterClick(context) {
            fail("No debería registrarse")
        }

        advanceUntilIdle()

        assertEquals(
            "El RUT ya está registrado.",
            viewModel.uiState.errorMessage
        )

        assertFalse(viewModel.cargando)
    }

    @Test
    fun evitarRegistroDuplicado() = runTest(dispatcher) {
        completarFormulario()

        coEvery {
            api.registrar(any())
        } returns crearUsuario()

        var registrosExitosos = 0

        viewModel.onRegisterClick(context) {
            registrosExitosos++
        }

        viewModel.onRegisterClick(context) {
            registrosExitosos++
        }

        advanceUntilIdle()

        coVerify(exactly = 1) {
            api.registrar(any())
        }

        assertEquals(1, registrosExitosos)
        assertFalse(viewModel.cargando)
    }
}