package com.example.citamed

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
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
import com.example.citamed.data.Especialidad
import com.example.citamed.data.Horario
import com.example.citamed.data.Medico
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MisCitasActivity : AppCompatActivity() {

    private lateinit var containerCitas: LinearLayout
    private lateinit var txtSinCitas: TextView
    private lateinit var btnBack: ImageButton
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
        btnBack = findViewById(R.id.btnBack)

        userId = intent.getStringExtra("USER_ID")
        userEmail = intent.getStringExtra("USER_EMAIL")
        userNombre = intent.getStringExtra("USER_NOMBRE")
        userApellido = intent.getStringExtra("USER_APELLIDO")

        btnBack.setOnClickListener { finish() }

        setupBottomNavigation()
    }

    override fun onResume() {
        super.onResume()
        cargarCitas()
    }

    private fun cargarCitas() {
        val uid = userId ?: return

        lifecycleScope.launch {
            val citas = withContext(Dispatchers.IO) {
                db.citaDao().obtenerCitasDeUsuario(uid)
            }

            if (citas.isEmpty()) {
                txtSinCitas.visibility = View.VISIBLE
            } else {
                txtSinCitas.visibility = View.GONE
                mostrarCitas(citas)
            }
        }
    }

    private fun mostrarCitas(lista: List<Cita>) {
        containerCitas.removeAllViews()
        containerCitas.addView(txtSinCitas)

        lifecycleScope.launch {
            for (cita in lista) {
                val medico: Medico?
                val especialidad: Especialidad?

                withContext(Dispatchers.IO) {
                    val horario = db.horarioDao().obtenerPorId(cita.horario_id)
                    medico = horario?.let { db.medicoDao().obtenerPorId(it.doctor_id) }
                    especialidad = horario?.let { db.especialidadDao().obtenerPorId(it.especialidad_id) }
                }

                val card = crearTarjetaCita(
                    cita,
                    medico?.let { "${it.first_name} ${it.last_name}" } ?: "Médico",
                    especialidad?.nombre ?: "Especialidad"
                )
                containerCitas.addView(card)
            }
        }
    }

    private fun crearTarjetaCita(cita: Cita, nombreMedico: String, nombreEspecialidad: String): CardView {
        val card = CardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 0, 0, dp(16))
            }
            radius = dp(16).toFloat()
            cardElevation = dp(4).toFloat()
            setCardBackgroundColor(Color.WHITE)
        }

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val px = dp(16)
            setPadding(px, px, px, px)
        }

        val tvEspecialidad = TextView(this).apply {
            text = nombreEspecialidad
            setTextColor(ContextCompat.getColor(this@MisCitasActivity, R.color.azul_marca))
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
        }

        val tvMedico = TextView(this).apply {
            text = "Dr(a). $nombreMedico"
            setTextColor(ContextCompat.getColor(this@MisCitasActivity, R.color.azul_noche))
            textSize = 15f
            setPadding(0, dp(4), 0, 0)
        }

        val sdf = SimpleDateFormat("EEEE dd 'de' MMMM, hh:mm a", Locale("es", "ES"))
        val fechaTexto = sdf.format(Date(cita.fecha))

        val tvFecha = TextView(this).apply {
            text = fechaTexto
            setTextColor(ContextCompat.getColor(this@MisCitasActivity, R.color.texto_gris))
            textSize = 14f
            setPadding(0, dp(8), 0, 0)
        }

        val tvLugar = TextView(this).apply {
            text = "Consultorio: ${cita.consultorio}"
            setTextColor(ContextCompat.getColor(this@MisCitasActivity, R.color.azul_noche))
            textSize = 13f
            setPadding(0, dp(4), 0, 0)
        }

        rootLayout.addView(tvEspecialidad)
        rootLayout.addView(tvMedico)
        rootLayout.addView(tvFecha)
        rootLayout.addView(tvLugar)

        card.addView(rootLayout)
        return card
    }

    private fun setupBottomNavigation() {
        findViewById<FloatingActionButton>(R.id.fab_home).setOnClickListener {
            val intent = Intent(this, PaginaPrincipal::class.java)
            intent.putExtra("USER_ID", userId)
            intent.putExtra("USER_EMAIL", userEmail)
            intent.putExtra("USER_NOMBRE", userNombre)
            intent.putExtra("USER_APELLIDO", userApellido)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }

        findViewById<LinearLayout>(R.id.btn_menu_pending).setOnClickListener { }

        findViewById<LinearLayout>(R.id.btn_menu_history).setOnClickListener { }

        findViewById<LinearLayout>(R.id.btn_menu_profile).setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            intent.putExtra("USER_ID", userId)
            intent.putExtra("USER_EMAIL", userEmail)
            intent.putExtra("USER_NOMBRE", userNombre)
            intent.putExtra("USER_APELLIDO", userApellido)
            startActivity(intent)
            finish()
        }

        findViewById<LinearLayout>(R.id.btn_menu_logout).setOnClickListener {
            val intent = Intent(this, PageLogin::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}