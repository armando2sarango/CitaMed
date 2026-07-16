package com.example.citamed

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.citamed.Database.CitaMedDatabase
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProfileActivity : AppCompatActivity() {

    private lateinit var tvName: TextView
    private lateinit var tvCedula: TextView
    private lateinit var tvBirthday: TextView
    private lateinit var tvPhone: TextView
    private lateinit var tvEmail: TextView
    private lateinit var tvAddress: TextView

    private lateinit var db: CitaMedDatabase

    // Los rellenamos con lo que llegue por Intent, y los corregimos
    // con los datos reales de la base apenas carga el usuario.
    private var userId: String? = null
    private var userEmail: String? = null
    private var userNombre: String? = null
    private var userApellido: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        tvName = findViewById(R.id.tvProfileName)
        tvCedula = findViewById(R.id.tvProfileCedula)
        tvBirthday = findViewById(R.id.tvProfileBirthday)
        tvPhone = findViewById(R.id.tvProfilePhone)
        tvEmail = findViewById(R.id.tvProfileEmail)
        tvAddress = findViewById(R.id.tvProfileAddress)

        db = CitaMedDatabase.getInstance(this)

        userId = intent.getStringExtra("USER_ID")
        userEmail = intent.getStringExtra("USER_EMAIL")
        userNombre = intent.getStringExtra("USER_NOMBRE")
        userApellido = intent.getStringExtra("USER_APELLIDO")

        val correo = userEmail
        if (correo != null) {
            loadUserData(correo)
        } else {
            tvName.text = "No pudimos cargar su perfil"
        }

        setupBottomNavigation()
    }

    private fun loadUserData(email: String) {
        lifecycleScope.launch {
            val user = withContext(Dispatchers.IO) {
                db.usuarioDao().buscarPorCorreo(email)
            }

            if (user == null) {
                tvName.text = "No pudimos cargar su perfil"
                return@launch
            }

            // La base es la fuente de verdad. Si esta pantalla se abrió sin
            // USER_ID (pasa desde el menú de 3 puntos), aquí se repara y las
            // demás pantallas reciben los datos completos.
            userId = user.id
            userEmail = user.email
            userNombre = user.first_name
            userApellido = user.last_name

            val fullName = buildString {
                append(user.first_name)
                user.second_name?.let { if (it.isNotEmpty()) append(" $it") }
                append(" ${user.last_name}")
                user.second_last_name?.let { if (it.isNotEmpty()) append(" $it") }
            }

            tvName.text = fullName
            tvCedula.text = user.cedula
            tvBirthday.text = user.fecha_nacimiento
            tvPhone.text = user.telefono
            tvEmail.text = user.email
            tvAddress.text = user.direccion ?: "No especificada"
        }
    }

    private fun setupBottomNavigation() {
        findViewById<FloatingActionButton>(R.id.fab_home).setOnClickListener {
            irA(
                PaginaPrincipal::class.java,
                Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            )
        }

        findViewById<LinearLayout>(R.id.btn_menu_pending).setOnClickListener {
            irA(MisCitasActivity::class.java)
        }

        findViewById<LinearLayout>(R.id.btn_menu_history).setOnClickListener {
            irA(HistorialActivity::class.java)
        }

        // Ya estamos aquí
        findViewById<LinearLayout>(R.id.btn_menu_profile).setOnClickListener { }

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
}