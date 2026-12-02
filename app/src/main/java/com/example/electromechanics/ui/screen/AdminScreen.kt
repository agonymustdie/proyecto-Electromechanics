package com.example.electromechanics.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AdminScreen(
    onEmpleadosClick: () -> Unit,
    onJornadasClick: () -> Unit,
    onReportesClick: () -> Unit,
    onCerrarSesion: () -> Unit,
    onPerfil: () -> Unit
) {
    Scaffold(
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.primary
            ) {
                Text(
                    text = "Panel de administrador",
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                )
            }
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Bienvenido, administrador",
                style = MaterialTheme.typography.headlineSmall
            )

            Text(
                text = "Selecciona una opción para continuar",
                style = MaterialTheme.typography.bodyMedium
            )

            AdminOption(
                titulo = "Empleados",
                descripcion = "Consultar usuarios registrados",
                onClick = onEmpleadosClick
            )

            AdminOption(
                titulo = "Jornadas",
                descripcion = "Revisar jornadas de trabajo",
                onClick = onJornadasClick
            )

            AdminOption(
                titulo = "Reportes",
                descripcion = "Consultar reportes registrados",
                onClick = onReportesClick
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = onPerfil,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Mi perfil")
            }

            OutlinedButton(
                onClick = onCerrarSesion,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cerrar sesión")
            }
        }
    }
}

@Composable
fun AdminOption(
    titulo: String,
    descripcion: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = descripcion,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}