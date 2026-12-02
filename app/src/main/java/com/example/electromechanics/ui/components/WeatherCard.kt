package com.example.electromechanics.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.electromechanics.ui.viewmodel.WeatherViewModel

@Composable
fun WeatherCard(
    viewModel: WeatherViewModel = viewModel()
) {
    LaunchedEffect(Unit) {
        viewModel.cargarClima()
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        border = BorderStroke(1.dp, Color.LightGray)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Condiciones climáticas",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = "Santiago, Chile",
                style = MaterialTheme.typography.bodyMedium
            )

            when {
                viewModel.cargando -> {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp)
                    )
                }

                viewModel.errorMessage != null -> {
                    Text(
                        text = viewModel.errorMessage.orEmpty(),
                        color = MaterialTheme.colorScheme.error
                    )

                    OutlinedButton(
                        onClick = { viewModel.cargarClima() }
                    ) {
                        Text("Reintentar")
                    }
                }

                else -> {
                    viewModel.clima?.let { clima ->
                        Text(
                            text = "${clima.temperatura} °C",
                            style = MaterialTheme.typography.headlineMedium
                        )

                        Text(
                            text = viewModel.descripcionClima(
                                clima.codigoClima
                            )
                        )

                        Text(
                            text = "Viento: ${clima.viento} km/h"
                        )

                        OutlinedButton(
                            onClick = { viewModel.cargarClima() }
                        ) {
                            Text("Actualizar")
                        }
                    }
                }
            }
        }
    }
}
