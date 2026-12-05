package com.dcsantiago567.monitoreopacientes.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.dcsantiago567.monitoreopacientes.view.PacientesScreen
import com.dcsantiago567.monitoreopacientes.view.ReportesScreen
import com.dcsantiago567.monitoreopacientes.view.SensoresScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    // Destino actual, para saber qué pestaña marcar como seleccionada
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destinoActual = backStackEntry?.destination

    Scaffold(
        bottomBar = {
            NavigationBar {
                pestanas.forEach { pantalla ->
                    val seleccionada =
                        destinoActual?.hierarchy?.any { it.route == pantalla.ruta } == true

                    NavigationBarItem(
                        selected = seleccionada,
                        onClick = {
                            navController.navigate(pantalla.ruta) {
                                // Vuelve a la pestaña inicial sin apilar pantallas
                                // y GUARDA el estado de la pestaña que se abandona
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                // Evita abrir dos copias de la misma pestaña
                                launchSingleTop = true
                                // RESTAURA el estado guardado al volver a la pestaña
                                restoreState = true
                            }
                        },
                        icon = { Icon(pantalla.icono, contentDescription = pantalla.titulo) },
                        label = { Text(pantalla.titulo) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Pantalla.Sensores.ruta,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Pantalla.Sensores.ruta) { SensoresScreen() }
            composable(Pantalla.Pacientes.ruta) { PacientesScreen() }
            composable(Pantalla.Reportes.ruta) { ReportesScreen() }
        }
    }
}