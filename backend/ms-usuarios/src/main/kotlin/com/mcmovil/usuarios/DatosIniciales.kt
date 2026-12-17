package com.mcmovil.usuarios

import com.mcmovil.usuarios.model.Usuario
import com.mcmovil.usuarios.repository.UsuarioRepository
import org.springframework.boot.CommandLineRunner
import org.springframework.stereotype.Component

// Se ejecuta al iniciar el servicio y carga usuarios ficticios
@Component
class DatosIniciales(private val repo: UsuarioRepository) : CommandLineRunner {
    override fun run(vararg args: String) {
        if (repo.count() == 0L) {
            repo.saveAll(
                listOf(
                    Usuario(nombre = "Camila Rojas", correo = "cliente@mc.cl", clave = "1234", rol = "CLIENTE"),
                    Usuario(nombre = "Diego Pérez", correo = "cliente2@mc.cl", clave = "1234", rol = "CLIENTE"),
                    Usuario(nombre = "Tomás Soto", correo = "tecnico@mc.cl", clave = "1234", rol = "TECNICO"),
                    Usuario(nombre = "Admin MCmovil", correo = "admin@mc.cl", clave = "1234", rol = "ADMIN")
                )
            )
        }
    }
}