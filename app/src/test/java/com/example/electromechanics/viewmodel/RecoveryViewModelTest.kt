package com.example.electromechanics

import com.example.electromechanics.ui.viewmodel.RecoveryViewModel
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class RecoveryViewModelTest {

    private lateinit var viewModel: RecoveryViewModel

    @Before
    fun setup() {
        viewModel = RecoveryViewModel()
    }

    @Test
    fun estadoInicial() {
        assertEquals("", viewModel.rut)
        assertNull(viewModel.rutError)
    }

    @Test
    fun actualizarRut() {
        viewModel.onRutChanged("12.345.678-5")

        assertEquals("12.345.678-5", viewModel.rut)
    }

    @Test
    fun validarRutVacio() {
        assertFalse(viewModel.validarFormulario())
        assertEquals("Ingrese su RUT", viewModel.rutError)
    }

    @Test
    fun validarRutConEspacios() {
        viewModel.onRutChanged("   ")

        assertFalse(viewModel.validarFormulario())
        assertEquals("Ingrese su RUT", viewModel.rutError)
    }

    @Test
    fun validarRutInvalido() {
        viewModel.onRutChanged("123")

        assertFalse(viewModel.validarFormulario())
        assertEquals(
            "El RUT ingresado no es válido",
            viewModel.rutError
        )
    }

    @Test
    fun validarRutCorrecto() {
        viewModel.onRutChanged("12.345.678-5")

        assertTrue(viewModel.validarFormulario())
        assertNull(viewModel.rutError)
    }

    @Test
    fun limpiarErrorAlModificarRut() {
        viewModel.validarFormulario()

        viewModel.onRutChanged("12.345.678-5")

        assertNull(viewModel.rutError)
    }

    @Test
    fun validarRutConEspaciosExternos() {
        viewModel.onRutChanged(" 12.345.678-5 ")

        assertTrue(viewModel.validarFormulario())
        assertNull(viewModel.rutError)
    }
}