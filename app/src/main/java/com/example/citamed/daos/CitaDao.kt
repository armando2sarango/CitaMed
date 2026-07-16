package com.example.citamed.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.citamed.data.Cita

@Dao
interface CitaDao {

    @Insert
    suspend fun insertar(cita: Cita)

    /**
     * MIS CITAS: pendientes que todavía no han pasado.
     * La más próxima primero, que es la que el usuario necesita ver.
     */
    @Query("""
        SELECT * FROM cita
        WHERE usuario_id = :usuarioId
          AND estado = 'PENDIENTE'
          AND fecha >= :ahora
        ORDER BY fecha ASC
    """)
    suspend fun obtenerCitasPendientes(usuarioId: String, ahora: Long): List<Cita>

    /**
     * HISTORIAL: canceladas, asistidas, y las pendientes cuya fecha ya pasó.
     * Sin esa última condición, una cita que nadie marcó se queda para siempre
     * en "Mis citas" aunque haya sido hace meses.
     */
    @Query("""
        SELECT * FROM cita
        WHERE usuario_id = :usuarioId
          AND (estado <> 'PENDIENTE' OR fecha < :ahora)
        ORDER BY fecha DESC
    """)
    suspend fun obtenerHistorial(usuarioId: String, ahora: Long): List<Cita>

    /** Cancelar libera el turno para otras personas (ver contarCitasEnHorario). */
    @Query("UPDATE cita SET estado = 'CANCELADA', updated_at = :ahora WHERE id = :citaId")
    suspend fun cancelar(citaId: String, ahora: Long)

    /**
     * Disponibilidad. Las canceladas NO ocupan el turno.
     */
    @Query("""
        SELECT COUNT(*) FROM cita
        WHERE horario_id = :horarioId
          AND fecha = :fecha
          AND estado <> 'CANCELADA'
    """)
    suspend fun contarCitasEnHorario(horarioId: String, fecha: Long): Int

    // Se mantiene por compatibilidad si alguna pantalla vieja la usa.
    @Query("SELECT * FROM cita WHERE usuario_id = :usuarioId ORDER BY fecha DESC")
    suspend fun obtenerCitasDeUsuario(usuarioId: String): List<Cita>
}