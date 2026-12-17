package com.mcmovil.care.util

import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

// Excepción propia: el backend respondió 401 (correo o clave incorrectos)
class CredencialesInvalidasException : Exception("Correo o clave incorrectos")

// Convierte cualquier excepción en un mensaje claro para el usuario.
// El orden importa: primero las más específicas, al final las más generales.
fun mensajeDeError(e: Exception): String = when (e) {
    is UnknownHostException,
    is ConnectException -> "No se pudo conectar con el servidor. Revisa que los microservicios estén encendidos."
    is SocketTimeoutException -> "El servidor tardó demasiado en responder."
    is HttpException -> "El servidor respondió con error ${e.code()}."
    is IOException -> "Problema de red. Revisa tu conexión."
    else -> "Ocurrió un error inesperado."
}