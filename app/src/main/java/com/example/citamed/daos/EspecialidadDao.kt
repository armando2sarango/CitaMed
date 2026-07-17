package com.example.citamed.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.citamed.data.Especialidad

@Dao
interface EspecialidadDao {

    @Insert
    suspend fun insertar(especialidad: Especialidad)

    // Trae todas las especialidades, ordenadas por nombre.
    @Query("SELECT * FROM especialidad ORDER BY nombre")
    suspend fun obtenerTodas(): List<Especialidad>

    @Query("SELECT * FROM especialidad WHERE id = :id")
    suspend fun obtenerPorId(id: String): Especialidad?


    @Query("SELECT COUNT(*) FROM especialidad")
    suspend fun contar(): Int
}