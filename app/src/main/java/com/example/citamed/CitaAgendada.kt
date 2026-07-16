package com.example.citamed

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity

/**
 * Pantalla final. No es un paso del flujo: es el resultado.
 * Por eso no lleva barra de progreso.
 */
class CitaAgendada : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cita_agendada)

        // Datos de la cita
        findViewById<TextView>(R.id.txt_reEspecialidad).text =
            intent.getStringExtra("especialidad") ?: "-"
        findViewById<TextView>(R.id.txt_reMedico).text =
            intent.getStringExtra("medico") ?: "-"
        findViewById<TextView>(R.id.txt_reFecha).text =
            intent.getStringExtra("fecha") ?: "-"
        findViewById<TextView>(R.id.txt_reHora).text =
            intent.getStringExtra("hora") ?: "-"
        findViewById<TextView>(R.id.txt_reLugar).text =
            intent.getStringExtra("lugar") ?: "-"
        findViewById<TextView>(R.id.txt_reConsultorio).text =
            intent.getStringExtra("consultorio") ?: "-"

        findViewById<TextView>(R.id.txtAyuda).setOnClickListener {
            AyudaDialog.mostrar(
                this,
                "Su cita ya está reservada. Le enviamos los datos a su correo. Toque Listo para volver al inicio."
            )
        }

        findViewById<Button>(R.id.bt_listo).setOnClickListener { irAlInicio() }

        // El gesto "atrás" hace lo mismo que Listo:
        // no debe devolver a confirmar una cita ya agendada
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = irAlInicio()
        })
    }

    private fun irAlInicio() {
        val i = Intent(this, PaginaPrincipal::class.java)
        i.putExtra("USER_ID", intent.getStringExtra("USER_ID"))
        i.putExtra("USER_EMAIL", intent.getStringExtra("USER_EMAIL"))
        i.putExtra("USER_NOMBRE", intent.getStringExtra("USER_NOMBRE"))
        i.putExtra("USER_APELLIDO", intent.getStringExtra("USER_APELLIDO"))
        i.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(i)
        finish()
    }
}