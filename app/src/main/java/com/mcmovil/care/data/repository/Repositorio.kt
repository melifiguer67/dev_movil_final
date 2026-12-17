package com.mcmovil.care.data.repository

import android.content.Context
import com.mcmovil.care.data.local.AppDatabase
import com.mcmovil.care.data.remote.RetrofitClient
import com.mcmovil.care.model.ClimaActual
import com.mcmovil.care.model.Equipo
import com.mcmovil.care.model.LoginRequest
import com.mcmovil.care.model.OrdenTrabajo
import com.mcmovil.care.model.Roles
import com.mcmovil.care.model.Solicitud
import com.mcmovil.care.model.Usuario
import com.mcmovil.care.model.UsuarioNuevo
import com.mcmovil.care.util.CredencialesInvalidasException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import retrofit2.HttpException

// Único punto de acceso a datos: decide si algo viene de Room (local) o de Retrofit (red).
// Las pantallas leen SIEMPRE desde Room; la red solo sirve para sincronizar y modificar.
class Repositorio(context: Context) {

    private val db = AppDatabase.obtener(context)
    private val equipoDao = db.equipoDao()
    private val ordenDao = db.ordenDao()
    private val solicitudDao = db.solicitudDao()

    private val usuarioApi = RetrofitClient.usuarioApi
    private val equipoApi = RetrofitClient.equipoApi
    private val climaApi = RetrofitClient.climaApi

    // ---------------- LOGIN ----------------
    suspend fun login(correo: String, clave: String): Usuario {
        val respuesta = usuarioApi.login(LoginRequest(correo, clave))
        if (respuesta.code() == 401) throw CredencialesInvalidasException()
        return respuesta.body() ?: throw HttpException(respuesta)
    }

    // ---------------- SINCRONIZACIÓN: red -> Room ----------------
    suspend fun sincronizar(usuario: Usuario) {
        // El cliente solo descarga lo suyo; técnico y administrador descargan todo
        val soloCliente = if (usuario.rol == Roles.CLIENTE) usuario.id else null

        // Primero se pide todo a la red. Si algo falla aquí, lo guardado en Room no se toca.
        val equipos = equipoApi.equipos(soloCliente)
        val idsEquipos = equipos.map { it.id }.toSet()
        val ordenes = equipoApi.ordenes().filter { it.equipoId in idsEquipos }
        val solicitudes = equipoApi.solicitudes(soloCliente)

        // Recién ahora se reemplaza lo local
        equipoDao.borrarTodos()
        equipoDao.insertarTodos(equipos)
        ordenDao.borrarTodas()
        ordenDao.insertarTodas(ordenes)
        solicitudDao.borrarTodas()
        solicitudDao.insertarTodas(solicitudes)
    }

    // ---------------- LECTURAS DESDE ROOM ----------------
    fun equipos(usuario: Usuario): Flow<List<Equipo>> =
        if (usuario.rol == Roles.CLIENTE) equipoDao.obtenerPorCliente(usuario.id)
        else equipoDao.obtenerTodos()

    fun equipo(id: Long): Flow<Equipo?> = equipoDao.obtenerPorId(id)

    fun ordenesDeEquipo(equipoId: Long): Flow<List<OrdenTrabajo>> =
        ordenDao.obtenerPorEquipo(equipoId)

    fun autorizacionesPendientes(clienteId: Long): Flow<List<OrdenTrabajo>> =
        ordenDao.pendientesDeCliente(clienteId)

    fun solicitudes(usuario: Usuario): Flow<List<Solicitud>> =
        if (usuario.rol == Roles.CLIENTE) solicitudDao.obtenerPorCliente(usuario.id)
        else solicitudDao.obtenerTodas()

    // ---------------- MODIFICACIONES: microservicio + Room ----------------

    // Cliente: aprobar o rechazar una cotización
    suspend fun responderAutorizacion(orden: OrdenTrabajo, aprobar: Boolean) {
        val nueva = orden.copy(estadoAutorizacion = if (aprobar) "APROBADA" else "RECHAZADA")
        val guardada = equipoApi.actualizarOrden(orden.id, nueva)   // PUT al microservicio
        ordenDao.actualizar(guardada)                                // y se refleja en Room
    }

    // Técnico: cambiar el estado de la atención (afecta la orden y el equipo)
    suspend fun cambiarEstado(orden: OrdenTrabajo, nuevoEstado: String) {
        val ordenGuardada = equipoApi.actualizarOrden(orden.id, orden.copy(estado = nuevoEstado))
        ordenDao.actualizar(ordenGuardada)

        val equipo = equipoDao.obtenerPorId(orden.equipoId).first()
        if (equipo != null) {
            val equipoGuardado = equipoApi.actualizarEquipo(equipo.id, equipo.copy(estado = nuevoEstado))
            equipoDao.actualizar(equipoGuardado)
        }
    }

    // Cliente: registrar una solicitud (POST) y guardarla en Room
    suspend fun crearSolicitud(solicitud: Solicitud) {
        val guardada = equipoApi.crearSolicitud(solicitud)
        solicitudDao.insertar(guardada)
    }

    // Eliminar una solicitud (DELETE) y borrarla de Room
    suspend fun eliminarSolicitud(solicitud: Solicitud) {
        val respuesta = equipoApi.eliminarSolicitud(solicitud.id)
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
        solicitudDao.eliminar(solicitud)
    }

    // ---------------- API EXTERNA ----------------
    suspend fun clima(): ClimaActual = climaApi.climaActual().actual

    // ---------------- ADMINISTRADOR: usuarios (solo red, no se guardan en Room) ----------------
    suspend fun listarUsuarios(): List<Usuario> = usuarioApi.listar()

    suspend fun guardarUsuario(id: Long?, datos: UsuarioNuevo) {
        if (id == null) usuarioApi.crear(datos) else usuarioApi.actualizar(id, datos)
    }

    suspend fun eliminarUsuario(id: Long) {
        val respuesta = usuarioApi.eliminar(id)
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
    }
}