package com.mcmovil.equipos.repository

import com.mcmovil.equipos.model.Equipo
import com.mcmovil.equipos.model.OrdenTrabajo
import com.mcmovil.equipos.model.Solicitud
import org.springframework.data.jpa.repository.JpaRepository

interface EquipoRepository : JpaRepository<Equipo, Long> {
    fun findByClienteId(clienteId: Long): List<Equipo>
}

interface OrdenRepository : JpaRepository<OrdenTrabajo, Long> {
    fun findByEquipoId(equipoId: Long): List<OrdenTrabajo>
}

interface SolicitudRepository : JpaRepository<Solicitud, Long> {
    fun findByClienteId(clienteId: Long): List<Solicitud>
}