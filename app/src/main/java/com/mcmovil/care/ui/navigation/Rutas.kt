package com.mcmovil.care.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Group
import androidx.compose.ui.graphics.vector.ImageVector
import com.mcmovil.care.model.Roles

// Nombres de todas las rutas en un solo lugar (evita errores al escribir texto suelto)
object Rutas {
    const val LOGIN = "login"
    const val PRINCIPAL = "principal"          // grafo que agrupa las pantallas con sesión iniciada
    const val EQUIPOS = "equipos"
    const val AUTORIZACIONES = "autorizaciones"
    const val SOLICITUDES = "solicitudes"
    const val USUARIOS = "usuarios"
    const val NUEVA_SOLICITUD = "nueva_solicitud"
    const val DETALLE_RUTA = "detalle/{equipoId}"   // ruta con argumento

    fun detalle(equipoId: Long) = "detalle/$equipoId"
}

// Una pestaña de la barra inferior
data class ItemNav(val ruta: String, val titulo: String, val icono: ImageVector)

private val itemEquipos = ItemNav(Rutas.EQUIPOS, "Equipos", Icons.Filled.Devices)
private val itemAutorizaciones = ItemNav(Rutas.AUTORIZACIONES, "Autorizaciones", Icons.Filled.FactCheck)
private val itemSolicitudes = ItemNav(Rutas.SOLICITUDES, "Solicitudes", Icons.Filled.Build)
private val itemUsuarios = ItemNav(Rutas.USUARIOS, "Usuarios", Icons.Filled.Group)

// Control de acceso por perfil: cada rol ve solo sus pestañas
fun itemsPorRol(rol: String?): List<ItemNav> = when (rol) {
    Roles.CLIENTE -> listOf(itemEquipos, itemAutorizaciones, itemSolicitudes)
    Roles.TECNICO -> listOf(itemEquipos, itemSolicitudes)
    Roles.ADMIN -> listOf(itemEquipos, itemSolicitudes, itemUsuarios)
    else -> emptyList()
}