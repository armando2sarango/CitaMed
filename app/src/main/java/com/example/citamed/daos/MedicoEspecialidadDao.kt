package com.example.citamed.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.citamed.data.Medico
import com.example.citamed.data.MedicoEspecialidad

@Dao
interface MedicoEspecialidadDao {

    @Insert
    suspend fun insertar(relacion: MedicoEspecialidad)

    // Dada una especialidad, trae los médicos que la atienden.
    // Se usa para asignar el médico automáticamente cuando el usuario elige especialidad.
    @Query("""
        SELECT m.* FROM medico m
        INNER JOIN medico_especialidad me ON m.id = me.medico_id
        WHERE me.especialidad_id = :especialidadId
    """)
    suspend fun obtenerMedicosPorEspecialidad(especialidadId: String): List<Medico>
}