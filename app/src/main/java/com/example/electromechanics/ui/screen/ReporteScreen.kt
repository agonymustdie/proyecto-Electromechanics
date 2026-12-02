package com.example.electromechanics.ui.screen

import android.content.ActivityNotFoundException
import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.electromechanics.data.remote.SessionManager
import com.example.electromechanics.ui.components.Footer
import com.example.electromechanics.ui.components.Header
import com.example.electromechanics.ui.viewmodel.ReporteViewModel

@Composable
fun ReporteScreen(
    onVolver: () -> Unit,
    viewModel: ReporteViewModel = viewModel()
) {
    val context = LocalContext.current
    val supervisor = SessionManager.esSupervisor

    var fotoBitmap by remember {
        mutableStateOf<Bitmap?>(null)
    }

    LaunchedEffect(Unit) {
        viewModel.cargar()
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            fotoBitmap = bitmap
        }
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
                if (supervisor) {
                    "Reportes de trabajadores"
                } else {
                    "Subir reporte"
                },
                style = MaterialTheme.typography.headlineSmall
            )

            if (!supervisor) {

                Card(
                    onClick = {
                        try {
                            cameraLauncher.launch(null)
                        } catch (e: ActivityNotFoundException) {
                            Toast.makeText(
                                context,
                                "No se encontró una cámara",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                ) {
                    fotoBitmap?.let { foto ->
                        Image(
                            bitmap = foto.asImageBitmap(),
                            contentDescription = "Foto del reporte",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } ?: Text(
                        "Toca para tomar una foto",
                        modifier = Modifier.padding(16.dp)
                    )
                }

                Text(
                    "Si tomas una foto, se enviará junto con el reporte.",
                    style = MaterialTheme.typography.bodySmall
                )

                OutlinedTextField(
                    value = viewModel.titulo,
                    onValueChange = viewModel::onTituloChanged,
                    label = { Text("Título del reporte") },
                    isError = viewModel.tituloError.isNotEmpty(),
                    supportingText = {
                        if (viewModel.tituloError.isNotEmpty()) {
                            Text(viewModel.tituloError)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = viewModel.descripcion,
                    onValueChange = viewModel::onDescripcionChanged,
                    label = { Text("Descripción") },
                    isError = viewModel.descripcionError.isNotEmpty(),
                    supportingText = {
                        if (viewModel.descripcionError.isNotEmpty()) {
                            Text(viewModel.descripcionError)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )

                Button(
                    enabled = !viewModel.cargando &&
                            !viewModel.procesandoBorrador,
                    onClick = {
                        viewModel.enviar(fotoBitmap)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Enviar reporte al servidor")
                }

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Borrador local",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = "Guarda el contenido del reporte sin conexión a Internet.",
                            style = MaterialTheme.typography.bodySmall
                        )

                        OutlinedButton(
                            enabled = !viewModel.procesandoBorrador,
                            onClick = {
                                viewModel.guardarBorrador()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Guardar borrador")
                        }

                        OutlinedButton(
                            enabled = !viewModel.procesandoBorrador,
                            onClick = {
                                viewModel.cargarBorrador()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Recuperar borrador")
                        }

                        TextButton(
                            enabled = !viewModel.procesandoBorrador,
                            onClick = {
                                viewModel.eliminarBorrador()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Eliminar borrador",
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        if (viewModel.procesandoBorrador) {
                            CircularProgressIndicator()
                        }

                        viewModel.mensajeBorrador?.let { mensaje ->
                            Text(
                                text = mensaje,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Text(
                            text = "El borrador guarda el título y la descripción, sin fotografías.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            if (viewModel.cargando) {
                CircularProgressIndicator()
            }

            viewModel.error?.let {
                Text(
                    it,
                    color = MaterialTheme.colorScheme.error
                )
            }

            viewModel.mensaje?.let {
                Text(
                    it,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                if (supervisor) {
                    "Todos los reportes"
                } else {
                    "Mis reportes"
                },
                style = MaterialTheme.typography.titleMedium
            )

            if (
                viewModel.reportes.isEmpty() &&
                !viewModel.cargando &&
                viewModel.error == null
            ) {
                Text("No hay reportes guardados.")
            }

            viewModel.reportes
                .sortedByDescending { it.id }
                .forEach { reporte ->

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                reporte.titulo,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(reporte.descripcion)

                            Text("Estado: ${reporte.estado}")

                            reporte.imagenUrl?.let { url ->

                                Button(
                                    onClick = {
                                        viewModel.verFoto(reporte.id, url)
                                    }
                                ) {
                                    Text("Ver foto")
                                }

                                if (viewModel.fotoReporteId == reporte.id) {
                                    viewModel.fotoServidor?.let { foto ->
                                        Image(
                                            bitmap = foto.asImageBitmap(),
                                            contentDescription = "Foto guardada del reporte",
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(180.dp),
                                            contentScale = ContentScale.Fit
                                        )
                                    }
                                }
                            }

                            if (supervisor) {

                                Text("Trabajador: ${reporte.usuarioId}")

                                val siguiente = when (reporte.estado) {
                                    "PENDIENTE" -> "EN_PROCESO"
                                    "EN_PROCESO" -> "RESUELTO"
                                    else -> null
                                }

                                if (siguiente != null) {
                                    Button(
                                        enabled = !viewModel.cargando,
                                        onClick = {
                                            viewModel.cambiarEstado(
                                                reporte.id,
                                                siguiente
                                            )
                                        }
                                    ) {
                                        Text("Cambiar a $siguiente")
                                    }
                                }
                            }
                        }
                    }
                }

            Button(
                enabled = !viewModel.cargando,
                onClick = { viewModel.cargar() }
            ) {
                Text("Actualizar lista")
            }
        }
    }
}