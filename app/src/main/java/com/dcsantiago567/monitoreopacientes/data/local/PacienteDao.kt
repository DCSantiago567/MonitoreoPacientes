package com.dcsantiago567.monitoreopacientes.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PacienteDao {

    /** Inserta un paciente. Si el documento ya existe, lanza una excepción (ABORT). */
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(paciente: PacienteEntity)

    /** Consulta reactiva: emite una nueva lista cada vez que la tabla cambia. */
    @Query("SELECT * FROM pacientes ORDER BY fechaRegistro DESC")
    fun obtenerTodos(): Flow<List<PacienteEntity>>

    /** Elimina un paciente específico. */
    @Delete
    suspend fun eliminar(paciente: PacienteEntity)
}