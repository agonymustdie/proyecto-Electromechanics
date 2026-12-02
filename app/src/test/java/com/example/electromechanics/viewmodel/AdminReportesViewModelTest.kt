package com.example.electromechanics.ui.viewmodel

import com.example.electromechanics.data.remote.ApiClient
import com.example.electromechanics.data.remote.ReporteApi
import com.example.electromechanics.data.remote.ReporteDto
import com.example.electromechanics.data.remote.EstadoReporteRequest
import com.example.electromechanics.data.remote.SessionManager
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AdminReportesViewModelTest {

    private lateinit var viewModel: AdminReportesViewModel
    private val dispatcher = StandardTestDispatcher()
    private val api = mockk<ReporteApi>()

    @Before
    fun configurar() {
        Dispatchers.setMain(dispatcher)

        mockkObject(ApiClient)
        mockkObject(SessionManager)

        every { ApiClient.reportes } returns api
        every { SessionManager.esSupervisor } returns true

        viewModel = AdminReportesViewModel()
    }

    @After
    fun limpiar() {
        unmockkObject(ApiClient)
        unmockkObject(SessionManager)
        Dispatchers.resetMain()
    }

    private fun crearReporte(
        id: Long,
        estado: String
    ): ReporteDto {
        return ReporteDto(
            id = id,
            usuarioId = "1",
            titulo = "Reporte de prueba",
            descripcion = "Descripción de prueba",
            imagenUrl = null,
            estado = estado,
            fechaCreacion = "2026-12-01"
        )
    }

    @Test
    fun estadoInicial() {
        assertTrue(viewModel.reportes.isEmpty())
        assertFalse(viewModel.cargando)
        assertFalse(viewModel.cargandoFoto)
        assertNull(viewModel.errorMessage)
        assertNull(viewModel.fotoServidor)
        assertNull(viewModel.fotoReporteId)
    }

    @Test
    fun cargarReportesCorrectamente() = runTest(dispatcher) {
        val reporte = crearReporte(1, "PENDIENTE")

        coEvery { api.todos() } returns listOf(reporte)

        viewModel.cargarReportes()
        advanceUntilIdle()

        assertEquals(listOf(reporte), viewModel.reportes)
        assertFalse(viewModel.cargando)
        assertNull(viewModel.errorMessage)
    }

    @Test
    fun errorAlCargarReportes() = runTest(dispatcher) {
        coEvery {
            api.todos()
        } throws Exception("Error del servidor")

        viewModel.cargarReportes()
        advanceUntilIdle()

        assertEquals(
            "Error del servidor",
            viewModel.errorMessage
        )
        assertFalse(viewModel.cargando)
    }

    @Test
    fun evitarCargaDuplicada() = runTest(dispatcher) {
        coEvery { api.todos() } returns emptyList()

        viewModel.cargarReportes()
        viewModel.cargarReportes()

        advanceUntilIdle()

        coVerify(exactly = 1) { api.todos() }
        assertFalse(viewModel.cargando)
    }

    @Test
    fun cambiarEstadoCorrectamente() = runTest(dispatcher) {
        val reporte = crearReporte(1, "PENDIENTE")
        val segundo = crearReporte(2, "PENDIENTE")
        val actualizado = crearReporte(1, "EN_PROCESO")

        coEvery {
            api.todos()
        } returns listOf(reporte, segundo)

        coEvery {
            api.cambiarEstado(
                1,
                EstadoReporteRequest("EN_PROCESO")
            )
        } returns actualizado

        viewModel.cargarReportes()
        advanceUntilIdle()

        viewModel.cambiarEstado(1, "EN_PROCESO")
        advanceUntilIdle()

        assertEquals(
            listOf(actualizado, segundo),
            viewModel.reportes
        )

        assertFalse(viewModel.cargando)
        assertNull(viewModel.errorMessage)
    }

    @Test
    fun trabajadorNoPuedeCambiarEstado() = runTest(dispatcher) {
        every { SessionManager.esSupervisor } returns false

        viewModel.cambiarEstado(1, "RESUELTO")
        advanceUntilIdle()

        coVerify(exactly = 0) {
            api.cambiarEstado(any(), any())
        }

        assertFalse(viewModel.cargando)
    }

    @Test
    fun errorAlCambiarEstado() = runTest(dispatcher) {
        coEvery {
            api.cambiarEstado(any(), any())
        } throws Exception("No se pudo actualizar")

        viewModel.cambiarEstado(1, "RESUELTO")
        advanceUntilIdle()

        assertEquals(
            "No se pudo actualizar",
            viewModel.errorMessage
        )

        assertFalse(viewModel.cargando)
    }

    @Test
    fun rutaImagenInvalida() {
        viewModel.verFoto(1, "imagen-invalida.png")

        assertEquals(
            "La ruta de la imagen no es válida.",
            viewModel.errorMessage
        )

        assertFalse(viewModel.cargandoFoto)
        assertNull(viewModel.fotoServidor)
    }

    @Test
    fun cerrarFoto() {
        viewModel.cerrarFoto()

        assertNull(viewModel.fotoServidor)
        assertNull(viewModel.fotoReporteId)
    }
}