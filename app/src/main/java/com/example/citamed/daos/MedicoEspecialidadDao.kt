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


    @Query("""
        SELECT m.* FROM medico m
        INNER JOIN medico_especialidad me ON m.id = me.medico_id
        WHERE me.especialidad_id = :especialidadId
    """)
    suspend fun obtenerMedicosPorEspecialidad(especialidadId: String): List<Medico>
}