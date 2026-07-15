package com.example.citamed.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.citamed.data.Usuario

@Dao
interface UsuarioDao {

    @Insert
    suspend fun insertar(usuario: Usuario)

    // Trae al usuario por su correo. Se usa en el login y para validar el registro.
    @Query("SELECT * FROM usuarios WHERE email = :correo LIMIT 1")
    suspend fun buscarPorCorreo(correo: String): Usuario?

    @Query("SELECT * FROM usuarios WHERE email = :email LIMIT 1")
    suspend fun buscarPorEmail(email: String): Usuario?

    @Query("UPDATE usuarios SET password = :nuevaPassword WHERE id = :id")
    suspend fun actualizarPassword(id: String, nuevaPassword: String)
}