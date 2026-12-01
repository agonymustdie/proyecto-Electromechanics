package com.example.electromechanics.ui.screen

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.electromechanics.data.remote.SessionManager
import com.example.electromechanics.ui.components.Footer
import com.example.electromechanics.ui.components.Header
import com.example.electromechanics.ui.viewmodel.JornadaViewModel
import com.google.android.gms.location.LocationServices

@Composable
fun JornadaScreen(
    onVolver: () -> Unit,
    viewModel: JornadaViewModel = viewModel()
) {
    val context = LocalContext.current
    val locationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    val supervisor = SessionManager.esSupervisor

    LaunchedEffect(Unit) { viewModel.cargar() }

    @SuppressLint("MissingPermission")
    fun iniciarConUbicacion() {
        locationClient.lastLocation
            .addOnSuccessListener { location ->
                viewModel.iniciar(location?.latitude, location?.longitude)
            }
            .addOnFailureListener { viewModel.iniciar(null, null) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) iniciarConUbicacion() else viewModel.iniciar(null, null)
    }

    fun iniciarTurno() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
            == PackageManager.PERMISSION_GRANTED
        ) {
            iniciarConUbicacion()
        } else {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    Scaffold(
        topBar = { Header("ELECTROMECHANICS") },
        bottomBar = { Footer() }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding)
                .verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TextButton(onClick = onVolver) { Text("← Volver") }
            Text(
                if (supervisor) "Jornadas de los trabajadores" else "Mi jornada laboral",
                style = MaterialTheme.typography.headlineSmall
            )
            if (viewModel.cargando) CircularProgressIndicator()
            viewModel.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            if (!supervisor) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Estado de la jornada", style = MaterialTheme.typography.titleMedium)
                        Text(if (viewModel.turnoIniciado) "Turno iniciado" else "Turno no iniciado")
                        Button(
                            enabled = !viewModel.cargando,
                            onClick = {
                                if (viewModel.turnoIniciado) viewModel.finalizar() else iniciarTurno()
                            }
                        ) {
                            Text(if (viewModel.turnoIniciado) "Finalizar turno" else "Iniciar turno")
                        }
                    }
                }
            }
            Text("Registro de jornadas", style = MaterialTheme.typography.titleMedium)
            if (viewModel.jornadas.isEmpty() && !viewModel.cargando) {
                Text("No hay jornadas registradas.")
            }
            viewModel.jornadas.sortedByDescending { it.id }.forEach { jornada ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("Jornada #${jornada.id} · ${jornada.estado}")
                        if (supervisor) Text("Trabajador: ${jornada.usuarioId}")
                        Text("Inicio: ${jornada.inicio.replace('T', ' ')}")
                        Text("Término: ${jornada.fin?.replace('T', ' ') ?: "En curso"}")
                    }
                }
            }
            Button(enabled = !viewModel.cargando, onClick = { viewModel.cargar() }) {
                Text("Actualizar")
            }
        }
    }
}
