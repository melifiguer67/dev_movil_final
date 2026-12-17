package com.mcmovil.care.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

// TEMPORAL: en la parte 8 este archivo se reemplaza por el selector real (cámara y galería)
@Composable
fun SelectorEvidencia(fotoUri: String?, onFoto: (String?) -> Unit) {
    Text(
        "Evidencia (cámara y galería se activan en la parte 8)",
        style = MaterialTheme.typography.bodyMedium
    )
}