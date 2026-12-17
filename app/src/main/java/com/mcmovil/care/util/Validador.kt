package com.mcmovil.care.util

import com.mcmovil.care.model.Roles

// Reglas de validación separadas de la UI.
// Cada función devuelve null si el dato es válido, o el mensaje de error si no lo es.
object Validador {

    private val REGEX_CORREO = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val REGEX_NOMBRE = Regex("^[A-Za-zÁÉÍÓÚáéíóúÑñÜü ]+$")

    fun correo(valor: String): String? = when {
        valor.isBlank() -> "El correo es obligatorio"
        !REGEX_CORREO.matches(valor.trim()) -> "Ingresa un correo válido (ej: nombre@mc.cl)"
        else -> null
    }

    fun clave(valor: String): String? = when {
        valor.isBlank() -> "La clave es obligatoria"
        valor.length < 4 -> "La clave debe tener al menos 4 caracteres"
        else -> null
    }

    fun nombre(valor: String): String? = when {
        valor.isBlank() -> "El nombre es obligatorio"
        valor.trim().length < 3 -> "El nombre debe tener al menos 3 letras"
        !REGEX_NOMBRE.matches(valor.trim()) -> "El nombre solo puede tener letras y espacios"
        else -> null
    }

    fun titulo(valor: String): String? = when {
        valor.isBlank() -> "El título es obligatorio"
        valor.trim().length < 5 -> "El título debe tener al menos 5 caracteres"
        valor.trim().length > 50 -> "El título no puede superar los 50 caracteres"
        else -> null
    }

    fun descripcion(valor: String): String? = when {
        valor.isBlank() -> "La descripción es obligatoria"
        valor.trim().length < 10 -> "Describe el problema con al menos 10 caracteres"
        valor.trim().length > 200 -> "La descripción no puede superar los 200 caracteres"
        else -> null
    }

    fun equipo(equipoId: Long): String? =
        if (equipoId <= 0) "Selecciona un equipo" else null

    fun rol(valor: String): String? =
        if (valor in listOf(Roles.CLIENTE, Roles.TECNICO, Roles.ADMIN)) null else "Selecciona un rol válido"
}