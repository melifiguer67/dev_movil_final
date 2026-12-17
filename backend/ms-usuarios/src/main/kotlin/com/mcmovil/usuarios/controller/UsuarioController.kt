package com.mcmovil.usuarios.controller

import com.mcmovil.usuarios.model.LoginRequest
import com.mcmovil.usuarios.model.Usuario
import com.mcmovil.usuarios.repository.UsuarioRepository
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

// POST /api/auth/login
@RestController
@RequestMapping("/api/auth")
class AuthController(private val repo: UsuarioRepository) {

    @PostMapping("/login")
    fun login(@RequestBody datos: LoginRequest): ResponseEntity<Usuario> {
        val usuario = repo.findByCorreoAndClave(datos.correo, datos.clave)
            ?: return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build()
        return ResponseEntity.ok(usuario)
    }
}

// CRUD de usuarios: /api/usuarios
@RestController
@RequestMapping("/api/usuarios")
class UsuarioController(private val repo: UsuarioRepository) {

    // GET: listar todos
    @GetMapping
    fun listar(): List<Usuario> = repo.findAll()

    // GET: uno por id
    @GetMapping("/{id}")
    fun obtener(@PathVariable id: Long): ResponseEntity<Usuario> {
        val usuario = repo.findById(id).orElse(null)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(usuario)
    }

    // POST: crear (id = 0 fuerza un INSERT nuevo)
    @PostMapping
    fun crear(@RequestBody usuario: Usuario): Usuario = repo.save(usuario.copy(id = 0))

    // PUT: actualizar
    @PutMapping("/{id}")
    fun actualizar(@PathVariable id: Long, @RequestBody datos: Usuario): ResponseEntity<Usuario> {
        val actual = repo.findById(id).orElse(null)
            ?: return ResponseEntity.notFound().build()
        // Si no se envía clave nueva, se conserva la anterior
        val clave = if (datos.clave.isBlank()) actual.clave else datos.clave
        return ResponseEntity.ok(repo.save(datos.copy(id = id, clave = clave)))
    }

    // DELETE: eliminar
    @DeleteMapping("/{id}")
    fun eliminar(@PathVariable id: Long): ResponseEntity<Void> {
        if (!repo.existsById(id)) return ResponseEntity.notFound().build()
        repo.deleteById(id)
        return ResponseEntity.noContent().build()
    }
}