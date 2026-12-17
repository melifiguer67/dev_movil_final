package com.mcmovil.care.model

import com.google.gson.annotations.SerializedName

// Respuesta de Open-Meteo. @SerializedName conecta el nombre del JSON con el nombre en Kotlin.
data class ClimaResponse(
    @SerializedName("current_weather") val actual: ClimaActual
)

data class ClimaActual(
    val temperature: Double,          // grados Celsius
    val windspeed: Double,            // km/h
    @SerializedName("weathercode") val codigo: Int
)