package com.dcsantiago567.monitoreopacientes.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Tabla "pacientes" en SQLite.
 * El documento es único: no se pueden registrar dos pacientes con el mismo documento.
 */
@Entity(
    tableName = "pacientes",
    indices = [Index(value = ["documento"], unique = true)]
)
data class PacienteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val documento: String,
    val edad: Int,
    val diagnostico: String,
    val fechaRegistro: Long = System.currentTimeMillis()
)