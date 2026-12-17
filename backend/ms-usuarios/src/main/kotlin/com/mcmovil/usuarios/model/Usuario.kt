package com.mcmovil.usuarios.model

import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

// Entidad: cada objeto es una fila de la tabla "usuarios"
@Entity
@Table(name = "usuarios")
data class Usuario(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    val nombre: String = "",
    val correo: String = "",
    // WRITE_ONLY: se puede recibir desde la app, pero nunca se devuelve en las respuestas
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    val clave: String = "",
    val rol: String = "CLIENTE"
)

// Cuerpo que envía la app al iniciar sesión (no es tabla)
data class LoginRequest(
    val correo: String = "",
    val clave: String = ""
)