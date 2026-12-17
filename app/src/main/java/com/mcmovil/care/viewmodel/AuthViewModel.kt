package com.mcmovil.care.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mcmovil.care.data.repository.Repositorio
import com.mcmovil.care.model.Usuario
import com.mcmovil.care.util.CredencialesInvalidasException
import com.mcmovil.care.util.Sesion
import com.mcmovil.care.util.Validador
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

// Todo lo que la pantalla de login necesita mostrar, en un solo objeto
data class LoginUiState(
    val correo: String = "",
    val clave: String = "",
    val errorCorreo: String? = null,
    val errorClave: String? = null,
    val errorGeneral: String? = null,
    val cargando: Boolean = false,
    val usuario: Usuario? = null          // si no es null, el login fue exitoso
)

class AuthViewModel(private val repo: Repositorio) : ViewModel() {

    // _estado se modifica solo aquí (privado); la pantalla recibe la copia de solo lectura
    private val _estado = MutableStateFlow(LoginUiState())
    val estado: StateFlow<LoginUiState> = _estado.asStateFlow()

    // Cada vez que el usuario escribe, se valida al instante
    fun onCorreoChange(valor: String) {
        _estado.update { it.copy(correo = valor, errorCorreo = Validador.correo(valor), errorGeneral = null) }
    }

    fun onClaveChange(valor: String) {
        _estado.update { it.copy(clave = valor, errorClave = Validador.clave(valor), errorGeneral = null) }
    }

    fun iniciarSesion() {
        val actual = _estado.value
        val errorCorreo = Validador.correo(actual.correo)
        val errorClave = Validador.clave(actual.clave)

        // Si hay errores de validación, no se llama a la red
        if (errorCorreo != null || errorClave != null) {
            _estado.update { it.copy(errorCorreo = errorCorreo, errorClave = errorClave) }
            return
        }

        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, errorGeneral = null) }
            try {
                val usuario = repo.login(actual.correo.trim(), actual.clave)
                Sesion.usuario = usuario
                _estado.update { it.copy(cargando = false, usuario = usuario) }
            } catch (e: CredencialesInvalidasException) {
                _estado.update { it.copy(cargando = false, errorGeneral = "Correo o clave incorrectos") }
            } catch (e: IOException) {
                _estado.update {
                    it.copy(cargando = false, errorGeneral = "No se pudo conectar con el servidor. ¿Están encendidos los microservicios?")
                }
            } catch (e: Exception) {
                _estado.update { it.copy(cargando = false, errorGeneral = "Ocurrió un error inesperado") }
            }
        }
    }
}