package com.example.citamed.data

import androidx.room.Entity

@Entity(
    tableName = "medico_especialidad",
    primaryKeys = ["medico_id", "especialidad_id"]
)
data class MedicoEspecialidad(
    val medico_id: String,
    val especialidad_id: String
)


