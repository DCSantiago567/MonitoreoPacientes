package com.dcsantiago567.monitoreopacientes.viewmodel

import com.dcsantiago567.monitoreopacientes.model.Reporte

/** Estados posibles de la pantalla de reportes en red. */
sealed interface ReportesUiState {
    data object Cargando : ReportesUiState
    data class Exito(val reportes: List<Reporte>) : ReportesUiState
    data class Error(val mensaje: String) : ReportesUiState
}