package com.mcmovil.care.model

// Usuario autenticado. No es entidad de Room: lo devuelve el backend al hacer login.
data class Usuario(
    val id: Long,
    val nombre: String,
    val correo: String,
    val rol: String
)

// Cuerpo que se envía al backend para iniciar sesión
data class LoginRequest(
    val correo: String,
    val clave: String
)