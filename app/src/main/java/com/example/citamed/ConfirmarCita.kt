package com.example.citamed

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.lifecycleScope
import com.example.citamed.Database.CitaMedDatabase
import com.example.citamed.data.Cita
import com.example.citamed.email.EmailService
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Paso 3 de 3: el usuario revisa el resumen y confirma.
 * Al confirmar se guarda la cita y se pasa a CitaAgendada.
 */
class ConfirmarCita : AppCompatActivity() {

    private lateinit var db: CitaMedDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_confirmar_cita)
        db = CitaMedDatabase.getInstance(this)

        // Con enableEdgeToEdge el pie quedaba debajo de la barra de gestos
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { _, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            findViewById<View>(R.id.footerContainer).updatePadding(bottom = dp(24) + barras.bottom)
            insets
        }

        // ── DATOS RECIBIDOS ──
        val userId = intent.getStringExtra("USER_ID") ?: ""
        val userEmail = intent.getStringExtra("USER_EMAIL") ?: ""
        val userNombre = intent.getStringExtra("USER_NOMBRE") ?: ""
        val userApellido = intent.getStringExtra("USER_APELLIDO") ?: ""

        val horarioId = intent.getStringExtra("HORARIO_ID") ?: ""
        val especialidad = intent.getStringExtra("ESPECIALIDAD") ?: ""
        val medico = intent.getStringExtra("MEDICO") ?: ""
        val sede = intent.getStringExtra("SEDE") ?: ""
        val consultorio = intent.getIntExtra("CONSULTORIO", 0)   // número, no texto
        val textoConsultorio = "Consultorio $consultorio"
        val fechaMillis = intent.getLongExtra("FECHA", 0)

        // ── FORMATOS ──
        val fecha = Date(fechaMillis)
        val es = Locale("es", "ES")

        val textoFecha = SimpleDateFormat("EEEE dd 'de' MMMM 'de' yyyy", es)
            .format(fecha)
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(es) else it.toString() }

        val textoHora = SimpleDateFormat("hh:mm a", es).format(fecha)

        // ── MOSTRAR ──
        findViewById<TextView>(R.id.txt_reEspecialidad).text = especialidad
        findViewById<TextView>(R.id.txt_reMedico).text = medico
        findViewById<TextView>(R.id.txt_reFecha).text = textoFecha
        findViewById<TextView>(R.id.txt_reHora).text = textoHora
        findViewById<TextView>(R.id.txt_reLugar).text = sede
        findViewById<TextView>(R.id.txt_reConsultorio).text = textoConsultorio

        // ── PIE ──
        findViewById<TextView>(R.id.txtRegresar).setOnClickListener { finish() }
        findViewById<TextView>(R.id.txtAyuda).setOnClickListener {
            AyudaDialog.mostrar(
                this,
                "Revise que los datos estén correctos. Si algo está mal, toque Regresar. Si todo está bien, toque Confirmar cita."
            )
        }

        // ── CONFIRMAR ──
        val btnConfirmar = findViewById<Button>(R.id.bt_confirmar)
        btnConfirmar.setOnClickListener {
            btnConfirmar.isEnabled = false
            btnConfirmar.text = "Guardando..."

            lifecycleScope.launch {
                val resultado = withContext(Dispatchers.IO) {
                    try {
                        // Alguien más pudo tomar esta hora mientras el usuario revisaba
                        if (db.citaDao().contarCitasEnHorario(horarioId, fechaMillis) > 0) {
                            "OCUPADO"
                        } else {
                            db.citaDao().insertar(
                                Cita(
                                    usuario_id = userId,
                                    horario_id = horarioId,
                                    consultorio = consultorio,
                                    fecha = fechaMillis
                                )
                            )
                            "OK"
                        }
                    } catch (e: Exception) {
                        "ERROR"
                    }
                }

                when (resultado) {
                    "OK" -> {
                        if (userEmail.isNotEmpty()) {
                            CoroutineScope(Dispatchers.IO).launch {
                                EmailService().enviarConfirmacionCita(
                                    destinatario = userEmail,
                                    nombre = userNombre,
                                    especialidad = especialidad,
                                    medico = medico,
                                    fecha = textoFecha,
                                    hora = textoHora,
                                    lugar = sede,
                                    consultorio = textoConsultorio
                                )
                            }
                        }
                        val i = Intent(this@ConfirmarCita, CitaAgendada::class.java)
                        i.putExtra("USER_ID", userId)
                        i.putExtra("USER_EMAIL", userEmail)
                        i.putExtra("USER_NOMBRE", userNombre)
                        i.putExtra("USER_APELLIDO", userApellido)
                        i.putExtra("especialidad", especialidad)
                        i.putExtra("medico", medico)
                        i.putExtra("fecha", textoFecha)
                        i.putExtra("hora", textoHora)
                        i.putExtra("lugar", sede)
                        i.putExtra("consultorio", textoConsultorio)
                        startActivity(i)
                        finish()   // no se puede volver a confirmar la misma cita
                    }

                    "OCUPADO" -> {
                        btnConfirmar.isEnabled = true
                        btnConfirmar.text = "✔  Confirmar cita"
                        Snackbar.make(
                            findViewById(android.R.id.content),
                            "Esa hora acaba de ser tomada. Toque Regresar y elija otra.",
                            Snackbar.LENGTH_LONG
                        ).show()
                    }

                    else -> {
                        btnConfirmar.isEnabled = true
                        btnConfirmar.text = "✔  Confirmar cita"
                        Snackbar.make(
                            findViewById(android.R.id.content),
                            "No pudimos guardar su cita. Intente de nuevo.",
                            Snackbar.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}