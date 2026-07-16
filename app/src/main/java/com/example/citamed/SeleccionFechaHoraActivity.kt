package com.example.citamed

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.GridLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.citamed.Database.CitaMedDatabase
import com.example.citamed.data.Cita
import com.example.citamed.data.Horario
import com.example.citamed.data.Medico
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Paso 3 de 4 del flujo de "Agendar cita": el usuario elige el día y la hora
 * según los horarios reales del médico asignado para la especialidad elegida.
 */
class SeleccionFechaHoraActivity : AppCompatActivity() {

    private data class FranjaHoraria(val etiqueta: String, val hora: Int, val minuto: Int)

    private val franjasFijas = listOf(
        FranjaHoraria("9:00 AM", 9, 0),
        FranjaHoraria("10:30 AM", 10, 30),
        FranjaHoraria("2:00 PM", 14, 0),
        FranjaHoraria("3:30 PM", 15, 30)
    )

    private val diaSemanaAWeekday = mapOf(
        "Lunes" to Calendar.MONDAY,
        "Martes" to Calendar.TUESDAY,
        "Miércoles" to Calendar.WEDNESDAY,
        "Jueves" to Calendar.THURSDAY,
        "Viernes" to Calendar.FRIDAY,
        "Sábado" to Calendar.SATURDAY,
        "Domingo" to Calendar.SUNDAY
    )

    private lateinit var db: CitaMedDatabase

    private lateinit var txtMedicoEspecialidad: TextView
    private lateinit var txtMesAno: TextView
    private lateinit var gridCalendario: GridLayout
    private lateinit var containerHoras: GridLayout
    private lateinit var txtSinHoras: TextView
    private lateinit var btnConfirmar: Button

    private var userId = ""
    private var userNombre = ""
    private var userApellido = ""
    private var especialidadId = ""
    private var especialidadNombre = ""
    private var medicoId = ""

    private var medico: Medico? = null
    private val horarioPorDia = mutableMapOf<Int, Horario>()

    private val mesMostrado: Calendar = Calendar.getInstance()
    private var fechaSeleccionada: Calendar? = null

    private var horarioIdSeleccionado: String? = null
    private var fechaHoraSeleccionadaMillis: Long? = null
    private var franjaSeleccionada: FranjaHoraria? = null
    private var vistaHoraSeleccionada: TextView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_seleccion_fecha_hora)

        db = CitaMedDatabase.getInstance(this)

        userId = intent.getStringExtra("USER_ID") ?: ""
        userNombre = intent.getStringExtra("USER_NOMBRE") ?: ""
        userApellido = intent.getStringExtra("USER_APELLIDO") ?: ""
        especialidadId = intent.getStringExtra("ESPECIALIDAD_ID") ?: ""
        especialidadNombre = intent.getStringExtra("ESPECIALIDAD_NOMBRE") ?: ""
        medicoId = intent.getStringExtra("MEDICO_ID") ?: ""

        txtMedicoEspecialidad = findViewById(R.id.txtMedicoEspecialidad)
        txtMesAno = findViewById(R.id.txtMesAno)
        gridCalendario = findViewById(R.id.gridCalendario)
        containerHoras = findViewById(R.id.containerHoras)
        txtSinHoras = findViewById(R.id.txtSinHoras)
        btnConfirmar = findViewById(R.id.btnConfirmar)

        findViewById<TextView>(R.id.txtRegresar).setOnClickListener { finish() }
        findViewById<TextView>(R.id.txtAyuda).setOnClickListener {
            Snackbar.make(
                findViewById(android.R.id.content),
                "Elija primero el día y luego una hora disponible para su cita.",
                Snackbar.LENGTH_LONG
            ).show()
        }

        findViewById<TextView>(R.id.btnMesAnterior).setOnClickListener { cambiarMes(-1) }
        findViewById<TextView>(R.id.btnMesSiguiente).setOnClickListener { cambiarMes(1) }

        btnConfirmar.setOnClickListener { confirmarCita() }

        cargarDatosIniciales()
    }

    private fun cambiarMes(delta: Int) {
        val hoy = Calendar.getInstance()
        val propuesto = mesMostrado.clone() as Calendar
        propuesto.add(Calendar.MONTH, delta)

        // No permitir retroceder antes del mes actual
        if (propuesto.get(Calendar.YEAR) < hoy.get(Calendar.YEAR) ||
            (propuesto.get(Calendar.YEAR) == hoy.get(Calendar.YEAR) &&
                    propuesto.get(Calendar.MONTH) < hoy.get(Calendar.MONTH))
        ) {
            return
        }

        mesMostrado.add(Calendar.MONTH, delta)
        renderCalendario()
    }

    private fun cargarDatosIniciales() {
        lifecycleScope.launch {
            val medicoEncontrado = withContext(Dispatchers.IO) {
                db.medicoDao().obtenerPorId(medicoId)
            }
            val horarios = withContext(Dispatchers.IO) {
                db.horarioDao().obtenerPorMedicoYEspecialidad(medicoId, especialidadId)
            }

            medico = medicoEncontrado

            horarioPorDia.clear()
            horarios.forEach { horario ->
                val weekday = diaSemanaAWeekday[horario.dia]
                if (weekday != null) {
                    horarioPorDia[weekday] = horario
                }
            }

            if (medicoEncontrado != null) {
                txtMedicoEspecialidad.text =
                    "Dr(a). ${medicoEncontrado.first_name} ${medicoEncontrado.last_name} · $especialidadNombre"
            } else {
                txtMedicoEspecialidad.text = especialidadNombre
            }

            if (horarioPorDia.isEmpty()) {
                renderCalendario()
                txtSinHoras.visibility = View.VISIBLE
                txtSinHoras.text = "Este médico no tiene horarios disponibles por ahora."
                return@launch
            }

            renderCalendario()

            val primeraFecha = encontrarPrimeraFechaDisponible()
            if (primeraFecha != null) {
                mesMostrado.set(Calendar.YEAR, primeraFecha.get(Calendar.YEAR))
                mesMostrado.set(Calendar.MONTH, primeraFecha.get(Calendar.MONTH))
                renderCalendario()
                seleccionarFecha(primeraFecha)
            }
        }
    }

    private fun encontrarPrimeraFechaDisponible(): Calendar? {
        val fecha = Calendar.getInstance()
        limpiarHora(fecha)
        repeat(180) { // Buscamos en los próximos 6 meses
            if (horarioPorDia.containsKey(fecha.get(Calendar.DAY_OF_WEEK))) {
                return fecha.clone() as Calendar
            }
            fecha.add(Calendar.DAY_OF_MONTH, 1)
        }
        return null
    }

    private fun limpiarHora(cal: Calendar) {
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
    }

    private fun renderCalendario() {
        val formatoMes = SimpleDateFormat("MMMM yyyy", Locale("es", "ES"))
        val nombreMes = formatoMes.format(mesMostrado.time)
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale("es", "ES")) else it.toString() }
        txtMesAno.text = nombreMes

        gridCalendario.removeAllViews()

        val hoy = Calendar.getInstance()
        limpiarHora(hoy)

        val primerDiaMes = mesMostrado.clone() as Calendar
        primerDiaMes.set(Calendar.DAY_OF_MONTH, 1)
        val diasEnMes = primerDiaMes.getActualMaximum(Calendar.DAY_OF_MONTH)

        // Lunes = 0 ... Domingo = 6
        val offset = (primerDiaMes.get(Calendar.DAY_OF_WEEK) + 5) % 7

        for (i in 0 until offset) {
            gridCalendario.addView(crearCeldaVacia())
        }

        for (dia in 1..diasEnMes) {
            val fechaCelda = primerDiaMes.clone() as Calendar
            fechaCelda.set(Calendar.DAY_OF_MONTH, dia)
            limpiarHora(fechaCelda)

            val esPasado = fechaCelda.before(hoy)
            val disponible = !esPasado && horarioPorDia.containsKey(fechaCelda.get(Calendar.DAY_OF_WEEK))
            val esHoy = fechaCelda.timeInMillis == hoy.timeInMillis
            val esSeleccionado = fechaSeleccionada != null && fechaCelda.timeInMillis == fechaSeleccionada!!.timeInMillis

            gridCalendario.addView(crearCeldaDia(dia, disponible, esHoy, esSeleccionado, fechaCelda))
        }
    }

    private fun crearCeldaVacia(): View {
        val vacio = View(this)
        vacio.layoutParams = celdaLayoutParams()
        return vacio
    }

    private fun celdaLayoutParams(): GridLayout.LayoutParams {
        val params = GridLayout.LayoutParams()
        params.width = dp(40)
        params.height = dp(40)
        params.setMargins(dp(2), dp(4), dp(2), dp(4))
        return params
    }

    private fun crearCeldaDia(
        dia: Int,
        disponible: Boolean,
        esHoy: Boolean,
        esSeleccionado: Boolean,
        fecha: Calendar
    ): TextView {
        return TextView(this).apply {
            text = dia.toString()
            gravity = Gravity.CENTER
            textSize = 14f
            layoutParams = celdaLayoutParams()

            when {
                esSeleccionado -> {
                    background = ContextCompat.getDrawable(this@SeleccionFechaHoraActivity, R.drawable.bg_dia_seleccionado)
                    setTextColor(ContextCompat.getColor(this@SeleccionFechaHoraActivity, R.color.blanco))
                    typeface = Typeface.DEFAULT_BOLD
                }
                esHoy -> {
                    background = ContextCompat.getDrawable(this@SeleccionFechaHoraActivity, R.drawable.bg_dia_hoy)
                    setTextColor(ContextCompat.getColor(this@SeleccionFechaHoraActivity, R.color.azul_noche))
                    typeface = Typeface.DEFAULT_BOLD
                }
                disponible -> {
                    background = null
                    setTextColor(ContextCompat.getColor(this@SeleccionFechaHoraActivity, R.color.azul_noche))
                }
                else -> {
                    background = null
                    setTextColor(ContextCompat.getColor(this@SeleccionFechaHoraActivity, R.color.azul_claro))
                }
            }

            if (disponible) {
                isClickable = true
                isFocusable = true
                setOnClickListener { seleccionarFecha(fecha) }
            } else {
                isClickable = false
                isFocusable = false
            }
        }
    }

    private fun seleccionarFecha(fecha: Calendar) {
        fechaSeleccionada = fecha.clone() as Calendar
        limpiarHora(fechaSeleccionada!!)

        horarioIdSeleccionado = null
        fechaHoraSeleccionadaMillis = null
        franjaSeleccionada = null
        vistaHoraSeleccionada = null
        btnConfirmar.visibility = View.GONE

        renderCalendario()
        cargarHorasDisponibles(fechaSeleccionada!!)
    }

    private fun cargarHorasDisponibles(fecha: Calendar) {
        val horario = horarioPorDia[fecha.get(Calendar.DAY_OF_WEEK)]
        containerHoras.removeAllViews()

        if (horario == null) {
            txtSinHoras.visibility = View.VISIBLE
            txtSinHoras.text = "No hay horas disponibles para este día."
            return
        }

        txtSinHoras.visibility = View.GONE

        lifecycleScope.launch {
            for (franja in franjasFijas) {
                val marcaTiempo = fecha.clone() as Calendar
                marcaTiempo.set(Calendar.HOUR_OF_DAY, franja.hora)
                marcaTiempo.set(Calendar.MINUTE, franja.minuto)
                marcaTiempo.set(Calendar.SECOND, 0)
                marcaTiempo.set(Calendar.MILLISECOND, 0)
                val millis = marcaTiempo.timeInMillis

                val ocupado = withContext(Dispatchers.IO) {
                    db.citaDao().contarCitasEnHorario(horario.id, millis) > 0
                }

                containerHoras.addView(
                    crearChipHora(franja, millis, horario.id, disponible = !ocupado)
                )
            }
        }
    }

    private fun crearChipHora(
        franja: FranjaHoraria,
        millis: Long,
        horarioId: String,
        disponible: Boolean
    ): TextView {
        return TextView(this).apply {
            text = franja.etiqueta
            gravity = Gravity.CENTER
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            val params = GridLayout.LayoutParams()
            params.width = 0
            params.height = dp(48)
            params.setMargins(dp(6), dp(6), dp(6), dp(6))
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1, 1f)
            layoutParams = params

            if (disponible) {
                background = ContextCompat.getDrawable(this@SeleccionFechaHoraActivity, R.drawable.bg_time_slot)
                setTextColor(ContextCompat.getColor(this@SeleccionFechaHoraActivity, R.color.azul_noche))
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    seleccionarHora(franja, millis, horarioId, this)
                }
            } else {
                background = ContextCompat.getDrawable(this@SeleccionFechaHoraActivity, R.drawable.bg_time_slot_disabled)
                setTextColor(ContextCompat.getColor(this@SeleccionFechaHoraActivity, R.color.texto_gris))
                isClickable = false
                isFocusable = false
            }
        }
    }

    private fun seleccionarHora(franja: FranjaHoraria, millis: Long, horarioId: String, vista: TextView) {
        // Restaura el estilo de la hora previamente seleccionada
        vistaHoraSeleccionada?.let {
            it.background = ContextCompat.getDrawable(this, R.drawable.bg_time_slot)
            it.setTextColor(ContextCompat.getColor(this, R.color.azul_noche))
        }

        vista.background = ContextCompat.getDrawable(this, R.drawable.bg_time_slot_selected)
        vista.setTextColor(ContextCompat.getColor(this, R.color.blanco))
        vistaHoraSeleccionada = vista

        franjaSeleccionada = franja
        fechaHoraSeleccionadaMillis = millis
        horarioIdSeleccionado = horarioId

        btnConfirmar.text = "Confirmar cita · ${franja.etiqueta}"
        btnConfirmar.visibility = View.VISIBLE
    }

    private fun confirmarCita() {
        val horarioId = horarioIdSeleccionado
        val millis = fechaHoraSeleccionadaMillis
        val medicoActual = medico

        if (horarioId == null || millis == null || medicoActual == null) {
            Snackbar.make(
                findViewById(android.R.id.content),
                "Elija un día y una hora antes de confirmar.",
                Snackbar.LENGTH_LONG
            ).show()
            return
        }

        if (userId.isEmpty()) {
            Snackbar.make(
                findViewById(android.R.id.content),
                "Error de sesión: ID de usuario no encontrado. Reintente el proceso.",
                Snackbar.LENGTH_LONG
            ).show()
            return
        }

        //MODIFICACION DONDE GUARDA LOS DATOS
        val intent = Intent(this, ConfirmarCita::class.java)

        intent.putExtra("USER_ID", userId)
        intent.putExtra("USER_NOMBRE", userNombre)
        intent.putExtra("USER_APELLIDO", userApellido)
        intent.putExtra("USER_EMAIL", this.intent.getStringExtra("USER_EMAIL")) // Asegurar email

        intent.putExtra("HORARIO_ID", horarioId)

        intent.putExtra("ESPECIALIDAD", especialidadNombre)

        intent.putExtra(
            "MEDICO",
            "Dr(a). ${medicoActual.first_name} ${medicoActual.last_name}"
        )

        intent.putExtra("CONSULTORIO", medicoActual.consultorio.toString())

        intent.putExtra("FECHA", millis)

        startActivity(intent)

        //--------------------------------------------

        btnConfirmar.isEnabled = false

//        lifecycleScope.launch {
//            withContext(Dispatchers.IO) {
//                db.citaDao().insertar(
//                    Cita(
//                        usuario_id = userId,
//                        horario_id = horarioId,
//                        consultorio = medicoActual.consultorio,
//                        fecha = millis
//                    )
//                )
//            }

//            Snackbar.make(
//                findViewById(android.R.id.content),
//                "¡Cita agendada correctamente!",
//                Snackbar.LENGTH_LONG
//            ).setBackgroundTint(getColor(R.color.verde_confirmacion))
//                .setTextColor(getColor(R.color.blanco))
//                .addCallback(object : Snackbar.Callback() {
//                    override fun onDismissed(snackbar: Snackbar, event: Int) {
//                        val intent = Intent(this@SeleccionFechaHoraActivity, PaginaPrincipal::class.java)
//                        intent.putExtra("USER_ID", userId)
//                        intent.putExtra("USER_NOMBRE", userNombre)
//                        intent.putExtra("USER_APELLIDO", userApellido)
//                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
//                        startActivity(intent)
//                        finish()
//                    }
//                })
//                .show()
//        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
