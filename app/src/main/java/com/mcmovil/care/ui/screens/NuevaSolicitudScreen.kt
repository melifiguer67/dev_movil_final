package com.mcmovil.care.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mcmovil.care.ui.components.BannerMensaje
import com.mcmovil.care.ui.components.CampoTexto
import com.mcmovil.care.ui.components.SelectorEvidencia
import com.mcmovil.care.viewmodel.SolicitudViewModel

@Composable
fun NuevaSolicitudScreen(vm: SolicitudViewModel, onListo: () -> Unit) {
    val form by vm.form.collectAsState()
    val equipos by vm.equipos.collectAsState()
    var menuAbierto by remember { mutableStateOf(false) }

    // Cuando el envío fue exitoso: se limpia el formulario y se vuelve a la lista
    LaunchedEffect(form.enviada) {
        if (form.enviada) {
            vm.reiniciarFormulario()
            onListo()
        }
    }

    val equipoElegido = equipos.firstOrNull { it.id == form.equipoId }
        ?.let { "${it.marca} ${it.modelo}" }.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("¿Qué necesita tu equipo?", style = MaterialTheme.typography.titleLarge)

        // Selector de equipo: campo de solo lectura + menú desplegable
        Box {
            OutlinedTextField(
                value = equipoElegido,
                onValueChange = {},
                readOnly = true,
                label = { Text("Equipo") },
                isError = form.errorEquipo != null,
                trailingIcon = { Icon(Icons.Filled.ArrowDropDown, contentDescription = "Elegir equipo") },
                supportingText = { Text(form.errorEquipo.orEmpty()) },
                modifier = Modifier.fillMaxWidth()
            )
            // Capa transparente que recibe el toque y abre el menú
            Box(Modifier.matchParentSize().clickable { menuAbierto = true })
            DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                equipos.forEach { equipo ->
                    DropdownMenuItem(
                        text = { Text("${equipo.marca} ${equipo.modelo}") },
                        onClick = {
                            vm.onEquipoChange(equipo.id)
                            menuAbierto = false
                        }
                    )
                }
            }
        }

        CampoTexto(
            valor = form.titulo,
            onCambio = vm::onTituloChange,
            etiqueta = "Título",
            error = form.errorTitulo,
            maxCaracteres = 50
        )

        CampoTexto(
            valor = form.descripcion,
            onCambio = vm::onDescripcionChange,
            etiqueta = "Descripción del problema",
            error = form.errorDescripcion,
            lineas = 4,
            maxCaracteres = 200
        )

        // Evidencia opcional (cámara o galería). Se completa en la parte 8.
        SelectorEvidencia(fotoUri = form.fotoUri, onFoto = vm::onFotoChange)

        BannerMensaje(form.errorGeneral)

        Spacer(Modifier.height(8.dp))
        Button(
            onClick = vm::enviar,
            enabled = !form.enviando,
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            if (form.enviando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("Enviar solicitud")
            }
        }
    }
}