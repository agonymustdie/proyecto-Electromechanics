package com.example.electromechanics.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.electromechanics.ui.components.Footer
import com.example.electromechanics.ui.components.Header
import com.example.electromechanics.ui.viewmodel.AdminJornadasViewModel

@Composable
fun AdminJornadasScreen(
    onVolver: () -> Unit,
    viewModel: AdminJornadasViewModel = viewModel()
) {
    LaunchedEffect(Unit) {
        viewModel.cargarJornadas()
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
                text = "Jornadas de trabajadores",
                style = MaterialTheme.typography.headlineSmall
            )

            if (viewModel.cargando) {
                CircularProgressIndicator()
            }

            viewModel.errorMessage?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error
                )
            }

            viewModel.jornadas.forEach { jornada ->
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Jornada #${jornada.id}",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text("Trabajador: ${jornada.usuarioId}")
                        Text("Inicio: ${jornada.inicio}")
                        Text("Término: ${jornada.fin ?: "Sin finalizar"}")
                        Text("Estado: ${jornada.estado}")
                    }
                }
            }

            if (viewModel.jornadas.isEmpty() &&
                !viewModel.cargando &&
                viewModel.errorMessage == null
            ) {
                Text("No hay jornadas registradas.")
            }

            Button(
                enabled = !viewModel.cargando,
                onClick = { viewModel.cargarJornadas() }
            ) {
                Text("Actualizar")
            }
        }
    }
}
