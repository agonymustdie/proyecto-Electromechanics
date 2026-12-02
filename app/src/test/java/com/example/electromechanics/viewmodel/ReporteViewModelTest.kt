package com.example.electromechanics.ui.viewmodel

import android.app.Application
import com.example.electromechanics.data.database.AppDatabase
import com.example.electromechanics.data.local.dao.BorradorDao
import com.example.electromechanics.data.local.entity.BorradorEntity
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
class ReporteViewModelTest {

    private lateinit var viewModel: ReporteViewModel

    private val dispatcher = StandardTestDispatcher()
    private val application = mockk<Application>()
    private val database = mockk<AppDatabase>()
    private val dao = mockk<BorradorDao>()
    private val api = mockk<ReporteApi>()

    @Before
    fun configurar() {
        Dispatchers.setMain(dispatcher)

        mockkObject(AppDatabase.Companion)
        mockkObject(ApiClient)
        mockkObject(SessionManager)

        every {
            AppDatabase.getDatabase(application)
        } returns database

        every { database.borradorDao() } returns dao
        every { ApiClient.reportes } returns api
        every { SessionManager.usuarioId } returns "1"
        every { SessionManager.esSupervisor } returns false

        viewModel = ReporteViewModel(application)
    }

    @After
    fun limpiar() {
        unmockkObject(AppDatabase.Companion)
        unmockkObject(ApiClient)
        unmockkObject(SessionManager)

        Dispatchers.resetMain()
    }

    private fun completarFormulario() {
        viewModel.onTituloChanged("Mantención")
        viewModel.onDescripcionChanged("Revisión eléctrica")
    }

    private fun crearReporte(
        estado: String = "PENDIENTE"
    ): ReporteDto {
        return ReporteDto(
            id = 1,
            usuarioId = "1",
            titulo = "Mantención",
            descripcion = "Revisión eléctrica",
            imagenUrl = null,
            estado = estado,
            fechaCreacion = "2026-12-01"
        )
    }

    @Test
    fun actualizarTitulo() {
        viewModel.onTituloChanged("Mantención")

        assertEquals("Mantención", viewModel.titulo)
    }

    @Test
    fun actualizarDescripcion() {
        viewModel.onDescripcionChanged("Revisión eléctrica")

        assertEquals(
            "Revisión eléctrica",
            viewModel.descripcion
        )
    }

    @Test
    fun reporteValido() {
        completarFormulario()

        assertTrue(viewModel.validarReporte())
    }

    @Test
    fun reporteVacio() {
        assertFalse(viewModel.validarReporte())

        assertEquals("Ingrese un título", viewModel.tituloError)
        assertEquals(
            "Ingrese una descripción",
            viewModel.descripcionError
        )
    }

    @Test
    fun reporteSinTitulo() {
        viewModel.onDescripcionChanged("Descripción")

        assertFalse(viewModel.validarReporte())
        assertEquals("Ingrese un título", viewModel.tituloError)
    }

    @Test
    fun reporteSinDescripcion() {
        viewModel.onTituloChanged("Título")

        assertFalse(viewModel.validarReporte())

        assertEquals(
            "Ingrese una descripción",
            viewModel.descripcionError
        )
    }

    @Test
    fun reporteConEspacios() {
        viewModel.onTituloChanged("   ")
        viewModel.onDescripcionChanged("   ")

        assertFalse(viewModel.validarReporte())
    }

    @Test
    fun limpiarErrorTitulo() {
        viewModel.validarReporte()
        viewModel.onTituloChanged("Título")

        assertEquals("", viewModel.tituloError)
    }

    @Test
    fun limpiarErrorDescripcion() {
        viewModel.validarReporte()
        viewModel.onDescripcionChanged("Descripción")

        assertEquals("", viewModel.descripcionError)
    }

    @Test
    fun guardarBorradorCorrectamente() = runTest(dispatcher) {
        completarFormulario()

        coEvery {
            dao.guardarBorrador(any())
        } just Runs

        viewModel.guardarBorrador()
        advanceUntilIdle()

        coVerify(exactly = 1) {
            dao.guardarBorrador(
                BorradorEntity(
                    "1",
                    "Mantención",
                    "Revisión eléctrica"
                )
            )
        }

        assertEquals(
            "Borrador guardado en el dispositivo.",
            viewModel.mensajeBorrador
        )

        assertFalse(viewModel.procesandoBorrador)
    }

    @Test
    fun guardarBorradorVacio() {
        viewModel.guardarBorrador()

        assertEquals(
            "No hay contenido para guardar.",
            viewModel.mensajeBorrador
        )
    }

    @Test
    fun guardarBorradorSinSesion() {
        every { SessionManager.usuarioId } returns null

        viewModel.guardarBorrador()

        assertEquals(
            "Debes iniciar sesión.",
            viewModel.mensajeBorrador
        )
    }

    @Test
    fun errorAlGuardarBorrador() = runTest(dispatcher) {
        completarFormulario()

        coEvery {
            dao.guardarBorrador(any())
        } throws Exception("Error de almacenamiento")

        viewModel.guardarBorrador()
        advanceUntilIdle()

        assertEquals(
            "No se pudo guardar el borrador.",
            viewModel.mensajeBorrador
        )

        assertFalse(viewModel.procesandoBorrador)
    }

    @Test
    fun cargarBorradorCorrectamente() = runTest(dispatcher) {
        coEvery {
            dao.obtenerBorrador("1")
        } returns BorradorEntity(
            "1",
            "Título guardado",
            "Descripción guardada"
        )

        viewModel.cargarBorrador()
        advanceUntilIdle()

        assertEquals("Título guardado", viewModel.titulo)
        assertEquals(
            "Descripción guardada",
            viewModel.descripcion
        )

        assertEquals(
            "Borrador recuperado.",
            viewModel.mensajeBorrador
        )

        assertFalse(viewModel.procesandoBorrador)
    }

    @Test
    fun cargarBorradorInexistente() = runTest(dispatcher) {
        coEvery { dao.obtenerBorrador("1") } returns null

        viewModel.cargarBorrador()
        advanceUntilIdle()

        assertEquals(
            "No tienes borradores guardados.",
            viewModel.mensajeBorrador
        )
    }

    @Test
    fun errorAlCargarBorrador() = runTest(dispatcher) {
        coEvery {
            dao.obtenerBorrador("1")
        } throws Exception("Error de almacenamiento")

        viewModel.cargarBorrador()
        advanceUntilIdle()

        assertEquals(
            "No se pudo recuperar el borrador.",
            viewModel.mensajeBorrador
        )

        assertFalse(viewModel.procesandoBorrador)
    }

    @Test
    fun eliminarBorradorCorrectamente() = runTest(dispatcher) {
        coEvery { dao.eliminarBorrador("1") } just Runs

        viewModel.eliminarBorrador()
        advanceUntilIdle()

        coVerify(exactly = 1) {
            dao.eliminarBorrador("1")
        }

        assertEquals(
            "Borrador eliminado.",
            viewModel.mensajeBorrador
        )

        assertFalse(viewModel.procesandoBorrador)
    }

    @Test
    fun errorAlEliminarBorrador() = runTest(dispatcher) {
        coEvery {
            dao.eliminarBorrador("1")
        } throws Exception("Error de almacenamiento")

        viewModel.eliminarBorrador()
        advanceUntilIdle()

        assertEquals(
            "No se pudo eliminar el borrador.",
            viewModel.mensajeBorrador
        )

        assertFalse(viewModel.procesandoBorrador)
    }

    @Test
    fun cargarReportesTrabajador() = runTest(dispatcher) {
        val reporte = crearReporte()

        coEvery { api.mios() } returns listOf(reporte)

        viewModel.cargar()
        advanceUntilIdle()

        assertEquals(listOf(reporte), viewModel.reportes)
        assertFalse(viewModel.cargando)
        assertNull(viewModel.error)
    }

    @Test
    fun cargarReportesSupervisor() = runTest(dispatcher) {
        every { SessionManager.esSupervisor } returns true

        val reporte = crearReporte()

        coEvery { api.todos() } returns listOf(reporte)

        viewModel.cargar()
        advanceUntilIdle()

        assertEquals(listOf(reporte), viewModel.reportes)

        coVerify(exactly = 1) { api.todos() }
        coVerify(exactly = 0) { api.mios() }
    }

    @Test
    fun errorAlCargarReportes() = runTest(dispatcher) {
        coEvery {
            api.mios()
        } throws Exception("Error del servidor")

        viewModel.cargar()
        advanceUntilIdle()

        assertEquals("Error del servidor", viewModel.error)
        assertFalse(viewModel.cargando)
    }

    @Test
    fun enviarReporteCorrectamente() = runTest(dispatcher) {
        completarFormulario()

        val reporte = crearReporte()

        coEvery { api.crear(any()) } returns reporte
        coEvery { api.mios() } returns listOf(reporte)

        viewModel.enviar(null)
        advanceUntilIdle()

        coVerify(exactly = 1) {
            api.crear(
                CrearReporteRequest(
                    "Mantención",
                    "Revisión eléctrica",
                    null
                )
            )
        }

        assertEquals("", viewModel.titulo)
        assertEquals("", viewModel.descripcion)
        assertEquals(listOf(reporte), viewModel.reportes)

        assertEquals(
            "Reporte guardado en el servidor.",
            viewModel.mensaje
        )

        assertFalse(viewModel.cargando)
        assertNull(viewModel.error)
    }

    @Test
    fun errorAlEnviarReporte() = runTest(dispatcher) {
        completarFormulario()

        coEvery {
            api.crear(any())
        } throws Exception("Error del servidor")

        viewModel.enviar(null)
        advanceUntilIdle()

        assertEquals("Error del servidor", viewModel.error)
        assertEquals("Mantención", viewModel.titulo)
        assertFalse(viewModel.cargando)
    }

    @Test
    fun errorAlActualizarListado() = runTest(dispatcher) {
        completarFormulario()

        coEvery { api.crear(any()) } returns crearReporte()

        coEvery {
            api.mios()
        } throws Exception("Error del servidor")

        viewModel.enviar(null)
        advanceUntilIdle()

        assertEquals(
            "Reporte enviado, pero no se pudo actualizar el listado.",
            viewModel.error
        )

        assertEquals(
            "Reporte guardado en el servidor.",
            viewModel.mensaje
        )

        assertFalse(viewModel.cargando)
    }

    @Test
    fun cambiarEstadoReporte() = runTest(dispatcher) {
        every { SessionManager.esSupervisor } returns true

        val actualizado = crearReporte("RESUELTO")

        coEvery {
            api.cambiarEstado(
                1,
                EstadoReporteRequest("RESUELTO")
            )
        } returns actualizado

        coEvery { api.todos() } returns listOf(actualizado)

        viewModel.cambiarEstado(1, "RESUELTO")
        advanceUntilIdle()

        assertEquals(listOf(actualizado), viewModel.reportes)
        assertFalse(viewModel.cargando)
        assertNull(viewModel.error)
    }

    @Test
    fun trabajadorNoPuedeCambiarEstado() = runTest(dispatcher) {
        viewModel.cambiarEstado(1, "RESUELTO")
        advanceUntilIdle()

        coVerify(exactly = 0) {
            api.cambiarEstado(any(), any())
        }

        assertFalse(viewModel.cargando)
    }

    @Test
    fun rutaImagenInvalida() {
        viewModel.verFoto(1, "imagen.png")

        assertEquals(
            "La ruta de la imagen no es válida.",
            viewModel.error
        )
    }
}