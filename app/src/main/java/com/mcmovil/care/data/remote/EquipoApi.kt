package com.mcmovil.care.data.remote

import com.mcmovil.care.model.Equipo
import com.mcmovil.care.model.OrdenTrabajo
import com.mcmovil.care.model.Solicitud
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Interfaz hacia el microservicio ms-equipos (puerto 8082)
interface EquipoApi {

    // ---- Equipos ----
    @GET("api/equipos")
    suspend fun equipos(@Query("clienteId") clienteId: Long? = null): List<Equipo>

    @POST("api/equipos")
    suspend fun crearEquipo(@Body equipo: Equipo): Equipo

    @PUT("api/equipos/{id}")
    suspend fun actualizarEquipo(@Path("id") id: Long, @Body equipo: Equipo): Equipo

    @DELETE("api/equipos/{id}")
    suspend fun eliminarEquipo(@Path("id") id: Long): Response<Unit>

    // ---- Órdenes (historial y autorizaciones) ----
    @GET("api/ordenes")
    suspend fun ordenes(): List<OrdenTrabajo>

    // Sirve para que el técnico cambie el estado y para que el cliente apruebe o rechace
    @PUT("api/ordenes/{id}")
    suspend fun actualizarOrden(@Path("id") id: Long, @Body orden: OrdenTrabajo): OrdenTrabajo

    // ---- Solicitudes ----
    @GET("api/solicitudes")
    suspend fun solicitudes(@Query("clienteId") clienteId: Long? = null): List<Solicitud>

    @POST("api/solicitudes")
    suspend fun crearSolicitud(@Body solicitud: Solicitud): Solicitud

    @PUT("api/solicitudes/{id}")
    suspend fun actualizarSolicitud(@Path("id") id: Long, @Body solicitud: Solicitud): Solicitud

    @DELETE("api/solicitudes/{id}")
    suspend fun eliminarSolicitud(@Path("id") id: Long): Response<Unit>
}