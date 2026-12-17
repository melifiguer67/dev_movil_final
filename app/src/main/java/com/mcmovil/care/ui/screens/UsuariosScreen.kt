package com.mcmovil.care.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mcmovil.care.model.Roles
import com.mcmovil.care.model.Usuario
import com.mcmovil.care.ui.components.BadgeEstado
import com.mcmovil.care.ui.components.CampoTexto
import com.mcmovil.care.ui.components.DialogoConfirmar
import com.mcmovil.care.viewmodel.AdminViewModel

@Composable
fun UsuariosScreen(vm: AdminViewModel, snackbar: SnackbarHostState) {
    val s by vm.estado.collectAsState()
    var porEliminar by remember { mutableStateOf<Usuario?>(null) }

    LaunchedEffect(s.mensaje) {
        s.mensaje?.let {
            snackbar.showSnackbar(it)
            vm.mensajeMostrado()
        }
    }

    porEliminar?.let { u ->
        DialogoConfirmar(
            titulo = "Eliminar usuario",
            texto = "¿Seguro que quieres eliminar a ${u.nombre}?",
            onConfirmar = {
                vm.eliminar(u)
                porEliminar = null
            },
            onCancelar = { porEliminar = null }
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // ---------- Formulario: crear o editar ----------
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        if (s.editandoId == null) "Nuevo usuario" else "Editar usuario",
                        style = MaterialTheme.typography.titleMedium
                    )
                    CampoTexto(
                        valor = s.nombre,
                        onCambio = vm::onNombreChange,
                        etiqueta = "Nombre completo",
                        error = s.errorNombre
                    )
                    CampoTexto(
                        valor = s.correo,
                        onCambio = vm::onCorreoChange,
                        etiqueta = "Correo",
                        error = s.errorCorreo,
                        teclado = KeyboardType.Email
                    )
                    CampoTexto(
                        valor = s.clave,
                        onCambio = vm::onClaveChange,
                        etiqueta = if (s.editandoId == null) "Clave" else "Clave (vacía = no cambiar)",
                        error = s.errorClave,
                        esClave = true
                    )

                    Text("Perfil", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(Roles.CLIENTE, Roles.TECNICO, Roles.ADMIN).forEach { rol ->
                            FilterChip(
                                selected = s.rol == rol,
                                onClick = { vm.onRolChange(rol) },
                                label = { Text(rol) }
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = vm::guardar, modifier = Modifier.weight(1f)) {
                            Text("Guardar")
                        }
                        // El botón Cancelar solo aparece al editar
                        if (s.editandoId != null) {
                            OutlinedButton(onClick = vm::limpiarFormulario, modifier = Modifier.weight(1f)) {
                                Text("Cancelar")
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("Usuarios registrados", style = MaterialTheme.typography.titleMedium)
            if (s.cargando) LinearProgressIndicator(Modifier.fillMaxWidth())
        }

        // ---------- Lista de usuarios ----------
        items(s.usuarios, key = { it.id }) { usuario ->
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(usuario.nombre, style = MaterialTheme.typography.titleMedium)
                        Text(
                            usuario.correo,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        BadgeEstado(usuario.rol)
                    }
                    IconButton(onClick = { vm.editar(usuario) }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Editar ${usuario.nombre}")
                    }
                    IconButton(onClick = { porEliminar = usuario }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Eliminar ${usuario.nombre}")
                    }
                }
            }
        }
    }
}