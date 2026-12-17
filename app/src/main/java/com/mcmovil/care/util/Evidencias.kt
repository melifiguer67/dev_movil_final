package com.mcmovil.care.util

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.IOException

// Prepara un archivo vacío en la caché y entrega su Uri SEGURA (content://) para que la
// app de cámara guarde ahí la foto. El authority debe coincidir con el del AndroidManifest.
fun crearUriCamara(context: Context): Uri {
    val archivo = File(context.cacheDir, "foto_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo)
}

// Copia la imagen (de la cámara o de la galería) a la carpeta PRIVADA de la app.
// Devuelve la ruta lista para guardar en la solicitud, o null si algo falla.
fun guardarEnInterno(context: Context, origen: Uri): String? {
    return try {
        val carpeta = File(context.filesDir, "evidencias").apply { mkdirs() }
        val destino = File(carpeta, "ev_${System.currentTimeMillis()}.jpg")
        val entrada = context.contentResolver.openInputStream(origen) ?: return null
        entrada.use { lectura ->
            destino.outputStream().use { escritura -> lectura.copyTo(escritura) }
        }
        Uri.fromFile(destino).toString()
    } catch (e: IOException) {
        null
    }
}

// Borra del almacenamiento interno la foto que el usuario decidió quitar
fun borrarEvidencia(uri: String) {
    try {
        Uri.parse(uri).path?.let { File(it).delete() }
    } catch (e: Exception) {
        // si no se pudo borrar, no es grave: la solicitud ya no la usa
    }
}