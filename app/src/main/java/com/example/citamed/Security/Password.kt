package com.example.citamed.Security

import org.mindrot.jbcrypt.BCrypt

object Password {
    // Genera el hash para guardar al registrar un usuario
    fun hashear(password: String): String {
        return BCrypt.hashpw(password, BCrypt.gensalt())
    }

    // Compara la contraseña escrita contra el hash guardado (para el login)
    fun verificar(password: String, hashGuardado: String): Boolean {
        return BCrypt.checkpw(password, hashGuardado)
    }
}