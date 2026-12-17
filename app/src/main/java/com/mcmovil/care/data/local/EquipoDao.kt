package com.mcmovil.care.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.mcmovil.care.model.Equipo
import kotlinx.coroutines.flow.Flow

@Dao
interface EquipoDao {

    // Recuperar: equipos de un cliente (Flow = la UI se actualiza sola si cambian los datos)
    @Query("SELECT * FROM equipos WHERE clienteId = :clienteId")
    fun obtenerPorCliente(clienteId: Long): Flow<List<Equipo>>

    // Recuperar: todos los equipos (para técnico y administrador)
    @Query("SELECT * FROM equipos")
    fun obtenerTodos(): Flow<List<Equipo>>

    // Recuperar: un equipo por id
    @Query("SELECT * FROM equipos WHERE id = :id")
    fun obtenerPorId(id: Long): Flow<Equipo?>

    // Insertar: si el id ya existe, lo reemplaza (útil al sincronizar con el backend)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(equipos: List<Equipo>)

    // Actualizar
    @Update
    suspend fun actualizar(equipo: Equipo)

    // Borrar todo (se usa antes de sincronizar de nuevo)
    @Query("DELETE FROM equipos")
    suspend fun borrarTodos()
}