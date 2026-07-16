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
                        CitaMed &middot; Este es un correo automático, por favor no responda a este mensaje.
                    </p>
                </div>
            </div>
        </div>
    """.trimIndent()

    /**
     * Fila de dato para las tarjetas de resumen.
     * Va con <table> porque Outlook de escritorio ignora buena parte del CSS
     * de los <div>, y las tablas sí las respeta.
     */
    private fun fila(etiqueta: String, valor: String): String = """
        <tr>
            <td style="padding: 10px 0; border-bottom: 1px solid $FONDO_APP;">
                <div style="color: $TEXTO_GRIS; font-size: 13px;">$etiqueta</div>
                <div style="color: $AZUL_NOCHE; font-size: 16px; font-weight: bold;">$valor</div>
            </td>
        </tr>
    """.trimIndent()

    // 1. Bienvenida al registrarse
    suspend fun enviarBienvenida(destinatario: String, nombre: String) {
        val contenido = """
            <h2 style="color: $AZUL_NOCHE; margin-top: 0;">Bienvenido a CitaMed, $nombre</h2>
            <p style="color: $TEXTO_GRIS; font-size: 15px; line-height: 1.6;">
                Su cuenta ya está lista. Desde ahora puede agendar sus citas médicas
                desde la aplicación y consultarlas cuando quiera.
            </p>
            <div style="margin-top: 24px; padding: 16px; background-color: $FONDO_APP; border-radius: 8px; border-left: 4px solid $AZUL_MARCA;">
                <p style="color: $AZUL_NOCHE; font-size: 14px; margin: 0; line-height: 1.5;">
                    Para agendar su primera cita, abra la aplicación y toque
                    <b>"Agendar mi cita"</b>. Son solo tres pasos.
                </p>
            </div>
        """.trimIndent()

        enviar(destinatario, "Bienvenido a CitaMed", plantillaBase(AZUL_MARCA, contenido))
    }

    // 2. Código para restablecer contraseña
    suspend fun enviarCodigoRecuperacion(destinatario: String, codigo: String) {
        val contenido = """
            <h2 style="color: $AZUL_NOCHE; margin-top: 0;">Recuperación de contraseña</h2>
            <p style="color: $TEXTO_GRIS; font-size: 15px; line-height: 1.6;">
                Use el siguiente código para restablecer su contraseña:
            </p>
            <div style="text-align: center; margin: 28px 0;">
                <span style="display: inline-block; font-size: 32px; font-weight: bold; letter-spacing: 6px;
                             color: $AZUL_NOCHE; background-color: $AZUL_CLARO; padding: 14px 24px; border-radius: 10px;">
                    $codigo
                </span>
            </div>
            <p style="color: $TEXTO_GRIS; font-size: 13px; text-align: center; line-height: 1.5;">
                Este código vence en 15 minutos.<br/>
                Si usted no pidió cambiar su contraseña, puede ignorar este correo.
            </p>
        """.trimIndent()

        enviar(destinatario, "Código de recuperación - CitaMed", plantillaBase(AZUL_MARCA, contenido))
    }

    // 3. Confirmación de que la contraseña fue cambiada
    suspend fun enviarConfirmacionCambioPassword(destinatario: String, nombre: String) {
        val contenido = """
            <h2 style="color: $AZUL_NOCHE; margin-top: 0;">Su contraseña fue actualizada</h2>
            <p style="color: $TEXTO_GRIS; font-size: 15px; line-height: 1.6;">
                Hola $nombre, su contraseña se cambió correctamente.
            </p>
            <div style="margin-top: 20px; padding: 14px 16px; background-color: #EAFBF4; border-radius: 8px; border-left: 4px solid $VERDE_CONFIRMACION;">
                <p style="color: $VERDE_CONFIRMACION; font-size: 13px; margin: 0; font-weight: 600; line-height: 1.5;">
                    Si usted no hizo este cambio, comuníquese con nosotros de inmediato.
                </p>
            </div>
        """.trimIndent()

        enviar(destinatario, "Su contraseña fue actualizada", plantillaBase(VERDE_CONFIRMACION, contenido))
    }

    // 4. Confirmación de cita agendada
    suspend fun enviarConfirmacionCita(
        destinatario: String,
        nombre: String,
        especialidad: String,
        medico: String,
        fecha: String,
        hora: String,
        lugar: String,
        consultorio: String
    ) {
        val contenido = """
            <h2 style="color: $AZUL_NOCHE; margin-top: 0;">Su cita fue agendada</h2>
            <p style="color: $TEXTO_GRIS; font-size: 15px; line-height: 1.6;">
                Hola $nombre, su cita quedó reservada. Guarde este correo por si lo necesita.
            </p>

            <table style="width: 100%; border-collapse: collapse; margin-top: 20px;">
                ${fila("Especialidad", especialidad)}
                ${fila("Su médico", medico)}
                ${fila("Fecha del turno", fecha)}
                ${fila("Hora del turno", hora)}
                ${fila("Lugar", "$lugar<br/><span style=\"color: $TEXTO_GRIS; font-size: 14px; font-weight: normal;\">$consultorio</span>")}
            </table>

            <div style="margin-top: 24px; padding: 16px; background-color: #EAFBF4; border-radius: 8px; border-left: 4px solid $VERDE_CONFIRMACION;">
                <p style="color: $AZUL_NOCHE; font-size: 14px; margin: 0; line-height: 1.5;">
                    Le enviaremos un recordatorio el día anterior a su cita.
                    Si no puede asistir, cancélela desde la aplicación en <b>"Mis citas"</b>.
                </p>
            </div>
        """.trimIndent()

        enviar(destinatario, "Su cita en CitaMed - $fecha", plantillaBase(VERDE_SUAVE, contenido))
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