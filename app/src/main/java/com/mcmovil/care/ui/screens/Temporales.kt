package com.mcmovil.care.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mcmovil.care.model.Roles
import com.mcmovil.care.model.Usuario
import com.mcmovil.care.util.Sesion
import com.mcmovil.care.viewmodel.AdminViewModel
import com.mcmovil.care.viewmodel.AuthViewModel
import com.mcmovil.care.viewmodel.EquiposViewModel
import com.mcmovil.care.viewmodel.SolicitudViewModel

// ARCHIVO TEMPORAL: se borra en la parte 7, cuando se creen las pantallas reales.

@Composable
private fun Marcador(texto: String, boton: String? = null, accion: () -> Unit = {}) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(texto, style = MaterialTheme.typography.headlineMedium)
        if (boton != null) {
            Button(onClick = accion, modifier = Modifier.padding(top = 16.dp)) { Text(boton) }
        }
    }
}

@Composable
fun LoginScreen(vm: AuthViewModel, onLoginExitoso: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Login (temporal)", style = MaterialTheme.typography.headlineMedium)
        // Entra con un usuario de prueba para ver cómo cambia la navegación según el rol
        listOf(Roles.CLIENTE to 1L, Roles.TECNICO to 3L, Roles.ADMIN to 4L).forEach { (rol, id) ->
            Button(
                onClick = {
                    Sesion.usuario = Usuario(id, "Prueba", "prueba@mc.cl", rol)
                    onLoginExitoso()
                },
                modifier = Modifier.padding(top = 12.dp)
            ) { Text("Entrar como $rol") }
        }
    }
}

@Composable
fun EquiposScreen(vm: EquiposViewModel, snackbar: SnackbarHostState, onAbrirDetalle: (Long) -> Unit) =
    Marcador("Equipos", "Abrir detalle del equipo 1") { onAbrirDetalle(1L) }

@Composable
fun DetalleEquipoScreen(equipoId: Long, vm: EquiposViewModel, snackbar: SnackbarHostState) =
    Marcador("Detalle del equipo $equipoId")

@Composable
fun AutorizacionesScreen(vm: EquiposViewModel, snackbar: SnackbarHostState) =
    Marcador("Autorizaciones")

@Composable
fun SolicitudesScreen(vm: SolicitudViewModel, onNueva: () -> Unit) =
    Marcador("Solicitudes", "Nueva solicitud", onNueva)

@Composable
fun NuevaSolicitudScreen(vm: SolicitudViewModel, onListo: () -> Unit) =
    Marcador("Formulario de solicitud", "Volver", onListo)

@Composable
fun UsuariosScreen(vm: AdminViewModel, snackbar: SnackbarHostState) =
    Marcador("Usuarios")