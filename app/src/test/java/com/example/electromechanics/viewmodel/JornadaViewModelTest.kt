package com.example.electromechanics.ui.viewmodel

import com.example.electromechanics.data.remote.ApiClient
import com.example.electromechanics.data.remote.JornadaApi
import com.example.electromechanics.data.remote.JornadaDto
import com.example.electromechanics.data.remote.IniciarJornadaRequest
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
class JornadaViewModelTest {

    private lateinit var viewModel: JornadaViewModel
    private val dispatcher = StandardTestDispatcher()
    private val api = mockk<JornadaApi>()

    @Before
    fun configurar() {
        Dispatchers.setMain(dispatcher)

        mockkObject(ApiClient)
        mockkObject(SessionManager)

        every { ApiClient.jornadas } returns api
        every { SessionManager.esSupervisor } returns false

        viewModel = JornadaViewModel()
    }

    @After
    fun limpiar() {
        unmockkObject(ApiClient)
        unmockkObject(SessionManager)
        Dispatchers.resetMain()
    }

    @Test
    fun estadoInicial() {
        assertTrue(viewModel.jornadas.isEmpty())
        assertFalse(viewModel.cargando)
        assertFalse(viewModel.turnoIniciado)
        assertNull(viewModel.error)
    }

    @Test
    fun cargarJornadasTrabajador() = runTest(dispatcher) {
        val jornada = mockk<JornadaDto>()

        every { jornada.estado } returns "EN_CURSO"
        coEvery { api.mias() } returns listOf(jornada)

        viewModel.cargar()
        advanceUntilIdle()

        assertEquals(1, viewModel.jornadas.size)
        assertTrue(viewModel.turnoIniciado)
        assertFalse(viewModel.cargando)
        assertNull(viewModel.error)
    }

    @Test
    fun cargarJornadasSupervisor() = runTest(dispatcher) {
        every { SessionManager.esSupervisor } returns true
        coEvery { api.todas() } returns emptyList()

        viewModel.cargar()
        advanceUntilIdle()

        coVerify(exactly = 1) { api.todas() }
        coVerify(exactly = 0) { api.mias() }

        assertFalse(viewModel.cargando)
    }

    @Test
    fun iniciarJornada() = runTest(dispatcher) {
        val jornada = mockk<JornadaDto>()

        every { jornada.estado } returns "EN_CURSO"

        coEvery {
            api.iniciar(any())
        } returns jornada

        coEvery {
            api.mias()
        } returns listOf(jornada)

        viewModel.iniciar(-33.4489, -70.6693)
        advanceUntilIdle()

        assertTrue(viewModel.turnoIniciado)
        assertFalse(viewModel.cargando)
        assertNull(viewModel.error)

        coVerify(exactly = 1) {
            api.iniciar(
                IniciarJornadaRequest(-33.4489, -70.6693)
            )
        }
    }

    @Test
    fun finalizarJornada() = runTest(dispatcher) {
        val jornada = mockk<JornadaDto>()

        every { jornada.estado } returns "FINALIZADA"

        coEvery { api.finalizar() } returns jornada
        coEvery { api.mias() } returns listOf(jornada)

        viewModel.finalizar()
        advanceUntilIdle()

        assertFalse(viewModel.turnoIniciado)
        assertFalse(viewModel.cargando)
        assertNull(viewModel.error)

        coVerify(exactly = 1) { api.finalizar() }
    }

    @Test
    fun supervisorNoPuedeIniciarJornada() = runTest(dispatcher) {
        every { SessionManager.esSupervisor } returns true

        viewModel.iniciar(null, null)
        advanceUntilIdle()

        coVerify(exactly = 0) { api.iniciar(any()) }

        assertFalse(viewModel.cargando)
    }

    @Test
    fun supervisorNoPuedeFinalizarJornada() = runTest(dispatcher) {
        every { SessionManager.esSupervisor } returns true

        viewModel.finalizar()
        advanceUntilIdle()

        coVerify(exactly = 0) { api.finalizar() }

        assertFalse(viewModel.cargando)
    }

    @Test
    fun evitarCargaDuplicada() = runTest(dispatcher) {
        coEvery { api.mias() } returns emptyList()

        viewModel.cargar()
        viewModel.cargar()

        advanceUntilIdle()

        coVerify(exactly = 1) { api.mias() }

        assertFalse(viewModel.cargando)
    }
}