package com.dcsantiago567.monitoreopacientes.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dcsantiago567.monitoreopacientes.data.remote.RetrofitClient
import com.dcsantiago567.monitoreopacientes.model.Reporte
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class ReportesViewModel : ViewModel() {

    private val api = RetrofitClient.api

    // Estado de la lista remota (Cargando / Exito / Error)
    private val _uiState = MutableStateFlow<ReportesUiState>(ReportesUiState.Cargando)
    val uiState: StateFlow<ReportesUiState> = _uiState.asStateFlow()

    // Estado del formulario de publicación
    var titulo by mutableStateOf("")
        private set
    var contenido by mutableStateOf("")
        private set
    var enviando by mutableStateOf(false)
        private set
    var mensajeEnvio by mutableStateOf<String?>(null)
        private set
    var envioConError by mutableStateOf(false)
        private set

    init {
        cargarReportes()
    }

    fun onTituloChange(valor: String) {
        titulo = valor
        mensajeEnvio = null
    }

    fun onContenidoChange(valor: String) {
        contenido = valor
        mensajeEnvio = null
    }

    /** GET con corrutinas: alterna entre Cargando → Exito o Error. */
    fun cargarReportes() {
        viewModelScope.launch {
            _uiState.value = ReportesUiState.Cargando
            _uiState.value = try {
                ReportesUiState.Exito(api.obtenerReportes())
            } catch (e: IOException) {
                ReportesUiState.Error("Sin conexión a internet. Revisa tu red e inténtalo de nuevo.")
            } catch (e: HttpException) {
                ReportesUiState.Error("Error del servidor (código ${e.code()}).")
            }
        }
    }

    /** POST con corrutinas: publica un nuevo reporte. */
    fun publicarReporte() {
        if (titulo.isBlank() || contenido.isBlank()) {
            envioConError = true
            mensajeEnvio = "Completa el título y el contenido del reporte"
            return
        }

        viewModelScope.launch {
            enviando = true
            try {
                val creado = api.publicarReporte(
                    Reporte(usuarioId = 1, titulo = titulo.trim(), contenido = contenido.trim())
                )

                // JSONPlaceholder simula la creación (no la guarda), así que
                // agregamos el reporte devuelto al inicio de la lista local.
                val estadoActual = _uiState.value
                if (estadoActual is ReportesUiState.Exito) {
                    _uiState.value = ReportesUiState.Exito(listOf(creado) + estadoActual.reportes)
                }

                envioConError = false
                mensajeEnvio = "Reporte publicado con éxito (id ${creado.id})"
                titulo = ""
                contenido = ""
            } catch (e: IOException) {
                envioConError = true
                mensajeEnvio = "No se pudo publicar: sin conexión a internet"
            } catch (e: HttpException) {
                envioConError = true
                mensajeEnvio = "No se pudo publicar: error del servidor (${e.code()})"
            } finally {
                enviando = false
            }
        }
    }
}