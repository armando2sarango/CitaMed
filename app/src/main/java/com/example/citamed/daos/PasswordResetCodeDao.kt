package com.example.citamed.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.citamed.data.PasswordResetCode

@Dao
interface PasswordResetCodeDao {

    @Insert
    suspend fun insert(codigo: PasswordResetCode)

    @Query("""
        SELECT * FROM password_reset_codes 
        WHERE usuario_id = :usuarioId AND codigo = :codigo AND usado = 0
        ORDER BY created_at DESC LIMIT 1
    """)
    suspend fun buscarCodigoValido(usuarioId: String, codigo: String): PasswordResetCode?

    @Query("UPDATE password_reset_codes SET usado = 1 WHERE id = :id")
    suspend fun marcarComoUsado(id: String)

    @Query("DELETE FROM password_reset_codes WHERE usuario_id = :usuarioId")
    suspend fun eliminarCodigosDeUsuario(usuarioId: String)
}