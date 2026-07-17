package com.example.citamed.data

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
