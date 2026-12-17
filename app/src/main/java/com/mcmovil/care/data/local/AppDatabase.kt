package com.mcmovil.care.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.mcmovil.care.model.Equipo
import com.mcmovil.care.model.OrdenTrabajo
import com.mcmovil.care.model.Solicitud

// Base de datos local (SQLite mediante Room). Lista las entidades y expone los DAO.
@Database(
    entities = [Equipo::class, OrdenTrabajo::class, Solicitud::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun equipoDao(): EquipoDao
    abstract fun ordenDao(): OrdenDao
    abstract fun solicitudDao(): SolicitudDao

    companion object {
        // Singleton: una sola instancia de la base de datos en toda la app
        @Volatile
        private var INSTANCIA: AppDatabase? = null

        fun obtener(context: Context): AppDatabase {
            return INSTANCIA ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mcmovil_care.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCIA = it }
            }
        }
    }
}