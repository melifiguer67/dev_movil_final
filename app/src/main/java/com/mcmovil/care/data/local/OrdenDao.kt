package com.mcmovil.care.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.mcmovil.care.model.OrdenTrabajo
import kotlinx.coroutines.flow.Flow

@Dao
interface OrdenDao {

    // Historial de un equipo, de la más reciente a la más antigua
    @Query("SELECT * FROM ordenes WHERE equipoId = :equipoId ORDER BY fecha DESC")
    fun obtenerPorEquipo(equipoId: Long): Flow<List<OrdenTrabajo>>

    // Autorizaciones pendientes de un cliente (une órdenes con sus equipos)
    @Query(
        """SELECT o.* FROM ordenes o
           INNER JOIN equipos e ON o.equipoId = e.id
           WHERE e.clienteId = :clienteId AND o.estadoAutorizacion = 'PENDIENTE'"""
    )
    fun pendientesDeCliente(clienteId: Long): Flow<List<OrdenTrabajo>>

    // Todas las órdenes (técnico y administrador)
    @Query("SELECT * FROM ordenes ORDER BY fecha DESC")
    fun obtenerTodas(): Flow<List<OrdenTrabajo>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(ordenes: List<OrdenTrabajo>)

    // Actualizar: cambiar estado o responder una autorización
    @Update
    suspend fun actualizar(orden: OrdenTrabajo)

    @Query("DELETE FROM ordenes")
    suspend fun borrarTodas()
}