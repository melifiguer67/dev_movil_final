package com.mcmovil.care.ui.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.mcmovil.care.util.borrarEvidencia
import com.mcmovil.care.util.crearUriCamara
import com.mcmovil.care.util.guardarEnInterno
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SelectorEvidencia(fotoUri: String?, onFoto: (String?) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var mensaje by remember { mutableStateOf<String?>(null) }
    var permisoDenegado by remember { mutableStateOf(false) }
    // Uri donde la cámara guarda la foto; rememberSaveable la conserva si se gira la pantalla
    var uriCamara by rememberSaveable { mutableStateOf<Uri?>(null) }

    // El celular podría no tener cámara (el manifest dice required=false)
    val hayCamara = remember {
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
    }

    // Copia la imagen al almacenamiento interno en un hilo de fondo y avisa al formulario
    fun procesarImagen(origen: Uri) {
        scope.launch {
            val ruta = withContext(Dispatchers.IO) { guardarEnInterno(context, origen) }
            if (ruta != null) {
                fotoUri?.let { borrarEvidencia(it) }      // si ya había una foto, se reemplaza
                onFoto(ruta)
                mensaje = null
            } else {
                mensaje = "No se pudo guardar la imagen. Intenta de nuevo."
            }
        }
    }

    // ---------- RECURSO 1: CÁMARA ----------
    // TakePicture devuelve true si el usuario sacó la foto y la cámara la dejó en uriCamara
    val lanzadorCamara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { tomada ->
        if (tomada) {
            uriCamara?.let { procesarImagen(it) }
        }
    }

    fun abrirCamara() {
        val uri = crearUriCamara(context)
        uriCamara = uri
        lanzadorCamara.launch(uri)
    }

    // Diálogo del sistema que pide el permiso CAMERA; el resultado llega en el callback
    val lanzadorPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        if (concedido) {
            permisoDenegado = false
            mensaje = null
            abrirCamara()
        } else {
            permisoDenegado = true
            mensaje = "Sin permiso de cámara no puedes tomar fotos. Puedes usar la galería o activarlo en Configuración."
        }
    }

    fun alTocarCamara() {
        val tienePermiso = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        if (tienePermiso) abrirCamara() else lanzadorPermiso.launch(Manifest.permission.CAMERA)
    }

    // ---------- RECURSO 2: GALERÍA ----------
    // Selector de fotos del sistema: no necesita permiso porque el usuario elige la imagen
    val lanzadorGaleria = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) procesarImagen(uri)
    }

    // ---------- INTERFAZ ----------
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Evidencia (opcional)", style = MaterialTheme.typography.titleMedium)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = ::alTocarCamara,
                enabled = hayCamara,
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Filled.PhotoCamera, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Tomar foto")
            }
            OutlinedButton(
                onClick = {
                    lanzadorGaleria.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Galería")
            }
        }

        if (!hayCamara) {
            Text(
                "Este dispositivo no tiene cámara. Usa la galería.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Mensaje de error o de permiso denegado (aparece con animación)
        BannerMensaje(mensaje)

        // Si el permiso fue denegado, se ofrece ir a la configuración de la app
        if (permisoDenegado) {
            TextButton(onClick = {
                context.startActivity(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", context.packageName, null)
                    }
                )
            }) { Text("Abrir configuración de la app") }
        }

        // Vista previa de la foto elegida
        AnimatedVisibility(visible = fotoUri != null) {
            Box {
                val forma = RoundedCornerShape(16.dp)
                AsyncImage(
                    model = fotoUri,
                    contentDescription = "Vista previa de la evidencia",
                    contentScale = ContentScale.Crop,                  // llena el recuadro sin deformar
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(forma)                                   // esquinas redondeadas
                        .border(1.dp, MaterialTheme.colorScheme.outline, forma)
                )
                FilledTonalIconButton(
                    onClick = {
                        fotoUri?.let { borrarEvidencia(it) }
                        onFoto(null)
                    },
                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Quitar foto")
                }
            }
        }
    }
}