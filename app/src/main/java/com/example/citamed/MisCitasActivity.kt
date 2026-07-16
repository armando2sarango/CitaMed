package com.example.citamed

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.citamed.Database.CitaMedDatabase
import com.example.citamed.data.Cita
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * MIS CITAS: solo las pendientes que todavía no han pasado.
 * Las canceladas y las que ya pasaron viven en HistorialActivity.
 */
class MisCitasActivity : AppCompatActivity() {

    /** Une la cita con los datos que hay que ir a buscar a otras tablas. */
    private data class CitaDetalle(
        val cita: Cita,
        val medico: String,
        val especialidadSencilla: String,
        val especialidadTecnica: String,
        val sede: String
    )

    private lateinit var containerCitas: LinearLayout
    private lateinit var txtSinCitas: TextView
    private lateinit var db: CitaMedDatabase

    private var userId: String? = null
    private var userEmail: String? = null
    private var userNombre: String? = null
    private var userApellido: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mis_citas)

        db = CitaMedDatabase.getInstance(this)

        containerCitas = findViewById(R.id.containerCitas)
        txtSinCitas = findViewById(R.id.txtSinCitas)


        userId = intent.getStringExtra("USER_ID")
        userEmail = intent.getStringExtra("USER_EMAIL")
        userNombre = intent.getStringExtra("USER_NOMBRE")
        userApellido = intent.getStringExtra("USER_APELLIDO")


        setupBottomNavigation()
    }

    override fun onResume() {
        super.onResume()
        cargarCitas()
    }

    private fun cargarCitas() {
        val uid = userId ?: return

        lifecycleScope.launch {
            val detalles = withContext(Dispatchers.IO) {
                db.citaDao()
                    .obtenerCitasPendientes(uid, System.currentTimeMillis())
                    .map { cita ->
                        val horario = db.horarioDao().obtenerPorId(cita.horario_id)
                        val medico = horario?.let { db.medicoDao().obtenerPorId(it.doctor_id) }
                        val esp = horario?.let { db.especialidadDao().obtenerPorId(it.especialidad_id) }
                        CitaDetalle(
                            cita = cita,
                            medico = medico?.let { "Dr(a). ${it.first_name} ${it.last_name}" } ?: "Médico",
                            especialidadSencilla = esp?.nombre_sencillo ?: "Especialidad",
                            especialidadTecnica = esp?.nombre ?: "",
                            sede = medico?.sede ?: ""
                        )
                    }
            }

            mostrarCitas(detalles)
        }
    }

    private fun mostrarCitas(lista: List<CitaDetalle>) {
        // Siempre limpiar primero: si no, al volver quedan tarjetas viejas
        containerCitas.removeAllViews()
        containerCitas.addView(txtSinCitas)

        txtSinCitas.visibility = if (lista.isEmpty()) View.VISIBLE else View.GONE

        lista.forEach { containerCitas.addView(crearTarjetaCita(it)) }
    }

    private fun crearTarjetaCita(detalle: CitaDetalle): CardView {
        val card = CardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(16)) }
            radius = dp(16).toFloat()
            cardElevation = dp(4).toFloat()
            setCardBackgroundColor(Color.WHITE)
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val px = dp(16)
            setPadding(px, px, px, px)
        }

        // "Ojos" grande, "Oftalmología" chiquito debajo
        root.addView(TextView(this).apply {
            text = detalle.especialidadSencilla
            setTextColor(ContextCompat.getColor(this@MisCitasActivity, R.color.azul_noche))
            textSize = 19f
            typeface = Typeface.DEFAULT_BOLD
        })

        if (detalle.especialidadTecnica.isNotEmpty()) {
            root.addView(TextView(this).apply {
                text = detalle.especialidadTecnica
                setTextColor(ContextCompat.getColor(this@MisCitasActivity, R.color.texto_gris))
                textSize = 14f
            })
        }

        root.addView(TextView(this).apply {
            text = detalle.medico
            setTextColor(ContextCompat.getColor(this@MisCitasActivity, R.color.azul_marca))
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(10), 0, 0)
        })

        val sdf = SimpleDateFormat("EEEE dd 'de' MMMM · hh:mm a", Locale("es", "ES"))
        root.addView(TextView(this).apply {
            text = sdf.format(Date(detalle.cita.fecha))
                .replaceFirstChar { it.titlecase(Locale("es", "ES")) }
            setTextColor(ContextCompat.getColor(this@MisCitasActivity, R.color.azul_noche))
            textSize = 15f
            setPadding(0, dp(8), 0, 0)
        })

        root.addView(TextView(this).apply {
            text = if (detalle.sede.isNotEmpty())
                "${detalle.sede} · Consultorio ${detalle.cita.consultorio}"
            else
                "Consultorio ${detalle.cita.consultorio}"
            setTextColor(ContextCompat.getColor(this@MisCitasActivity, R.color.texto_gris))
            textSize = 14f
            setPadding(0, dp(4), 0, 0)
        })

        // Cancelar: sin esto, el estado CANCELADA nunca se alcanza en la app
        root.addView(Button(this).apply {
            text = "Cancelar esta cita"
            isAllCaps = false
            textSize = 15f
            setTextColor(ContextCompat.getColor(this@MisCitasActivity, R.color.azul_marca))
            setBackgroundColor(Color.TRANSPARENT)
            gravity = Gravity.START or Gravity.CENTER_VERTICAL
            setPadding(0, dp(12), 0, 0)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setOnClickListener { confirmarCancelacion(detalle) }
        })

        card.addView(root)
        return card
    }

    private fun confirmarCancelacion(detalle: CitaDetalle) {
        val sdf = SimpleDateFormat("EEEE dd 'de' MMMM 'a las' hh:mm a", Locale("es", "ES"))
        val cuando = sdf.format(Date(detalle.cita.fecha))

        AlertDialog.Builder(this)
            .setTitle("¿Cancelar su cita?")
            .setMessage("Su cita de ${detalle.especialidadSencilla} del $cuando se va a cancelar. Si la cancela, tendrá que agendar una nueva.")
            .setPositiveButton("Sí, cancelar") { _, _ -> cancelarCita(detalle.cita) }
            .setNegativeButton("No, mantenerla", null)
            .show()
    }

    private fun cancelarCita(cita: Cita) {
        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                db.citaDao().cancelar(cita.id, System.currentTimeMillis())
            }
            Snackbar.make(
                findViewById(android.R.id.content),
                "Su cita fue cancelada. Puede verla en Historial.",
                Snackbar.LENGTH_LONG
            ).show()
            cargarCitas()
        }
    }

    private fun setupBottomNavigation() {
        findViewById<FloatingActionButton>(R.id.fab_home).setOnClickListener {
            irA(PaginaPrincipal::class.java, Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }

        // Ya estamos aquí
        findViewById<LinearLayout>(R.id.btn_menu_pending).setOnClickListener { }

        findViewById<LinearLayout>(R.id.btn_menu_history).setOnClickListener {
            irA(HistorialActivity::class.java)
        }

        findViewById<LinearLayout>(R.id.btn_menu_profile).setOnClickListener {
            irA(ProfileActivity::class.java)
        }

        findViewById<LinearLayout>(R.id.btn_menu_logout).setOnClickListener {
            SesionManager.cerrar(this)
            val i = Intent(this, PageLogin::class.java)
            i.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(i)
            finish()
        }
    }

    private fun irA(destino: Class<*>, flags: Int? = null) {
        val i = Intent(this, destino)
        i.putExtra("USER_ID", userId)
        i.putExtra("USER_EMAIL", userEmail)
        i.putExtra("USER_NOMBRE", userNombre)
        i.putExtra("USER_APELLIDO", userApellido)
        flags?.let { i.flags = it }
        startActivity(i)
        finish()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}