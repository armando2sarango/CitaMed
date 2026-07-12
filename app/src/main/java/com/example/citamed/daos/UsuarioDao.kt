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
}