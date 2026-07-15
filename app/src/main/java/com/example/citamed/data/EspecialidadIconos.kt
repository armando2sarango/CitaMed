package com.example.citamed.data

// Mapea el campo "imagen" de Especialidad (que hoy es solo una clave de texto,
// no un recurso drawable real) a un emoji para mostrar en las tarjetas de selección.
object EspecialidadIconos {

    fun obtenerEmoji(especialidad: Especialidad): String {
        return when (especialidad.imagen) {
            "ic_medicina" -> "🩺"
            "ic_corazon" -> "❤️"
            "ic_ojos" -> "👁️"
            "ic_dentista" -> "🦷"
            "ic_huesos" -> "🦴"
            "ic_ninos" -> "👶"
            "ic_piel" -> "🧴"
            "ic_mujer" -> "🌸"
            else -> "🏥"
        }
    }
}
