package com.example.citamed.email

import android.util.Log
import com.example.citamed.BuildConfig

class EmailService {

    private val from = "${BuildConfig.RESEND_FROM_NAME} <${BuildConfig.RESEND_FROM_EMAIL}>"
    private val auth = "Bearer ${BuildConfig.RESEND_API_KEY}"

    companion object {
        private const val LOGO_URL = "https://i.imgur.com/ms4VdSC.png"

        // Paleta de marca
        private const val AZUL_NOCHE = "#042C53"
        private const val AZUL_MARCA = "#185FA5"
        private const val AZUL_CLARO = "#85B7EB"
        private const val VERDE_CONFIRMACION = "#1D9E75"
        private const val VERDE_SUAVE = "#5DCAA5"
        private const val FONDO_APP = "#F0F7FF"
        private const val BLANCO = "#FFFFFF"
        private const val TEXTO_GRIS = "#5F5E5A"
    }

    // Envoltorio común: header con logo + footer, para no repetir en cada correo
    private fun plantillaBase(colorAcento: String, contenido: String): String = """
        <div style="background-color: $FONDO_APP; padding: 32px 16px; font-family: 'Segoe UI', Arial, sans-serif;">
            <div style="max-width: 480px; margin: 0 auto; background-color: $BLANCO; border-radius: 12px; overflow: hidden; box-shadow: 0 2px 8px rgba(4,44,83,0.08);">
                
                <!-- Header con logo -->
                <div style="background-color: $AZUL_NOCHE; padding: 24px; text-align: center;">
                    <img src="$LOGO_URL" alt="CitaMed" style="height: 48px;" />
                </div>

                <!-- Barra de acento -->
                <div style="height: 4px; background-color: $colorAcento;"></div>

                <!-- Contenido -->
                <div style="padding: 32px 28px;">
                    $contenido
                </div>

                <!-- Footer -->
                <div style="background-color: $FONDO_APP; padding: 16px 28px; text-align: center;">
                    <p style="color: $TEXTO_GRIS; font-size: 12px; margin: 0;">
                        CitaMed &middot; Este es un correo automático, no respondas a este mensaje.
                    </p>
                </div>
            </div>
        </div>
    """.trimIndent()

    // 1. Bienvenida al registrarse
    suspend fun enviarBienvenida(destinatario: String, nombre: String) {
        val contenido = """
            <h2 style="color: $AZUL_NOCHE; margin-top: 0;">¡Bienvenido a CitaMed, $nombre!</h2>
            <p style="color: $TEXTO_GRIS; font-size: 15px; line-height: 1.5;">
                Tu cuenta fue creada exitosamente. Ya puedes agendar tus citas médicas desde la app,
                consultar especialistas y llevar el control de tus consultas en un solo lugar.
            </p>
            <div style="margin-top: 24px; padding: 16px; background-color: $FONDO_APP; border-radius: 8px; border-left: 4px solid $AZUL_MARCA;">
                <p style="color: $AZUL_NOCHE; font-size: 14px; margin: 0;">
                    💡 Tip: agenda tu primera cita desde la sección "Especialidades" en la app.
                </p>
            </div>
        """.trimIndent()

        enviar(destinatario, "¡Bienvenido a CitaMed!", plantillaBase(AZUL_MARCA, contenido))
    }

    // 2. Código para restablecer contraseña
    suspend fun enviarCodigoRecuperacion(destinatario: String, codigo: String) {
        val contenido = """
            <h2 style="color: $AZUL_NOCHE; margin-top: 0;">Recuperación de contraseña</h2>
            <p style="color: $TEXTO_GRIS; font-size: 15px; line-height: 1.5;">
                Usa el siguiente código para restablecer tu contraseña:
            </p>
            <div style="text-align: center; margin: 28px 0;">
                <span style="display: inline-block; font-size: 32px; font-weight: bold; letter-spacing: 6px;
                             color: $AZUL_NOCHE; background-color: $AZUL_CLARO; padding: 14px 24px; border-radius: 10px;">
                    $codigo
                </span>
            </div>
            <p style="color: $TEXTO_GRIS; font-size: 13px; text-align: center;">
                Este código expira en 15 minutos. Si no solicitaste esto, ignora el correo.
            </p>
        """.trimIndent()

        enviar(destinatario, "Código de recuperación - CitaMed", plantillaBase(AZUL_MARCA, contenido))
    }

    // 3. Confirmación de que la contraseña fue cambiada
    suspend fun enviarConfirmacionCambioPassword(destinatario: String, nombre: String) {
        val contenido = """
            <h2 style="color: $AZUL_NOCHE; margin-top: 0;">Contraseña actualizada ✓</h2>
            <p style="color: $TEXTO_GRIS; font-size: 15px; line-height: 1.5;">
                Hola $nombre, tu contraseña fue cambiada exitosamente.
            </p>
            <div style="margin-top: 20px; padding: 14px 16px; background-color: #EAFBF4; border-radius: 8px; border-left: 4px solid $VERDE_CONFIRMACION;">
                <p style="color: $VERDE_CONFIRMACION; font-size: 13px; margin: 0; font-weight: 600;">
                    Si no realizaste este cambio, contacta a soporte de inmediato.
                </p>
            </div>
        """.trimIndent()

        enviar(destinatario, "Tu contraseña fue actualizada", plantillaBase(VERDE_CONFIRMACION, contenido))
    }

    // 4. Confirmación de cita agendada
    suspend fun enviarConfirmacionCita(destinatario: String, fecha: String, consultorio: Int) {
        val contenido = """
            <h2 style="color: $AZUL_NOCHE; margin-top: 0;">Cita confirmada ✓</h2>
            <p style="color: $TEXTO_GRIS; font-size: 15px; line-height: 1.5;">
                Tu cita fue agendada exitosamente. Aquí los detalles:
            </p>
            <div style="margin-top: 20px; padding: 18px; background-color: $FONDO_APP; border-radius: 8px;">
                <p style="color: $AZUL_NOCHE; font-size: 14px; margin: 4px 0;"><b>📅 Fecha:</b> $fecha</p>
                <p style="color: $AZUL_NOCHE; font-size: 14px; margin: 4px 0;"><b>🏥 Consultorio:</b> $consultorio</p>
            </div>
        """.trimIndent()

        enviar(destinatario, "Confirmación de cita - CitaMed", plantillaBase(VERDE_SUAVE, contenido))
    }

    private suspend fun enviar(destinatario: String, asunto: String, html: String) {
        try {
            val response = RetrofitInstance.resendApi.enviarCorreo(
                auth = auth,
                body = ResendEmailRequest(from, listOf(destinatario), asunto, html)
            )
            if (!response.isSuccessful) {
                Log.e("EmailService", "Error ${response.code()}: ${response.errorBody()?.string()}")
            }
        } catch (e: Exception) {
            Log.e("EmailService", "Fallo al enviar correo", e)
        }
    }
}