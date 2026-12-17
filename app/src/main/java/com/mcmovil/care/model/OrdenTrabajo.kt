package com.mcmovil.care.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Orden de trabajo de un equipo. El conjunto de órdenes forma el historial de atenciones.
@Entity(tableName = "ordenes")
data class OrdenTrabajo(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val equipoId: Long,
    val descripcion: String,
    val diagnostico: String,
    val estado: String,                 // "INGRESADO", "EN_REPARACION", "LISTO", "ENTREGADO"
    val fecha: String,
    val costo: Int,
    // "NO_REQUIERE", "PENDIENTE", "APROBADA", "RECHAZADA"
    val estadoAutorizacion: String
)