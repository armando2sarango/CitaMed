package com.example.citamed.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID


@Entity(tableName = "especialidad")
data class Especialidad (
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val nombre: String,
    val nombre_sencillo: String,
    val imagen: String,
    val created_at: Long = System.currentTimeMillis(),
    val updated_at: Long = System.currentTimeMillis()
)