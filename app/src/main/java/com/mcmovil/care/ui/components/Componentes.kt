package com.mcmovil.care.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.mcmovil.care.model.ClimaActual

// Formatea un monto como pesos chilenos: 45000 -> $45.000
fun pesos(monto: Int): String = "\$" + "%,d".format(monto).replace(',', '.')

// ---------------------------------------------------------------
// Campo de formulario reutilizable. Muestra el error con color, ícono y mensaje animado.
// No valida nada: solo muestra el error que le entrega el ViewModel.
// ---------------------------------------------------------------
@Composable
fun CampoTexto(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    error: String?,
    modifier: Modifier = Modifier,
    teclado: KeyboardType = KeyboardType.Text,
    esClave: Boolean = false,
    lineas: Int = 1,
    maxCaracteres: Int? = null
) {
    var verClave by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        isError = error != null,                       // pinta el borde y la etiqueta de rojo
        singleLine = lineas == 1,
        minLines = lineas,
        maxLines = lineas,
        keyboardOptions = KeyboardOptions(keyboardType = if (esClave) KeyboardType.Password else teclado),
        visualTransformation = if (esClave && !verClave) PasswordVisualTransformation() else VisualTransformation.None,
        trailingIcon = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (error != null) {
                    Icon(
                        Icons.Filled.Error,
                        contentDescription = "Campo con error",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
                if (esClave) {
                    IconButton(onClick = { verClave = !verClave }) {
                        Icon(
                            if (verClave) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = if (verClave) "Ocultar clave" else "Mostrar clave"
                        )
                    }
                }
            }
        },
        supportingText = {
            Column {
                // ANIMACIÓN: el mensaje de error aparece y desaparece con AnimatedVisibility
                AnimatedVisibility(visible = error != null) {
                    Text(error.orEmpty())
                }
                if (maxCaracteres != null) {
                    Text("${valor.length}/$maxCaracteres")
                }
            }
        },
        modifier = modifier.fillMaxWidth()
    )
}

// Banner de aviso (rojo para errores, naranja para avisos). Aparece con animación.
@Composable
fun BannerMensaje(texto: String?, modifier: Modifier = Modifier, esError: Boolean = true) {
    AnimatedVisibility(visible = texto != null, modifier = modifier) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (esError) MaterialTheme.colorScheme.errorContainer
                else MaterialTheme.colorScheme.tertiaryContainer
            )
        ) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (esError) Icons.Filled.ErrorOutline else Icons.Filled.Info,
                    contentDescription = null
                )
                Spacer(Modifier.width(8.dp))
                Text(texto.orEmpty(), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

// Etiqueta de color según el estado (el color comunica el significado)
@Composable
fun BadgeEstado(texto: String, modifier: Modifier = Modifier, prefijo: String = "") {
    val c = MaterialTheme.colorScheme
    val (fondo, letra) = when (texto) {
        "ENTREGADO", "ADMIN" -> c.primaryContainer to c.onPrimaryContainer
        "LISTO", "APROBADA", "CLIENTE" -> c.secondaryContainer to c.onSecondaryContainer
        "EN_REPARACION", "PENDIENTE", "TECNICO" -> c.tertiaryContainer to c.onTertiaryContainer
        "RECHAZADA" -> c.errorContainer to c.onErrorContainer
        else -> c.surfaceVariant to c.onSurfaceVariant
    }
    Surface(color = fondo, contentColor = letra, shape = RoundedCornerShape(50), modifier = modifier) {
        Text(
            text = prefijo + texto.replace("_", " "),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

// Fila "etiqueta: valor" para los datos del equipo
@Composable
fun FilaDato(etiqueta: String, valor: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text(
            etiqueta,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.4f)
        )
        Text(valor, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(0.6f))
    }
}

@Composable
fun EstadoVacio(texto: String) {
    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
        Text(
            texto,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun DialogoConfirmar(titulo: String, texto: String, onConfirmar: () -> Unit, onCancelar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(titulo) },
        text = { Text(texto) },
        confirmButton = { TextButton(onClick = onConfirmar) { Text("Eliminar") } },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}

// Tarjeta con los datos de la API externa (Open-Meteo)
@Composable
fun TarjetaClima(clima: ClimaActual) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.WbSunny, contentDescription = null)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    "Santiago hoy: ${clima.temperature.toInt()} °C · ${descripcionClima(clima.codigo)}",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    "Viento ${clima.windspeed.toInt()} km/h · útil para visitas en terreno",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

// Traduce el código numérico del clima a texto
private fun descripcionClima(codigo: Int): String = when (codigo) {
    0 -> "Despejado"
    1, 2, 3 -> "Parcialmente nublado"
    45, 48 -> "Niebla"
    in 51..67 -> "Lluvia"
    in 71..77 -> "Nieve"
    in 80..82 -> "Chubascos"
    in 95..99 -> "Tormenta"
    else -> "Variable"
}