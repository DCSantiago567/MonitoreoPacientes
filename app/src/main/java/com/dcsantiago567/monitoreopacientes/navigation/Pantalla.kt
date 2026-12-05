package com.dcsantiago567.monitoreopacientes.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Pestañas principales de la aplicación.
 * Cada una tiene su ruta (para el NavHost), un título y un ícono (para la NavigationBar).
 */
sealed class Pantalla(
    val ruta: String,
    val titulo: String,
    val icono: ImageVector
) {
    data object Sensores : Pantalla("sensores", "Sensores", Icons.Filled.Favorite)
    data object Pacientes : Pantalla("pacientes", "Pacientes", Icons.Filled.Person)
    data object Reportes : Pantalla("reportes", "Reportes", Icons.AutoMirrored.Filled.List)
}

/** Lista de pestañas en el orden en que aparecen en la barra inferior. */
val pestanas: List<Pantalla> = listOf(
    Pantalla.Sensores,
    Pantalla.Pacientes,
    Pantalla.Reportes
)