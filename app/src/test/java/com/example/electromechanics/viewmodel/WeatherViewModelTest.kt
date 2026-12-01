package com.example.electromechanics.ui.viewmodel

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
class WeatherViewModelTest {

    private lateinit var viewModel: WeatherViewModel
    private val dispatcher = StandardTestDispatcher()
    private val api = mockk<WeatherApi>()

    @Before
    fun configurar() {
        Dispatchers.setMain(dispatcher)

        mockkObject(WeatherClient)
        every { WeatherClient.api } returns api

        viewModel = WeatherViewModel()
    }

    @After
    fun limpiar() {
        unmockkObject(WeatherClient)
        Dispatchers.resetMain()
    }

    @Test
    fun estadoInicial() {
        assertNull(viewModel.clima)
        assertNull(viewModel.errorMessage)
        assertFalse(viewModel.cargando)
    }

    @Test
    fun climaDespejado() {
        assertEquals("Despejado", viewModel.descripcionClima(0))
    }

    @Test
    fun climaParcialmenteNublado() {
        listOf(1, 2).forEach { codigo ->
            assertEquals(
                "Parcialmente nublado",
                viewModel.descripcionClima(codigo)
            )
        }
    }

    @Test
    fun climaNublado() {
        assertEquals("Nublado", viewModel.descripcionClima(3))
    }

    @Test
    fun climaNiebla() {
        listOf(45, 48).forEach { codigo ->
            assertEquals("Niebla", viewModel.descripcionClima(codigo))
        }
    }

    @Test
    fun climaLlovizna() {
        listOf(51, 53, 55, 56, 57).forEach { codigo ->
            assertEquals("Llovizna", viewModel.descripcionClima(codigo))
        }
    }

    @Test
    fun climaLluvia() {
        listOf(61, 63, 65, 66, 67).forEach { codigo ->
            assertEquals("Lluvia", viewModel.descripcionClima(codigo))
        }
    }

    @Test
    fun climaNieve() {
        listOf(71, 73, 75, 77, 85, 86).forEach { codigo ->
            assertEquals("Nieve", viewModel.descripcionClima(codigo))
        }
    }

    @Test
    fun climaChubascos() {
        listOf(80, 81, 82).forEach { codigo ->
            assertEquals("Chubascos", viewModel.descripcionClima(codigo))
        }
    }

    @Test
    fun climaTormenta() {
        listOf(95, 96, 99).forEach { codigo ->
            assertEquals("Tormenta", viewModel.descripcionClima(codigo))
        }
    }

    @Test
    fun codigoDesconocido() {
        assertEquals("No disponible", viewModel.descripcionClima(999))
    }

    @Test
    fun codigoNegativo() {
        assertEquals("No disponible", viewModel.descripcionClima(-1))
    }

    @Test
    fun cargarClimaCorrectamente() = runTest(dispatcher) {
        val clima = mockk<CurrentWeather>()
        val respuesta = mockk<WeatherResponse>()

        every { respuesta.current } returns clima

        coEvery {
            api.obtenerClima(any(), any(), any())
        } returns respuesta

        viewModel.cargarClima()
        advanceUntilIdle()

        assertEquals(clima, viewModel.clima)
        assertNull(viewModel.errorMessage)
        assertFalse(viewModel.cargando)
    }

    @Test
    fun errorAlCargarClima() = runTest(dispatcher) {
        coEvery {
            api.obtenerClima(any(), any(), any())
        } throws Exception("Error de conexión")

        viewModel.cargarClima()
        advanceUntilIdle()

        assertEquals(
            "No se pudo obtener el clima",
            viewModel.errorMessage
        )

        assertNull(viewModel.clima)
        assertFalse(viewModel.cargando)
    }

    @Test
    fun evitarCargaDuplicada() = runTest(dispatcher) {
        val clima = mockk<CurrentWeather>()
        val respuesta = mockk<WeatherResponse>()

        every { respuesta.current } returns clima

        coEvery {
            api.obtenerClima(any(), any(), any())
        } coAnswers {
            kotlinx.coroutines.delay(1000)
            respuesta
        }

        viewModel.cargarClima()
        runCurrent()

        assertTrue(viewModel.cargando)

        viewModel.cargarClima()
        advanceUntilIdle()

        coVerify(exactly = 1) {
            api.obtenerClima(any(), any(), any())
        }

        assertFalse(viewModel.cargando)
    }
}