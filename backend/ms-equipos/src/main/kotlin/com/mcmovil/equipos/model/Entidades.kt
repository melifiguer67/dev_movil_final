package com.mcmovil.equipos.model

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "equipos")
data class Equipo(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    val clienteId: Long = 0,
    val marca: String = "",
    val modelo: String = "",
    val numeroSerie: String = "",
    val accesorios: String = "",
    val estado: String = "",
    val garantiaHasta: String = "",
    val proximaMantencion: String = ""
)

@Entity
@Table(name = "ordenes")
data class OrdenTrabajo(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    val equipoId: Long = 0,
    val descripcion: String = "",
    val diagnostico: String = "",
    val estado: String = "",
    val fecha: String = "",
    val costo: Int = 0,
    val estadoAutorizacion: String = "NO_REQUIERE"
)

@Entity
@Table(name = "solicitudes")
data class Solicitud(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    val clienteId: Long = 0,
    val equipoId: Long = 0,
    val titulo: String = "",
    val descripcion: String = "",
    val fotoUri: String? = null,
    val fecha: String = "",
    val estado: String = "ENVIADA"
)