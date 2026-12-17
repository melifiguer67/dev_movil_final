package com.mcmovil.care.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mcmovil.care.data.repository.Repositorio
import com.mcmovil.care.model.Roles
import com.mcmovil.care.model.Usuario
import com.mcmovil.care.model.UsuarioNuevo
import com.mcmovil.care.util.Sesion
import com.mcmovil.care.util.Validador
import com.mcmovil.care.util.mensajeDeError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminUiState(
    val usuarios: List<Usuario> = emptyList(),
    val cargando: Boolean = false,
    val mensaje: String? = null,
    // Formulario de usuario (crear o editar)
    val editandoId: Long? = null,         // null = creando uno nuevo
    val nombre: String = "",
    val correo: String = "",
    val clave: String = "",
    val rol: String = Roles.CLIENTE,
    val errorNombre: String? = null,
    val errorCorreo: String? = null,
    val errorClave: String? = null
)

// Perfil administrador: gestiona perfiles (CRUD de usuarios contra ms-usuarios)
class AdminViewModel(private val repo: Repositorio) : ViewModel() {

    private val _estado = MutableStateFlow(AdminUiState())
    val estado: StateFlow<AdminUiState> = _estado.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true) }
            try {
                val lista = repo.listarUsuarios()
                _estado.update { it.copy(usuarios = lista, cargando = false) }
            } catch (e: Exception) {
                _estado.update { it.copy(cargando = false, mensaje = mensajeDeError(e)) }
            }
        }
    }

    fun onNombreChange(valor: String) {
        _estado.update { it.copy(nombre = valor, errorNombre = Validador.nombre(valor)) }
    }

    fun onCorreoChange(valor: String) {
        _estado.update { it.copy(correo = valor, errorCorreo = Validador.correo(valor)) }
    }

    fun onClaveChange(valor: String) {
        _estado.update { it.copy(clave = valor, errorClave = Validador.clave(valor)) }
    }

    fun onRolChange(valor: String) {
        _estado.update { it.copy(rol = valor) }
    }

    // Carga un usuario en el formulario para editarlo (la clave queda vacía)
    fun editar(usuario: Usuario) {
        _estado.update {
            it.copy(
                editandoId = usuario.id, nombre = usuario.nombre, correo = usuario.correo,
                clave = "", rol = usuario.rol,
                errorNombre = null, errorCorreo = null, errorClave = null
            )
        }
    }

    fun limpiarFormulario() {
        _estado.update {
            it.copy(
                editandoId = null, nombre = "", correo = "", clave = "", rol = Roles.CLIENTE,
                errorNombre = null, errorCorreo = null, errorClave = null
            )
        }
    }

    fun guardar() {
        val s = _estado.value
        val errorNombre = Validador.nombre(s.nombre)
        val errorCorreo = Validador.correo(s.correo)
        // Al editar, la clave es opcional: si queda vacía se conserva la anterior
        val errorClave = if (s.editandoId != null && s.clave.isBlank()) null else Validador.clave(s.clave)

        if (errorNombre != null || errorCorreo != null || errorClave != null) {
            _estado.update {
                it.copy(errorNombre = errorNombre, errorCorreo = errorCorreo, errorClave = errorClave)
            }
            return
        }

        viewModelScope.launch {
            try {
                repo.guardarUsuario(
                    s.editandoId,
                    UsuarioNuevo(s.nombre.trim(), s.correo.trim(), s.clave, s.rol)
                )
                limpiarFormulario()
                _estado.update { it.copy(mensaje = "Usuario guardado") }
                cargar()
            } catch (e: Exception) {
                _estado.update { it.copy(mensaje = mensajeDeError(e)) }
            }
        }
    }

    fun eliminar(usuario: Usuario) {
        // Protección: el administrador no puede borrar su propia cuenta
        if (usuario.id == Sesion.usuario?.id) {
            _estado.update { it.copy(mensaje = "No puedes eliminar tu propia cuenta") }
            return
        }
        viewModelScope.launch {
            try {
                repo.eliminarUsuario(usuario.id)
                _estado.update { it.copy(mensaje = "Usuario eliminado") }
                cargar()
            } catch (e: Exception) {
                _estado.update { it.copy(mensaje = mensajeDeError(e)) }
            }
        }
    }

    fun mensajeMostrado() {
        _estado.update { it.copy(mensaje = null) }
    }
}