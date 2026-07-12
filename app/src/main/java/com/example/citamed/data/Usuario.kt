package com.example.citamed.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "usuarios")
data class Usuario (
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val first_name: String,
    val second_name: String?,
    val last_name: String,
    val second_last_name: String?,
    val cedula: String,
    val direccion: String?,
    val fecha_nacimiento: String,
    val telefono: String,
    val email: String,
    val password: String,
    val created_at: Long = System.currentTimeMillis(),
    val updated_at: Long ?= System.currentTimeMillis()
)
