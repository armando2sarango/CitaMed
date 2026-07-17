package com.example.citamed.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.citamed.data.Cita

@Dao
interface CitaDao {

    @Insert
    suspend fun insertar(cita: Cita)


    @Query("""
        SELECT * FROM cita
        WHERE usuario_id = :usuarioId
          AND estado = 'PENDIENTE'
          AND fecha >= :ahora
        ORDER BY fecha ASC
    """)
    suspend fun obtenerCitasPendientes(usuarioId: String, ahora: Long): List<Cita>


    @Query("""
        SELECT * FROM cita
        WHERE usuario_id = :usuarioId
          AND (estado <> 'PENDIENTE' OR fecha < :ahora)
        ORDER BY fecha DESC
    """)
    suspend fun obtenerHistorial(usuarioId: String, ahora: Long): List<Cita>

    @Query("UPDATE cita SET estado = 'CANCELADA', updated_at = :ahora WHERE id = :citaId")
    suspend fun cancelar(citaId: String, ahora: Long)


    @Query("""
        SELECT COUNT(*) FROM cita
        WHERE horario_id = :horarioId
          AND fecha = :fecha
          AND estado <> 'CANCELADA'
    """)
    suspend fun contarCitasEnHorario(horarioId: String, fecha: Long): Int


    @Query("SELECT * FROM cita WHERE usuario_id = :usuarioId ORDER BY fecha DESC")
    suspend fun obtenerCitasDeUsuario(usuarioId: String): List<Cita>
}