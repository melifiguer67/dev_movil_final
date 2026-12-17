package com.mcmovil.usuarios.repository

import com.mcmovil.usuarios.model.Usuario
import org.springframework.data.jpa.repository.JpaRepository

// JpaRepository ya trae save, findAll, findById, deleteById, etc.
interface UsuarioRepository : JpaRepository<Usuario, Long> {
    // Spring genera la consulta a partir del nombre del método
    fun findByCorreoAndClave(correo: String, clave: String): Usuario?
}