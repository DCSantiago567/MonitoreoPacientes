package com.dcsantiago567.monitoreopacientes.view

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.dcsantiago567.monitoreopacientes.model.LecturaSensor
import java.util.Locale
import kotlin.math.abs

private const val TAG = "SensoresScreen"

@Composable
fun SensoresScreen() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Acceso al hardware mediante SensorManager
    val sensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }
    val acelerometro = remember { sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }

    // Estado que se dibuja en pantalla
    var lectura by remember { mutableStateOf(LecturaSensor()) }
    var sensorActivo by remember { mutableStateOf(false) }

    /*
     * DisposableEffect:
     *  - Al ENTRAR a la pestaña se registra el listener (vía ON_RESUME).
     *  - Al MINIMIZAR la app (ON_PAUSE) se libera; al volver (ON_RESUME) se reactiva.
     *  - Al CAMBIAR de pestaña, la pantalla sale de la composición y onDispose lo libera.
     */
    DisposableEffect(lifecycleOwner, acelerometro) {
        var registrado = false

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                lectura = LecturaSensor(
                    x = event.values[0],
                    y = event.values[1],
                    z = event.values[2]
                )
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        fun activarSensor() {
            if (acelerometro != null && !registrado) {
                sensorManager.registerListener(listener, acelerometro, SensorManager.SENSOR_DELAY_UI)
                registrado = true
                sensorActivo = true
                Log.d(TAG, "Acelerómetro REGISTRADO")
            }
        }

        fun liberarSensor() {
            if (registrado) {
                sensorManager.unregisterListener(listener)
                registrado = false
                sensorActivo = false
                Log.d(TAG, "Acelerómetro LIBERADO")
            }
        }

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> activarSensor()
                Lifecycle.Event.ON_PAUSE -> liberarSensor()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            liberarSensor()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Monitoreo Físico",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Acelerómetro del dispositivo en tiempo real (m/s²)",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (acelerometro == null) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Este dispositivo no tiene acelerómetro.",
                    modifier = Modifier.padding(16.dp)
                )
            }
            return@Column
        }

        EstadoSensorCard(sensorActivo = sensorActivo, nombreSensor = acelerometro.name)

        EjeCard(nombre = "Eje X", valor = lectura.x, color = MaterialTheme.colorScheme.primary)
        EjeCard(nombre = "Eje Y", valor = lectura.y, color = MaterialTheme.colorScheme.secondary)
        EjeCard(nombre = "Eje Z", valor = lectura.z, color = MaterialTheme.colorScheme.tertiary)

        MagnitudCard(magnitud = lectura.magnitud)
    }
}

@Composable
private fun EstadoSensorCard(sensorActivo: Boolean, nombreSensor: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = if (sensorActivo) "● Sensor activo" else "○ Sensor en pausa",
                color = if (sensorActivo) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = nombreSensor,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EjeCard(nombre: String, valor: Float, color: Color) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = nombre, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = String.format(Locale.US, "%.2f", valor),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            // Barra centrada: -20 m/s² → vacía, 0 → mitad, +20 m/s² → llena
            LinearProgressIndicator(
                progress = { ((valor + 20f) / 40f).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth(),
                color = color
            )
        }
    }
}

@Composable
private fun MagnitudCard(magnitud: Float) {
    // En reposo la magnitud ≈ 9.81 m/s² (solo la gravedad)
    val (estado, colorEstado) = when {
        magnitud > 20f -> "Movimiento brusco / posible caída" to MaterialTheme.colorScheme.error
        abs(magnitud - SensorManager.GRAVITY_EARTH) < 1.5f -> "Paciente en reposo" to Color(0xFF2E7D32)
        else -> "Paciente en movimiento" to MaterialTheme.colorScheme.primary
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Magnitud total", style = MaterialTheme.typography.titleMedium)
            Text(
                text = String.format(Locale.US, "%.2f m/s²", magnitud),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = estado, color = colorEstado, fontWeight = FontWeight.SemiBold)
        }
    }
}