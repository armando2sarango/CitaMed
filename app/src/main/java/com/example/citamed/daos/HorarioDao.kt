package com.example.citamed.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.citamed.data.Horario

@Dao
interface HorarioDao {

    @Insert
    suspend fun insertar(horario: Horario)

    @Query("SELECT * FROM horario WHERE id = :id")
    suspend fun obtenerPorId(id: String): Horario?

    // Trae los horarios de un médico para una especialidad concreta.
    // Con esto sabes qué días/horas atiende ese médico en esa especialidad.
    @Query("SELECT * FROM horario WHERE doctor_id = :medicoId AND especialidad_id = :especialidadId")
    suspend fun obtenerPorMedicoYEspecialidad(medicoId: String, especialidadId: String): List<Horario>
}