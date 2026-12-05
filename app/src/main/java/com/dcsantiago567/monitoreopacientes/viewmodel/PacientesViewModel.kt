package com.dcsantiago567.monitoreopacientes.viewmodel

import android.app.Application
import android.database.sqlite.SQLiteConstraintException
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dcsantiago567.monitoreopacientes.data.local.AppDatabase
import com.dcsantiago567.monitoreopacientes.data.local.PacienteEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PacientesViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.obtenerInstancia(application).pacienteDao()

    /** Lista persistente expuesta como StateFlow (se actualiza sola gracias al Flow del DAO). */
    val pacientes: StateFlow<List<PacienteEntity>> = dao.obtenerTodos()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // ---- Estado del formulario (sobrevive al cambio de pestaña) ----
    var nombre by mutableStateOf("")
        private set
    var documento by mutableStateOf("")
        private set
    var edad by mutableStateOf("")
        private set
    var diagnostico by mutableStateOf("")
        private set
    var mensajeError by mutableStateOf<String?>(null)
        private set

    fun onNombreChange(valor: String) {
        nombre = valor
        mensajeError = null
    }

    fun onDocumentoChange(valor: String) {
        if (valor.all { it.isDigit() } && valor.length <= 15) {
            documento = valor
            mensajeError = null
        }
    }

    fun onEdadChange(valor: String) {
        if (valor.all { it.isDigit() } && valor.length <= 3) {
            edad = valor
            mensajeError = null
        }
    }

    fun onDiagnosticoChange(valor: String) {
        diagnostico = valor
    }

    /** Valida el formulario e inserta el paciente en SQLite. */
    fun guardarPaciente() {
        val edadNumero = edad.toIntOrNull()

        when {
            nombre.isBlank() -> mensajeError = "Ingresa el nombre del paciente"
            documento.isBlank() -> mensajeError = "Ingresa el documento"
            edadNumero == null || edadNumero !in 0..120 -> mensajeError = "Ingresa una edad válida (0 a 120)"
            else -> viewModelScope.launch {
                try {
                    dao.insertar(
                        PacienteEntity(
                            nombre = nombre.trim(),
                            documento = documento.trim(),
                            edad = edadNumero,
                            diagnostico = diagnostico.trim()
                        )
                    )
                    limpiarFormulario()
                } catch (e: SQLiteConstraintException) {
                    mensajeError = "Ya existe un paciente con el documento $documento"
                }
            }
        }
    }

    fun eliminarPaciente(paciente: PacienteEntity) {
        viewModelScope.launch {
            dao.eliminar(paciente)
        }
    }

    private fun limpiarFormulario() {
        nombre = ""
        documento = ""
        edad = ""
        diagnostico = ""
        mensajeError = null
    }
}