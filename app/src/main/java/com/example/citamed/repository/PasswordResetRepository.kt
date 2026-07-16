package com.example.citamed.repository

import com.example.citamed.daos.PasswordResetCodeDao
import com.example.citamed.daos.UsuarioDao
import com.example.citamed.data.PasswordResetCode
import com.example.citamed.email.EmailService

class PasswordResetRepository(
    private val usuarioDao: UsuarioDao,
    private val codeDao: PasswordResetCodeDao,
    private val emailService: EmailService = EmailService()
) {

    suspend fun solicitarCodigo(email: String): Result<Unit> {
        val usuario = usuarioDao.buscarPorCorreo(email)
            ?: return Result.failure(Exception("No existe una cuenta con ese correo"))

        // 4 dígitos, siempre con ceros a la izquierda: 0007, no 7
        val codigo = (0..9999).random().toString().padStart(4, '0')
        val expiracion = System.currentTimeMillis() + (15 * 60 * 1000L)

        codeDao.eliminarCodigosDeUsuario(usuario.id)
        codeDao.insert(
            PasswordResetCode(usuario_id = usuario.id, codigo = codigo, expira_en = expiracion)
        )

        emailService.enviarCodigoRecuperacion(usuario.email, codigo)
        return Result.success(Unit)
    }

    /**
     * Solo comprueba que el código sirva. NO lo marca como usado:
     * si la persona abandona en la pantalla de contraseña, el código
     * debe seguir vivo para que pueda volver.
     */
    suspend fun validarCodigo(email: String, codigoIngresado: String): Result<Unit> {
        val usuario = usuarioDao.buscarPorCorreo(email)
            ?: return Result.failure(Exception("Usuario no encontrado"))

        val registro = codeDao.buscarCodigoValido(usuario.id, codigoIngresado)
            ?: return Result.failure(Exception("El código no es correcto. Revíselo e intente de nuevo."))

        if (registro.expira_en < System.currentTimeMillis()) {
            return Result.failure(Exception("El código ya venció. Pida uno nuevo."))
        }

        return Result.success(Unit)
    }

    /** Vuelve a validar y recién ahí quema el código y cambia la contraseña. */
    suspend fun cambiarPassword(
        email: String,
        codigoIngresado: String,
        nuevaPasswordHash: String
    ): Result<Unit> {
        val usuario = usuarioDao.buscarPorCorreo(email)
            ?: return Result.failure(Exception("Usuario no encontrado"))

        val registro = codeDao.buscarCodigoValido(usuario.id, codigoIngresado)
            ?: return Result.failure(Exception("El código no es correcto"))

        if (registro.expira_en < System.currentTimeMillis()) {
            return Result.failure(Exception("El código ya venció. Pida uno nuevo."))
        }

        codeDao.marcarComoUsado(registro.id)
        usuarioDao.actualizarPassword(usuario.id, nuevaPasswordHash)
        emailService.enviarConfirmacionCambioPassword(usuario.email, usuario.first_name)

        return Result.success(Unit)
    }
}