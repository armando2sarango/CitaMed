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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.citamed.Database.CitaMedDatabase
import com.example.citamed.data.Cita
import com.google.android.material.snackbar.Snackbar
import android.content.Intent
import androidx.lifecycle.lifecycleScope

class ConfirmarCita : AppCompatActivity() {
    private lateinit var db: CitaMedDatabase
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_confirmar_cita)
        db = CitaMedDatabase.getInstance(this)

        //RECUPERAR LOS TEXTVIEW
        val txtEspecialidad = findViewById<TextView>(R.id.txt_reEspecialidad)
        val txtFecha = findViewById<TextView>(R.id.txt_reFecha)
        val txtHora = findViewById<TextView>(R.id.txt_reHora)
        val txtLugar = findViewById<TextView>(R.id.txt_reLugar)

        //RECUPERAR LOS DATOS
        val userId = intent.getStringExtra("USER_ID") ?: ""
        val userEmail = intent.getStringExtra("USER_EMAIL") ?: ""
        val userNombre = intent.getStringExtra("USER_NOMBRE") ?: ""
        val userApellido = intent.getStringExtra("USER_APELLIDO") ?: ""

        val horarioId = intent.getStringExtra("HORARIO_ID") ?: ""
        val especialidad = intent.getStringExtra("ESPECIALIDAD") ?: ""
        val medico = intent.getStringExtra("MEDICO") ?: ""
        val consultorioID = intent.getStringExtra("CONSULTORIO") ?: ""
        val fechaMillis = intent.getLongExtra("FECHA", 0)


        val btnConfirmar = findViewById<Button>(R.id.bt_confirmar)
        btnConfirmar.setOnClickListener {

            btnConfirmar.isEnabled = false

            lifecycleScope.launch {

                withContext(Dispatchers.IO) {

                    db.citaDao().insertar(

                        Cita(
                            usuario_id = userId,
                            horario_id = horarioId,
                            consultorio = consultorioID.toIntOrNull() ?: 0,
                            fecha = fechaMillis
                        )

                    )

                }

                Snackbar.make(
                    findViewById(android.R.id.content),
                    "¡Cita agendada correctamente!",
                    Snackbar.LENGTH_LONG
                )
                    .setBackgroundTint(androidx.core.content.ContextCompat.getColor(this@ConfirmarCita, R.color.verde_confirmacion))
                    .setTextColor(androidx.core.content.ContextCompat.getColor(this@ConfirmarCita, R.color.blanco))
                    .addCallback(object : Snackbar.Callback() {

                        override fun onDismissed(
                            snackbar: Snackbar,
                            event: Int
                        ) {

                            val intent = Intent(
                                this@ConfirmarCita,
                                PaginaPrincipal::class.java
                            )

                            intent.putExtra("USER_ID", userId)
                            intent.putExtra("USER_EMAIL", userEmail) // Pasar el email de vuelta
                            intent.putExtra("USER_NOMBRE", userNombre)
                            intent.putExtra("USER_APELLIDO", userApellido)

                            intent.flags =
                                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                        Intent.FLAG_ACTIVITY_NEW_TASK

                            startActivity(intent)

                            finish()

                        }

                    })
                    .show()

            }

        }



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
        txtLugar.text = consultorioID


    }
}