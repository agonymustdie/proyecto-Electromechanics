package com.example.electromechanics.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.electromechanics.data.remote.ApiClient
import com.example.electromechanics.data.remote.CambiarRolRequest
import com.example.electromechanics.data.remote.SessionManager
import com.example.electromechanics.data.remote.UsuarioDto
import com.example.electromechanics.data.remote.mensajeApi
import com.example.electromechanics.ui.components.Footer
import com.example.electromechanics.ui.components.Header
import kotlinx.coroutines.launch

@Composable
fun UsuariosScreen(onVolver: () -> Unit) {
    var usuarios by remember { mutableStateOf<List<UsuarioDto>>(emptyList()) }
    var cargando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun cargar() {
        if (cargando) return
        scope.launch {
            cargando = true
            try {
                usuarios = ApiClient.usuarios.listar()
                error = null
            } catch (e: Exception) {
                error = mensajeApi(e)
            } finally {
                cargando = false
            }
        }
    }

    fun cambiarRol(usuario: UsuarioDto) {
        if (cargando) return
        val nuevoRol = if (usuario.rol == "SUPERVISOR") "TRABAJADOR" else "SUPERVISOR"
        scope.launch {
            cargando = true
            try {
                val actualizado = ApiClient.usuarios.cambiarRol(
                    usuario.id,
                    CambiarRolRequest(nuevoRol)
                )
                usuarios = usuarios.map { if (it.id == actualizado.id) actualizado else it }
                error = null
            } catch (e: Exception) {
                error = mensajeApi(e)
            } finally {
                cargando = false
            }
        }
    }

    LaunchedEffect(Unit) { cargar() }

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
            TextButton(onClick = onVolver) { Text("← Volver") }
            Text("Usuarios registrados", style = MaterialTheme.typography.headlineSmall)

            if (cargando) CircularProgressIndicator()
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            usuarios.forEach { usuario ->
                val esYo = usuario.id == SessionManager.usuarioId
                val nuevoRol = if (usuario.rol == "SUPERVISOR") "TRABAJADOR" else "SUPERVISOR"

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("RUT: ${usuario.rut}")
                        Text("Rol: ${usuario.rol}")
                        Text("ID: ${usuario.id}", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            enabled = !cargando && !esYo,
                            onClick = { cambiarRol(usuario) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (esYo) "Tu propio rol" else "Pasar a $nuevoRol")
                        }
                    }
                }
            }

            if (usuarios.isEmpty() && !cargando) Text("No hay usuarios para mostrar.")

            Button(enabled = !cargando, onClick = { cargar() }) { Text("Actualizar") }
        }
    }
}