package com.example.electromechanics.ui.viewmodel

import com.example.electromechanics.data.remote.ApiClient
import com.example.electromechanics.data.remote.JornadaApi
import com.example.electromechanics.data.remote.JornadaDto
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AdminJornadasViewModelTest {

    private lateinit var viewModel: AdminJornadasViewModel
    private val dispatcher = StandardTestDispatcher()
    private val api = mockk<JornadaApi>()

    @Before
    fun configurar() {
        Dispatchers.setMain(dispatcher)
        mockkObject(ApiClient)

        every { ApiClient.jornadas } returns api

        viewModel = AdminJornadasViewModel()
    }

    @After
    fun limpiar() {
        unmockkObject(ApiClient)
        Dispatchers.resetMain()
    }

    @Test
    fun estadoInicial() {
        assertTrue(viewModel.jornadas.isEmpty())
        assertFalse(viewModel.cargando)
        assertNull(viewModel.errorMessage)
    }

    @Test
    fun cargarJornadasCorrectamente() = runTest(dispatcher) {
        val jornada = mockk<JornadaDto>()

        coEvery { api.todas() } returns listOf(jornada)

        viewModel.cargarJornadas()

        assertTrue(viewModel.cargando)

        advanceUntilIdle()

        assertEquals(1, viewModel.jornadas.size)
        assertFalse(viewModel.cargando)
        assertNull(viewModel.errorMessage)
    }

    @Test
    fun errorAlCargarJornadas() = runTest(dispatcher) {
        coEvery {
            api.todas()
        } throws Exception("Error del servidor")

        viewModel.cargarJornadas()
        advanceUntilIdle()

        assertEquals(
            "Error del servidor",
            viewModel.errorMessage
        )

        assertFalse(viewModel.cargando)
        assertTrue(viewModel.jornadas.isEmpty())
    }

    @Test
    fun evitarCargaDuplicada() = runTest(dispatcher) {
        coEvery { api.todas() } returns emptyList()

        viewModel.cargarJornadas()
        viewModel.cargarJornadas()

        advanceUntilIdle()

        coVerify(exactly = 1) { api.todas() }

        assertFalse(viewModel.cargando)
    }
}