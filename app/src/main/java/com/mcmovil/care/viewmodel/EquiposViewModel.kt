package com.mcmovil.care.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mcmovil.care.data.repository.Repositorio
import com.mcmovil.care.model.ClimaActual
import com.mcmovil.care.model.Equipo
import com.mcmovil.care.model.OrdenTrabajo
import com.mcmovil.care.model.Roles
import com.mcmovil.care.model.Usuario
import com.mcmovil.care.util.Sesion
import com.mcmovil.care.util.mensajeDeError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EquiposUiState(
    val cargando: Boolean = false,
    val error: String? = null,          // problema al sincronizar
    val mensaje: String? = null,        // aviso de una acción (ej: "Cotización aprobada")
    val clima: ClimaActual? = null,     // dato de la API externa
    val errorClima: String? = null
)

class EquiposViewModel(private val repo: Repositorio) : ViewModel() {

    val usuario: Usuario = requireNotNull(Sesion.usuario) { "No hay sesión iniciada" }

    private val _estado = MutableStateFlow(EquiposUiState())
    val estado: StateFlow<EquiposUiState> = _estado.asStateFlow()

    // Lista de equipos desde Room: la pantalla se redibuja sola cuando cambian los datos
    val equipos: StateFlow<List<Equipo>> = repo.equipos(usuario)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Autorizaciones pendientes: solo tienen sentido para el cliente
    val pendientes: StateFlow<List<OrdenTrabajo>> =
        (if (usuario.rol == Roles.CLIENTE) repo.autorizacionesPendientes(usuario.id)
        else flowOf(emptyList<OrdenTrabajo>()))
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Para la pantalla de detalle
    fun equipo(id: Long): Flow<Equipo?> = repo.equipo(id)
    fun ordenes(equipoId: Long): Flow<List<OrdenTrabajo>> = repo.ordenesDeEquipo(equipoId)

    init {
        sincronizar()
        cargarClima()
    }

    // Descarga de los microservicios y guarda en Room
    fun sincronizar() {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, error = null) }
            try {
                repo.sincronizar(usuario)
                _estado.update { it.copy(cargando = false) }
            } catch (e: Exception) {
                // Si falla la red, la app sigue mostrando lo último guardado en Room
                _estado.update {
                    it.copy(cargando = false, error = "Mostrando datos guardados. " + mensajeDeError(e))
                }
            }
        }
    }

    // Consume la API externa (Open-Meteo)
    fun cargarClima() {
        viewModelScope.launch {
            try {
                val clima = repo.clima()
                _estado.update { it.copy(clima = clima, errorClima = null) }
            } catch (e: Exception) {
                _estado.update { it.copy(errorClima = "No se pudo obtener el clima") }
            }
        }
    }

    // Cliente: aprobar o rechazar una cotización
    fun responderAutorizacion(orden: OrdenTrabajo, aprobar: Boolean) {
        viewModelScope.launch {
            try {
                repo.responderAutorizacion(orden, aprobar)
                val texto = if (aprobar) "Cotización aprobada" else "Cotización rechazada"
                _estado.update { it.copy(mensaje = texto) }
            } catch (e: Exception) {
                _estado.update { it.copy(mensaje = mensajeDeError(e)) }
            }
        }
    }

    // Técnico: cambiar el estado de una atención
    fun cambiarEstado(orden: OrdenTrabajo, nuevoEstado: String) {
        viewModelScope.launch {
            try {
                repo.cambiarEstado(orden, nuevoEstado)
                _estado.update { it.copy(mensaje = "Estado actualizado a $nuevoEstado") }
            } catch (e: Exception) {
                _estado.update { it.copy(mensaje = mensajeDeError(e)) }
            }
        }
    }

    // La pantalla llama a esto después de mostrar el mensaje
    fun mensajeMostrado() {
        _estado.update { it.copy(mensaje = null) }
    }
}