package com.mcmovil.care.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mcmovil.care.data.repository.Repositorio
import com.mcmovil.care.model.Equipo
import com.mcmovil.care.model.Solicitud
import com.mcmovil.care.util.Sesion
import com.mcmovil.care.util.Validador
import com.mcmovil.care.util.mensajeDeError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

// Estado del formulario "Nueva solicitud"
data class SolicitudUiState(
    val equipoId: Long = 0,
    val titulo: String = "",
    val descripcion: String = "",
    val fotoUri: String? = null,          // evidencia (cámara o galería), opcional
    val errorEquipo: String? = null,
    val errorTitulo: String? = null,
    val errorDescripcion: String? = null,
    val errorGeneral: String? = null,
    val enviando: Boolean = false,
    val enviada: Boolean = false
)

class SolicitudViewModel(private val repo: Repositorio) : ViewModel() {

    private val usuario = requireNotNull(Sesion.usuario) { "No hay sesión iniciada" }

    private val _form = MutableStateFlow(SolicitudUiState())
    val form: StateFlow<SolicitudUiState> = _form.asStateFlow()

    // Equipos para elegir en el formulario, y lista de solicitudes ya registradas
    val equipos: StateFlow<List<Equipo>> = repo.equipos(usuario)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val solicitudes: StateFlow<List<Solicitud>> = repo.solicitudes(usuario)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Validación en vivo, campo por campo
    fun onEquipoChange(id: Long) {
        _form.update { it.copy(equipoId = id, errorEquipo = Validador.equipo(id)) }
    }

    fun onTituloChange(valor: String) {
        _form.update { it.copy(titulo = valor, errorTitulo = Validador.titulo(valor)) }
    }

    fun onDescripcionChange(valor: String) {
        _form.update { it.copy(descripcion = valor, errorDescripcion = Validador.descripcion(valor)) }
    }

    // La foto viene de la cámara o la galería (parte 8)
    fun onFotoChange(uri: String?) {
        _form.update { it.copy(fotoUri = uri) }
    }

    fun enviar() {
        val f = _form.value
        val errorEquipo = Validador.equipo(f.equipoId)
        val errorTitulo = Validador.titulo(f.titulo)
        val errorDescripcion = Validador.descripcion(f.descripcion)

        if (errorEquipo != null || errorTitulo != null || errorDescripcion != null) {
            _form.update {
                it.copy(errorEquipo = errorEquipo, errorTitulo = errorTitulo, errorDescripcion = errorDescripcion)
            }
            return
        }

        viewModelScope.launch {
            _form.update { it.copy(enviando = true, errorGeneral = null) }
            try {
                repo.crearSolicitud(
                    Solicitud(
                        clienteId = usuario.id,
                        equipoId = f.equipoId,
                        titulo = f.titulo.trim(),
                        descripcion = f.descripcion.trim(),
                        fotoUri = f.fotoUri,
                        fecha = LocalDate.now().toString()
                    )
                )
                _form.value = SolicitudUiState(enviada = true)   // formulario limpio + aviso de éxito
            } catch (e: Exception) {
                _form.update { it.copy(enviando = false, errorGeneral = mensajeDeError(e)) }
            }
        }
    }

    fun eliminar(solicitud: Solicitud) {
        viewModelScope.launch {
            try {
                repo.eliminarSolicitud(solicitud)
            } catch (e: Exception) {
                _form.update { it.copy(errorGeneral = mensajeDeError(e)) }
            }
        }
    }

    // La pantalla llama a esto después de mostrar el aviso de éxito
    fun reiniciarFormulario() {
        _form.value = SolicitudUiState()
    }
}