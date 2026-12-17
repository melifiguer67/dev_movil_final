package com.mcmovil.care.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mcmovil.care.ui.components.BannerMensaje
import com.mcmovil.care.ui.components.CampoTexto
import com.mcmovil.care.viewmodel.AuthViewModel

@Composable
fun LoginScreen(vm: AuthViewModel, onLoginExitoso: () -> Unit) {
    // collectAsState: cada vez que el estado cambia, esta pantalla se redibuja
    val estado by vm.estado.collectAsState()

    // Cuando el ViewModel informa un usuario, el login fue exitoso y se navega
    LaunchedEffect(estado.usuario) {
        if (estado.usuario != null) onLoginExitoso()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(48.dp))
        Icon(
            Icons.Filled.Build,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Text(
            "MCmovil Care",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            "Seguimiento del ciclo de vida de tus equipos",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(32.dp))

        CampoTexto(
            valor = estado.correo,
            onCambio = vm::onCorreoChange,
            etiqueta = "Correo",
            error = estado.errorCorreo,
            teclado = KeyboardType.Email
        )
        Spacer(Modifier.height(8.dp))
        CampoTexto(
            valor = estado.clave,
            onCambio = vm::onClaveChange,
            etiqueta = "Clave",
            error = estado.errorClave,
            esClave = true
        )

        // Error general (credenciales incorrectas o sin conexión), con animación
        BannerMensaje(estado.errorGeneral, modifier = Modifier.padding(top = 8.dp))

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = vm::iniciarSesion,
            enabled = !estado.cargando,
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            // if: mientras carga se muestra el indicador, si no el texto
            if (estado.cargando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("Iniciar sesión")
            }
        }

        Spacer(Modifier.height(24.dp))
        Text(
            "Cuentas de prueba (clave 1234):\ncliente@mc.cl · tecnico@mc.cl · admin@mc.cl",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}