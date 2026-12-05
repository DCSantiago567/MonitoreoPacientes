package com.dcsantiago567.monitoreopacientes.model

import kotlin.math.sqrt

/**
 * Lectura del acelerómetro en un instante (unidades: m/s²).
 */
data class LecturaSensor(
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f
) {
    /** Magnitud total de la aceleración: √(x² + y² + z²). En reposo ≈ 9.81 m/s² (gravedad). */
    val magnitud: Float
        get() = sqrt(x * x + y * y + z * z)
}