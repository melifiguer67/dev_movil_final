package com.mcmovil.care.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.mcmovil.care.data.repository.Repositorio

// Los ViewModels reciben el Repositorio por constructor; esta fábrica se los entrega.
class FabricaViewModel(private val repo: Repositorio) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val vm: ViewModel = when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> AuthViewModel(repo)
            modelClass.isAssignableFrom(EquiposViewModel::class.java) -> EquiposViewModel(repo)
            modelClass.isAssignableFrom(SolicitudViewModel::class.java) -> SolicitudViewModel(repo)
            modelClass.isAssignableFrom(AdminViewModel::class.java) -> AdminViewModel(repo)
            else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
        }
        return vm as T
    }
}