package com.mcmovil.care.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mcmovil.care.ui.components.BadgeEstado
import com.mcmovil.care.ui.components.EstadoVacio
import com.mcmovil.care.ui.components.pesos
import com.mcmovil.care.viewmodel.EquiposViewModel

@Composable
fun AutorizacionesScreen(vm: EquiposViewModel, snackbar: SnackbarHostState) {
    val pendientes by vm.pendientes.collectAsState()
    val equipos by vm.equipos.collectAsState()
    val estado by vm.estado.collectAsState()

    // id del equipo -> nombre, para mostrar "Lenovo ThinkPad E14" en vez de un número
    val nombres = equipos.associate { it.id to "${it.marca} ${it.modelo}" }

    LaunchedEffect(estado.mensaje) {
        estado.mensaje?.let {
            snackbar.showSnackbar(it)
            vm.mensajeMostrado()
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (pendientes.isEmpty()) {
            item { EstadoVacio("No tienes autorizaciones pendientes") }
        }

        items(pendientes, key = { it.id }) { orden ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        nombres[orden.equipoId] ?: "Equipo ${orden.equipoId}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(orden.descripcion, style = MaterialTheme.typography.bodyLarge)
                    Text("Diagnóstico: ${orden.diagnostico}", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Cotización: ${pesos(orden.costo)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    Spacer(Modifier.height(8.dp))
                    BadgeEstado(orden.estadoAutorizacion, prefijo = "Autorización: ")
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { vm.responderAutorizacion(orden, true) },
                            modifier = Modifier.weight(1f)
                        ) { Text("Aprobar") }
                        OutlinedButton(
                            onClick = { vm.responderAutorizacion(orden, false) },
                            modifier = Modifier.weight(1f)
                        ) { Text("Rechazar") }
                    }
                }
            }
        }
    }
}