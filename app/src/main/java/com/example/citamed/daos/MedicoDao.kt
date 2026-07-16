package com.example.citamed.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.citamed.data.Medico

@Dao
interface MedicoDao {

    @Insert
    suspend fun insertar(medico: Medico)

    @Query("SELECT * FROM medico WHERE id = :medicoId LIMIT 1")
    suspend fun obtenerPorId(medicoId: String): Medico?

    @Query("""
        SELECT DISTINCT m.* FROM medico m
        INNER JOIN medico_especialidad me ON me.medico_id = m.id
        WHERE me.especialidad_id = :especialidadId
          AND EXISTS (
              SELECT 1 FROM horario h
              WHERE h.doctor_id = m.id
                AND h.especialidad_id = :especialidadId
          )
        ORDER BY m.last_name, m.first_name
    """)
    suspend fun obtenerPorEspecialidad(especialidadId: String): List<Medico>
}