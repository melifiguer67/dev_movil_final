package com.mcmovil.care.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Solicitud de atención que registra el cliente desde el formulario.
@Entity(tableName = "solicitudes")
data class Solicitud(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clienteId: Long,
    val equipoId: Long,
    val titulo: String,
    val descripcion: String,
    val fotoUri: String? = null,        // evidencia (cámara o galería), opcional
    val fecha: String,
    val estado: String = "ENVIADA"
)