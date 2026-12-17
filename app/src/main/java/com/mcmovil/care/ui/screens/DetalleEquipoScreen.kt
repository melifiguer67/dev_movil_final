package com.mcmovil.care.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mcmovil.care.model.OrdenTrabajo
import com.mcmovil.care.model.Roles
import com.mcmovil.care.ui.components.BadgeEstado
import com.mcmovil.care.ui.components.EstadoVacio
import com.mcmovil.care.ui.components.FilaDato
import com.mcmovil.care.ui.components.pesos
import com.mcmovil.care.viewmodel.EquiposViewModel

private val ESTADOS_TECNICO = listOf("INGRESADO", "EN_REPARACION", "LISTO", "ENTREGADO")

@Composable
fun DetalleEquipoScreen(equipoId: Long, vm: EquiposViewModel, snackbar: SnackbarHostState) {
    val equipo by remember(equipoId) { vm.equipo(equipoId) }.collectAsState(initial = null)
    val ordenes by remember(equipoId) { vm.ordenes(equipoId) }.collectAsState(initial = emptyList())
    val estado by vm.estado.collectAsState()
    val esTecnico = vm.usuario.rol == Roles.TECNICO

    // Muestra el aviso de la acción (ej: "Estado actualizado") y luego lo limpia
    LaunchedEffect(estado.mensaje) {
        estado.mensaje?.let {
            snackbar.showSnackbar(it)
            vm.mensajeMostrado()
        }
    }

    val e = equipo
    if (e == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${e.marca} ${e.modelo}", style = MaterialTheme.typography.titleLarge)
                        BadgeEstado(e.estado)
                    }
                    Spacer(Modifier.height(8.dp))
                    FilaDato("N° de serie", e.numeroSerie)
                    FilaDato("Accesorios", e.accesorios)
                    FilaDato("Garantía hasta", e.garantiaHasta)
                    FilaDato("Próxima mantención", e.proximaMantencion)
                }
            }
        }

        item { Text("Historial de atenciones", style = MaterialTheme.typography.titleMedium) }

        if (ordenes.isEmpty()) {
            item { EstadoVacio("Este equipo aún no tiene atenciones") }
        }

        items(ordenes, key = { it.id }) { orden ->
            TarjetaOrden(
                orden = orden,
                esTecnico = esTecnico,
                onCambiarEstado = { nuevo -> vm.cambiarEstado(orden, nuevo) }
            )
        }
    }
}

@Composable
private fun TarjetaOrden(orden: OrdenTrabajo, esTecnico: Boolean, onCambiarEstado: (String) -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(orden.descripcion, style = MaterialTheme.typography.titleMedium)
            Text("Diagnóstico: ${orden.diagnostico}", style = MaterialTheme.typography.bodyMedium)
            Text(
                "${orden.fecha} · ${pesos(orden.costo)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BadgeEstado(orden.estado)
                // La autorización solo se muestra si la orden la requiere
                if (orden.estadoAutorizacion != "NO_REQUIERE") {
                    BadgeEstado(orden.estadoAutorizacion, prefijo = "Autorización: ")
                }
            }

            // Solo el técnico ve los botones para cambiar el estado
            if (esTecnico) {
                Spacer(Modifier.height(12.dp))
                Text("Cambiar estado", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ESTADOS_TECNICO.forEach { nuevo ->
                        FilterChip(
                            selected = orden.estado == nuevo,
                            onClick = { onCambiarEstado(nuevo) },
                            label = { Text(nuevo.replace("_", " ")) }
                        )
                    }
                }
            }
        }
    }
}