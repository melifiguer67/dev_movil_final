package com.mcmovil.care.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Crea los tres servicios una sola vez (object = singleton)
object RetrofitClient {

    // EMULADOR: 10.0.2.2 es el "localhost" de tu PC visto desde el emulador.
    // CELULAR FÍSICO: cambia HOST por la IP de tu PC, por ejemplo "192.168.1.50"
    private const val HOST = "10.0.2.2"

    private const val URL_USUARIOS = "http://$HOST:8081/"
    private const val URL_EQUIPOS = "http://$HOST:8082/"
    private const val URL_CLIMA = "https://api.open-meteo.com/"

    // Función auxiliar: arma un Retrofit para una URL base, con conversión JSON (Gson)
    private fun crear(urlBase: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(urlBase)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    // "by lazy": cada servicio se crea la primera vez que se usa
    val usuarioApi: UsuarioApi by lazy { crear(URL_USUARIOS).create(UsuarioApi::class.java) }
    val equipoApi: EquipoApi by lazy { crear(URL_EQUIPOS).create(EquipoApi::class.java) }
    val climaApi: ClimaApi by lazy { crear(URL_CLIMA).create(ClimaApi::class.java) }
}