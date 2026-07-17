package com.example.citamed.Security

import org.mindrot.jbcrypt.BCrypt

object Password {
    fun hashear(password: String): String {
        return BCrypt.hashpw(password, BCrypt.gensalt())
    }

    fun verificar(password: String, hashGuardado: String): Boolean {
        return BCrypt.checkpw(password, hashGuardado)
    }
}