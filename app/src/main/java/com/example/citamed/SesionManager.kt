package com.example.citamed

import android.content.Context


object SesionManager {

    private const val ARCHIVO = "sesion_citamed"
    private const val K_ID = "user_id"
    private const val K_EMAIL = "user_email"
    private const val K_NOMBRE = "user_nombre"
    private const val K_APELLIDO = "user_apellido"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)

    fun guardar(
        context: Context,
        id: String,
        email: String,
        nombre: String,
        apellido: String
    ) {
        prefs(context).edit()
            .putString(K_ID, id)
            .putString(K_EMAIL, email)
            .putString(K_NOMBRE, nombre)
            .putString(K_APELLIDO, apellido)
            .apply()
    }

    fun haySesion(context: Context): Boolean =
        !prefs(context).getString(K_ID, null).isNullOrEmpty()

    fun id(context: Context): String = prefs(context).getString(K_ID, "") ?: ""
    fun email(context: Context): String = prefs(context).getString(K_EMAIL, "") ?: ""
    fun nombre(context: Context): String = prefs(context).getString(K_NOMBRE, "") ?: ""
    fun apellido(context: Context): String = prefs(context).getString(K_APELLIDO, "") ?: ""

    /** Solo al tocar "Cerrar sesión". */
    fun cerrar(context: Context) {
        prefs(context).edit().clear().apply()
    }
}