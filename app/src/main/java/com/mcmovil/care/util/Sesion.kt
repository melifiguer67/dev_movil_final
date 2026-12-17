package com.mcmovil.care.util

import com.mcmovil.care.model.Usuario

// Guarda en memoria al usuario que inició sesión (cliente, técnico o administrador)
object Sesion {
    var usuario: Usuario? = null

    fun cerrar() {
        usuario = null
    }
}