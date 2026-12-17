package com.mcmovil.care

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.mcmovil.care.data.repository.Repositorio
import com.mcmovil.care.ui.navigation.AppNavegacion
import com.mcmovil.care.ui.theme.MCmovilCareTheme
import com.mcmovil.care.viewmodel.FabricaViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Se arma el Repositorio y la fábrica una vez; los ViewModels los reciben por constructor
        val fabrica = FabricaViewModel(Repositorio(applicationContext))

        setContent {
            MCmovilCareTheme {
                AppNavegacion(fabrica)
            }
        }
    }
}