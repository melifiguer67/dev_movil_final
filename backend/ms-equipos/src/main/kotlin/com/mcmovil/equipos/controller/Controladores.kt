package com.mcmovil.equipos.controller

import com.mcmovil.equipos.model.Equipo
import com.mcmovil.equipos.model.OrdenTrabajo
import com.mcmovil.equipos.model.Solicitud
import com.mcmovil.equipos.repository.EquipoRepository
import com.mcmovil.equipos.repository.OrdenRepository
import com.mcmovil.equipos.repository.SolicitudRepository
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

// ---------- EQUIPOS: /api/equipos ----------
@RestController
@RequestMapping("/api/equipos")
class EquipoController(private val repo: EquipoRepository) {

    // GET /api/equipos  o  GET /api/equipos?clienteId=1
    @GetMapping
    fun listar(@RequestParam(required = false) clienteId: Long?): List<Equipo> =
        if (clienteId != null) repo.findByClienteId(clienteId) else repo.findAll()

    @GetMapping("/{id}")
    fun obtener(@PathVariable id: Long): ResponseEntity<Equipo> {
        val equipo = repo.findById(id).orElse(null) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(equipo)
    }

    @PostMapping
    fun crear(@RequestBody equipo: Equipo): Equipo = repo.save(equipo.copy(id = 0))

    @PutMapping("/{id}")
    fun actualizar(@PathVariable id: Long, @RequestBody datos: Equipo): ResponseEntity<Equipo> {
        if (!repo.existsById(id)) return ResponseEntity.notFound().build()
        return ResponseEntity.ok(repo.save(datos.copy(id = id)))
    }

    @DeleteMapping("/{id}")
    fun eliminar(@PathVariable id: Long): ResponseEntity<Void> {
        if (!repo.existsById(id)) return ResponseEntity.notFound().build()
        repo.deleteById(id)
        return ResponseEntity.noContent().build()
    }
}

// ---------- ÓRDENES (historial y autorizaciones): /api/ordenes ----------
@RestController
@RequestMapping("/api/ordenes")
class OrdenController(private val repo: OrdenRepository) {

    // GET /api/ordenes  o  GET /api/ordenes?equipoId=1
    @GetMapping
    fun listar(@RequestParam(required = false) equipoId: Long?): List<OrdenTrabajo> =
        if (equipoId != null) repo.findByEquipoId(equipoId) else repo.findAll()

    @PostMapping
    fun crear(@RequestBody orden: OrdenTrabajo): OrdenTrabajo = repo.save(orden.copy(id = 0))

    // PUT: sirve para cambiar el estado (técnico) o responder una autorización (cliente)
    @PutMapping("/{id}")
    fun actualizar(@PathVariable id: Long, @RequestBody datos: OrdenTrabajo): ResponseEntity<OrdenTrabajo> {
        if (!repo.existsById(id)) return ResponseEntity.notFound().build()
        return ResponseEntity.ok(repo.save(datos.copy(id = id)))
    }

    @DeleteMapping("/{id}")
    fun eliminar(@PathVariable id: Long): ResponseEntity<Void> {
        if (!repo.existsById(id)) return ResponseEntity.notFound().build()
        repo.deleteById(id)
        return ResponseEntity.noContent().build()
    }
}

// ---------- SOLICITUDES: /api/solicitudes ----------
@RestController
@RequestMapping("/api/solicitudes")
class SolicitudController(private val repo: SolicitudRepository) {

    // GET /api/solicitudes  o  GET /api/solicitudes?clienteId=1
    @GetMapping
    fun listar(@RequestParam(required = false) clienteId: Long?): List<Solicitud> =
        if (clienteId != null) repo.findByClienteId(clienteId) else repo.findAll()

    @PostMapping
    fun crear(@RequestBody solicitud: Solicitud): Solicitud = repo.save(solicitud.copy(id = 0))

    @PutMapping("/{id}")
    fun actualizar(@PathVariable id: Long, @RequestBody datos: Solicitud): ResponseEntity<Solicitud> {
        if (!repo.existsById(id)) return ResponseEntity.notFound().build()
        return ResponseEntity.ok(repo.save(datos.copy(id = id)))
    }

    @DeleteMapping("/{id}")
    fun eliminar(@PathVariable id: Long): ResponseEntity<Void> {
        if (!repo.existsById(id)) return ResponseEntity.notFound().build()
        repo.deleteById(id)
        return ResponseEntity.noContent().build()
    }
}