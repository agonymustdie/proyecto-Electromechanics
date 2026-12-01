package com.example.electromechanics.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.electromechanics.ui.components.Footer
import com.example.electromechanics.ui.components.Header
import com.example.electromechanics.ui.viewmodel.AdminReportesViewModel

@Composable
fun AdminReportesScreen(
    onVolver: () -> Unit,
    viewModel: AdminReportesViewModel = viewModel()
) {
    LaunchedEffect(Unit) {
        viewModel.cargarReportes()
    }

    Scaffold(
        topBar = { Header("ELECTROMECHANICS") },
        bottomBar = { Footer() }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextButton(onClick = onVolver) {
                Text("← Volver")
            }

            Text(
                text = "Reportes de trabajadores",
                style = MaterialTheme.typography.headlineSmall
            )

            if (viewModel.cargando || viewModel.cargandoFoto) {
                CircularProgressIndicator()
            }

            viewModel.errorMessage?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error
                )
            }

            viewModel.reportes.forEach { reporte ->
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = reporte.titulo,
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text("Reporte #${reporte.id}")
                        Text("Trabajador: ${reporte.usuarioId}")
                        Text("Descripción: ${reporte.descripcion}")
                        Text("Fecha: ${reporte.fechaCreacion}")
                        Text("Estado: ${reporte.estado}")

                        val imagenUrl = reporte.imagenUrl

                        if (!imagenUrl.isNullOrBlank()) {
                            if (viewModel.fotoReporteId == reporte.id) {
                                viewModel.fotoServidor?.let { foto ->
                                    Image(
                                        bitmap = foto.asImageBitmap(),
                                        contentDescription = "Fotografía del reporte",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(220.dp),
                                        contentScale = ContentScale.Fit
                                    )
                                }

                                TextButton(
                                    onClick = {
                                        viewModel.cerrarFoto()
                                    }
                                ) {
                                    Text("Ocultar fotografía")
                                }
                            } else {
                                Button(
                                    enabled = !viewModel.cargandoFoto,
                                    onClick = {
                                        viewModel.verFoto(
                                            reporte.id,
                                            imagenUrl
                                        )
                                    }
                                ) {
                                    Text("Ver fotografía")
                                }
                            }
                        } else {
                            Text("Sin fotografía adjunta")
                        }
                    }
                }
            }

            if (viewModel.reportes.isEmpty() &&
                !viewModel.cargando &&
                viewModel.errorMessage == null
            ) {
                Text("No hay reportes registrados.")
            }

            Button(
                enabled = !viewModel.cargando,
                onClick = {
                    viewModel.cargarReportes()
                }
            ) {
                Text("Actualizar")
            }
        }
    }
}
