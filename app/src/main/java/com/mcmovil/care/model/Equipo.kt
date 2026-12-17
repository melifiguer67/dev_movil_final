package com.mcmovil.care.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Equipo de un cliente (notebook, PC, etc.). Es entidad de Room y también modelo de Retrofit.
@Entity(tableName = "equipos")
data class Equipo(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clienteId: Long,
    val marca: String,
    val modelo: String,
    val numeroSerie: String,          // simulado
    val accesorios: String,
    val estado: String,               // ej: "EN_REPARACION", "LISTO", "ENTREGADO"
    val garantiaHasta: String,        // formato "2027-03-15"
    val proximaMantencion: String     // formato "2027-01-10"
)