package com.mcmovil.care.data.remote

import com.mcmovil.care.model.LoginRequest
import com.mcmovil.care.model.Usuario
import com.mcmovil.care.model.UsuarioNuevo
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Interfaz hacia el microservicio ms-usuarios (puerto 8081)
interface UsuarioApi {

    // Response<> permite leer el código HTTP (si es 401, la clave es incorrecta)
    @POST("api/auth/login")
    suspend fun login(@Body datos: LoginRequest): Response<Usuario>

    @GET("api/usuarios")
    suspend fun listar(): List<Usuario>

    @POST("api/usuarios")
    suspend fun crear(@Body usuario: UsuarioNuevo): Usuario

    @PUT("api/usuarios/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body usuario: UsuarioNuevo): Usuario

    @DELETE("api/usuarios/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>
}