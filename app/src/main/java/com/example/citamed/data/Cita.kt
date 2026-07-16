package com.example.citamed.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

object EstadoCita {
    const val PENDIENTE = "PENDIENTE"
    const val ASISTIO = "ASISTIO"
    const val CANCELADA = "CANCELADA"
}

@Entity(tableName = "cita")
data class Cita (
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val usuario_id: String,
    val horario_id: String,
    val consultorio: Int,
    val fecha: Long = System.currentTimeMillis(),
    val estado: String = EstadoCita.PENDIENTE,
    val created_at: Long = System.currentTimeMillis(),
    val updated_at: Long = System.currentTimeMillis()
)