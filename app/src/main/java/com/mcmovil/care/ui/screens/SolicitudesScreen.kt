package com.mcmovil.care.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.mcmovil.care.model.Roles
import com.mcmovil.care.model.Solicitud
import com.mcmovil.care.ui.components.BadgeEstado
import com.mcmovil.care.ui.components.BannerMensaje
import com.mcmovil.care.ui.components.DialogoConfirmar
import com.mcmovil.care.ui.components.EstadoVacio
import com.mcmovil.care.util.Sesion
import com.mcmovil.care.viewmodel.SolicitudViewModel

@Composable
fun SolicitudesScreen(vm: SolicitudViewModel, onNueva: () -> Unit) {
    val solicitudes by vm.solicitudes.collectAsState()
    val equipos by vm.equipos.collectAsState()
    val form by vm.form.collectAsState()
    val nombres = equipos.associate { it.id to "${it.marca} ${it.modelo}" }
    val esCliente = Sesion.usuario?.rol == Roles.CLIENTE

    // Solicitud que el usuario quiere eliminar (null = ninguna); abre el diálogo de confirmación
    var porEliminar by remember { mutableStateOf<Solicitud?>(null) }
    porEliminar?.let { s ->
        DialogoConfirmar(
            titulo = "Eliminar solicitud",
            texto = "¿Seguro que quieres eliminar \"${s.titulo}\"?",
            onConfirmar = {
                vm.eliminar(s)
                porEliminar = null
            },
            onCancelar = { porEliminar = null }
        )
    }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { BannerMensaje(form.errorGeneral) }

            if (solicitudes.isEmpty()) {
                item { EstadoVacio("Aún no hay solicitudes registradas") }
            }

            items(solicitudes, key = { it.id }) { solicitud ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {

                        // Si la solicitud tiene evidencia, se muestra una miniatura redondeada
                        if (solicitud.fotoUri != null) {
                            AsyncImage(
                                model = solicitud.fotoUri,
                                contentDescription = "Evidencia de la solicitud",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(72.dp).clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(Modifier.width(12.dp))
                        }

                        Column(Modifier.weight(1f)) {
                            Text(solicitud.titulo, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${nombres[solicitud.equipoId] ?: "Equipo ${solicitud.equipoId}"} · ${solicitud.fecha}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(solicitud.descripcion, style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(8.dp))
                            BadgeEstado(solicitud.estado)
                        }

                        if (esCliente) {
                            IconButton(onClick = { porEliminar = solicitud }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Eliminar solicitud")
                            }
                        }
                    }
                }
            }
        }

        // Solo el cliente registra solicitudes
        if (esCliente) {
            ExtendedFloatingActionButton(
                onClick = onNueva,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Nueva solicitud") },
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
            )
        }
    }
}