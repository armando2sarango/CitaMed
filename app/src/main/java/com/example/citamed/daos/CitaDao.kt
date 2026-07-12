package com.example.citamed.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.citamed.data.Cita

@Dao
interface CitaDao {

    @Insert
    suspend fun insertar(cita: Cita)

    // Para "Mis citas": trae las citas de un usuario, las más recientes primero.
    @Query("SELECT * FROM cita WHERE usuario_id = :usuarioId ORDER BY created_at DESC")
    suspend fun obtenerCitasDeUsuario(usuarioId: String): List<Cita>

    // Para calcular disponibilidad: cuenta si ya hay una cita en ese horario y fecha.
    @Query("SELECT COUNT(*) FROM cita WHERE horario_id = :horarioId AND fecha = :fecha")
    suspend fun contarCitasEnHorario(horarioId: String, fecha: Long): Int
}