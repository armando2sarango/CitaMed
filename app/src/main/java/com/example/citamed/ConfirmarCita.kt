package com.example.citamed

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.Button
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ConfirmarCita : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_confirmar_cita)

        //RECUPERAR LOS TEXTVIEW
        val txtEspecialidad = findViewById<TextView>(R.id.txt_reEspecialidad)
        val txtFecha = findViewById<TextView>(R.id.txt_reFecha)
        val txtHora = findViewById<TextView>(R.id.txt_reHora)
        val txtLugar = findViewById<TextView>(R.id.txt_reLugar)

        val btnConfirmar = findViewById<Button>(R.id.bt_confirmar)

        //RECUPERAR LOS DATOS
        val userId = intent.getStringExtra("USER_ID") ?: ""

        val horarioId = intent.getStringExtra("HORARIO_ID") ?: ""

        val especialidad = intent.getStringExtra("ESPECIALIDAD") ?: ""

        val medico = intent.getStringExtra("MEDICO") ?: ""

        val consultorio = intent.getStringExtra("CONSULTORIO") ?: ""

        val fechaMillis = intent.getLongExtra("FECHA", 0)

        //CONVERSION DE FECHA
        val fecha = Date(fechaMillis)

        val formatoFecha = SimpleDateFormat(
            "EEEE dd 'de' MMMM yyyy",
            Locale("es", "ES")
        )

        val formatoHora = SimpleDateFormat(
            "hh:mm aaaa",
            Locale("es", "ES")
        )

        //MOSTRAR INFORMACION
        txtEspecialidad.text = especialidad
        txtFecha.text = formatoFecha.format(fecha)
        txtHora.text = formatoHora.format(fecha)
        txtLugar.text = consultorio


    }
}