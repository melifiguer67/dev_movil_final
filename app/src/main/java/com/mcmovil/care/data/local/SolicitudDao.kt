package com.mcmovil.care.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.mcmovil.care.model.Solicitud
import kotlinx.coroutines.flow.Flow

@Dao
interface SolicitudDao {

    @Query("SELECT * FROM solicitudes WHERE clienteId = :clienteId ORDER BY id DESC")
    fun obtenerPorCliente(clienteId: Long): Flow<List<Solicitud>>

    @Query("SELECT * FROM solicitudes ORDER BY id DESC")
    fun obtenerTodas(): Flow<List<Solicitud>>

    // Insertar: devuelve el id generado
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(solicitud: Solicitud): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(solicitudes: List<Solicitud>)

    @Update
    suspend fun actualizar(solicitud: Solicitud)

    @Delete
    suspend fun eliminar(solicitud: Solicitud)

    @Query("DELETE FROM solicitudes")
    suspend fun borrarTodas()
}