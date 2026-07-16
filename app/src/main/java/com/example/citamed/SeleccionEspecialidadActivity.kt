package com.example.citamed

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.citamed.Database.CitaMedDatabase
import com.example.citamed.data.Especialidad
import com.example.citamed.data.EspecialidadIconos
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Paso 2 de 4 del flujo de "Agendar cita": el usuario elige la especialidad
 * que necesita. Al tocar una tarjeta, se busca automáticamente un médico
 * que atienda esa especialidad (según medico_especialidad) y se continúa
 * a la pantalla de fecha y hora.
 */
class SeleccionEspecialidadActivity : AppCompatActivity() {

    private lateinit var db: CitaMedDatabase
    private lateinit var contenedor: LinearLayout
    private lateinit var txtCargando: TextView

    private var userId: String = ""
    private var userNombre: String = ""
    private var userApellido: String = ""
    private var userEmail: String = ""

    private var tarjetaSeleccionada: LinearLayout? = null
    private var navegando = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_seleccion_especialidad)


        db = CitaMedDatabase.getInstance(this)

        userId = intent.getStringExtra("USER_ID") ?: ""
        userNombre = intent.getStringExtra("USER_NOMBRE") ?: ""
        userApellido = intent.getStringExtra("USER_APELLIDO") ?: ""
        userEmail = intent.getStringExtra("USER_EMAIL") ?: ""


        contenedor = findViewById(R.id.containerEspecialidades)
        txtCargando = findViewById(R.id.txtCargando)

        findViewById<TextView>(R.id.txtRegresar).setOnClickListener { finish() }
        findViewById<TextView>(R.id.txtAyuda).setOnClickListener {
            Snackbar.make(
                findViewById(android.R.id.content),
                "Elija la especialidad que necesita para continuar con su cita.",
                Snackbar.LENGTH_LONG
            ).show()
        }

        cargarEspecialidades()
        findViewById<TextView>(R.id.txtAyuda).setOnClickListener {
            AyudaDialog.mostrar(
                this,
                "Toque la especialidad que necesita. Si no está seguro, elija Medicina general."
            )
        }
    }
    override fun onResume() {
        super.onResume()
        // Si el usuario vuelve de la pantalla de fecha/hora (con "Regresar" o el botón
        // atrás), esta misma Activity se reanuda en vez de recrearse, así que hay que
        // liberar el bloqueo de navegación para que pueda elegir otra especialidad.
        navegando = false
    }
    private fun cargarEspecialidades() {
        lifecycleScope.launch {
            var especialidades = withContext(Dispatchers.IO) {
                db.especialidadDao().obtenerTodas()
            }

            if (especialidades.isEmpty()) {
                withContext(Dispatchers.IO) {
                    com.example.citamed.Database.precargarDatos(db)
                    especialidades = db.especialidadDao().obtenerTodas()
                }
            }

            txtCargando.visibility = View.GONE
            if (especialidades.isEmpty()) {
                txtCargando.visibility = View.VISIBLE
                txtCargando.text = "No hay especialidades registradas por ahora."
            } else {
                mostrarEspecialidades(especialidades)
            }
        }
    }

    private fun mostrarEspecialidades(lista: List<Especialidad>) {
        contenedor.removeAllViews()
        var i = 0
        while (i < lista.size) {
            val fila = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = dp(12) }
            }

            fila.addView(crearTarjeta(lista[i]))

            if (i + 1 < lista.size) {
                val espacio = View(this)
                espacio.layoutParams = LinearLayout.LayoutParams(dp(12), 0)
                fila.addView(espacio)
                fila.addView(crearTarjeta(lista[i + 1]))
            } else {
                // Deja el espacio de la segunda columna vacío si el número es impar
                val relleno = View(this)
                relleno.layoutParams = LinearLayout.LayoutParams(0, 0, 1f)
                fila.addView(relleno)
            }

            contenedor.addView(fila)
            i += 2
        }
    }

    private fun crearTarjeta(especialidad: Especialidad): LinearLayout {
        val tarjeta = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(0, dp(120), 1f)
            background = ContextCompat.getDrawable(
                this@SeleccionEspecialidadActivity,
                R.drawable.bg_card_option
            )
            isClickable = true
            isFocusable = true
        }

        val emoji = TextView(this).apply {
            text = EspecialidadIconos.obtenerEmoji(especialidad)
            textSize = 32f
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val nombre = TextView(this).apply {
            text = especialidad.nombre_sencillo
            setTextColor(ContextCompat.getColor(this@SeleccionEspecialidadActivity, R.color.azul_noche))
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(8), dp(8), 0)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }


        tarjeta.addView(emoji)
        tarjeta.addView(nombre)

        tarjeta.setOnClickListener { seleccionar(tarjeta, especialidad) }

        return tarjeta
    }

    private fun seleccionar(tarjeta: LinearLayout, especialidad: Especialidad) {
        if (navegando) return

        tarjetaSeleccionada?.background =
            ContextCompat.getDrawable(this, R.drawable.bg_card_option)
        tarjeta.background =
            ContextCompat.getDrawable(this, R.drawable.bg_card_option_selected)
        tarjetaSeleccionada = tarjeta

        navegando = true

        lifecycleScope.launch {
            val medico = withContext(Dispatchers.IO) {
                db.medicoEspecialidadDao()
                    .obtenerMedicosPorEspecialidad(especialidad.id)
                    .firstOrNull()
            }

            if (medico == null) {
                navegando = false
                Snackbar.make(
                    findViewById(android.R.id.content),
                    "No hay médicos disponibles para esta especialidad por ahora.",
                    Snackbar.LENGTH_LONG
                ).show()
                return@launch
            }

            // Pequeña pausa para que se note la selección antes de avanzar
            delay(350)

            val siguiente = Intent(this@SeleccionEspecialidadActivity, SeleccionFechaHoraActivity::class.java)
            siguiente.putExtra("USER_ID", userId)
            siguiente.putExtra("USER_NOMBRE", userNombre)
            siguiente.putExtra("USER_APELLIDO", userApellido)
            siguiente.putExtra("USER_EMAIL", userEmail)
            siguiente.putExtra("ESPECIALIDAD_ID", especialidad.id)
            siguiente.putExtra("ESPECIALIDAD_NOMBRE", especialidad.nombre)
            siguiente.putExtra("MEDICO_ID", medico.id)
            startActivity(siguiente)
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
