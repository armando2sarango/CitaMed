package com.example.citamed.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.citamed.data.Especialidad

@Dao
interface EspecialidadDao {

    @Insert
    suspend fun insertar(especialidad: Especialidad)

    // Trae todas las especialidades, ordenadas por nombre. Para la pantalla de selección.
    @Query("SELECT * FROM especialidad ORDER BY nombre")
    suspend fun obtenerTodas(): List<Especialidad>

    @Query("SELECT * FROM especialidad WHERE id = :id")
    suspend fun obtenerPorId(id: String): Especialidad?

    // Cuenta cuántas hay. Sirve para no volver a precargar los datos si ya existen.
    @Query("SELECT COUNT(*) FROM especialidad")
    suspend fun contar(): Int
}