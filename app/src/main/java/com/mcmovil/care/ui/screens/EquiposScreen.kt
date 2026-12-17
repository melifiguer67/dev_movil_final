package com.mcmovil.care.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mcmovil.care.model.Equipo
import com.mcmovil.care.ui.components.BadgeEstado
import com.mcmovil.care.ui.components.BannerMensaje
import com.mcmovil.care.ui.components.EstadoVacio
import com.mcmovil.care.ui.components.TarjetaClima
import com.mcmovil.care.viewmodel.EquiposViewModel

@Composable
fun EquiposScreen(vm: EquiposViewModel, snackbar: SnackbarHostState, onAbrirDetalle: (Long) -> Unit) {
    val estado by vm.estado.collectAsState()
    val equipos by vm.equipos.collectAsState()       // viene de Room: se actualiza solo
    val pendientes by vm.pendientes.collectAsState()

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Hola, ${vm.usuario.nombre}", style = MaterialTheme.typography.titleLarge)
            Text(
                "Perfil: ${vm.usuario.rol}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Datos de la API EXTERNA. ANIMACIÓN: la tarjeta entra cuando llega la respuesta.
        item {
            AnimatedVisibility(visible = estado.clima != null) {
                estado.clima?.let { TarjetaClima(it) }
            }
        }

        // Aviso de autorizaciones pendientes (solo el cliente tiene la lista llena)
        item {
            val aviso = if (pendientes.isNotEmpty())
                "Tienes ${pendientes.size} autorización(es) pendiente(s). Revísalas en la pestaña Autorizaciones."
            else null
            BannerMensaje(aviso, esError = false)
        }

        item { BannerMensaje(estado.error) }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Equipos", style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = vm::sincronizar, enabled = !estado.cargando) {
                    Icon(Icons.Filled.Refresh, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Actualizar")
                }
            }
            if (estado.cargando) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
            }
        }

        // if: si no hay equipos y no está cargando, se muestra un mensaje vacío
        if (equipos.isEmpty() && !estado.cargando) {
            item { EstadoVacio("No hay equipos para mostrar") }
        }

        items(equipos, key = { it.id }) { equipo ->
            TarjetaEquipo(equipo = equipo, onClick = { onAbrirDetalle(equipo.id) })
        }
    }
}

@Composable
private fun TarjetaEquipo(equipo: Equipo, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Devices, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("${equipo.marca} ${equipo.modelo}", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Serie: ${equipo.numeroSerie}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                BadgeEstado(equipo.estado)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Garantía hasta ${equipo.garantiaHasta} · Próxima mantención ${equipo.proximaMantencion}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}