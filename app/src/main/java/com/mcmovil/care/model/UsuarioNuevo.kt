package com.mcmovil.care.model

// Cuerpo para crear (POST) o editar (PUT) un usuario desde el perfil administrador
data class UsuarioNuevo(
    val nombre: String,
    val correo: String,
    val clave: String,
    val rol: String
)