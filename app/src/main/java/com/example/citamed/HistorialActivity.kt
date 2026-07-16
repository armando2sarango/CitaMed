package com.example.citamed

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.citamed.Database.CitaMedDatabase
import com.example.citamed.data.Cita
import com.example.citamed.data.EstadoCita
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * HISTORIAL: citas asistidas, canceladas, y las pendientes cuya fecha ya pasó.
 * Es una pantalla de consulta: aquí no se puede hacer nada, solo mirar.
 */
class HistorialActivity : AppCompatActivity() {

    private data class CitaDetalle(
        val cita: Cita,
        val medico: String,
        val especialidadSencilla: String,
        val especialidadTecnica: String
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
        setContentView(R.layout.activity_historial)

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
        cargarHistorial()
    }

    private fun cargarHistorial() {
        val uid = userId ?: return

        lifecycleScope.launch {
            val detalles = withContext(Dispatchers.IO) {
                db.citaDao()
                    .obtenerHistorial(uid, System.currentTimeMillis())
                    .map { cita ->
                        val horario = db.horarioDao().obtenerPorId(cita.horario_id)
                        val medico = horario?.let { db.medicoDao().obtenerPorId(it.doctor_id) }
                        val esp = horario?.let { db.especialidadDao().obtenerPorId(it.especialidad_id) }
                        CitaDetalle(
                            cita = cita,
                            medico = medico?.let { "Dr(a). ${it.first_name} ${it.last_name}" } ?: "Médico",
                            especialidadSencilla = esp?.nombre_sencillo ?: "Especialidad",
                            especialidadTecnica = esp?.nombre ?: ""
                        )
                    }
            }

            mostrar(detalles)
        }
    }

    private fun mostrar(lista: List<CitaDetalle>) {
        containerCitas.removeAllViews()
        containerCitas.addView(txtSinCitas)

        txtSinCitas.visibility = if (lista.isEmpty()) View.VISIBLE else View.GONE

        lista.forEach { containerCitas.addView(crearTarjeta(it)) }
    }

    private fun crearTarjeta(detalle: CitaDetalle): CardView {
        val card = CardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(12)) }
            radius = dp(16).toFloat()
            // Menos sombra que en Mis citas: esto ya pasó, no compite por atención
            cardElevation = dp(1).toFloat()
            setCardBackgroundColor(Color.WHITE)
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val px = dp(16)
            setPadding(px, px, px, px)
        }

        // Fila: especialidad + etiqueta de estado
        val fila = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        fila.addView(TextView(this).apply {
            text = detalle.especialidadSencilla
            setTextColor(ContextCompat.getColor(this@HistorialActivity, R.color.azul_noche))
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            layoutParams = LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
        })

        fila.addView(crearEtiquetaEstado(detalle.cita))
        root.addView(fila)

        if (detalle.especialidadTecnica.isNotEmpty()) {
            root.addView(TextView(this).apply {
                text = detalle.especialidadTecnica
                setTextColor(ContextCompat.getColor(this@HistorialActivity, R.color.texto_gris))
                textSize = 14f
            })
        }

        root.addView(TextView(this).apply {
            text = detalle.medico
            setTextColor(ContextCompat.getColor(this@HistorialActivity, R.color.texto_gris))
            textSize = 15f
            setPadding(0, dp(8), 0, 0)
        })

        val sdf = SimpleDateFormat("EEEE dd 'de' MMMM 'de' yyyy · hh:mm a", Locale("es", "ES"))
        root.addView(TextView(this).apply {
            text = sdf.format(Date(detalle.cita.fecha))
                .replaceFirstChar { it.titlecase(Locale("es", "ES")) }
            setTextColor(ContextCompat.getColor(this@HistorialActivity, R.color.texto_gris))
            textSize = 14f
            setPadding(0, dp(4), 0, 0)
        })

        card.addView(root)
        return card
    }

    /** Píldora con el estado. La fecha ya pasó, así que el estado es lo que importa. */
    private fun crearEtiquetaEstado(cita: Cita): TextView {
        val vencidaSinMarcar =
            cita.estado == EstadoCita.PENDIENTE && cita.fecha < System.currentTimeMillis()

        val (etiqueta, fondo, texto) = when {
            cita.estado == EstadoCita.ASISTIO ->
                Triple("Asistió", R.color.verde_confirmacion, R.color.blanco)
            cita.estado == EstadoCita.CANCELADA ->
                Triple("Cancelada", R.color.texto_gris, R.color.blanco)
            vencidaSinMarcar ->
                Triple("Finalizada", R.color.azul_claro, R.color.azul_noche)
            else ->
                Triple("Pendiente", R.color.azul_claro, R.color.azul_noche)
        }

        return TextView(this).apply {
            text = etiqueta
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(ContextCompat.getColor(this@HistorialActivity, texto))
            setPadding(dp(12), dp(5), dp(12), dp(5))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(12).toFloat()
                setColor(ContextCompat.getColor(this@HistorialActivity, fondo))
            }
        }
    }

    private fun setupBottomNavigation() {
        findViewById<FloatingActionButton>(R.id.fab_home).setOnClickListener {
            irA(PaginaPrincipal::class.java, Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }

        findViewById<LinearLayout>(R.id.btn_menu_pending).setOnClickListener {
            irA(MisCitasActivity::class.java)
        }

        // Ya estamos aquí
        findViewById<LinearLayout>(R.id.btn_menu_history).setOnClickListener { }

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