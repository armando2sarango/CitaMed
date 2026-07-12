package com.example.citamed.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID
@Entity(tableName = "horario")
data class Horario (
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val doctor_id: String,
    val especialidad_id: String,
    val dia: String,
    val start_date: Long = System.currentTimeMillis(),
    val end_date: Long = System.currentTimeMillis()
)