package com.example.citamed.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID


@Entity(tableName = "medico")
data class Medico (
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val first_name: String,
    val second_name: String,
    val last_name: String,
    val second_last_name: String,
    val email: String,
    val created_at: Long = System.currentTimeMillis(),
    val updated_at: Long = System.currentTimeMillis(),
    val cellphone:Int,
    val sede: String,
    val consultorio: Int
)