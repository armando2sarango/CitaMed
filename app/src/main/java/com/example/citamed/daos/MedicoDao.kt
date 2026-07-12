package com.example.citamed.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.citamed.data.Medico

@Dao
interface MedicoDao {

    @Insert
    suspend fun insertar(medico: Medico)

    // Trae un médico por su id. Útil al mostrar el resumen de la cita.
    @Query("SELECT * FROM medico WHERE id = :medicoId LIMIT 1")
    suspend fun obtenerPorId(medicoId: String): Medico?
}