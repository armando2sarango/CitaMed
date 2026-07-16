package com.example.citamed

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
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
    private lateinit var btnBack: ImageButton

    private lateinit var db: CitaMedDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        // Initialize views
        tvName = findViewById(R.id.tvProfileName)
        tvCedula = findViewById(R.id.tvProfileCedula)
        tvBirthday = findViewById(R.id.tvProfileBirthday)
        tvPhone = findViewById(R.id.tvProfilePhone)
        tvEmail = findViewById(R.id.tvProfileEmail)
        tvAddress = findViewById(R.id.tvProfileAddress)
        btnBack = findViewById(R.id.btnBack)

        db = CitaMedDatabase.getInstance(this)

        val userEmail = intent.getStringExtra("USER_EMAIL")

        if (userEmail != null) {
            loadUserData(userEmail)
        }

        btnBack.setOnClickListener {
            finish()
        }

        // Setup Bottom Navigation
        findViewById<FloatingActionButton>(R.id.fab_home).setOnClickListener {
            val intent = Intent(this, PaginaPrincipal::class.java)
            intent.putExtra("USER_EMAIL", userEmail)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }

        findViewById<LinearLayout>(R.id.btn_menu_pending).setOnClickListener {
            val intentNext = Intent(this, MisCitasActivity::class.java)
            intentNext.putExtra("USER_ID", intent.getStringExtra("USER_ID"))
            intentNext.putExtra("USER_EMAIL", userEmail)
            intentNext.putExtra("USER_NOMBRE", intent.getStringExtra("USER_NOMBRE"))
            intentNext.putExtra("USER_APELLIDO", intent.getStringExtra("USER_APELLIDO"))
            startActivity(intentNext)
            finish()
        }
        findViewById<LinearLayout>(R.id.btn_menu_history).setOnClickListener {
            // Acción Historial
        }
        findViewById<LinearLayout>(R.id.btn_menu_profile).setOnClickListener {
            // Ya estamos en Perfil
        }
        findViewById<LinearLayout>(R.id.btn_menu_logout).setOnClickListener {
            val intent = Intent(this, PageLogin::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun loadUserData(email: String) {
        lifecycleScope.launch {
            val user = withContext(Dispatchers.IO) {
                db.usuarioDao().buscarPorCorreo(email)
            }

            if (user != null) {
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
    }
}