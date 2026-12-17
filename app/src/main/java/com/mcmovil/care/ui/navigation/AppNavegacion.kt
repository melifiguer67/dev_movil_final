package com.mcmovil.care.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.mcmovil.care.ui.screens.AutorizacionesScreen
import com.mcmovil.care.ui.screens.DetalleEquipoScreen
import com.mcmovil.care.ui.screens.EquiposScreen
import com.mcmovil.care.ui.screens.LoginScreen
import com.mcmovil.care.ui.screens.NuevaSolicitudScreen
import com.mcmovil.care.ui.screens.SolicitudesScreen
import com.mcmovil.care.ui.screens.UsuariosScreen
import com.mcmovil.care.util.Sesion
import com.mcmovil.care.viewmodel.AdminViewModel
import com.mcmovil.care.viewmodel.AuthViewModel
import com.mcmovil.care.viewmodel.EquiposViewModel
import com.mcmovil.care.viewmodel.FabricaViewModel
import com.mcmovil.care.viewmodel.SolicitudViewModel

// Entrega el ViewModel guardado en el grafo "principal". Así todas las pantallas de la sesión
// comparten la misma instancia, y al cerrar sesión se destruye junto con el grafo.
@Composable
private inline fun <reified VM : ViewModel> vmPrincipal(
    nav: NavHostController,
    entrada: NavBackStackEntry,
    fabrica: FabricaViewModel
): VM {
    val padre = remember(entrada) { nav.getBackStackEntry(Rutas.PRINCIPAL) }
    return viewModel(viewModelStoreOwner = padre, factory = fabrica)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavegacion(fabrica: FabricaViewModel) {
    val nav = rememberNavController()
    val snackbar = remember { SnackbarHostState() }

    // Ruta actual: decide qué barras se muestran y qué título lleva la barra superior
    val entradaActual by nav.currentBackStackEntryAsState()
    val ruta = entradaActual?.destination?.route

    val items = itemsPorRol(Sesion.usuario?.rol)
    val esPrincipal = items.any { it.ruta == ruta }
    val esSecundaria = ruta == Rutas.DETALLE_RUTA || ruta == Rutas.NUEVA_SOLICITUD

    val titulo = when {
        esPrincipal -> items.first { it.ruta == ruta }.titulo
        ruta == Rutas.DETALLE_RUTA -> "Detalle del equipo"
        ruta == Rutas.NUEVA_SOLICITUD -> "Nueva solicitud"
        else -> ""
    }

    Scaffold(
        topBar = {
            if (esPrincipal || esSecundaria) {
                TopAppBar(
                    title = { Text(titulo) },
                    navigationIcon = {
                        if (esSecundaria) {
                            IconButton(onClick = { nav.popBackStack() }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                            }
                        }
                    },
                    actions = {
                        if (esPrincipal) {
                            IconButton(onClick = {
                                // Primero se navega al login (destruye el grafo) y luego se limpia la sesión
                                nav.navigate(Rutas.LOGIN) {
                                    popUpTo(Rutas.PRINCIPAL) { inclusive = true }
                                }
                                Sesion.cerrar()
                            }) {
                                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Cerrar sesión")
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary,
                        navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                        actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        },
        bottomBar = {
            if (esPrincipal) {
                NavigationBar {
                    items.forEach { item ->
                        NavigationBarItem(
                            selected = ruta == item.ruta,
                            onClick = {
                                nav.navigate(item.ruta) {
                                    popUpTo(Rutas.EQUIPOS) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icono, contentDescription = item.titulo) },
                            label = { Text(item.titulo) }
                        )
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { relleno ->

        NavHost(
            navController = nav,
            startDestination = Rutas.LOGIN,
            modifier = Modifier.padding(relleno)
        ) {

            // ---------- Login ----------
            composable(Rutas.LOGIN) {
                val vm: AuthViewModel = viewModel(factory = fabrica)
                LoginScreen(vm = vm, onLoginExitoso = {
                    nav.navigate(Rutas.PRINCIPAL) {
                        popUpTo(Rutas.LOGIN) { inclusive = true }   // el login sale del historial
                    }
                })
            }

            // ---------- Pantallas con sesión iniciada ----------
            navigation(startDestination = Rutas.EQUIPOS, route = Rutas.PRINCIPAL) {

                composable(Rutas.EQUIPOS) { entrada ->
                    val vm: EquiposViewModel = vmPrincipal(nav, entrada, fabrica)
                    EquiposScreen(
                        vm = vm,
                        snackbar = snackbar,
                        onAbrirDetalle = { id -> nav.navigate(Rutas.detalle(id)) }
                    )
                }

                composable(
                    route = Rutas.DETALLE_RUTA,
                    arguments = listOf(navArgument("equipoId") { type = NavType.LongType })
                ) { entrada ->
                    val vm: EquiposViewModel = vmPrincipal(nav, entrada, fabrica)
                    val equipoId = entrada.arguments?.getLong("equipoId") ?: 0L
                    DetalleEquipoScreen(equipoId = equipoId, vm = vm, snackbar = snackbar)
                }

                composable(Rutas.AUTORIZACIONES) { entrada ->
                    val vm: EquiposViewModel = vmPrincipal(nav, entrada, fabrica)
                    AutorizacionesScreen(vm = vm, snackbar = snackbar)
                }

                composable(Rutas.SOLICITUDES) { entrada ->
                    val vm: SolicitudViewModel = vmPrincipal(nav, entrada, fabrica)
                    SolicitudesScreen(vm = vm, onNueva = { nav.navigate(Rutas.NUEVA_SOLICITUD) })
                }

                composable(Rutas.NUEVA_SOLICITUD) { entrada ->
                    val vm: SolicitudViewModel = vmPrincipal(nav, entrada, fabrica)
                    NuevaSolicitudScreen(vm = vm, onListo = { nav.popBackStack() })
                }

                composable(Rutas.USUARIOS) { entrada ->
                    val vm: AdminViewModel = vmPrincipal(nav, entrada, fabrica)
                    UsuariosScreen(vm = vm, snackbar = snackbar)
                }
            }
        }
    }
}