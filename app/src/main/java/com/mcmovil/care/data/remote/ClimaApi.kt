package com.mcmovil.care.data.remote

import com.mcmovil.care.model.ClimaResponse
import retrofit2.http.GET
import retrofit2.http.Query

// Interfaz hacia una API PÚBLICA de terceros (no es nuestra, solo se puede leer)
interface ClimaApi {

    // Por defecto consulta Santiago de Chile
    @GET("v1/forecast")
    suspend fun climaActual(
        @Query("latitude") latitud: Double = -33.45,
        @Query("longitude") longitud: Double = -70.66,
        @Query("current_weather") actual: Boolean = true
    ): ClimaResponse
}